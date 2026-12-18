package com.deenora.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class TranslationMode { AUTO, ENGLISH, URDU, BOTH, NONE }
enum class ReaderTheme { DEFAULT, SEPIA, NIGHT }

data class SavedLocation(
    val name: String,
    val lat: Double,
    val lng: Double,
    val zoneId: String,
    val fromGps: Boolean,
)

data class AyahRef(val surah: Int, val ayah: Int) {
    val key: String get() = "$surah:$ayah"

    companion object {
        fun parse(key: String): AyahRef? {
            val p = key.split(":")
            if (p.size != 2) return null
            val s = p[0].toIntOrNull() ?: return null
            val a = p[1].toIntOrNull() ?: return null
            return AyahRef(s, a)
        }
    }
}

data class UserPrefs(
    val onboarded: Boolean = false,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val location: SavedLocation? = null,
    val method: CalcMethod = CalcMethod.KARACHI,
    val madhab: AsrMadhab = AsrMadhab.HANAFI,
    val highLat: HighLatRule = HighLatRule.MIDDLE_OF_THE_NIGHT,
    val hijriOffset: Int = 0,
    val arabicSize: Float = 30f,
    val arabicLineHeight: Float = 2.0f,
    val translationSize: Float = 15f,
    val translationMode: TranslationMode = TranslationMode.AUTO,
    val readerTheme: ReaderTheme = ReaderTheme.DEFAULT,
    val lastRead: AyahRef? = null,
    val bookmarks: Set<String> = emptySet(),
    val savedDuas: Set<String> = emptySet(),
    val completedLessons: Set<String> = emptySet(),
    val alertsEnabled: Boolean = false,
    val alertPrayers: Set<String> = Prayer.obligatory.map { it.name }.toSet(),
    val alertOffsetMin: Int = 0,
    val adhkarReminders: Boolean = false,
    val quietEnabled: Boolean = false,
    val quietStartMin: Int = 22 * 60,
    val quietEndMin: Int = 6 * 60,
    val tasbeehCount: Int = 0,
    val tasbeehTarget: Int = 33,
    val tasbeehPreset: Int = 0,
    val tasbeehRounds: Int = 0,
    val tasbeehLifetime: Long = 0,
    val haptics: Boolean = true,
    val fastingDays: Set<String> = emptySet(),
    val khatamJuz: Set<String> = emptySet(),
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "deenora_prefs")

object Keys {
    val ONBOARDED = booleanPreferencesKey("onboarded")
    val THEME = stringPreferencesKey("theme")
    val LOC_NAME = stringPreferencesKey("loc_name")
    val LOC_LAT = doublePreferencesKey("loc_lat")
    val LOC_LNG = doublePreferencesKey("loc_lng")
    val LOC_ZONE = stringPreferencesKey("loc_zone")
    val LOC_GPS = booleanPreferencesKey("loc_gps")
    val METHOD = stringPreferencesKey("method")
    val MADHAB = stringPreferencesKey("madhab")
    val HIGH_LAT = stringPreferencesKey("high_lat")
    val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
    val AR_SIZE = floatPreferencesKey("ar_size")
    val AR_LINE = floatPreferencesKey("ar_line")
    val TR_SIZE = floatPreferencesKey("tr_size")
    val TR_MODE = stringPreferencesKey("tr_mode")
    val READER_THEME = stringPreferencesKey("reader_theme")
    val LAST_READ = stringPreferencesKey("last_read")
    val BOOKMARKS = stringSetPreferencesKey("bookmarks")
    val SAVED_DUAS = stringSetPreferencesKey("saved_duas")
    val LESSONS = stringSetPreferencesKey("lessons_done")
    val ALERTS = booleanPreferencesKey("alerts")
    val ALERT_PRAYERS = stringSetPreferencesKey("alert_prayers")
    val ALERT_OFFSET = intPreferencesKey("alert_offset")
    val ADHKAR_REMINDERS = booleanPreferencesKey("adhkar_reminders")
    val QUIET = booleanPreferencesKey("quiet")
    val QUIET_START = intPreferencesKey("quiet_start")
    val QUIET_END = intPreferencesKey("quiet_end")
    val TASBEEH_COUNT = intPreferencesKey("tasbeeh_count")
    val TASBEEH_TARGET = intPreferencesKey("tasbeeh_target")
    val TASBEEH_PRESET = intPreferencesKey("tasbeeh_preset")
    val TASBEEH_ROUNDS = intPreferencesKey("tasbeeh_rounds")
    val TASBEEH_LIFETIME = longPreferencesKey("tasbeeh_lifetime")
    val HAPTICS = booleanPreferencesKey("haptics")
    val FASTING = stringSetPreferencesKey("fasting_days")
    val KHATAM = stringSetPreferencesKey("khatam_juz")
}

