
package com.example.attendify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF10294D)
private val LightBlue = Color(0xFFE9EDF5)
private val FieldBorder = Color(0xFFE1E4E9)

@Composable
fun CreateAccountScreen(
    onBackClick: () -> Unit = {},
    onSignInClick: () -> Unit = {},
    onCreateAccountClick: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> }
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(105.dp)
                .background(
                    Navy,
                    RoundedCornerShape(bottomStart = 85.dp)
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {

            // Back Button
            TextButton(
                onClick = onBackClick,
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Text(
                    text = "‹",
                    fontSize = 38.sp,
                    color = Navy,
                    fontWeight = FontWeight.Bold
                )
            }

            // User Icon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .background(LightBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Navy, CircleShape)
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Box(
                            modifier = Modifier
                                .width(68.dp)
                                .height(32.dp)
                                .background(
                                    Navy,
                                    RoundedCornerShape(
                                        topStart = 35.dp,
                                        topEnd = 35.dp
                                    )
                                )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 72.dp, bottom = 0.dp)
                        .size(34.dp)
                        .background(Navy, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+",
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "Join Attendify today!",
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Full Name
            AccountField(
                value = fullName,
                onValueChange = { fullName = it },
                placeholder = "Full Name",
                icon = ""
            )

            Spacer(modifier = Modifier.height(9.dp))

            // University Email
            AccountField(
                value = email,
                onValueChange = { email = it },
                placeholder = "University Email",
                icon = "✉",
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(9.dp))

            // Student ID
            AccountField(
                value = studentId,
                onValueChange = { studentId = it },
                placeholder = "Student ID",
                icon = "",
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(9.dp))

            // Password
            AccountField(
                value = password,
                onValueChange = { password = it },
                placeholder = "Password",
                icon = "♟",
                isPassword = true,
                passwordVisible = showPassword,
                onVisibilityChange = {
                    showPassword = !showPassword
                }
            )

            Spacer(modifier = Modifier.height(9.dp))

            // Confirm Password
            AccountField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                placeholder = "Confirm Password",
                icon = "♟",
                isPassword = true,
                passwordVisible = showConfirmPassword,
                onVisibilityChange = {
                    showConfirmPassword = !showConfirmPassword
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Create Account Button
            Button(
                onClick = {
                    onCreateAccountClick(
                        fullName,
                        email,
                        studentId,
                        password,
                        confirmPassword
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Navy
                )
            ) {
                Text(
                    text = "Create Account",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Already have an account? ",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )

                TextButton(
                    onClick = onSignInClick,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Sign In",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )
                }
            }
        }
    }
}

@Composable
fun AccountField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onVisibilityChange: () -> Unit = {}
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 14.sp,
                color = Color.Gray
            )
        },
        leadingIcon = {
            Text(
                text = icon,
                fontSize = 20.sp,
                color = Navy
            )
        },
        trailingIcon = {
            if (isPassword) {
                TextButton(
                    onClick = onVisibilityChange,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = if (passwordVisible) "◎" else "◉",
                        fontSize = 19.sp,
                        color = Navy
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(17.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else keyboardType
        ),
        visualTransformation = if (isPassword && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Navy,
            unfocusedBorderColor = FieldBorder,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = Navy
        )
    )
}
