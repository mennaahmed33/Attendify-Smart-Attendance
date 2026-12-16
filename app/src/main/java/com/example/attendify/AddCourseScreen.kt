
package com.example.attendify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

private val CourseNavy = Color(0xFF10294F)

data class TeacherOption(
    val id: String,
    val name: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCourseScreen(onBackClick: () -> Unit) {

    val db = remember { FirebaseFirestore.getInstance() }

    var courseName by remember { mutableStateOf("") }
    var totalLectures by remember { mutableStateOf("") }
    var teachers by remember { mutableStateOf<List<TeacherOption>>(emptyList()) }
    var selectedTeacher by remember { mutableStateOf<TeacherOption?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var loadingTeachers by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        db.collection("users")
            .whereEqualTo("role", "doctor")
            .get()
            .addOnSuccessListener { result ->
                teachers = result.documents.map { document ->
                    TeacherOption(
                        id = document.id,
                        name = document.getString("fullName")
                            ?: document.getString("name")
                            ?: "Unknown"
                    )
                }
                loadingTeachers = false
                loadError = ""
            }
            .addOnFailureListener { exception ->
                loadingTeachers = false
                loadError = exception.message ?: "Unknown Firestore error"
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFCFCFD))
            .padding(20.dp)
    ) {
        TextButton(onClick = onBackClick) {
            Text("← Back", color = CourseNavy)
        }

        Spacer(Modifier.height(15.dp))

        Text(
            "Add New Course",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = CourseNavy
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Enter course details and assign a teacher.",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(28.dp))

        Text("Course Name", fontWeight = FontWeight.SemiBold, color = CourseNavy)

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = courseName,
            onValueChange = { courseName = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter course name") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.height(20.dp))
        Text(
            "Total Lectures",
            fontWeight = FontWeight.SemiBold,
            color = CourseNavy
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = totalLectures,
            onValueChange = { value ->
                if (value.all { it.isDigit() }) {
                    totalLectures = value
                }
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter total lectures") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.height(20.dp))

        Text("Assign Teacher", fontWeight = FontWeight.SemiBold, color = CourseNavy)

        Spacer(Modifier.height(8.dp))

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedTeacher?.name ?: "",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                placeholder = {
                    Text(
                        when {
                            loadingTeachers -> "Loading teachers..."
                            loadError.isNotBlank() -> "Failed to load teachers"
                            else -> "Select a teacher"
                        }
                    )
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                },
                shape = RoundedCornerShape(12.dp)
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                teachers.forEach { teacher ->
                    DropdownMenuItem(
                        text = { Text(teacher.name) },
                        onClick = {
                            selectedTeacher = teacher
                            expanded = false
                        }
                    )
                }
            }
        }

        if (loadingTeachers) {
            Spacer(Modifier.height(8.dp))
            Text("Loading teachers...", color = Color.Gray)
        }

        if (loadError.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Firestore error: $loadError",
                color = Color.Red,
                fontSize = 12.sp
            )
        } else if (!loadingTeachers && teachers.isEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                "No teachers found in users collection.",
                color = Color.Red,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(25.dp))

        Button(
            onClick = {
                if (courseName.isBlank()) {
                    message = "Please enter the course name."
                    isError = true
                } else if (totalLectures.isBlank() || totalLectures.toIntOrNull() == null || totalLectures.toInt() <= 0) {
                    message = "Please enter a valid number of lectures."
                    isError = true
                } else if (selectedTeacher == null) {
                    message = "Please select a teacher."
                    isError = true
                } else {
                    saving = true
                    message = ""

                    val courseData = hashMapOf(
                        "courseName" to courseName.trim(),
                        "totalLectures" to totalLectures.toInt(),
                        "completedLectures" to 0,
                        "teacherId" to selectedTeacher!!.id,
                        "teacherName" to selectedTeacher!!.name,
                        "createdAt" to FieldValue.serverTimestamp()
                    )

                    db.collection("courses")
                        .add(courseData)
                        .addOnSuccessListener {
                            saving = false
                            message = "Course added successfully!"
                            isError = false
                            courseName = ""
                            selectedTeacher = null
                        }
                        .addOnFailureListener { exception ->
                            saving = false
                            message = exception.message ?: "Failed to add course."
                            isError = true
                        }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !saving && !loadingTeachers && loadError.isBlank(),
            colors = ButtonDefaults.buttonColors(
                containerColor = CourseNavy
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (saving) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Save Course", fontSize = 16.sp)
            }
        }

        if (message.isNotBlank()) {
            Spacer(Modifier.height(15.dp))
            Text(
                message,
                color = if (isError) Color.Red else Color(0xFF2E9E6B),
                fontSize = 14.sp
            )
        }
    }
}
