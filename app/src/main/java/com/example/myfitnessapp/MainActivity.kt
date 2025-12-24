package com.example.myfitnessapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // ViewModel'i başlat
            val viewModel: FitnessViewModel = viewModel()

            // 1. ANLIK VERİLERİ DİNLE
            val goalsState by viewModel.goals.collectAsState()
            val currentSteps by viewModel.currentSteps.collectAsState()
            val currentWater by viewModel.currentWater.collectAsState()

            // 2. GEÇMİŞ (GRAFİK) VERİLERİNİ DİNLE
            // ViewModel'den gelen son 7 günün listesi
            val historySteps by viewModel.weeklySteps.collectAsState()
            val historyWater by viewModel.weeklyWater.collectAsState()

            // Veriler yüklenene kadar bekleme ekranı
            if (goalsState == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                // Veriler hazır, Ekranı Çiz
                HomeScreen(
                    goals = goalsState!!,
                    currentSteps = currentSteps,
                    currentWater = currentWater,

                    // Grafik için geçmiş verilerini gönderiyoruz
                    weeklyStepsData = historySteps,
                    weeklyWaterData = historyWater,

                    // İşlevler
                    onSetGoals = { steps, water -> viewModel.setGoals(steps, water) },
                    onAddWater = { amount -> viewModel.addWater(amount) },
                    onAddSteps = { amount -> viewModel.addSteps(amount) }
                )
            }
        }
    }
}