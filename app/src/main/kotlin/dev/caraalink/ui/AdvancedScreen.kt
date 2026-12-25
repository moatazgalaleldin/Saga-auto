package dev.caraalink.ui

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.Check
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.preference.PreferenceManager
import dev.caraalink.R
import dev.caraalink.aa.AaReconnectBus
import dev.caraalink.diagnostics.DeveloperToolsActivity
import dev.caraalink.settings.AppSettings
import dev.caraalink.settings.CarProfiles

/**
 * Advanced settings, in the same style as the rest of the app. Every key and default here matches
 * [AppSettings], which is what the connection code reads.
 */
@Composable
fun AdvancedScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var moreVideo by remember { mutableStateOf(false) }
    var troubleshooting by remember { mutableStateOf(false) }

    PageScaffold(stringResource(R.string.adv_title), onBack) {
        // Video: the part people come here for, so it comes first and says what it controls.
        SectionHeader(stringResource(R.string.adv_video), stringResource(R.string.adv_video_body))
        CarScreenCard()

        SectionHeader(stringResource(R.string.adv_smoothness), stringResource(R.string.adv_smoothness_body))
        val fps = stringPref("video_frame_rate", "30")
        OptionList(
            selected = if (fps.value == "60") "60" else "30",
            options = listOf(
                Option("30", stringResource(R.string.adv_fps30), stringResource(R.string.adv_fps30_body)),
                Option("60", stringResource(R.string.adv_fps60), stringResource(R.string.adv_fps60_body)),
            ),
            onSelect = fps::set,
        )

        SectionHeader(stringResource(R.string.adv_size), stringResource(R.string.adv_size_body))
        val downscale = boolPref("video_downscale_720p", true)
        OptionList(
            selected = if (downscale.value) "720" else "1080",
            options = listOf(
                Option("720", stringResource(R.string.adv_size720), stringResource(R.string.adv_size720_body)),
                Option("1080", stringResource(R.string.adv_size1080), stringResource(R.string.adv_size1080_body)),
            ),
            onSelect = { downscale.set(it == "720") },
        )

        SectionHeader(stringResource(R.string.adv_fill))
        val fill = stringPref("aa_fill_mode", "fit")
        OptionList(
            selected = fill.value,
            options = listOf(
                Option("fit", stringResource(R.string.adv_fill_fit), stringResource(R.string.adv_fill_fit_body)),
                Option("fill", stringResource(R.string.adv_fill_fill), stringResource(R.string.adv_fill_fill_body)),
            ),
            onSelect = fill::set,
        )

        ExpandRow(stringResource(R.string.adv_more_video), moreVideo) { moreVideo = !moreVideo }
        if (moreVideo) MoreVideoOptions()

        // Sound
        SectionHeader(stringResource(R.string.adv_sound), stringResource(R.string.adv_sound_body))
        val route = stringPref("aa_audio_route", "phone_direct")
        OptionList(
            selected = route.value,
            options = listOf(
                Option("phone_direct", stringResource(R.string.adv_route_phone), stringResource(R.string.adv_route_phone_body)),
                Option("bt_preferred", stringResource(R.string.adv_route_bt), stringResource(R.string.adv_route_bt_body)),
                Option("device_only", stringResource(R.string.adv_route_device), stringResource(R.string.adv_route_device_body)),
            ),
            onSelect = route::set,
        )
        val stereo = boolPref("audio_stereo", true)
        val rate = stringPref("audio_sample_rate", "48000")
        Group(
            { shape -> SwitchRow(shape, stringResource(R.string.adv_stereo), null, stereo.value) { stereo.set(it) } },
            { shape ->
                GroupRow(
                    shape, null, stringResource(R.string.adv_sample_rate),
                    stringResource(if (rate.value == "44100") R.string.adv_rate_441 else R.string.adv_rate_48),
                    onClick = { rate.set(if (rate.value == "44100") "48000" else "44100") },
                )
            },
        )

        // Connection
        SectionHeader(stringResource(R.string.adv_connection))
        val reconnect = boolPref("auto_reconnect_usb", true)
        Group({ shape ->
            SwitchRow(shape, stringResource(R.string.adv_reconnect), stringResource(R.string.adv_reconnect_body), reconnect.value) {
                reconnect.set(it)
            }
        })

        ExpandRow(stringResource(R.string.adv_troubleshooting), troubleshooting) { troubleshooting = !troubleshooting }
        if (troubleshooting) {
            TroubleshootingOptions { context.startActivity(Intent(context, DeveloperToolsActivity::class.java)) }
        }
    }
}

