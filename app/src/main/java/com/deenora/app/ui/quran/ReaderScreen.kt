package com.deenora.app.ui.quran

import android.app.Activity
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowCompat
import com.deenora.app.R
import com.deenora.app.data.Ayah
import com.deenora.app.data.Keys
import com.deenora.app.data.QuranMeta
import com.deenora.app.data.ReaderTheme
import com.deenora.app.data.SurahMeta
import com.deenora.app.data.TranslationMode
import com.deenora.app.data.UserPrefs
import com.deenora.app.ui.LocalContainer
import com.deenora.app.ui.copyToClipboard
import com.deenora.app.ui.reportContentError
import com.deenora.app.ui.shareText
import com.deenora.app.ui.components.ArchOutline
import com.deenora.app.ui.components.DeenoraTopBar
import com.deenora.app.ui.components.OrnamentDivider
import com.deenora.app.ui.components.Pill
import com.deenora.app.ui.components.StarNumber
import com.deenora.app.ui.components.Tag
import com.deenora.app.ui.components.islamicPattern
import com.deenora.app.ui.components.pagePadding
import com.deenora.app.ui.theme.ArabicText
import com.deenora.app.ui.theme.Deenora
import com.deenora.app.ui.theme.Jakarta
import com.deenora.app.ui.theme.LocalIsUrdu
import com.deenora.app.ui.theme.Nastaliq
import com.deenora.app.ui.theme.Palette
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private data class ReaderColors(val bg: Color, val ink: Color, val muted: Color, val accent: Color, val card: Color, val lightBars: Boolean)

@Composable
private fun readerColors(theme: ReaderTheme): ReaderColors {
    val cs = MaterialTheme.colorScheme
    val extras = Deenora.extras
    return when (theme) {
        ReaderTheme.DEFAULT -> ReaderColors(cs.background, cs.onSurface, cs.onSurfaceVariant, extras.gold, cs.surfaceContainerLow, !extras.isDark)
        ReaderTheme.SEPIA -> ReaderColors(Palette.SepiaBg, Palette.SepiaInk, Palette.SepiaMuted, Palette.Gold700, Color(0xFFEDE2CA), true)
        ReaderTheme.NIGHT -> ReaderColors(Palette.ReadNightBg, Palette.ReadNightInk, Palette.ReadNightMuted, Palette.Gold300.copy(alpha = 0.8f), Color(0xFF121816), false)
    }
}

/** (showEnglish, showUrdu) for the chosen translation mode. */
private fun translationFlags(mode: TranslationMode, urduUi: Boolean): Pair<Boolean, Boolean> = when (mode) {
    TranslationMode.AUTO -> if (urduUi) false to true else true to false
    TranslationMode.ENGLISH -> true to false
    TranslationMode.URDU -> false to true
    TranslationMode.BOTH -> true to true
    TranslationMode.NONE -> false to false
}

