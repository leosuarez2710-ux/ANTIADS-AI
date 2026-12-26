
package com.antiads.ai

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import kotlin.concurrent.thread

class AdBlockVpnService : VpnService() {

    companion object {
        const val ACTION_START = "com.antiads.ai.START"
        const val ACTION_STOP = "com.antiads.ai.STOP"
    }

    @Volatile
    private var running = false

    private var vpnInterface: ParcelFileDescriptor? = null
    private var worker: Thread? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        if (intent?.action == ACTION_STOP) {
            stopProtection()
            stopSelf()
            return START_NOT_STICKY
        }

        if (vpnInterface != null) {
            return START_NOT_STICKY
        }

        createNotificationChannel()
        startForeground(1001, notification())

        try {
            vpnInterface = Builder()
                .setSession("ANTIADS AI")
                .addAddress("10.10.10.2", 32)
                .addDnsServer("10.10.10.1")
                .addRoute("10.10.10.1", 32)
                .setMtu(1500)
                .establish()

            if (vpnInterface == null) {
                stopSelf()
                return START_NOT_STICKY
            }

            running = true
            startPacketLoop()

        } catch (_: Exception) {
            stopProtection()
            stopSelf()
            return START_NOT_STICKY
        }

        return START_NOT_STICKY
    }

    private fun startPacketLoop() {
        val descriptor = vpnInterface ?: return

        worker = thread(
            name = "ANTIADS-DNS",
            start = true
        ) {
            try {
                FileInputStream(descriptor.fileDescriptor).use { input ->
                    FileOutputStream(descriptor.fileDescriptor).use { output ->

                        val buffer = ByteArray(32767)

                        while (running) {
                            val length = input.read(buffer)

                            if (length <= 0) continue

                            val packet = buffer.copyOf(length)
                            val response = processPacket(packet)

                            if (response != null && running) {
                                output.write(response)
                            }
                        }
                    }
                }
            } catch (_: IOException) {
                // La VPN se cerró o dejó de estar disponible.
            } catch (_: Exception) {
                // Evita que un paquete incorrecto cierre la aplicación.
            }
        }
    }

    private fun processPacket(packet: ByteArray): ByteArray? {
        if (packet.size < 28) return null

        val version = (packet[0].toInt() ushr 4) and 0x0F
        if (version != 4) return null

        val headerLength = (packet[0].toInt() and 0x0F) * 4
        if (headerLength < 20 || packet.size < headerLength + 8) {
            return null
        }

        val totalLength =
            ((packet[2].toInt() and 0xFF) shl 8) or
            (packet[3].toInt() and 0xFF)

        if (totalLength > packet.size ||
            totalLength < headerLength + 8
        ) return null

        if ((packet[9].toInt() and 0xFF) != 17) return null

        val fragment =
            ((packet[6].toInt() and 0xFF) shl 8) or
            (packet[7].toInt() and 0xFF)

        if ((fragment and 0x1FFF) != 0) return null

        val udpOffset = headerLength

        val sourcePort = readShort(packet, udpOffset)
        val destinationPort = readShort(packet, udpOffset + 2)
        val udpLength = readShort(packet, udpOffset + 4)

        if (destinationPort != 53) return null
        if (udpLength < 8 || udpOffset + udpLength > totalLength) {
            return null
        }

        val dnsStart = udpOffset + 8
        val dnsLength = udpLength - 8

        if (dnsLength < 17) return null

        val dnsQuery = packet.copyOfRange(
            dnsStart,
            dnsStart + dnsLength
        )

        val dnsResponse = DnsProcessor.process(
            dnsQuery,
            this
        ) ?: return null

        // Evita respuestas UDP mayores que el MTU disponible.
        if (dnsResponse.size > 1400) return null

        val sourceIp = packet.copyOfRange(12, 16)
        val destinationIp = packet.copyOfRange(16, 20)

        return buildUdpPacket(
            sourceIp = destinationIp,
            destinationIp = sourceIp,
            sourcePort = destinationPort,
            destinationPort = sourcePort,
            payload = dnsResponse
        )
    }

    private fun buildUdpPacket(
        sourceIp: ByteArray,
        destinationIp: ByteArray,
        sourcePort: Int,
        destinationPort: Int,
        payload: ByteArray
    ): ByteArray {

        val udpLength = 8 + payload.size
        val totalLength = 20 + udpLength

        val packet = ByteArray(totalLength)

        packet[0] = 0x45
        packet[1] = 0
        writeShort(packet, 2, totalLength)
        writeShort(packet, 4, 0)
        writeShort(packet, 6, 0x4000)
        packet[8] = 64
        packet[9] = 17
        writeShort(packet, 10, 0)

        System.arraycopy(sourceIp, 0, packet, 12, 4)
        System.arraycopy(destinationIp, 0, packet, 16, 4)

        writeShort(packet, 20, sourcePort)
        writeShort(packet, 22, destinationPort)
        writeShort(packet, 24, udpLength)
        writeShort(packet, 26, 0)

        System.arraycopy(payload, 0, packet, 28, payload.size)

        writeShort(packet, 10, calculateIpChecksum(packet, 20))

        return packet
    }

    private fun calculateIpChecksum(
        data: ByteArray,
        length: Int
    ): Int {

        var sum = 0L

        var i = 0
        while (i < length) {
            sum +=
                ((data[i].toInt() and 0xFF) shl 8) or
                (data[i + 1].toInt() and 0xFF)

            i += 2
        }

        while ((sum ushr 16) != 0L) {
            sum = (sum and 0xFFFF) + (sum ushr 16)
        }

        return sum.inv().toInt() and 0xFFFF
    }

    private fun readShort(data: ByteArray, offset: Int): Int {
        return ((data[offset].toInt() and 0xFF) shl 8) or
            (data[offset + 1].toInt() and 0xFF)
    }

    private fun writeShort(
        data: ByteArray,
        offset: Int,
        value: Int
    ) {
        data[offset] = (value ushr 8).toByte()
        data[offset + 1] = value.toByte()
    }

    private fun createNotificationChannel() {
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
                .setContentText("Protección DNS en funcionamiento")
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("ANTIADS AI")
                .setContentText("Protección DNS en funcionamiento")
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .build()
        }
    }

    private fun stopProtection() {
        running = false

        try {
            vpnInterface?.close()
        } catch (_: IOException) {
        }

        vpnInterface = null
        worker = null

        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    override fun onDestroy() {
        stopProtection()
        super.onDestroy()
    }
}
