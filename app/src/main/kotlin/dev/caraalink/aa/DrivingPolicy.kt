package dev.caraalink.aa

/**
 * Decides when Android Auto must be told the car is moving, from GPS speed alone: these head units never report the gear.
 * Moving locks at once; unlocking waits for [STOPPED_MS] of standstill, so a crawl in traffic doesn't flicker.
 * Without location access it stays locked, because "unknown" must not mean "parked".
 */
class DrivingPolicy(private var locationAllowed: Boolean) {

    var restricted: Boolean = !locationAllowed
        private set
    private var stoppedSince: Long? = null

    /** Gaining access doesn't unlock by itself; only a measured standstill does. */
    fun onAccess(allowed: Boolean) {
        locationAllowed = allowed
        if (!allowed) {
            restricted = true
            stoppedSince = null
        }
    }

    fun onSpeed(metersPerSecond: Float, nowMs: Long) {
        if (!locationAllowed) return
        if (metersPerSecond >= MOVING_MPS) {
            restricted = true
            stoppedSince = null
            return
        }
        if (metersPerSecond > STOPPED_MPS) {
            stoppedSince = null
            return
        }
        val since = stoppedSince ?: nowMs.also { stoppedSince = it }
        if (nowMs - since >= STOPPED_MS) restricted = false
    }

    companion object {
        const val MOVING_MPS = 2.0f // about 7 km/h
        const val STOPPED_MPS = 0.8f
        const val STOPPED_MS = 5_000L

        /** DrivingStatus flags: 1 no video, 2 no keyboard, 8 no setup, 16 short messages. Voice (4) stays allowed. */
        const val STATUS_PARKED = 0
        const val STATUS_MOVING = 1 or 2 or 8 or 16
    }
}
