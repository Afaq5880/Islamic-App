package com.deenora.app.notify

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.deenora.app.MainActivity
import com.deenora.app.R
import com.deenora.app.container
import com.deenora.app.data.Prayer
import com.deenora.app.data.PrayerEngine
import com.deenora.app.data.SettingsRepository
import com.deenora.app.data.UserPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.ZonedDateTime

object Notifications {
    const val CHANNEL_PRAYER = "prayer_times"
    const val CHANNEL_REMINDERS = "reminders"
    const val CHANNEL_QUIET = "reminders_quiet"

    fun createChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_PRAYER, context.getString(R.string.channel_prayer), NotificationManager.IMPORTANCE_HIGH)
                .apply { description = context.getString(R.string.channel_prayer_desc) },
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_REMINDERS, context.getString(R.string.channel_reminders), NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = context.getString(R.string.channel_reminders_desc) },
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_QUIET, context.getString(R.string.channel_quiet), NotificationManager.IMPORTANCE_LOW)
                .apply { description = context.getString(R.string.channel_quiet_desc) },
        )
    }

    fun canPost(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun prayerLabel(context: Context, prayer: Prayer): String = context.getString(
        when (prayer) {
            Prayer.FAJR -> R.string.prayer_fajr
            Prayer.SUNRISE -> R.string.prayer_sunrise
            Prayer.DHUHR -> R.string.prayer_dhuhr
            Prayer.ASR -> R.string.prayer_asr
            Prayer.MAGHRIB -> R.string.prayer_maghrib
            Prayer.ISHA -> R.string.prayer_isha
        },
    )

    @SuppressLint("MissingPermission") // checked by canPost() and guarded by try/catch
    fun post(context: Context, id: Int, channel: String, title: String, text: String) {
        if (!canPost(context)) return
        val open = PendingIntent.getActivity(
            context, id,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val n = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF0E4A38.toInt())
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, n)
        } catch (_: SecurityException) {
            // Permission revoked between the check and the post — nothing to do.
        }
    }
}

/**
 * Schedules one alarm per enabled prayer (its next occurrence) plus optional morning/evening
 * adhkar reminders. Every alarm reschedules the set when it fires, so the chain continues.
 */
class PrayerAlarmScheduler(
    private val context: Context,
    private val settings: SettingsRepository,
    private val engine: PrayerEngine,
) {
    private val alarms = context.getSystemService(AlarmManager::class.java)

    fun canScheduleExact(): Boolean = Build.VERSION.SDK_INT < 31 || alarms?.canScheduleExactAlarms() == true

    suspend fun reschedule() {
        val prefs = settings.current()
        cancelAll()
        val loc = prefs.location ?: return
        if (!prefs.alertsEnabled && !prefs.adhkarReminders) return
        val now = ZonedDateTime.now(engine.zoneOf(loc))
        val today = engine.times(loc, now.toLocalDate(), prefs) ?: return
        val tomorrow = engine.times(loc, now.toLocalDate().plusDays(1), prefs) ?: return

        if (prefs.alertsEnabled) {
            Prayer.obligatory.filter { it.name in prefs.alertPrayers }.forEach { p ->
                val candidates = listOf(today[p], tomorrow[p]).map { it.minusMinutes(prefs.alertOffsetMin.toLong()) }
                val at = candidates.firstOrNull { it.isAfter(now.plusSeconds(20)) } ?: return@forEach
                schedule(REQ_PRAYER_BASE + p.ordinal, at.toInstant().toEpochMilli(), KIND_PRAYER, p.name, prefs)
            }
        }
        if (prefs.adhkarReminders) {
            // Morning adhkar 20 minutes after sunrise, evening adhkar 15 minutes after Asr begins.
            val morning = listOf(today[Prayer.SUNRISE], tomorrow[Prayer.SUNRISE]).map { it.plusMinutes(20) }
                .firstOrNull { it.isAfter(now) }
            val evening = listOf(today[Prayer.ASR], tomorrow[Prayer.ASR]).map { it.plusMinutes(15) }
                .firstOrNull { it.isAfter(now) }
            morning?.let { schedule(REQ_MORNING, it.toInstant().toEpochMilli(), KIND_MORNING, "", prefs) }
            evening?.let { schedule(REQ_EVENING, it.toInstant().toEpochMilli(), KIND_EVENING, "", prefs) }
        }
    }

    private fun pending(requestCode: Int, kind: String, prayer: String): PendingIntent =
        PendingIntent.getBroadcast(
            context, requestCode,
            Intent(context, PrayerAlarmReceiver::class.java)
                .setAction("com.deenora.app.ALARM_$requestCode")
                .putExtra(EXTRA_KIND, kind)
                .putExtra(EXTRA_PRAYER, prayer),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    private fun schedule(requestCode: Int, atMillis: Long, kind: String, prayer: String, prefs: UserPrefs) {
        val am = alarms ?: return
        val pi = pending(requestCode, kind, prayer)
        try {
            if (canScheduleExact()) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
            } else {
                // Without exact-alarm access, deliver within a short window instead.
                am.setWindow(AlarmManager.RTC_WAKEUP, atMillis, 5 * 60_000L, pi)
            }
        } catch (_: SecurityException) {
            am.setWindow(AlarmManager.RTC_WAKEUP, atMillis, 5 * 60_000L, pi)
        }
    }

    fun cancelAll() {
        val am = alarms ?: return
        Prayer.entries.forEach { p ->
            am.cancel(pending(REQ_PRAYER_BASE + p.ordinal, KIND_PRAYER, p.name))
        }
        am.cancel(pending(REQ_MORNING, KIND_MORNING, ""))
        am.cancel(pending(REQ_EVENING, KIND_EVENING, ""))
    }

    companion object {
        const val EXTRA_KIND = "kind"
        const val EXTRA_PRAYER = "prayer"
        const val KIND_PRAYER = "prayer"
        const val KIND_MORNING = "morning"
        const val KIND_EVENING = "evening"
        private const val REQ_PRAYER_BASE = 100
        private const val REQ_MORNING = 200
        private const val REQ_EVENING = 201
    }
}

