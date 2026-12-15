
package com.example.attendify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class StudentAttendance(
    val studentId: String,
    val name: String,
    val present: Boolean,
    val recordedAt: String = ""
)

private val Navy = Color(0xFF0F1F4B)
private val ScreenBg = Color(0xFFF4F6FB)
private val Green = Color(0xFF2E9E6B)
private val LightGreen = Color(0xFFE3F5EC)
private val Avatar = Color(0xFFDDE3F3)

@Composable
fun AttendanceListScreen(
    courseName: String,
    lectureTitle: String,
    students: List<StudentAttendance>,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    val filtered = students.filter {
        it.name.contains(query.trim(), ignoreCase = true) ||
                it.studentId.contains(query.trim(), ignoreCase = true)
    }

    val presentCount = students.count { it.present }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .padding(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Back",
                    tint = Navy,
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                "Attendance List",
                color = Navy,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    courseName,
                    color = Navy,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    lectureTitle,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        SummaryCard(
            icon = Icons.Filled.CheckCircle,
            count = presentCount,
            label = "Present Students",
            color = Green,
            background = LightGreen,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search by name or student ID...") },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null)
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (students.isEmpty())
                        "No students have registered attendance yet."
                    else
                        "No matching students found.",
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.studentId }) { student ->
                    StudentRow(student)
                    HorizontalDivider(color = Avatar)
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    icon: ImageVector,
    count: Int,
    label: String,
    color: Color,
    background: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(32.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column {
                Text(
                    "$count",
                    color = Navy,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(label, color = Navy, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun StudentRow(student: StudentAttendance) {
    val initials = student.name.trim()
        .split(Regex("\\s+"))
        .take(2)
        .joinToString("") { it.take(1).uppercase() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(Avatar, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                initials,
                color = Navy,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                student.name,
                color = Navy,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                "ID: ${student.studentId}",
                color = Color.Gray,
                fontSize = 12.sp
            )

            if (student.recordedAt.isNotBlank()) {
                Text(
                    student.recordedAt,
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
        }

        Text(
            "Present",
            color = Green,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .background(LightGreen, CircleShape)
                .padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}