/** What the car screen asked for on its last connection, so the choices above have context. */
@Composable
private fun CarScreenCard() {
    val context = LocalContext.current
    val screen = remember { AppSettings.lastCarScreen(context) }
    val body = if (screen == null) {
        stringResource(R.string.adv_car_unknown)
    } else {
        val (w, h, fps) = screen
        if (fps > 0) stringResource(R.string.adv_car_known_fps, w, h, fps) else stringResource(R.string.adv_car_known, w, h)
    }
    Group({ shape ->
        GroupRow(shape, painterResource(R.drawable.ic_car), stringResource(R.string.adv_car_title), body)
    })
}

@Composable
private fun MoreVideoOptions() {
    val shapeMode = stringPref("car_orientation", "auto")
    SectionHeader(stringResource(R.string.adv_shape))
    OptionList(
        selected = shapeMode.value,
        options = listOf(
            Option("auto", stringResource(R.string.adv_shape_auto)),
            Option("landscape", stringResource(R.string.adv_shape_wide)),
            Option("portrait", stringResource(R.string.adv_shape_tall)),
        ),
        onSelect = shapeMode::set,
    )

    val resMode = stringPref("video_resolution_mode", "auto")
    SectionHeader(stringResource(R.string.adv_resolution), stringResource(R.string.adv_resolution_body))
    OptionList(
        selected = resMode.value,
        options = listOf(
            Option("auto", stringResource(R.string.adv_res_auto)),
            Option("custom", stringResource(R.string.adv_res_custom)),
        ),
        onSelect = resMode::set,
    )
    if (resMode.value == "custom") {
        val w = stringPref("video_resolution_custom_width", "")
        val h = stringPref("video_resolution_custom_height", "")
        Group(
            { shape -> NumberRow(shape, stringResource(R.string.adv_width), w.value, "px") { w.set(it) } },
            { shape -> NumberRow(shape, stringResource(R.string.adv_height), h.value, "px") { h.set(it) } },
        )
    }

    SectionHeader(stringResource(R.string.adv_detail))
    val crop = boolPref("aa_auto_crop", true)
    val dpiAuto = boolPref("video_dpi_auto", true)
    val dpi = stringPref("video_dpi_manual", "160")
    val bitrate = stringPref("video_bitrate_kbps", "6000")
    Group(
        { shape -> SwitchRow(shape, stringResource(R.string.adv_crop), stringResource(R.string.adv_crop_body), crop.value) { crop.set(it) } },
        { shape -> SwitchRow(shape, stringResource(R.string.adv_dpi_auto), stringResource(R.string.adv_dpi_auto_body), dpiAuto.value) { dpiAuto.set(it) } },
        { shape ->
            if (dpiAuto.value) {
                GroupRow(shape, null, stringResource(R.string.adv_dpi), stringResource(R.string.adv_dpi_auto_on))
            } else {
                NumberRow(shape, stringResource(R.string.adv_dpi), dpi.value, "dpi") { dpi.set(it) }
            }
        },
        { shape -> NumberRow(shape, stringResource(R.string.adv_bitrate), bitrate.value, "kbps", stringResource(R.string.adv_bitrate_body)) { bitrate.set(it) } },
    )
}

