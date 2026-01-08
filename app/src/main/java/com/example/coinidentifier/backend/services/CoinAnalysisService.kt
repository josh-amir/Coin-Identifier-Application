package com.example.coinidentifier.backend.services

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import android.util.Log
import com.example.coinidentifier.MockCoinResults
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import java.io.File
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.util.Calendar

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
    private val MODEL_FILE_NAME = "coin_model_fixed.tflite"
    private val LABELS_FILE_NAME = "class_names.txt"
    private val DEFAULT_LABELS = listOf("10 Peso", "1 Peso", "20 Peso", "5 Peso")

    // Model settings
    private val INPUT_WIDTH = 448
    private val INPUT_HEIGHT = 448
    private val NUM_THREADS = 4
    private val CONFIDENCE_THRESHOLD = 0.80f

    // REMOVED: EfficientNet constants - not needed!
    // Your model expects RAW [0-255] values


    private fun isImageBlurry(bitmap: Bitmap): Boolean {
        // Convert to grayscale manually
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val gray = IntArray(pixels.size)
        for (i in pixels.indices) {
            val p = pixels[i]
            val r = (p shr 16) and 0xFF
            val g = (p shr 8) and 0xFF
            val b = p and 0xFF
            gray[i] = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
        }

        // Laplacian variance
        var sum = 0.0
        var sumSq = 0.0
        var count = 0

        for (y in 1 until height - 1) {
            for (x in 1 until width - 1) {
                val i = y * width + x
                val laplacian =
                    gray[i - width] +
                            gray[i + width] +
                            gray[i - 1] +
                            gray[i + 1] -
                            4 * gray[i]

                sum += laplacian
                sumSq += laplacian * laplacian
                count++
            }
        }

        val mean = sum / count
        val variance = (sumSq / count) - (mean * mean)

        Log.d(TAG, "📉 Blur variance: %.2f".format(variance))

        // Threshold — tune if needed
        return variance < 120.0
    }


    @Volatile
    private var tfliteInterpreter: Interpreter? = null

    init {
        try {
            val model = loadModelFile("coin_model_fixed.tflite")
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
        tfliteInterpreter?.let { return it }  // return if already loaded

        return try {
            val buffer = loadModelFileFromAssets(MODEL_FILE_NAME) ?: run {
                Log.e(TAG, "❌ Model file not found: $MODEL_FILE_NAME")
                return null
            }

            val options = Interpreter.Options().apply {
                setNumThreads(NUM_THREADS)
                try {
                    setUseNNAPI(true)
                } catch (e: Exception) {
                    Log.w(TAG, "NNAPI not available: ${e.message}")
                }
            }

            tfliteInterpreter = Interpreter(buffer, options)
            Log.d(TAG, "✅ Model loaded successfully via getInterpreter()")
            tfliteInterpreter
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to load TFLite model: ${e.message}", e)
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

        // Scale to cover target size (matches Python's ImageOps.fit)
        val scale = maxOf(
            targetW.toFloat() / srcW.toFloat(),
            targetH.toFloat() / srcH.toFloat()
        )
        val scaledW = (scale * srcW).toInt()
        val scaledH = (scale * srcH).toInt()

        val scaled = Bitmap.createScaledBitmap(src, scaledW, scaledH, true)

        // Center crop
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

    /**
     * CONFIRMED: Your TFLite model has built-in Rescaling layer
     * Send RAW pixel values [0-255] - the model will normalize internally
     */
    private fun preprocessImageToBuffer(bitmap: Bitmap): ByteBuffer {
        val buffer = ByteBuffer.allocateDirect(4 * INPUT_WIDTH * INPUT_HEIGHT * 3)
            .order(java.nio.ByteOrder.nativeOrder())

        // Get all pixels at once
        val pixels = IntArray(INPUT_WIDTH * INPUT_HEIGHT)
        bitmap.getPixels(pixels, 0, INPUT_WIDTH, 0, 0, INPUT_WIDTH, INPUT_HEIGHT)

        // Send RAW [0-255] values - model has internal Rescaling layer
        for (pixelValue in pixels) {
            val r = ((pixelValue shr 16) and 0xFF).toFloat()
            val g = ((pixelValue shr 8) and 0xFF).toFloat()
            val b = (pixelValue and 0xFF).toFloat()


            // NO normalization - send raw values
            buffer.putFloat(r)
            buffer.putFloat(g)
            buffer.putFloat(b)
        }

        buffer.rewind()
        return buffer
    }

    suspend fun analyzeCoin(imagePath: String): CoinPrediction? {
        if (tfliteInterpreter == null) {
            Log.e(TAG, "❌ Interpreter is null - model not loaded")
            return null
        }

        return withContext(Dispatchers.IO) {
            val interpreter = getInterpreter() ?: run {
                Log.w(TAG, "❌ TFLite interpreter not available")
                return@withContext null
            }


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

                // Apply EXIF rotation (matches Python's ImageOps.exif_transpose)
                val rotated = applyExifRotation(file.absolutePath, bitmap)

                // Resize with aspect ratio preservation (matches Python's ImageOps.fit)
                val resized = centerCropAndResize(rotated, INPUT_WIDTH, INPUT_HEIGHT)
                Log.d(TAG, "📐 Resized to: ${INPUT_WIDTH}x${INPUT_HEIGHT}")

                if (isImageBlurry(resized)) {
                    Log.w(TAG, "❌ Image is too blurry")
                    return@withContext null
                }

                // Send raw [0-255] - model has built-in Rescaling layer
                val inputBuffer = preprocessImageToBuffer(resized)

                // Verify raw values
                val debugR = inputBuffer.float
                val debugG = inputBuffer.float
                val debugB = inputBuffer.float
                Log.d(TAG, "🎨 First pixel RAW: [%.0f, %.0f, %.0f] (sending to model)".format(debugR, debugG, debugB))
                inputBuffer.rewind()

                // Prepare output buffer
                val outputBuffer = Array(1) { FloatArray(labels.size) }

                // Run inference
                val startTime = System.currentTimeMillis()
                interpreter.run(inputBuffer, outputBuffer)
                val inferenceTime = System.currentTimeMillis() - startTime
                Log.d(TAG, "⚡ Inference time: ${inferenceTime}ms")

                val raw = outputBuffer[0]

                val probs = raw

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

                // Clean up bitmaps
                if (resized != rotated) resized.recycle()
                if (rotated != bitmap) rotated.recycle()
                bitmap.recycle()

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
            else -> Calendar.getInstance().get(Calendar.YEAR).toString()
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

    fun mapPredictionToCoinResult(prediction: CoinPrediction) = when(prediction.coinType.replace(" ", "").lowercase()) {
        "1peso" -> MockCoinResults.getOnePeso().copy(confidence = prediction.confidence)
        "5peso" -> MockCoinResults.getFivePeso().copy(confidence = prediction.confidence)
        "10peso" -> MockCoinResults.getTenPeso().copy(confidence = prediction.confidence)
        "20peso" -> MockCoinResults.getTwentyPeso().copy(confidence = prediction.confidence)
        else -> MockCoinResults.getNotNGC().copy(confidence = prediction.confidence)
    }

    suspend fun isBackendAvailable(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                com.example.coinidentifier.backend.services.PythonBackend.api.healthCheck()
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
                val response = com.example.coinidentifier.backend.services.PythonBackend.api.healthCheck()
                response.status == "healthy"
            } catch (e: Exception) {
                false
            }
        }
    }
}