@Composable
fun ReaderScreen(
    prefs: UserPrefs,
    surah: Int,
    startAyah: Int,
    onBack: (() -> Unit)?,
    onNavigateSurah: (Int) -> Unit,
) {
    val container = LocalContainer.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val urduUi = LocalIsUrdu.current
    val (showEn, showUr) = translationFlags(prefs.translationMode, urduUi)
    val colors = readerColors(prefs.readerTheme)

    val meta by produceState<QuranMeta?>(null) { value = container.quran.meta() }
    val ayahs by produceState<List<Ayah>?>(null, surah, showEn, showUr) {
        value = container.quran.ayahs(surah, showEn, showUr)
    }
    val bismillah by produceState("") { value = container.quran.bismillah() }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    // Keep status-bar icons readable on the sepia / night reading themes.
    val view = LocalView.current
    DisposableEffect(colors.lightBars) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val before = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = colors.lightBars
        onDispose { if (before != null) controller?.isAppearanceLightStatusBars = before }
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = if (startAyah <= 1) 0 else startAyah)

    // Remember the last-read position (Blueprint §3: continue reading).
    LaunchedEffect(surah, ayahs != null) {
        if (ayahs == null) return@LaunchedEffect
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collectLatest { idx ->
                delay(800)
                val total = ayahs?.size ?: return@collectLatest
                val ayah = idx.coerceIn(1, total)
                container.settings.setLastRead(com.deenora.app.data.AyahRef(surah, ayah))
            }
    }

    val s = meta?.surah(surah)
    Column(Modifier.fillMaxSize().background(colors.bg)) {
        DeenoraTopBar(
            title = s?.name ?: "",
            subtitle = s?.let { stringResource(R.string.surah_subtitle, it.en, stringResource(if (it.isMeccan) R.string.meccan else R.string.medinan), it.ayahs) },
            onBack = onBack,
            contentColor = colors.ink,
        ) {
            IconButton(onClick = { showSettings = true }) {
                Icon(Icons.Rounded.TextFields, stringResource(R.string.display_settings), tint = colors.ink)
            }
        }
        val list = ayahs
        if (list == null || s == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = colors.accent) }
            return@Column
        }
        val pad = pagePadding()
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                state = listState,
                modifier = Modifier.widthIn(max = 860.dp).fillMaxSize(),
                contentPadding = PaddingValues(start = pad, end = pad, bottom = 24.dp),
            ) {
                item(key = "header") { SurahHeader(s, bismillah, colors) }
                items(list, key = { it.number }) { a ->
                    AyahItem(
                        ayah = a,
                        prefs = prefs,
                        colors = colors,
                        bookmarked = a.ref.key in prefs.bookmarks,
                        onBookmark = { scope.launch { container.settings.toggleInSet(Keys.BOOKMARKS, a.ref.key) } },
                        onCopy = {
                            copyToClipboard(context, "ayah", "${a.arabic}\n\n${listOfNotNull(a.english, a.urdu).joinToString("\n\n")}\n— ${s.name} ${a.surah}:${a.number}")
                        },
                        onShare = { title ->
                            shareText(context, "${a.arabic}\n\n${listOfNotNull(a.english, a.urdu).joinToString("\n\n")}\n— ${s.name} ${a.surah}:${a.number}", title)
                        },
                        onReport = { subject ->
                            reportContentError(context, subject, "Surah ${a.surah}, Ayah ${a.number}\n\nDescribe the issue:\n")
                        },
                    )
                }
                item(key = "footer") {
                    SurahFooter(surah, colors, onNavigateSurah)
                    Spacer(Modifier.navigationBarsPadding())
                }
            }
        }
    }

    if (showSettings) {
        ReaderSettingsDialog(prefs, onDismiss = { showSettings = false })
    }
}

@Composable
private fun SurahHeader(s: SurahMeta, bismillah: String, colors: ReaderColors) {
    val extras = Deenora.extras
    Column(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(extras.heroBrush, RoundedCornerShape(28.dp))
                .islamicPattern(extras.pattern, cell = 44.dp, alpha = 0.12f),
            contentAlignment = Alignment.Center,
        ) {
            ArchOutline(Modifier.size(width = 170.dp, height = 150.dp).padding(top = 14.dp), extras.pattern.copy(alpha = 0.55f))
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 26.dp, horizontal = 16.dp)) {
                Text("سُورَةُ " + s.ar, style = ArabicText.ornament(30f), color = extras.pattern, textAlign = TextAlign.Center)
                Spacer(Modifier.height(4.dp))
                Text(s.name, style = MaterialTheme.typography.titleLarge, color = extras.heroContent)
                Text(s.en, style = MaterialTheme.typography.bodyMedium, color = extras.heroMuted)
                Spacer(Modifier.height(10.dp))
                Text(
                    stringResource(
                        R.string.surah_meta_line,
                        stringResource(if (s.isMeccan) R.string.meccan else R.string.medinan), s.ayahs, s.juz,
                    ),
                    style = MaterialTheme.typography.labelMedium, color = extras.heroMuted,
                )
            }
        }
        // Bismillah precedes every surah except At-Tawbah (9); in Al-Fatihah it is ayah 1 itself.
        if (s.n != 1 && s.n != 9 && bismillah.isNotBlank()) {
            Spacer(Modifier.height(22.dp))
            Text(bismillah, style = ArabicText.quran(28f, 1.8f), color = colors.ink, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            OrnamentDivider(color = colors.accent)
        }
    }
}

