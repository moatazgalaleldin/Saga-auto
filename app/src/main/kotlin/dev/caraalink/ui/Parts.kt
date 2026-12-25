package dev.caraalink.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.caraalink.R

/** A page with a back button and a large title; everything but Home uses it. */
@Composable
fun PageScaffold(title: String, onBack: (() -> Unit)?, content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            if (onBack != null) {
                FilledTonalIconButton(onClick = onBack, modifier = Modifier.padding(start = 12.dp, top = 8.dp).size(48.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
                }
            } else {
                Spacer(Modifier.height(16.dp))
            }
            Text(
                title,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            )
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                content = content,
            )
        }
    }
}

enum class Tone { NEUTRAL, BUSY, GOOD, ALERT }

/** The one place that says how things stand: a large rounded panel whose colour follows the state. */
@Composable
fun StatusPanel(tone: Tone, icon: Painter, title: String, body: String, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val (bg, fg, badge, onBadge) = when (tone) {
        Tone.NEUTRAL -> listOf(c.surfaceContainerHigh, c.onSurface, c.secondaryContainer, c.onSecondaryContainer)
        Tone.BUSY -> listOf(c.secondaryContainer, c.onSecondaryContainer, c.surface, c.onSurface)
        Tone.GOOD -> listOf(c.primaryContainer, c.onPrimaryContainer, c.primary, c.onPrimary)
        Tone.ALERT -> listOf(c.errorContainer, c.onErrorContainer, c.error, c.onError)
    }
    Column(
        modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge).background(bg).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(64.dp).clip(CircleShape).background(badge), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = onBadge, modifier = Modifier.size(32.dp))
            }
            if (tone == Tone.BUSY) CircularProgressIndicator(Modifier.size(72.dp), color = fg, strokeWidth = 3.dp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = fg)
            Text(body, style = MaterialTheme.typography.bodyLarge, color = fg.copy(alpha = 0.85f))
        }
    }
}

/** Grouped rows with a small gap: the outer corners round, the inner ones stay tight. */
@Composable
fun Group(vararg rows: @Composable (Shape) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        rows.forEachIndexed { i, row -> row(groupShape(i, rows.size)) }
    }
}

/** Corner shape for row [index] of a group of [count] rows. */
fun groupShape(index: Int, count: Int): Shape {
    val top = if (index == 0) 24.dp else 4.dp
    val bottom = if (index == count - 1) 24.dp else 4.dp
    return RoundedCornerShape(top, top, bottom, bottom)
}

/** One row of a [Group]. */
@Composable
fun GroupRow(
    shape: Shape,
    icon: Painter?,
    title: String,
    supporting: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    highlight: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val c = MaterialTheme.colorScheme
    val bg = if (highlight) c.secondaryContainer else c.surfaceContainerHigh
    val fg = if (highlight) c.onSecondaryContainer else c.onSurface
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clip(shape)
            .background(bg)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = if (highlight) fg else c.onSurfaceVariant)
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = fg)
            if (supporting != null) {
                Text(supporting, style = MaterialTheme.typography.bodyMedium, color = if (highlight) fg else c.onSurfaceVariant)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

/** The main action: a full-width pill. */
@Composable
fun MainButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, tonal: Boolean = false, icon: Painter? = null) {
    val content: @Composable () -> Unit = {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
    val m = modifier.fillMaxWidth().height(64.dp)
    val pad = PaddingValues(horizontal = 24.dp)
    if (tonal) {
        FilledTonalButton(onClick = onClick, modifier = m, shape = CircleShape, contentPadding = pad) { content() }
    } else {
        Button(onClick = onClick, modifier = m, shape = CircleShape, contentPadding = pad) { content() }
    }
}

/** The quieter action under the main one. */
@Composable
fun QuietButton(text: String, onClick: () -> Unit, color: Color = Color.Unspecified) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth().height(48.dp)) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = if (color == Color.Unspecified) MaterialTheme.colorScheme.primary else color)
    }
}

/** A small heading above a group, with an optional line of explanation. */
@Composable
fun SectionHeader(title: String, body: String? = null) {
    Column(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        if (body != null) {
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** The switch Pixel settings use: a check on the thumb when on. Display only; the row handles taps. */
@Composable
fun CheckSwitch(checked: Boolean) {
    androidx.compose.material3.Switch(
        checked = checked,
        onCheckedChange = null,
        thumbContent = if (checked) {
            {
                Icon(
                    androidx.compose.material.icons.Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(androidx.compose.material3.SwitchDefaults.IconSize),
                )
            }
        } else {
            null
        },
    )
}
