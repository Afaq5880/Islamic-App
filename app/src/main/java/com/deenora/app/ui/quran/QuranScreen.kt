package com.deenora.app.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deenora.app.R
import com.deenora.app.data.Ayah
import com.deenora.app.data.AyahRef
import com.deenora.app.data.QuranMeta
import com.deenora.app.data.SurahMeta
import com.deenora.app.data.UserPrefs
import com.deenora.app.ui.LocalContainer
import com.deenora.app.ui.components.DeenoraTopBar
import com.deenora.app.ui.components.Octagram
import com.deenora.app.ui.components.Pill
import com.deenora.app.ui.components.StarNumber
import com.deenora.app.ui.components.Tag
import com.deenora.app.ui.components.WidthClass
import com.deenora.app.ui.components.islamicPattern
import com.deenora.app.ui.components.widthClass
import com.deenora.app.ui.theme.ArabicText
import com.deenora.app.ui.theme.Deenora

@Composable
fun QuranScreen(prefs: UserPrefs, onOpenReader: (Int, Int) -> Unit) {
    val wide = widthClass() == WidthClass.EXPANDED
    if (!wide) {
        QuranIndex(prefs, selectedSurah = null, onOpen = onOpenReader, modifier = Modifier.fillMaxSize())
        return
    }
    // Two-pane layout for tablets, foldables (unfolded) and desktop windows.
    var surah by rememberSaveable { mutableIntStateOf(prefs.lastRead?.surah ?: 1) }
    var ayah by rememberSaveable { mutableIntStateOf(prefs.lastRead?.ayah ?: 1) }
    var nonce by rememberSaveable { mutableIntStateOf(0) }
    Row(Modifier.fillMaxSize()) {
        QuranIndex(
            prefs, selectedSurah = surah,
            onOpen = { s, a -> surah = s; ayah = a; nonce++ },
            modifier = Modifier.width(380.dp).fillMaxHeight(),
        )
        VerticalDivider(color = Deenora.extras.cardStroke)
        Box(Modifier.weight(1f).fillMaxHeight()) {
            key(surah, nonce) {
                ReaderScreen(
                    prefs, surah = surah, startAyah = ayah, onBack = null,
                    onNavigateSurah = { surah = it; ayah = 1; nonce++ },
                )
            }
        }
    }
}

private enum class IndexTab { SURAH, JUZ, BOOKMARKS }

@Composable
private fun QuranIndex(prefs: UserPrefs, selectedSurah: Int?, onOpen: (Int, Int) -> Unit, modifier: Modifier) {
    val container = LocalContainer.current
    val meta by produceState<QuranMeta?>(null) { value = container.quran.meta() }
    var tab by rememberSaveable { mutableStateOf(IndexTab.SURAH) }
    var query by rememberSaveable { mutableStateOf("") }

    Column(modifier.background(MaterialTheme.colorScheme.background)) {
        DeenoraTopBar(title = stringResource(R.string.holy_quran)) {
            Text("القرآن الكريم", style = ArabicText.ornament(20f), color = Deenora.extras.gold, modifier = Modifier.padding(end = 14.dp))
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(stringResource(R.string.search_surah)) },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            trailingIcon = {
                if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, stringResource(R.string.cd_clear)) }
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Deenora.extras.cardStroke,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Pill(stringResource(R.string.tab_surah), tab == IndexTab.SURAH, { tab = IndexTab.SURAH })
            Pill(stringResource(R.string.tab_juz), tab == IndexTab.JUZ, { tab = IndexTab.JUZ })
            Pill(stringResource(R.string.tab_bookmarks), tab == IndexTab.BOOKMARKS, { tab = IndexTab.BOOKMARKS })
        }
        val m = meta ?: return@Column
        when (tab) {
            IndexTab.SURAH -> SurahList(m, prefs, query, selectedSurah, onOpen)
            IndexTab.JUZ -> JuzList(m, onOpen)
            IndexTab.BOOKMARKS -> BookmarkList(m, prefs, onOpen)
        }
    }
}

