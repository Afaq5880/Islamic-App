package com.deenora.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.deenora.app.AppContainer
import com.deenora.app.R
import com.deenora.app.data.AsrMadhab
import com.deenora.app.data.CalcMethod
import com.deenora.app.data.HighLatRule
import com.deenora.app.data.Prayer
import com.deenora.app.ui.components.Glyph
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

val LocalContainer = staticCompositionLocalOf<AppContainer> { error("AppContainer not provided") }

fun currentLocale(context: Context): Locale = context.resources.configuration.locales[0] ?: Locale.getDefault()

@Composable
fun formatTime(t: ZonedDateTime): String {
    val context = LocalContext.current
    return formatTime(context, t)
}

fun formatTime(context: Context, t: ZonedDateTime): String {
    val locale = currentLocale(context)
    val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
    return t.format(DateTimeFormatter.ofPattern(pattern, locale))
}

@Composable
fun formatDate(d: LocalDate, style: FormatStyle = FormatStyle.MEDIUM): String {
    val locale = currentLocale(LocalContext.current)
    return d.format(DateTimeFormatter.ofLocalizedDate(style).withLocale(locale))
}

@Composable
fun formatWeekdayDate(d: LocalDate): String {
    val locale = currentLocale(LocalContext.current)
    return d.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", locale))
}

fun formatCountdown(d: Duration): String {
    val s = d.seconds.coerceAtLeast(0)
    return String.format(Locale.US, "%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60)
}

@Composable
fun prayerName(p: Prayer): String = stringResource(
    when (p) {
        Prayer.FAJR -> R.string.prayer_fajr
        Prayer.SUNRISE -> R.string.prayer_sunrise
        Prayer.DHUHR -> R.string.prayer_dhuhr
        Prayer.ASR -> R.string.prayer_asr
        Prayer.MAGHRIB -> R.string.prayer_maghrib
        Prayer.ISHA -> R.string.prayer_isha
    },
)

/** Arabic names shown beside each prayer for an Islamic touch. */
fun prayerArabic(p: Prayer): String = when (p) {
    Prayer.FAJR -> "الفجر"
    Prayer.SUNRISE -> "الشروق"
    Prayer.DHUHR -> "الظهر"
    Prayer.ASR -> "العصر"
    Prayer.MAGHRIB -> "المغرب"
    Prayer.ISHA -> "العشاء"
}

fun prayerGlyph(p: Prayer): Glyph = when (p) {
    Prayer.FAJR -> Glyph.STAR
    Prayer.SUNRISE -> Glyph.SUN
    Prayer.DHUHR -> Glyph.SUN
    Prayer.ASR -> Glyph.MOSQUE
    Prayer.MAGHRIB -> Glyph.CRESCENT
    Prayer.ISHA -> Glyph.MOON
}

@Composable
fun methodName(m: CalcMethod): String = stringResource(
    when (m) {
        CalcMethod.MUSLIM_WORLD_LEAGUE -> R.string.method_mwl
        CalcMethod.EGYPTIAN -> R.string.method_egypt
        CalcMethod.KARACHI -> R.string.method_karachi
        CalcMethod.UMM_AL_QURA -> R.string.method_ummalqura
        CalcMethod.DUBAI -> R.string.method_dubai
        CalcMethod.MOON_SIGHTING_COMMITTEE -> R.string.method_moonsighting
        CalcMethod.NORTH_AMERICA -> R.string.method_isna
        CalcMethod.KUWAIT -> R.string.method_kuwait
        CalcMethod.QATAR -> R.string.method_qatar
        CalcMethod.SINGAPORE -> R.string.method_singapore
    },
)

@Composable
fun madhabName(m: AsrMadhab): String = stringResource(
    if (m == AsrMadhab.HANAFI) R.string.asr_hanafi else R.string.asr_standard,
)

@Composable
fun highLatName(h: HighLatRule): String = stringResource(
    when (h) {
        HighLatRule.MIDDLE_OF_THE_NIGHT -> R.string.highlat_middle
        HighLatRule.SEVENTH_OF_THE_NIGHT -> R.string.highlat_seventh
        HighLatRule.TWILIGHT_ANGLE -> R.string.highlat_twilight
    },
)

fun shareText(context: Context, text: String, title: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

const val SUPPORT_EMAIL = "support@deenora.app"

/** Opens the user's email app to report a content error (Blueprint §4: correction process). */
fun reportContentError(context: Context, subject: String, body: String) {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
        putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    cm.setPrimaryClip(android.content.ClipData.newPlainText(label, text))
}
