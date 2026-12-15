
package com.example.attendify

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

private data class AttendanceSession(
    val id: String,
    val courseName: String,
    val lectureTitle: String,
    val createdAt: String,
    val createdAtMillis: Long,
    val attendanceCount: Int? = null
)

@Composable
fun AttendanceRoute(onBack: () -> Unit) {

    val db = remember { FirebaseFirestore.getInstance() }
    val currentUser = FirebaseAuth.getInstance().currentUser

    var sessions by remember {
        mutableStateOf<List<AttendanceSession>>(emptyList())
    }

    var students by remember {
        mutableStateOf<List<StudentAttendance>>(emptyList())
    }

    var selectedSession by remember {
        mutableStateOf<AttendanceSession?>(null)
    }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentUser?.uid) {
        if (currentUser == null) {
            errorMessage = "Please sign in first."
            isLoading = false
        } else {
            db.collection("sessions")
                .whereEqualTo("createdBy", currentUser.uid)
                .get()
                .addOnSuccessListener { result ->

                    val formatter = SimpleDateFormat(
                        "dd MMM yyyy - hh:mm a",
                        Locale.getDefault()
                    )

                    val loadedSessions = result.documents.map { document ->
                        val timestamp = document.getTimestamp("createdAt")

                        AttendanceSession(
                            id = document.id,
                            courseName = document.getString("courseName")
                                ?: "Unknown Course",
                            lectureTitle = document.getString("lectureTitle")
                                ?: "Unknown Lecture",
                            createdAt = timestamp?.let {
                                formatter.format(it.toDate())
                            } ?: "Date unavailable",
                            createdAtMillis = timestamp?.toDate()?.time ?: 0L
                        )
                    }.sortedByDescending { it.createdAtMillis }

                    sessions = loadedSessions
                    isLoading = false

                    loadedSessions.forEach { session ->
                        db.collection("sessions")
                            .document(session.id)
                            .collection("attendance")
                            .get()
                            .addOnSuccessListener { attendanceResult ->
                                sessions = sessions.map { item ->
                                    if (item.id == session.id) {
                                        item.copy(
                                            attendanceCount = attendanceResult.size()
                                        )
                                    } else {
                                        item
                                    }
                                }
                            }
                            .addOnFailureListener {
                                sessions = sessions.map { item ->
                                    if (item.id == session.id) {
                                        item.copy(attendanceCount = -1)
                                    } else {
                                        item
                                    }
                                }
                            }
                    }
                }
                .addOnFailureListener { error ->
                    errorMessage = error.localizedMessage
                        ?: "Could not load sessions."
                    isLoading = false
                }
        }
    }

    LaunchedEffect(selectedSession?.id) {
        val session = selectedSession ?: return@LaunchedEffect

        isLoading = true
        errorMessage = null
        students = emptyList()

        db.collection("sessions")
            .document(session.id)
            .collection("attendance")
            .get()
            .addOnSuccessListener { result ->

                val formatter = SimpleDateFormat(
                    "dd MMM yyyy, hh:mm a",
                    Locale.getDefault()
                )

                students = result.documents.map { document ->
                    val timestamp = document.getTimestamp("createdAt")

                    StudentAttendance(
                        studentId = document.getString("studentId") ?: "",
                        name = document.getString("studentName")
                            ?: "Unknown Student",
                        present = document.getString("status") == "present",
                        recordedAt = timestamp?.let {
                            formatter.format(it.toDate())
                        } ?: ""
                    )
                }

                isLoading = false
            }
            .addOnFailureListener { error ->
                errorMessage = error.localizedMessage
                    ?: "Could not load attendance."
                isLoading = false
            }
    }

    val selected = selectedSession

    if (selected != null) {
        when {
            isLoading -> {
                LoadingAttendance {
                    selectedSession = null
                }
            }

            errorMessage != null -> {
                ErrorAttendance(
                    message = errorMessage ?: "",
                    onBack = { selectedSession = null }
                )
            }

            else -> {
                AttendanceListScreen(
                    courseName = selected.courseName,
                    lectureTitle = selected.lectureTitle,
                    students = students,
                    onBack = { selectedSession = null }
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF4F6FB))
                .padding(20.dp)
        ) {
            TextButton(onClick = onBack) {
                Text(
                    "← Back to Home",
                    color = Color(0xFF10294F)
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "Attendance Sessions",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF10294F)
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Select a lecture to view its attendance.",
                color = Color.Gray
            )

            Spacer(Modifier.height(20.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                errorMessage != null -> {
                    Text(
                        errorMessage ?: "",
                        color = Color.Red
                    )
                }

                sessions.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No sessions found.",
                            color = Color.Gray
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            sessions,
                            key = { it.id }
                        ) { session ->

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedSession = session
                                    },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 2.dp
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp)
                                ) {
                                    Text(
                                        session.courseName,
                                        color = Color(0xFF10294F),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )

                                    Spacer(Modifier.height(5.dp))

                                    Text(
                                        session.lectureTitle,
                                        color = Color.Gray,
                                        fontSize = 14.sp
                                    )

                                    Spacer(Modifier.height(10.dp))

                                    Text(
                                        "Created: ${session.createdAt}",
                                        color = Color(0xFF68738A),
                                        fontSize = 12.sp
                                    )

                                    Spacer(Modifier.height(6.dp))

                                    Text(
                                        text = when {
                                            session.attendanceCount == null ->
                                                "Present Students: Loading..."

                                            session.attendanceCount == -1 ->
                                                "Present Students: Unavailable"

                                            else ->
                                                "Present Students: ${session.attendanceCount}"
                                        },
                                        color = Color(0xFF2E9E6B),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    Text(
                                        "View Attendance →",
                                        color = Color(0xFF2E9E6B),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingAttendance(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6FB)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()

        Spacer(Modifier.height(12.dp))

        Text("Loading attendance...")

        TextButton(onClick = onBack) {
            Text("Back")
        }
    }
}

@Composable
private fun ErrorAttendance(
    message: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            message,
            color = Color.Red
        )

        Spacer(Modifier.height(12.dp))

        Button(onClick = onBack) {
            Text("Back")
        }
    }
}
