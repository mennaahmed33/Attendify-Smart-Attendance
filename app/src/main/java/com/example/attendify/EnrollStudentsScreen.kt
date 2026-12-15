
package com.example.attendify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

private val EnrollNavy = Color(0xFF10294F)

data class EnrollCourse(
    val id: String,
    val name: String,
    val teacherId: String
)

data class EnrollStudent(
    val id: String,
    val name: String,
    val email: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnrollStudentsScreen(
    onBackClick: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }

    var courses by remember { mutableStateOf<List<EnrollCourse>>(emptyList()) }
    var students by remember { mutableStateOf<List<EnrollStudent>>(emptyList()) }

    var selectedCourse by remember { mutableStateOf<EnrollCourse?>(null) }
    var selectedStudent by remember { mutableStateOf<EnrollStudent?>(null) }

    var courseExpanded by remember { mutableStateOf(false) }
    var studentExpanded by remember { mutableStateOf(false) }

    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    fun loadData() {
        loading = true
        message = ""

        db.collection("courses").get()
            .addOnSuccessListener { result ->
                courses = result.documents.map { document ->
                    EnrollCourse(
                        id = document.id,
                        name = document.getString("courseName") ?: "Unnamed Course",
                        teacherId = document.getString("teacherId") ?: ""
                    )
                }

                db.collection("users")
                    .whereEqualTo("role", "student")
                    .get()
                    .addOnSuccessListener { userResult ->
                        students = userResult.documents.map { document ->
                            EnrollStudent(
                                id = document.id,
                                name = document.getString("fullName")
                                    ?: document.getString("name")
                                    ?: "Unknown",
                                email = document.getString("email") ?: ""
                            )
                        }

                        loading = false
                    }
                    .addOnFailureListener {
                        loading = false
                        message = it.message ?: "Failed to load students."
                    }
            }
            .addOnFailureListener {
                loading = false
                message = it.message ?: "Failed to load courses."
            }
    }

    LaunchedEffect(Unit) {
        loadData()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFCFCFD))
            .padding(20.dp)
    ) {
        TextButton(onClick = onBackClick) {
            Text("← Back", color = EnrollNavy)
        }

        Spacer(Modifier.height(15.dp))

        Text(
            "Enroll Students",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = EnrollNavy
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Assign students to their courses.",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(22.dp))

        if (loading) {
            CircularProgressIndicator(color = EnrollNavy)
        } else {
            Text("Select Course", fontWeight = FontWeight.SemiBold, color = EnrollNavy)

            Spacer(Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = courseExpanded,
                onExpandedChange = { courseExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedCourse?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("Choose a course") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(courseExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = courseExpanded,
                    onDismissRequest = { courseExpanded = false }
                ) {
                    courses.forEach { course ->
                        DropdownMenuItem(
                            text = { Text(course.name) },
                            onClick = {
                                selectedCourse = course
                                courseExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Text("Select Student", fontWeight = FontWeight.SemiBold, color = EnrollNavy)

            Spacer(Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = studentExpanded,
                onExpandedChange = { studentExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedStudent?.let {
                        if (it.email.isNotBlank()) "${it.name} (${it.email})"
                        else it.name
                    } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("Choose a student") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(studentExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = studentExpanded,
                    onDismissRequest = { studentExpanded = false }
                ) {
                    students.forEach { student ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(student.name)
                                    if (student.email.isNotBlank()) {
                                        Text(student.email, fontSize = 12.sp, color = Color.Gray)
                                    }
                                }
                            },
                            onClick = {
                                selectedStudent = student
                                studentExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(25.dp))

            Button(
                onClick = {
                    val course = selectedCourse
                    val student = selectedStudent

                    if (course == null || student == null) {
                        message = "Please select a course and a student."
                        return@Button
                    }

                    if (course.teacherId.isBlank()) {
                        message = "This course has no assigned teacher."
                        return@Button
                    }

                    saving = true
                    message = ""

                    val enrollmentId = "${course.id}_${student.id}"
                    val enrollmentRef = db.collection("enrollments")
                        .document(enrollmentId)

                    enrollmentRef.get()
                        .addOnSuccessListener { existing ->
                            if (existing.exists()) {
                                saving = false
                                message = "Student is already enrolled in this course."
                            } else {
                                val data = hashMapOf(
                                    "courseId" to course.id,
                                    "courseName" to course.name,
                                    "teacherId" to course.teacherId,
                                    "studentId" to student.id,
                                    "studentName" to student.name,
                                    "enrolledAt" to FieldValue.serverTimestamp()
                                )

                                enrollmentRef.set(data)
                                    .addOnSuccessListener {
                                        saving = false
                                        message = "Student enrolled successfully!"
                                        selectedStudent = null
                                        selectedCourse = null
                                    }
                                    .addOnFailureListener {
                                        saving = false
                                        message = it.message ?: "Failed to enroll student."
                                    }
                            }
                        }
                        .addOnFailureListener {
                            saving = false
                            message = it.message ?: "Failed to check enrollment."
                        }
                },
                enabled = !saving && !loading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = EnrollNavy),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (saving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White
                    )
                } else {
                    Text("Enroll Student")
                }
            }
        }

        Spacer(Modifier.height(15.dp))

        if (message.isNotBlank()) {
            Text(
                message,
                color = if (
                    message.contains("successfully") ||
                    message.contains("already enrolled")
                ) Color(0xFF2E9E6B) else Color.Red,
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(12.dp))

        TextButton(onClick = { loadData() }) {
            Text("Refresh Data", color = EnrollNavy)
        }
    }
}