private val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

private fun inQuietHours(prefs: UserPrefs, now: ZonedDateTime): Boolean {
    if (!prefs.quietEnabled) return false
    val m = now.hour * 60 + now.minute
    val s = prefs.quietStartMin
    val e = prefs.quietEndMin
    return if (s <= e) m in s until e else (m >= s || m < e)
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        val app = context.applicationContext
        receiverScope.launch {
            try {
                val c = app.container()
                val prefs = c.settings.current()
                when (intent.getStringExtra(PrayerAlarmScheduler.EXTRA_KIND)) {
                    PrayerAlarmScheduler.KIND_PRAYER -> {
                        val prayer = runCatching {
                            Prayer.valueOf(intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER) ?: "")
                        }.getOrNull()
                        if (prayer != null && prefs.alertsEnabled) {
                            val name = Notifications.prayerLabel(app, prayer)
                            val title = app.getString(R.string.notif_prayer_title, name)
                            val text = if (prefs.alertOffsetMin > 0) {
                                app.getString(R.string.notif_prayer_soon, name, prefs.alertOffsetMin)
                            } else {
                                app.getString(R.string.notif_prayer_now, name)
                            }
                            Notifications.post(app, 1000 + prayer.ordinal, Notifications.CHANNEL_PRAYER, title, text)
                        }
                    }
                    PrayerAlarmScheduler.KIND_MORNING, PrayerAlarmScheduler.KIND_EVENING -> {
                        if (prefs.adhkarReminders) {
                            val morning = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_KIND) == PrayerAlarmScheduler.KIND_MORNING
                            val quiet = inQuietHours(prefs, ZonedDateTime.now())
                            Notifications.post(
                                app, if (morning) 2001 else 2002,
                                if (quiet) Notifications.CHANNEL_QUIET else Notifications.CHANNEL_REMINDERS,
                                app.getString(if (morning) R.string.notif_morning_title else R.string.notif_evening_title),
                                app.getString(R.string.notif_adhkar_text),
                            )
                        }
                    }
                }
                c.scheduler.reschedule()
            } finally {
                pending.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        val app = context.applicationContext
        receiverScope.launch {
            try {
                app.container().scheduler.reschedule()
            } finally {
                pending.finish()
            }
        }
    }
}
