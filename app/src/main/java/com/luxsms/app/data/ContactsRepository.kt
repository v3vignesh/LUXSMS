package com.luxsms.app.data

import android.content.Context
import android.provider.ContactsContract

data class DeviceContact(val name: String, val phone: String)
class ContactsRepository(private val context: Context) {
    fun all(): List<DeviceContact> {
        val map=linkedMapOf<String,DeviceContact>()
        val uri=ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        context.contentResolver.query(uri,arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,ContactsContract.CommonDataKinds.Phone.NUMBER),null,null,"${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} COLLATE NOCASE ASC")?.use { c ->
            while(c.moveToNext()) { val name=c.getString(0).orEmpty(); val phone=c.getString(1).orEmpty(); val key=phone.filter { it.isDigit() }; if(key.isNotBlank()) map.putIfAbsent(key,DeviceContact(name,phone)) }
        }; return map.values.toList()
    }
}