@Composable
private fun SurahList(meta: QuranMeta, prefs: UserPrefs, query: String, selected: Int?, onOpen: (Int, Int) -> Unit) {
    val filtered = remember(meta, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) meta.surahs
        else meta.surahs.filter {
            it.name.lowercase().contains(q) || it.en.lowercase().contains(q) || it.n.toString() == q || it.ar.contains(q)
        }
    }
    LazyColumn(contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp)) {
        val last = prefs.lastRead
        if (last != null && query.isBlank()) {
            item(key = "continue") {
                ContinueBanner(meta.surah(last.surah), last, onOpen)
            }
        }
        items(filtered, key = { it.n }) { s ->
            SurahRow(s, selected = selected == s.n, onClick = { onOpen(s.n, 1) })
        }
        item { Spacer(Modifier.navigationBarsPadding()) }
    }
}

@Composable
private fun ContinueBanner(s: SurahMeta, ref: AyahRef, onOpen: (Int, Int) -> Unit) {
    val extras = Deenora.extras
    Surface(
        onClick = { onOpen(ref.surah, ref.ayah) },
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
    ) {
        Box(Modifier.background(extras.heroBrush).islamicPattern(extras.pattern, cell = 40.dp, alpha = 0.12f)) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.continue_reading), style = MaterialTheme.typography.labelMedium, color = extras.pattern)
                    Text(s.name, style = MaterialTheme.typography.titleLarge, color = extras.heroContent)
                    Text(stringResource(R.string.ayah_of_total, ref.ayah, s.ayahs), style = MaterialTheme.typography.bodySmall, color = extras.heroMuted)
                }
                Text(s.ar, style = ArabicText.ornament(24f), color = extras.pattern)
            }
        }
    }
}

@Composable
private fun SurahRow(s: SurahMeta, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            StarNumber(s.n, size = 42.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(s.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    stringResource(
                        R.string.surah_subtitle, s.en,
                        stringResource(if (s.isMeccan) R.string.meccan else R.string.medinan), s.ayahs,
                    ),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(s.ar, style = ArabicText.ornament(21f), color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.End)
        }
    }
}

@Composable
private fun JuzList(meta: QuranMeta, onOpen: (Int, Int) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp)) {
        items(meta.juzs, key = { it.juz }) { j ->
            val start = meta.surah(j.s)
            Surface(onClick = { onOpen(j.s, j.a) }, shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.background) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    StarNumber(j.juz, size = 42.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.juz_n, j.juz), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(R.string.juz_starts, start.name, j.a),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(start.ar, style = ArabicText.ornament(18f), color = MaterialTheme.colorScheme.primary)
                }
            }
            HorizontalDivider(color = Deenora.extras.cardStroke, modifier = Modifier.padding(start = 66.dp))
        }
        item { Spacer(Modifier.navigationBarsPadding()) }
    }
}

@Composable
private fun BookmarkList(meta: QuranMeta, prefs: UserPrefs, onOpen: (Int, Int) -> Unit) {
    val container = LocalContainer.current
    val refs = remember(prefs.bookmarks) {
        prefs.bookmarks.mapNotNull { AyahRef.parse(it) }.sortedWith(compareBy({ it.surah }, { it.ayah }))
    }
    val ayahs by produceState(emptyList<Ayah>(), refs) {
        value = refs.mapNotNull { container.quran.ayah(it.surah, it.ayah, english = false, urdu = false) }
    }
    if (refs.isEmpty()) {
        EmptyState(stringResource(R.string.no_bookmarks), stringResource(R.string.no_bookmarks_hint))
        return
    }
    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(ayahs, key = { it.ref.key }) { a ->
            val s = meta.surah(a.surah)
            Surface(
                onClick = { onOpen(a.surah, a.number) },
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bookmark, null, tint = Deenora.extras.gold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("${s.name} · ${a.surah}:${a.number}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Tag(s.ar)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        a.arabic, style = ArabicText.quran(21f, 1.8f), maxLines = 2, overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        item { Spacer(Modifier.navigationBarsPadding()) }
    }
}

@Composable
fun EmptyState(title: String, body: String, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Octagram(Modifier.size(56.dp), Deenora.extras.gold, strokeWidth = 2.dp)
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}
