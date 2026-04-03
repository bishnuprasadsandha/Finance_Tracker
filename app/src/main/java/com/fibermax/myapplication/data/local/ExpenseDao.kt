package com.fibermax.myapplication.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.fibermax.myapplication.data.model.Category
import com.fibermax.myapplication.data.model.Expense
import com.fibermax.myapplication.data.model.PaymentMode
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: Expense): Long

    @Update
    suspend fun update(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getExpenseById(id: Long): Expense?

    @Query("SELECT * FROM expenses WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE category = :category ORDER BY date DESC")
    fun getExpensesByCategory(category: Category): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE paymentMode = :paymentMode ORDER BY date DESC")
    fun getExpensesByPaymentMode(paymentMode: PaymentMode): Flow<List<Expense>>

    @Query("""
        SELECT * FROM expenses
        WHERE date BETWEEN :startDate AND :endDate
        AND (:category IS NULL OR category = :category)
        AND (:paymentMode IS NULL OR paymentMode = :paymentMode)
        ORDER BY date DESC
    """)
    fun getFilteredExpenses(
        startDate: Long,
        endDate: Long,
        category: String?,
        paymentMode: String?
    ): Flow<List<Expense>>

    @Query("SELECT * FROM expenses ORDER BY date DESC LIMIT :limit")
    fun getRecentExpenses(limit: Int): Flow<List<Expense>>

    @Query("SELECT SUM(amount) FROM expenses WHERE date BETWEEN :startDate AND :endDate")
    fun getTotalSpending(startDate: Long, endDate: Long): Flow<Double?>

    @Query("SELECT category, SUM(amount) as total FROM expenses WHERE date BETWEEN :startDate AND :endDate GROUP BY category ORDER BY total DESC")
    fun getSpendingByCategory(startDate: Long, endDate: Long): Flow<List<CategorySpending>>

    @Query("SELECT AVG(monthlyTotal) FROM (SELECT SUM(amount) as monthlyTotal FROM expenses GROUP BY strftime('%Y-%m', date / 1000, 'unixepoch'))")
    fun getAverageMonthlySpending(): Flow<Double?>

    @Query("SELECT SUM(amount) FROM expenses WHERE date BETWEEN :startDate AND :endDate AND category = :category")
    fun getTotalByCategory(startDate: Long, endDate: Long, category: Category): Flow<Double?>
}

data class CategorySpending(
    val category: Category,
    val total: Double
)
