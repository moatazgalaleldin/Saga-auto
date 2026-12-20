package dev.caraalink.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Fallback for Android 10 and 11, which have no wallpaper colours: a muted green, light and dark.
private val Light = lightColorScheme(
    primary = Color(0xFF4B662C), onPrimary = Color.White,
    primaryContainer = Color(0xFFCCEDA4), onPrimaryContainer = Color(0xFF344E16),
    secondary = Color(0xFF576249), secondaryContainer = Color(0xFFDBE7C8), onSecondaryContainer = Color(0xFF404A33),
    tertiary = Color(0xFF386663), tertiaryContainer = Color(0xFFBBECE8), onTertiaryContainer = Color(0xFF1F4E4B),
    error = Color(0xFFBA1A1A), errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFF9FAEF), surface = Color(0xFFF9FAEF), onSurface = Color(0xFF1A1C16),
    onSurfaceVariant = Color(0xFF44483D), outline = Color(0xFF75796C), outlineVariant = Color(0xFFC5C8BA),
    surfaceContainerLow = Color(0xFFF3F4E9), surfaceContainer = Color(0xFFEEEFE4),
    surfaceContainerHigh = Color(0xFFE8E9DE), surfaceContainerHighest = Color(0xFFE2E3D8),
)

private val Dark = darkColorScheme(
    primary = Color(0xFFB1D18A), onPrimary = Color(0xFF1F3701),
    primaryContainer = Color(0xFF344E16), onPrimaryContainer = Color(0xFFCCEDA4),
    secondary = Color(0xFFBFCBAD), secondaryContainer = Color(0xFF404A33), onSecondaryContainer = Color(0xFFDBE7C8),
    tertiary = Color(0xFFA0D0CC), tertiaryContainer = Color(0xFF1F4E4B), onTertiaryContainer = Color(0xFFBBECE8),
    error = Color(0xFFFFB4AB), errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF12140E), surface = Color(0xFF12140E), onSurface = Color(0xFFE2E3D8),
    onSurfaceVariant = Color(0xFFC5C8BA), outline = Color(0xFF8E9285), outlineVariant = Color(0xFF44483D),
    surfaceContainerLow = Color(0xFF1A1C16), surfaceContainer = Color(0xFF1E201A),
    surfaceContainerHigh = Color(0xFF282B24), surfaceContainerHighest = Color(0xFF33362E),
)

// Expressive scale: rounder containers, heavier headings.
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

private val Base = Typography()
private val AppType = Base.copy(
    displaySmall = Base.displaySmall.copy(fontWeight = FontWeight.SemiBold),
    headlineLarge = Base.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
    headlineMedium = Base.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
    headlineSmall = Base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = Base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
)

/** Follows the phone: wallpaper colours on Android 12+, light or dark with the system. */
@Composable
fun SagaTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val scheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> Dark
        else -> Light
    }
    MaterialTheme(colorScheme = scheme, shapes = AppShapes, typography = AppType, content = content)
}
