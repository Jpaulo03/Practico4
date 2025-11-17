package com.example.practico4.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RouteRetrofitClient {
    private const val BASE_URL = "https://apipractico4.jmacboy.com/api/"

    val apiService: RouteApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RouteApiService::class.java)
    }
}