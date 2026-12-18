package com.deenora.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val contentJson = Json { ignoreUnknownKeys = true }

private fun Context.asset(path: String): String =
    assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }

// ---------------------------------------------------------------- Duas

@Serializable
data class DuaItem(
    val id: String,
    val ar: String = "",
    val tr: String = "",
    val en: String = "",
    val ur: String = "",
    val ref: String = "",
    val count: Int = 1,
    val noteEn: String = "",
    val noteUr: String = "",
    val virtue: String = "",
    /** [surah, fromAyah, toAyah] for Quranic duas — text is read from the bundled Quran. */
    val quran: List<Int>? = null,
    val review: String = "",
)

@Serializable
data class DuaCategoryRaw(
    val id: String,
    val en: String,
    val ur: String,
    val glyph: String,
    val source: String? = null,
    val items: List<DuaItem> = emptyList(),
)

@Serializable
private data class DuaFile(val categories: List<DuaCategoryRaw>)

@Serializable
private data class AdhkarFile(val morning: List<DuaItem>, val evening: List<DuaItem>, val source: String = "")

data class DuaCategory(val id: String, val en: String, val ur: String, val glyph: String, val items: List<DuaItem>)

class DuaRepository(private val context: Context, private val quran: QuranRepository) {
    private val lock = Mutex()
    private var cache: List<DuaCategory>? = null

    suspend fun categories(): List<DuaCategory> = withContext(Dispatchers.IO) {
        lock.withLock {
            cache ?: load().also { cache = it }
        }
    }

    suspend fun category(id: String): DuaCategory? = categories().firstOrNull { it.id == id }

    suspend fun find(id: String): DuaItem? = categories().asSequence().flatMap { it.items.asSequence() }.firstOrNull { it.id == id }

    private suspend fun load(): List<DuaCategory> {
        val file = contentJson.decodeFromString<DuaFile>(context.asset("duas/duas.json"))
        val adhkar = contentJson.decodeFromString<AdhkarFile>(context.asset("duas/adhkar.json"))
        return file.categories.map { c ->
            val raw = when (c.source) {
                "adhkar:morning" -> adhkar.morning
                "adhkar:evening" -> adhkar.evening
                else -> c.items
            }
            DuaCategory(c.id, c.en, c.ur, c.glyph, raw.map { resolveQuranic(it) })
        }
    }

    /** Fills Quranic duas from the verified Quran text so the Arabic is never retyped. */
    private suspend fun resolveQuranic(item: DuaItem): DuaItem {
        val q = item.quran ?: return item
        if (q.size < 3) return item
        val (s, from, to) = Triple(q[0], q[1], q[2])
        val ayahs = (from..to).mapNotNull { quran.ayah(s, it) }
        if (ayahs.isEmpty()) return item
        val sep = " ۝ "
        return item.copy(
            ar = ayahs.joinToString(sep) { it.arabic },
            en = ayahs.joinToString(" ") { it.english.orEmpty() },
            ur = ayahs.joinToString(" ") { it.urdu.orEmpty() },
            ref = if (from == to) "Quran $s:$from" else "Quran $s:$from–$to",
        )
    }
}

// ---------------------------------------------------------------- Learning

@Serializable
data class LessonSection(val hEn: String, val hUr: String, val bEn: String, val bUr: String)

@Serializable
data class QuizQuestion(val qEn: String, val qUr: String, val oEn: List<String>, val oUr: List<String>, val a: Int)

@Serializable
data class Lesson(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val subEn: String,
    val subUr: String,
    val minutes: Int,
    val glyph: String,
    val sections: List<LessonSection>,
    val quiz: List<QuizQuestion>,
    val refs: List<String>,
)

@Serializable
private data class LessonFile(val lessons: List<Lesson>)

class LearnRepository(private val context: Context) {
    private val lock = Mutex()
    private var cache: List<Lesson>? = null

    suspend fun lessons(): List<Lesson> = withContext(Dispatchers.IO) {
        lock.withLock {
            cache ?: contentJson.decodeFromString<LessonFile>(context.asset("learn/lessons.json")).lessons
                .also { cache = it }
        }
    }

    suspend fun lesson(id: String): Lesson? = lessons().firstOrNull { it.id == id }
}

// ---------------------------------------------------------------- Cities

@Serializable
data class City(
    val name: String,
    val ur: String = "",
    val country: String,
    val lat: Double,
    val lng: Double,
    val tz: String,
    val method: String,
    val madhab: String,
) {
    fun displayName(urdu: Boolean): String = if (urdu && ur.isNotBlank()) ur else name
    fun calcMethod(): CalcMethod = runCatching { CalcMethod.valueOf(method) }.getOrDefault(CalcMethod.MUSLIM_WORLD_LEAGUE)
    fun asrMadhab(): AsrMadhab = if (madhab == "hanafi") AsrMadhab.HANAFI else AsrMadhab.SHAFI
    fun toSaved(urdu: Boolean) = SavedLocation(displayName(urdu), lat, lng, tz, fromGps = false)
}

@Serializable
private data class CityFile(val cities: List<City>)

class CityRepository(private val context: Context) {
    private val lock = Mutex()
    private var cache: List<City>? = null

    suspend fun all(): List<City> = withContext(Dispatchers.IO) {
        lock.withLock {
            cache ?: contentJson.decodeFromString<CityFile>(context.asset("cities.json")).cities.also { cache = it }
        }
    }
}
