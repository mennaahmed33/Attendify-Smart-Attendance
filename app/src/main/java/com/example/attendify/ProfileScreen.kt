
package com.example.attendify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Person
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

private val ProfileNavy = Color(0xFF10294F)
private val ProfileGray = Color(0xFF626978)
private val ProfileBackground = Color(0xFFFCFCFD)

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser
    val userId = user?.uid

    var fullName by remember { mutableStateOf("Loading...") }
    var email by remember {
        mutableStateOf(user?.email ?: "Not available")
    }
    var studentId by remember { mutableStateOf("Loading...") }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(userId) {
        if (userId == null) {
            fullName = "Not available"
            studentId = "Not available"
            isLoading = false
            return@LaunchedEffect
        }

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    fullName =
                        document.getString("fullName") ?: "Not available"

                    studentId =
                        document.getString("studentId") ?: "Not available"
                } else {
                    fullName = "Not available"
                    studentId = "Not available"
                }

                isLoading = false
            }
            .addOnFailureListener {
                fullName = "Could not load name"
                studentId = "Could not load ID"
                isLoading = false
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfileBackground)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = ProfileNavy
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "My Profile",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = ProfileNavy
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(35.dp))

            Box(
                modifier = Modifier
                    .size(110.dp)
                    .background(
                        color = Color(0xFFE9EDF5),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = ProfileNavy,
                    modifier = Modifier.size(60.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (isLoading) "Loading..." else fullName,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = ProfileNavy
            )

            Text(
                text = "Student Account",
                fontSize = 14.sp,
                color = ProfileGray
            )

            Spacer(modifier = Modifier.height(35.dp))

            ProfileInfoCard(
                title = "Full Name",
                value = fullName,
                icon = {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = ProfileNavy
                    )
                }
            )

            Spacer(modifier = Modifier.height(15.dp))

            ProfileInfoCard(
                title = "Email Address",
                value = email,
                icon = {
                    Icon(
                        Icons.Default.Email,
                        contentDescription = null,
                        tint = ProfileNavy
                    )
                }
            )

            Spacer(modifier = Modifier.height(15.dp))

            ProfileInfoCard(
                title = "Student ID",
                value = studentId,
                icon = {
                    Icon(
                        Icons.Default.Badge,
                        contentDescription = null,
                        tint = ProfileNavy
                    )
                }
            )
        }
    }
}

@Composable
private fun ProfileInfoCard(
    title: String,
    value: String,
    icon: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                .padding(18.dp),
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
                icon()
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = ProfileGray
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = value,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ProfileNavy
                )
            }
        }
    }
}
