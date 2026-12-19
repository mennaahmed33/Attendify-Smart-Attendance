
package com.example.attendify

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

private val Navy = Color(0xFF0F1F4B)
private val ScreenBg = Color(0xFFF4F6FB)
private val ExpiryBg = Color(0xFFE6EAF4)
private val ErrorRed = Color(0xFFD64545)

private fun createQrBitmap(
    content: String,
    size: Int = 600
): Bitmap {
    require(content.isNotBlank()) {
        "QR content cannot be empty"
    }

    val matrix = QRCodeWriter().encode(
        content,
        BarcodeFormat.QR_CODE,
        size,
        size
    )

    val bitmap = Bitmap.createBitmap(
        size,
        size,
        Bitmap.Config.ARGB_8888
    )

    for (x in 0 until size) {
        for (y in 0 until size) {
            val color = if (matrix[x, y]) {
                android.graphics.Color.BLACK
            } else {
                android.graphics.Color.WHITE
            }

            bitmap.setPixel(x, y, color)
        }
    }

    return bitmap
}

@Composable
fun GenerateQrRoute(
    courseId: String,
    courseName: String,
    lectureTitle: String = "",
    onBack: () -> Unit,
    viewModel: GenerateQrViewModel = viewModel()
) {
    val inPreview = LocalInspectionMode.current

    LaunchedEffect(courseId, courseName, lectureTitle) {
        if (
            !inPreview &&
            viewModel.qrContent.isBlank() &&
            !viewModel.isCreating
        ) {
            viewModel.createSession(
                courseId = courseId,
                courseName = courseName,
                lectureTitle = lectureTitle
            )
        }
    }

    GenerateQrScreen(
        courseName = courseName,
        lectureTitle = viewModel.currentLectureTitle,
        qrContent = viewModel.qrContent,
        secondsLeft = viewModel.secondsLeft,
        isCreating = viewModel.isCreating,
        isEnding = viewModel.isEnding,
        errorMessage = viewModel.errorMessage,
        onRegenerate = {
            viewModel.createSession(
                courseId = courseId,
                courseName = courseName,
                lectureTitle = lectureTitle
            )
        },
        onEndLecture = {
            viewModel.endLecture(
                onSuccess = onBack
            )
        },
        onBack = onBack
    )
}

@Composable
fun GenerateQrScreen(
    courseName: String,
    lectureTitle: String,
    qrContent: String,
    secondsLeft: Int,
    onRegenerate: () -> Unit,
    onBack: () -> Unit,
    onEndLecture: () -> Unit = {},
    isCreating: Boolean = false,
    isEnding: Boolean = false,
    errorMessage: String? = null
) {
    val qrBitmap = remember(qrContent) {
        if (qrContent.isNotBlank()) {
            createQrBitmap(qrContent)
        } else {
            null
        }
    }

    val expired = secondsLeft <= 0

    val timeText = if (expired) {
        "Expired"
    } else {
        "%02d:%02d".format(
            secondsLeft / 60,
            secondsLeft % 60
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Navy
                )
            }

            Text(
                text = "Generate QR",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Navy,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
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
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = courseName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = lectureTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                when {
                    qrBitmap != null -> {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Attendance QR code",
                            modifier = Modifier
                                .size(250.dp)
                                .alpha(
                                    if (expired) 0.15f else 1f
                                )
                        )
                    }

                    isCreating || errorMessage == null -> {
                        CircularProgressIndicator(
                            color = Navy,
                            modifier = Modifier.size(45.dp)
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Text(
                            text = "Creating QR session...",
                            color = Navy
                        )
                    }

                    else -> {
                        Text(
                            text = errorMessage,
                            color = ErrorRed,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = ExpiryBg
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = Navy
                    )

                    Text(
                        text = "  Expires in",
                        fontSize = 16.sp,
                        color = Navy
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = timeText,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (expired) ErrorRed else Navy
                )
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = errorMessage,
                color = ErrorRed,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onRegenerate,
            enabled = !isCreating && !isEnding,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Navy
            )
        ) {
            if (isCreating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )

                Text(
                    text = "  Creating...",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Icon(
                    Icons.Filled.Refresh,
                    contentDescription = null
                )

                Text(
                    text = "  Regenerate QR",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onEndLecture,
            enabled = qrContent.isNotBlank() &&
                    !isCreating &&
                    !isEnding,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ErrorRed,
                disabledContainerColor = Color.Gray
            )
        ) {
            if (isEnding) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )

                Text(
                    text = "  Ending Lecture...",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Text(
                    text = "End Lecture",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun GenerateQrScreenPreview() {
    MaterialTheme {
        GenerateQrScreen(
            courseName = "Mobile Development",
            lectureTitle = "Lecture 05",
            qrContent = "attendify-session:preview123",
            secondsLeft = 272,
            onRegenerate = {},
            onEndLecture = {},
            onBack = {}
        )
    }
}
