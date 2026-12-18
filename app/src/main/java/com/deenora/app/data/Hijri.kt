package com.deenora.app.data

import java.time.LocalDate
import java.time.chrono.HijrahChronology
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

/**
 * Hijri dates use the Umm al-Qura calendar built into Java. Local moon sighting can differ by a day
 * or two, so the user can apply an offset (Settings ▸ Hijri adjustment).
 */
data class HijriDate(val day: Int, val month: Int, val year: Int)

data class HijriEvent(val month: Int, val day: Int, val en: String, val ur: String)

object Hijri {
    val monthsEn = listOf(
        "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani", "Jumada al-Ula", "Jumada al-Akhirah",
        "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhul Qa'dah", "Dhul Hijjah",
    )
    val monthsUr = listOf(
        "محرم", "صفر", "ربیع الاول", "ربیع الثانی", "جمادی الاول", "جمادی الثانی",
        "رجب", "شعبان", "رمضان", "شوال", "ذوالقعدہ", "ذوالحجہ",
    )
    val monthsAr = listOf(
        "مُحَرَّم", "صَفَر", "رَبِيع الأَوَّل", "رَبِيع الآخِر", "جُمَادَى الأُولَى", "جُمَادَى الآخِرَة",
        "رَجَب", "شَعْبَان", "رَمَضَان", "شَوَّال", "ذُو القَعْدَة", "ذُو الحِجَّة",
    )

    /** Widely recognised dates only; differences of practice are not presented as consensus. */
    val events = listOf(
        HijriEvent(1, 1, "Islamic New Year", "اسلامی نیا سال"),
        HijriEvent(1, 10, "Day of Ashura", "یومِ عاشوراء"),
        HijriEvent(9, 1, "Ramadan begins", "رمضان کا آغاز"),
        HijriEvent(9, 21, "Last ten nights begin", "آخری عشرہ شروع"),
        HijriEvent(10, 1, "Eid al-Fitr", "عید الفطر"),
        HijriEvent(12, 1, "First ten days of Dhul Hijjah", "ذوالحجہ کے پہلے دس دن"),
        HijriEvent(12, 9, "Day of Arafah", "یومِ عرفہ"),
        HijriEvent(12, 10, "Eid al-Adha", "عید الاضحیٰ"),
    )

    fun monthName(month: Int, urdu: Boolean): String =
        (if (urdu) monthsUr else monthsEn).getOrElse(month - 1) { "" }

    fun of(date: LocalDate, offset: Int): HijriDate {
        val h = HijrahDate.from(date.plusDays(offset.toLong()))
        return HijriDate(h.get(ChronoField.DAY_OF_MONTH), h.get(ChronoField.MONTH_OF_YEAR), h.get(ChronoField.YEAR))
    }

    fun toGregorian(year: Int, month: Int, day: Int, offset: Int): LocalDate =
        LocalDate.from(HijrahChronology.INSTANCE.date(year, month, day)).minusDays(offset.toLong())

    fun lengthOfMonth(year: Int, month: Int): Int =
        HijrahChronology.INSTANCE.date(year, month, 1).lengthOfMonth()

    fun eventsOn(month: Int, day: Int): List<HijriEvent> = events.filter { it.month == month && it.day == day }
}
