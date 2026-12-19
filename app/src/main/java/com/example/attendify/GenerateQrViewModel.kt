
package com.example.attendify

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Date

class GenerateQrViewModel : ViewModel() {

    var secondsLeft by mutableIntStateOf(SESSION_SECONDS)
        private set

    var qrContent by mutableStateOf("")
        private set

    var sessionId by mutableStateOf<String?>(null)
        private set

    var isCreating by mutableStateOf(false)
        private set

    var isEnding by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var currentLectureTitle by mutableStateOf("")
        private set
    private var selectedCourseId: String = ""
    private var timerJob: Job? = null


    fun createSession(
        courseId: String,
        courseName: String,
        lectureTitle: String
    ) {
        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentUser == null) {
            errorMessage = "Please sign in first"
            return
        }

        if (isCreating || isEnding) return

        val previousSessionId = sessionId

        selectedCourseId = courseId
        isCreating = true
        errorMessage = null
        qrContent = ""
        timerJob?.cancel()

        val db = FirebaseFirestore.getInstance()
        val sessionRef = db.collection("sessions").document()

        val expiresAt = Timestamp(
            Date(
                System.currentTimeMillis() +
                        SESSION_SECONDS * 1000L
            )
        )

        val sessionData = hashMapOf<String, Any>(
            "createdBy" to currentUser.uid,
            "courseName" to courseName.trim(),
            "courseId" to courseId,
            "lectureTitle" to lectureTitle.trim(),
            "active" to true,
            "lectureCompleted" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "expiresAt" to expiresAt
        )

        val batch = db.batch()

        if (previousSessionId != null) {
            val previousSessionRef =
                db.collection("sessions").document(previousSessionId)

            batch.update(
                previousSessionRef,
                mapOf(
                    "active" to false,
                    "cancelledAt" to FieldValue.serverTimestamp()
                )
            )
        }

        batch.set(sessionRef, sessionData)

        batch.commit()
            .addOnSuccessListener {
                qrContent = "attendify-session:${sessionRef.id}"
                sessionId = sessionRef.id
                secondsLeft = SESSION_SECONDS
                isCreating = false
                startTimer()
            }
            .addOnFailureListener { error ->
                isCreating = false
                errorMessage =
                    error.localizedMessage ?: "Could not create QR session"
            }
    }

    private fun startTimer() {
        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            while (secondsLeft > 0) {
                delay(1000)
                secondsLeft--
            }
        }
    }


    fun endLecture(onSuccess: () -> Unit) {
        val currentSessionId = sessionId
        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentSessionId == null || currentUser == null) {
            errorMessage = "Session not found"
            return
        }

        if (isEnding) return

        isEnding = true
        errorMessage = null

        val db = FirebaseFirestore.getInstance()
        val sessionRef = db.collection("sessions").document(currentSessionId)
        val courseRef = db.collection("courses").document(selectedCourseId)

        db.runTransaction { transaction ->

            val sessionSnapshot = transaction.get(sessionRef)
            val courseSnapshot = transaction.get(courseRef)

            if (!sessionSnapshot.exists()) {
                throw Exception("Session not found")
            }

            if (sessionSnapshot.getString("createdBy") != currentUser.uid) {
                throw Exception("You are not allowed to end this session")
            }

            if (sessionSnapshot.getBoolean("lectureCompleted") == true) {
                return@runTransaction false
            }

            if (sessionSnapshot.getBoolean("active") != true) {
                throw Exception("This session is no longer active")
            }

            if (sessionSnapshot.getString("courseId") != selectedCourseId) {
                throw Exception("Course does not match this session")
            }

            if (!courseSnapshot.exists()) {
                throw Exception("Course not found")
            }

            val completedLectures =
                courseSnapshot.getLong("completedLectures") ?: 0L

            val totalLectures =
                courseSnapshot.getLong("totalLectures") ?: 0L

            if (completedLectures >= totalLectures) {
                throw Exception(
                    "Debug: Completed=$completedLectures, Total=$totalLectures, CourseId=$selectedCourseId"
                )
            }

            transaction.update(
                sessionRef,
                mapOf(
                    "active" to false,
                    "lectureCompleted" to true,
                    "endedAt" to FieldValue.serverTimestamp()
                )
            )

            transaction.update(
                courseRef,
                "completedLectures",
                completedLectures + 1
            )

            true
        }.addOnSuccessListener { completed ->

            timerJob?.cancel()
            isEnding = false

            if (completed) {
                qrContent = ""
                sessionId = null
                onSuccess()
            } else {
                errorMessage = "This lecture was already completed"
            }

        }.addOnFailureListener { error ->

            isEnding = false
            errorMessage =
                error.localizedMessage ?: "Could not end lecture"
        }
    }


    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    companion object {
        const val SESSION_SECONDS = 300
    }
}
