package com.jofey.expensetracker30.sms

data class SmsMessage(
    val id: Long,
    val address: String?,
    val body: String,
    val dateMillis: Long
)
