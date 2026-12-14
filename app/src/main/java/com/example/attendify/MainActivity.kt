
package com.example.attendify

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendify.ui.theme.AttendifyTheme
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import android.util.Patterns
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue

private val Navy = Color(0xFF10294F)
private val Background = Color(0xFFFCFCFD)
private val GrayText = Color(0xFF626978)
private val BorderGray = Color(0xFFE1E5EB)




class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AttendifyTheme {
                var currentScreen by remember {
                    mutableStateOf("login")
                }

                val auth = remember {
                    FirebaseAuth.getInstance()
                }

                val db = remember {
                    FirebaseFirestore.getInstance()
                }

                when (currentScreen) {

                    "login" -> LoginScreen(
                        onCreateAccountClick = {
                            currentScreen = "create"
                        },
                        onLoginClick = { email, password ->
                            if (email.isBlank() || password.isBlank()) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Please enter email and password",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                auth.signInWithEmailAndPassword(
                                    email.trim(),
                                    password
                                ).addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Login successful",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        currentScreen = "home"
                                    } else {
                                        Toast.makeText(
                                            this@MainActivity,
                                            task.exception?.localizedMessage
                                                ?: "Login failed",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        },
                        onForgotPasswordClick = { email ->
                            if (email.isBlank()) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Enter your email first",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                auth.sendPasswordResetEmail(email.trim())
                                    .addOnCompleteListener { task ->
                                        val message =
                                            if (task.isSuccessful) {
                                                "Password reset email sent"
                                            } else {
                                                task.exception?.localizedMessage
                                                    ?: "Could not send reset email"
                                            }

                                        Toast.makeText(
                                            this@MainActivity,
                                            message,
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                            }
                        }
                    )

                    "create" -> CreateAccountScreen(
                        onBackClick = {
                            currentScreen = "login"
                        },
                        onSignInClick = {
                            currentScreen = "login"
                        },
                        onCreateAccountClick = {
                                fullName,
                                email,
                                studentId,
                                password,
                                confirmPassword ->

                            when {
                                fullName.isBlank() ||
                                        email.isBlank() ||
                                        studentId.isBlank() ||
                                        password.isBlank() ||
                                        confirmPassword.isBlank() -> {

                                    Toast.makeText(
                                        this@MainActivity,
                                        "Please fill in all fields",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Please enter a valid email",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                password.length < 6 -> {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Password must be at least 6 characters",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                password != confirmPassword -> {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Passwords do not match",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                else -> {
                                    auth.createUserWithEmailAndPassword(
                                        email.trim(),
                                        password
                                    ).addOnCompleteListener { task ->

                                        if (task.isSuccessful) {
                                            val userId = auth.currentUser?.uid

                                            if (userId != null) {
                                                val userData = hashMapOf(
                                                    "fullName" to fullName.trim(),
                                                    "email" to email.trim(),
                                                    "studentId" to studentId.trim(),
                                                    "createdAt" to FieldValue.serverTimestamp()
                                                )

                                                db.collection("users")
                                                    .document(userId)
                                                    .set(userData)
                                                    .addOnSuccessListener {
                                                        Toast.makeText(
                                                            this@MainActivity,
                                                            "Account created successfully",
                                                            Toast.LENGTH_SHORT
                                                        ).show()

                                                        currentScreen = "home"
                                                    }
                                                    .addOnFailureListener { error ->
                                                        Toast.makeText(
                                                            this@MainActivity,
                                                            "Account created, but profile save failed: ${error.localizedMessage}",
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                    }
                                            }
                                        } else {
                                            Toast.makeText(
                                                this@MainActivity,
                                                task.exception?.localizedMessage
                                                    ?: "Account creation failed",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            }
                        }
                    )

                    "home" -> HomeScreen()
                }
            }
        }
    }
}


@Composable
fun LoginScreen(
    onCreateAccountClick: () -> Unit = {},
    onLoginClick: (String, String) -> Unit,
    onForgotPasswordClick: (String) -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        BackgroundDesign()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 27.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(24.dp))

            // Logo
            Image(
                painter = painterResource(id = R.drawable.attendify_logo),
                contentDescription = "Attendify Logo",
                modifier = Modifier.size(320.dp)
            )

            // Welcome
            Text(
                text = "Welcome Back",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = "Sign in to continue",
                fontSize = 14.sp,
                color = GrayText
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Email
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                placeholder = {
                    Text("Email Address", fontSize = 14.sp)
                },
                leadingIcon = {
                    Text("", fontSize = 20.sp, color = Navy)
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Navy,
                    unfocusedBorderColor = BorderGray,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Password
            OutlinedTextField(
                value = password,

                onValueChange = { password = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                placeholder = {
                    Text("Password", fontSize = 14.sp)
                },
                leadingIcon = {
                    Text("", fontSize = 18.sp)
                },
                trailingIcon = {
                    TextButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        },
                        contentPadding = PaddingValues(4.dp)
                    ) {
                        Text(
                            text = if (passwordVisible) "◉" else "◎",
                            fontSize = 21.sp,
                            color = Navy
                        )
                    }
                },
                singleLine = true,
                visualTransformation = if (passwordVisible)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Navy,
                    unfocusedBorderColor = BorderGray,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            // Forgot Password
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                TextButton(
                    onClick = {
                        onForgotPasswordClick(email)
                    },
                ) {
                    Text(
                        text = "Forgot Password?",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sign In
            Button(
                onClick = {
                    onLoginClick(email, password)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Navy
                )
            ) {
                Text(
                    text = "Sign In",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // OR
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = BorderGray
                )

                Text(
                    text = "  or  ",
                    fontSize = 13.sp,
                    color = GrayText,
                    fontWeight = FontWeight.Medium
                )

                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = BorderGray
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Create Account
            OutlinedButton(
                onClick = onCreateAccountClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(25.dp),
                border = BorderStroke(1.5.dp, Navy),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Navy,
                    containerColor = Color.White
                )
            ) {
                Text(
                    text = "Create Account",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(15.dp))
        }
    }
}

@Composable
fun AttendifyLogo() {
    Canvas(
        modifier = Modifier.size(width = 112.dp, height = 100.dp)
    ) {
        val cx = size.width / 2

        // Graduation cap
        val cap = Path().apply {
            moveTo(cx, 3.dp.toPx())
            lineTo(size.width - 3.dp.toPx(), 25.dp.toPx())
            lineTo(cx, 43.dp.toPx())
            lineTo(3.dp.toPx(), 25.dp.toPx())
            close()
        }

        drawPath(cap, Navy)

        // Cap base
        drawLine(
            color = Navy,
            start = androidx.compose.ui.geometry.Offset(
                cx, 27.dp.toPx()
            ),
            end = androidx.compose.ui.geometry.Offset(
                cx, 43.dp.toPx()
            ),
            strokeWidth = 3.dp.toPx()
        )

        // Main logo frame
        drawRect(
            color = Navy,
            topLeft = androidx.compose.ui.geometry.Offset(
                24.dp.toPx(), 34.dp.toPx()
            ),
            size = androidx.compose.ui.geometry.Size(
                64.dp.toPx(), 61.dp.toPx()
            )
        )

        drawRect(
            color = Color.White,
            topLeft = androidx.compose.ui.geometry.Offset(
                29.dp.toPx(), 39.dp.toPx()
            ),
            size = androidx.compose.ui.geometry.Size(
                54.dp.toPx(), 51.dp.toPx()
            )
        )

        // QR-style squares
        val square = 14.dp.toPx()
        val positions = listOf(
            32.dp to 42.dp,
            65.dp to 42.dp,
            32.dp to 70.dp,
            65.dp to 70.dp
        )

        positions.forEach { (x, y) ->
            drawRect(
                color = Navy,
                topLeft = androidx.compose.ui.geometry.Offset(
                    x.toPx(), y.toPx()
                ),
                size = androidx.compose.ui.geometry.Size(
                    square, square
                )
            )
        }

        drawRect(
            color = Color.White,
            topLeft = androidx.compose.ui.geometry.Offset(
                36.dp.toPx(), 46.dp.toPx()
            ),
            size = androidx.compose.ui.geometry.Size(
                6.dp.toPx(), 6.dp.toPx()
            )
        )

        drawRect(
            color = Color.White,
            topLeft = androidx.compose.ui.geometry.Offset(
                69.dp.toPx(), 46.dp.toPx()
            ),
            size = androidx.compose.ui.geometry.Size(
                6.dp.toPx(), 6.dp.toPx()
            )
        )

        drawRect(
            color = Color.White,
            topLeft = androidx.compose.ui.geometry.Offset(
                36.dp.toPx(), 74.dp.toPx()
            ),
            size = androidx.compose.ui.geometry.Size(
                6.dp.toPx(), 6.dp.toPx()
            )
        )

        drawRect(
            color = Color.White,
            topLeft = androidx.compose.ui.geometry.Offset(
                69.dp.toPx(), 74.dp.toPx()
            ),
            size = androidx.compose.ui.geometry.Size(
                6.dp.toPx(), 6.dp.toPx()
            )
        )
    }
}

@Composable
fun BackgroundDesign() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Top right navy curve
        val topShape = Path().apply {
            moveTo(size.width * 0.65f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height * 0.20f)
            cubicTo(
                size.width * 0.90f, size.height * 0.16f,
                size.width * 0.78f, size.height * 0.10f,
                size.width * 0.65f, 0f
            )
            close()
        }
        drawPath(topShape, Navy)

        // Left middle curve
        val leftShape = Path().apply {
            moveTo(0f, size.height * 0.28f)
            cubicTo(
                size.width * 0.13f, size.height * 0.34f,
                size.width * 0.22f, size.height * 0.37f,
                size.width * 0.40f, size.height * 0.39f
            )
            cubicTo(
                size.width * 0.20f, size.height * 0.43f,
                size.width * 0.08f, size.height * 0.40f,
                0f, size.height * 0.44f
            )
            close()
        }
        drawPath(leftShape, Navy)

        // Bottom pale wave
        val bottomShape = Path().apply {
            moveTo(0f, size.height * 0.91f)
            cubicTo(
                size.width * 0.25f, size.height * 0.86f,
                size.width * 0.55f, size.height * 0.91f,
                size.width, size.height * 0.86f
            )
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(
            bottomShape,
            Color(0xFFE9EDF5)
        )
    }
}
