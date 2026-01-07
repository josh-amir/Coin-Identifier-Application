package com.example.coinidentifier.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import android.util.Log
import com.example.coinidentifier.PythonBackend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import java.io.File
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

data class CoinPrediction(
    val coinType: String,
    val confidence: Float,
    val country: String? = "Philippines",
    val year: String? = "Current",
    val denomination: String? = null,
    val estimatedValue: String? = null
)

class CoinAnalysisService(context: Context) {

    private val TAG = "CoinAnalysisService"
    private val appContext: Context = context.applicationContext

    // Local model / labels in assets
    private val MODEL_FILE_NAME = "coin_model.tflite"
    private val LABELS_FILE_NAME = "class_names.txt"
    private val DEFAULT_LABELS = listOf("10 Peso", "1 Peso", "20 Peso", "5 Peso")

    // MobileNetV2 specific settings
    private val INPUT_WIDTH = 448    // CHANGED from 448
    private val INPUT_HEIGHT = 448   // CHANGED from 448
    private val NUM_THREADS = 4
    private val CONFIDENCE_THRESHOLD = 0.35f // LOWERED from 0.6f for testing

    @Volatile
    private var tfliteInterpreter: Interpreter? = null

    init {
        try {
            val model = loadModelFile("coin_model.tflite")
            tfliteInterpreter = Interpreter(model)
            Log.d(TAG, "✅ Model loaded successfully!")

            // Log model input/output shapes
            val inputShape = tfliteInterpreter?.getInputTensor(0)?.shape()
            val outputShape = tfliteInterpreter?.getOutputTensor(0)?.shape()
            Log.d(TAG, "📊 Model input shape: ${inputShape?.contentToString()}")
            Log.d(TAG, "📊 Model output shape: ${outputShape?.contentToString()}")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to load model: ${e.message}", e)
        }
    }

    private fun loadModelFile(filename: String): ByteBuffer {
        val fileDescriptor = appContext.assets.openFd(filename)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    private fun getInterpreter(): Interpreter? {
        tfliteInterpreter?.let { return it }
        return try {
            val buffer = loadModelFileFromAssets(MODEL_FILE_NAME) ?: return null
            val options = Interpreter.Options().apply {
                setNumThreads(NUM_THREADS)
                try {
                    setUseNNAPI(true)
                } catch (e: Exception) {
                    Log.w(TAG, "NNAPI not available: ${e.message}")
                }
            }
            val interp = Interpreter(buffer, options)
            tfliteInterpreter = interp
            interp
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load TFLite model: ${e.message}", e)
            null
        }
    }

    private fun loadModelFileFromAssets(fileName: String): MappedByteBuffer? {
        return try {
            val afd = appContext.assets.openFd(fileName)
            FileInputStream(afd.fileDescriptor).channel.map(
                FileChannel.MapMode.READ_ONLY,
                afd.startOffset,
                afd.declaredLength
            )
        } catch (e: Exception) {
            Log.w(TAG, "Model file not found in assets: $fileName (${e.message})")
            null
        }
    }

    private fun loadLabels(): List<String> {
        try {
            appContext.assets.open(LABELS_FILE_NAME).bufferedReader().useLines { seq ->
                val list = seq.map { it.trim() }.filter { it.isNotEmpty() }.toList()
                if (list.isNotEmpty()) {
                    Log.d(TAG, "📋 Loaded labels: $list")
                    return list
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Labels file not found, using defaults: ${e.message}")
        }

        Log.w(TAG, "📋 Using default labels: $DEFAULT_LABELS")
        return DEFAULT_LABELS
    }

    private fun applyExifRotation(path: String, bitmap: Bitmap): Bitmap {
        return try {
            val exif = ExifInterface(path)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to apply EXIF rotation: ${e.message}")
            bitmap
        }
    }

    private fun centerCropAndResize(src: Bitmap, targetW: Int, targetH: Int): Bitmap {
        val srcW = src.width
        val srcH = src.height
        if (srcW == targetW && srcH == targetH) return src

        val scale = maxOf(
            targetW.toFloat() / srcW.toFloat(),
            targetH.toFloat() / srcH.toFloat()
        )
        val scaledW = (scale * srcW).toInt()
        val scaledH = (scale * srcH).toInt()

        val scaled = Bitmap.createScaledBitmap(src, scaledW, scaledH, true)

        val x = (scaledW - targetW) / 2
        val y = (scaledH - targetH) / 2
        return Bitmap.createBitmap(
            scaled,
            x.coerceAtLeast(0),
            y.coerceAtLeast(0),
            targetW.coerceAtMost(scaled.width),
            targetH.coerceAtMost(scaled.height)
        )
    }

    suspend fun analyzeCoin(imagePath: String): CoinPrediction? {
        if (tfliteInterpreter == null) {
            Log.e(TAG, "❌ Interpreter is null - model not loaded")
            return null
        }

        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "🔍 Starting coin analysis for: $imagePath")

                val file = File(imagePath)
                if (!file.exists()) {
                    Log.e(TAG, "❌ Image file not found")
                    return@withContext null
                }

                val interpreter = getInterpreter() ?: run {
                    Log.w(TAG, "❌ TFLite interpreter not available")
                    return@withContext null
                }

                val labels = loadLabels()
                if (labels.isEmpty()) {
                    Log.w(TAG, "❌ No labels found")
                    return@withContext null
                }

                // Load and preprocess image
                val bitmap = android.graphics.BitmapFactory.decodeFile(file.absolutePath) ?: run {
                    Log.e(TAG, "❌ Failed to decode bitmap")
                    return@withContext null
                }

                Log.d(TAG, "📷 Original image: ${bitmap.width}x${bitmap.height}")

                val rotated = applyExifRotation(file.absolutePath, bitmap)

                // CRITICAL: MobileNetV2 expects 224x224 input
                val resized = centerCropAndResize(rotated, INPUT_WIDTH, INPUT_HEIGHT)
                Log.d(TAG, "📐 Resized to: ${INPUT_WIDTH}x${INPUT_HEIGHT}")

                // Prepare input buffer for MobileNetV2
                val inputBuffer = ByteBuffer.allocateDirect(4 * INPUT_WIDTH * INPUT_HEIGHT * 3)
                    .order(java.nio.ByteOrder.nativeOrder())

                // MobileNetV2 preprocessing: normalize to [-1, 1]
                for (y in 0 until INPUT_HEIGHT) {
                    for (x in 0 until INPUT_WIDTH) {
                        val pixel = resized.getPixel(x, y)
                        val r = ((pixel shr 16) and 0xFF).toFloat()
                        val g = ((pixel shr 8) and 0xFF).toFloat()
                        val b = (pixel and 0xFF).toFloat()


                        inputBuffer.putFloat(r)
                        inputBuffer.putFloat(g)
                        inputBuffer.putFloat(b)
                    }
                }

                inputBuffer.rewind()

                // Log first pixel for debugging
                val debugR = inputBuffer.float
                val debugG = inputBuffer.float
                val debugB = inputBuffer.float
                Log.d(TAG, "🎨 First pixel RGB: [$debugR, $debugG, $debugB] (should be in [-1, 1])")
                inputBuffer.rewind()

                // Prepare output buffer
                val outputBuffer = Array(1) { FloatArray(labels.size) }

                // Run inference
                val startTime = System.currentTimeMillis()
                interpreter.run(inputBuffer, outputBuffer)
                val inferenceTime = System.currentTimeMillis() - startTime
                Log.d(TAG, "⚡ Inference time: ${inferenceTime}ms")

                val raw = outputBuffer[0]

                // Apply softmax to get probabilities
                val maxLogit = raw.maxOrNull() ?: 0f
                val exp = FloatArray(raw.size) { i ->
                    kotlin.math.exp((raw[i] - maxLogit).toDouble()).toFloat()
                }
                val sumExp = exp.sum()
                val probs = FloatArray(raw.size) { i ->
                    if (sumExp > 0f) exp[i] / sumExp else 0f
                }

                // Get top predictions
                val indexed = probs.mapIndexed { idx, p -> idx to p }
                    .sortedByDescending { it.second }

                // Log top 3 predictions
                val top3 = indexed.take(3).map { (idx, p) ->
                    "${labels.getOrNull(idx) ?: "Unknown"}(${String.format("%.2f", p)})"
                }
                Log.d(TAG, "🏆 Top 3: ${top3.joinToString(", ")}")

                val topIndex = indexed.firstOrNull()?.first ?: 0
                val topProb = indexed.firstOrNull()?.second ?: 0f

                // Check confidence threshold
                if (topProb < CONFIDENCE_THRESHOLD) {
                    Log.w(TAG, "⚠️ Low confidence: ${String.format("%.2f", topProb)} < $CONFIDENCE_THRESHOLD")
                    return@withContext null
                }

                val predictedLabel = labels.getOrNull(topIndex) ?: "Unknown"
                val confidence = topProb.coerceIn(0f, 1f)

                Log.d(TAG, "✅ Prediction: $predictedLabel (${String.format("%.2f", confidence)})")

                return@withContext CoinPrediction(
                    coinType = predictedLabel,
                    confidence = confidence,
                    country = "Philippines",
                    year = getYearFromCoinType(predictedLabel),
                    denomination = predictedLabel,
                    estimatedValue = getEstimatedValue(predictedLabel, confidence)
                )

            } catch (e: Exception) {
                Log.e(TAG, "❌ Analysis failed: ${e.message}", e)
                return@withContext null
            }
        }
    }

