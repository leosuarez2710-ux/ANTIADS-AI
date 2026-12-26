
package com.antiads.ai

import java.nio.ByteBuffer
import java.nio.ByteOrder

object DnsPacket {

    data class Query(
        val id: Int,
        val domain: String,
        val queryType: Int,
        val question: ByteArray
    )

    fun readQuery(data: ByteArray): Query? {
        return try {
            if (data.size < 17) return null

            val buffer = ByteBuffer.wrap(data)
                .order(ByteOrder.BIG_ENDIAN)

            val id = buffer.short.toInt() and 0xFFFF
            val flags = buffer.short.toInt() and 0xFFFF
            val questions = buffer.short.toInt() and 0xFFFF

            if ((flags and 0x8000) != 0) return null
            if (questions != 1) return null

            buffer.position(12)

            val labels = mutableListOf<String>()

            while (buffer.hasRemaining()) {
                val length = buffer.get().toInt() and 0xFF

                if (length == 0) break
                if (length > 63 || length > buffer.remaining()) return null

                val label = ByteArray(length)
                buffer.get(label)
                labels.add(String(label, Charsets.US_ASCII))
            }

            if (labels.isEmpty() || buffer.remaining() < 4) return null

            val queryType = buffer.short.toInt() and 0xFFFF
            val queryClass = buffer.short.toInt() and 0xFFFF

            if (queryClass != 1) return null

            val questionEnd = buffer.position()
            val question = data.copyOfRange(12, questionEnd)

            Query(
                id = id,
                domain = labels.joinToString(".").lowercase(),
                queryType = queryType,
                question = question
            )
        } catch (_: Exception) {
            null
        }
    }

    fun blockedResponse(query: Query): ByteArray {
        val response = ByteBuffer.allocate(12 + query.question.size)
            .order(ByteOrder.BIG_ENDIAN)

        response.putShort(query.id.toShort())
        response.putShort(0x8183.toShort())
        response.putShort(1)
        response.putShort(0)
        response.putShort(0)
        response.putShort(0)
        response.put(query.question)

        return response.array()
    }
}
