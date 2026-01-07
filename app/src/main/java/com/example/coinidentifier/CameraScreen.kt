package com.example.coinidentifier
import android.Manifest
import android.content.pm.PackageManager
import android.os.Environment
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.coinidentifier.data.AuthManager
import com.example.coinidentifier.data.SupabaseService
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import com.example.coinidentifier.data.*

// ============================================
// DATA CLASSES
// ============================================

enum class FocusState {
    SEARCHING, FOCUSED, CAPTURING
}

enum class UploadState {
    IDLE, UPLOADING, SUCCESS, FAILED
}

// ============================================
// MAIN CAMERA SCREEN
// ============================================
fun CoinPrediction?.toCoinResult(): CoinResult {
    if (this == null) {
        return MockCoinResults.getNotNGC().copy(confidence = 0f)
    }

    // Map based on your actual CoinPrediction.coinType field
    return when (this.coinType.lowercase()) {
        "1 peso", "one peso", "₱1", "1" -> MockCoinResults.getOnePeso()
        "5 peso", "five peso", "₱5", "5" -> MockCoinResults.getFivePeso()
        "10 peso", "ten peso", "₱10", "10" -> MockCoinResults.getTenPeso()
        "20 peso", "twenty peso", "₱20", "20" -> MockCoinResults.getTwentyPeso()
        else -> MockCoinResults.getNotNGC()
    }.copy(
        confidence = this.confidence,
        // Use the denomination from prediction if available
        denomination = this.denomination ?: this.coinType,
        // Add reference price from prediction
        referencePrice = this.estimatedValue ?: "$0.67-$1.06"
    )
}

