package com.deenora.app.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deenora.app.R
import com.deenora.app.data.Hijri
import com.deenora.app.data.Keys
import com.deenora.app.data.Prayer
import com.deenora.app.data.UserPrefs
import com.deenora.app.ui.LocalContainer
import com.deenora.app.ui.Routes
import com.deenora.app.ui.components.Centered
import com.deenora.app.ui.components.DCard
import com.deenora.app.ui.components.DeenoraTopBar
import com.deenora.app.ui.components.Glyph
import com.deenora.app.ui.components.GlyphIcon
import com.deenora.app.ui.components.LocationChooser
import com.deenora.app.ui.components.ProgressLine
import com.deenora.app.ui.components.SectionTitle
import com.deenora.app.ui.components.WidthClass
import com.deenora.app.ui.components.islamicPattern
import com.deenora.app.ui.components.pagePadding
import com.deenora.app.ui.components.widthClass
import com.deenora.app.ui.formatDate
import com.deenora.app.ui.formatTime
import com.deenora.app.ui.theme.ArabicText
import com.deenora.app.ui.theme.Deenora
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit

private data class RamadanInfo(val year: Int, val start: LocalDate, val length: Int, val todayIndex: Int?, val daysUntil: Long)

@Composable
fun RamadanScreen(prefs: UserPrefs, onBack: () -> Unit, onNavigate: (String) -> Unit) {
    val today = LocalDate.now()
    val info = remember(today, prefs.hijriOffset) {
        val h = Hijri.of(today, prefs.hijriOffset)
        val year = if (h.month <= 9) h.year else h.year + 1
        val start = Hijri.toGregorian(year, 9, 1, prefs.hijriOffset)
        val length = Hijri.lengthOfMonth(year, 9)
        val idx = if (h.month == 9) h.day else null
        RamadanInfo(year, start, length, idx, ChronoUnit.DAYS.between(today, start))
    }
    val pad = pagePadding()
    val wide = widthClass() == WidthClass.EXPANDED

    Column(Modifier.fillMaxSize()) {
        DeenoraTopBar(title = stringResource(R.string.tool_ramadan), subtitle = stringResource(R.string.ramadan_year, info.year), onBack = onBack)
        Centered(maxWidth = if (wide) 1100.dp else 680.dp) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = pad)) {
                RamadanHero(info)
                Spacer(Modifier.height(16.dp))
                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        Column(Modifier.weight(1f)) {
                            TodayFastCard(prefs)
                            Spacer(Modifier.height(16.dp))
                            Timetable(prefs, info)
                        }
                        Column(Modifier.weight(1f)) {
                            FastTracker(prefs, info)
                            Spacer(Modifier.height(16.dp))
                            KhatamTracker(prefs, info)
                            Spacer(Modifier.height(16.dp))
                            Links(onNavigate)
                        }
                    }
                } else {
                    TodayFastCard(prefs)
                    Spacer(Modifier.height(16.dp))
                    FastTracker(prefs, info)
                    Spacer(Modifier.height(16.dp))
                    KhatamTracker(prefs, info)
                    Spacer(Modifier.height(16.dp))
                    Links(onNavigate)
                    Spacer(Modifier.height(16.dp))
                    Timetable(prefs, info)
                }
                Spacer(Modifier.navigationBarsPadding().height(24.dp))
            }
        }
    }
}

@Composable
private fun RamadanHero(info: RamadanInfo) {
    val extras = Deenora.extras
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(extras.heroBrush)
            .islamicPattern(extras.pattern, cell = 50.dp, alpha = 0.13f),
    ) {
        Row(Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("رَمَضَان مُبَارَك", style = ArabicText.ornament(26f), color = extras.pattern)
                Spacer(Modifier.height(6.dp))
                Text(
                    if (info.todayIndex != null) stringResource(R.string.ramadan_day, info.todayIndex, info.length)
                    else stringResource(R.string.days_until_ramadan, info.daysUntil),
                    style = MaterialTheme.typography.headlineSmall, color = extras.heroContent,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.ramadan_starts, formatDate(info.start, FormatStyle.LONG)),
                    style = MaterialTheme.typography.bodySmall, color = extras.heroMuted,
                )
                if (info.todayIndex != null) {
                    Spacer(Modifier.height(12.dp))
                    ProgressLine(info.todayIndex.toFloat() / info.length, extras.pattern, extras.heroContent.copy(alpha = 0.15f))
                }
            }
            Spacer(Modifier.width(12.dp))
            GlyphIcon(Glyph.LANTERN, tint = extras.pattern, size = 72.dp)
        }
    }
}

