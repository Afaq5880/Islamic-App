package com.deenora.app.ui.profile

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.deenora.app.BuildConfig
import com.deenora.app.R
import com.deenora.app.data.Ayah
import com.deenora.app.data.AyahRef
import com.deenora.app.data.DuaItem
import com.deenora.app.data.Keys
import com.deenora.app.data.QuranMeta
import com.deenora.app.data.ThemeMode
import com.deenora.app.data.TranslationMode
import com.deenora.app.data.UserPrefs
import com.deenora.app.notify.Notifications
import com.deenora.app.ui.LocalContainer
import com.deenora.app.ui.Routes
import com.deenora.app.ui.SUPPORT_EMAIL
import com.deenora.app.ui.components.Centered
import com.deenora.app.ui.components.DCard
import com.deenora.app.ui.components.DeenoraDialog
import com.deenora.app.ui.components.DeenoraTopBar
import com.deenora.app.ui.components.LocationChooser
import com.deenora.app.ui.components.Octagram
import com.deenora.app.ui.components.OrnamentDivider
import com.deenora.app.ui.components.Pill
import com.deenora.app.ui.components.PrayerCalcSettings
import com.deenora.app.ui.components.SectionTitle
import com.deenora.app.ui.components.SettingRow
import com.deenora.app.ui.components.SettingsGroup
import com.deenora.app.ui.components.StarNumber
import com.deenora.app.ui.components.SwitchRow
import com.deenora.app.ui.components.Tag
import com.deenora.app.ui.components.WidthClass
import com.deenora.app.ui.components.islamicPattern
import com.deenora.app.ui.components.pagePadding
import com.deenora.app.ui.components.widthClass
import com.deenora.app.ui.duas.DuaCard
import com.deenora.app.ui.methodName
import com.deenora.app.ui.quran.EmptyState
import com.deenora.app.ui.reportContentError
import com.deenora.app.ui.theme.ArabicText
import com.deenora.app.ui.theme.Deenora
import com.deenora.app.ui.theme.LocalIsUrdu
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(prefs: UserPrefs, onNavigate: (String) -> Unit) {
    val container = LocalContainer.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val urdu = LocalIsUrdu.current
    val pad = pagePadding()
    val wide = widthClass() != WidthClass.COMPACT

    var showLocation by rememberSaveable { mutableStateOf(false) }
    var showCalc by rememberSaveable { mutableStateOf(false) }
    var showLanguage by rememberSaveable { mutableStateOf(false) }
    var showDelete by rememberSaveable { mutableStateOf(false) }
    var quietPicker by rememberSaveable { mutableStateOf(0) } // 0 none, 1 start, 2 end

    fun setAdhkar(on: Boolean) = scope.launch {
        container.settings.set(Keys.ADHKAR_REMINDERS, on)
        container.scheduler.reschedule()
    }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) setAdhkar(true)
    }

    val reportSubject = stringResource(R.string.report_subject)

    val leftColumn: @Composable () -> Unit = {
        SettingsGroup(stringResource(R.string.saved)) {
            SettingRow(
                stringResource(R.string.saved_items), subtitle = stringResource(R.string.saved_counts, prefs.bookmarks.size, prefs.savedDuas.size),
                icon = Icons.Rounded.Bookmark, onClick = { onNavigate(Routes.SAVED) },
            )
        }
        Spacer(Modifier.height(16.dp))
        SettingsGroup(stringResource(R.string.appearance)) {
            SettingRow(
                stringResource(R.string.language), subtitle = if (urdu) "اردو" else "English",
                icon = Icons.Rounded.Language, onClick = { showLanguage = true },
            )
            Column(Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                Text(stringResource(R.string.theme), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple(ThemeMode.SYSTEM, R.string.theme_system, Icons.Rounded.Tune),
                        Triple(ThemeMode.LIGHT, R.string.theme_light, Icons.Rounded.WbSunny),
                        Triple(ThemeMode.DARK, R.string.theme_dark, Icons.Rounded.DarkMode),
                    ).forEach { (mode, label, icon) ->
                        Pill(stringResource(label), prefs.theme == mode, {
                            scope.launch { container.settings.set(Keys.THEME, mode.name) }
                        }, leading = icon)
                    }
                }
            }
            Column(Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                Text(stringResource(R.string.translation), style = MaterialTheme.typography.bodyLarge)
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
            }
        }
        Spacer(Modifier.height(16.dp))
        SettingsGroup(stringResource(R.string.prayer_settings)) {
            SettingRow(
                stringResource(R.string.location), subtitle = prefs.location?.name ?: stringResource(R.string.not_set),
                icon = Icons.Rounded.LocationOn, onClick = { showLocation = true },
            )
            SettingRow(
                stringResource(R.string.calc_title), subtitle = methodName(prefs.method),
                icon = Icons.Rounded.Tune, onClick = { showCalc = true },
            )
            SettingRow(
                stringResource(R.string.hijri_adjust),
                subtitle = stringResource(R.string.days_offset, if (prefs.hijriOffset > 0) "+${prefs.hijriOffset}" else prefs.hijriOffset.toString()),
                icon = Icons.Rounded.CalendarMonth, onClick = { onNavigate(Routes.CALENDAR) },
            )
        }
    }

    val rightColumn: @Composable () -> Unit = {
        SettingsGroup(stringResource(R.string.notifications)) {
            SettingRow(
                stringResource(R.string.prayer_alerts),
                subtitle = stringResource(if (prefs.alertsEnabled) R.string.on else R.string.off),
                icon = Icons.Rounded.Notifications, onClick = { onNavigate(Routes.PRAYER) },
            )
            SwitchRow(
                stringResource(R.string.adhkar_reminders), checked = prefs.adhkarReminders,
                subtitle = stringResource(R.string.adhkar_reminders_sub), icon = Icons.Rounded.WbSunny,
                onChange = { on ->
                    if (on && Build.VERSION.SDK_INT >= 33 && !Notifications.canPost(context)) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else setAdhkar(on)
                },
            )
            SwitchRow(
                stringResource(R.string.quiet_hours), checked = prefs.quietEnabled,
                subtitle = stringResource(R.string.quiet_hours_sub), icon = Icons.Rounded.Bedtime,
                onChange = { on -> scope.launch { container.settings.set(Keys.QUIET, on) } },
            )
            if (prefs.quietEnabled) {
                SettingRow(stringResource(R.string.quiet_from), subtitle = hhmm(prefs.quietStartMin), onClick = { quietPicker = 1 })
                SettingRow(stringResource(R.string.quiet_to), subtitle = hhmm(prefs.quietEndMin), onClick = { quietPicker = 2 })
            }
        }
        Spacer(Modifier.height(16.dp))
        SettingsGroup(stringResource(R.string.privacy_data)) {
            Text(
                stringResource(R.string.privacy_summary), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            )
            SettingRow(
                stringResource(R.string.delete_data), subtitle = stringResource(R.string.delete_data_sub),
                icon = Icons.Rounded.DeleteOutline, onClick = { showDelete = true },
            )
        }
        Spacer(Modifier.height(16.dp))
        SettingsGroup(stringResource(R.string.about)) {
            SettingRow(stringResource(R.string.about_sources), icon = Icons.Rounded.Info, onClick = { onNavigate(Routes.ABOUT) })
            SettingRow(
                stringResource(R.string.report_error), subtitle = SUPPORT_EMAIL, icon = Icons.Rounded.Flag,
                onClick = { reportContentError(context, reportSubject, "") },
            )
            SettingRow(stringResource(R.string.version), subtitle = BuildConfig.VERSION_NAME, icon = Icons.Rounded.Shield, trailing = {})
        }
    }

    Column(Modifier.fillMaxSize()) {
        DeenoraTopBar(title = stringResource(R.string.nav_profile))
        Centered(maxWidth = if (wide) 1100.dp else 680.dp) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = pad)) {
                ProfileHero()
                Spacer(Modifier.height(16.dp))
                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        Column(Modifier.weight(1f)) { leftColumn() }
                        Column(Modifier.weight(1f)) { rightColumn() }
                    }
                } else {
                    leftColumn()
                    Spacer(Modifier.height(16.dp))
                    rightColumn()
                }
                Spacer(Modifier.height(20.dp))
                OrnamentDivider(Modifier.fillMaxWidth())
                Text(
                    stringResource(R.string.scholar_note), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                )
                Spacer(Modifier.navigationBarsPadding().height(16.dp))
            }
        }
    }

    if (showLocation) {
        DeenoraDialog(stringResource(R.string.set_location), onDismiss = { showLocation = false }) {
            LocationChooser(prefs, Modifier.fillMaxWidth(), onDone = { showLocation = false })
        }
    }
    if (showCalc) {
        DeenoraDialog(stringResource(R.string.calc_title), onDismiss = { showCalc = false }) { PrayerCalcSettings(prefs) }
    }
    if (showLanguage) {
        DeenoraDialog(stringResource(R.string.language), onDismiss = { showLanguage = false }) {
            SettingRow("English", subtitle = "Interface in English", onClick = {
                showLanguage = false
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
            }, trailing = {})
            SettingRow("اردو", subtitle = "اردو میں انٹرفیس", onClick = {
                showLanguage = false
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ur"))
            }, trailing = {})
        }
    }
    if (quietPicker != 0) {
        val current = if (quietPicker == 1) prefs.quietStartMin else prefs.quietEndMin
        DeenoraDialog(stringResource(if (quietPicker == 1) R.string.quiet_from else R.string.quiet_to), onDismiss = { quietPicker = 0 }) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (0 until 24).forEach { h ->
                    Pill(hhmm(h * 60), current == h * 60, {
                        val key = if (quietPicker == 1) Keys.QUIET_START else Keys.QUIET_END
                        scope.launch { container.settings.set(key, h * 60) }
                        quietPicker = 0
                    })
                }
            }
        }
    }
    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text(stringResource(R.string.delete_data)) },
            text = { Text(stringResource(R.string.delete_data_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    showDelete = false
                    scope.launch {
                        container.scheduler.cancelAll()
                        container.settings.clearAll()
                    }
                }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

private fun hhmm(minutes: Int): String = String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60)

@Composable
private fun ProfileHero() {
    val extras = Deenora.extras
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(extras.heroBrush)
            .islamicPattern(extras.pattern, cell = 46.dp, alpha = 0.12f),
    ) {
        Row(Modifier.padding(22.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                Octagram(Modifier.size(64.dp), extras.pattern, strokeWidth = 2.dp)
                Text("د", style = ArabicText.ornament(26f), color = extras.heroContent)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.your_space), style = MaterialTheme.typography.titleLarge, color = extras.heroContent)
                Text(stringResource(R.string.local_profile), style = MaterialTheme.typography.bodySmall, color = extras.heroMuted)
            }
        }
    }
}

