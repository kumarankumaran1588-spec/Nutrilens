package com.kumaran.nutrilens.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kumaran.nutrilens.data.DailyActivity
import com.kumaran.nutrilens.data.FoodEntry
import com.kumaran.nutrilens.data.NutritionRepository
import com.kumaran.nutrilens.data.NutritionResult
import com.kumaran.nutrilens.util.ActivityStore
import com.kumaran.nutrilens.util.FoodDb
import com.kumaran.nutrilens.util.HistoryStore
import com.kumaran.nutrilens.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface Screen {
    data object Home : Screen
    data object Entry : Screen
    data object Analytics : Screen
    data object FoodSearch : Screen
    data class Analyzing(val imageUri: Uri?, val label: String? = null) : Screen
    data class Result(val result: NutritionResult) : Screen
    data class Error(val message: String, val imageUri: Uri?) : Screen
}

class NutriViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = NutritionRepository()

    private val _screen = MutableStateFlow<Screen>(Screen.Home)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _history = MutableStateFlow<List<NutritionResult>>(emptyList())
    val history: StateFlow<List<NutritionResult>> = _history.asStateFlow()

    private val _activity = MutableStateFlow<DailyActivity?>(null)
    val activity: StateFlow<DailyActivity?> = _activity.asStateFlow()

    private val _foods = MutableStateFlow<List<FoodEntry>>(emptyList())
    val foods: StateFlow<List<FoodEntry>> = _foods.asStateFlow()

    init {
        _history.value = HistoryStore.load(getApplication())
        _activity.value = ActivityStore.loadToday(getApplication())
    }

    private fun addToHistory(result: NutritionResult) {
        val updated = listOf(result) + _history.value
        _history.value = updated
        HistoryStore.save(getApplication(), updated)
    }

    fun analyze(imageUri: Uri) {
        _screen.value = Screen.Analyzing(imageUri)
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    val enc = ImageUtils.uriToBase64(getApplication(), imageUri)
                    repo.analyze(enc.base64, enc.mediaType)
                }
                val withImage = result.copy(imageUri = imageUri.toString())
                addToHistory(withImage)
                _screen.value = Screen.Result(withImage)
            } catch (e: Exception) {
                _screen.value = Screen.Error(
                    message = e.message ?: "Something went wrong while analysing the image.",
                    imageUri = imageUri
                )
            }
        }
    }

    fun analyzeText(description: String) {
        val trimmed = description.trim()
        if (trimmed.isEmpty()) return
        _screen.value = Screen.Analyzing(imageUri = null, label = trimmed)
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) { repo.analyzeText(trimmed) }
                addToHistory(result)
                _screen.value = Screen.Result(result)
            } catch (e: Exception) {
                _screen.value = Screen.Error(
                    message = e.message ?: "Something went wrong while calculating.",
                    imageUri = null
                )
            }
        }
    }

    fun importHealth(imageUri: Uri) {
        _screen.value = Screen.Analyzing(imageUri = imageUri, label = "Reading health data")
        viewModelScope.launch {
            try {
                val reading = withContext(Dispatchers.IO) {
                    val enc = ImageUtils.uriToBase64(getApplication(), imageUri)
                    repo.analyzeHealth(enc.base64, enc.mediaType)
                }
                mergeTodayActivity(reading)
                _screen.value = Screen.Home
            } catch (e: Exception) {
                _screen.value = Screen.Error(
                    message = e.message ?: "Could not read the health screenshot.",
                    imageUri = imageUri
                )
            }
        }
    }

    private fun mergeTodayActivity(r: com.kumaran.nutrilens.data.HealthReading) {
        val key = ActivityStore.todayKey()
        val existing = _activity.value ?: DailyActivity(dateKey = key)
        // Keep any previously imported value if this screenshot didn't include it.
        val merged = existing.copy(
            dateKey = key,
            sleepHours = if (r.sleepHours > 0) r.sleepHours else existing.sleepHours,
            sleepScore = if (r.sleepScore > 0) r.sleepScore else existing.sleepScore,
            activeCalories = if (r.activeCalories > 0) r.activeCalories else existing.activeCalories,
            steps = if (r.steps > 0) r.steps else existing.steps,
            exercise = if (r.exercise.isNotBlank()) r.exercise else existing.exercise,
            timestamp = System.currentTimeMillis()
        )
        _activity.value = merged
        val map = ActivityStore.load(getApplication()).toMutableMap()
        map[key] = merged
        ActivityStore.save(getApplication(), map)
    }

    fun openResult(result: NutritionResult) {
        _screen.value = Screen.Result(result)
    }

    fun goEntry() {
        _screen.value = Screen.Entry
    }

    fun goAnalytics() {
        _screen.value = Screen.Analytics
    }

    fun goFoodSearch() {
        _screen.value = Screen.FoodSearch
        if (_foods.value.isEmpty()) {
            viewModelScope.launch {
                val list = withContext(Dispatchers.Default) { FoodDb.load(getApplication()) }
                _foods.value = list
            }
        }
    }

    /** Logs a result built locally (USDA lookup) — no API call. */
    fun logResult(result: NutritionResult) {
        addToHistory(result)
        _screen.value = Screen.Result(result)
    }

    fun goHome() {
        _screen.value = Screen.Home
    }
}
