package com.example.coinidentifier.FrontEndUIUX.Screens.scan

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
import androidx.compose.runtime.Composable
import androidx.compose.foundation.*
import androidx.compose.material3.*
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.coinidentifier.R
import com.example.coinidentifier.utils.SettingsManager
import com.example.coinidentifier.utils.HapticFeedbackHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import com.example.coinidentifier.data.*
import com.example.coinidentifier.utils.SoundHelper
import com.example.coinidentifier.utils.TTSHelper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.coinidentifier.CoinResult
import com.example.coinidentifier.MockCoinResults
import com.example.coinidentifier.backend.models.CameraViewModel
import com.example.coinidentifier.backend.services.CoinCaptureService
import com.example.coinidentifier.backend.services.LocalCoinStorage
import com.example.coinidentifier.data.CoinAnalysisService
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.filled.CloudOff

// ============================================
// DATA CLASSES - SIMPLIFIED
// ============================================

enum class CameraState {
    IDLE,           // Ready to capture
    CAPTURING,      // Taking photo
    ANALYZING       // Processing image
}

enum class UploadState {
    IDLE, UPLOADING, SUCCESS, LOCAL_ONLY, FAILED
}

// ============================================
// MAIN CAMERA SCREEN - SIMPLIFIED
// ============================================

fun CoinPrediction?.toCoinResult(): CoinResult {
    if (this == null) {
        return MockCoinResults.getNotNGC().copy(confidence = 0f)
    }

    val coinTypeLower = this.coinType.lowercase().trim()
    val denominationLower = this.denomination?.lowercase()?.trim() ?: ""
    val searchStr = "$coinTypeLower $denominationLower"

    Log.d("CoinPrediction", "Matching: coinType='$coinTypeLower', denomination='$denominationLower'")

    val matchedResult = when {
        (searchStr.contains(Regex("\\b1\\b")) &&
                !searchStr.contains("10") &&
                !searchStr.contains("20")) ||
                searchStr.contains("one peso") -> {
            Log.d("CoinPrediction", "âœ… Matched: 1 Peso")
            MockCoinResults.getOnePeso()
        }

        searchStr.contains(Regex("\\b5\\b")) ||
                searchStr.contains("five peso") -> {
            Log.d("CoinPrediction", "âœ… Matched: 5 Peso")
            MockCoinResults.getFivePeso()
        }

        searchStr.contains("10") ||
                searchStr.contains("ten peso") -> {
            Log.d("CoinPrediction", "âœ… Matched: 10 Peso")
            MockCoinResults.getTenPeso()
        }

        searchStr.contains("20") ||
                searchStr.contains("twenty peso") -> {
            Log.d("CoinPrediction", "âœ… Matched: 20 Peso")
            MockCoinResults.getTwentyPeso()
        }

        else -> {
            Log.w("CoinPrediction", "âš ï¸ No match found for: '$searchStr'")
            MockCoinResults.getNotNGC()
        }
    }

    return matchedResult.copy(
        confidence = this.confidence,
        referencePrice = this.estimatedValue ?: matchedResult.referencePrice,
        country = this.country ?: matchedResult.country,
        yearsOfMinting = this.year ?: matchedResult.yearsOfMinting,
    )
}

