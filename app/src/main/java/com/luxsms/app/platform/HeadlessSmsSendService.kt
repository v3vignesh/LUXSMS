package com.luxsms.app.platform

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.telephony.SmsManager

class HeadlessSmsSendService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val address=intent?.data?.schemeSpecificPart
        val body=intent?.getStringExtra(Intent.EXTRA_TEXT)
        if(!address.isNullOrBlank() && !body.isNullOrBlank()) {
            try { @Suppress("DEPRECATION") SmsManager.getDefault().sendTextMessage(address,null,body,null,null) } catch (_: Exception) { }
        }
        stopSelf(startId); return START_NOT_STICKY
    }
}
