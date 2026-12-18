package com.deenora.app.ui.tools

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deenora.app.R
import com.deenora.app.data.Kaaba
import com.deenora.app.data.UserPrefs
import com.deenora.app.qibla.SensorAccuracy
import com.deenora.app.qibla.rememberHeading
import com.deenora.app.ui.LocalContainer
import com.deenora.app.ui.components.Centered
import com.deenora.app.ui.components.DCard
import com.deenora.app.ui.components.DeenoraTopBar
import com.deenora.app.ui.components.Glyph
import com.deenora.app.ui.components.LocationChooser
import com.deenora.app.ui.components.Medallion
import com.deenora.app.ui.components.WidthClass
import com.deenora.app.ui.components.addOctagram
import com.deenora.app.ui.components.pagePadding
import com.deenora.app.ui.components.widthClass
import com.deenora.app.ui.theme.Deenora
import com.deenora.app.ui.theme.Jakarta
import com.deenora.app.ui.theme.Palette
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(prefs: UserPrefs, onBack: () -> Unit) {
    val container = LocalContainer.current
    val context = LocalContext.current
    val loc = prefs.location
    val pad = pagePadding()

    Column(Modifier.fillMaxSize()) {
        DeenoraTopBar(title = stringResource(R.string.tool_qibla), subtitle = loc?.name, onBack = onBack)
        if (loc == null) {
            Centered(maxWidth = 560.dp) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(pad)) {
                    Text(stringResource(R.string.qibla_needs_location), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(16.dp))
                    LocationChooser(prefs, Modifier.fillMaxWidth())
                }
            }
            return@Column
        }
        val bearing = remember(loc.lat, loc.lng) { container.prayer.qiblaBearing(loc.lat, loc.lng).toFloat() }
        val distance = remember(loc.lat, loc.lng) { container.prayer.distanceToKaabaKm(loc.lat, loc.lng) }
        val headingState by rememberHeading(loc.lat, loc.lng)
        val heading = if (headingState.available) headingState.heading else 0f
        val diff = ((bearing - heading + 540f) % 360f) - 180f
        val aligned = headingState.available && abs(diff) <= 3f

        val haptic = LocalHapticFeedback.current
        LaunchedEffect(aligned) { if (aligned) haptic.performHapticFeedback(HapticFeedbackType.LongPress) }

        val openMaps = {
            val uri = Uri.parse("geo:${Kaaba.LAT},${Kaaba.LNG}?q=${Kaaba.LAT},${Kaaba.LNG}(Kaaba)")
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            Unit
        }

        val wide = widthClass() != WidthClass.COMPACT && !isPortraitNarrow()
        val dial: @Composable (Modifier) -> Unit = { m ->
            CompassDial(heading = heading, bearing = bearing, aligned = aligned, modifier = m)
        }
        val info: @Composable () -> Unit = {
            QiblaInfo(bearing, distance, aligned, headingState.available, headingState.accuracy, diff, openMaps)
        }
        Centered(maxWidth = 1000.dp) {
            if (wide) {
                Row(
                    Modifier.fillMaxSize().padding(horizontal = pad),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                ) {
                    BoxWithConstraints(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        val side = min(maxWidth.value, maxHeight.value).dp
                        dial(Modifier.size(side * 0.92f))
                    }
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) { info() }
                }
            } else {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(horizontal = pad),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(8.dp))
                    dial(Modifier.widthIn(max = 360.dp).fillMaxWidth().aspectRatio(1f))
                    Spacer(Modifier.height(20.dp))
                    info()
                    Spacer(Modifier.navigationBarsPadding().height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun isPortraitNarrow(): Boolean {
    val cfg = androidx.compose.ui.platform.LocalConfiguration.current
    return cfg.screenHeightDp > cfg.screenWidthDp && cfg.screenWidthDp < 700
}

@Composable
private fun CompassDial(heading: Float, bearing: Float, aligned: Boolean, modifier: Modifier) {
    val extras = Deenora.extras
    val cs = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val ring by animateColorAsState(if (aligned) cs.primary else extras.gold, label = "ring")
    val face = if (extras.isDark) cs.surfaceContainerLow else cs.surfaceContainerLowest
    val labelStyle = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = cs.onSurface)
    val northStyle = labelStyle.copy(color = Palette.Error)

    Canvas(modifier) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)

        // Face with a soft emerald glow when aligned.
        drawCircle(face, radius = r * 0.96f, center = c)
        if (aligned) {
            drawCircle(
                Brush.radialGradient(listOf(cs.primary.copy(alpha = 0.28f), Color.Transparent), center = c, radius = r),
                radius = r * 0.96f, center = c,
            )
        }
        drawCircle(ring, radius = r * 0.96f, center = c, style = Stroke(width = 3.dp.toPx()))
        drawCircle(ring.copy(alpha = 0.35f), radius = r * 0.80f, center = c, style = Stroke(width = 1.dp.toPx()))

        // Decorative eight-pointed star in the centre.
        val star = Path().apply { addOctagram(c.x, c.y, r * 0.34f) }
        drawPath(star, extras.gold.copy(alpha = 0.10f))
        drawPath(star, extras.gold.copy(alpha = 0.45f), style = Stroke(width = 1.dp.toPx()))

        rotate(-heading, pivot = c) {
            // Ticks every 5°, longer every 30°.
            for (deg in 0 until 360 step 5) {
                val a = Math.toRadians(deg.toDouble() - 90.0)
                val long = deg % 30 == 0
                val outer = r * 0.93f
                val inner = if (long) r * 0.84f else r * 0.88f
                drawLine(
                    if (long) cs.onSurface.copy(alpha = 0.7f) else cs.onSurface.copy(alpha = 0.3f),
                    Offset(c.x + outer * cos(a).toFloat(), c.y + outer * sin(a).toFloat()),
                    Offset(c.x + inner * cos(a).toFloat(), c.y + inner * sin(a).toFloat()),
                    strokeWidth = if (long) 2.dp.toPx() else 1.dp.toPx(),
                )
            }
            // Cardinal letters.
            listOf("N" to 0f, "E" to 90f, "S" to 180f, "W" to 270f).forEach { (t, deg) ->
                val layout = measurer.measure(t, if (t == "N") northStyle else labelStyle)
                val a = Math.toRadians(deg.toDouble() - 90.0)
                val rr = r * 0.70f
                val p = Offset(c.x + rr * cos(a).toFloat(), c.y + rr * sin(a).toFloat())
                drawText(layout, topLeft = Offset(p.x - layout.size.width / 2f, p.y - layout.size.height / 2f))
            }
            // Kaaba marker at the Qibla bearing.
            val a = Math.toRadians(bearing.toDouble() - 90.0)
            val km = r * 0.80f
            val kc = Offset(c.x + km * cos(a).toFloat(), c.y + km * sin(a).toFloat())
            val ks = r * 0.11f
            // Line from centre to Kaaba.
            drawLine(
                Brush.linearGradient(listOf(Color.Transparent, ring), start = c, end = kc),
                c, kc, strokeWidth = 3.dp.toPx(),
            )
            rotate(bearing, pivot = kc) {
                translate(kc.x - ks / 2f, kc.y - ks / 2f) {
                    drawRoundRect(Color(0xFF15110E), size = Size(ks, ks), cornerRadius = androidx.compose.ui.geometry.CornerRadius(ks * 0.12f))
                    drawRect(Palette.Gold400, topLeft = Offset(0f, ks * 0.26f), size = Size(ks, ks * 0.13f))
                }
            }
        }

        // Fixed pointer at the top of the dial (direction the phone is facing).
        val tip = Path().apply {
            moveTo(c.x, c.y - r * 1.0f)
            lineTo(c.x - r * 0.06f, c.y - r * 0.86f)
            lineTo(c.x + r * 0.06f, c.y - r * 0.86f)
            close()
        }
        drawPath(tip, ring)
    }
}

