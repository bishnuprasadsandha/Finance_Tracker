package com.fibermax.myapplication.data.repository

import com.fibermax.myapplication.data.local.BudgetDao
import com.fibermax.myapplication.data.model.Budget
import kotlinx.coroutines.flow.Flow

class BudgetRepository(private val budgetDao: BudgetDao) {

    fun getBudgetForMonth(monthYear: String): Flow<Budget?> =
        budgetDao.getBudgetForMonth(monthYear)

    fun getAllBudgets(): Flow<List<Budget>> = budgetDao.getAllBudgets()

    suspend fun setBudget(budget: Budget): Long = budgetDao.insert(budget)

    suspend fun deleteBudget(id: Long) = budgetDao.deleteById(id)
}
