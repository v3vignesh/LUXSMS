package com.luxsms.app.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.ContentValues
import android.provider.Telephony
import android.telephony.SmsMessage

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_DELIVER_ACTION) return
        val messages=Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if(messages.isEmpty()) return
        val address=messages.first().originatingAddress ?: return
        val body=messages.joinToString("") { it.messageBody.orEmpty() }
        val values=ContentValues().apply { put(Telephony.Sms.ADDRESS,address); put(Telephony.Sms.BODY,body); put(Telephony.Sms.DATE,System.currentTimeMillis()); put(Telephony.Sms.READ,0); put(Telephony.Sms.TYPE,Telephony.Sms.MESSAGE_TYPE_INBOX) }
        context.contentResolver.insert(Telephony.Sms.Inbox.CONTENT_URI,values)
    }
}
class MmsReceiver : BroadcastReceiver() { override fun onReceive(context: Context, intent: Intent) { /* MMS delivery is platform/provider-managed; SMS remains fully supported. */ } }