@Composable
fun CameraScreen(
    onNavigateToResult: (imagePath: String, prediction: CoinPrediction?) -> Unit = { _, _ -> },
    onNavigateToSnapHistory: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()


    var hasStoragePermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        )
    }


    // Initialize services
    val supabaseService = remember { SupabaseService(context) }
    val authManager = remember { AuthManager(context) }
    val coinAnalysisService = remember { CoinAnalysisService(context) }
    val session by remember { mutableStateOf(authManager.getCurrentSession()) }
    val accessToken = session?.accessToken ?: ""


    // States
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    // Permission launchers
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasStoragePermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
        if (!hasStoragePermission) {
            storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }


    var focusState by remember { mutableStateOf(FocusState.SEARCHING) }
    var capturedImagePath by remember { mutableStateOf<String?>(null) }
    var capturedCloudUrl by remember { mutableStateOf<String?>(null) }
    var isFlashOn by remember { mutableStateOf(false) }
    var showSnapTips by remember { mutableStateOf(false) }
    var uploadState by remember { mutableStateOf(UploadState.IDLE) }
    var showAuthRequired by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableStateOf(0f) }

    var isAnalyzing by remember { mutableStateOf(false) }
    var coinPrediction by remember { mutableStateOf<CoinPrediction?>(null) }

    LaunchedEffect(Unit) {
        focusState = FocusState.SEARCHING
        delay(2000)
        focusState = FocusState.FOCUSED
    }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Capture function with Supabase upload
    fun capturePhoto() {
        if (focusState == FocusState.FOCUSED && imageCapture != null) {
            focusState = FocusState.CAPTURING

            // Create proper directory for saving images
            val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            if (storageDir != null && !storageDir.exists()) {
                storageDir.mkdirs()
            }

            val file = File(context.cacheDir, "coin_${System.currentTimeMillis()}.jpg")

            Log.d("CameraScreen", "Saving image to: ${file.absolutePath}")

            val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()

            imageCapture?.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        capturedImagePath = file.absolutePath

                        if (file.exists()) {
                            Log.d("CameraScreen", "File saved successfully: ${file.length()} bytes")
                        } else {
                            Log.e("CameraScreen", "File doesn't exist after save!")
                            return
                        }

                        focusState = FocusState.FOCUSED

                        scope.launch {
                            try {
                                isAnalyzing = true

                                // Step 1: Analyze the coin
                                val prediction = if (coinAnalysisService.isBackendAvailable()) {
                                    Log.d("CameraScreen", "Using real Python backend")
                                    coinAnalysisService.analyzeCoin(file.absolutePath)
                                } else {
                                    Log.d("CameraScreen", "Using mock analysis")
                                    coinAnalysisService.analyzeCoinMock(file.absolutePath)
                                }

                                isAnalyzing = false

                                if (prediction == null) {
                                    Log.e("CameraScreen", "Analysis failed")
                                    // Navigate anyway with null prediction
                                    onNavigateToResult(file.absolutePath, null)
                                    return@launch
                                }

                                coinPrediction = prediction
                                Log.d("CameraScreen", "Prediction: ${prediction.coinType}, confidence: ${prediction.confidence}")

                                // Step 2: Build coin data
                                val coinName = "${prediction.denomination ?: prediction.coinType}, ${prediction.country}, ${prediction.year}"
                                val referencePrice = prediction.estimatedValue ?: "$0.67-$1.06"

                                Log.d("CameraScreen", "Coin name: $coinName, Price: $referencePrice")

                                val userId = authManager.getUserId()
                                Log.d("CameraScreen", "User ID: $userId")

                                // Step 3: Save the coin data
                                if (userId != null) {
                                    // User is signed in - save to cloud
                                    uploadState = UploadState.UPLOADING
                                    uploadProgress = 0.1f

                                    try {
                                        Log.d("CameraScreen", "Testing Supabase connection...")
                                        val isConnected = supabaseService.testConnection()

                                        if (!isConnected) {
                                            throw Exception("Cannot connect to Supabase")
                                        }

                                        Log.d("CameraScreen", "Connection OK, uploading image...")
                                        uploadProgress = 0.3f

                                        // Upload image to Supabase storage
                                        val cloudUrl = supabaseService.uploadImage(
                                            file.absolutePath,
                                            userId
                                        )

                                        if (cloudUrl.isBlank()) {
                                            throw Exception("Upload returned empty URL")
                                        }

                                        Log.d("CameraScreen", "Image uploaded to: $cloudUrl")
                                        uploadProgress = 0.6f

                                        // Save coin capture metadata to database
                                        Log.d("CameraScreen", "Saving coin metadata...")

                                        val coinCaptureService = CoinCaptureService(context)
                                        val saveResult = coinCaptureService.saveCoinCapture(
                                            accessToken = accessToken,
                                            coinName = coinName,
                                            referencePrice = referencePrice,
                                            country = prediction.country,
                                            year = prediction.year,
                                            denomination = prediction.denomination ?: prediction.coinType,
                                            confidence = prediction.confidence,
                                            imageUrl = cloudUrl,
                                            localPath = file.absolutePath,
                                            collectionId = null
                                        )

                                        uploadProgress = 1.0f
                                        delay(300)

                                        saveResult.fold(
                                            onSuccess = { capture ->
                                                capturedCloudUrl = cloudUrl
                                                uploadState = UploadState.SUCCESS
                                                Log.d("CameraScreen", "✅ SUCCESS: Saved capture to Supabase: ${capture.id}")

                                                delay(1500) // Show success message
                                                uploadState = UploadState.IDLE

                                                // NOW navigate after successful save
                                                onNavigateToResult(file.absolutePath, prediction)
                                            },
                                            onFailure = { error ->
                                                Log.e("CameraScreen", "❌ FAILED: Save to Supabase failed: ${error.message}", error)
                                                uploadState = UploadState.FAILED

                                                // Fallback to local storage
                                                Log.d("CameraScreen", "Falling back to local storage...")
                                                val localStorage = LocalCoinStorage(context)
                                                val localCapture = localStorage.saveLocal(
                                                    coinName = coinName,
                                                    referencePrice = referencePrice,
                                                    country = prediction.country,
                                                    year = prediction.year,
                                                    denomination = prediction.denomination ?: prediction.coinType,
                                                    confidence = prediction.confidence,
                                                    localPath = file.absolutePath
                                                )

                                                Log.d("CameraScreen", "✅ Saved locally with ID: ${localCapture.id}")

                                                delay(1500)
                                                uploadState = UploadState.IDLE

                                                // Navigate after local save
                                                onNavigateToResult(file.absolutePath, prediction)
                                            }
                                        )

                                    } catch (e: Exception) {
                                        Log.e("CameraScreen", "❌ Upload/Save error: ${e.message}", e)
                                        uploadState = UploadState.FAILED

                                        // Save locally as fallback
                                        Log.d("CameraScreen", "Exception caught, saving locally...")
                                        try {
                                            val localStorage = LocalCoinStorage(context)
                                            val localCapture = localStorage.saveLocal(
                                                coinName = coinName,
                                                referencePrice = referencePrice,
                                                country = prediction.country,
                                                year = prediction.year,
                                                denomination = prediction.denomination ?: prediction.coinType,
                                                confidence = prediction.confidence,
                                                localPath = file.absolutePath
                                            )

                                            Log.d("CameraScreen", "✅ Saved locally with ID: ${localCapture.id}")
                                        } catch (localError: Exception) {
                                            Log.e("CameraScreen", "❌ Local save also failed: ${localError.message}", localError)
                                        }

                                        delay(1500)
                                        uploadState = UploadState.IDLE

                                        // Navigate anyway
                                        onNavigateToResult(file.absolutePath, prediction)
                                    }
                                } else {
                                    // User not signed in - save locally only
                                    Log.d("CameraScreen", "No user ID, saving locally...")

                                    try {
                                        val localStorage = LocalCoinStorage(context)
                                        val localCapture = localStorage.saveLocal(
                                            coinName = coinName,
                                            referencePrice = referencePrice,
                                            country = prediction.country,
                                            year = prediction.year,
                                            denomination = prediction.denomination ?: prediction.coinType,
                                            confidence = prediction.confidence,
                                            localPath = file.absolutePath
                                        )

                                        Log.d("CameraScreen", "✅ Saved locally with ID: ${localCapture.id}")

                                        // Show auth required dialog
                                        showAuthRequired = true
                                        delay(500)

                                        // Navigate after local save
                                        onNavigateToResult(file.absolutePath, prediction)

                                    } catch (e: Exception) {
                                        Log.e("CameraScreen", "❌ Local save failed: ${e.message}", e)
                                        // Navigate anyway
                                        onNavigateToResult(file.absolutePath, prediction)
                                    }
                                }

                            } catch (e: Exception) {
                                Log.e("CameraScreen", "❌ Critical error in capture flow: ${e.message}", e)
                                isAnalyzing = false
                                uploadState = UploadState.IDLE
                                // Navigate with null prediction
                                onNavigateToResult(file.absolutePath, null)
                            }
                        }
                    }

                    override fun onError(exc: ImageCaptureException) {
                        focusState = FocusState.FOCUSED
                        Log.e("CameraScreen", "Capture failed: ${exc.message}", exc)
                        when (exc.imageCaptureError) {
                            ImageCapture.ERROR_CAMERA_CLOSED -> {
                                Log.e("CameraScreen", "Camera was closed")
                            }

                            ImageCapture.ERROR_FILE_IO -> {
                                Log.e("CameraScreen", "File I/O error - check permissions")
                            }

                            else -> {
                                Log.e("CameraScreen", "Unknown error: ${exc.cause}")
                            }
                        }
                    }
                }
            )
        }
    }


    Box(modifier = Modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            CameraPreview(
                isFlashOn = isFlashOn,
                onImageCaptureReady = { capture -> imageCapture = capture },
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
            )

            // Top Bar (Flash & Close)
            TopControlsBar(
                isFlashOn = isFlashOn,
                onFlashToggle = { isFlashOn = !isFlashOn },
                onClose = { /* Handle close */ },
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Simple Instructions
            Text(
                text = "Align coin in center",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 50.dp)
            )

            // Square Focus Frame with Status
            FocusFrame(
                focusState = focusState,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-40).dp)
            )

            // Bottom Controls
            BottomControlsBar(
                onCaptureClick = { capturePhoto() },
                onNavigateToSnapHistory = onNavigateToSnapHistory,
                onSnapTipsClick = { showSnapTips = true },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Upload Status Overlay
            when (uploadState) {
                UploadState.UPLOADING -> UploadProgressOverlay(progress = uploadProgress)
                UploadState.SUCCESS -> UploadSuccessOverlay()
                UploadState.FAILED -> UploadFailedOverlay()
                else -> {}
            }

            // Snap Tips Dialog
            if (showSnapTips) {
                SnapTipsDialog(onDismiss = { showSnapTips = false })
            }

            // Auth Required Dialog
            if (showAuthRequired) {
                AuthRequiredDialog(
                    onDismiss = { showAuthRequired = false },
                    onSignIn = {
                        // Navigate to sign in screen
                        // You'll need to implement this navigation
                        showAuthRequired = false
                    }
                )
            }

        } else {
            PermissionDeniedScreen(
                onRequestPermission = {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            )
        }
    }
}

