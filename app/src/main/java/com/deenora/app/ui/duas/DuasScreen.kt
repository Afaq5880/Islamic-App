package com.deenora.app.ui.duas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deenora.app.R
import com.deenora.app.data.DuaCategory
import com.deenora.app.data.DuaItem
import com.deenora.app.data.Keys
import com.deenora.app.data.UserPrefs
import com.deenora.app.ui.LocalContainer
import com.deenora.app.ui.components.DCard
import com.deenora.app.ui.components.DeenoraTopBar
import com.deenora.app.ui.components.Glyph
import com.deenora.app.ui.components.Medallion
import com.deenora.app.ui.components.Tag
import com.deenora.app.ui.components.pagePadding
import com.deenora.app.ui.copyToClipboard
import com.deenora.app.ui.reportContentError
import com.deenora.app.ui.shareText
import com.deenora.app.ui.theme.ArabicText
import com.deenora.app.ui.theme.Deenora
import com.deenora.app.ui.theme.LocalIsUrdu
import kotlinx.coroutines.launch

@Composable
fun DuasScreen(onBack: () -> Unit, onOpen: (String) -> Unit) {
    val container = LocalContainer.current
    val urdu = LocalIsUrdu.current
    val cats by produceState<List<DuaCategory>?>(null) { value = container.duas.categories() }
    val pad = pagePadding()
    Column(Modifier.fillMaxSize()) {
        DeenoraTopBar(title = stringResource(R.string.tool_duas), subtitle = stringResource(R.string.duas_subtitle), onBack = onBack)
        val list = cats
        if (list == null) {
            Loading()
            return@Column
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 180.dp),
            contentPadding = PaddingValues(start = pad, end = pad, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(list, key = { it.id }) { c ->
                DCard(onClick = { onOpen(c.id) }, modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp)) {
                    Medallion(Glyph.fromName(c.glyph), size = 50.dp)
                    Spacer(Modifier.height(14.dp))
                    Text(if (urdu) c.ur else c.en, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(
                        stringResource(R.string.n_duas, c.items.size), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    stringResource(R.string.duas_source_note), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp).navigationBarsPadding(),
                )
            }
        }
    }
}

@Composable
private fun Loading() {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun DuaCategoryScreen(prefs: UserPrefs, categoryId: String, onBack: () -> Unit) {
    val container = LocalContainer.current
    val urdu = LocalIsUrdu.current
    val cat by produceState<DuaCategory?>(null, categoryId) { value = container.duas.category(categoryId) }
    val pad = pagePadding()
    Column(Modifier.fillMaxSize()) {
        val c = cat
        DeenoraTopBar(
            title = c?.let { if (urdu) it.ur else it.en } ?: "",
            subtitle = c?.let { stringResource(R.string.n_duas, it.items.size) },
            onBack = onBack,
        )
        if (c == null) {
            Loading()
            return@Column
        }
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(minSize = 420.dp),
            contentPadding = PaddingValues(start = pad, end = pad, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalItemSpacing = 16.dp,
            modifier = Modifier.fillMaxSize(),
        ) {
            items(c.items, key = { it.id }) { d ->
                DuaCard(d, saved = d.id in prefs.savedDuas)
            }
            item(span = StaggeredGridItemSpan.FullLine) { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
fun DuaCard(d: DuaItem, saved: Boolean) {
    val container = LocalContainer.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val urdu = LocalIsUrdu.current
    var showVirtue by rememberSaveable(d.id) { mutableStateOf(false) }
    val shareTitle = stringResource(R.string.share)
    val reportSubject = stringResource(R.string.report_subject)
    val translation = if (urdu && d.ur.isNotBlank()) d.ur else d.en
    val shareBody = listOf(d.ar, d.tr, translation, "— ${d.ref}").filter { it.isNotBlank() }.joinToString("\n\n")

    DCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val note = if (urdu) d.noteUr else d.noteEn
            Text(
                note.ifBlank { " " }, style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f),
            )
            if (d.count > 1) Tag(stringResource(R.string.times_n, d.count))
        }
        Spacer(Modifier.height(12.dp))
        Text(
            d.ar, style = ArabicText.dua(24f), textAlign = TextAlign.Right,
            color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth(),
        )
        if (d.tr.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(d.tr, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.primary)
        }
        if (translation.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(translation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (urdu && d.ur.isBlank()) {
                Text(stringResource(R.string.urdu_pending), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
            }
        }
        if (d.virtue.isNotBlank()) {
            AnimatedVisibility(showVirtue) {
                Text(
                    d.virtue, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (d.ref.isNotBlank()) Tag(d.ref, modifier = Modifier.weight(1f, fill = false))
            Spacer(Modifier.weight(1f))
            if (d.virtue.isNotBlank()) {
                IconButton(onClick = { showVirtue = !showVirtue }) {
                    Icon(if (showVirtue) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, stringResource(R.string.virtue))
                }
            }
            IconButton(onClick = { scope.launch { container.settings.toggleInSet(Keys.SAVED_DUAS, d.id) } }) {
                Icon(
                    if (saved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    stringResource(if (saved) R.string.unsave else R.string.save),
                    tint = if (saved) Deenora.extras.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = { copyToClipboard(context, "dua", shareBody) }) {
                Icon(Icons.Rounded.ContentCopy, stringResource(R.string.copy), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { shareText(context, shareBody, shareTitle) }) {
                Icon(Icons.Rounded.Share, shareTitle, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { reportContentError(context, reportSubject, "Dua: ${d.id} (${d.ref})\n\nDescribe the issue:\n") }) {
                Icon(Icons.Rounded.Flag, stringResource(R.string.report_error), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