@Composable
private fun TroubleshootingOptions(onDeveloperTools: () -> Unit) {
    var profiles by remember { mutableStateOf(false) }
    val sniffer = boolPref("debug_verbose_logging", false)
    val overlay = boolPref("debug_overlay", false)
    val crashLog = boolPref("auto_save_crash_log", true)
    Group(
        { shape -> GroupRow(shape, null, stringResource(R.string.adv_profiles), stringResource(R.string.adv_profiles_body)) { profiles = true } },
        { shape -> SwitchRow(shape, stringResource(R.string.adv_overlay), stringResource(R.string.adv_overlay_body), overlay.value) { overlay.set(it) } },
        { shape -> SwitchRow(shape, stringResource(R.string.adv_sniffer), stringResource(R.string.adv_sniffer_body), sniffer.value) { sniffer.set(it) } },
        { shape -> SwitchRow(shape, stringResource(R.string.adv_crash), stringResource(R.string.adv_crash_body), crashLog.value) { crashLog.set(it) } },
        { shape -> GroupRow(shape, null, stringResource(R.string.adv_devtools), stringResource(R.string.adv_devtools_body), onClick = onDeveloperTools) },
    )
    val role = stringPref("usb_role_override", "auto")
    SectionHeader(stringResource(R.string.adv_usb_role), stringResource(R.string.adv_usb_role_body))
    OptionList(
        selected = role.value,
        options = listOf(
            Option("auto", stringResource(R.string.adv_usb_auto)),
            Option("accessory", stringResource(R.string.adv_usb_accessory)),
            Option("host", stringResource(R.string.adv_usb_host)),
        ),
        onSelect = role::set,
    )
    if (profiles) CarProfilesDialog { profiles = false }
}

// --- Building blocks ---

private data class Option(val value: String, val title: String, val body: String? = null)

/**
 * One choice out of a few. The chosen row morphs to a fully rounded pill in the tonal secondary colour,
 * with a filled check, as Material 3 Expressive selection does; the others keep their grouped shape.
 */
@Composable
private fun OptionList(selected: String, options: List<Option>, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEachIndexed { index, option ->
            val chosen = option.value == selected
            ChoiceRow(index, options.size, option, chosen) { if (!chosen) onSelect(option.value) }
        }
    }
}

