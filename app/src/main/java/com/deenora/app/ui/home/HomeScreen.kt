package com.deenora.app.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deenora.app.R
import com.deenora.app.data.Ayah
import com.deenora.app.data.DuaItem
import com.deenora.app.data.Hijri
import com.deenora.app.data.Prayer
import com.deenora.app.data.QuranRepository
import com.deenora.app.data.SurahMeta
import com.deenora.app.data.TranslationMode
import com.deenora.app.data.UserPrefs
import com.deenora.app.ui.LocalContainer
import com.deenora.app.ui.Routes
import com.deenora.app.ui.formatCountdown
import com.deenora.app.ui.formatTime
import com.deenora.app.ui.formatWeekdayDate
import com.deenora.app.ui.prayerArabic
import com.deenora.app.ui.prayerName
import com.deenora.app.ui.shareText
import com.deenora.app.ui.components.ArchOutline
import com.deenora.app.ui.components.DCard
import com.deenora.app.ui.components.Glyph
import com.deenora.app.ui.components.Medallion
import com.deenora.app.ui.components.ProgressLine
import com.deenora.app.ui.components.SectionTitle
import com.deenora.app.ui.components.Tag
import com.deenora.app.ui.components.islamicPattern
import com.deenora.app.ui.components.pagePadding
import com.deenora.app.ui.theme.ArabicText
import com.deenora.app.ui.theme.Deenora
import com.deenora.app.ui.theme.LocalIsUrdu
import com.deenora.app.ui.theme.Palette
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime

@Composable
fun rememberNow(): ZonedDateTime {
    val now by produceState(ZonedDateTime.now()) {
        while (true) {
            delay(1000L - System.currentTimeMillis() % 1000L)
            value = ZonedDateTime.now()
        }
    }
    return now
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(prefs: UserPrefs, onNavigate: (String) -> Unit) {
    val container = LocalContainer.current
    val urdu = LocalIsUrdu.current
    val pad = pagePadding()
    val today = LocalDate.now()
    val dayIndex = today.dayOfYear

    val meta by produceState<List<SurahMeta>?>(null) { value = container.quran.meta().surahs }
    val ayahOfDay by produceState<Ayah?>(null, dayIndex) {
        val ref = QuranRepository.dailyAyahs[dayIndex % QuranRepository.dailyAyahs.size]
        value = container.quran.ayah(ref.surah, ref.ayah)
    }
    val duaOfDay by produceState<DuaItem?>(null, dayIndex) {
        val list = container.duas.category("daily")?.items.orEmpty()
        value = list.getOrNull(dayIndex % list.size.coerceAtLeast(1))
    }

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(minSize = 340.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = pad, vertical = 0.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalItemSpacing = 16.dp,
    ) {
        item(span = StaggeredGridItemSpan.FullLine) {
            Greeting(prefs, onLocation = { onNavigate(Routes.PRAYER) })
        }
        item(span = StaggeredGridItemSpan.FullLine) {
            NextPrayerHero(prefs, onOpen = { onNavigate(Routes.PRAYER) })
        }
        item(span = StaggeredGridItemSpan.FullLine) {
            QuickActions(onNavigate)
        }
        item {
            ContinueReadingCard(prefs, meta, onOpen = { s, a -> onNavigate(Routes.reader(s, a)) })
        }
        item {
            AyahOfDayCard(ayahOfDay, meta, prefs, urdu, onOpen = { s, a -> onNavigate(Routes.reader(s, a)) })
        }
        item {
            DuaOfDayCard(duaOfDay, urdu, onOpen = { onNavigate(Routes.duaCategory("daily")) })
        }
        item {
            HijriCard(prefs, urdu, onOpen = { onNavigate(Routes.CALENDAR) })
        }
        item(span = StaggeredGridItemSpan.FullLine) {
            Spacer(Modifier.navigationBarsPadding().height(16.dp))
        }
    }
}

@Composable
private fun Greeting(prefs: UserPrefs, onLocation: () -> Unit) {
    val urdu = LocalIsUrdu.current
    val today = LocalDate.now()
    val h = remember(today, prefs.hijriOffset) { runCatching { Hijri.of(today, prefs.hijriOffset) }.getOrNull() }
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 16.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("السَّلَامُ عَلَيْكُمْ", style = ArabicText.ornament(18f), color = Deenora.extras.gold)
            Text(stringResource(R.string.greeting), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            val hijriText = if (h != null) stringResource(R.string.hijri_date_fmt, h.day, Hijri.monthName(h.month, urdu), h.year) else ""
            Text(
                listOf(hijriText, formatWeekdayDate(today)).filter { it.isNotBlank() }.joinToString("  ·  "),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
            )
        }
        val loc = prefs.location
        Surface(
            onClick = onLocation,
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    loc?.name?.substringBefore(",") ?: stringResource(R.string.set_location_short),
                    style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 140.dp),
                )
            }
        }
    }
}

