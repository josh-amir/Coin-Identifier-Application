package com.example.coinidentifier.backend.services
}
    }
            .create(PythonApi::class.java)
            .build()
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .baseUrl(BASE_URL)
        Retrofit.Builder()
    val api: PythonApi by lazy {

    }.build()
        }
            addInterceptor(logging)
            val logging = okhttp3.logging.HttpLoggingInterceptor().apply { level = okhttp3.logging.HttpLoggingInterceptor.Level.BASIC }
        if (BuildConfig.DEBUG) {
        writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
    private val okHttpClient = okhttp3.OkHttpClient.Builder().apply {

        ?: if (BuildConfig.DEBUG) "http://10.0.2.2:8000" else throw IllegalStateException("PYTHON_BACKEND_URL not configured")
    private val BASE_URL: String = BuildConfig.PYTHON_BACKEND_URL.takeIf { it.isNotBlank() }
    // Defaults to the emulator host when not set in local.properties during development.
    // Use BuildConfig to provide a configurable backend URL.

object PythonBackend {

import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.Retrofit
import com.example.coinidentifier.BuildConfig


