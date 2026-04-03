package com.fibermax.myapplication.ui.screens.addexpense

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fibermax.myapplication.data.local.AppDatabase
import com.fibermax.myapplication.data.model.Category
import com.fibermax.myapplication.data.model.Expense
import com.fibermax.myapplication.data.model.PaymentMode
import com.fibermax.myapplication.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExpenseFormState(
    val id: Long = 0,
    val amount: String = "",
    val category: Category = Category.FOOD,
    val paymentMode: PaymentMode = PaymentMode.UPI,
    val date: Long = System.currentTimeMillis(),
    val notes: String = "",
    val isEditing: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)

class AddEditExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = ExpenseRepository(database.expenseDao())

    private val _formState = MutableStateFlow(ExpenseFormState())
    val formState: StateFlow<ExpenseFormState> = _formState.asStateFlow()

    fun loadExpense(expenseId: Long) {
        viewModelScope.launch {
            val expense = repository.getExpenseById(expenseId)
            if (expense != null) {
                _formState.value = ExpenseFormState(
                    id = expense.id,
                    amount = expense.amount.toString(),
                    category = expense.category,
                    paymentMode = expense.paymentMode,
                    date = expense.date,
                    notes = expense.notes,
                    isEditing = true
                )
            }
        }
    }

    fun updateAmount(amount: String) {
        // Allow only valid decimal input
        if (amount.isEmpty() || amount.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            _formState.value = _formState.value.copy(amount = amount, errorMessage = null)
        }
    }

    fun updateCategory(category: Category) {
        _formState.value = _formState.value.copy(category = category)
    }

    fun updatePaymentMode(paymentMode: PaymentMode) {
        _formState.value = _formState.value.copy(paymentMode = paymentMode)
    }

    fun updateDate(date: Long) {
        _formState.value = _formState.value.copy(date = date)
    }

    fun updateNotes(notes: String) {
        _formState.value = _formState.value.copy(notes = notes)
    }

    fun saveExpense() {
        val state = _formState.value
        val amount = state.amount.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _formState.value = state.copy(errorMessage = "Please enter a valid amount")
            return
        }

        viewModelScope.launch {
            val expense = Expense(
                id = state.id,
                amount = amount,
                category = state.category,
                paymentMode = state.paymentMode,
                date = state.date,
                notes = state.notes.trim()
            )

            if (state.isEditing) {
                repository.updateExpense(expense)
            } else {
                repository.insertExpense(expense)
            }

            _formState.value = state.copy(isSaved = true)
        }
    }
}
