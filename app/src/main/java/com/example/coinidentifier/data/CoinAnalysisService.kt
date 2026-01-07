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
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.tensorflow.lite.Interpreter
import retrofit2.HttpException
import java.io.File
import java.io.FileInputStream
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

    // Lazy interpreter
    @Volatile
    private var tfliteInterpreter: Interpreter? = null

    private val NUM_THREADS = 4
    private val CONFIDENCE_THRESHOLD = 0.6f // minimum confidence to accept prediction

    private fun getInterpreter(): Interpreter? {
        tfliteInterpreter?.let { return it }
        return try {
            val buffer = loadModelFileFromAssets(MODEL_FILE_NAME) ?: return null
            val options = Interpreter.Options().apply {
                setNumThreads(NUM_THREADS)
                // Try enabling NNAPI for improved performance when available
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
            FileInputStream(afd.fileDescriptor).channel.map(FileChannel.MapMode.READ_ONLY, afd.startOffset, afd.declaredLength)
        } catch (e: Exception) {
            Log.w(TAG, "Model file not found in assets: $fileName (${e.message})")
            null
        }
    }

    private fun loadLabels(): List<String> {
        // Prefer a plain text labels file; fall back to a .npy file if present
        try {
            // Try text labels first
            appContext.assets.open(LABELS_FILE_NAME).bufferedReader().useLines { seq ->
                val list = seq.map { it.trim() }.filter { it.isNotEmpty() }.toList()
                if (list.isNotEmpty()) return list
            }
        } catch (e: Exception) {
            // ignore; try npy next
        }

        // Try .npy file next (saved from numpy)
        try {
            val name = "class_names.npy"
            appContext.assets.open(name).use { input ->
                val data = input.readBytes()
                val labels = parseNpyUnicodeArray(data)
                if (labels.isNotEmpty()) return labels
            }
        } catch (e: Exception) {
            Log.w(TAG, "Numpy labels not found or failed to parse: ${e.message}")
        }

        Log.w(TAG, "No labels found in assets; using defaults")
        return DEFAULT_LABELS
    }

    /**
     * Parse a very small subset of the .npy format that contains a 1-D unicode array
     * This supports dtype '<U{n}' (unicode) typically produced by numpy when saving
     * the class names. It's intentionally minimal — only for simple string arrays.
     */
    private fun parseNpyUnicodeArray(bytes: ByteArray): List<String> {
        try {
            val magic = "\u0093NUMPY".toByteArray(Charsets.ISO_8859_1)
            if (bytes.size < 10) return emptyList()
            // Check header magic
            if (!bytes.sliceArray(0 until 6).contentEquals(magic)) return emptyList()

            val versionMajor = bytes[6].toInt()
            val versionMinor = bytes[7].toInt()
            var headerLen = 0
            var headerStart = 8
            if (versionMajor == 1) {
                headerLen = java.nio.ByteBuffer.wrap(bytes, 8, 2).order(java.nio.ByteOrder.LITTLE_ENDIAN).short.toInt()
                headerStart = 10
            } else if (versionMajor == 2) {
                headerLen = java.nio.ByteBuffer.wrap(bytes, 8, 4).order(java.nio.ByteOrder.LITTLE_ENDIAN).int
                headerStart = 12
            } else {
                return emptyList()
            }

            val headerBytes = bytes.sliceArray(headerStart until (headerStart + headerLen))
            val header = String(headerBytes, Charsets.ISO_8859_1)

            // Extract descr and shape
            val descrRegex = "'descr'\\s*:\\s*'([^']+)'".toRegex()
            val shapeRegex = "'shape'\\s*:\\s*\\(([^)]*)\\)".toRegex()

            val descrMatch = descrRegex.find(header) ?: return emptyList()
            val descr = descrMatch.groupValues[1] // e.g. "<U5" or "|U5"

            val shapeMatch = shapeRegex.find(header) ?: return emptyList()
            val shapeStr = shapeMatch.groupValues[1].trim()
            val shape = if (shapeStr.isEmpty()) emptyList() else shapeStr.split(',').mapNotNull { it.trim().toIntOrNull() }
            if (shape.size != 1) return emptyList() // Expect 1-D
            val count = shape[0]

            // Handle unicode dtype: e.g. '<U5' -> charCount=5; each char is 4 bytes (UTF32) in .npy
            val unicodeRegex = "[<>|]U(\\d+)".toRegex()
            val uMatch = unicodeRegex.find(descr) ?: return emptyList()
            val charCount = uMatch.groupValues[1].toInt()
            val bytesPerString = charCount * 4

            // Data section starts after header
            val dataStart = headerStart + headerLen
            val labels = mutableListOf<String>()
            var offset = dataStart
            for (i in 0 until count) {
                if (offset + bytesPerString > bytes.size) break
                val slice = bytes.sliceArray(offset until offset + bytesPerString)
                // Numpy stores UCS4 little-endian; decode using UTF-32LE
                val str = try {
                    val utf32le = try { java.nio.charset.Charset.forName("UTF-32LE") } catch (_: Exception) { null }
                    if (utf32le != null) {
                        val s = String(slice, utf32le)
                        s.replace("\u0000+${'$'}".toRegex(), "").trim()
                    } else {
                        // Fallback decode per 4-byte codepoint (little-endian)
                        val sb = StringBuilder()
                        var off2 = 0
                        while (off2 + 4 <= slice.size) {
                            val code = (slice[off2].toInt() and 0xFF) or
                                    ((slice[off2 + 1].toInt() and 0xFF) shl 8) or
                                    ((slice[off2 + 2].toInt() and 0xFF) shl 16) or
                                    ((slice[off2 + 3].toInt() and 0xFF) shl 24)
                            if (code == 0) break
                            sb.appendCodePoint(code)
                            off2 += 4
                        }
                        sb.toString().trim()
                    }
                } catch (e: Exception) {
                    ""
                }
                labels.add(str)
                offset += bytesPerString
            }
            return labels.filter { it.isNotEmpty() }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to parse npy labels: ${e.message}")
            return emptyList()
        }
    }

    private fun applyExifRotation(path: String, bitmap: Bitmap): Bitmap {
        return try {
            val exif = ExifInterface(path)
            val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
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

        val scale = maxOf(targetW.toFloat() / srcW.toFloat(), targetH.toFloat() / srcH.toFloat())
        val scaledW = (scale * srcW).toInt()
        val scaledH = (scale * srcH).toInt()

        val scaled = Bitmap.createScaledBitmap(src, scaledW, scaledH, true)

        // Crop center
        val x = (scaledW - targetW) / 2
        val y = (scaledH - targetH) / 2
        return Bitmap.createBitmap(scaled, x.coerceAtLeast(0), y.coerceAtLeast(0), targetW.coerceAtMost(scaled.width), targetH.coerceAtMost(scaled.height))
    }
    /**
     * Analyze coin using an on-device TFLite model if available.
     * Falls back to null (caller may use mock) on failure.
     */
    suspend fun analyzeCoin(imagePath: String): CoinPrediction? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Starting on-device coin analysis for: $imagePath")

                val file = File(imagePath)
                if (!file.exists()) {
                    Log.e(TAG, "Image file not found for analysis")
                    return@withContext null
                }

                // Ensure model is loaded
                val interpreter = getInterpreter() ?: run {
                    Log.w(TAG, "TFLite interpreter not available")
                    return@withContext null
                }

                val labels = loadLabels()
                if (labels.isEmpty()) {
                    Log.w(TAG, "No labels found; aborting local analysis")
                    return@withContext null
                }

                // Preprocess image
                val bitmap = android.graphics.BitmapFactory.decodeFile(file.absolutePath)
                    ?: run {
                        Log.e(TAG, "Failed to decode bitmap from file")
                        return@withContext null
                    }

                val rotated = applyExifRotation(file.absolutePath, bitmap)

                // Prepare input by resizing bitmap to model input size and normalizing to [-1, 1]
                val inputWidth = 448
                val inputHeight = 448
                val resized = centerCropAndResize(rotated, inputWidth, inputHeight)

                val inputBuffer = java.nio.ByteBuffer.allocateDirect(4 * inputWidth * inputHeight * 3)
                    .order(java.nio.ByteOrder.nativeOrder())

                for (y in 0 until inputHeight) {
                    for (x in 0 until inputWidth) {
                        val pixel = resized.getPixel(x, y)
                        val r = ((pixel shr 16) and 0xFF)
                        val g = ((pixel shr 8) and 0xFF)
                        val b = (pixel and 0xFF)

                        // EfficientNet preprocessing: scale to [-1, 1]
                        inputBuffer.putFloat((r / 127.5f) - 1f)
                        inputBuffer.putFloat((g / 127.5f) - 1f)
                        inputBuffer.putFloat((b / 127.5f) - 1f)
                    }
                }

                inputBuffer.rewind()

                // Prepare output buffer
                val outputBuffer = Array(1) { FloatArray(labels.size) }

                // Run inference
                interpreter.run(inputBuffer, outputBuffer)

                val raw = outputBuffer[0]

                // Convert logits to probabilities using softmax (stable implementation)
                val maxLogit = raw.maxOrNull() ?: 0f
                val exp = FloatArray(raw.size) { i -> kotlin.math.exp((raw[i] - maxLogit).toDouble()).toFloat() }
                val sumExp = exp.sum()
                val probs = FloatArray(raw.size) { i -> if (sumExp > 0f) exp[i] / sumExp else 0f }

                // Get top matches
                val indexed = probs.mapIndexed { idx, p -> idx to p }.sortedByDescending { it.second }
                val topIndex = indexed.firstOrNull()?.first ?: 0
                val topProb = indexed.firstOrNull()?.second ?: 0f

                // Log top-3 suggestions for debugging
                val top3 = indexed.take(3).map { (idx, p) -> "${labels.getOrNull(idx) ?: idx}(${String.format("%.2f", p)})" }
                Log.d(TAG, "Top matches: ${top3.joinToString(", ")}")

                // If confidence below threshold, treat as not recognized
                if (topProb < CONFIDENCE_THRESHOLD) {
                    Log.w(TAG, "Prediction confidence too low: ${String.format("%.2f", topProb)} < $CONFIDENCE_THRESHOLD")
                    return@withContext null
                }

                val predictedLabel = labels.getOrNull(topIndex) ?: "Unknown"
                val confidence = topProb.coerceIn(0f, 1f)

                Log.d(TAG, "Local model prediction: $predictedLabel ($confidence)")

                return@withContext CoinPrediction(
                    coinType = predictedLabel,
                    confidence = confidence,
                    country = "Philippines",
                    year = getYearFromCoinType(predictedLabel),
                    denomination = predictedLabel,
                    estimatedValue = getEstimatedValue(predictedLabel, confidence)
                )

            } catch (e: Exception) {
                Log.e(TAG, "On-device analysis failed: ${e.message}", e)
                return@withContext null
            }
        }
    }

    /**
     * Mock analysis for testing when backend is unavailable
     */
    suspend fun analyzeCoinMock(imagePath: String): CoinPrediction {
        return withContext(Dispatchers.IO) {
            delay(1500) // Simulate analysis time

            val mockPredictions = listOf(
                CoinPrediction("1 Peso", 0.92f, "Philippines", "2023", "1 Peso", "₱1.00"),
                CoinPrediction("5 Peso", 0.87f, "Philippines", "2020", "5 Peso", "₱5.00"),
                CoinPrediction("10 Peso", 0.78f, "Philippines", "2021", "10 Peso", "₱10.00"),
                CoinPrediction("20 Peso", 0.65f, "Philippines", "2019", "20 Peso", "₱20.00")
            )

            // Return a random mock prediction
            val randomPrediction = mockPredictions.random()
            Log.d(TAG, "Mock analysis result: ${randomPrediction.coinType}")
            return@withContext randomPrediction
        }
    }

    /**
     * Check if Python backend is available
     */
    suspend fun isBackendAvailable(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Try a simple health check
                PythonBackend.api.healthCheck()
                true
            } catch (e: Exception) {
                Log.w(TAG, "Backend not available: ${e.message}")
                false
            }
        }
    }

    /**
     * Get estimated value based on coin type and confidence
     */
    private fun getEstimatedValue(coinType: String, confidence: Float): String {
        return when (coinType) {
            "1 Peso" -> "₱1.00"
            "5 Peso" -> "₱5.00"
            "10 Peso" -> "₱10.00"
            "20 Peso" -> "₱20.00"
            else -> "Unknown"
        }
    }

    /**
     * Extract year from coin type (mock implementation)
     */
    private fun getYearFromCoinType(coinType: String): String {
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        return when (coinType) {
            "1 Peso" -> "2023"
            "5 Peso" -> "2020"
            "10 Peso" -> "2021"
            "20 Peso" -> "2019"
            else -> currentYear.toString()
        }
    }

    companion object {
        // Health check endpoint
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