@Composable
private fun ChoiceRow(index: Int, count: Int, option: Option, chosen: Boolean, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val spring = spring<Dp>(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow)
    val top by animateDpAsState(if (chosen) 32.dp else if (index == 0) 24.dp else 6.dp, spring, label = "top")
    val bottom by animateDpAsState(if (chosen) 32.dp else if (index == count - 1) 24.dp else 6.dp, spring, label = "bottom")
    val bg by animateColorAsState(if (chosen) c.secondaryContainer else c.surfaceContainerHigh, label = "bg")
    val fg = if (chosen) c.onSecondaryContainer else c.onSurface
    val shape = RoundedCornerShape(top, top, bottom, bottom)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clip(shape)
            .background(bg)
            .selectable(selected = chosen, role = Role.RadioButton, onClick = onClick)
            .padding(start = 20.dp, end = 16.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                option.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal,
                color = fg,
            )
            if (option.body != null) {
                Text(option.body, style = MaterialTheme.typography.bodyMedium, color = if (chosen) fg else c.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(16.dp))
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .then(if (chosen) Modifier.background(c.primary) else Modifier.border(2.dp, c.outline, CircleShape)),
            contentAlignment = Alignment.Center,
        ) {
            if (chosen) Icon(Icons.Rounded.Check, contentDescription = null, tint = c.onPrimary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SwitchRow(shape: Shape, title: String, body: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    GroupRow(shape, null, title, body, trailing = { Switch(checked = checked, onCheckedChange = null) }, onClick = { onChange(!checked) })
}

@Composable
private fun NumberRow(shape: Shape, title: String, value: String, unit: String, body: String? = null, onSave: (String) -> Unit) {
    var editing by remember { mutableStateOf(false) }
    val shown = if (value.isBlank()) stringResource(R.string.adv_not_set) else "$value $unit"
    GroupRow(shape, null, title, if (body != null) "$shown · $body" else shown) { editing = true }
    if (editing) {
        var text by remember { mutableStateOf(value) }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(title) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.filter(Char::isDigit).take(6) },
                    singleLine = true,
                    suffix = { Text(unit) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            },
            confirmButton = {
                TextButton(onClick = { onSave(text); editing = false }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { editing = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

/** A row that shows or hides the less common options below it. */
@Composable
private fun ExpandRow(title: String, open: Boolean, onClick: () -> Unit) {
    Group({ shape ->
        GroupRow(
            shape, null, title,
            trailing = {
                Icon(
                    rememberVectorPainter(if (open) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown),
                    contentDescription = null,
                )
            },
            onClick = onClick,
        )
    })
}

@Composable
private fun CarProfilesDialog(onClose: () -> Unit) {
    val context = LocalContext.current
    var names by remember { mutableStateOf(CarProfiles.listProfiles(context)) }
    var newName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.adv_profiles)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (names.isEmpty()) {
                    Text(stringResource(R.string.adv_profiles_none), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                names.forEach { name ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        TextButton(onClick = {
                            CarProfiles.loadProfile(context, name)
                            AaReconnectBus.onVideoSettingsChanged?.invoke()
                            Toast.makeText(context, context.getString(R.string.adv_profile_loaded, name), Toast.LENGTH_SHORT).show()
                            onClose()
                        }) { Text(stringResource(R.string.adv_profile_load)) }
                        TextButton(onClick = {
                            CarProfiles.deleteProfile(context, name)
                            names = CarProfiles.listProfiles(context)
                        }) { Text(stringResource(R.string.adv_profile_delete)) }
                    }
                }
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it.take(40) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.adv_profile_name)) },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = newName.isNotBlank(),
                onClick = {
                    CarProfiles.saveProfile(context, newName.trim())
                    names = CarProfiles.listProfiles(context)
                    newName = ""
                },
            ) { Text(stringResource(R.string.adv_profile_save)) }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.close)) } },
    )
}

// --- Preference state ---

/** Settings that change the picture: Android Auto can't renegotiate mid-session, so it reconnects. */
private val VIDEO_KEYS = setOf(
    "car_orientation", "video_resolution_mode", "video_resolution_custom_width", "video_resolution_custom_height",
    "video_frame_rate", "video_dpi_auto", "video_dpi_manual", "aa_auto_crop", "video_downscale_720p", "aa_fill_mode",
)

private class Pref<T>(initial: T, private val save: (T) -> Unit) {
    var value by mutableStateOf(initial)
        private set

    fun set(newValue: T) {
        if (newValue == value) return
        value = newValue
        save(newValue)
    }
}

private fun afterChange(context: Context, key: String) {
    if (key !in VIDEO_KEYS) return
    val reconnect = AaReconnectBus.onVideoSettingsChanged ?: return
    Toast.makeText(context, R.string.adv_reconnecting, Toast.LENGTH_SHORT).show()
    reconnect()
}

@Composable
private fun sharedPrefs(): Pair<Context, SharedPreferences> {
    val context = LocalContext.current
    return remember { context to PreferenceManager.getDefaultSharedPreferences(context) }
}

@Composable
private fun stringPref(key: String, default: String): Pref<String> {
    val (context, prefs) = sharedPrefs()
    return remember(key) {
        Pref(prefs.getString(key, default) ?: default) {
            prefs.edit().putString(key, it).apply()
            afterChange(context, key)
        }
    }
}

@Composable
private fun boolPref(key: String, default: Boolean): Pref<Boolean> {
    val (context, prefs) = sharedPrefs()
    return remember(key) {
        Pref(prefs.getBoolean(key, default)) {
            prefs.edit().putBoolean(key, it).apply()
            afterChange(context, key)
        }
    }
}
