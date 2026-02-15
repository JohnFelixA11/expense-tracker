package com.jofey.expensetracker30.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val smsId: Long,                    // stable dedupe key from SMS provider
    val bank: String,                   // "SBI", "HDFC", "IOB"
    val txnType: String,                // "CREDIT" / "DEBIT"
    val amount: Double,
    val currency: String = "INR",
    val txnDateMillis: Long,            // when txn happened (best effort)
    val description: String?,
    val payee: String?,
    val senderAddress: String?,         // e.g., "HDFCBK"
    val rawBody: String,                // store original text for future fixes
    val createdAtMillis: Long = System.currentTimeMillis()
)
