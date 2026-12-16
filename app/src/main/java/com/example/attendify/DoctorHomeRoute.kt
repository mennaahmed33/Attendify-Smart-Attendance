
package com.example.attendify

import androidx.compose.runtime.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun DoctorHomeRoute(
    onCourseClick: (DoctorCourseItem) -> Unit,
    onCreateSession: () -> Unit,
    onHomeClick: () -> Unit,

    onAttendanceClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val doctorUid = FirebaseAuth.getInstance().currentUser?.uid

    var doctorName by remember { mutableStateOf("Doctor") }
    var courses by remember { mutableStateOf<List<DoctorCourseItem>>(emptyList()) }
    var studentsCount by remember { mutableIntStateOf(0) }
    var activeSessions by remember { mutableIntStateOf(0) }

    LaunchedEffect(doctorUid) {
        if (doctorUid == null) return@LaunchedEffect

        db.collection("users")
            .document(doctorUid)
            .get()
            .addOnSuccessListener { document ->
                doctorName = document.getString("fullName") ?: "Doctor"
            }

        db.collection("courses")
            .whereEqualTo("teacherId", doctorUid)
            .get()
            .addOnSuccessListener { snapshot ->
                courses = snapshot.documents.map { document ->
                    DoctorCourseItem(
                        id = document.id,
                        name = document.getString("courseName") ?: "Unnamed Course",
                        semester = document.getString("semester") ?: "Assigned Course",
                        totalLectures = document.getLong("totalLectures")?.toInt() ?: 0,
                        completedLectures = document.getLong("completedLectures")?.toInt() ?: 0
                    )
                }
            }

        db.collection("enrollments")
            .whereEqualTo("teacherId", doctorUid)
            .get()
            .addOnSuccessListener { snapshot ->
                studentsCount = snapshot.documents
                    .mapNotNull { it.getString("studentId") }
                    .distinct()
                    .size
            }

        db.collection("sessions")
            .whereEqualTo("createdBy", doctorUid)
            .whereEqualTo("active", true)
            .get()
            .addOnSuccessListener { snapshot ->
                val now = System.currentTimeMillis()
                activeSessions = snapshot.documents.count { document ->
                    val expiresAt = document.getTimestamp("expiresAt")
                    expiresAt != null && expiresAt.toDate().time > now
                }
            }
    }

    DoctorHomeScreen(
        doctorName = doctorName,
        courses = courses,
        studentsCount = studentsCount,
        activeSessions = activeSessions,
        onCourseClick = onCourseClick,
        onCreateSession = onCreateSession,
        onHomeClick = onHomeClick,
        onAttendanceClick = onAttendanceClick,
        onProfileClick = onProfileClick
    )
}