@Composable
private fun AyahItem(
    ayah: Ayah,
    prefs: UserPrefs,
    colors: ReaderColors,
    bookmarked: Boolean,
    onBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShare: (String) -> Unit,
    onReport: (String) -> Unit,
) {
    val shareTitle = stringResource(R.string.share)
    val reportSubject = stringResource(R.string.report_subject)
    Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(colors.card, RoundedCornerShape(50))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StarNumber(ayah.number, size = 36.dp, color = colors.accent, textColor = colors.ink)
            if (ayah.sajda) {
                Spacer(Modifier.width(8.dp))
                Tag(stringResource(R.string.sajdah), color = colors.accent)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onBookmark) {
                Icon(
                    if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    stringResource(if (bookmarked) R.string.remove_bookmark else R.string.add_bookmark),
                    tint = if (bookmarked) colors.accent else colors.muted,
                )
            }
            IconButton(onClick = onCopy) { Icon(Icons.Rounded.ContentCopy, stringResource(R.string.copy), tint = colors.muted) }
            IconButton(onClick = { onShare(shareTitle) }) { Icon(Icons.Rounded.Share, shareTitle, tint = colors.muted) }
            IconButton(onClick = { onReport(reportSubject) }) { Icon(Icons.Rounded.Flag, stringResource(R.string.report_error), tint = colors.muted) }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            ayah.arabic,
            style = ArabicText.quran(prefs.arabicSize, prefs.arabicLineHeight),
            color = colors.ink,
            textAlign = TextAlign.Right,
            modifier = Modifier.fillMaxWidth(),
        )
        val trSize = prefs.translationSize
        if (!ayah.english.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                ayah.english,
                style = TextStyle(fontFamily = Jakarta, fontSize = trSize.sp, lineHeight = (trSize * 1.6f).sp, textDirection = TextDirection.Ltr),
                color = colors.muted,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (!ayah.urdu.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                ayah.urdu,
                style = TextStyle(fontFamily = Nastaliq, fontSize = (trSize + 2).sp, lineHeight = ((trSize + 2) * 2.2f).sp, textDirection = TextDirection.Rtl),
                color = colors.muted,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SurahFooter(surah: Int, colors: ReaderColors, onNavigateSurah: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        OrnamentDivider(color = colors.accent)
        Text(stringResource(R.string.end_of_surah), style = MaterialTheme.typography.labelLarge, color = colors.muted, modifier = Modifier.padding(vertical = 12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (surah > 1) {
                OutlinedButton(onClick = { onNavigateSurah(surah - 1) }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.previous_surah), color = colors.ink)
                }
            }
            if (surah < 114) {
                OutlinedButton(onClick = { onNavigateSurah(surah + 1) }) {
                    Text(stringResource(R.string.next_surah), color = colors.ink)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReaderSettingsDialog(prefs: UserPrefs, onDismiss: () -> Unit) {
    val container = LocalContainer.current
    val scope = rememberCoroutineScope()
    var arSize by remember { mutableStateOf(prefs.arabicSize) }
    var arLine by remember { mutableStateOf(prefs.arabicLineHeight) }
    var trSize by remember { mutableStateOf(prefs.translationSize) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.border(1.dp, Deenora.extras.cardStroke, RoundedCornerShape(28.dp))) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp)) {
                Text(stringResource(R.string.display_settings), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                Text(
                    "بِسْمِ اللَّهِ", style = ArabicText.quran(arSize, arLine), textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                LabeledSlider(stringResource(R.string.arabic_size), arSize, 20f..48f, { arSize = it }) {
                    scope.launch { container.settings.set(Keys.AR_SIZE, arSize) }
                }
                LabeledSlider(stringResource(R.string.line_spacing), arLine, 1.5f..2.8f, { arLine = it }) {
                    scope.launch { container.settings.set(Keys.AR_LINE, arLine) }
                }
                LabeledSlider(stringResource(R.string.translation_size), trSize, 12f..24f, { trSize = it }) {
                    scope.launch { container.settings.set(Keys.TR_SIZE, trSize) }
                }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.translation), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        TranslationMode.AUTO to R.string.tr_auto,
                        TranslationMode.ENGLISH to R.string.tr_english,
                        TranslationMode.URDU to R.string.tr_urdu,
                        TranslationMode.BOTH to R.string.tr_both,
                        TranslationMode.NONE to R.string.tr_none,
                    ).forEach { (mode, label) ->
                        Pill(stringResource(label), prefs.translationMode == mode, {
                            scope.launch { container.settings.set(Keys.TR_MODE, mode.name) }
                        })
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.reading_theme), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        ReaderTheme.DEFAULT to R.string.theme_default,
                        ReaderTheme.SEPIA to R.string.theme_sepia,
                        ReaderTheme.NIGHT to R.string.theme_night,
                    ).forEach { (t, label) ->
                        Pill(stringResource(label), prefs.readerTheme == t, {
                            scope.launch { container.settings.set(Keys.READER_THEME, t.name) }
                        })
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.quran_source_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.done), fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun LabeledSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit, onDone: () -> Unit) {
    Column(Modifier.padding(top = 12.dp)) {
        Row {
            Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Text(String.format(java.util.Locale.US, "%.1f", value), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Slider(
            value = value, onValueChange = onChange, valueRange = range, onValueChangeFinished = onDone,
            colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary),
        )
    }
}
