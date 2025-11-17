package com.example.practico4.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object MapRetrofitInstance {
    private const val BaseURL = "https://maps.googleapis.com/"

    val api : MapApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BaseURL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MapApiService::class.java)
    }
}