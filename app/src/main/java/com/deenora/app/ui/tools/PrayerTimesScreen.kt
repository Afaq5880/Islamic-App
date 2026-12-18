package com.deenora.app.ui.tools

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessAlarm
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.unit.dp
import com.deenora.app.R
import com.deenora.app.data.Hijri
import com.deenora.app.data.Keys
import com.deenora.app.data.Prayer
import com.deenora.app.data.UserPrefs
import com.deenora.app.notify.Notifications
import com.deenora.app.ui.LocalContainer
import com.deenora.app.ui.components.Centered
import com.deenora.app.ui.components.DCard
import com.deenora.app.ui.components.DeenoraDialog
import com.deenora.app.ui.components.DeenoraTopBar
import com.deenora.app.ui.components.LocationChooser
import com.deenora.app.ui.components.Medallion
import com.deenora.app.ui.components.Pill
import com.deenora.app.ui.components.PrayerCalcSettings
import com.deenora.app.ui.components.SectionTitle
import com.deenora.app.ui.components.SettingRow
import com.deenora.app.ui.components.SwitchRow
import com.deenora.app.ui.components.WidthClass
import com.deenora.app.ui.components.pagePadding
import com.deenora.app.ui.components.widthClass
import com.deenora.app.ui.formatTime
import com.deenora.app.ui.formatWeekdayDate
import com.deenora.app.ui.highLatName
import com.deenora.app.ui.home.rememberNow
import com.deenora.app.ui.madhabName
import com.deenora.app.ui.methodName
import com.deenora.app.ui.prayerArabic
import com.deenora.app.ui.prayerGlyph
import com.deenora.app.ui.prayerName
import com.deenora.app.ui.theme.ArabicText
import com.deenora.app.ui.theme.Deenora
import com.deenora.app.ui.theme.LocalIsUrdu
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun PrayerTimesScreen(prefs: UserPrefs, onBack: () -> Unit) {
    val container = LocalContainer.current
    val loc = prefs.location
    var showCalc by rememberSaveable { mutableStateOf(false) }
    var showLocation by rememberSaveable { mutableStateOf(false) }
    val today = loc?.let { container.prayer.today(it) } ?: LocalDate.now()
    var epochDay by rememberSaveable { mutableLongStateOf(today.toEpochDay()) }
    val date = LocalDate.ofEpochDay(epochDay)
    val wide = widthClass() == WidthClass.EXPANDED
    val pad = pagePadding()

    Column(Modifier.fillMaxSize()) {
        DeenoraTopBar(
            title = stringResource(R.string.tool_prayer),
            subtitle = loc?.name,
            onBack = onBack,
        ) {
            IconButton(onClick = { showLocation = true }) { Icon(Icons.Rounded.LocationOn, stringResource(R.string.set_location)) }
            IconButton(onClick = { showCalc = true }) { Icon(Icons.Rounded.Tune, stringResource(R.string.calc_title)) }
        }
        if (loc == null) {
            Centered(maxWidth = 560.dp) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(pad)) {
                    Text(stringResource(R.string.set_location_body), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(16.dp))
                    LocationChooser(prefs, Modifier.fillMaxWidth())
                }
            }
            return@Column
        }
        Centered(maxWidth = if (wide) 1100.dp else 680.dp) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = pad),
            ) {
                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        Column(Modifier.weight(1.1f)) {
                            DateNavigator(prefs, date, today, onChange = { epochDay = it.toEpochDay() })
                            Spacer(Modifier.height(16.dp))
                            TimesCard(prefs, date, today)
                        }
                        Column(Modifier.weight(1f)) {
                            AlertsCard(prefs)
                            Spacer(Modifier.height(16.dp))
                            CalcSummary(prefs, onChange = { showCalc = true })
                        }
                    }
                } else {
                    DateNavigator(prefs, date, today, onChange = { epochDay = it.toEpochDay() })
                    Spacer(Modifier.height(16.dp))
                    TimesCard(prefs, date, today)
                    Spacer(Modifier.height(16.dp))
                    AlertsCard(prefs)
                    Spacer(Modifier.height(16.dp))
                    CalcSummary(prefs, onChange = { showCalc = true })
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(R.string.prayer_disclaimer), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.navigationBarsPadding().height(24.dp))
            }
        }
    }

    if (showCalc) {
        DeenoraDialog(stringResource(R.string.calc_title), onDismiss = { showCalc = false }) {
            PrayerCalcSettings(prefs)
        }
    }
    if (showLocation) {
        DeenoraDialog(stringResource(R.string.set_location), onDismiss = { showLocation = false }) {
            LocationChooser(prefs, Modifier.fillMaxWidth(), onDone = { showLocation = false })
        }
    }
}

@Composable
private fun DateNavigator(prefs: UserPrefs, date: LocalDate, today: LocalDate, onChange: (LocalDate) -> Unit) {
    val urdu = LocalIsUrdu.current
    val h = remember(date, prefs.hijriOffset) { runCatching { Hijri.of(date, prefs.hijriOffset) }.getOrNull() }
    DCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onChange(date.minusDays(1)) }) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, stringResource(R.string.previous_day))
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(formatWeekdayDate(date), style = MaterialTheme.typography.titleMedium)
                if (h != null) {
                    Text(
                        stringResource(R.string.hijri_date_fmt, h.day, Hijri.monthName(h.month, urdu), h.year),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary,
                    )
                }
                if (date != today) {
                    TextButton(onClick = { onChange(today) }) { Text(stringResource(R.string.today)) }
                }
            }
            IconButton(onClick = { onChange(date.plusDays(1)) }) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, stringResource(R.string.next_day))
            }
        }
    }
}

