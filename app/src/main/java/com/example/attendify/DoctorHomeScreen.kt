
package com.example.attendify

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DrNavy = Color(0xFF10294F)
private val DrBackground = Color(0xFFFCFCFD)
private val DrGray = Color(0xFF626978)

data class DoctorCourseItem(
    val id: String,
    val name: String,
    val semester: String,
    val totalLectures: Int = 0,
    val completedLectures: Int = 0
)
@Composable
fun DoctorHomeScreen(
    doctorName: String,
    courses: List<DoctorCourseItem>,
    studentsCount: Int,
    activeSessions: Int,
    onCourseClick: (DoctorCourseItem) -> Unit,
    onCreateSession: () -> Unit,
    onHomeClick: () -> Unit,

    onAttendanceClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DrBackground)
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Icon(
                    Icons.Filled.Notifications,
                    contentDescription = "Notifications",
                    tint = DrNavy
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Good morning,\nDr. $doctorName 👋",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = DrNavy
            )

            Text(
                text = "Manage your classes and sessions",
                color = DrGray
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    Icons.Filled.Code,
                    courses.size.toString(),
                    "Courses",
                    Modifier.weight(1f)
                )

                StatCard(
                    Icons.Filled.People,
                    studentsCount.toString(),
                    "Students",
                    Modifier.weight(1f)
                )

                StatCard(
                    Icons.Filled.PlayArrow,
                    activeSessions.toString(),
                    "Active Sessions",
                    Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Your Courses",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DrNavy
            )

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(courses) { course ->
                    DoctorCourseCard(
                        course = course,
                        onClick = { onCourseClick(course) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onCreateSession,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DrNavy
                )
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = null,
                    tint = Color.White
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    "Create Session",
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }

        NavigationBar(
            containerColor = Color.White
        ) {

            NavigationBarItem(
                selected = selectedTab == 0,
                onClick = {
                    selectedTab = 0
                    onHomeClick()
                },
                icon = {
                    Icon(Icons.Default.Home, contentDescription = "Home")
                },
                label = {
                    Text("Home")
                }
            )


            NavigationBarItem(
                selected = selectedTab == 1,
                onClick = {
                    selectedTab = 1
                    onAttendanceClick()
                },
                icon = {
                    Icon(Icons.Default.Schedule, contentDescription = "Attendance")
                },
                label = {
                    Text("Attendance")
                }
            )

            NavigationBarItem(
                selected = selectedTab == 2,
                onClick = {
                    selectedTab = 2
                    onProfileClick()
                },
                icon = {
                    Icon(Icons.Default.Person, contentDescription = "Profile")
                },
                label = {
                    Text("Profile")
                }
            )
        }
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = DrNavy,
                modifier = Modifier.size(28.dp)
            )

            Spacer(Modifier.height(6.dp))

            Text(
                value,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = DrNavy
            )

            Text(
                label,
                fontSize = 12.sp,
                color = DrGray
            )
        }
    }
}

@Composable
private fun DoctorCourseCard(
    course: DoctorCourseItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        DrNavy,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Code,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    course.name,
                    fontWeight = FontWeight.Bold,
                    color = DrNavy
                )

                Text(
                    course.semester,
                    fontSize = 13.sp,
                    color = DrGray
                )

                Spacer(Modifier.height(8.dp))

                val remainingLectures =
                    (course.totalLectures - course.completedLectures).coerceAtLeast(0)

                val progress = if (course.totalLectures > 0) {
                    (course.completedLectures.toFloat() / course.totalLectures).coerceIn(0f, 1f)
                } else {
                    0f
                }

                Text(
                    "Completed: ${course.completedLectures} / ${course.totalLectures}",
                    fontSize = 12.sp,
                    color = DrGray
                )

                Text(
                    "Remaining: $remainingLectures",
                    fontSize = 12.sp,
                    color = DrNavy,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(6.dp))

                androidx.compose.material3.LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = DrNavy,
                    trackColor = Color(0xFFE1E5EB)
                )
            }

            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = DrNavy
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DoctorHomeScreenPreview() {
    DoctorHomeScreen(
        doctorName = "Ahmed",
        courses = listOf(
            DoctorCourseItem("c1", "Mobile Development", "Spring 2025"),
            DoctorCourseItem("c2", "Database Systems", "Spring 2025"),
            DoctorCourseItem("c3", "Algorithms", "Spring 2025")
        ),
        studentsCount = 32,
        activeSessions = 2,
        onCourseClick = {},
        onCreateSession = {},
        onHomeClick = {},
        onAttendanceClick = {},
        onProfileClick = {}
    )
}
