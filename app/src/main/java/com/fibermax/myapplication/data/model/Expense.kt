package com.fibermax.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val category: Category,
    val paymentMode: PaymentMode,
    val date: Long, // epoch millis
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
