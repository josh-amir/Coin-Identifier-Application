package com.example.coinidentifier

import android.content.Context
import com.chaquo.python.PyObject
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform

object PythonBackend {

    private var pythonInstance: Python? = null
    private var serverModule: PyObject? = null

    fun start(context: Context) {
        if (!Python.isStarted()) {
            Python.start(AndroidPlatform(context))
        }
        pythonInstance = Python.getInstance()
        serverModule = pythonInstance?.getModule("server")
    }

    fun predict(imageData: ByteArray): String {
        return serverModule?.callAttr("predict", imageData)?.toString() ?: "Error"
    }
}
