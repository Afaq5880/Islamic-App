package com.deenora.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class SurahMeta(
    val n: Int,
    val name: String,
    val en: String,
    val ar: String,
    val type: String,
    val ayahs: Int,
    val juz: Int,
    val page: Int,
) {
    val isMeccan: Boolean get() = type == "meccan"
}

@Serializable
data class JuzMeta(val juz: Int, val s: Int, val a: Int, val es: Int, val ea: Int)

@Serializable
data class QuranMeta(
    val surahs: List<SurahMeta>,
    val juzs: List<JuzMeta>,
    val sajdas: List<List<Int>>,
    val sources: Map<String, String> = emptyMap(),
) {
    fun surah(n: Int): SurahMeta = surahs[(n - 1).coerceIn(0, 113)]
    fun isSajda(s: Int, a: Int): Boolean = sajdas.any { it.size == 2 && it[0] == s && it[1] == a }
}

data class Ayah(
    val surah: Int,
    val number: Int,
    val arabic: String,
    val english: String?,
    val urdu: String?,
    val sajda: Boolean,
) {
    val ref: AyahRef get() = AyahRef(surah, number)
}

/**
 * Reads the bundled Quran (Tanzil text — never modified in the app) and translations.
 * Each language file is a JSON array of 114 arrays of ayah strings.
 */
class QuranRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    private val lock = Mutex()
    private var meta: QuranMeta? = null
    private val texts = HashMap<String, List<List<String>>>()

    private fun readAsset(path: String): String =
        context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }

    suspend fun meta(): QuranMeta = withContext(Dispatchers.IO) {
        lock.withLock {
            meta ?: json.decodeFromString<QuranMeta>(readAsset("quran/meta.json")).also { meta = it }
        }
    }

    private suspend fun text(lang: String): List<List<String>> = withContext(Dispatchers.IO) {
        lock.withLock {
            texts[lang] ?: json.decodeFromString<List<List<String>>>(readAsset("quran/$lang.json"))
                .also { texts[lang] = it }
        }
    }

    suspend fun ayahs(surah: Int, english: Boolean, urdu: Boolean): List<Ayah> {
        val m = meta()
        val ar = text("ar")[surah - 1]
        val en = if (english) text("en")[surah - 1] else null
        val ur = if (urdu) text("ur")[surah - 1] else null
        return ar.mapIndexed { i, a ->
            Ayah(surah, i + 1, a, en?.getOrNull(i), ur?.getOrNull(i), m.isSajda(surah, i + 1))
        }
    }

    suspend fun ayah(surah: Int, number: Int, english: Boolean = true, urdu: Boolean = true): Ayah? {
        val m = meta()
        val ar = text("ar").getOrNull(surah - 1)?.getOrNull(number - 1) ?: return null
        val en = if (english) text("en")[surah - 1].getOrNull(number - 1) else null
        val ur = if (urdu) text("ur")[surah - 1].getOrNull(number - 1) else null
        return Ayah(surah, number, ar, en, ur, m.isSajda(surah, number))
    }

    /** Bismillah exactly as it appears in Al-Fatihah 1:1 of the bundled text. */
    suspend fun bismillah(): String = text("ar")[0][0]

    /** Warm the caches off the main thread so the first reader open is instant. */
    suspend fun preload() {
        meta(); text("ar")
    }

    companion object {
        /** Short, well-known ayahs rotated as the "Ayah of the day". */
        val dailyAyahs = listOf(
            AyahRef(2, 152), AyahRef(2, 153), AyahRef(2, 186), AyahRef(3, 139), AyahRef(13, 28),
            AyahRef(94, 5), AyahRef(94, 6), AyahRef(65, 3), AyahRef(39, 53), AyahRef(29, 69),
            AyahRef(20, 114), AyahRef(2, 45), AyahRef(16, 128), AyahRef(40, 60), AyahRef(50, 16),
            AyahRef(57, 4), AyahRef(93, 5), AyahRef(2, 286), AyahRef(3, 159), AyahRef(8, 46),
            AyahRef(14, 7), AyahRef(17, 80), AyahRef(25, 63), AyahRef(31, 17), AyahRef(33, 41),
            AyahRef(49, 13), AyahRef(55, 13), AyahRef(64, 11), AyahRef(67, 2), AyahRef(103, 3),
        )
    }
}
