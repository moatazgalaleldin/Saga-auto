package dev.caraalink.wireless

import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import dev.caraalink.connection.ConnectionStateHolder
import dev.caraalink.diagnostics.DiagnosticLogger
import dev.caraalink.service.UsbLinkForegroundService
import dev.caraalink.settings.AppSettings
import dev.caraalink.ui.NEARBY_PERMISSION
import dev.caraalink.ui.shouldAutoConnect

/**
 * The car's Bluetooth connecting means the driver is in the car, so look for its screen without opening the app.
 * Android lets an app start a foreground service from the background when it gets this broadcast.
 */
class CarBluetoothReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != BluetoothDevice.ACTION_ACL_CONNECTED) return
        val chosen = AppSettings.autoStartDevice(context) ?: return
        @Suppress("DEPRECATION")
        val device = intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE) ?: return
        if (!device.address.equals(chosen.address, ignoreCase = true)) return
        val logger = DiagnosticLogger(context, "wireless")
        val canScan = context.checkSelfPermission(NEARBY_PERMISSION) == PackageManager.PERMISSION_GRANTED
        if (!canScan || !shouldAutoConnect(ConnectionStateHolder.snapshot, AppSettings.wirelessCar(context) != null)) {
            logger.log("car Bluetooth connected -- not starting (canScan=$canScan)")
            return
        }
        logger.log("car Bluetooth connected -- looking for the screen")
        val start = Intent(context, UsbLinkForegroundService::class.java)
            .setAction(UsbLinkForegroundService.ACTION_START_WIRELESS)
            .putExtra(UsbLinkForegroundService.EXTRA_PATIENT, true)
        runCatching { context.startForegroundService(start) }.onFailure { logger.log("start from Bluetooth refused: $it") }
    }
}
