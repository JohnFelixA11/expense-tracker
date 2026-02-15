package com.jofey.expensetracker30.sms

data class ParsedTransaction(
    val bank: String,
    val txnType: TxnType,
    val amount: Double,
    val txnDateMillis: Long,
    val description: String?,
    val payee: String?
)

enum class TxnType { CREDIT, DEBIT }
