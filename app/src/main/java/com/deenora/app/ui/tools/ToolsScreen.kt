package com.deenora.app.ui.tools

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deenora.app.R
import com.deenora.app.data.UserPrefs
import com.deenora.app.ui.LocalContainer
import com.deenora.app.ui.Routes
import com.deenora.app.ui.components.ArchOutline
import com.deenora.app.ui.components.DCard
import com.deenora.app.ui.components.DeenoraTopBar
import com.deenora.app.ui.components.Glyph
import com.deenora.app.ui.components.Medallion
import com.deenora.app.ui.components.islamicPattern
import com.deenora.app.ui.components.pagePadding
import com.deenora.app.ui.formatTime
import com.deenora.app.ui.home.rememberNow
import com.deenora.app.ui.prayerArabic
import com.deenora.app.ui.prayerName
import com.deenora.app.ui.theme.ArabicText
import com.deenora.app.ui.theme.Deenora

private data class Tool(val glyph: Glyph, val title: Int, val subtitle: Int, val route: String)

private val tools = listOf(
    Tool(Glyph.MOSQUE, R.string.tool_prayer, R.string.tool_prayer_sub, Routes.PRAYER),
    Tool(Glyph.KAABA, R.string.tool_qibla, R.string.tool_qibla_sub, Routes.QIBLA),
    Tool(Glyph.BEADS, R.string.tool_tasbeeh, R.string.tool_tasbeeh_sub, Routes.TASBEEH),
    Tool(Glyph.HANDS, R.string.tool_duas, R.string.tool_duas_sub, Routes.DUAS),
    Tool(Glyph.CALENDAR, R.string.hijri_calendar, R.string.tool_calendar_sub, Routes.CALENDAR),
    Tool(Glyph.LANTERN, R.string.tool_ramadan, R.string.tool_ramadan_sub, Routes.RAMADAN),
)

@Composable
fun ToolsScreen(prefs: UserPrefs, onNavigate: (String) -> Unit) {
    val pad = pagePadding()
    Column(Modifier.fillMaxSize()) {
        DeenoraTopBar(title = stringResource(R.string.nav_tools), subtitle = stringResource(R.string.tools_subtitle))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 168.dp),
            contentPadding = PaddingValues(start = pad, end = pad, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { PrayerStrip(prefs, onClick = { onNavigate(Routes.PRAYER) }) }
            items(tools, key = { it.route }) { t ->
                DCard(onClick = { onNavigate(t.route) }, modifier = Modifier.fillMaxWidth().heightIn(min = 156.dp)) {
                    Medallion(t.glyph, size = 52.dp)
                    Spacer(Modifier.height(14.dp))
                    Text(stringResource(t.title), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        stringResource(t.subtitle), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
private fun PrayerStrip(prefs: UserPrefs, onClick: () -> Unit) {
    val container = LocalContainer.current
    val now = rememberNow()
    val loc = prefs.location
    val status = remember(now.toEpochSecond() / 30, prefs) { loc?.let { container.prayer.status(it, prefs, now) } }
    val extras = Deenora.extras
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(extras.heroBrush)
            .islamicPattern(extras.pattern, cell = 46.dp, alpha = 0.12f)
            .clickable(onClick = onClick),
    ) {
        ArchOutline(
            Modifier.align(Alignment.CenterEnd).padding(end = 20.dp, top = 10.dp).width(70.dp).height(96.dp),
            extras.pattern.copy(alpha = 0.5f),
        )
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.next_prayer), style = MaterialTheme.typography.labelMedium, color = extras.pattern)
                if (status != null) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(prayerName(status.next.prayer), style = MaterialTheme.typography.headlineSmall, color = extras.heroContent)
                        Spacer(Modifier.width(10.dp))
                        Text(prayerArabic(status.next.prayer), style = ArabicText.ornament(18f), color = extras.pattern)
                    }
                    Text(stringResource(R.string.at_time, formatTime(status.next.time)), style = MaterialTheme.typography.bodyMedium, color = extras.heroMuted)
                } else {
                    Text(stringResource(R.string.set_location_prompt), style = MaterialTheme.typography.titleMedium, color = extras.heroContent)
                }
            }
            Spacer(Modifier.width(96.dp))
        }
    }
}
