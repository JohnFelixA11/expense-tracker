package com.jofey.expensetracker30

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.core.content.ContextCompat
import com.jofey.expensetracker30.ui.theme.ExpenseTracker30Theme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.jofey.expensetracker30.ui.TransactionScreen
import com.jofey.expensetracker30.util.AppLog
import com.jofey.expensetracker30.work.SmsSyncScheduler

class MainActivity : ComponentActivity() {

    private val requestReadSms = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        AppLog.i("READ_SMS permission result: granted=$granted")
        if (granted) {
            SmsSyncScheduler.runOnce(this)
            AppLog.i("Enqueued SMS sync worker")
        } else {
            AppLog.w("READ_SMS denied - cannot sync SMS")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val hasPerm = ContextCompat.checkSelfPermission(
            this, Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED

        AppLog.i("App start. READ_SMS already granted? $hasPerm")

        if (!hasPerm) requestReadSms.launch(Manifest.permission.READ_SMS)
        else SmsSyncScheduler.runOnce(this)

        setContent {
            com.jofey.expensetracker30.ui.theme.ExpenseTracker30Theme {
                com.jofey.expensetracker30.ui.TransactionScreen()
            }
        }

    }
}

@Composable
private fun PermissionStatusScreen(hasPermInitially: Boolean) {
    var hasPermission by remember { mutableStateOf(hasPermInitially) }

    // NOTE: For a real UI, observe permission via lifecycle onResume and update state.
    Column {
        Text(
            text = if (hasPermission) "SMS permission granted. Syncing…" else "SMS permission needed to read bank SMS."
        )
    }
}
