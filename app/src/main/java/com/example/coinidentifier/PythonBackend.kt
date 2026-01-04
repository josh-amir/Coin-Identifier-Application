package com.example.coinidentifier

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object PythonBackend {

    private const val BASE_URL = "http://192.168.254.100:8000"   // <-- change to your PC IP

    val api: PythonApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PythonApi::class.java)
    }
}
