
package com.example.attendify

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AdminNavy = Color(0xFF10294F)
private val AdminBackground = Color(0xFFF4F6FB)

@Composable
fun AdminDashboardScreen(
    onAddCourseClick: () -> Unit,
    onManageCoursesClick: () -> Unit,
    onManageUsersClick: () -> Unit,
    onEnrollStudentsClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Attendify",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdminNavy
                )
                Text(
                    "Developer Dashboard",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            TextButton(onClick = onLogoutClick) {
                Text(
                    "Logout",
                    color = Color(0xFFB3261E),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(30.dp))

        Text(
            "Welcome, Admin!",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = AdminNavy
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Manage courses, teachers and students.",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(25.dp))

        AdminOptionCard(
            title = "Add New Course",
            description = "Create a new course in Attendify.",
            onClick = onAddCourseClick
        )

        Spacer(Modifier.height(15.dp))

        AdminOptionCard(
            title = "Manage Courses",
            description = "View and edit existing courses.",
            onClick = onManageCoursesClick
        )

        Spacer(Modifier.height(15.dp))

        AdminOptionCard(
            title = "Manage Teachers & Students",
            description = "Manage user roles and accounts.",
            onClick = onManageUsersClick
        )

        Spacer(Modifier.height(15.dp))

        AdminOptionCard(
            title = "Enroll Students",
            description = "Assign students to their courses.",
            onClick = onEnrollStudentsClick
        )
    }
}


@Composable
private fun AdminOptionCard(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF10294F)
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = description,
                fontSize = 13.sp,
                color = Color(0xFF626978)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Open →",
                color = Color(0xFF168052),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}
