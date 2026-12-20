package dev.caraalink.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.caraalink.BuildConfig
import dev.caraalink.R

private const val BASE_URL = "https://github.com/alimorgaan/AA-Bridge"
private const val CREDIT_URL = "https://github.com/JObersi10/CarAALink"
private const val LICENSE_URL = "https://www.gnu.org/licenses/gpl-3.0.html"

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val uri = LocalUriHandler.current
    val open = { url: String -> runCatching { uri.openUri(url) }; Unit }
    val info = rememberVectorPainter(Icons.Rounded.Info)
    PageScaffold(stringResource(R.string.settings_about), onBack) {
        Group({ shape ->
            GroupRow(shape, painterResource(R.drawable.ic_car), stringResource(R.string.app_name), "${BuildConfig.VERSION_NAME} (${BuildConfig.GIT_SHA})")
        })
        Group(
            { shape -> GroupRow(shape, info, stringResource(R.string.made_by), onClick = { open(BASE_URL) }) },
            { shape -> GroupRow(shape, info, stringResource(R.string.about_credit), onClick = { open(CREDIT_URL) }) },
            { shape -> GroupRow(shape, info, stringResource(R.string.about_license), onClick = { open(LICENSE_URL) }) },
        )
    }
}
