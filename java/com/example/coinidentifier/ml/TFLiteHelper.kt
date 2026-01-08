package com.example.coinidentifier.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import org.tensorflow.lite.DataType
import java.io.FileInputStream
import java.nio.channels.FileChannel

object TFLiteHelper {

    private var interpreter: Interpreter? = null

    fun loadModel(context: Context) {
        if (interpreter != null) return

        val fd = context.assets.openFd("coin_model.tflite")
        val inputStream = FileInputStream(fd.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fd.startOffset
        val length = fd.declaredLength

        val model = fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, length)
        interpreter = Interpreter(model)
    }

    fun predict(bitmap: Bitmap): Pair<String, Float> {
        val resized = Bitmap.createScaledBitmap(bitmap, 224, 224, true)

        val input = FloatArray(224 * 224 * 3)
        var idx = 0

        for (y in 0 until 224) {
            for (x in 0 until 224) {
                val pixel = resized.getPixel(x, x)
                input[idx++] = Color.red(pixel) / 255f
                input[idx++] = Color.green(pixel) / 255f
                input[idx++] = Color.blue(pixel) / 255f
            }
        }

        val inputBuffer = TensorBuffer.createFixedSize(
            intArrayOf(1, 224, 224, 3),
            DataType.FLOAT32
        )
        inputBuffer.loadArray(input)

        val outputBuffer = TensorBuffer.createFixedSize(
            intArrayOf(1, 4), // <-- number of classes
            DataType.FLOAT32
        )

        interpreter?.run(inputBuffer.buffer, outputBuffer.buffer.rewind())

        val result = outputBuffer.floatArray
        val maxIndex = result.indices.maxBy { result[it] }
        val confidence = result[maxIndex]

        val labels = listOf("1 Peso", "5 Peso", "10 Peso", "20 Peso")
        return labels[maxIndex] to confidence
    }
}
