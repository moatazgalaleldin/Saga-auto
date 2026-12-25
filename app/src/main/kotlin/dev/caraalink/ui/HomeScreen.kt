package dev.caraalink.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import dev.caraalink.R
import dev.caraalink.aa.AndroidAutoServer
import dev.caraalink.connection.CarLink
import dev.caraalink.connection.ConnectionSnapshot
import dev.caraalink.connection.ConnectionStateHolder
import dev.caraalink.connection.WirelessPhase
import dev.caraalink.diagnostics.DiagnosticLogger
import dev.caraalink.service.UsbLinkForegroundService
import dev.caraalink.settings.AppSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val SERVER_POLL_MS = 2_000L

/** True while the screen is resumed: polls the head unit server every 2 s. */
@Composable
fun rememberServerRunning(): Boolean {
    var running by remember { mutableStateOf(false) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                running = withContext(Dispatchers.IO) { AndroidAutoServer.isRunning() }
                delay(SERVER_POLL_MS)
            }
        }
    }
    return running
}

@Composable
private fun rememberConnection(): ConnectionSnapshot {
    var snapshot by remember { mutableStateOf(ConnectionStateHolder.snapshot) }
    DisposableEffect(Unit) {
        val main = Handler(Looper.getMainLooper())
        val listener: (ConnectionSnapshot) -> Unit = { s -> main.post { snapshot = s } }
        ConnectionStateHolder.addListener(listener)
        onDispose { ConnectionStateHolder.removeListener(listener) }
    }
    return snapshot
}

/** Starts the wireless search: the remembered car, or [address] when the driver picked one. */
fun startWireless(context: Context, address: String? = null, name: String? = null) {
    val intent = Intent(context, UsbLinkForegroundService::class.java).setAction(UsbLinkForegroundService.ACTION_START_WIRELESS)
    if (address != null) intent.putExtra(UsbLinkForegroundService.EXTRA_CAR_ADDRESS, address).putExtra(UsbLinkForegroundService.EXTRA_CAR_NAME, name)
    context.startForegroundService(intent)
}

private fun retryWireless(context: Context, connection: ConnectionSnapshot) {
    val car = carToRetry(connection, AppSettings.wirelessCar(context))
    startWireless(context, car?.address, car?.name)
}

private fun stopLink(context: Context) {
    context.startService(Intent(context, UsbLinkForegroundService::class.java).setAction(UsbLinkForegroundService.ACTION_STOP))
}

@Composable
fun HomeScreen(onOpenSettings: () -> Unit, onOpenNearby: () -> Unit) {
    val context = LocalContext.current
    val serverRunning = rememberServerRunning()
    val connection = rememberConnection()
    val carConnected = connection.phase.isCarConnected()
    val state = homeState(serverRunning, carConnected, connection.wireless, connection.aaNotResponding)
    val searchName = carToRetry(connection, AppSettings.wirelessCar(context))?.name
    val cable = connection.link == CarLink.CABLE

    val car = painterResource(R.drawable.ic_car)
    val warning = rememberVectorPainter(Icons.Rounded.Warning)
    val tone = when (state) {
        HomeState.READY -> Tone.NEUTRAL
        HomeState.SEARCHING, HomeState.CONNECTING -> Tone.BUSY
        HomeState.CONNECTED -> Tone.GOOD
        else -> Tone.ALERT
    }
    val icon = when (state) {
        HomeState.READY -> painterResource(R.drawable.ic_usb)
        HomeState.NEEDS_TAP -> painterResource(R.drawable.ic_touch_app)
        HomeState.NOT_RESPONDING, HomeState.NOT_FOUND, HomeState.WIFI_OFF -> warning
        HomeState.CONNECTED -> painterResource(if (cable) R.drawable.ic_usb else R.drawable.ic_wifi)
        else -> car
    }
    val title = when (state) {
        HomeState.READY -> stringResource(R.string.home_ready_title)
        HomeState.NEEDS_TAP -> stringResource(R.string.home_needs_tap_title)
        HomeState.NOT_RESPONDING -> stringResource(R.string.car_not_responding_title)
        HomeState.CONNECTED -> connection.carName ?: stringResource(R.string.home_connected_title)
        HomeState.SEARCHING -> stringResource(R.string.nearby_looking)
        HomeState.CONNECTING -> stringResource(R.string.home_connecting_title)
        HomeState.NOT_FOUND -> if (connection.wireless == WirelessPhase.FAILED) {
            stringResource(R.string.home_failed_title, searchName ?: "")
        } else {
            stringResource(R.string.home_not_found_title)
        }
        HomeState.WIFI_OFF -> stringResource(R.string.home_wifi_off_title)
    }
    val body = stringResource(
        when (state) {
            HomeState.READY -> R.string.home_ready_body
            HomeState.NEEDS_TAP -> R.string.home_needs_tap_body
            HomeState.NOT_RESPONDING -> R.string.home_not_responding_body
            HomeState.CONNECTED -> if (cable) R.string.home_connected_body else R.string.home_connected_wireless_body
            HomeState.SEARCHING -> R.string.home_searching_body
            HomeState.CONNECTING -> R.string.home_connecting_body
            HomeState.NOT_FOUND -> R.string.home_not_found_body
            HomeState.WIFI_OFF -> R.string.home_wifi_off_body
        },
    )

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                FilledTonalIconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.settings))
                }
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Spacer(Modifier.height(8.dp))
                StatusPanel(tone, icon, title, body)
                if (state == HomeState.NEEDS_TAP) MenuHint(stringResource(R.string.menu_start_server))
                if (state == HomeState.NOT_RESPONDING) MenuHint(stringResource(R.string.menu_stop_server), stringResource(R.string.menu_start_server))
                if (state == HomeState.NOT_FOUND) {
                    connection.suggestion?.let { found ->
                        Group({ shape ->
                            GroupRow(shape, car, stringResource(R.string.home_found_nearby, found.name), highlight = true) {
                                startWireless(context, found.address, found.name)
                            }
                        })
                    }
                }
                Group(
                    { shape ->
                        GroupRow(
                            shape, painterResource(R.drawable.ic_server), stringResource(R.string.row_server),
                            stringResource(if (serverRunning) R.string.state_running else R.string.state_off),
                        )
                    },
                    { shape ->
                        GroupRow(
                            shape, painterResource(if (connection.link == CarLink.WIRELESS) R.drawable.ic_wifi else R.drawable.ic_usb),
                            stringResource(R.string.row_car),
                            stringResource(
                                when {
                                    !carConnected -> R.string.state_not_connected
                                    cable -> R.string.state_cable
                                    else -> R.string.state_wireless
                                },
                            ),
                        )
                    },
                    { shape -> BatteryRow(shape, onCable = carConnected && cable) },
                )
                Spacer(Modifier.height(8.dp))
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 8.dp)) {
                HomeActions(state, connection, onOpenNearby)
                SendLogsLink()
            }
        }
    }
}