// Add these new UI components

@Composable
fun UploadProgressOverlay(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(100.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.size(100.dp),
                    strokeWidth = 8.dp,
                    color = Color(0xFF4CAF50)
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                "Uploading to cloud...",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun UploadSuccessOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4CAF50)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Success",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
            Text(
                "Uploaded to cloud!",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Your coin image is now saved across all devices",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun UploadFailedOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF44336)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Error,
                    contentDescription = "Error",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
            Text(
                "Upload failed",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Image saved locally only",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun AuthRequiredDialog(
    onDismiss: () -> Unit,
    onSignIn: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Sign In Required",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = cs.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Sign in to save your coin images to the cloud and:",
                    fontSize = 14.sp,
                    color = cs.onSurfaceVariant
                )
                Text("• Access from any device", fontSize = 14.sp, color = cs.onSurfaceVariant)
                Text("• Never lose your coin collection", fontSize = 14.sp, color = cs.onSurfaceVariant)
                Text("• Get AI-powered coin identification", fontSize = 14.sp, color = cs.onSurfaceVariant)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSignIn()
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = cs.primary)
            ) {
                Text("Sign In", fontWeight = FontWeight.Bold, color = cs.onPrimary)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continue without cloud", color = cs.onSurfaceVariant)
            }
        }
    )
}

