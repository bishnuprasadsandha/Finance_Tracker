package com.fibermax.myapplication.ui.screens.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.fibermax.myapplication.data.local.AppDatabase
import com.fibermax.myapplication.data.local.CategorySpending
import com.fibermax.myapplication.data.model.Budget
import com.fibermax.myapplication.data.model.Expense
import com.fibermax.myapplication.data.repository.BudgetRepository
import com.fibermax.myapplication.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val expenseRepository = ExpenseRepository(database.expenseDao())
    private val budgetRepository = BudgetRepository(database.budgetDao())

    private val monthStart: Long
    private val monthEnd: Long
    private val currentMonthYear: String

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

        currentMonthYear = SimpleDateFormat("yyyy-MM", Locale.getDefault())
            .format(Calendar.getInstance().time)
    }

    val totalMonthlySpending: Flow<Double?> =
        expenseRepository.getTotalSpending(monthStart, monthEnd)

    val categorySpending: Flow<List<CategorySpending>> =
        expenseRepository.getSpendingByCategory(monthStart, monthEnd)

    val recentExpenses: Flow<List<Expense>> =
        expenseRepository.getRecentExpenses(5)

    val currentBudget: Flow<Budget?> =
        budgetRepository.getBudgetForMonth(currentMonthYear)
}
