package com.example.coinidentifier

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object PythonBackend {

    // Use BuildConfig to provide a configurable backend URL.
    // Defaults to the emulator host when not set in local.properties during development.
    private val BASE_URL: String = BuildConfig.PYTHON_BACKEND_URL.takeIf { it.isNotBlank() }
        ?: if (BuildConfig.DEBUG) "http://10.0.2.2:8000" else throw IllegalStateException("PYTHON_BACKEND_URL not configured")

    private val okHttpClient = okhttp3.OkHttpClient.Builder().apply {
        connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
        readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        if (BuildConfig.DEBUG) {
            val logging = okhttp3.logging.HttpLoggingInterceptor().apply { level = okhttp3.logging.HttpLoggingInterceptor.Level.BASIC }
            addInterceptor(logging)
        }
    }.build()

    val api: PythonApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PythonApi::class.java)
    }
} 
