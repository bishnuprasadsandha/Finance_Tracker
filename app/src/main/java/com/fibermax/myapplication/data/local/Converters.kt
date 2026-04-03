package com.fibermax.myapplication.data.local

import androidx.room.TypeConverter
import com.fibermax.myapplication.data.model.Category
import com.fibermax.myapplication.data.model.PaymentMode

class Converters {
    @TypeConverter
    fun fromCategory(value: Category): String = value.name

    @TypeConverter
    fun toCategory(value: String): Category = Category.valueOf(value)

    @TypeConverter
    fun fromPaymentMode(value: PaymentMode): String = value.name

    @TypeConverter
    fun toPaymentMode(value: String): PaymentMode = PaymentMode.valueOf(value)
}