/** The main and secondary actions; each state offers its own next step. The cable needs no button. */
@Composable
private fun HomeActions(state: HomeState, connection: ConnectionSnapshot, onOpenNearby: () -> Unit) {
    val context = LocalContext.current
    when (state) {
        HomeState.READY -> MainButton(stringResource(R.string.home_connect_wireless), onOpenNearby, tonal = true, icon = painterResource(R.drawable.ic_wifi))
        HomeState.SEARCHING, HomeState.CONNECTING -> {
            MainButton(stringResource(R.string.home_stop), { stopLink(context) }, tonal = true)
            QuietButton(stringResource(R.string.home_use_another_car), onOpenNearby)
        }
        HomeState.CONNECTED -> if (connection.link == CarLink.WIRELESS) MainButton(stringResource(R.string.home_disconnect), { stopLink(context) }, tonal = true)
        HomeState.NEEDS_TAP, HomeState.NOT_RESPONDING -> MainButton(stringResource(R.string.open_aa), { AndroidAutoServer.openSettings(context) })
        HomeState.NOT_FOUND -> {
            MainButton(stringResource(R.string.home_try_again), { retryWireless(context, connection) })
            QuietButton(stringResource(R.string.home_choose_car), onOpenNearby)
        }
        HomeState.WIFI_OFF -> {
            MainButton(stringResource(R.string.home_wifi_settings), { context.startActivity(Intent(Settings.Panel.ACTION_WIFI)) })
            QuietButton(stringResource(R.string.home_try_again), { retryWireless(context, connection) })
        }
    }
}

/** Zips the logs and opens the share sheet, so a tester far away can send them over any chat app. */
@Composable
fun SendLogsLink() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    QuietButton(stringResource(R.string.home_send_logs), {
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { DiagnosticLogger(context, "app").shareAllLogsIntent() } }
                .onSuccess { context.startActivity(Intent.createChooser(it, null)) }
                .onFailure { Toast.makeText(context, it.toString(), Toast.LENGTH_LONG).show() }
        }
    }, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Battery level and whether the phone is really charging, so a weak car USB port is easy to spot. */
private data class Battery(val percent: Int, val charging: Boolean, val plugged: Boolean)

private fun Intent.toBattery(): Battery? {
    val level = getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    if (level < 0 || scale <= 0) return null
    val status = getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    return Battery(level * 100 / scale, charging, getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0)
}

@Composable
private fun rememberBattery(): Battery? {
    val context = LocalContext.current
    var battery by remember { mutableStateOf<Battery?>(null) }
    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                intent?.toBattery()?.let { battery = it }
            }
        }
        // Sticky: registering returns the current state straight away.
        ContextCompat.registerReceiver(
            context, receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED,
        )?.toBattery()?.let { battery = it }
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    return battery
}

@Composable
private fun BatteryRow(shape: androidx.compose.ui.graphics.Shape, onCable: Boolean) {
    val battery = rememberBattery()
    val supporting = battery?.let {
        val state = stringResource(
            when {
                it.charging -> R.string.battery_charging
                onCable -> R.string.battery_not_charging_car
                else -> R.string.battery_not_charging
            },
        )
        stringResource(R.string.battery_state, it.percent, state)
    }
    GroupRow(shape, painterResource(R.drawable.ic_battery), stringResource(R.string.row_battery), supporting)
}
