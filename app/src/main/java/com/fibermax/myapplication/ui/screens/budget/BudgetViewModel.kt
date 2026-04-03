package com.fibermax.myapplication.ui.screens.budget

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fibermax.myapplication.data.local.AppDatabase
import com.fibermax.myapplication.data.model.Budget
import com.fibermax.myapplication.data.repository.BudgetRepository
import com.fibermax.myapplication.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BudgetViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val budgetRepository = BudgetRepository(database.budgetDao())
    private val expenseRepository = ExpenseRepository(database.expenseDao())

    private val currentMonthYear: String = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        .format(Calendar.getInstance().time)

    private val monthStart: Long
    private val monthEnd: Long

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
    }

    val currentBudget = budgetRepository.getBudgetForMonth(currentMonthYear)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val totalSpending = expenseRepository.getTotalSpending(monthStart, monthEnd)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val allBudgets = budgetRepository.getAllBudgets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _budgetInput = MutableStateFlow("")
    val budgetInput: StateFlow<String> = _budgetInput.asStateFlow()

    fun updateBudgetInput(value: String) {
        if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            _budgetInput.value = value
        }
    }

    fun saveBudget() {
        val amount = _budgetInput.value.toDoubleOrNull() ?: return
        if (amount <= 0) return

        viewModelScope.launch {
            budgetRepository.setBudget(
                Budget(monthYear = currentMonthYear, amount = amount)
            )
            _budgetInput.value = ""
        }
    }

    fun deleteBudget(id: Long) {
        viewModelScope.launch {
            budgetRepository.deleteBudget(id)
        }
    }
}
