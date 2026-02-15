package com.jofey.expensetracker30.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.jofey.expensetracker30.data.AppDatabase

class TransactionViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).transactionDao()
    val transactions = dao.observeAll()
}