private inline fun <reified T : Enum<T>> String?.toEnum(default: T): T =
    if (this == null) default else runCatching { enumValueOf<T>(this) }.getOrDefault(default)

class SettingsRepository(private val context: Context) {

    val prefs: Flow<UserPrefs> = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { p -> p.toUserPrefs() }

    suspend fun current(): UserPrefs = prefs.first()

    private fun Preferences.toUserPrefs(): UserPrefs {
        val d = UserPrefs()
        val lat = this[Keys.LOC_LAT]
        val lng = this[Keys.LOC_LNG]
        val location = if (lat != null && lng != null) {
            SavedLocation(
                name = this[Keys.LOC_NAME] ?: "",
                lat = lat, lng = lng,
                zoneId = this[Keys.LOC_ZONE] ?: java.util.TimeZone.getDefault().id,
                fromGps = this[Keys.LOC_GPS] ?: false,
            )
        } else null
        return UserPrefs(
            onboarded = this[Keys.ONBOARDED] ?: false,
            theme = this[Keys.THEME].toEnum<ThemeMode>(d.theme),
            location = location,
            method = this[Keys.METHOD].toEnum<CalcMethod>(d.method),
            madhab = this[Keys.MADHAB].toEnum<AsrMadhab>(d.madhab),
            highLat = this[Keys.HIGH_LAT].toEnum<HighLatRule>(d.highLat),
            hijriOffset = this[Keys.HIJRI_OFFSET] ?: 0,
            arabicSize = this[Keys.AR_SIZE] ?: d.arabicSize,
            arabicLineHeight = this[Keys.AR_LINE] ?: d.arabicLineHeight,
            translationSize = this[Keys.TR_SIZE] ?: d.translationSize,
            translationMode = this[Keys.TR_MODE].toEnum<TranslationMode>(d.translationMode),
            readerTheme = this[Keys.READER_THEME].toEnum<ReaderTheme>(d.readerTheme),
            lastRead = this[Keys.LAST_READ]?.let { AyahRef.parse(it) },
            bookmarks = this[Keys.BOOKMARKS] ?: emptySet(),
            savedDuas = this[Keys.SAVED_DUAS] ?: emptySet(),
            completedLessons = this[Keys.LESSONS] ?: emptySet(),
            alertsEnabled = this[Keys.ALERTS] ?: false,
            alertPrayers = this[Keys.ALERT_PRAYERS] ?: d.alertPrayers,
            alertOffsetMin = this[Keys.ALERT_OFFSET] ?: 0,
            adhkarReminders = this[Keys.ADHKAR_REMINDERS] ?: false,
            quietEnabled = this[Keys.QUIET] ?: false,
            quietStartMin = this[Keys.QUIET_START] ?: d.quietStartMin,
            quietEndMin = this[Keys.QUIET_END] ?: d.quietEndMin,
            tasbeehCount = this[Keys.TASBEEH_COUNT] ?: 0,
            tasbeehTarget = this[Keys.TASBEEH_TARGET] ?: d.tasbeehTarget,
            tasbeehPreset = this[Keys.TASBEEH_PRESET] ?: 0,
            tasbeehRounds = this[Keys.TASBEEH_ROUNDS] ?: 0,
            tasbeehLifetime = this[Keys.TASBEEH_LIFETIME] ?: 0L,
            haptics = this[Keys.HAPTICS] ?: true,
            fastingDays = this[Keys.FASTING] ?: emptySet(),
            khatamJuz = this[Keys.KHATAM] ?: emptySet(),
        )
    }

    suspend fun edit(block: (MutablePreferences) -> Unit) {
        context.dataStore.edit { block(it) }
    }

    suspend fun <T> set(key: Preferences.Key<T>, value: T) {
        context.dataStore.edit { it[key] = value }
    }

    suspend fun toggleInSet(key: Preferences.Key<Set<String>>, member: String) {
        context.dataStore.edit { p ->
            val current = p[key] ?: emptySet()
            p[key] = if (member in current) current - member else current + member
        }
    }

    suspend fun setLocation(loc: SavedLocation) = edit {
        it[Keys.LOC_NAME] = loc.name
        it[Keys.LOC_LAT] = loc.lat
        it[Keys.LOC_LNG] = loc.lng
        it[Keys.LOC_ZONE] = loc.zoneId
        it[Keys.LOC_GPS] = loc.fromGps
    }

    suspend fun setLastRead(ref: AyahRef) = set(Keys.LAST_READ, ref.key)

    /** Removes every preference stored on this device (Blueprint §8: user-controlled deletion). */
    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
