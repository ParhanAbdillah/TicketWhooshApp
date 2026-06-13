package com.han.whoosh.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    // Gunakan URL Ngrok agar bisa diakses dari HP fisik via jaringan luar / USB
    private const val BASE_URL = "https://kilometer-elk-cartel.ngrok-free.dev/"

    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(ApiService::class.java)
    }
}
