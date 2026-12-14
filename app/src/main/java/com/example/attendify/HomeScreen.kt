
package com.example.attendify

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
import android.util.Log

private val HomeNavy = Color(0xFF10294F)
private val HomeBackground = Color(0xFFFCFCFD)
private val HomeGray = Color(0xFF626978)

@Composable
fun HomeScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showReports by remember { mutableStateOf(false) }
    if (showReports) {
        ReportsScreen(onBackClick = { showReports = false })
        return
    }

    var studentName by remember { mutableStateOf("Student") }
    var studentId by remember { mutableStateOf("") }
    var currentEmail by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        currentEmail = currentUser?.email ?: "No logged-in email"

        if (currentUser == null) {
            Log.e("AttendifyHome", "No logged-in user")
        } else {
            val userId = currentUser.uid

            Log.d("AttendifyHome", "User UID: $userId")

            FirebaseFirestore.getInstance()
                .collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { document ->

                    Log.d("AttendifyHome", "Document exists: ${document.exists()}")
                    Log.d("AttendifyHome", "Document data: ${document.data}")

                    if (document.exists()) {
                        studentName = document.getString("fullName") ?: "Student"
                        studentId = document.getString("studentId") ?: ""

                        Log.d("AttendifyHome", "Name: $studentName")
                    }
                }
                .addOnFailureListener { error ->
                    Log.e("AttendifyHome", "Firestore error", error)
                }
        }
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
                text = "Hello, $studentName!",
                fontSize = 35.sp,
                fontWeight = FontWeight.Bold,
                color = HomeNavy
            )
            Text(
                text = "Login Email: $currentEmail",
                fontSize = 14.sp,
                color = HomeGray
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Welcome back to Attendify",
                fontSize = 24.sp,
                color = HomeGray
            )
            if (studentId.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Student ID: $studentId",
                    fontSize = 14.sp,
                    color = HomeGray
                )
            }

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
                            text = "85%",
                            color = Color.White,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "Good progress!",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 7.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    LinearProgressIndicator(
                        progress = { 0.85f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "My Subjects",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = HomeNavy
            )

            Spacer(modifier = Modifier.height(14.dp))

            SubjectCard(
                subject = "Mobile Application Development",
                attendance = "90%",
                details = "18 of 20 lectures attended"
            )

            SubjectCard(
                subject = "Software Engineering",
                attendance = "85%",
                details = "17 of 20 lectures attended"
            )

            SubjectCard(
                subject = "Computer Architecture",
                attendance = "80%",
                details = "16 of 20 lectures attended"
            )

            SubjectCard(
                subject = "Algorithm Analysis",
                attendance = "75%",
                details = "15 of 20 lectures attended"
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        NavigationBar(
            containerColor = Color.White
        ) {
            NavigationBarItem(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                icon = {
                    Icon(Icons.Default.Home, contentDescription = "Home")
                },
                label = { Text("Home") },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = HomeNavy,
                    selectedTextColor = HomeNavy,
                    indicatorColor = Color(0xFFE9EDF5)
                )
            )

            NavigationBarItem(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                icon = {
                    Icon(Icons.Default.MenuBook, contentDescription = "Subjects")
                },
                label = { Text("Subjects") }
            )

            NavigationBarItem(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                icon = {
                    Icon(Icons.Default.Schedule, contentDescription = "Attendance")
                },
                label = { Text("Attendance") }
            )

            NavigationBarItem(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                icon = {
                    Icon(Icons.Default.Person, contentDescription = "Profile")
                },
                label = { Text("Profile") }
            )
            NavigationBarItem(
                selected = false,
                onClick = { showReports = true },
                icon = { Text("📊") },
                label = { Text("Reports") }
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
