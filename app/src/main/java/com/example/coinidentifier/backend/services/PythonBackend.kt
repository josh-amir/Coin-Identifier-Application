package com.example.coinidentifier.backend.services

import com.example.coinidentifier.PythonApi
import com.example.coinidentifier.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit


object PythonBackend {

    // Use BuildConfig to provide a configurable backend URL.
    // Defaults to the emulator host when not set in local.properties during development.

    private val BASE_URL: String = BuildConfig.PYTHON_BACKEND_URL.takeIf { it.isNotBlank() }
        ?: if (BuildConfig.DEBUG) "http://10.0.2.2:8000" else throw IllegalStateException("PYTHON_BACKEND_URL not configured")


    private val okHttpClient = OkHttpClient.Builder().apply {
        connectTimeout(10, TimeUnit.SECONDS)
        readTimeout(30, TimeUnit.SECONDS)
        writeTimeout(30, TimeUnit.SECONDS)
        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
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
