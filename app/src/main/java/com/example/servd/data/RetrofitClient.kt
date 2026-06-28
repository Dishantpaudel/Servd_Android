package com.example.servd.data

import com.example.servd.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // ── BASE URL ─────────────────────────────────────────────────────────────
    //  Emulator (your Pixel 9a virtual phone): 10.0.2.2 = your PC's localhost.
    //  Real phone on same Wi-Fi: replace with your PC LAN IP, e.g. 192.168.1.130
    //  Must end with a trailing slash.
    private const val BASE_URL = "http://10.0.2.2:8000/api/v1/"

    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            // Log full bodies only in debug builds; never leak request/response data in release.
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        })
        .build()

    val api: ServdApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ServdApi::class.java)
    }
}