@Composable
private fun NextPrayerHero(prefs: UserPrefs, onOpen: () -> Unit) {
    val container = LocalContainer.current
    val now = rememberNow()
    val loc = prefs.location
    val status = remember(now.toEpochSecond(), prefs) { loc?.let { container.prayer.status(it, prefs, now) } }
    val today = remember(now.toLocalDate(), prefs) { loc?.let { container.prayer.times(it, container.prayer.today(it), prefs) } }
    val extras = Deenora.extras

    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(extras.heroBrush)
            .islamicPattern(extras.pattern, cell = 52.dp, alpha = 0.13f)
            .clickable(onClick = onOpen),
    ) {
        ArchOutline(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 18.dp, end = 18.dp)
                .size(width = 110.dp, height = 150.dp),
            extras.pattern.copy(alpha = 0.5f),
        )
        Column(Modifier.padding(22.dp)) {
            if (loc == null || status == null) {
                Text(stringResource(R.string.next_prayer).uppercase(), style = MaterialTheme.typography.labelMedium, color = extras.pattern)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.set_location_prompt), style = MaterialTheme.typography.titleLarge, color = extras.heroContent)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onOpen,
                    colors = ButtonDefaults.buttonColors(containerColor = Palette.Gold400, contentColor = Palette.Emerald950),
                    shape = RoundedCornerShape(50),
                ) { Text(stringResource(R.string.set_location)) }
                return@Column
            }
            Text(stringResource(R.string.next_prayer).uppercase(), style = MaterialTheme.typography.labelMedium, color = extras.pattern, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(prayerName(status.next.prayer), style = MaterialTheme.typography.displaySmall, color = extras.heroContent)
                Spacer(Modifier.width(12.dp))
                Text(prayerArabic(status.next.prayer), style = ArabicText.ornament(22f), color = extras.pattern, modifier = Modifier.padding(bottom = 4.dp))
            }
            Text(
                stringResource(R.string.at_time, formatTime(status.next.time)),
                style = MaterialTheme.typography.titleMedium, color = extras.heroMuted,
            )
            Spacer(Modifier.height(14.dp))
            val remaining = Duration.between(now, status.next.time)
            AnimatedContent(
                targetState = formatCountdown(remaining),
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                label = "countdown",
            ) { text ->
                Text(text, style = MaterialTheme.typography.headlineLarge, color = extras.heroContent, fontWeight = FontWeight.ExtraBold)
            }
            Text(stringResource(R.string.remaining), style = MaterialTheme.typography.bodySmall, color = extras.heroMuted)
            Spacer(Modifier.height(12.dp))
            ProgressLine(status.progress, Palette.Gold400, extras.heroContent.copy(alpha = 0.15f))
            if (today != null) {
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Prayer.obligatory.forEach { p ->
                        val isNext = p == status.next.prayer
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isNext) extras.heroContent.copy(alpha = 0.14f) else androidx.compose.ui.graphics.Color.Transparent)
                                .padding(vertical = 8.dp),
                        ) {
                            Text(
                                prayerName(p), style = MaterialTheme.typography.labelMedium,
                                color = if (isNext) extras.pattern else extras.heroMuted, maxLines = 1,
                            )
                            Text(
                                formatTime(today[p]), style = MaterialTheme.typography.labelLarge,
                                color = extras.heroContent, maxLines = 1, fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class QuickAction(val glyph: Glyph, val label: Int, val route: String)

@Composable
private fun QuickActions(onNavigate: (String) -> Unit) {
    val actions = listOf(
        QuickAction(Glyph.QURAN, R.string.nav_quran, Routes.QURAN),
        QuickAction(Glyph.KAABA, R.string.tool_qibla, Routes.QIBLA),
        QuickAction(Glyph.HANDS, R.string.tool_duas, Routes.DUAS),
        QuickAction(Glyph.BEADS, R.string.tool_tasbeeh, Routes.TASBEEH),
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        actions.forEach { a ->
            Surface(
                onClick = { onNavigate(a.route) },
                shape = MaterialTheme.shapes.large,
                color = if (Deenora.extras.isDark) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Deenora.extras.cardStroke, MaterialTheme.shapes.large),
            ) {
                Column(
                    Modifier.padding(vertical = 14.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Medallion(a.glyph, size = 46.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(a.label), style = MaterialTheme.typography.labelLarge,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun ContinueReadingCard(prefs: UserPrefs, meta: List<SurahMeta>?, onOpen: (Int, Int) -> Unit) {
    val last = prefs.lastRead
    val surah = meta?.getOrNull((last?.surah ?: 1) - 1)
    DCard(onClick = { onOpen(last?.surah ?: 1, last?.ayah ?: 1) }, modifier = Modifier.fillMaxWidth()) {
        SectionTitle(stringResource(if (last != null) R.string.continue_reading else R.string.start_reading))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(surah?.name ?: "Al-Faatiha", style = MaterialTheme.typography.titleLarge)
                Text(
                    if (last != null) stringResource(R.string.ayah_of_total, last.ayah, surah?.ayahs ?: 0) else (surah?.en ?: ""),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(surah?.ar ?: "", style = ArabicText.ornament(26f), color = MaterialTheme.colorScheme.primary)
        }
        if (last != null && surah != null) {
            Spacer(Modifier.height(14.dp))
            ProgressLine(
                last.ayah.toFloat() / surah.ayahs.coerceAtLeast(1),
                MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.surfaceContainerHigh,
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.open_reader), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f),
            )
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun AyahOfDayCard(ayah: Ayah?, meta: List<SurahMeta>?, prefs: UserPrefs, urdu: Boolean, onOpen: (Int, Int) -> Unit) {
    val context = LocalContext.current
    DCard(modifier = Modifier.fillMaxWidth()) {
        SectionTitle(stringResource(R.string.ayah_of_day), action = {
            if (ayah != null) {
                val surahName = meta?.getOrNull(ayah.surah - 1)?.name ?: ""
                val shareTitle = stringResource(R.string.share)
                IconButton(onClick = {
                    val tr = if (urdu) ayah.urdu else ayah.english
                    shareText(context, "${ayah.arabic}\n\n${tr.orEmpty()}\n\n— $surahName ${ayah.surah}:${ayah.number}", shareTitle)
                }) { Icon(Icons.Rounded.Share, stringResource(R.string.share), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        })
        if (ayah == null) {
            Box(Modifier.fillMaxWidth().height(120.dp))
            return@DCard
        }
        Text(
            ayah.arabic, style = ArabicText.quran(24f, 1.9f), color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        val showUrdu = when (prefs.translationMode) {
            TranslationMode.URDU -> true
            TranslationMode.ENGLISH -> false
            else -> urdu
        }
        Text(
            (if (showUrdu) ayah.urdu else ayah.english).orEmpty(),
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        val surahName = meta?.getOrNull(ayah.surah - 1)?.name ?: ""
        Tag("$surahName ${ayah.surah}:${ayah.number}", onClick = { onOpen(ayah.surah, ayah.number) })
    }
}

@Composable
private fun DuaOfDayCard(dua: DuaItem?, urdu: Boolean, onOpen: () -> Unit) {
    DCard(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
        SectionTitle(stringResource(R.string.dua_of_day))
        if (dua == null) {
            Box(Modifier.fillMaxWidth().height(100.dp))
            return@DCard
        }
        val note = if (urdu) dua.noteUr else dua.noteEn
        if (note.isNotBlank()) {
            Text(note, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(8.dp))
        }
        Text(
            dua.ar, style = ArabicText.dua(23f), textAlign = TextAlign.Right,
            modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (urdu && dua.ur.isNotBlank()) dua.ur else dua.en,
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Tag(dua.ref)
    }
}

@Composable
private fun HijriCard(prefs: UserPrefs, urdu: Boolean, onOpen: () -> Unit) {
    val today = LocalDate.now()
    val h = remember(today, prefs.hijriOffset) { runCatching { Hijri.of(today, prefs.hijriOffset) }.getOrNull() } ?: return
    val events = remember(h) {
        // Next upcoming event within the year.
        Hijri.events.firstOrNull { it.month > h.month || (it.month == h.month && it.day >= h.day) } ?: Hijri.events.first()
    }
    DCard(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.hijri_calendar), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.hijri_date_fmt, h.day, Hijri.monthName(h.month, urdu), h.year),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.next_event, if (urdu) events.ur else events.en),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(
                Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(Hijri.monthsAr[h.month - 1], style = ArabicText.ornament(14f), color = MaterialTheme.colorScheme.onPrimaryContainer, textAlign = TextAlign.Center)
            }
        }
    }
}
