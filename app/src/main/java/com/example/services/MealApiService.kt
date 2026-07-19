package com.example.services

import com.example.models.MealResponse
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface MealDbApi {
    @GET("api/json/v1/1/search.php")
    suspend fun searchMeal(
        @Query("s") query: String
    ): MealResponse
}

object MealApiService {
    private const val BASE_URL = "https://www.themealdb.com/"

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    val api: MealDbApi = retrofit.create(MealDbApi::class.java)
}
