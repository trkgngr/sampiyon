package com.example.myfitnessapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FitnessViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = GoalStorage(application)

    private val _allData = storage.goalsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val goals: StateFlow<DailyGoals?> = _allData

    val currentSteps: StateFlow<Int> = _allData.map { it?.currentSteps ?: 0 }
        .stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0)

    val currentWater: StateFlow<Int> = _allData.map { it?.currentWater ?: 0 }
        .stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0)

    // --- GRAFİK İÇİN GEÇMİŞ VERİSİ ---
    private val _weeklySteps = MutableStateFlow<List<Float>>(listOf(0f,0f,0f,0f,0f,0f,0f))
    val weeklySteps = _weeklySteps.asStateFlow()

    private val _weeklyWater = MutableStateFlow<List<Float>>(listOf(0f,0f,0f,0f,0f,0f,0f))
    val weeklyWater = _weeklyWater.asStateFlow()

    init {
        // 1. Günü kontrol et ve gerekirse eskileri arşivle
        viewModelScope.launch {
            storage.checkAndResetDay()
            // Kontrol bittikten sonra geçmişi yükle
            loadHistory()
        }
    }

    // Veri her değiştiğinde (su ekleyince) grafiği de güncellemek için
    private fun loadHistory() {
        viewModelScope.launch {
            val history = storage.getLast7DaysHistory()
            _weeklySteps.value = history.first
            _weeklyWater.value = history.second
        }
    }

    // --- İŞLEVLER ---

    fun setGoals(steps: Int, water: Int) {
        viewModelScope.launch { storage.saveGoals(steps, water) }
    }

    fun addWater(amount: Int) {
        viewModelScope.launch {
            storage.addWater(amount)
            loadHistory() // Grafik güncellensin
        }
    }

    fun addSteps(amount: Int) {
        viewModelScope.launch {
            storage.addSteps(amount)
            loadHistory() // Grafik güncellensin
        }
    }
}