@Composable
private fun QiblaInfo(
    bearing: Float,
    distanceKm: Double,
    aligned: Boolean,
    sensorAvailable: Boolean,
    accuracy: SensorAccuracy,
    diff: Float,
    openMaps: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        val headline = when {
            !sensorAvailable -> stringResource(R.string.qibla_no_sensor_title)
            aligned -> stringResource(R.string.qibla_facing)
            diff > 0 -> stringResource(R.string.qibla_turn_right, abs(diff).roundToInt())
            else -> stringResource(R.string.qibla_turn_left, abs(diff).roundToInt())
        }
        Text(
            headline, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center,
            color = if (aligned) cs.primary else cs.onSurface,
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard(
                Glyph.COMPASS, stringResource(R.string.qibla_direction),
                stringResource(R.string.degrees_from_north, String.format(Locale.US, "%.1f", bearing)), Modifier.weight(1f),
            )
            StatCard(
                Glyph.KAABA, stringResource(R.string.distance_to_kaaba),
                stringResource(R.string.km_value, String.format(Locale.US, "%,.0f", distanceKm)), Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(14.dp))
        if (!sensorAvailable) {
            Notice(Icons.Rounded.Info, stringResource(R.string.qibla_no_sensor, String.format(Locale.US, "%.0f", bearing)))
        } else if (accuracy == SensorAccuracy.LOW || accuracy == SensorAccuracy.UNRELIABLE) {
            Notice(Icons.Rounded.Warning, stringResource(R.string.calibrate_needed), warning = true)
        }
        Notice(Icons.Rounded.Info, stringResource(R.string.qibla_tips))
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = openMaps, shape = RoundedCornerShape(50)) {
            Icon(Icons.Outlined.Map, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.open_in_maps))
        }
    }
}

@Composable
private fun StatCard(glyph: Glyph, label: String, value: String, modifier: Modifier) {
    DCard(modifier = modifier) {
        Medallion(glyph, size = 40.dp)
        Spacer(Modifier.height(10.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun Notice(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, warning: Boolean = false) {
    val tint = if (warning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
    DCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(text, style = MaterialTheme.typography.bodySmall)
        }
    }
}
