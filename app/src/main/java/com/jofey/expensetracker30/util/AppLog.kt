package com.jofey.expensetracker30.util

import android.util.Log
import com.jofey.expensetracker30.BuildConfig

object AppLog {
    private const val TAG = "ExpenseTracker"

    fun d(message: String) {
        if (BuildConfig.DEBUG) Log.d(TAG, message)
    }

    fun i(message: String) {
        Log.i(TAG, message)
    }

    fun w(message: String, tr: Throwable? = null) {
        if (tr != null) Log.w(TAG, message, tr) else Log.w(TAG, message)
    }

    fun e(message: String, tr: Throwable? = null) {
        if (tr != null) Log.e(TAG, message, tr) else Log.e(TAG, message)
    }
}
