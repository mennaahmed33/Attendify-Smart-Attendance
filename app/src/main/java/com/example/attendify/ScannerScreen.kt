package com.example.attendify

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview as CameraPreview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.attendify.ui.theme.AttendifyTheme
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

private val ScanNavy = Color(0xFF0F1F4B)

// Stateless screen (shared contract): data in, callbacks out
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    onBack: () -> Unit,
    onCodeScanned: (String) -> Unit
) {
    val context = LocalContext.current
    val inPreview = LocalInspectionMode.current

    // Local UI state
    var hasPermission by remember {
        mutableStateOf(
            inPreview || ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var flashOn by remember { mutableStateOf(false) }
    var scanning by remember { mutableStateOf(true) }

    // Ask for camera permission at runtime
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasPermission) launcher.launch(Manifest.permission.CAMERA)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("QR Scanner", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { flashOn = !flashOn }) {
                        Icon(
                            Icons.Filled.FlashOn,
                            contentDescription = "Flash",
                            tint = if (flashOn) Color(0xFFFFD54F) else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ScanNavy,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (hasPermission) {
                if (inPreview) {
                    // Fake camera, only for the Android Studio Preview
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF9A8A78), Color(0xFFD8CFC2))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .size(250.dp)
                                .background(Color.White, RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        ) {
                            FakeQr(Modifier.fillMaxSize())
                        }
                    }
                } else {
                    CameraView(
                        scanning = scanning,
                        flashOn = flashOn,
                        onCode = { value ->
                            if (scanning) {
                                scanning = false      // stop after the first code
                                onCodeScanned(value)  // called once
                            }
                        }
                    )
                }

                // White frame with navy corner marks
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(260.dp)
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .border(4.dp, Color.White, RoundedCornerShape(28.dp))
                    )
                    Canvas(Modifier.fillMaxSize()) {
                        val len = 56.dp.toPx()
                        val sw = 8.dp.toPx()
                        val w = size.width
                        val h = size.height
                        fun corner(x: Float, y: Float, dx: Float, dy: Float) {
                            drawLine(ScanNavy, Offset(x, y), Offset(x + dx * len, y), sw, StrokeCap.Round)
                            drawLine(ScanNavy, Offset(x, y), Offset(x, y + dy * len), sw, StrokeCap.Round)
                        }
                        corner(0f, 0f, 1f, 1f)
                        corner(w, 0f, -1f, 1f)
                        corner(0f, h, 1f, -1f)
                        corner(w, h, -1f, -1f)
                    }
                }

                // Hint label + round scan button
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (scanning) "Align QR code within the frame"
                        else "Code scanned. Tap to scan again",
                        color = Color.White,
                        modifier = Modifier
                            .background(Color(0xCC1E2A3A), RoundedCornerShape(20.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { scanning = true },
                        shape = CircleShape,
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ScanNavy),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Icon(
                            Icons.Filled.CropFree,
                            contentDescription = "Scan",
                            tint = Color.White
                        )
                    }
                }
            } else {
                // Permission denied: message + ask again
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Camera permission is required to scan QR codes",
                        color = Color.White
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { launcher.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(containerColor = ScanNavy)
                    ) {
                        Text("Allow camera")
                    }
                }
            }
        }
    }
}

// CameraX preview + ML Kit QR detection
@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraView(
    scanning: Boolean,
    flashOn: Boolean,
    onCode: (String) -> Unit
) {
    val owner = LocalContext.current as LifecycleOwner
    val scanningNow by rememberUpdatedState(scanning)
    val onCodeNow by rememberUpdatedState(onCode)
    var camera by remember { mutableStateOf<Camera?>(null) }

    // Torch on/off
    LaunchedEffect(flashOn, camera) {
        camera?.cameraControl?.enableTorch(flashOn)
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val providerFuture = ProcessCameraProvider.getInstance(ctx)
            providerFuture.addListener({
                val provider = providerFuture.get()
                val preview = CameraPreview.Builder().build()
                preview.surfaceProvider = previewView.surfaceProvider

                // Only QR codes
                val options = BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                    .build()
                val scanner = BarcodeScanning.getClient(options)

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                analysis.setAnalyzer(ContextCompat.getMainExecutor(ctx)) { proxy ->
                    val media = proxy.image
                    if (media != null && scanningNow) {
                        val image = InputImage.fromMediaImage(
                            media, proxy.imageInfo.rotationDegrees
                        )
                        scanner.process(image)
                            .addOnSuccessListener { codes ->
                                val value = codes.firstOrNull()?.rawValue
                                if (value != null) onCodeNow(value)
                            }
                            .addOnCompleteListener { proxy.close() }
                    } else {
                        proxy.close()
                    }
                }

                provider.unbindAll()
                camera = provider.bindToLifecycle(
                    owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis
                )
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }
    )
}

// ---------- Preview helpers (not used in the real app) ----------

// A fake QR drawing, only for the Preview
@Composable
private fun FakeQr(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val n = 21
        val cell = size.width / n
        for (x in 0 until n) {
            for (y in 0 until n) {
                val inFinder = (x < 8 && y < 8) || (x > 12 && y < 8) || (x < 8 && y > 12)
                if (!inFinder && (x * 7 + y * 13 + x * y) % 3 == 0) {
                    drawRect(Color.Black, Offset(x * cell, y * cell), Size(cell, cell))
                }
            }
        }
        fun finder(cx: Int, cy: Int) {
            drawRect(Color.Black, Offset(cx * cell, cy * cell), Size(7 * cell, 7 * cell))
            drawRect(Color.White, Offset((cx + 1) * cell, (cy + 1) * cell), Size(5 * cell, 5 * cell))
            drawRect(Color.Black, Offset((cx + 2) * cell, (cy + 2) * cell), Size(3 * cell, 3 * cell))
        }
        finder(0, 0)
        finder(14, 0)
        finder(0, 14)
    }
}

// The real bottom bar is placed by the app Scaffold (AttendifyBottomBar).
// This copy is only to show the full look in the Preview.
@Composable
private fun PreviewBottomBar() {
    NavigationBar(containerColor = Color.White) {
        val items = listOf(
            "Home" to Icons.Filled.Home,
            "Scan" to Icons.Filled.CropFree,
            "History" to Icons.Filled.History,
            "Profile" to Icons.Filled.Person
        )
        items.forEachIndexed { index, (label, icon) ->
            NavigationBarItem(
                selected = index == 1,
                onClick = {},
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ScanNavy,
                    selectedTextColor = ScanNavy,
                    indicatorColor = Color(0xFFE3E8F5),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScannerScreenPreview() {
    AttendifyTheme {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                ScannerScreen(onBack = {}, onCodeScanned = {})
            }
            PreviewBottomBar()
        }
    }
}
