
package com.example.attendify

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class DoctorCourseOption(
    val id: String,
    val name: String
)

@Composable
fun SelectCourseScreen(
    onCourseSelected: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val currentUser = FirebaseAuth.getInstance().currentUser

    var courses by remember { mutableStateOf<List<DoctorCourseOption>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    DisposableEffect(currentUser?.uid) {
        if (currentUser == null) {
            loading = false
            errorMessage = "Please sign in first"
            onDispose { }
        } else {
            val listener = db.collection("courses")
                .whereEqualTo("teacherId", currentUser.uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        loading = false
                        errorMessage = error.localizedMessage ?: "Could not load courses"
                    } else {
                        courses = snapshot?.documents?.map { document ->
                            DoctorCourseOption(
                                id = document.id,
                                name = document.getString("courseName") ?: "Unnamed Course"
                            )
                        } ?: emptyList()

                        loading = false
                        errorMessage = ""
                    }
                }

            onDispose { listener.remove() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }

        Text(
            text = "Select Course",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF10294F)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Choose the course for which you want to generate attendance QR.",
            color = Color(0xFF626978)
        )

        Spacer(modifier = Modifier.height(20.dp))

        when {
            loading -> {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            errorMessage.isNotBlank() -> {
                Text(errorMessage, color = MaterialTheme.colorScheme.error)
            }

            courses.isEmpty() -> {
                Text(
                    "No courses assigned to you yet.",
                    color = Color(0xFF626978)
                )
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(courses, key = { it.id }) { course ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCourseSelected(course.id, course.name)
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFF3F5F8)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp)
                            ) {
                                Text(
                                    text = course.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF10294F)
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "Tap to generate QR",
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