@Composable
private fun TodayFastCard(prefs: UserPrefs) {
    val container = LocalContainer.current
    val loc = prefs.location
    SectionTitle(stringResource(R.string.todays_fast))
    if (loc == null) {
        LocationChooser(prefs, Modifier.fillMaxWidth())
        return
    }
    val times = remember(prefs) { container.prayer.times(loc, container.prayer.today(loc), prefs) } ?: return
    DCard(modifier = Modifier.fillMaxWidth()) {
        Row {
            FastTime(stringResource(R.string.suhoor_ends), formatTime(times[Prayer.FAJR]), Glyph.STAR, Modifier.weight(1f))
            FastTime(stringResource(R.string.iftar), formatTime(times[Prayer.MAGHRIB]), Glyph.CRESCENT, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.fast_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FastTime(label: String, time: String, glyph: Glyph, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        GlyphIcon(glyph, tint = Deenora.extras.gold, size = 28.dp)
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(time, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FastTracker(prefs: UserPrefs, info: RamadanInfo) {
    val container = LocalContainer.current
    val scope = rememberCoroutineScope()
    val done = (1..info.length).count { "${info.year}-$it" in prefs.fastingDays }
    SectionTitle(stringResource(R.string.fasting_tracker), action = {
        Text("$done / ${info.length}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    })
    DCard(modifier = Modifier.fillMaxWidth()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (d in 1..info.length) {
                val key = "${info.year}-$d"
                DayChip(d.toString(), key in prefs.fastingDays, isToday = info.todayIndex == d) {
                    scope.launch { container.settings.toggleInSet(Keys.FASTING, key) }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KhatamTracker(prefs: UserPrefs, info: RamadanInfo) {
    val container = LocalContainer.current
    val scope = rememberCoroutineScope()
    val done = (1..30).count { "${info.year}-$it" in prefs.khatamJuz }
    SectionTitle(stringResource(R.string.quran_goal), action = {
        Text("$done / 30", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    })
    DCard(modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.quran_goal_body), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        ProgressLine(done / 30f, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.surfaceContainerHigh)
        Spacer(Modifier.height(12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (j in 1..30) {
                val key = "${info.year}-$j"
                DayChip(j.toString(), key in prefs.khatamJuz, isToday = false) {
                    scope.launch { container.settings.toggleInSet(Keys.KHATAM, key) }
                }
            }
        }
    }
}

@Composable
private fun DayChip(label: String, checked: Boolean, isToday: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (checked) cs.primary else cs.surfaceContainer)
            .then(if (isToday) Modifier.border(2.dp, Deenora.extras.gold, RoundedCornerShape(12.dp)) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = if (checked) cs.onPrimary else cs.onSurface, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Links(onNavigate: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { onNavigate(Routes.duaCategory("ramadan")) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(50)) {
            Icon(Glyph.HANDS.icon, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.ramadan_duas), maxLines = 1)
        }
        OutlinedButton(onClick = { onNavigate(Routes.lesson("fasting")) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(50)) {
            Icon(Glyph.BOOK.icon, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.fasting_lesson), maxLines = 1)
        }
    }
}

@Composable
private fun Timetable(prefs: UserPrefs, info: RamadanInfo) {
    val container = LocalContainer.current
    val loc = prefs.location ?: return
    SectionTitle(stringResource(R.string.ramadan_timetable))
    DCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
            Text(stringResource(R.string.day), style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(0.6f))
            Text(stringResource(R.string.date), style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1.4f))
            Text(stringResource(R.string.suhoor_ends), style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
            Text(stringResource(R.string.iftar), style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        }
        HorizontalDivider(color = Deenora.extras.cardStroke)
        for (d in 1..info.length) {
            val date = info.start.plusDays((d - 1).toLong())
            val t = remember(date, prefs) { container.prayer.times(loc, date, prefs) }
            val isToday = info.todayIndex == d
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(if (isToday) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(d.toString(), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(0.6f))
                Text(formatDate(date, FormatStyle.MEDIUM), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.4f))
                Text(t?.let { formatTime(it[Prayer.FAJR]) } ?: "—", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                Text(t?.let { formatTime(it[Prayer.MAGHRIB]) } ?: "—", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
            }
        }
    }
}
