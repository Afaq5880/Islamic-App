package com.deenora.app.ui.tools

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deenora.app.R
import com.deenora.app.data.Keys
import com.deenora.app.data.UserPrefs
import com.deenora.app.ui.LocalContainer
import com.deenora.app.ui.components.Centered
import com.deenora.app.ui.components.DeenoraTopBar
import com.deenora.app.ui.components.Pill
import com.deenora.app.ui.components.islamicPattern
import com.deenora.app.ui.components.pagePadding
import com.deenora.app.ui.theme.ArabicText
import com.deenora.app.ui.theme.Deenora
import com.deenora.app.ui.theme.LocalIsUrdu
import com.deenora.app.ui.theme.Palette
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

data class Dhikr(val ar: String, val tr: String, val en: String, val ur: String)

val dhikrPresets = listOf(
    Dhikr("سُبْحَانَ اللَّهِ", "SubhanAllah", "Glory be to Allah", "اللہ پاک ہے"),
    Dhikr("الْحَمْدُ لِلَّهِ", "Alhamdulillah", "All praise is for Allah", "تمام تعریفیں اللہ کے لیے ہیں"),
    Dhikr("اللَّهُ أَكْبَرُ", "Allahu Akbar", "Allah is the Greatest", "اللہ سب سے بڑا ہے"),
    Dhikr("لَا إِلَهَ إِلَّا اللَّهُ", "La ilaha illallah", "None has the right to be worshipped except Allah", "اللہ کے سوا کوئی معبود نہیں"),
    Dhikr("أَسْتَغْفِرُ اللَّهَ", "Astaghfirullah", "I seek Allah's forgiveness", "میں اللہ سے بخشش مانگتا ہوں"),
    Dhikr("اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "Allahumma salli ala Muhammad", "O Allah, send blessings upon Muhammad", "اے اللہ! محمد ﷺ پر رحمت نازل فرما"),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TasbeehScreen(prefs: UserPrefs, onBack: () -> Unit) {
    val container = LocalContainer.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val urdu = LocalIsUrdu.current
    val pad = pagePadding()

    // Local state for instant response; persisted in the background.
    var count by remember { mutableIntStateOf(prefs.tasbeehCount) }
    var rounds by remember { mutableIntStateOf(prefs.tasbeehRounds) }
    var lifetime by remember { mutableLongStateOf(prefs.tasbeehLifetime) }
    var target by remember { mutableIntStateOf(prefs.tasbeehTarget) }
    var preset by remember { mutableIntStateOf(prefs.tasbeehPreset.coerceIn(0, dhikrPresets.lastIndex)) }
    var confirmReset by remember { mutableStateOf(false) }

    fun persist() = scope.launch {
        container.settings.edit {
            it[Keys.TASBEEH_COUNT] = count
            it[Keys.TASBEEH_ROUNDS] = rounds
            it[Keys.TASBEEH_LIFETIME] = lifetime
            it[Keys.TASBEEH_TARGET] = target
            it[Keys.TASBEEH_PRESET] = preset
        }
    }

    fun tap() {
        count += 1
        lifetime += 1
        if (target > 0 && count >= target) {
            rounds += 1
            count = 0
            if (prefs.haptics) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } else if (prefs.haptics) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        persist()
    }

    val dhikr = dhikrPresets[preset]
    Column(Modifier.fillMaxSize()) {
        DeenoraTopBar(title = stringResource(R.string.tool_tasbeeh), onBack = onBack) {
            IconButton(onClick = { scope.launch { container.settings.set(Keys.HAPTICS, !prefs.haptics) } }) {
                Icon(
                    Icons.Rounded.Vibration, stringResource(R.string.haptics),
                    tint = if (prefs.haptics) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = { confirmReset = true }) { Icon(Icons.Rounded.Refresh, stringResource(R.string.reset)) }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = pad),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(dhikrPresets) { i, d ->
                Pill(d.tr, preset == i, {
                    preset = i; count = 0; persist()
                })
            }
        }
        Centered(maxWidth = 640.dp) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = pad),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(20.dp))
                Text(dhikr.ar, style = ArabicText.ornament(34f), color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
                Text(
                    if (urdu) dhikr.ur else dhikr.en, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(20.dp))
                BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val side = min(maxWidth.value, 340f).dp
                    CounterCircle(
                        count = count, target = target,
                        modifier = Modifier.size(side),
                        description = stringResource(R.string.tasbeeh_cd, count, target),
                        onTap = { tap() },
                    )
                }
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    Stat(stringResource(R.string.rounds), rounds.toString())
                    Stat(stringResource(R.string.lifetime), lifetime.toString())
                }
                Spacer(Modifier.height(20.dp))
                Text(stringResource(R.string.target), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(33, 99, 100, 0).forEach { t ->
                        Pill(if (t == 0) "∞" else t.toString(), target == t, {
                            target = t; count = 0; persist()
                        })
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(R.string.tasbeeh_hint), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.navigationBarsPadding().height(24.dp))
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(stringResource(R.string.reset_counter)) },
            text = { Text(stringResource(R.string.reset_counter_body)) },
            confirmButton = {
                TextButton(onClick = {
                    count = 0; rounds = 0; confirmReset = false; persist()
                }) { Text(stringResource(R.string.reset)) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CounterCircle(count: Int, target: Int, modifier: Modifier, description: String, onTap: () -> Unit) {
    val extras = Deenora.extras
    val cs = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, spring(dampingRatio = 0.5f), label = "press")
    val progress by animateFloatAsState(
        if (target > 0) count.toFloat() / target else 0f, spring(stiffness = 300f), label = "progress",
    )
    val beads = if (target in 1..100) target else 33

    Box(
        modifier
            .scale(scale)
            .clip(CircleShape)
            .background(extras.heroBrush)
            .islamicPattern(extras.pattern, cell = 40.dp, alpha = 0.12f)
            .clickable(interactionSource = interaction, indication = null, onClick = onTap)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize().padding(14.dp)) {
            val r = size.minDimension / 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            // Bead ring.
            val lit = if (target > 0) count else count % beads
            for (i in 0 until beads) {
                val a = Math.toRadians(i * 360.0 / beads - 90.0)
                val p = Offset(c.x + (r - 10.dp.toPx()) * cos(a).toFloat(), c.y + (r - 10.dp.toPx()) * sin(a).toFloat())
                val on = i < lit
                drawCircle(
                    if (on) Palette.Gold300 else extras.heroContent.copy(alpha = 0.18f),
                    radius = if (beads > 40) 2.6.dp.toPx() else 4.dp.toPx(), center = p,
                )
            }
            // Progress arc.
            val inset = 26.dp.toPx()
            drawArc(
                extras.heroContent.copy(alpha = 0.10f), startAngle = -90f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset), size = Size(size.width - inset * 2, size.height - inset * 2),
                style = Stroke(width = 6.dp.toPx()),
            )
            drawArc(
                Brush.sweepGradient(listOf(Palette.Gold400, Palette.Gold300, Palette.Gold400), center = c),
                startAngle = -90f, sweepAngle = 360f * progress, useCenter = false,
                topLeft = Offset(inset, inset), size = Size(size.width - inset * 2, size.height - inset * 2),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(count.toString(), style = MaterialTheme.typography.displayLarge, color = extras.heroContent, fontWeight = FontWeight.ExtraBold)
            Text(
                if (target > 0) stringResource(R.string.of_target, target) else stringResource(R.string.tap_to_count),
                style = MaterialTheme.typography.labelLarge, color = extras.heroMuted,
            )
        }
    }
}
