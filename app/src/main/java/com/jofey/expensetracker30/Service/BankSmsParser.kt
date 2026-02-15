package com.jofey.expensetracker30.sms

import com.jofey.expensetracker30.util.AppLog
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class BankSmsParser {

    fun detectBank(address: String?, body: String): String? {
        val a = (address ?: "").uppercase(Locale.ROOT)
        val b = body.uppercase(Locale.ROOT)

        // You can tighten/expand based on your sender IDs. For now, message content is enough.
        val isSbi = a.contains("SBI") || b.contains("-SBI") || b.contains(" FOR OTHER SERVICES-18001234-SBI".uppercase(Locale.ROOT))
        if (isSbi) {
            AppLog.d("SBI detectBank: detected SBI. address=$address")
            return "SBI"
        }
        return null
    }

    /**
     * Parses ONLY the SBI formats you provided.
     */
    fun parseSbi(smsId: Long, senderAddress: String?, smsDateMillis: Long, body: String): ParsedTransaction? {
        val raw = body.replace("\n", " ").trim()
        val text = raw.replace(Regex("\\s+"), " ")

        AppLog.d("SBI parse: smsId=$smsId addr=$senderAddress body=${safeSnippet(text)}")

        // SBI Debit format:
        // Dear UPI user A/C X7579 debited by 16.00 on date 06Feb26 trf to Mr Madeshwar R Refno 603735857030 ...
        val debitRegex = Regex(
            pattern = """A/C\s+([A-Z0-9]+)\s+debited\s+by\s+([0-9]+(?:\.[0-9]{1,2})?)\s+on\s+date\s+([0-9]{2}[A-Za-z]{3}[0-9]{2})\s+trf\s+to\s+(.+?)\s+Refno\s+([0-9]+)""",
            options = setOf(RegexOption.IGNORE_CASE)
        )

        // SBI Credit format:
        // Dear SBI User, your A/c X7579-credited by Rs.180 on 06Feb26 transfer from S  Vishwajeith Ref No 603735215842 -SBI
        val creditRegex = Regex(
            pattern = """A/c\s+([A-Z0-9]+)-credited\s+by\s+Rs\.?\s*([0-9]+(?:\.[0-9]{1,2})?)\s+on\s+([0-9]{2}[A-Za-z]{3}[0-9]{2})\s+transfer\s+from\s+(.+?)\s+Ref\s+No\s+([0-9]+)""",
            options = setOf(RegexOption.IGNORE_CASE)
        )

        debitRegex.find(text)?.let { m ->
            val acct = m.groupValues[1].trim()
            val amountStr = m.groupValues[2].trim()
            val dateStr = m.groupValues[3].trim()
            val payee = m.groupValues[4].trim().cleanupName()
            val refNo = m.groupValues[5].trim()

            val amount = amountStr.toDoubleOrNull()
            val txnDateMillis = parseDdmmyyLike06Feb26(dateStr) ?: smsDateMillis

            if (amount == null) {
                AppLog.w("SBI parse DEBIT: amount parse failed amountStr=$amountStr smsId=$smsId")
                return null
            }

            AppLog.i("SBI parse DEBIT OK: acct=$acct amount=$amount date=$dateStr payee=$payee refNo=$refNo smsId=$smsId")

            return ParsedTransaction(
                bank = "SBI",
                txnType = TxnType.DEBIT,
                amount = amount,
                txnDateMillis = txnDateMillis,
                description = "UPI transfer (Ref: $refNo)",
                payee = payee
            )
        }

        creditRegex.find(text)?.let { m ->
            val acct = m.groupValues[1].trim()
            val amountStr = m.groupValues[2].trim()
            val dateStr = m.groupValues[3].trim()
            val payer = m.groupValues[4].trim().cleanupName()
            val refNo = m.groupValues[5].trim()

            val amount = amountStr.toDoubleOrNull()
            val txnDateMillis = parseDdmmyyLike06Feb26(dateStr) ?: smsDateMillis

            if (amount == null) {
                AppLog.w("SBI parse CREDIT: amount parse failed amountStr=$amountStr smsId=$smsId")
                return null
            }

            AppLog.i("SBI parse CREDIT OK: acct=$acct amount=$amount date=$dateStr payer=$payer refNo=$refNo smsId=$smsId")

            return ParsedTransaction(
                bank = "SBI",
                txnType = TxnType.CREDIT,
                amount = amount,
                txnDateMillis = txnDateMillis,
                description = "UPI received (Ref: $refNo)",
                payee = payer // using payee field as "counterparty" (payer for credits)
            )
        }

        AppLog.d("SBI parse: NO MATCH smsId=$smsId body=${safeSnippet(text)}")
        return null
    }

    private fun parseDdmmyyLike06Feb26(ddMmmYy: String): Long? {
        return try {
            val formatter = DateTimeFormatter.ofPattern("ddMMMyy", Locale.ENGLISH)
            val localDate = LocalDate.parse(ddMmmYy, formatter)
            val zoned = localDate.atStartOfDay(ZoneId.systemDefault())
            zoned.toInstant().toEpochMilli()
        } catch (t: Throwable) {
            AppLog.w("SBI date parse failed for '$ddMmmYy'", t)
            null
        }
    }

    private fun safeSnippet(text: String): String =
        text.take(120).replace(Regex("\\s+"), " ")

    private fun String.cleanupName(): String {
        // collapse extra spaces like "S  Vishwajeith"
        return this.replace(Regex("\\s+"), " ").trim()
            .trimEnd('.', ',', ';')
            .take(80)
    }
}
