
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

private val UsersNavy = Color(0xFF10294F)

data class ManagedUser(
    val id: String,
    val name: String,
    val email: String,
    val role: String
)

@Composable
fun ManageUsersScreen(onBackClick: () -> Unit) {

    val db = remember { FirebaseFirestore.getInstance() }

    var users by remember { mutableStateOf<List<ManagedUser>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("") }
    var updatingId by remember { mutableStateOf<String?>(null) }

    fun loadUsers() {
        loading = true
        message = ""

        db.collection("users")
            .get()
            .addOnSuccessListener { result ->
                users = result.documents.map { document ->
                    ManagedUser(
                        id = document.id,
                        name = document.getString("fullName")
                            ?: document.getString("name")
                            ?: "Unknown",
                        email = document.getString("email") ?: "",
                        role = document.getString("role") ?: "student"
                    )
                }
                loading = false
            }
            .addOnFailureListener { exception ->
                loading = false
                message = exception.message ?: "Failed to load users."
            }
    }

    LaunchedEffect(Unit) {
        loadUsers()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFCFCFD))
            .padding(20.dp)
    ) {

        TextButton(onClick = onBackClick) {
            Text("← Back", color = UsersNavy)
        }

        Spacer(Modifier.height(15.dp))

        Text(
            "Manage Users",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = UsersNavy
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "View users and manage their roles.",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = { loadUsers() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = UsersNavy
            )
        ) {
            Text("Refresh Users")
        }

        Spacer(Modifier.height(15.dp))

        if (loading) {
            CircularProgressIndicator()
        } else if (users.isEmpty() && message.isBlank()) {
            Text("No users found.", color = Color.Gray)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(users, key = { it.id }) { user ->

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
                                user.name,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = UsersNavy
                            )

                            if (user.email.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(user.email, color = Color.Gray, fontSize = 13.sp)
                            }

                            Spacer(Modifier.height(8.dp))

                            Text(
                                "Current Role: ${user.role}",
                                fontWeight = FontWeight.SemiBold,
                                color = UsersNavy
                            )

                            if (user.role == "student" || user.role == "doctor") {
                                Spacer(Modifier.height(12.dp))

                                val newRole =
                                    if (user.role == "student") "doctor" else "student"

                                Button(
                                    onClick = {
                                        updatingId = user.id
                                        message = ""

                                        db.collection("users")
                                            .document(user.id)
                                            .update("role", newRole)
                                            .addOnSuccessListener {
                                                users = users.map {
                                                    if (it.id == user.id) {
                                                        it.copy(role = newRole)
                                                    } else {
                                                        it
                                                    }
                                                }
                                                updatingId = null
                                                message = "User role updated successfully."
                                            }
                                            .addOnFailureListener { exception ->
                                                updatingId = null
                                                message = exception.message
                                                    ?: "Failed to update user role."
                                            }
                                    },
                                    enabled = updatingId == null,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (newRole == "doctor") {
                                            Color(0xFF2E9E6B)
                                        } else {
                                            UsersNavy
                                        }
                                    )
                                ) {
                                    if (updatingId == user.id) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color.White
                                        )
                                    } else {
                                        Text(
                                            if (newRole == "doctor") {
                                                "Make Doctor"
                                            } else {
                                                "Make Student"
                                            }
                                        )
                                    }
                                }
                            } else {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Admin account",
                                    color = Color(0xFF2E9E6B),
                                    fontSize = 13.sp
                                )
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
