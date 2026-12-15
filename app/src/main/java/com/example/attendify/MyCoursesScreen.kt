
package com.example.attendify

import androidx.compose.foundation.background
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

data class MyCourseItem(
    val id: String,
    val courseName: String,
    val teacherName: String
)

@Composable
fun MyCoursesScreen(
    onBackClick: () -> Unit
) {
    val db = FirebaseFirestore.getInstance()
    val userId = FirebaseAuth.getInstance().currentUser?.uid

    var courses by remember { mutableStateOf<List<MyCourseItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    LaunchedEffect(userId) {
        if (userId == null) {
            loading = false
            errorMessage = "Please login first"
            return@LaunchedEffect
        }

        db.collection("enrollments")
            .whereEqualTo("studentId", userId)
            .get()
            .addOnSuccessListener { result ->

                if (result.isEmpty) {
                    courses = emptyList()
                    loading = false
                } else {
                    val loadedCourses = mutableListOf<MyCourseItem>()
                    var completed = 0

                    result.documents.forEach { enrollment ->

                        val courseId = enrollment.getString("courseId") ?: ""
                        val courseName = enrollment.getString("courseName") ?: "Unknown Course"

                        db.collection("courses")
                            .document(courseId)
                            .get()
                            .addOnSuccessListener { courseDocument ->

                                val teacherName =
                                    courseDocument.getString("teacherName") ?: "Not specified"

                                loadedCourses.add(
                                    MyCourseItem(
                                        id = courseId,
                                        courseName = courseName,
                                        teacherName = teacherName
                                    )
                                )

                                completed++

                                if (completed == result.size()) {
                                    courses = loadedCourses.toList()
                                    loading = false
                                }
                            }
                            .addOnFailureListener {
                                completed++

                                if (completed == result.size()) {
                                    courses = loadedCourses.toList()
                                    loading = false
                                }
                            }
                    }
                }
            }
            .addOnFailureListener {
                errorMessage = it.message ?: "Failed to load courses"
                loading = false
            }
    }

    val navy = Color(0xFF10294F)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6FB))
            .padding(20.dp)
    ) {

        TextButton(onClick = onBackClick) {
            Text(
                text = "← Back",
                color = navy,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "My Courses",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = navy
        )

        Text(
            text = "Your enrolled courses",
            fontSize = 14.sp,
            color = Color(0xFF626978)
        )

        Spacer(modifier = Modifier.height(24.dp))

        when {
            loading -> {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = navy)
                }
            }

            errorMessage.isNotEmpty() -> {
                Text(
                    text = errorMessage,
                    color = Color.Red
                )
            }

            courses.isEmpty() -> {
                Text(
                    text = "You are not enrolled in any courses yet.",
                    color = Color(0xFF626978)
                )
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(courses) { course ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(3.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp)
                            ) {
                                Text(
                                    text = course.courseName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = navy
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Doctor: ${course.teacherName}",
                                    fontSize = 14.sp,
                                    color = Color(0xFF626978)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
