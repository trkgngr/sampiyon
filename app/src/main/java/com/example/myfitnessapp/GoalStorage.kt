package com.example.myfitnessapp

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// DataStore oluşturma
private val Context.dataStore by preferencesDataStore(name = "user_data")

data class DailyGoals(
    val stepGoal: Int,
    val waterGoal: Int,
    val currentSteps: Int = 0,
    val currentWater: Int = 0
)

class GoalStorage(private val context: Context) {

    companion object {
        val STEP_GOAL_KEY = intPreferencesKey("step_goal")
        val WATER_GOAL_KEY = intPreferencesKey("water_goal")
        val CURRENT_STEP_KEY = intPreferencesKey("current_steps")
        val CURRENT_WATER_KEY = intPreferencesKey("current_water")
        val LAST_DATE_KEY = stringPreferencesKey("last_date")
    }

    val goalsFlow: Flow<DailyGoals> = context.dataStore.data.map { preferences ->
        val stepGoal = preferences[STEP_GOAL_KEY] ?: 0
        val waterGoal = preferences[WATER_GOAL_KEY] ?: 0
        val currentSteps = preferences[CURRENT_STEP_KEY] ?: 0
        val currentWater = preferences[CURRENT_WATER_KEY] ?: 0
        DailyGoals(stepGoal, waterGoal, currentSteps, currentWater)
    }

    // --- GÜN KONTROLÜ VE ARŞİVLEME ---
    suspend fun checkAndResetDay() {
        val today = getTodayDateString()

        context.dataStore.edit { preferences ->
            val lastDate = preferences[LAST_DATE_KEY] ?: ""

            // Eğer kayıtlı tarih bugünden farklıysa ve daha önce bir kayıt varsa
            if (lastDate.isNotEmpty() && lastDate != today) {

                // 1. ÖNCE ESKİ VERİYİ ARŞİVE KAYDET (Örn: history_steps_20231027)
                val yesterdaySteps = preferences[CURRENT_STEP_KEY] ?: 0
                val yesterdayWater = preferences[CURRENT_WATER_KEY] ?: 0

                val oldStepKey = intPreferencesKey("history_steps_$lastDate")
                val oldWaterKey = intPreferencesKey("history_water_$lastDate")

                preferences[oldStepKey] = yesterdaySteps
                preferences[oldWaterKey] = yesterdayWater

                // 2. SONRA SAYAÇLARI SIFIRLA
                preferences[CURRENT_STEP_KEY] = 0
                preferences[CURRENT_WATER_KEY] = 0
            }

            // Tarihi güncelle
            preferences[LAST_DATE_KEY] = today
        }
    }

    // --- SON 7 GÜNÜN VERİSİNİ ÇEKME ---
    // Bu fonksiyon geriye doğru 7 günün tarihlerini oluşturur ve arşivden okur
    suspend fun getLast7DaysHistory(): Pair<List<Float>, List<Float>> {
        val preferences = context.dataStore.data.first()
        val calendar = Calendar.getInstance()

        // Pzt(0) -> Paz(6) sırasına göre dizeceğiz.
        // Ancak basitleştirmek için son 7 günü (Bugün dahil geriye doğru) alalım.

        val stepsHistory = MutableList(7) { 0f }
        val waterHistory = MutableList(7) { 0f }

        // Bugünden geriye doğru 7 günü kontrol et
        // (Burada basit bir mantıkla son 7 gün grafiği yapıyoruz)
        for (i in 0..6) {
            val dateString = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(calendar.time)

            // Eğer "bugün" ise aktif sayaçtan, "geçmiş" ise arşivden oku
            val stepVal: Int
            val waterVal: Int

            if (i == 0) { // Bugün (Listenin en solu veya sağı, dizilime göre değişir)
                stepVal = preferences[CURRENT_STEP_KEY] ?: 0
                waterVal = preferences[CURRENT_WATER_KEY] ?: 0
            } else {
                stepVal = preferences[intPreferencesKey("history_steps_$dateString")] ?: 0
                waterVal = preferences[intPreferencesKey("history_water_$dateString")] ?: 0
            }

            // Listeyi doldur (Tersten ekliyoruz ki grafik soldan sağa aksın)
            // 6-i diyerek bugünü en sağa koyuyoruz
            stepsHistory[6 - i] = stepVal.toFloat()
            waterHistory[6 - i] = waterVal.toFloat()

            // Bir gün geri git
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }

        return Pair(stepsHistory, waterHistory)
    }

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
    }

    // --- Diğer kayıt fonksiyonları ---
    suspend fun saveGoals(step: Int, water: Int) {
        context.dataStore.edit { preferences ->
            preferences[STEP_GOAL_KEY] = step
            preferences[WATER_GOAL_KEY] = water
        }
    }

    suspend fun addWater(amount: Int) {
        context.dataStore.edit { preferences ->
            val current = preferences[CURRENT_WATER_KEY] ?: 0
            preferences[CURRENT_WATER_KEY] = current + amount
        }
    }

    suspend fun addSteps(amount: Int) {
        context.dataStore.edit { preferences ->
            val current = preferences[CURRENT_STEP_KEY] ?: 0
            preferences[CURRENT_STEP_KEY] = current + amount
        }
    }
}   