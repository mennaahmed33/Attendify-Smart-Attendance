
package com.example.attendify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Cancel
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class StudentAttendance(
    val studentId: String,
    val name: String,
    val present: Boolean
)

// Colors from the design system
private val Navy = Color(0xFF0F1F4B)
private val ScreenBg = Color(0xFFF4F6FB)
private val Green = Color(0xFF2E9E6B)
private val LightGreen = Color(0xFFE3F5EC)
private val Red = Color(0xFFD64545)
private val LightRed = Color(0xFFFCE8E8)
private val Avatar = Color(0xFFDDE3F3)

@Composable
fun AttendanceListScreen(
    courseName: String,
    lectureTitle: String,
    students: List<StudentAttendance>,
    onBack: () -> Unit
) {
    // Local UI state for the search field
    var query by remember { mutableStateOf("") }

    val filtered = students.filter { it.name.contains(query.trim(), ignoreCase = true) }
    val presentCount = students.count { it.present }
    val absentCount = students.size - presentCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .padding(16.dp)
    ) {
        // Header: back arrow + centered title
        Box(modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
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

        // Course card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Text(
                "$courseName\n$lectureTitle",
                color = Navy,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        // Present / Absent summary
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryCard(Icons.Filled.CheckCircle, presentCount, "Present",
                Green, LightGreen, Modifier.weight(1f))
            SummaryCard(Icons.Filled.Cancel, absentCount, "Absent",
                Red, LightRed, Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search student...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        // Student list takes the remaining space
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(filtered, key = { it.studentId }) { student ->
                StudentRow(student)
                HorizontalDivider(color = Avatar)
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
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("$count", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(label, color = Navy, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun StudentRow(student: StudentAttendance) {
    // First letters of the first two words
    val initials = student.name.trim()
        .split(Regex("\\s+"))
        .take(2)
        .joinToString("") { it.take(1).uppercase() }

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(Avatar, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(initials, color = Navy, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Spacer(Modifier.width(12.dp))
        Text(student.name, color = Navy, modifier = Modifier.weight(1f))

        // Status badge
        Text(
            text = if (student.present) "Present" else "Absent",
            color = if (student.present) Green else Red,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .background(if (student.present) LightGreen else LightRed, CircleShape)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AttendanceListPreview() {
    val names = listOf(
        "Sarah Ahmed", "Mohamed Khaled", "Nour Saber",
        "Ali Ahmed", "Mariam Ali", "Omar Mohamed"
    )
    // 32 fake students: 28 present, 4 absent
    val students = List(32) { i ->
        StudentAttendance(
            studentId = "$i",
            name = names.getOrElse(i) { "Student ${i + 1}" },
            present = i !in listOf(3, 5, 10, 20)
        )
    }
    AttendanceListScreen(
        courseName = "Mobile Development",
        lectureTitle = "Lecture 05 - Apr 24, 2025",
        students = students,
        onBack = {}
    )
}
