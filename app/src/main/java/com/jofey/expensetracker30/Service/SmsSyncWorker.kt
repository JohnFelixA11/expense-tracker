package com.jofey.expensetracker30.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.jofey.expensetracker30.data.TransactionRepository

class SmsSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            TransactionRepository(applicationContext).syncFromSms()
            Result.success()
        } catch (t: Throwable) {
            Result.retry()
        }
    }
}
