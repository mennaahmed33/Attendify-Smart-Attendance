
package com.example.attendify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import android.util.Log

data class CourseAttendanceGroup(
    val sessionId: String,
    val courseName: String,
    val lectureTitle: String,
    val students: List<StudentAttendance>
)

@Composable
fun AttendanceRoute(
    onBack: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val doctorUid = FirebaseAuth.getInstance().currentUser?.uid

    var groups by remember {
        mutableStateOf<List<CourseAttendanceGroup>>(emptyList())
    }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    LaunchedEffect(doctorUid) {
        if (doctorUid == null) {
            errorMessage = "Please login again."
            isLoading = false
            return@LaunchedEffect
        }

        db.collection("courses")
            .whereEqualTo("teacherId", doctorUid)
            .get()
            .addOnSuccessListener { coursesSnapshot ->

                if (coursesSnapshot.isEmpty) {
                    groups = emptyList()
                    isLoading = false
                    return@addOnSuccessListener
                }

                var remainingCourses = coursesSnapshot.size()
                var remainingAttendanceQueries = 0

                val loadedGroups =
                    mutableListOf<CourseAttendanceGroup>()

                coursesSnapshot.documents.forEach { course ->

                    val courseId = course.id
                    val courseName =
                        course.getString("courseName") ?: "Unnamed Course"

                    db.collection("sessions")
                        .whereEqualTo("courseId", courseId)
                        .whereEqualTo("createdBy", doctorUid)
                        .get()
                        .addOnSuccessListener { sessionsSnapshot ->

                            remainingCourses--

                            sessionsSnapshot.documents.forEach { session ->

                                remainingAttendanceQueries++

                                val lectureTitle =
                                    session.getString("lectureTitle")
                                        ?: "Lecture"

                                session.reference
                                    .collection("attendance")
                                    .get()
                                    .addOnSuccessListener { attendanceSnapshot ->

                                        val students =
                                            attendanceSnapshot.documents.map { document ->

                                                val timestamp =
                                                    document.getTimestamp("createdAt")
                                                        ?.toDate()

                                                StudentAttendance(
                                                    studentId = document.getString("studentId")
                                                        ?: document.id,
                                                    name = document.getString("studentName")
                                                        ?: "Student",
                                                    present = true,
                                                    recordedAt = timestamp?.let {
                                                        SimpleDateFormat(
                                                            "hh:mm a",
                                                            Locale.getDefault()
                                                        ).format(it)
                                                    } ?: ""
                                                )
                                            }

                                        loadedGroups.add(
                                            CourseAttendanceGroup(
                                                sessionId = session.id,
                                                courseName = courseName,
                                                lectureTitle = lectureTitle,
                                                students = students
                                            )
                                        )

                                        groups = loadedGroups
                                            .sortedByDescending { group ->
                                                sessionsSnapshot.documents
                                                    .find { it.id == group.sessionId }
                                                    ?.getTimestamp("createdAt")
                                                    ?.toDate()?.time ?: 0L
                                            }

                                        remainingAttendanceQueries--

                                        if (
                                            remainingCourses == 0 &&
                                            remainingAttendanceQueries == 0
                                        ) {
                                            isLoading = false
                                        }
                                    }
                                    .addOnFailureListener { error ->
                                        Log.e("AttendanceRoute", "Failed to load sessions", error)

                                        errorMessage = error.localizedMessage ?: "Failed to load sessions."

                                        remainingCourses--

                                        if (
                                            remainingCourses == 0 &&
                                            remainingAttendanceQueries == 0
                                        ) {
                                            isLoading = false
                                        }
                                    }
                            }

                            if (
                                remainingCourses == 0 &&
                                remainingAttendanceQueries == 0
                            ) {
                                isLoading = false
                            }
                        }
                        .addOnFailureListener { error ->
                            Log.e("AttendanceRoute", "Failed to load attendance records", error)

                            errorMessage = error.localizedMessage
                                ?: "Failed to load attendance records."

                            remainingAttendanceQueries--

                            if (
                                remainingCourses == 0 &&
                                remainingAttendanceQueries == 0
                            ) {
                                isLoading = false
                            }
                        }
                }
            }
            .addOnFailureListener { error ->
                Log.e("AttendanceRoute", "Failed to load courses", error)
                errorMessage = error.localizedMessage ?: "Failed to load courses."
                isLoading = false
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFCFCFD))
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF10294F)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Text(
                    text = "Attendance",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF10294F)
                )

                Text(
                    text = "All courses attendance records",
                    fontSize = 13.sp,
                    color = Color(0xFF626978)
                )
            }
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF10294F)
                    )
                }
            }

            errorMessage.isNotBlank() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage,
                        color = Color.Red
                    )
                }
            }

            groups.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No attendance records found yet.",
                        color = Color(0xFF626978),
                        fontSize = 16.sp
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Attendance Records",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10294F)
                        )
                    }

                    items(
                        items = groups,
                        key = { it.sessionId }
                    ) { group ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    text = group.courseName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF10294F)
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = group.lectureTitle,
                                    fontSize = 14.sp,
                                    color = Color(0xFF626978)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Color(0xFFF0F4FA),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .padding(12.dp),
                                    horizontalArrangement =
                                        Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Present Students",
                                        color = Color(0xFF10294F),
                                        fontWeight = FontWeight.Medium
                                    )

                                    Text(
                                        text = group.students.size.toString(),
                                        color = Color(0xFF10294F),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                if (group.students.isEmpty()) {
                                    Text(
                                        text = "No students recorded for this lecture.",
                                        color = Color(0xFF626978),
                                        fontSize = 13.sp
                                    )
                                } else {
                                    group.students.forEach { student ->

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            verticalAlignment =
                                                Alignment.CenterVertically
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = student.name,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF10294F),
                                                    fontSize = 14.sp
                                                )

                                                Text(
                                                    text = "ID: ${student.studentId}",
                                                    color = Color(0xFF626978),
                                                    fontSize = 12.sp
                                                )

                                                if (student.recordedAt.isNotBlank()) {
                                                    Text(
                                                        text = student.recordedAt,
                                                        color = Color(0xFF8A909B),
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }

                                            Surface(
                                                color = Color(0xFFE6F5EC),
                                                shape = RoundedCornerShape(20.dp)
                                            ) {
                                                Text(
                                                    text = "Present",
                                                    color = Color(0xFF23834B),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(
                                                        horizontal = 10.dp,
                                                        vertical = 6.dp
                                                    )
                                                )
                                            }
                                        }

                                        HorizontalDivider(
                                            color = Color(0xFFE1E5EB)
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
}