@Composable
fun CameraScreen(
    onResultReady: (imagePath: String, coinResult: CoinResult?) -> Unit = { _, _ -> },
    onNavigateToSnapHistory: () -> Unit = {},
    onClose: () -> Unit = {},
    onAddToHistory: (CoinResult, String) -> Unit = { _, _ -> },
    viewModel: CameraViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cs = MaterialTheme.colorScheme
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    androidx.activity.compose.BackHandler(onBack = onClose)

    // Settings Manager
    val settingsManager = remember { SettingsManager.getInstance(context) }
    val soundHelper = remember { SoundHelper(context) }
    // ✅ CHANGE: Use singleton TTSHelper (persists across screens)
    val ttsHelper = remember { TTSHelper.getInstance(context) }
    val hapticHelper = remember { HapticFeedbackHelper(context) }

    // Initialize services
    val supabaseService = remember { SupabaseService(context) }
    val coinCaptureService = remember { CoinCaptureService(context) }
    val authManager = remember { AuthManager(context) }
    val coinAnalysisService = remember { CoinAnalysisService(context) }
    val session by remember { mutableStateOf(authManager.getCurrentSession()) }
    val accessToken = session?.accessToken ?: ""
    val userId = authManager.getUserId()

    val showGrid by settingsManager.showGrid.collectAsState()
    val soundEnabled by settingsManager.soundEnabled.collectAsState()
    val hapticEnabled by settingsManager.hapticFeedback.collectAsState()
    val ttsEnabled by settingsManager.ttsEnabled.collectAsState()

    // ✅ CHANGE: Don't dispose TTSHelper (it's a singleton)
    DisposableEffect(Unit) {
        onDispose {
            soundHelper.release()
            // ❌ DON'T call ttsHelper.release() here - it's a singleton
        }
    }

    // Permission state
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    var hasStoragePermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // ✅ FIX: Announce camera ready EVERY time screen opens (not just first time)
    LaunchedEffect(ttsEnabled) {
        if (ttsEnabled) {
            delay(800)  // Wait for camera to initialize
            ttsHelper.announceCameraReady()  // "Camera ready"
            delay(1200)  // Wait for first message to finish
            ttsHelper.announcePositioning()  // "Position the coin in the center..."
            Log.d("CameraScreen", "🔊 Camera announcements completed")
        }
    }


    // Camera states - SIMPLIFIED
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraState by remember { mutableStateOf(CameraState.IDLE) }
    var capturedImagePath by remember { mutableStateOf<String?>(null) }
    var isFlashOn by remember { mutableStateOf(false) }
    var showSnapTips by remember { mutableStateOf(false) }
    var uploadState by remember { mutableStateOf(UploadState.IDLE) }
    var showAuthRequired by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableStateOf(0f) }
    var coinPrediction by remember { mutableStateOf<CoinPrediction?>(null) }
    var coinResult by remember { mutableStateOf<CoinResult?>(null) }

    // Show tips only on first launch
    LaunchedEffect(Unit) {
        val sharedPreferences = context.getSharedPreferences("camera_prefs", android.content.Context.MODE_PRIVATE)
        val hasShownTips = sharedPreferences.getBoolean("snap_tips_shown", false)

        if (!hasShownTips) {
            delay(500)
            showSnapTips = true
        }
    }

    // âœ… ANNOUNCE ONCE when camera opens
    /*LaunchedEffect(Unit) {
        if (ttsEnabled) {
            delay(1500)  // Longer delay to ensure camera is fully ready
            ttsHelper.speak("Position the coin in the center, then tap the capture button")
            Log.d("CameraScreen", "ðŸ“¢ TTS: Announced camera ready")
        }
    }*/

    // Permission launchers
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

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

    // Helper function for local save
    suspend fun saveToDatabaseLocally(
        localPath: String,
        coinName: String,
        referencePrice: String,
        prediction: CoinPrediction
    ) {
        try {
            val localStorage = LocalCoinStorage(context)
            localStorage.saveLocal(
                coinName = coinName,
                referencePrice = referencePrice,
                country = prediction.country,
                year = prediction.year,
                denomination = prediction.denomination ?: prediction.coinType,
                confidence = prediction.confidence,
                localPath = localPath
            )

            Log.d("CameraScreen", "âœ… Saved locally")
            uploadState = UploadState.LOCAL_ONLY
            delay(1500)
            uploadState = UploadState.IDLE
        } catch (e: Exception) {
            Log.e("CameraScreen", "âŒ Local save failed: ${e.message}")
            uploadState = UploadState.FAILED
            delay(1500)
            uploadState = UploadState.IDLE
        }
    }

    // ✅ FIX: Handle upload state changes from ViewModel
    val vmUploadState by viewModel.uploadState.collectAsState()

    LaunchedEffect(vmUploadState) {
        when (val state = vmUploadState) {
            is com.example.coinidentifier.backend.models.UploadState.Loading -> {
                Log.d("CameraScreen", "⏳ Uploading to cloud...")
                uploadState = UploadState.UPLOADING
                uploadProgress = 0.5f
            }
            is com.example.coinidentifier.backend.models.UploadState.Success -> {
                Log.d("CameraScreen", "✅ Upload completed: ${state.url}")
                uploadProgress = 1.0f

                scope.launch {
                    try {
                        val coinName = "${coinPrediction?.denomination ?: coinPrediction?.coinType}, ${coinPrediction?.country}, ${coinPrediction?.year}"
                        val referencePrice = coinPrediction?.estimatedValue ?: "$0.67-$1.06"

                        if (userId != null && accessToken.isNotEmpty()) {
                            val saveResult = coinCaptureService.saveCoinCapture(
                                accessToken = accessToken,
                                coinName = coinName,
                                referencePrice = referencePrice,
                                country = coinPrediction?.country,
                                year = coinPrediction?.year,
                                denomination = coinPrediction?.denomination ?: coinPrediction?.coinType,
                                confidence = coinPrediction?.confidence ?: 0f,
                                imageUrl = state.url,
                                localPath = capturedImagePath ?: "",
                                coinResult = coinResult ?: MockCoinResults.getNotNGC()
                            )

                            saveResult.fold(
                                onSuccess = {
                                    Log.d("CameraScreen", "✅ Metadata saved to scan_history")
                                    uploadState = UploadState.SUCCESS
                                    delay(2000) // ✅ Show success for 2 seconds
                                    uploadState = UploadState.IDLE // ✅ CRITICAL FIX
                                    viewModel.resetUploadState()
                                },
                                onFailure = { error ->
                                    Log.e("CameraScreen", "❌ Metadata save failed: ${error.message}")
                                    uploadState = UploadState.FAILED
                                    delay(3000)
                                    uploadState = UploadState.IDLE // ✅ CRITICAL FIX
                                    viewModel.resetUploadState()
                                }
                            )
                        } else {
                            Log.w("CameraScreen", "⚠️ No auth - showing success anyway")
                            uploadState = UploadState.SUCCESS
                            delay(2000)
                            uploadState = UploadState.IDLE // ✅ CRITICAL FIX
                            viewModel.resetUploadState()
                        }
                    } catch (e: Exception) {
                        Log.e("CameraScreen", "❌ Error saving metadata: ${e.message}", e)
                        uploadState = UploadState.FAILED
                        delay(3000)
                        uploadState = UploadState.IDLE // ✅ CRITICAL FIX
                        viewModel.resetUploadState()
                    }
                }
            }
            is com.example.coinidentifier.backend.models.UploadState.Error -> {
                Log.e("CameraScreen", "❌ Upload error: ${state.message}")

                // Save locally when upload fails
                coinPrediction?.let { prediction ->
                    capturedImagePath?.let { path ->
                        val coinName = "${prediction.denomination ?: prediction.coinType}, ${prediction.country}, ${prediction.year}"
                        val referencePrice = prediction.estimatedValue ?: "$0.67-$1.06"

                        scope.launch {
                            saveToDatabaseLocally(path, coinName, referencePrice, prediction)
                        }
                    }
                }

                uploadState = UploadState.FAILED
                delay(3000) // ✅ Show error for 3 seconds
                uploadState = UploadState.IDLE // ✅ CRITICAL FIX
                viewModel.resetUploadState()
            }
            is com.example.coinidentifier.backend.models.UploadState.Idle -> {
                // Already idle - do nothing
            }
        }
    }

    // ✅ FIX: Simplified background save function
    fun saveCaptureToDatabaseAsync(
        file: File,
        prediction: CoinPrediction,
        userId: String?
    ) {
        scope.launch {
            try {
                if (userId != null && accessToken.isNotEmpty()) {
                    Log.d("CameraScreen", "📤 Starting cloud upload via ViewModel...")
                    viewModel.uploadImage(file.absolutePath, userId)
                } else {
                    Log.d("CameraScreen", "💾 No auth - saving locally only")
                    val coinName = "${prediction.denomination ?: prediction.coinType}, ${prediction.country}, ${prediction.year}"
                    val referencePrice = prediction.estimatedValue ?: "$0.67-$1.06"
                    saveToDatabaseLocally(file.absolutePath, coinName, referencePrice, prediction)

                    // Optionally show auth dialog
                    showAuthRequired = true
                }
            } catch (e: Exception) {
                Log.e("CameraScreen", "❌ Save error: ${e.message}", e)
                uploadState = UploadState.FAILED
                delay(3000)
                uploadState = UploadState.IDLE
            }
        }
    }

    fun capturePhoto() {
        if (imageCapture != null && cameraState == CameraState.IDLE) {
            // ✅ CHANGED: Use stronger CAPTURE haptic instead of CLICK
            if (hapticEnabled) {
                hapticHelper.performHapticFeedback(HapticFeedbackHelper.HapticType.CAPTURE)
            }

            // Play camera shutter sound
            if (soundEnabled) {
                soundHelper.playScanSound()
            }

            cameraState = CameraState.CAPTURING

            val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            val saveDir = storageDir?.takeIf { it.exists() || it.mkdirs() } ?: context.cacheDir
            val file = File(saveDir, "coin_${System.currentTimeMillis()}.jpg")

            Log.d("CameraScreen", "Saving image to: ${file.absolutePath}")

            val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()

            imageCapture?.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        if (!file.exists()) {
                            Log.e("CameraScreen", "File doesn't exist after save!")
                            cameraState = CameraState.IDLE
                            return
                        }

                        Log.d("CameraScreen", "✅ File saved successfully: ${file.length()} bytes")
                        capturedImagePath = file.absolutePath

                        scope.launch {
                            try {
                                // ✅ CHANGE STATE TO ANALYZING
                                cameraState = CameraState.ANALYZING

                                // ✅ FIX: Use speakFast for quick announcement
                                if (ttsEnabled) {
                                    ttsHelper.speakFast("Analyzing coin")
                                    Log.d("CameraScreen", "🔊 TTS: Analyzing coin (FAST)")
                                }

                                // ✅ ADD: Minimum delay to let announcement play
                                delay(800)

                                if (!file.canRead() || file.length() == 0L) {
                                    Log.e("CameraScreen", "❌ Invalid File")
                                    cameraState = CameraState.IDLE

                                    if (ttsEnabled) {
                                        ttsHelper.speak("Unable to process image. Please try again.")
                                    }

                                    onResultReady(file.absolutePath, MockCoinResults.getNotNGC())
                                    return@launch
                                }

                                val fileSize = file.length()
                                Log.d("CameraScreen", "📄 Analyzing saved file: ${file.name} (${fileSize} bytes)")

                                // Analyze the saved file
                                Log.d("CameraScreen", "🔍 Starting analysis on saved JPG file...")
                                val prediction = coinAnalysisService.analyzeCoin(file.absolutePath)

                                if (prediction == null) {
                                    Log.e("CameraScreen", "❌ Analysis returned null")
                                    cameraState = CameraState.IDLE

                                    if (ttsEnabled) {
                                        ttsHelper.speak("Coin not recognized. Please try again with better lighting.")
                                    }

                                    onResultReady(file.absolutePath, MockCoinResults.getNotNGC())
                                    return@launch
                                }

                                // Log the prediction
                                Log.d("CameraScreen", "========== RAW PREDICTION ==========")
                                Log.d("CameraScreen", "coinType: '${prediction.coinType}'")
                                Log.d("CameraScreen", "denomination: '${prediction.denomination}'")
                                Log.d("CameraScreen", "confidence: ${prediction.confidence}")
                                Log.d("CameraScreen", "country: '${prediction.country}'")
                                Log.d("CameraScreen", "year: '${prediction.year}'")
                                Log.d("CameraScreen", "estimatedValue: '${prediction.estimatedValue}'")
                                Log.d("CameraScreen", "====================================")

                                // Convert to CoinResult
                                val result = prediction.toCoinResult()

                                coinPrediction = prediction
                                coinResult = result

                                Log.d("CameraScreen", "========== MAPPED RESULT ==========")
                                Log.d("CameraScreen", "denomination: '${result.denomination}'")
                                Log.d("CameraScreen", "denominationSymbol: '${result.denominationSymbol}'")
                                Log.d("CameraScreen", "confidence: ${result.confidence}")
                                Log.d("CameraScreen", "referencePrice: '${result.referencePrice}'")
                                Log.d("CameraScreen", "====================================")

                                // ✅ NEW: Haptic feedback when result is ready
                                if (hapticEnabled) {
                                    if (result.isNGC && result.confidence >= 0.5f) {
                                        // Success haptic for valid coin
                                        hapticHelper.performHapticFeedback(HapticFeedbackHelper.HapticType.SUCCESS)
                                    } else {
                                        // Error haptic for unrecognized coin
                                        hapticHelper.performHapticFeedback(HapticFeedbackHelper.HapticType.ERROR)
                                    }
                                }

                                // ✅ FIX: TTS announcement BEFORE navigation
                                // Using speakQueued so it doesn't interrupt the "Analyzing" message
                                if (ttsEnabled) {
                                    Log.d("CameraScreen", "🔊 TTS Enabled - Announcing result")
                                    if (result.isNGC && result.confidence >= 0.5f) {
                                        Log.d("CameraScreen", "🔢 Announcing: ${result.denomination}")
                                        // Queue the announcement - it will play even after navigation
                                        ttsHelper.announceCoin(result.denomination)
                                    } else if (!result.isNGC) {
                                        Log.d("CameraScreen", "🔢 Announcing: Not NGC")
                                        ttsHelper.speakQueued("This coin is not from the new generation currency series.")
                                    } else {
                                        Log.d("CameraScreen", "🔢 Announcing: Low confidence")
                                        ttsHelper.speakQueued("Coin recognition uncertain. Please try again.")
                                    }
                                } else {
                                    Log.d("CameraScreen", "🔇 TTS Disabled")
                                }

                                // Save to history automatically
                                onAddToHistory(result, file.absolutePath)

                                // Save in background (don't block navigation)
                                saveCaptureToDatabaseAsync(
                                    file = file,
                                    prediction = prediction,
                                    userId = authManager.getUserId()
                                )

                                // ✅ ADD: Small delay to ensure TTS starts before navigation
                                delay(200)

                                // Reset state and navigate - TTS will continue in background
                                cameraState = CameraState.IDLE

                                Log.d("CameraScreen", "✅ Navigating with prediction: ${prediction.denomination ?: prediction.coinType}")
                                onResultReady(file.absolutePath, result)

                            } catch (e: Exception) {
                                Log.e("CameraScreen", "❌ Critical error: ${e.message}", e)
                                cameraState = CameraState.IDLE
                                uploadState = UploadState.IDLE

                                if (ttsEnabled) {
                                    ttsHelper.speak("An error occurred. Please try again.")
                                }

                                onResultReady(file.absolutePath, MockCoinResults.getNotNGC())
                            }
                        }
                    }

                    override fun onError(exc: ImageCaptureException) {
                        cameraState = CameraState.IDLE
                        Log.e("CameraScreen", "❌ Capture failed: ${exc.message}", exc)
                        if (ttsEnabled) {
                            ttsHelper.speak("Image capture failed. Please try again.")
                        }
                    }
                }
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            // Camera Preview
            CameraPreview(
                isFlashOn = isFlashOn,
                onImageCaptureReady = { capture -> imageCapture = capture },
                modifier = Modifier.fillMaxSize()
            )

            // Dark overlay for better UI visibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
            )

            // Grid Overlay (if enabled)
            if (showGrid) {
                GridOverlay(modifier = Modifier.fillMaxSize())
            }

            // Top Bar (Flash & Close)
            TopControlsBar(
                isFlashOn = isFlashOn,
                onFlashToggle = { isFlashOn = !isFlashOn },
                onClose = onClose,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // âœ… SIMPLIFIED FOCUS FRAME
            SimpleFocusFrame(
                cameraState = cameraState,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-40).dp)
            )

            // Bottom Controls
            BottomControlsBar(
                onCaptureClick = { capturePhoto() },
                onNavigateToSnapHistory = onNavigateToSnapHistory,
                onSnapTipsClick = { showSnapTips = true },
                isEnabled = cameraState == CameraState.IDLE,
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Analyzing Overlay with fade animation
            AnimatedVisibility(
                visible = cameraState == CameraState.ANALYZING,
                enter = fadeIn(animationSpec = tween(300)),
                exit = fadeOut(animationSpec = tween(300))
            ) {
                AnalyzingOverlay()
            }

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
                        showAuthRequired = false
                    }
                )
            }

        } else {
            // Permission Denied Screen
            PermissionDeniedScreen(
                onRequestPermission = {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            )
        }
    }
}