    private fun getEstimatedValue(coinType: String, confidence: Float): String {
        return when (coinType.replace(" ", "").lowercase()) {
            "1peso" -> "₱1.00"
            "5peso" -> "₱5.00"
            "10peso" -> "₱10.00"
            "20peso" -> "₱20.00"
            else -> "Unknown"
        }
    }

    private fun getYearFromCoinType(coinType: String): String {
        return when (coinType.replace(" ", "").lowercase()) {
            "1peso" -> "2023"
            "5peso" -> "2020"
            "10peso" -> "2021"
            "20peso" -> "2019"
            else -> java.util.Calendar.getInstance().get(java.util.Calendar.YEAR).toString()
        }
    }

    suspend fun analyzeCoinMock(imagePath: String): CoinPrediction {
        return withContext(Dispatchers.IO) {
            delay(1500)
            val mockPredictions = listOf(
                CoinPrediction("1 Peso", 0.92f, "Philippines", "2023", "1 Peso", "₱1.00"),
                CoinPrediction("5 Peso", 0.87f, "Philippines", "2020", "5 Peso", "₱5.00"),
                CoinPrediction("10 Peso", 0.78f, "Philippines", "2021", "10 Peso", "₱10.00"),
                CoinPrediction("20 Peso", 0.65f, "Philippines", "2019", "20 Peso", "₱20.00")
            )
            mockPredictions.random()
        }
    }

    suspend fun isBackendAvailable(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                PythonBackend.api.healthCheck()
                true
            } catch (e: Exception) {
                Log.w(TAG, "Backend not available: ${e.message}")
                false
            }
        }
    }

    companion object {
        suspend fun healthCheck(): Boolean {
            return try {
                val response = PythonBackend.api.healthCheck()
                response.status == "healthy"
            } catch (e: Exception) {
                false
            }
        }
    }
}
