package com.jofey.expensetracker30.data

import android.content.Context
import com.jofey.expensetracker30.Entity.TransactionEntity
import com.jofey.expensetracker30.sms.BankSmsParser
import com.jofey.expensetracker30.sms.SmsReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TransactionRepository(private val context: Context) {

    private val db = AppDatabase.get(context)
    private val dao = db.transactionDao()
    private val reader = SmsReader(context.contentResolver)
    private val parser = BankSmsParser()

    fun observeTransactions() = dao.observeAll()
    suspend fun syncFromSms(): Int = withContext(Dispatchers.IO) {
        val inbox = reader.readInbox()

        val toInsert = mutableListOf<TransactionEntity>()

        for (sms in inbox) {
            // Dedupe on smsId
            if (dao.existsBySmsId(sms.id)) continue

            val bank = parser.detectBank(sms.address, sms.body) ?: continue
            if (bank != "SBI") continue

            val parsed = parser.parseSbi(
                smsId = sms.id,
                senderAddress = sms.address,
                smsDateMillis = sms.dateMillis,
                body = sms.body
            ) ?: continue

            toInsert.add(
                TransactionEntity(
                    smsId = sms.id,
                    bank = parsed.bank,
                    txnType = parsed.txnType.name,
                    amount = parsed.amount,
                    txnDateMillis = parsed.txnDateMillis,
                    description = parsed.description,
                    payee = parsed.payee,
                    senderAddress = sms.address,
                    rawBody = sms.body
                )
            )
        }

        if (toInsert.isNotEmpty()) dao.insertAll(toInsert)
        toInsert.size
    }
}
