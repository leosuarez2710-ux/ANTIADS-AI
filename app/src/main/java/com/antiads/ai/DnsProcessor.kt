
package com.antiads.ai

import android.net.VpnService
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

object DnsProcessor {

    fun process(
        query: ByteArray,
        vpnService: VpnService
    ): ByteArray? {

        val parsed = DnsPacket.readQuery(query)
            ?: return null

        if (AdBlocker.shouldBlock(parsed.domain)) {
            AdBlockStats.recordBlocked()
            return DnsPacket.blockedResponse(parsed)
        }

        return forwardQuery(query, vpnService)
    }

    private fun forwardQuery(
        query: ByteArray,
        vpnService: VpnService
    ): ByteArray? {

        return try {
            DatagramSocket().use { socket ->

                if (!vpnService.protect(socket)) {
                    return null
                }

                socket.soTimeout = 3000

                val server = InetAddress.getByName("1.1.1.1")

                val request = DatagramPacket(
                    query,
                    query.size,
                    server,
                    53
                )

                socket.send(request)

                val buffer = ByteArray(4096)

                val response = DatagramPacket(
                    buffer,
                    buffer.size
                )

                socket.receive(response)

                buffer.copyOf(response.length)
            }

        } catch (_: Exception) {
            null
        }
    }
}