@Composable
private fun TimesCard(prefs: UserPrefs, date: LocalDate, today: LocalDate) {
    val container = LocalContainer.current
    val scope = rememberCoroutineScope()
    val loc = prefs.location ?: return
    val now = rememberNow()
    val times = remember(date, prefs) { container.prayer.times(loc, date, prefs) }
    val status = remember(now.toEpochSecond() / 20, prefs) { container.prayer.status(loc, prefs, now) }
    if (times == null) {
        DCard(Modifier.fillMaxWidth()) { Text(stringResource(R.string.times_unavailable)) }
        return
    }
    DCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 8.dp)) {
        Prayer.entries.forEachIndexed { i, p ->
            val st = status
            val cur = st?.current
            val isNext = date == today && st != null && st.next.prayer == p && st.next.time.toLocalDate() == date
            val isCurrent = date == today && cur != null && cur.prayer == p && cur.time.toLocalDate() == date
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        when {
                            isNext -> MaterialTheme.colorScheme.primaryContainer
                            isCurrent -> Deenora.extras.goldSoft
                            else -> Color.Transparent
                        },
                    )
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Medallion(prayerGlyph(p), size = 40.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(prayerName(p), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.width(8.dp))
                        Text(prayerArabic(p), style = ArabicText.ornament(15f), color = Deenora.extras.gold)
                    }
                    when {
                        isNext -> Text(stringResource(R.string.next_label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        isCurrent -> Text(stringResource(R.string.now_label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        p == Prayer.SUNRISE -> Text(stringResource(R.string.sunrise_note), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(
                    formatTime(times[p]), style = MaterialTheme.typography.titleLarge,
                    fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.SemiBold,
                )
                if (p != Prayer.SUNRISE) {
                    val on = prefs.alertsEnabled && p.name in prefs.alertPrayers
                    IconButton(onClick = {
                        scope.launch {
                            container.settings.toggleInSet(Keys.ALERT_PRAYERS, p.name)
                            container.scheduler.reschedule()
                        }
                    }) {
                        Icon(
                            if (on) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                            stringResource(R.string.toggle_alert, prayerName(p)),
                            tint = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }
            }
            if (i < Prayer.entries.size - 1 && !isNext && !isCurrent) {
                HorizontalDivider(color = Deenora.extras.cardStroke.copy(alpha = 0.6f), modifier = Modifier.padding(start = 76.dp, end = 20.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AlertsCard(prefs: UserPrefs) {
    val container = LocalContainer.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    fun setAlerts(on: Boolean) = scope.launch {
        container.settings.set(Keys.ALERTS, on)
        container.scheduler.reschedule()
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) setAlerts(true)
    }
    SectionTitle(stringResource(R.string.prayer_alerts))
    DCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 6.dp)) {
        SwitchRow(
            title = stringResource(R.string.prayer_alerts),
            subtitle = stringResource(R.string.prayer_alerts_sub),
            icon = Icons.Rounded.Notifications,
            checked = prefs.alertsEnabled,
            onChange = { on ->
                if (on && Build.VERSION.SDK_INT >= 33 && !Notifications.canPost(context)) {
                    // Ask only now, in context, when the user turns reminders on.
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    setAlerts(on)
                }
            },
        )
        if (prefs.alertsEnabled) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                Text(stringResource(R.string.remind_me), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 5, 10, 15, 30).forEach { m ->
                        Pill(
                            if (m == 0) stringResource(R.string.at_prayer_time) else stringResource(R.string.minutes_before, m),
                            prefs.alertOffsetMin == m,
                            {
                                scope.launch {
                                    container.settings.set(Keys.ALERT_OFFSET, m)
                                    container.scheduler.reschedule()
                                }
                            },
                        )
                    }
                }
            }
            if (!container.scheduler.canScheduleExact() && Build.VERSION.SDK_INT >= 31) {
                SettingRow(
                    title = stringResource(R.string.precise_alerts),
                    subtitle = stringResource(R.string.precise_alerts_sub),
                    icon = Icons.Rounded.AccessAlarm,
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + context.packageName)),
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun CalcSummary(prefs: UserPrefs, onChange: () -> Unit) {
    SectionTitle(stringResource(R.string.calc_title), action = {
        TextButton(onClick = onChange) { Text(stringResource(R.string.change)) }
    })
    DCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 6.dp)) {
        SettingRow(title = stringResource(R.string.calc_method), subtitle = methodName(prefs.method), onClick = onChange)
        SettingRow(title = stringResource(R.string.asr_method), subtitle = madhabName(prefs.madhab), onClick = onChange)
        SettingRow(title = stringResource(R.string.high_latitude), subtitle = highLatName(prefs.highLat), onClick = onChange)
    }
}
