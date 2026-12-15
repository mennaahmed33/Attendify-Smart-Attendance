
package com.example.attendify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

private val ManageNavy = Color(0xFF10294F)

data class CourseItem(
    val id: String,
    val name: String,
    val teacherName: String
)

@Composable
fun ManageCoursesScreen(onBackClick: () -> Unit) {

    val db = remember { FirebaseFirestore.getInstance() }

    var courses by remember { mutableStateOf<List<CourseItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("") }
    var deletingId by remember { mutableStateOf<String?>(null) }

    fun loadCourses() {
        loading = true
        message = ""

        db.collection("courses")
            .get()
            .addOnSuccessListener { result ->
                courses = result.documents.map { document ->
                    CourseItem(
                        id = document.id,
                        name = document.getString("courseName") ?: "Unnamed Course",
                        teacherName = document.getString("teacherName") ?: "Not Assigned"
                    )
                }
                loading = false
            }
            .addOnFailureListener { exception ->
                loading = false
                message = exception.message ?: "Failed to load courses."
            }
    }

    LaunchedEffect(Unit) {
        loadCourses()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFCFCFD))
            .padding(20.dp)
    ) {

        TextButton(onClick = onBackClick) {
            Text("← Back", color = ManageNavy)
        }

        Spacer(Modifier.height(15.dp))

        Text(
            "Manage Courses",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = ManageNavy
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "View and manage all Attendify courses.",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = { loadCourses() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = ManageNavy
            )
        ) {
            Text("Refresh Courses")
        }

        Spacer(Modifier.height(15.dp))

        if (loading) {
            CircularProgressIndicator()
        } else if (courses.isEmpty() && message.isBlank()) {
            Text("No courses added yet.", color = Color.Gray)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(courses, key = { it.id }) { course ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(15.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                course.name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = ManageNavy
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                "Teacher: ${course.teacherName}",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )

                            Spacer(Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    deletingId = course.id

                                    db.collection("courses")
                                        .document(course.id)
                                        .delete()
                                        .addOnSuccessListener {
                                            courses = courses.filter {
                                                it.id != course.id
                                            }
                                            deletingId = null
                                            message = "Course deleted successfully."
                                        }
                                        .addOnFailureListener { exception ->
                                            deletingId = null
                                            message = exception.message
                                                ?: "Failed to delete course."
                                        }
                                },
                                enabled = deletingId != course.id,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFC62828)
                                )
                            ) {
                                if (deletingId == course.id) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.White
                                    )
                                } else {
                                    Text("Delete Course")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (message.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                message,
                color = if (message.contains("successfully")) {
                    Color(0xFF2E9E6B)
                } else {
                    Color.Red
                },
                fontSize = 13.sp
            )
        }
    }
}
