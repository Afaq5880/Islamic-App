package com.deenora.app.data

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.HighLatitudeRule
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.Qibla
import com.batoulapps.adhan.data.DateComponents
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Date
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

enum class Prayer {
    FAJR, SUNRISE, DHUHR, ASR, MAGHRIB, ISHA;

    companion object {
        val obligatory = listOf(FAJR, DHUHR, ASR, MAGHRIB, ISHA)
    }
}

/** Recognised calculation methods supported by the Adhan library. */
enum class CalcMethod {
    MUSLIM_WORLD_LEAGUE, EGYPTIAN, KARACHI, UMM_AL_QURA, DUBAI,
    MOON_SIGHTING_COMMITTEE, NORTH_AMERICA, KUWAIT, QATAR, SINGAPORE;

    fun toAdhan(): CalculationMethod = when (this) {
        MUSLIM_WORLD_LEAGUE -> CalculationMethod.MUSLIM_WORLD_LEAGUE
        EGYPTIAN -> CalculationMethod.EGYPTIAN
        KARACHI -> CalculationMethod.KARACHI
        UMM_AL_QURA -> CalculationMethod.UMM_AL_QURA
        DUBAI -> CalculationMethod.DUBAI
        MOON_SIGHTING_COMMITTEE -> CalculationMethod.MOON_SIGHTING_COMMITTEE
        NORTH_AMERICA -> CalculationMethod.NORTH_AMERICA
        KUWAIT -> CalculationMethod.KUWAIT
        QATAR -> CalculationMethod.QATAR
        SINGAPORE -> CalculationMethod.SINGAPORE
    }
}

/** SHAFI = the majority (Shafi'i, Maliki, Hanbali) shadow length for Asr; HANAFI = later Asr. */
enum class AsrMadhab { SHAFI, HANAFI }

enum class HighLatRule { MIDDLE_OF_THE_NIGHT, SEVENTH_OF_THE_NIGHT, TWILIGHT_ANGLE }

data class DayTimes(val date: LocalDate, val zone: ZoneId, val times: Map<Prayer, ZonedDateTime>) {
    operator fun get(p: Prayer): ZonedDateTime = times.getValue(p)
}

data class PrayerMoment(val prayer: Prayer, val time: ZonedDateTime)

data class PrayerStatus(
    val current: PrayerMoment?,
    val next: PrayerMoment,
    /** 0..1 progress from the current prayer to the next one. */
    val progress: Float,
)

object Kaaba {
    const val LAT = 21.4225
    const val LNG = 39.8262
}

class PrayerEngine {

    fun zoneOf(loc: SavedLocation): ZoneId =
        runCatching { ZoneId.of(loc.zoneId) }.getOrDefault(ZoneId.systemDefault())

    fun today(loc: SavedLocation): LocalDate = LocalDate.now(zoneOf(loc))

    fun times(loc: SavedLocation, date: LocalDate, prefs: UserPrefs): DayTimes? =
        times(loc, date, prefs.method, prefs.madhab, prefs.highLat)

    fun times(
        loc: SavedLocation,
        date: LocalDate,
        method: CalcMethod,
        madhab: AsrMadhab,
        highLat: HighLatRule,
    ): DayTimes? = runCatching {
        val params = method.toAdhan().parameters
        params.madhab = if (madhab == AsrMadhab.HANAFI) Madhab.HANAFI else Madhab.SHAFI
        params.highLatitudeRule = when (highLat) {
            HighLatRule.MIDDLE_OF_THE_NIGHT -> HighLatitudeRule.MIDDLE_OF_THE_NIGHT
            HighLatRule.SEVENTH_OF_THE_NIGHT -> HighLatitudeRule.SEVENTH_OF_THE_NIGHT
            HighLatRule.TWILIGHT_ANGLE -> HighLatitudeRule.TWILIGHT_ANGLE
        }
        val pt = PrayerTimes(
            Coordinates(loc.lat, loc.lng),
            DateComponents(date.year, date.monthValue, date.dayOfMonth),
            params,
        )
        val zone = zoneOf(loc)
        fun z(d: Date?): ZonedDateTime? = d?.toInstant()?.atZone(zone)
        val map = mapOf(
            Prayer.FAJR to z(pt.fajr),
            Prayer.SUNRISE to z(pt.sunrise),
            Prayer.DHUHR to z(pt.dhuhr),
            Prayer.ASR to z(pt.asr),
            Prayer.MAGHRIB to z(pt.maghrib),
            Prayer.ISHA to z(pt.isha),
        )
        if (map.values.any { it == null }) null
        else DayTimes(date, zone, map.mapValues { it.value!! })
    }.getOrNull()

    /** Current and next obligatory prayer (sunrise is shown but not counted as a prayer). */
    fun status(loc: SavedLocation, prefs: UserPrefs, now: ZonedDateTime): PrayerStatus? {
        val zone = zoneOf(loc)
        val localNow = now.withZoneSameInstant(zone)
        val date = localNow.toLocalDate()
        val yesterday = times(loc, date.minusDays(1), prefs) ?: return null
        val today = times(loc, date, prefs) ?: return null
        val tomorrow = times(loc, date.plusDays(1), prefs) ?: return null

        val timeline = buildList {
            add(PrayerMoment(Prayer.ISHA, yesterday[Prayer.ISHA]))
            Prayer.obligatory.forEach { add(PrayerMoment(it, today[it])) }
            add(PrayerMoment(Prayer.FAJR, tomorrow[Prayer.FAJR]))
        }
        val nextIndex = timeline.indexOfFirst { it.time.isAfter(localNow) }
        if (nextIndex <= 0) return null
        val next = timeline[nextIndex]
        val current = timeline[nextIndex - 1]
        // Between sunrise and Dhuhr there is no "current" obligatory prayer window.
        val sunrise = today[Prayer.SUNRISE]
        val showCurrent = !(current.prayer == Prayer.FAJR && localNow.isAfter(sunrise) && current.time.toLocalDate() == date)
        val span = java.time.Duration.between(current.time, next.time).seconds.toFloat()
        val done = java.time.Duration.between(current.time, localNow).seconds.toFloat()
        val progress = if (span > 0) (done / span).coerceIn(0f, 1f) else 0f
        return PrayerStatus(if (showCurrent) current else null, next, progress)
    }

    fun qiblaBearing(lat: Double, lng: Double): Double = Qibla(Coordinates(lat, lng)).direction

    /** Great-circle distance to the Kaaba in kilometres. */
    fun distanceToKaabaKm(lat: Double, lng: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(Kaaba.LAT - lat)
        val dLng = Math.toRadians(Kaaba.LNG - lng)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat)) * cos(Math.toRadians(Kaaba.LAT)) * sin(dLng / 2).pow(2)
        return 2 * r * asin(sqrt(a))
    }
}