// ============================================
// CAMERA PREVIEW COMPONENT
// ============================================

@Composable
fun CameraPreview(
    isFlashOn: Boolean,
    onImageCaptureReady: (ImageCapture) -> Unit,  // NEW: Pass image capture to parent
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var camera by remember { mutableStateOf<androidx.camera.core.Camera?>(null) }

    // Create image capture once
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    // Notify parent that image capture is ready
    LaunchedEffect(imageCapture) {
        onImageCaptureReady(imageCapture)
    }

    DisposableEffect(Unit) {
        onDispose {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                try {
                    cameraProviderFuture.get().unbindAll()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(context))
        }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                try {
                    cameraProvider.unbindAll()
                    camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageCapture  // Add image capture use case
                    )
                    camera?.cameraControl?.enableTorch(isFlashOn)
                } catch (exc: Exception) {
                    exc.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        },
        update = { previewView ->
            camera?.cameraControl?.enableTorch(isFlashOn)
        },
        modifier = modifier
    )
}

// ============================================
// TOP CONTROLS BAR
// ============================================

@Composable
fun TopControlsBar(
    isFlashOn: Boolean,
    onFlashToggle: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onFlashToggle,
            modifier = Modifier
                .size(48.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(
                imageVector = if (isFlashOn) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                contentDescription = "Flash",
                tint = if (isFlashOn) cs.primary else Color.White
            )
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .size(48.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close",
                tint = Color.White
            )
        }
    }
}

// ============================================
// FOCUS FRAME - FIXED: Green text when FOCUSED, removed double border
// ============================================

@Composable
fun FocusFrame(
    focusState: FocusState,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme

    val infiniteTransition = rememberInfiniteTransition(label = "focus")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Status Message - FIXED: Green text when FOCUSED
        AnimatedContent(
            targetState = focusState,
            transitionSpec = {
                fadeIn() + slideInVertically() togetherWith fadeOut() + slideOutVertically()
            },
            label = "focusStatus"
        ) { state ->
            Surface(
                color = when (state) {
                    FocusState.SEARCHING -> Color.White.copy(alpha = 0.9f)
                    FocusState.FOCUSED -> Color(0xFF4CAF50).copy(alpha = 0.95f) // Green background
                    FocusState.CAPTURING -> cs.primary.copy(alpha = 0.95f)
                },
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = when (state) {
                        FocusState.SEARCHING -> "Focus on the coin"
                        FocusState.FOCUSED -> "Nailed it! Now take a shot"
                        FocusState.CAPTURING -> "Capturing..."
                    },
                    color = if (state == FocusState.SEARCHING) Color.Black else Color.White, // White text on green
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // FIXED: Just corner brackets, no border box
        Box(
            modifier = Modifier.size(280.dp),
            contentAlignment = Alignment.Center
        ) {
            // Corner Brackets ONLY
            CornerBrackets(
                color = when (focusState) {
                    FocusState.SEARCHING -> Color.White.copy(alpha = alpha)
                    FocusState.FOCUSED -> Color(0xFF4CAF50) // Green brackets
                    FocusState.CAPTURING -> cs.primary
                }
            )

            // Center crosshair
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

// FIXED: Removed duplicate border, just brackets
@Composable
fun BoxScope.CornerBrackets(color: Color) {
    val bracketLength = 40.dp
    val bracketThickness = 4.dp

    // Top-Left
    Box(
        modifier = Modifier
            .align(Alignment.TopStart)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(bracketLength)
                .height(bracketThickness)
                .background(color, RoundedCornerShape(2.dp))
        )
        Box(
            modifier = Modifier
                .width(bracketThickness)
                .height(bracketLength)
                .background(color, RoundedCornerShape(2.dp))
        )
    }

    // Top-Right
    Box(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(bracketLength)
                .height(bracketThickness)
                .background(color, RoundedCornerShape(2.dp))
                .align(Alignment.TopEnd)
        )
        Box(
            modifier = Modifier
                .width(bracketThickness)
                .height(bracketLength)
                .background(color, RoundedCornerShape(2.dp))
                .align(Alignment.TopEnd)
        )
    }

    // Bottom-Left
    Box(
        modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(bracketLength)
                .height(bracketThickness)
                .background(color, RoundedCornerShape(2.dp))
                .align(Alignment.BottomStart)
        )
        Box(
            modifier = Modifier
                .width(bracketThickness)
                .height(bracketLength)
                .background(color, RoundedCornerShape(2.dp))
                .align(Alignment.BottomStart)
        )
    }

    // Bottom-Right
    Box(
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(bracketLength)
                .height(bracketThickness)
                .background(color, RoundedCornerShape(2.dp))
                .align(Alignment.BottomEnd)
        )
        Box(
            modifier = Modifier
                .width(bracketThickness)
                .height(bracketLength)
                .background(color, RoundedCornerShape(2.dp))
                .align(Alignment.BottomEnd)
        )
    }
}

