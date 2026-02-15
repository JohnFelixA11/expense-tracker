package com.jofey.expensetracker30.sms

import android.content.ContentResolver
import android.provider.Telephony
import com.jofey.expensetracker30.util.AppLog

class SmsReader(private val contentResolver: ContentResolver) {

    fun readInbox(): List<SmsMessage> {
        AppLog.i("SmsReader: Starting inbox read (limit=2000)")
        val uri = Telephony.Sms.Inbox.CONTENT_URI
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE
        )
        val sortOrder = "${Telephony.Sms.DATE} DESC"

        val results = mutableListOf<SmsMessage>()
        contentResolver.query(uri, projection, null, null, sortOrder)?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(Telephony.Sms._ID)
            val addrIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val bodyIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.BODY)
            val dateIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.DATE)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIdx)
                val address = cursor.getString(addrIdx)
                val body = cursor.getString(bodyIdx) ?: ""
                val dateMillis = cursor.getLong(dateIdx)

                results.add(SmsMessage(id, address, body, dateMillis))
            }
            AppLog.i("SmsReader: Queried ${cursor.count} rows, returned=${results.size}")
        }?: run {
            AppLog.w("SmsReader: query() returned null cursor (no permission? provider blocked?)")
        }
        return results
    }
}
