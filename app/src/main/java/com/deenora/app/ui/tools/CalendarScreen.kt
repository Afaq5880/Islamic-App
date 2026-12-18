package com.deenora.app.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deenora.app.R
import com.deenora.app.data.Hijri
import com.deenora.app.data.HijriDate
import com.deenora.app.data.Keys
import com.deenora.app.data.UserPrefs
import com.deenora.app.ui.LocalContainer
import com.deenora.app.ui.components.Centered
import com.deenora.app.ui.components.DCard
import com.deenora.app.ui.components.DeenoraTopBar
import com.deenora.app.ui.components.Pill
import com.deenora.app.ui.components.SectionTitle
import com.deenora.app.ui.components.WidthClass
import com.deenora.app.ui.components.islamicPattern
import com.deenora.app.ui.components.pagePadding
import com.deenora.app.ui.components.widthClass
import com.deenora.app.ui.currentLocale
import com.deenora.app.ui.formatDate
import com.deenora.app.ui.theme.ArabicText
import com.deenora.app.ui.theme.Deenora
import com.deenora.app.ui.theme.LocalIsUrdu
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.FormatStyle
import java.time.format.TextStyle

@Composable
fun CalendarScreen(prefs: UserPrefs, onBack: () -> Unit) {
    val today = LocalDate.now()
    val todayH = remember(today, prefs.hijriOffset) { Hijri.of(today, prefs.hijriOffset) }
    var year by rememberSaveable { mutableIntStateOf(todayH.year) }
    var month by rememberSaveable { mutableIntStateOf(todayH.month) }
    val pad = pagePadding()
    val wide = widthClass() == WidthClass.EXPANDED

    fun shift(delta: Int) {
        var m = month + delta
        var y = year
        if (m < 1) { m = 12; y -= 1 }
        if (m > 12) { m = 1; y += 1 }
        if (y in 1301..1599) { year = y; month = m }
    }

    Column(Modifier.fillMaxSize()) {
        DeenoraTopBar(title = stringResource(R.string.hijri_calendar), onBack = onBack)
        Centered(maxWidth = if (wide) 1100.dp else 640.dp) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = pad)) {
                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Column(Modifier.weight(1.3f)) {
                            MonthHeader(year, month, onPrev = { shift(-1) }, onNext = { shift(1) }, onToday = { year = todayH.year; month = todayH.month })
                            Spacer(Modifier.height(12.dp))
                            MonthGrid(year, month, prefs.hijriOffset, todayH)
                        }
                        Column(Modifier.weight(1f)) {
                            EventsList(year, month, prefs.hijriOffset)
                            Spacer(Modifier.height(16.dp))
                            OffsetCard(prefs)
                        }
                    }
                } else {
                    MonthHeader(year, month, onPrev = { shift(-1) }, onNext = { shift(1) }, onToday = { year = todayH.year; month = todayH.month })
                    Spacer(Modifier.height(12.dp))
                    MonthGrid(year, month, prefs.hijriOffset, todayH)
                    Spacer(Modifier.height(16.dp))
                    EventsList(year, month, prefs.hijriOffset)
                    Spacer(Modifier.height(16.dp))
                    OffsetCard(prefs)
                }
                Spacer(Modifier.navigationBarsPadding().height(24.dp))
            }
        }
    }
}

@Composable
private fun MonthHeader(year: Int, month: Int, onPrev: () -> Unit, onNext: () -> Unit, onToday: () -> Unit) {
    val urdu = LocalIsUrdu.current
    val extras = Deenora.extras
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(extras.heroBrush)
            .islamicPattern(extras.pattern, cell = 44.dp, alpha = 0.12f),
    ) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrev) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, stringResource(R.string.previous_month), tint = extras.heroContent) }
            Column(Modifier.weight(1f).padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(Hijri.monthsAr[month - 1], style = ArabicText.ornament(28f), color = extras.pattern)
                Text(
                    "${Hijri.monthName(month, urdu)} $year",
                    style = MaterialTheme.typography.titleLarge, color = extras.heroContent,
                )
                TextButton(onClick = onToday) { Text(stringResource(R.string.today), color = extras.heroMuted) }
            }
            IconButton(onClick = onNext) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, stringResource(R.string.next_month), tint = extras.heroContent) }
        }
    }
}

