package dev.caraalink.aa

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import dev.caraalink.diagnostics.DiagnosticLogger
import dev.caraalink.service.UsbLinkForegroundService
import dev.caraalink.settings.AppSettings

/** Feeds GPS speed to [DrivingPolicy]. [onChange] runs on this class's own thread: first with the starting state, then on each change. */
class DrivingGuard(
    private val context: Context,
    private val logger: DiagnosticLogger,
    private val onChange: (restricted: Boolean) -> Unit,
) {
    private val thread = HandlerThread("driving-guard").apply { start() }
    private val handler = Handler(thread.looper)
    private val locations = context.getSystemService(LocationManager::class.java)
    private val policy = DrivingPolicy(allowed())
    private var listening = false
    private var sent: Boolean? = null

    // Android 10 still calls the older methods, and a lambda would leave them out.
    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            if (!location.hasSpeed()) return
            policy.onSpeed(location.speed, SystemClock.elapsedRealtime())
            publish()
        }
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    }

    // Opening the app mid-session can give the service location access, so keep looking.
    private val tick = object : Runnable {
        override fun run() {
            val allowed = allowed()
            policy.onAccess(allowed)
            if (allowed && !listening) listen()
            if (!allowed && listening) unlisten()
            publish()
            handler.postDelayed(this, CHECK_MS)
        }
    }

    fun start() {
        handler.post(tick)
    }

    fun stop() {
        handler.removeCallbacksAndMessages(null)
        handler.post { unlisten() }
        thread.quitSafely()
    }

    private fun allowed(): Boolean = UsbLinkForegroundService.locationAllowed &&
        context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
        locations.isProviderEnabled(LocationManager.GPS_PROVIDER)

    private fun listen() {
        try {
            locations.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1_000L, 0f, listener, thread.looper)
            listening = true
        } catch (e: SecurityException) {
            logger.log("driving: location refused: ${e.message}")
            policy.onAccess(false)
        }
    }

    private fun unlisten() {
        if (!listening) return
        listening = false
        runCatching { locations.removeUpdates(listener) }
    }

    private fun publish() {
        // The owner's own choice in Settings; read every tick so switching it applies within seconds.
        val restricted = policy.restricted && !AppSettings.allowTypingWhileMoving(context)
        if (restricted == sent) return
        sent = restricted
        logger.log("driving: ${if (restricted) "moving or unknown -- typing locked" else "parked"}")
        onChange(restricted)
    }

    private companion object {
        const val CHECK_MS = 2_000L
    }
}
