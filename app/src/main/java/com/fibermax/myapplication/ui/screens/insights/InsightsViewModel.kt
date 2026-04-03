package com.fibermax.myapplication.ui.screens.insights

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fibermax.myapplication.data.local.AppDatabase
import com.fibermax.myapplication.data.local.CategorySpending
import com.fibermax.myapplication.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

class InsightsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = ExpenseRepository(database.expenseDao())

    private val monthStart: Long
    private val monthEnd: Long
    private val weekStart: Long

    init {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        monthStart = calendar.timeInMillis

        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.MILLISECOND, -1)
        monthEnd = calendar.timeInMillis

        // Week start (Monday)
        val weekCal = Calendar.getInstance()
        weekCal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        weekCal.set(Calendar.HOUR_OF_DAY, 0)
        weekCal.set(Calendar.MINUTE, 0)
        weekCal.set(Calendar.SECOND, 0)
        weekCal.set(Calendar.MILLISECOND, 0)
        weekStart = weekCal.timeInMillis
    }

    val monthlySpending: StateFlow<Double?> = repository
        .getTotalSpending(monthStart, monthEnd)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val weeklySpending: StateFlow<Double?> = repository
        .getTotalSpending(weekStart, System.currentTimeMillis())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val categoryBreakdown: StateFlow<List<CategorySpending>> = repository
        .getSpendingByCategory(monthStart, monthEnd)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val averageMonthly: StateFlow<Double?> = repository
        .getAverageMonthlySpending()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dailyAverage: Double?
        get() {
            val total = monthlySpending.value ?: return null
            val cal = Calendar.getInstance()
            val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
            return if (dayOfMonth > 0) total / dayOfMonth else null
        }
}