@Composable
private fun MonthGrid(year: Int, month: Int, offset: Int, today: HijriDate) {
    val context = LocalContext.current
    val locale = currentLocale(context)
    val first = remember(year, month, offset) { Hijri.toGregorian(year, month, 1, offset) }
    val length = remember(year, month) { Hijri.lengthOfMonth(year, month) }
    val leading = (first.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
    val cells = leading + length
    val rows = (cells + 6) / 7
    val cs = MaterialTheme.colorScheme
    val extras = Deenora.extras

    DCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
        Row(Modifier.fillMaxWidth()) {
            DayOfWeek.values().forEach { d ->
                Text(
                    d.getDisplayName(TextStyle.SHORT, locale),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (d == DayOfWeek.FRIDAY) cs.primary else cs.onSurfaceVariant,
                    fontWeight = if (d == DayOfWeek.FRIDAY) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(vertical = 6.dp),
                )
            }
        }
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val idx = r * 7 + c
                    val day = idx - leading + 1
                    Box(Modifier.weight(1f).aspectRatio(1f).padding(3.dp), contentAlignment = Alignment.Center) {
                        if (day in 1..length) {
                            val greg = first.plusDays((day - 1).toLong())
                            val isToday = today.year == year && today.month == month && today.day == day
                            val hasEvent = Hijri.eventsOn(month, day).isNotEmpty()
                            val isFriday = greg.dayOfWeek == DayOfWeek.FRIDAY
                            Column(
                                Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            isToday -> cs.primary
                                            isFriday -> cs.primaryContainer.copy(alpha = 0.45f)
                                            else -> Color.Transparent
                                        },
                                    )
                                    .then(if (hasEvent && !isToday) Modifier.border(1.dp, extras.gold, RoundedCornerShape(14.dp)) else Modifier),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    day.toString(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                                    color = if (isToday) cs.onPrimary else cs.onSurface,
                                )
                                Text(
                                    greg.dayOfMonth.toString(), style = MaterialTheme.typography.labelSmall,
                                    color = if (isToday) cs.onPrimary.copy(alpha = 0.8f) else cs.onSurfaceVariant,
                                )
                                if (hasEvent) {
                                    Box(Modifier.padding(top = 2.dp).size(4.dp).clip(CircleShape).background(if (isToday) cs.onPrimary else extras.gold))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EventsList(year: Int, month: Int, offset: Int) {
    val urdu = LocalIsUrdu.current
    SectionTitle(stringResource(R.string.important_dates))
    val events = Hijri.events
    DCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 6.dp)) {
        events.forEach { e ->
            // Show each event in the displayed year (or next year if it has passed for an earlier month).
            val y = if (e.month < month) year + 1 else year
            val date = runCatching { Hijri.toGregorian(y, e.month, e.day, offset) }.getOrNull()
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(if (e.month == month) Deenora.extras.gold else MaterialTheme.colorScheme.outline))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (urdu) e.ur else e.en, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Text(
                        "${e.day} ${Hijri.monthName(e.month, urdu)} $y",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (date != null) Text(formatDate(date, FormatStyle.MEDIUM), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OffsetCard(prefs: UserPrefs) {
    val container = LocalContainer.current
    val scope = rememberCoroutineScope()
    SectionTitle(stringResource(R.string.hijri_adjust))
    DCard(modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.hijri_adjust_body), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            (-2..2).forEach { o ->
                Pill(if (o > 0) "+$o" else o.toString(), prefs.hijriOffset == o, {
                    scope.launch { container.settings.set(Keys.HIJRI_OFFSET, o) }
                })
            }
        }
    }
}
