
package com.antiads.ai

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale

object DnsPacket {

    data class Query(
        val id: Int,
        val domain: String,
        val queryType: Int,
        val question: ByteArray
    )

    fun readQuery(data: ByteArray): Query? {
        return try {
            if (data.size < 17 || data.size > 4096) return null

            val buffer = ByteBuffer.wrap(data)
                .order(ByteOrder.BIG_ENDIAN)

            val id = buffer.short.toInt() and 0xFFFF
            val flags = buffer.short.toInt() and 0xFFFF
            val questions = buffer.short.toInt() and 0xFFFF

            if ((flags and 0x8000) != 0) return null
            if ((flags and 0x7800) != 0) return null
            if (questions != 1) return null

            buffer.position(12)

            val labels = mutableListOf<String>()
            var totalLength = 0

            while (buffer.hasRemaining()) {
                val length = buffer.get().toInt() and 0xFF

                if (length == 0) break

                if (length > 63) return null
                if (length > buffer.remaining()) return null

                totalLength += length + 1
                if (totalLength > 253) return null

                val label = ByteArray(length)
                buffer.get(label)

                labels.add(
                    String(label, Charsets.US_ASCII)
                )
            }

            if (labels.isEmpty()) return null
            if (buffer.remaining() < 4) return null

            val queryType = buffer.short.toInt() and 0xFFFF
            val queryClass = buffer.short.toInt() and 0xFFFF

            if (queryClass != 1) return null

            val questionEnd = buffer.position()

            val question = data.copyOfRange(
                12,
                questionEnd
            )

            val domain = labels.joinToString(".")
                .lowercase(Locale.ROOT)

            Query(
                id = id,
                domain = domain,
                queryType = queryType,
                question = question
            )

        } catch (_: Exception) {
            null
        }
    }

    fun blockedResponse(query: Query): ByteArray {

        val response = ByteBuffer.allocate(
            12 + query.question.size
        ).order(ByteOrder.BIG_ENDIAN)

        response.putShort(query.id.toShort())

        // Respuesta DNS: éxito, sin registros.
        response.putShort(0x8180.toShort())

        response.putShort(1)
        response.putShort(0)
        response.putShort(0)
        response.putShort(0)

        response.put(query.question)

        return response.array()
    }
}
