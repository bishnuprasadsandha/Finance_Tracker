package com.fibermax.myapplication

import android.app.Application
import com.fibermax.myapplication.data.local.AppDatabase

class FinanceApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this)
    }
}
