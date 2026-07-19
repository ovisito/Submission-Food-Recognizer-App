package com.example.services

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val responseMimeType: String? = null,
    val temperature: Double? = null
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null,
    val generationConfig: GeminiGenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent?
)

@JsonClass(generateAdapter = true)
data class NutritionInfo(
    val calories: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val fiber: Double = 0.0,
    val protein: Double = 0.0
)

interface GeminiRestApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiService {
    private const val TAG = "GeminiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val api = retrofit.create(GeminiRestApi::class.java)

    suspend fun getNutritionInfo(foodName: String): NutritionInfo? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is not configured or is placeholder")
            return getFallbackNutrition(foodName)
        }

        val prompt = "Nama makanan: $foodName"
        val systemInstructionText = "Anda adalah ahli gizi profesional. Untuk setiap makanan yang disebutkan, berikan informasi kalori (kkal), karbohidrat (gram), lemak (gram), serat (gram), dan protein (gram). Response HARUS berupa JSON object dengan format: { \"calories\": 250, \"carbs\": 30, \"fat\": 12, \"fiber\": 5, \"protein\": 15 }"

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemInstructionText))
            ),
            generationConfig = GeminiGenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.2
            )
        )

        return try {
            val response = api.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!jsonText.isNullOrEmpty()) {
                Log.d(TAG, "Gemini raw response: $jsonText")
                moshi.adapter(NutritionInfo::class.java).fromJson(jsonText)
            } else {
                Log.e(TAG, "Empty text response from Gemini")
                getFallbackNutrition(foodName)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching nutrition from Gemini API", e)
            getFallbackNutrition(foodName)
        }
    }

    /**
     * Provide mock fallback nutrition values in case the API key is not configured
     * or an error occurs, ensuring a robust user experience.
     */
    fun getFallbackNutrition(foodName: String): NutritionInfo {
        val clean = foodName.lowercase()
        return when {
            clean.contains("pizza") -> NutritionInfo(calories = 266.0, carbs = 33.0, fat = 10.0, fiber = 2.3, protein = 11.0)
            clean.contains("burger") -> NutritionInfo(calories = 295.0, carbs = 30.0, fat = 14.0, fiber = 1.5, protein = 17.0)
            clean.contains("ramen") -> NutritionInfo(calories = 436.0, carbs = 65.0, fat = 13.0, fiber = 2.0, protein = 12.0)
            clean.contains("sushi") -> NutritionInfo(calories = 140.0, carbs = 28.0, fat = 1.5, fiber = 0.5, protein = 4.0)
            clean.contains("spaghetti") || clean.contains("pasta") -> NutritionInfo(calories = 158.0, carbs = 31.0, fat = 0.9, fiber = 1.8, protein = 5.8)
            clean.contains("nasi goreng") || clean.contains("fried rice") -> NutritionInfo(calories = 350.0, carbs = 45.0, fat = 12.0, fiber = 1.2, protein = 9.0)
            clean.contains("satay") || clean.contains("sate") -> NutritionInfo(calories = 200.0, carbs = 8.0, fat = 11.0, fiber = 0.8, protein = 18.0)
            clean.contains("bakso") || clean.contains("meatball") -> NutritionInfo(calories = 220.0, carbs = 15.0, fat = 11.0, fiber = 1.0, protein = 14.0)
            else -> NutritionInfo(calories = 180.0, carbs = 22.0, fat = 7.0, fiber = 1.5, protein = 8.0)
        }
    }
}
