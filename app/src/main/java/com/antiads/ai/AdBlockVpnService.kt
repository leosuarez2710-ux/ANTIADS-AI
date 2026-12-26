
package com.antiads.ai

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import java.io.IOException

class AdBlockVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        createNotification()
        startForeground(1001, notification())

        if (vpnInterface == null) {
            try {
                vpnInterface = Builder()
                    .setSession("ANTIADS AI")
                    .addAddress("10.10.10.2", 32)
                    .addRoute("0.0.0.0", 0)
                    .addDnsServer("1.1.1.1")
                    .setMtu(1500)
                    .establish()
            } catch (e: Exception) {
                stopSelf()
            }
        }

        return START_STICKY
    }

    private fun createNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "antiads_vpn",
                "ANTIADS AI",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    private fun notification(): Notification {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, "antiads_vpn")
                .setContentTitle("ANTIADS AI")
                .setContentText("Protección en funcionamiento")
                .setSmallIcon(android.R.drawable.ic_secure)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("ANTIADS AI")
                .setContentText("Protección en funcionamiento")
                .setSmallIcon(android.R.drawable.ic_secure)
                .build()
        }
    }

    override fun onDestroy() {
        try {
            vpnInterface?.close()
        } catch (_: IOException) {
        }
        vpnInterface = null
        super.onDestroy()
    }
}
