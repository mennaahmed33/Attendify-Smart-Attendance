package com.example.attendify

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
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

// Turns a text into a QR image using ZXing
private fun createQrBitmap(content: String, size: Int = 600): Bitmap {
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    for (x in 0 until size) {
        for (y in 0 until size) {
            val color = if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
            bitmap.setPixel(x, y, color)
        }
    }
    return bitmap
}

// Connects the ViewModel to the screen. Navigation will call this one.
@Composable
fun GenerateQrRoute(
    courseName: String = "Mobile Development",
    lectureTitle: String = "Lecture 05",
    onBack: () -> Unit,
    viewModel: GenerateQrViewModel = viewModel()
) {
    GenerateQrScreen(
        courseName = courseName,
        lectureTitle = lectureTitle,
        qrContent = viewModel.qrContent,
        secondsLeft = viewModel.secondsLeft,
        onRegenerate = { viewModel.regenerate() },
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
    onBack: () -> Unit
) {
    // Rebuild the QR only when its content changes
    val qrBitmap = remember(qrContent) { createQrBitmap(qrContent) }
    val expired = secondsLeft <= 0
    val timeText = if (expired) "Expired" else "%02d:%02d".format(secondsLeft / 60, secondsLeft % 60)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top bar
        Box(modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Navy)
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

        // Course + QR card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                Text(
                    text = lectureTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )
                Spacer(modifier = Modifier.height(16.dp))
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "Attendance QR code",
                    modifier = Modifier
                        .size(250.dp)
                        .alpha(if (expired) 0.15f else 1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Timer card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = ExpiryBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = Navy)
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

        Spacer(modifier = Modifier.height(16.dp))

        // Regenerate button
        Button(
            onClick = onRegenerate,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Navy)
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = null)
            Text(text = "  Regenerate QR", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GenerateQrScreenPreview() {
    MaterialTheme {
        GenerateQrScreen(
            courseName = "Mobile Development",
            lectureTitle = "Lecture 05",
            qrContent = "attendify|cs312|5|token123|1999999999999",
            secondsLeft = 272,
            onRegenerate = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GenerateQrRoutePreview() {
    MaterialTheme {
        GenerateQrRoute(onBack = {})
    }
}