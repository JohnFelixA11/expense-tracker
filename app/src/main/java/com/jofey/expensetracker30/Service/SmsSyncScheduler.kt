package com.jofey.expensetracker30.work

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

object SmsSyncScheduler {
    private const val UNIQUE_NAME = "sms_sync_once"

    fun runOnce(context: Context) {
        val req = OneTimeWorkRequestBuilder<SmsSyncWorker>().build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(UNIQUE_NAME, ExistingWorkPolicy.KEEP, req)
    }
}
