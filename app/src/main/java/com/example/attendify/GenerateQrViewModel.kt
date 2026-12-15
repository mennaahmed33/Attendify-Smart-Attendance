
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

    var isCreating by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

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

        if (isCreating) return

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
            "createdAt" to FieldValue.serverTimestamp(),
            "expiresAt" to expiresAt
        )

        sessionRef.set(sessionData)
            .addOnSuccessListener {
                qrContent = "attendify-session:${sessionRef.id}"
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

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    companion object {
        const val SESSION_SECONDS = 300
    }
}