// ------------------------------------------------------------------ Saved items

@Composable
fun SavedScreen(prefs: UserPrefs, onBack: () -> Unit, onNavigate: (String) -> Unit) {
    val container = LocalContainer.current
    var tab by rememberSaveable { mutableStateOf(0) }
    val pad = pagePadding()
    val meta by produceState<QuranMeta?>(null) { value = container.quran.meta() }
    val refs = remember(prefs.bookmarks) {
        prefs.bookmarks.mapNotNull { AyahRef.parse(it) }.sortedWith(compareBy({ it.surah }, { it.ayah }))
    }
    val ayahs by produceState(emptyList<Ayah>(), refs) {
        value = refs.mapNotNull { container.quran.ayah(it.surah, it.ayah, english = false, urdu = false) }
    }
    val duas by produceState(emptyList<DuaItem>(), prefs.savedDuas) {
        value = prefs.savedDuas.mapNotNull { container.duas.find(it) }
    }

    Column(Modifier.fillMaxSize()) {
        DeenoraTopBar(title = stringResource(R.string.saved_items), onBack = onBack)
        Row(Modifier.padding(horizontal = pad, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(stringResource(R.string.ayahs_count, refs.size), tab == 0, { tab = 0 })
            Pill(stringResource(R.string.duas_count, prefs.savedDuas.size), tab == 1, { tab = 1 })
        }
        if (tab == 0) {
            if (refs.isEmpty()) {
                EmptyState(stringResource(R.string.no_bookmarks), stringResource(R.string.no_bookmarks_hint))
            } else {
                LazyColumn(contentPadding = PaddingValues(start = pad, end = pad, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(ayahs, key = { it.ref.key }) { a ->
                        val s = meta?.surah(a.surah)
                        DCard(onClick = { onNavigate(Routes.reader(a.surah, a.number)) }, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StarNumber(a.number, size = 36.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("${s?.name ?: ""} · ${a.surah}:${a.number}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                if (s != null) Tag(s.ar)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                a.arabic, style = ArabicText.quran(21f, 1.8f), maxLines = 3, overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    item { Spacer(Modifier.navigationBarsPadding()) }
                }
            }
        } else {
            if (duas.isEmpty()) {
                EmptyState(stringResource(R.string.no_saved_duas), stringResource(R.string.no_saved_duas_hint))
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Adaptive(minSize = 420.dp),
                    contentPadding = PaddingValues(start = pad, end = pad, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalItemSpacing = 16.dp,
                ) {
                    items(duas, key = { it.id }) { d -> DuaCard(d, saved = true) }
                    item(span = StaggeredGridItemSpan.FullLine) { Spacer(Modifier.navigationBarsPadding()) }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ About & sources

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val pad = pagePadding()
    Column(Modifier.fillMaxSize()) {
        DeenoraTopBar(title = stringResource(R.string.about_sources), onBack = onBack)
        Centered(maxWidth = 760.dp) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = pad)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Octagram(Modifier.size(48.dp), Deenora.extras.gold, strokeWidth = 2.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
                        Text(stringResource(R.string.tagline), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.about_body), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                SectionTitle(stringResource(R.string.content_sources))
                SourceCard(stringResource(R.string.src_quran_title), stringResource(R.string.src_quran_body))
                SourceCard(stringResource(R.string.src_translations_title), stringResource(R.string.src_translations_body))
                SourceCard(stringResource(R.string.src_adhkar_title), stringResource(R.string.src_adhkar_body))
                SourceCard(stringResource(R.string.src_duas_title), stringResource(R.string.src_duas_body))
                SourceCard(stringResource(R.string.src_prayer_title), stringResource(R.string.src_prayer_body))
                SourceCard(stringResource(R.string.src_fonts_title), stringResource(R.string.src_fonts_body))
                SectionTitle(stringResource(R.string.important_note))
                DCard(modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.scholar_note), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.prayer_disclaimer), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.navigationBarsPadding().height(24.dp))
            }
        }
    }
}

@Composable
private fun SourceCard(title: String, body: String) {
    DCard(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
