
package com.example.attendify

import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendify.ui.theme.AttendifyTheme
import com.google.firebase.auth.FirebaseAuth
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
                var selectedAttendanceCourseId by remember {
                    mutableStateOf("")
                }

                var selectedAttendanceCourseName by remember {
                    mutableStateOf("")
                }
                var currentScreen by remember {
                    mutableStateOf("login")
                }

                var currentRole by remember {
                    mutableStateOf("student")
                }
                var selectedQrCourseId by remember {
                    mutableStateOf("")
                }

                var selectedQrCourseName by remember {
                    mutableStateOf("")
                }
                val auth = remember {
                    FirebaseAuth.getInstance()
                }

                val db = remember {
                    FirebaseFirestore.getInstance()
                }

                when (currentScreen) {

                    "profile" -> {
                        ProfileScreen(
                            onBackClick = {
                                currentScreen = if (currentRole == "doctor") {
                                    "doctorHome"
                                } else {
                                    "home"
                                }
                            },
                            onLogoutClick = {
                                FirebaseAuth.getInstance().signOut()
                                currentRole = "student"
                                currentScreen = "login"
                            }
                        )
                    }
                    "enrollStudents" -> {
                        EnrollStudentsScreen(
                            onBackClick = {
                                currentScreen = "adminDashboard"
                            }
                        )
                    }
                    "manageUsers" -> {
                        if (currentRole == "admin") {
                            ManageUsersScreen(
                                onBackClick = {
                                    currentScreen = "adminDashboard"
                                }
                            )
                        } else {
                            AccessDeniedScreen {
                                currentScreen = "login"
                            }
                        }
                    }
                    "manageCourses" -> {
                        if (currentRole == "admin") {
                            ManageCoursesScreen(
                                onBackClick = {
                                    currentScreen = "adminDashboard"
                                }
                            )
                        } else {
                            AccessDeniedScreen {
                                currentScreen = "login"
                            }
                        }
                    }

                    // LOGIN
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

                                        val userId = auth.currentUser?.uid

                                        if (userId != null) {

                                            db.collection("users")
                                                .document(userId)
                                                .get()
                                                .addOnSuccessListener { document ->

                                                    if (document.exists()) {

                                                        currentRole =

                                                            document.getString("role")
                                                                ?: "student"

                                                        Toast.makeText(
                                                            this@MainActivity,
                                                            "Login successful - ${currentRole.uppercase()}",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                        currentScreen = when (currentRole) {
                                                            "admin" -> "adminDashboard"
                                                            "doctor" -> "doctorHome"
                                                            else -> "home"
                                                        }
                                                    } else {

                                                        Toast.makeText(
                                                            this@MainActivity,
                                                            "User profile not found",
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                    }
                                                }
                                                .addOnFailureListener { error ->

                                                    Toast.makeText(
                                                        this@MainActivity,
                                                        error.localizedMessage
                                                            ?: "Could not load user role",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                        }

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

                    // CREATE ACCOUNT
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

                                !Patterns.EMAIL_ADDRESS
                                    .matcher(email.trim())
                                    .matches() -> {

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
                                                    "role" to "student",
                                                    "createdAt" to FieldValue.serverTimestamp()
                                                )

                                                db.collection("users")
                                                    .document(userId)
                                                    .set(userData)
                                                    .addOnSuccessListener {

                                                        currentRole = "student"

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
                                                            "Profile save failed: ${error.localizedMessage}",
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

                    // ADMIN DASHBOARD
                    "adminDashboard" -> {

                        if (currentRole == "admin") {

                            AdminDashboardScreen(

                                onAddCourseClick = {
                                    currentScreen = "addCourse"
                                },
                                onManageCoursesClick = {
                                    currentScreen = "manageCourses"
                                },

                                onManageUsersClick = {
                                    currentScreen = "manageUsers"
                                },
                                onEnrollStudentsClick = {
                                    currentScreen = "enrollStudents"
                                },

                                onLogoutClick = {
                                    auth.signOut()
                                    currentRole = "student"
                                    currentScreen = "login"
                                }
                            )

                        } else {

                            AccessDeniedScreen {
                                currentScreen = "login"
                            }
                        }
                    }

                    // ADD COURSE
                    "addCourse" -> {

                        if (currentRole == "admin") {

                            AddCourseScreen(
                                onBackClick = {
                                    currentScreen = "adminDashboard"
                                }
                            )

                        } else {

                            AccessDeniedScreen {
                                currentScreen = "login"
                            }
                        }
                    }
// MY COURSES
                    "myCourses" -> {
                        if (currentRole == "student") {
                            MyCoursesScreen(
                                onBackClick = {
                                    currentScreen = "home"
                                }
                            )
                        } else {
                            AccessDeniedScreen {
                                currentScreen = "home"
                            }
                        }
                    }

// DOCTOR HOME
                    "doctorHome" -> {
                        if (currentRole == "doctor") {
                            DoctorHomeRoute(
                                onCourseClick = { course ->
                                    selectedAttendanceCourseId = course.id
                                    selectedAttendanceCourseName = course.name
                                    currentScreen = "attendance"
                                },
                                onCreateSession = {
                                    currentScreen = "generateQr"
                                },
                                onHomeClick = {
                                    currentScreen = "doctorHome"
                                },
                                onAttendanceClick = {
                                    currentScreen = "attendance"
                                },
                                onProfileClick = {
                                    currentScreen = "profile"
                                }
                            )
                        } else {
                            AccessDeniedScreen {
                                currentScreen = "login"
                            }
                        }
                    }
                    // HOME
                    "home" -> {

                        HomeScreen(
                            userRole = currentRole,

                            onAttendanceClick = {
                                currentScreen = "attendance"
                            },

                            onScanClick = {
                                currentScreen = "scanner"
                            },

                            onGenerateQrClick = {
                                currentScreen = "generateQr"
                            },

                            onMyCoursesClick = {
                                currentScreen = "myCourses"
                            },

                            onProfileClick = {
                                currentScreen = "profile"
                            }
                        )
                    }

                    // ATTENDANCE
                    "attendance" -> {

                        if (currentRole == "doctor") {

                            AttendanceRoute(
                                onBack = {
                                    currentScreen = "doctorHome"
                                }
                            )

                        } else {

                            AccessDeniedScreen {
                                currentScreen = "home"
                            }
                        }
                    }

                    // QR SCANNER
                    "scanner" -> {

                        if (currentRole == "student") {

                            ScannerScreen(

                                onBack = {
                                    currentScreen = "home"
                                },

                                onCodeScanned = { value ->

                                    val prefix = "attendify-session:"

                                    if (!value.startsWith(prefix)) {

                                        Toast.makeText(
                                            this@MainActivity,
                                            "Invalid QR Code",
                                            Toast.LENGTH_LONG
                                        ).show()

                                    } else {

                                        val sessionId =
                                            value.removePrefix(prefix).trim()

                                        val currentUser = auth.currentUser

                                        if (
                                            sessionId.isBlank() ||
                                            currentUser == null
                                        ) {

                                            Toast.makeText(
                                                this@MainActivity,
                                                "Please sign in first",
                                                Toast.LENGTH_LONG
                                            ).show()

                                        } else {

                                            val userId = currentUser.uid

                                            db.collection("users")
                                                .document(userId)
                                                .get()
                                                .addOnSuccessListener { userDocument ->

                                                    if (
                                                        !userDocument.exists() ||
                                                        userDocument.getString("role") != "student"
                                                    ) {

                                                        Toast.makeText(
                                                            this@MainActivity,
                                                            "Only students can register attendance",
                                                            Toast.LENGTH_LONG
                                                        ).show()

                                                    } else {

                                                        val sessionRef =
                                                            db.collection("sessions")
                                                                .document(sessionId)

                                                        sessionRef.get()
                                                            .addOnSuccessListener { sessionDocument ->

                                                                if (!sessionDocument.exists()) {

                                                                    Toast.makeText(
                                                                        this@MainActivity,
                                                                        "Session not found",
                                                                        Toast.LENGTH_LONG
                                                                    ).show()

                                                                } else {

                                                                    val expiresAt =
                                                                        sessionDocument.getTimestamp("expiresAt")

                                                                    val isActive =
                                                                        sessionDocument.getBoolean("active") == true

                                                                    if (
                                                                        !isActive ||
                                                                        expiresAt == null ||
                                                                        expiresAt.toDate().time <=
                                                                        System.currentTimeMillis()
                                                                    ) {

                                                                        Toast.makeText(
                                                                            this@MainActivity,
                                                                            "QR session has expired",
                                                                            Toast.LENGTH_LONG
                                                                        ).show()

                                                                    } else {

                                                                        val attendanceRef =
                                                                            sessionRef
                                                                                .collection("attendance")
                                                                                .document(userId)

                                                                        attendanceRef.get()
                                                                            .addOnSuccessListener { existing ->

                                                                                if (existing.exists()) {

                                                                                    Toast.makeText(
                                                                                        this@MainActivity,
                                                                                        "You are already registered",
                                                                                        Toast.LENGTH_LONG
                                                                                    ).show()

                                                                                } else {

                                                                                    val studentId =
                                                                                        userDocument.getString("studentId")
                                                                                            ?: ""

                                                                                    val studentName =
                                                                                        userDocument.getString("fullName")
                                                                                            ?: ""

                                                                                    if (
                                                                                        studentId.isBlank() ||
                                                                                        studentName.isBlank()
                                                                                    ) {

                                                                                        Toast.makeText(
                                                                                            this@MainActivity,
                                                                                            "Student profile is incomplete",
                                                                                            Toast.LENGTH_LONG
                                                                                        ).show()

                                                                                    } else {

                                                                                        val attendanceData =
                                                                                            hashMapOf<String, Any>(
                                                                                                "userId" to userId,
                                                                                                "studentId" to studentId,
                                                                                                "studentName" to studentName,
                                                                                                "status" to "present",
                                                                                                "createdAt" to FieldValue.serverTimestamp()
                                                                                            )

                                                                                        attendanceRef.set(attendanceData)
                                                                                            .addOnSuccessListener {

                                                                                                Toast.makeText(
                                                                                                    this@MainActivity,
                                                                                                    "Attendance recorded successfully",
                                                                                                    Toast.LENGTH_LONG
                                                                                                ).show()

                                                                                                currentScreen = "home"
                                                                                            }
                                                                                            .addOnFailureListener { error ->

                                                                                                Toast.makeText(
                                                                                                    this@MainActivity,
                                                                                                    error.localizedMessage
                                                                                                        ?: "Could not record attendance",
                                                                                                    Toast.LENGTH_LONG
                                                                                                ).show()
                                                                                            }
                                                                                    }
                                                                                }
                                                                            }
                                                                            .addOnFailureListener { error ->

                                                                                Toast.makeText(
                                                                                    this@MainActivity,
                                                                                    error.localizedMessage
                                                                                        ?: "Could not check attendance",
                                                                                    Toast.LENGTH_LONG
                                                                                ).show()
                                                                            }
                                                                    }
                                                                }
                                                            }
                                                            .addOnFailureListener { error ->

                                                                Toast.makeText(
                                                                    this@MainActivity,
                                                                    error.localizedMessage
                                                                        ?: "Could not verify QR session",
                                                                    Toast.LENGTH_LONG
                                                                ).show()
                                                            }
                                                    }
                                                }
                                                .addOnFailureListener { error ->

                                                    Toast.makeText(
                                                        this@MainActivity,
                                                        error.localizedMessage
                                                            ?: "Could not load student profile",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                        }
                                    }
                                }
                            )

                        } else {

                            AccessDeniedScreen {
                                currentScreen = "home"
                            }
                        }
                    }

                    // GENERATE QR
                    // SELECT COURSE FOR QR
                    "generateQr" -> {
                        if (currentRole == "doctor") {
                            SelectCourseScreen(
                                onCourseSelected = { courseId, courseName ->
                                    selectedQrCourseId = courseId
                                    selectedQrCourseName = courseName
                                    currentScreen = "generateQrSession"
                                },
                                onBack = {
                                    currentScreen = "doctorHome"
                                }
                            )
                        } else {
                            AccessDeniedScreen {
                                currentScreen = "home"
                            }
                        }
                    }

// GENERATE QR SESSION

                    "generateQrSession" -> {
                        if (currentRole == "doctor") {
                            GenerateQrRoute(
                                courseId = selectedQrCourseId,
                                courseName = selectedQrCourseName,

                                onBack = {
                                    currentScreen = "generateQr"
                                }
                            )
                        } else {
                            AccessDeniedScreen {
                                currentScreen = "home"
                            }
                        }
                    }



                }
            }
        }
    }
}

// ACCESS DENIED SCREEN
@Composable
fun AccessDeniedScreen(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Access Denied",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Navy
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(
                containerColor = Navy
            )
        ) {
            Text("Back to Home")
        }
    }
}

// LOGIN SCREEN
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

            Image(
                painter = painterResource(id = R.drawable.attendify_logo),
                contentDescription = "Attendify Logo",
                modifier = Modifier.size(320.dp)
            )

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

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                placeholder = {
                    Text("Email Address", fontSize = 14.sp)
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

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                placeholder = {
                    Text("Password", fontSize = 14.sp)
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
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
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

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                TextButton(
                    onClick = {
                        onForgotPasswordClick(email)
                    }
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

// BACKGROUND DESIGN
@Composable
fun BackgroundDesign() {
    Canvas(
        modifier = Modifier.fillMaxSize()
    ) {

        val topShape = Path().apply {
            moveTo(size.width * 0.65f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height * 0.20f)

            cubicTo(
                size.width * 0.90f,
                size.height * 0.16f,
                size.width * 0.78f,
                size.height * 0.10f,
                size.width * 0.65f,
                0f
            )

            close()
        }

        drawPath(topShape, Navy)

        val leftShape = Path().apply {
            moveTo(0f, size.height * 0.28f)

            cubicTo(
                size.width * 0.13f,
                size.height * 0.34f,
                size.width * 0.22f,
                size.height * 0.37f,
                size.width * 0.40f,
                size.height * 0.39f
            )

            cubicTo(
                size.width * 0.20f,
                size.height * 0.43f,
                size.width * 0.08f,
                size.height * 0.40f,
                0f,
                size.height * 0.44f
            )

            close()
        }

        drawPath(leftShape, Navy)

        val bottomShape = Path().apply {
            moveTo(0f, size.height * 0.91f)

            cubicTo(
                size.width * 0.25f,
                size.height * 0.86f,
                size.width * 0.55f,
                size.height * 0.91f,
                size.width,
                size.height * 0.86f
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
