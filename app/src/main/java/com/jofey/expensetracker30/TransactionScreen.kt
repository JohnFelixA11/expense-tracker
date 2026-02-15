@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.jofey.expensetracker30.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jofey.expensetracker30.Entity.TransactionEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionScreen(vm: TransactionViewModel = viewModel()) {
    val transactions by vm.transactions.collectAsStateWithLifecycle(initialValue = emptyList())

    Scaffold(
        topBar = { TopAppBar(title = { Text("Transactions") }) }
    ) { padding ->
        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No transactions yet")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(transactions) { txn ->
                    TransactionRow(txn)
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(txn: TransactionEntity) {
    val isCredit = txn.txnType == "CREDIT"
    val date = remember(txn.txnDateMillis) {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(txn.txnDateMillis))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = txn.payee ?: txn.description ?: "Transaction",
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = txn.bank, style = MaterialTheme.typography.bodySmall)
                }

                Text(
                    text = (if (isCredit) "+₹" else "-₹") + txn.amount,
                    color = if (isCredit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(6.dp))
            Text(text = date, style = MaterialTheme.typography.bodySmall)
        }
    }
}
