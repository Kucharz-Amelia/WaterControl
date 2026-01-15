package com.example.watercontrol

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.watercontrol.data.AppDatabase
import com.example.watercontrol.data.WaterEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class WaterViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val dao = database.waterDao()

    private val prefs = application.getSharedPreferences("water_preferences", Context.MODE_PRIVATE)
    private val KEY_DAILY_GOAL = "daily_goal_ml"

    private val _todayTotal = MutableStateFlow(0)
    val todayTotal: StateFlow<Int> = _todayTotal.asStateFlow()

    private val _todayEntries = MutableStateFlow<List<WaterEntry>>(emptyList())
    val todayEntries: StateFlow<List<WaterEntry>> = _todayEntries.asStateFlow()

    private val _allDays = MutableStateFlow<List<DaySummary>>(emptyList())
    val allDays: StateFlow<List<DaySummary>> = _allDays.asStateFlow()

    private val _dailyGoal = MutableStateFlow(2000)
    val dailyGoal: StateFlow<Int> = _dailyGoal.asStateFlow()

    private val today = LocalDate.now()

    init {
        loadDailyGoal()     // wczytujemy zapisany cel
        loadTodayData()
        loadAllDays()
    }

    private fun loadDailyGoal() {
        val savedGoal = prefs.getInt(KEY_DAILY_GOAL, 2000)
        _dailyGoal.value = savedGoal
    }

    fun setDailyGoal(newGoal: Int) {
        if (newGoal in 500..15000) {
            _dailyGoal.value = newGoal
            prefs.edit().putInt(KEY_DAILY_GOAL, newGoal).apply()
        }
    }

    fun refreshData() {
        loadDailyGoal()
        loadTodayData()
        loadAllDays()
    }
    private fun loadTodayData() {
        viewModelScope.launch {
            val total = dao.getTotalForDate(today) ?: 0
            _todayTotal.value = total

            val entries = dao.getEntriesForDate(today)
            _todayEntries.value = entries.sortedBy { it.timestamp }
        }
    }

    private fun loadAllDays() {
        viewModelScope.launch {
            val allEntries = dao.getAllEntries().first()

            val grouped = allEntries
                .groupBy { it.date }
                .map { (date, entries) ->
                    DaySummary(date, entries.sumOf { it.amount })
                }
                .sortedByDescending { it.date }

            _allDays.value = grouped
        }
    }

    fun addWater(amount: Int) {
        if (amount <= 0) return

        viewModelScope.launch {
            val entry = WaterEntry(
                amount = amount,
                timestamp = java.time.LocalDateTime.now()
            )
            dao.insert(entry)
            loadTodayData()
            loadAllDays()
        }
    }

    fun deleteEntry(entry: WaterEntry) {
        viewModelScope.launch {
            dao.delete(entry)
            loadTodayData()
            loadAllDays()
        }
    }

    data class DaySummary(
        val date: LocalDate,
        val totalAmount: Int
    )
}