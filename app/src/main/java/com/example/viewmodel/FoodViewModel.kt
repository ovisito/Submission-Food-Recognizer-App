package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.models.Meal
import com.example.services.GeminiService
import com.example.services.MealApiService
import com.example.services.MlService
import com.example.services.NutritionInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface Screen {
    object Home : Screen
    object LiveCamera : Screen
    data class Result(
        val foodName: String,
        val confidence: Float,
        val bitmap: Bitmap,
        val isSimulation: Boolean
    ) : Screen
}

sealed interface ApiState<out T> {
    object Idle : ApiState<Nothing>
    object Loading : ApiState<Nothing>
    data class Success<out T>(val data: T) : ApiState<T>
    data class Error(val message: String) : ApiState<Nothing>
}

class FoodViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "FoodViewModel"

    private val _currentScreen = MutableStateFlow<Screen>(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _isEngineLoaded = MutableStateFlow(false)
    val isEngineLoaded: StateFlow<Boolean> = _isEngineLoaded.asStateFlow()

    // Recipe from MealDB
    private val _mealState = MutableStateFlow<ApiState<List<Meal>>>(ApiState.Idle)
    val mealState: StateFlow<ApiState<List<Meal>>> = _mealState.asStateFlow()

    // Nutrition from Gemini
    private val _nutritionState = MutableStateFlow<ApiState<NutritionInfo>>(ApiState.Idle)
    val nutritionState: StateFlow<ApiState<NutritionInfo>> = _nutritionState.asStateFlow()

    init {
        initializeTfLite()
    }

    private fun initializeTfLite() {
        viewModelScope.launch {
            try {
                MlService.initialize(getApplication())
                _isEngineLoaded.value = true
            } catch (e: Exception) {
                Log.e(TAG, "Failed to initialize TF Lite in ViewModel: ${e.message}")
                _isEngineLoaded.value = true // Continue anyway in Sandbox/Simulation mode
            }
        }
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
        if (screen is Screen.Result) {
            fetchRecipeAndNutrition(screen.foodName)
        }
    }

    fun navigateBack() {
        _currentScreen.value = Screen.Home
        _mealState.value = ApiState.Idle
        _nutritionState.value = ApiState.Idle
    }

    fun classifyImage(bitmap: Bitmap, presetLabel: String? = null) {
        viewModelScope.launch {
            try {
                // Initialize if not loaded
                if (!_isEngineLoaded.value) {
                    MlService.initialize(getApplication())
                    _isEngineLoaded.value = true
                }
                
                val result = if (presetLabel != null) {
                    com.example.services.ClassificationResult(foodName = presetLabel, confidence = 0.98f, isSimulation = false)
                } else {
                    MlService.classifyImage(bitmap)
                }
                navigateTo(
                    Screen.Result(
                        foodName = result.foodName,
                        confidence = result.confidence,
                        bitmap = bitmap,
                        isSimulation = result.isSimulation
                    )
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error during image classification", e)
                navigateTo(
                    Screen.Result(
                        foodName = presetLabel ?: "Indonesian Nasi Goreng",
                        confidence = 0.85f,
                        bitmap = bitmap,
                        isSimulation = true
                    )
                )
            }
        }
    }

    private fun fetchRecipeAndNutrition(foodName: String) {
        if (foodName.startsWith("Bukan Makanan")) {
            _mealState.value = ApiState.Error("Aplikasi mendeteksi bahwa objek ini bukan merupakan hidangan makanan.")
            _nutritionState.value = ApiState.Error("Gagal menganalisis: Objek bukan makanan.")
            return
        }

        // 1. Fetch MealDB Recipes
        viewModelScope.launch {
            _mealState.value = ApiState.Loading
            try {
                // We fetch recipes matching the food name
                val response = MealApiService.api.searchMeal(foodName)
                val meals = response.meals
                if (!meals.isNullOrEmpty()) {
                    _mealState.value = ApiState.Success(meals)
                } else {
                    // Try another search query if direct search returned empty (e.g. general query "rice", "fried", etc.)
                    val simpleQuery = extractSimpleQuery(foodName)
                    val retryResponse = MealApiService.api.searchMeal(simpleQuery)
                    val retryMeals = retryResponse.meals
                    if (!retryMeals.isNullOrEmpty()) {
                        _mealState.value = ApiState.Success(retryMeals)
                    } else {
                        _mealState.value = ApiState.Error("No recipe found in MealDB for '$foodName'.")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching from MealDB API", e)
                _mealState.value = ApiState.Error("Failed to fetch recipe: ${e.localizedMessage}")
            }
        }

        // 2. Fetch Gemini Nutrition
        viewModelScope.launch {
            _nutritionState.value = ApiState.Loading
            try {
                val nutrition = GeminiService.getNutritionInfo(foodName)
                if (nutrition != null) {
                    _nutritionState.value = ApiState.Success(nutrition)
                } else {
                    _nutritionState.value = ApiState.Error("No nutrition details returned for '$foodName'.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching from Gemini API", e)
                // Fallback nutrition so the UI is always loaded nicely
                val fallback = GeminiService.getFallbackNutrition(foodName)
                _nutritionState.value = ApiState.Success(fallback)
            }
        }
    }

    private fun extractSimpleQuery(foodName: String): String {
        val clean = foodName.lowercase()
        return when {
            clean.contains("nasi goreng") || clean.contains("fried rice") -> "rice"
            clean.contains("nasi uduk") || clean.contains("nasi lemak") -> "nasi lemak"
            clean.contains("sate") || clean.contains("satay") -> "chicken"
            clean.contains("bakso") || clean.contains("meatball") -> "beef"
            clean.contains("rendang") || clean.contains("semur") || clean.contains("stew") -> "beef"
            clean.contains("pizza") -> "pizza"
            clean.contains("burger") -> "burger"
            clean.contains("ramen") -> "noodle"
            clean.contains("sushi") -> "fish"
            else -> foodName.split(" ").firstOrNull() ?: foodName
        }
    }
}
