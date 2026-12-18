package com.deenora.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.deenora.app.R

val Jakarta = FontFamily(
    Font(R.font.jakarta_regular, FontWeight.Normal),
    Font(R.font.jakarta_medium, FontWeight.Medium),
    Font(R.font.jakarta_semibold, FontWeight.SemiBold),
    Font(R.font.jakarta_bold, FontWeight.Bold),
    Font(R.font.jakarta_extrabold, FontWeight.ExtraBold),
)

/** Urdu interface font (Nastaliq). */
val Nastaliq = FontFamily(
    Font(R.font.nastaliq_regular, FontWeight.Normal),
    Font(R.font.nastaliq_regular, FontWeight.Medium),
    Font(R.font.nastaliq_bold, FontWeight.SemiBold),
    Font(R.font.nastaliq_bold, FontWeight.Bold),
    Font(R.font.nastaliq_bold, FontWeight.ExtraBold),
)

/** Quran text — Amiri Quran handles full tashkeel and Quranic marks. */
val AmiriQuran = FontFamily(Font(R.font.amiri_quran, FontWeight.Normal))

/** Arabic duas, names and ornamental Arabic. */
val Amiri = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold),
)

private fun base(family: FontFamily, lineScale: Float): Typography {
    fun s(size: Int, weight: FontWeight, line: Int, tracking: TextUnit = 0.sp) = TextStyle(
        fontFamily = family,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = (line * lineScale).sp,
        letterSpacing = tracking,
    )
    return Typography(
        displayLarge = s(52, FontWeight.Bold, 60, (-0.5).sp),
        displayMedium = s(42, FontWeight.Bold, 50, (-0.25).sp),
        displaySmall = s(34, FontWeight.Bold, 42),
        headlineLarge = s(30, FontWeight.Bold, 38),
        headlineMedium = s(26, FontWeight.Bold, 34),
        headlineSmall = s(22, FontWeight.SemiBold, 30),
        titleLarge = s(20, FontWeight.Bold, 28),
        titleMedium = s(16, FontWeight.SemiBold, 24, 0.1.sp),
        titleSmall = s(14, FontWeight.SemiBold, 20, 0.1.sp),
        bodyLarge = s(16, FontWeight.Normal, 25, 0.1.sp),
        bodyMedium = s(14, FontWeight.Normal, 22, 0.1.sp),
        bodySmall = s(12, FontWeight.Normal, 18, 0.2.sp),
        labelLarge = s(14, FontWeight.SemiBold, 20, 0.1.sp),
        labelMedium = s(12, FontWeight.SemiBold, 16, 0.3.sp),
        labelSmall = s(11, FontWeight.Medium, 16, 0.4.sp),
    )
}

/** Nastaliq needs generous line height so stacked letters never clip. */
fun deenoraTypography(urdu: Boolean): Typography =
    if (urdu) base(Nastaliq, 1.55f) else base(Jakarta, 1f)

object ArabicText {
    fun quran(size: Float, lineHeight: Float) = TextStyle(
        fontFamily = AmiriQuran,
        fontSize = size.sp,
        lineHeight = (size * lineHeight).sp,
        textDirection = TextDirection.Rtl,
    )

    fun dua(size: Float = 24f) = TextStyle(
        fontFamily = Amiri,
        fontSize = size.sp,
        lineHeight = (size * 1.9f).sp,
        textDirection = TextDirection.Rtl,
    )

    fun ornament(size: Float) = TextStyle(
        fontFamily = Amiri,
        fontWeight = FontWeight.Bold,
        fontSize = size.sp,
        lineHeight = (size * 1.6f).sp,
        letterSpacing = 0.em,
        textDirection = TextDirection.Rtl,
    )
}
