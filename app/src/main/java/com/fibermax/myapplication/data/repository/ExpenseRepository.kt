package com.fibermax.myapplication.data.repository

import com.fibermax.myapplication.data.local.CategorySpending
import com.fibermax.myapplication.data.local.ExpenseDao
import com.fibermax.myapplication.data.model.Category
import com.fibermax.myapplication.data.model.Expense
import com.fibermax.myapplication.data.model.PaymentMode
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val expenseDao: ExpenseDao) {

    fun getAllExpenses(): Flow<List<Expense>> = expenseDao.getAllExpenses()

    fun getRecentExpenses(limit: Int = 5): Flow<List<Expense>> = expenseDao.getRecentExpenses(limit)

    fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<Expense>> =
        expenseDao.getExpensesByDateRange(startDate, endDate)

    fun getFilteredExpenses(
        startDate: Long,
        endDate: Long,
        category: Category? = null,
        paymentMode: PaymentMode? = null
    ): Flow<List<Expense>> = expenseDao.getFilteredExpenses(
        startDate, endDate,
        category?.name,
        paymentMode?.name
    )

    fun getTotalSpending(startDate: Long, endDate: Long): Flow<Double?> =
        expenseDao.getTotalSpending(startDate, endDate)

    fun getSpendingByCategory(startDate: Long, endDate: Long): Flow<List<CategorySpending>> =
        expenseDao.getSpendingByCategory(startDate, endDate)

    fun getAverageMonthlySpending(): Flow<Double?> = expenseDao.getAverageMonthlySpending()

    suspend fun getExpenseById(id: Long): Expense? = expenseDao.getExpenseById(id)

    suspend fun insertExpense(expense: Expense): Long = expenseDao.insert(expense)

    suspend fun updateExpense(expense: Expense) = expenseDao.update(expense)

    suspend fun deleteExpense(expense: Expense) = expenseDao.delete(expense)
}