// ============================================
// BOTTOM CONTROLS BAR
// ============================================

@Composable
fun BottomControlsBar(
    onCaptureClick: () -> Unit,
    onNavigateToSnapHistory: () -> Unit,
    onSnapTipsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp, start = 24.dp, end = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable(onClick = onNavigateToSnapHistory)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Image,
                    contentDescription = "Photos",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Photos",
                color = Color.White,
                fontSize = 11.sp
            )
        }

        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(onClick = onCaptureClick),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable(onClick = onSnapTipsClick)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "Snap Tips",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Snap Tips",
                color = Color.White,
                fontSize = 11.sp
            )
        }
    }
}

// ============================================
// SNAP TIPS DIALOG
// ============================================

@Composable
fun SnapTipsDialog(onDismiss: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current

    val sharedPreferences = remember {
        context.getSharedPreferences("camera_prefs", android.content.Context.MODE_PRIVATE)
    }

    AlertDialog(
        onDismissRequest = {
            sharedPreferences.edit().putBoolean("snap_tips_shown", true).apply()
            onDismiss()
        },
        containerColor = cs.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Snap Tips",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = cs.onSurface
                )

                IconButton(
                    onClick = {
                        sharedPreferences.edit().putBoolean("snap_tips_shown", true).apply()
                        onDismiss()
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = cs.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TipItemWithImage(
                    imageRes = R.drawable.tip_good_lighting,
                    isGood = true,
                    title = "Good Lighting",
                    description = "Clear, well-lit coin"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TipItemWithImageSmall(
                        imageRes = R.drawable.tip_too_dark,
                        title = "Too dark"
                    )
                    TipItemWithImageSmall(
                        imageRes = R.drawable.tip_multiple_coins,
                        title = "Multiple coins"
                    )
                    TipItemWithImageSmall(
                        imageRes = R.drawable.tip_too_blurry,
                        title = "Too blurry"
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    sharedPreferences.edit().putBoolean("snap_tips_shown", true).apply()
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = cs.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "Got It",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = cs.onPrimary
                )
            }
        }
    )
}

@Composable
fun TipItemWithImage(
    imageRes: Int,
    isGood: Boolean,
    title: String,
    description: String
) {
    val cs = MaterialTheme.colorScheme

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                modifier = Modifier
                    .size(180.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            if (isGood) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = (-10).dp, y = 10.dp)
                        .clip(CircleShape)
                        .background(cs.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = cs.onPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = cs.onSurface
        )
        Text(
            text = description,
            fontSize = 13.sp,
            color = cs.onSurfaceVariant
        )
    }
}

@Composable
fun TipItemWithImageSmall(
    imageRes: Int,
    title: String
) {
    val cs = MaterialTheme.colorScheme

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(90.dp)
    ) {
        Box {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = (-5).dp, y = 5.dp)
                    .clip(CircleShape)
                    .background(cs.error),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = null,
                    tint = cs.onError,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = cs.onSurface
        )
    }
}

@Composable
fun ProcessingOverlay() {
    val cs = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                color = cs.primary,
                modifier = Modifier.size(60.dp),
                strokeWidth = 6.dp
            )
            Text(
                "Analyzing coin...",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Please wait",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun PermissionDeniedScreen(onRequestPermission: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CameraAlt,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(80.dp)
            )

            Text(
                "Camera Permission Required",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = cs.onBackground
            )

            Text(
                "Sinsilyo needs camera access to identify coins",
                fontSize = 14.sp,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onRequestPermission,
                colors = ButtonDefaults.buttonColors(containerColor = cs.primary)
            ) {
                Text("Grant Permission", fontWeight = FontWeight.Bold, color = cs.onPrimary)
            }
        }
    }
}