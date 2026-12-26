
package com.antiads.ai

import java.util.concurrent.atomic.AtomicLong

object AdBlockStats {

    private val blocked = AtomicLong(0)

    fun recordBlocked() {
        blocked.incrementAndGet()
    }

    fun getBlockedCount(): Long {
        return blocked.get()
    }

    fun reset() {
        blocked.set(0)
    }
}
