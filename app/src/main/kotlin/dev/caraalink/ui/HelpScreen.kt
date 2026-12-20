package dev.caraalink.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.caraalink.R
import dev.caraalink.settings.AppSettings

@Composable
fun HelpScreen(onBack: () -> Unit, onRunSetup: () -> Unit) {
    val context = LocalContext.current
    PageScaffold(stringResource(R.string.help), onBack) {
        HelpCard(R.string.help_blank_q, R.string.help_blank_a, showMenu = true)
        HelpCard(R.string.help_tap_q, R.string.help_tap_a, showMenu = true)
        HelpCard(R.string.help_ask_q, R.string.help_ask_a, showMenu = false)
        HelpCard(R.string.help_wireless_q, R.string.help_wireless_a, showMenu = false)
        MainButton(stringResource(R.string.help_setup_again), {
            AppSettings.setSetupComplete(context, false)
            AppSettings.setDevModeConfirmed(context, false)
            onRunSetup()
        }, tonal = true)
    }
}

@Composable
private fun HelpCard(question: Int, answer: Int, showMenu: Boolean) {
    Column(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(question), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(answer), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (showMenu) MenuHint(stringResource(R.string.menu_start_server))
    }
}
