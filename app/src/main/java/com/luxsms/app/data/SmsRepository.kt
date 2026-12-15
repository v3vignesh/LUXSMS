package com.luxsms.app.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.Telephony
import android.telephony.SmsManager

 data class SmsThread(val address: String, val name: String, val snippet: String, val date: Long, val unread: Int)
 data class SmsMessage(val id: Long, val address: String, val body: String, val date: Long, val type: Int)

class SmsRepository(private val context: Context) {
    fun threads(): List<SmsThread> {
        val result = mutableListOf<SmsThread>()
        val uri = Telephony.Sms.CONTENT_URI
        val projection = arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE, Telephony.Sms.READ)
        val latest = linkedMapOf<String, SmsThread>()
        context.contentResolver.query(uri, projection, null, null, "date DESC")?.use { c ->
            val ai=c.getColumnIndexOrThrow(Telephony.Sms.ADDRESS); val bi=c.getColumnIndexOrThrow(Telephony.Sms.BODY); val di=c.getColumnIndexOrThrow(Telephony.Sms.DATE); val ri=c.getColumnIndexOrThrow(Telephony.Sms.READ)
            while(c.moveToNext()) { val address=c.getString(ai) ?: continue; if (!latest.containsKey(address)) latest[address]=SmsThread(address,address,c.getString(bi).orEmpty(),c.getLong(di),if(c.getInt(ri)==0)1 else 0) }
        }
        result.addAll(latest.values); return result
    }
    fun messages(address: String): List<SmsMessage> {
        val out= mutableListOf<SmsMessage>(); val uri=Telephony.Sms.CONTENT_URI
        context.contentResolver.query(uri,arrayOf("_id",Telephony.Sms.ADDRESS,Telephony.Sms.BODY,Telephony.Sms.DATE,Telephony.Sms.TYPE),"address = ?",arrayOf(address),"date ASC")?.use { c ->
            while(c.moveToNext()) out += SmsMessage(c.getLong(0),c.getString(1).orEmpty(),c.getString(2).orEmpty(),c.getLong(3),c.getInt(4))
        }; return out
    }
    fun send(address: String, body: String) {
        require(address.isNotBlank() && body.isNotBlank()) { "Enter a recipient and message." }
        val manager = if (android.os.Build.VERSION.SDK_INT >= 31) context.getSystemService(SmsManager::class.java) else @Suppress("DEPRECATION") SmsManager.getDefault()
        val parts=manager.divideMessage(body)
        if(parts.size>1) manager.sendMultipartTextMessage(address,null,parts,null,null) else manager.sendTextMessage(address,null,body,null,null)
        val values=ContentValues().apply { put(Telephony.Sms.ADDRESS,address); put(Telephony.Sms.BODY,body); put(Telephony.Sms.DATE,System.currentTimeMillis()); put(Telephony.Sms.TYPE,Telephony.Sms.MESSAGE_TYPE_SENT); put(Telephony.Sms.READ,1) }
        context.contentResolver.insert(Telephony.Sms.Sent.CONTENT_URI,values)
    }
    fun deleteThread(address: String) { context.contentResolver.delete(Telephony.Sms.CONTENT_URI,"address = ?",arrayOf(address)) }
}
