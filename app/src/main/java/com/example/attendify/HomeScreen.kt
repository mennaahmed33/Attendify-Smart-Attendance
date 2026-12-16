
package com.example.attendify

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.MenuBook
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
import com.google.firebase.firestore.ListenerRegistration

private val HomeNavy = Color(0xFF10294F)
private val HomeBackground = Color(0xFFFCFCFD)
private val HomeGray = Color(0xFF626978)

private data class CourseAttendance(
    val courseId: String,
    val courseName: String,
    val totalSessions: Int = 0,
    val attendedSessions: Set<String> = emptySet()
)


@Composable
fun HomeScreen(
    userRole: String,
    onAttendanceClick: () -> Unit,
    onScanClick: () -> Unit,
    onGenerateQrClick: () -> Unit,
    onMyCoursesClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    var selectedTab by remember { mutableIntStateOf(0) }

    val isDoctor = userRole == "doctor"
    val userId = FirebaseAuth.getInstance().currentUser?.uid

    val courseStats = remember {
        mutableStateMapOf<String, CourseAttendance>()
    }

    DisposableEffect(userId, isDoctor) {

        if (userId == null || isDoctor) {
            onDispose { }
        } else {

            val db = FirebaseFirestore.getInstance()
            val registrations =
                mutableMapOf<String, ListenerRegistration>()

            fun removeListeners(prefix: String) {
                val keys = registrations.keys.filter {
                    it.startsWith(prefix)
                }

                keys.forEach { key ->
                    registrations.remove(key)?.remove()
                }
            }

            val enrollmentListener =
                db.

                collection("enrollments")
                    .whereEqualTo("studentId", userId)
                    .addSnapshotListener { enrollmentSnapshot, error ->

                        if (error != null) {
                            Log.e("AttendifyHome", "Enrollments error", error)
                            return@addSnapshotListener
                        }

                        if (enrollmentSnapshot == null) {
                            return@addSnapshotListener
                        }

                        val enrolledCourses =
                            enrollmentSnapshot.documents.mapNotNull { document ->

                                val courseId = document.getString("courseId")
                                val courseName = document.getString("courseName")

                                if (
                                    courseId.isNullOrBlank() ||
                                    courseName.isNullOrBlank()
                                ) {
                                    null
                                } else {
                                    CourseAttendance(
                                        courseId = courseId,
                                        courseName = courseName
                                    )
                                }
                            }

                        val currentCourseIds =
                            enrolledCourses.map { it.courseId }.toSet()

                        val oldCourseKeys =
                            registrations.keys.filter {
                                it.startsWith("sessions:")
                            }

                        oldCourseKeys.forEach { key ->
                            val oldCourseId = key.removePrefix("sessions:")

                            if (oldCourseId !in currentCourseIds) {
                                removeListeners("sessions:$oldCourseId")
                                removeListeners("attendance:$oldCourseId:")
                                courseStats.remove(oldCourseId)
                            }
                        }

                        enrolledCourses.forEach { course ->

                            courseStats[course.courseId] =
                                courseStats[course.courseId]?.copy(
                                    courseName = course.courseName
                                ) ?: course

                            val sessionListenerKey =
                                "sessions:${course.courseId}"

                            if (registrations.containsKey(sessionListenerKey)) {
                                return@forEach
                            }

                            val sessionListener =
                                db.collection("sessions")
                                    .whereEqualTo("courseId", course.courseId)
                                    .addSnapshotListener { sessionsSnapshot, sessionsError ->

                                        if (sessionsError != null) {
                                            Log.e(
                                                "AttendifyHome",
                                                "Sessions error",
                                                sessionsError
                                            )
                                            return@addSnapshotListener
                                        }

                                        if (sessionsSnapshot == null) {
                                            return@addSnapshotListener
                                        }

                                        val sessions = sessionsSnapshot.documents.filter { session ->
                                            session.getBoolean("lectureCompleted") == true ||
                                                    session.getTimestamp("endedAt") != null
                                        }
                                        Log.d("AttendifyHome", "Course ID: ${course.courseId}")
                                        Log.d("AttendifyHome", "All Sessions: ${sessionsSnapshot.size()}")
                                        Log.d("AttendifyHome", "Completed Sessions: ${sessions.size}")

                                        courseStats[course.courseId] =
                                            CourseAttendance(
                                                courseId = course.courseId,
                                                courseName = course.courseName,
                                                totalSessions = sessions.size,
                                                attendedSessions = emptySet()
                                            )

                                        removeListeners(
                                            "attendance:${course.courseId}:"
                                        )

                                        sessions.forEach { session ->

                                            val attendanceKey =
                                                "attendance:${course.courseId}:${session.id}"

                                            val attendanceListener =
                                                session.reference
                                                    .collection("attendance")
                                                    .document(userId)
                                                    .addSnapshotListener { attendanceDocument, attendanceError ->

                                                        if (attendanceError != null) {
                                                            Log.e(
                                                                "AttendifyHome",
                                                                "Attendance error",
                                                                attendanceError
                                                            )
                                                            return@addSnapshotListener
                                                        }

                                                        val currentStats =
                                                            courseStats[course.courseId]
                                                                ?: return@addSnapshotListener

                                                        val attended =
                                                            attendanceDocument?.exists() == true &&
                                                                    attendanceDocument.getString("status") == "present"

                                                        val updatedSet =
                                                            currentStats.attendedSessions.toMutableSet()

                                                        if (attended) {
                                                            updatedSet.add(session.id)
                                                        } else {
                                                            updatedSet.remove(session.id)
                                                        }

                                                        courseStats[course.courseId] =
                                                            currentStats.copy(
                                                                attendedSessions = updatedSet
                                                            )
                                                    }

                                            registrations[attendanceKey] =
                                                attendanceListener
                                        }
                                    }

                            registrations[sessionListenerKey] = sessionListener
                        }
                    }

            registrations["enrollments"] = enrollmentListener

            onDispose {
                registrations.values.forEach {
                    it.remove()
                }
                registrations.clear()
                courseStats.clear()
            }
        }
    }

    val subjects = courseStats.values.toList()

    val totalLectures = subjects.sumOf {
        it.totalSessions
    }

    val attendedLectures = subjects.sumOf {
        it.attendedSessions.size
    }

    val attendancePercentage =
        if (totalLectures > 0) {
            attendedLectures * 100 / totalLectures
        } else {
            0
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomeBackground)
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
        ) {

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Welcome back to Attendify",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = HomeNavy
            )

            if (!isDoctor) {

                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = "Your Attendance",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = HomeNavy
                )

                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = HomeNavy
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(22.dp)
                    ) {

                        Text(
                            text = "Overall Attendance",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            verticalAlignment = Alignment.Bottom
                        ) {

                            Text(
                                text = "$attendancePercentage%",
                                color = Color.White,
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "$attendedLectures of $totalLectures lectures attended",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 13.sp,
                                modifier = Modifier.padding(bottom = 7.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        LinearProgressIndicator(
                            progress = {
                                attendancePercentage / 100f
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(9.dp),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.25f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }

            if (isDoctor) {

                Button(
                    onClick = onGenerateQrClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HomeNavy,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Generate QR Code",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

            } else {

                Button(
                    onClick = onScanClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HomeNavy,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Scan QR Code",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "My Subjects",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = HomeNavy
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (subjects.isEmpty()) {

                    Text(
                        text = "No enrolled subjects yet.",
                        fontSize = 14.sp,
                        color = HomeGray
                    )

                } else {

                    subjects.forEach { course ->

                        val attended = course.attendedSessions.size
                        val total = course.totalSessions

                        val percentage =
                            if (total > 0) {
                                attended * 100 / total
                            } else {
                                0
                            }

                        SubjectCard(
                            subject = course.courseName,
                            attendance = "$percentage%",
                            details = "$attended of $total lectures attended"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        NavigationBar(
            containerColor = Color.White
        ) {

            NavigationBarItem(
                selected = selectedTab == 0,
                onClick = {
                    selectedTab = 0
                },
                icon = {
                    Icon(
                        Icons.Default.Home,
                        contentDescription = "Home"
                    )
                },
                label = {
                    Text("Home")
                }
            )

            NavigationBarItem(
                selected = selectedTab == 1,
                onClick = {
                    selectedTab = 1
                    onMyCoursesClick()
                },
                icon = {
                    Icon(
                        Icons.Default.MenuBook,
                        contentDescription = "Subjects"
                    )
                },
                label = {
                    Text("Subjects")
                }
            )

            if (isDoctor) {

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = {
                        selectedTab = 2
                        onAttendanceClick()
                    },
                    icon = {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = "Attendance"
                        )
                    },
                    label = {
                        Text("Attendance")
                    }
                )
            }

            NavigationBarItem(
                selected = selectedTab == 3,
                onClick = {
                    selectedTab = 3
                    onProfileClick()
                },
                icon = {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Profile"
                    )
                },
                label = {
                    Text("Profile")
                }
            )


        }
    }
}

@Composable
fun SubjectCard(
    subject: String,
    attendance: String,
    details: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(45.dp)
                    .background(
                        Color(0xFFE9EDF5),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = null,
                    tint = HomeNavy
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = subject,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HomeNavy
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = details,
                    fontSize = 11.sp,
                    color = HomeGray
                )
            }

            Text(
                text = attendance,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = HomeNavy
            )
        }
    }
}