// ✅ ADD: New overlay component for failed uploads
@Composable
fun UploadFailedOverlay() {
    val cs = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(cs.errorContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudOff,
                    contentDescription = "Failed",
                    tint = cs.error,
                    modifier = Modifier.size(40.dp)
                )
            }
            Text(
                "Upload Failed",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Saved locally on your device",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ============================================
// SIMPLIFIED CAMERA PREVIEW (NO DETECTION)
// ============================================

@Composable
fun CameraPreview(
    isFlashOn: Boolean,
    onImageCaptureReady: (ImageCapture) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var camera by remember { mutableStateOf<androidx.camera.core.Camera?>(null) }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setJpegQuality(95)
            .build()
    }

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
                        imageCapture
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
// âœ… SIMPLIFIED FOCUS FRAME
// ============================================

@Composable
fun SimpleFocusFrame(
    cameraState: CameraState,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Status Message
        Surface(
            color = when (cameraState) {
                CameraState.IDLE -> Color.White.copy(alpha = 0.9f)
                CameraState.CAPTURING -> cs.primary.copy(alpha = 0.95f)
                CameraState.ANALYZING -> Color(0xFFFFCA28).copy(alpha = 0.95f)
            },
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = when (cameraState) {
                    CameraState.IDLE -> "Position coin in center"
                    CameraState.CAPTURING -> "Capturing..."
                    CameraState.ANALYZING -> "Analyzing coin..."
                },
                color = if (cameraState == CameraState.IDLE) Color.Black else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier.size(280.dp),
            contentAlignment = Alignment.Center
        ) {
            CornerBrackets(
                color = when (cameraState) {
                    CameraState.IDLE -> Color.White
                    CameraState.CAPTURING -> cs.primary
                    CameraState.ANALYZING -> Color(0xFFFFCA28)
                }
            )

            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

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
    isEnabled: Boolean = true,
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
                .background(if (isEnabled) MaterialTheme.colorScheme.primary else Color.Gray)
                .clickable(enabled = isEnabled, onClick = onCaptureClick),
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
// REMAINING UI COMPONENTS (unchanged)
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

@Composable
fun GridOverlay(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.drawBehind {
            val strokeWidth = 2f
            val gridColor = Color.White.copy(alpha = 0.5f)

            val verticalStep = size.width / 3
            for (i in 1..2) {
                val x = verticalStep * i
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = strokeWidth
                )
            }

            val horizontalStep = size.height / 3
            for (i in 1..2) {
                val y = horizontalStep * i
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strokeWidth
                )
            }
        }
    )
}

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
                Text("â€¢ Access from any device", fontSize = 14.sp, color = cs.onSurfaceVariant)
                Text("â€¢ Never lose your coin collection", fontSize = 14.sp, color = cs.onSurfaceVariant)
                Text("â€¢ Get AI-powered coin identification", fontSize = 14.sp, color = cs.onSurfaceVariant)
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

@Composable
fun AnalyzingOverlay() {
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
                color = Color(0xFFFFCA28),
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