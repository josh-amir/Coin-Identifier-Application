package com.example.coinidentifier

import android.Manifest
import android.content.pm.PackageManager
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCapture.FLASH_MODE_OFF
import androidx.camera.core.ImageCapture.OutputFileOptions
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.SocketTimeoutException
import androidx.camera.core.AspectRatio
import kotlinx.serialization.json.Json
import androidx.compose.animation.*

private fun predictCoin(photoFile: File, onResult: (String) -> Unit) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            if (!photoFile.exists()) {
                throw Exception("Photo file not found")
            }

            val requestFile = photoFile
                .asRequestBody("image/jpeg".toMediaTypeOrNull())

            val body = MultipartBody.Part.createFormData(
                "file",
                photoFile.name,
                requestFile
            )

            val response = PythonBackend.api.predictCoin(body)

            // Update UI on Main thread
            withContext(Dispatchers.Main) {
                // Format confidence as percentage
                val confidencePercent = response.confidence * 100
                onResult("${response.coin_type} (${String.format("%.1f", confidencePercent)}%)")
            }

        } catch (e: ConnectException) {
            withContext(Dispatchers.Main) {
                onResult("Error: Server not reachable")
            }
        } catch (e: SocketTimeoutException) {
            withContext(Dispatchers.Main) {
                onResult("Error: Request timeout")
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                onResult("Error: ${e.localizedMessage}")
            }
        }
    }
}

@Composable
fun CameraScreen() {
    val imageCapture = remember { mutableStateOf<ImageCapture?>(null) }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // 1. STATE: Track if we have permission
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // 2. LAUNCHER: This popup asks the user for permission
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCameraPermission = granted
        }
    )

    // 3. EFFECT: Ask for permission as soon as this screen opens
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    // 4. UI: Show Camera OR Show "Permission Denied" text
    if (hasCameraPermission) {
        Box(modifier = Modifier.fillMaxSize()) {
            // This is the actual Camera View
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()

                        // Set up the preview
                        val preview = Preview.Builder()
                            .setTargetAspectRatio(AspectRatio.RATIO_16_9)
                            .build()
                            .also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }

                        // Select the Back Camera
                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                        try {
                            // Unbind any previous use cases
                            cameraProvider.unbindAll()

                            val imageCaptureUseCase = ImageCapture.Builder()
                                .setTargetResolution(Size(224, 224))
                                .setFlashMode(FLASH_MODE_OFF)
                                .build()

                            imageCapture.value = imageCaptureUseCase

                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageCaptureUseCase
                            )
                        } catch (exc: Exception) {
                            // Handle errors (log them)
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            // Overlay Text
            Text(
                text = "Align coin in center",
                color = Color.White,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 50.dp)
            )

            var predictionText by remember { mutableStateOf("Waiting...") }

            Button(
                onClick = {
                    val photoFile = File(context.cacheDir, "coin.jpg")

                    val outputOptions = OutputFileOptions.Builder(photoFile).build()

                    imageCapture.value?.takePicture(
                        outputOptions,
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageSavedCallback {
                            override fun onError(exc: ImageCaptureException) {
                                predictionText = "Capture failed"
                            }

                            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                // Send to backend
                                predictCoin(photoFile) { result ->
                                    predictionText = result
                                }
                            }
                        }
                    )
                },
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp)
            ) {
                Text("Identify Coin")
            }

            Text(
                text = predictionText,
                color = Color.White,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 100.dp)
            )


        }
    } else {
        // Fallback if they say "No" to permission
        Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Text("Camera permission required", color = Color.White)
        }
    }
}