package com.deenora.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Custom Islamic line icons drawn for Deenora (24 × 24 grid, 1.6 stroke). Tint them with Icon(tint = …). */
enum class Glyph(internal val paths: List<String>) {
    MOSQUE(
        listOf(
        "M5 13 C5 9.2 9.4 7.4 12 5 C14.6 7.4 19 9.2 19 13",
        "M12 5 L12 2.8",
        "M4 13 L20 13",
        "M5 13 L5 20.5",
        "M19 13 L19 20.5",
        "M10.2 20.5 L10.2 17.6 C10.2 16.4 11 15.6 12 15.2 C13 15.6 13.8 16.4 13.8 17.6 L13.8 20.5",
        "M2.2 20.5 L2.2 9.5 L1.6 9.5 L2.2 7.2 L2.8 9.5 L2.2 9.5",
        "M21.8 20.5 L21.8 9.5 L21.2 9.5 L21.8 7.2 L22.4 9.5 L21.8 9.5",
        "M1 20.5 L23 20.5",
        ),
    ),
    QURAN(
        listOf(
        "M12 7 C9.6 5.6 6.2 5.3 3.5 5.9 L3.5 16.6 C6.2 16 9.6 16.3 12 17.7",
        "M12 7 C14.4 5.6 17.8 5.3 20.5 5.9 L20.5 16.6 C17.8 16 14.4 16.3 12 17.7",
        "M12 7 L12 17.7",
        "M6.5 21.5 L12 17.7 L17.5 21.5",
        "M8.6 21.5 L12 19.2 L15.4 21.5",
        ),
    ),
    KAABA(
        listOf(
        "M4.5 8.5 L14.5 8.5 L14.5 20.5 L4.5 20.5 Z",
        "M4.5 8.5 L9 5.8 L19.5 5.8 L14.5 8.5",
        "M19.5 5.8 L19.5 17.8 L14.5 20.5",
        "M4.5 11.6 L14.5 11.6 L19.5 8.9",
        "M10.6 20.5 L10.6 15.6 L12.8 15.6 L12.8 20.5",
        ),
    ),
    BEADS(
        listOf(
        "M12 4.1 m-1.5 0 a1.5 1.5 0 1 0 3 0 a1.5 1.5 0 1 0 -3 0",
        "M15.9 5.4 m-1.5 0 a1.5 1.5 0 1 0 3 0 a1.5 1.5 0 1 0 -3 0",
        "M18.3 8.8 m-1.5 0 a1.5 1.5 0 1 0 3 0 a1.5 1.5 0 1 0 -3 0",
        "M18.3 12.9 m-1.5 0 a1.5 1.5 0 1 0 3 0 a1.5 1.5 0 1 0 -3 0",
        "M15.9 16.2 m-1.5 0 a1.5 1.5 0 1 0 3 0 a1.5 1.5 0 1 0 -3 0",
        "M8.1 5.4 m-1.5 0 a1.5 1.5 0 1 0 3 0 a1.5 1.5 0 1 0 -3 0",
        "M5.7 8.8 m-1.5 0 a1.5 1.5 0 1 0 3 0 a1.5 1.5 0 1 0 -3 0",
        "M5.7 12.9 m-1.5 0 a1.5 1.5 0 1 0 3 0 a1.5 1.5 0 1 0 -3 0",
        "M8.1 16.2 m-1.5 0 a1.5 1.5 0 1 0 3 0 a1.5 1.5 0 1 0 -3 0",
        "M12 17.2 L12 19.6",
        "M12 19.6 L10.4 22.4 L13.6 22.4 Z",
        ),
    ),
    LANTERN(
        listOf(
        "M12 1.6 m-1 0 a1 1 0 1 0 2 0 a1 1 0 1 0 -2 0",
        "M9 6 L12 3.4 L15 6",
        "M8.4 6 L15.6 6 L17 9 L16 16.8 L8 16.8 L7 9 Z",
        "M7 9 L17 9",
        "M12 9 L12 16.8",
        "M9.5 16.8 L10.3 19.4 L13.7 19.4 L14.5 16.8",
        "M12 19.4 L12 22",
        ),
    ),
    CRESCENT(
        listOf(
        "M10.4 3.5 A9 9 0 1 0 19.2 16.2 A7.7 7.7 0 1 1 10.4 3.5 Z",
        "M18.4 4.4 L19 6 L20.6 6.6 L19 7.2 L18.4 8.8 L17.8 7.2 L16.2 6.6 L17.8 6 Z",
        ),
    ),
    SUN(
        listOf(
        "M12 12 m-4 0 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0",
        "M12 2.5 L12 4.6",
        "M12 19.4 L12 21.5",
        "M2.5 12 L4.6 12",
        "M19.4 12 L21.5 12",
        "M5.3 5.3 L6.8 6.8",
        "M17.2 17.2 L18.7 18.7",
        "M5.3 18.7 L6.8 17.2",
        "M17.2 6.8 L18.7 5.3",
        ),
    ),
    MOON(
        listOf(
        "M13.6 3.5 A9 9 0 1 1 4.8 16.2 A7.7 7.7 0 1 0 13.6 3.5 Z",
        "M5.6 4.4 L6.2 6 L7.8 6.6 L6.2 7.2 L5.6 8.8 L5 7.2 L3.4 6.6 L5 6 Z",
        ),
    ),
    HOME(
        listOf(
        "M3.5 10.5 L12 3.8 L20.5 10.5",
        "M5.5 9 L5.5 20.5 L18.5 20.5 L18.5 9",
        "M10 20.5 L10 16 C10 14.7 10.9 13.8 12 13.3 C13.1 13.8 14 14.7 14 16 L14 20.5",
        ),
    ),
    HEART(
        listOf(
        "M12 20.2 C12 20.2 3.5 15 3.5 9.3 C3.5 6.6 5.6 4.6 8.1 4.6 C9.8 4.6 11.2 5.5 12 6.9 C12.8 5.5 14.2 4.6 15.9 4.6 C18.4 4.6 20.5 6.6 20.5 9.3 C20.5 15 12 20.2 12 20.2 Z",
        ),
    ),
    STAR(
        listOf(
        "M12 2.5 L14.78 5.22 L18.72 5.28 L18.78 9.22 L21.5 12 L18.78 14.78 L18.72 18.72 L14.78 18.78 L12 21.5 L9.22 18.78 L5.28 18.72 L5.22 14.78 L2.5 12 L5.22 9.22 L5.28 5.28 L9.22 5.22 Z",
        "M12 12 m-3 0 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0",
        ),
    ),
    WATER(
        listOf(
        "M12 3 C12 3 5.5 10.4 5.5 14.6 C5.5 18.3 8.4 21 12 21 C15.6 21 18.5 18.3 18.5 14.6 C18.5 10.4 12 3 12 3 Z",
        "M9 15 C9 16.9 10.2 18 11.8 18.2",
        ),
    ),
    CALENDAR(
        listOf(
        "M5.5 5.5 L18.5 5.5 C19.6 5.5 20.5 6.4 20.5 7.5 L20.5 18.5 C20.5 19.6 19.6 20.5 18.5 20.5 L5.5 20.5 C4.4 20.5 3.5 19.6 3.5 18.5 L3.5 7.5 C3.5 6.4 4.4 5.5 5.5 5.5 Z",
        "M8 3.5 L8 7.5",
        "M16 3.5 L16 7.5",
        "M3.5 10 L20.5 10",
        "M13.2 12.3 A3.6 3.6 0 1 0 15.6 17.6 A2.9 2.9 0 1 1 13.2 12.3 Z",
        ),
    ),
    COMPASS(
        listOf(
        "M12 12 m-9 0 a9 9 0 1 0 18 0 a9 9 0 1 0 -18 0",
        "M12 5.6 L14.2 12 L12 18.4 L9.8 12 Z",
        "M9.8 12 L14.2 12",
        ),
    ),
    BOOK(
        listOf(
        "M5 4.5 C5 3.9 5.4 3.5 6 3.5 L19 3.5 L19 18 L6.2 18 C5.5 18 5 18.6 5 19.3 C5 20 5.5 20.5 6.2 20.5 L19 20.5",
        "M5 4.5 L5 19.3",
        "M12 6.6 L13 7.8 L14.6 7.8 L14.6 9.4 L15.8 10.4 L14.6 11.4 L14.6 13 L13 13 L12 14.2 L11 13 L9.4 13 L9.4 11.4 L8.2 10.4 L9.4 9.4 L9.4 7.8 L11 7.8 Z",
        ),
    ),
    HANDS(
        listOf(
        "M5.25 10.53 L5.18 9.86 L5.28 9.18 L5.55 8.56 L5.97 8.03 L6.52 7.63 L7.15 7.38 L7.15 7.38 L7.82 7.30 L8.49 7.40 L9.12 7.67 L9.65 8.09 L10.05 8.64 L10.30 9.27 L12.13 16.63 L12.19 17.10 L12.12 17.57 L11.93 18.00 L11.63 18.38 L11.25 18.66 L10.81 18.83 L9.29 19.21 L8.82 19.26 L8.35 19.19 L7.92 19.00 L7.55 18.71 L7.26 18.33 L7.09 17.88 Z",
        "M13.70 9.27 L13.95 8.64 L14.35 8.09 L14.88 7.67 L15.51 7.40 L16.18 7.30 L16.85 7.38 L16.85 7.38 L17.48 7.63 L18.03 8.03 L18.45 8.56 L18.72 9.18 L18.82 9.86 L18.75 10.53 L16.91 17.88 L16.74 18.33 L16.45 18.71 L16.08 19.00 L15.65 19.19 L15.18 19.26 L14.71 19.21 L13.19 18.83 L12.75 18.66 L12.37 18.38 L12.07 18.00 L11.88 17.57 L11.81 17.10 L11.87 16.63 Z",
        "M5.6 13.6 L3.6 12.2",
        "M18.4 13.6 L20.4 12.2",
        "M12 2.2 L12.6 3.8 L14.2 4.4 L12.6 5 L12 6.6 L11.4 5 L9.8 4.4 L11.4 3.8 Z",
        ),
    );

    val icon: ImageVector by lazy { build(this) }

    companion object {
        fun fromName(name: String): Glyph = when (name.lowercase()) {
            "sun" -> SUN
            "moon" -> MOON
            "home" -> HOME
            "quran" -> QURAN
            "heart" -> HEART
            "lantern" -> LANTERN
            "mosque" -> MOSQUE
            "star" -> STAR
            "water" -> WATER
            "book" -> BOOK
            else -> CRESCENT
        }

        private fun build(g: Glyph): ImageVector {
            val b = ImageVector.Builder(
                name = "Glyph.${g.name}",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
            g.paths.forEach { d ->
                b.addPath(
                    pathData = addPathNodes(d),
                    fill = null,
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.6f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
            return b.build()
        }
    }
}
