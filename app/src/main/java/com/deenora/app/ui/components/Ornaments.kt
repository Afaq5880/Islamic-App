package com.deenora.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deenora.app.ui.theme.Deenora
import com.deenora.app.ui.theme.Jakarta
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Adds a 16-point outline of an eight-pointed star (Rub el Hizb / khatam) to [path]. */
fun Path.addOctagram(cx: Float, cy: Float, r: Float) {
    val inner = r * (cos(PI / 4) / cos(PI / 8)).toFloat()
    for (k in 0 until 16) {
        val a = (-90.0 + k * 22.5) * PI / 180.0
        val rad = if (k % 2 == 0) r else inner
        val x = cx + rad * cos(a).toFloat()
        val y = cy + rad * sin(a).toFloat()
        if (k == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** The interlaced star lattice used behind hero cards and headers. */
fun Modifier.islamicPattern(color: Color, cell: Dp = 56.dp, alpha: Float = 0.14f, stroke: Dp = 1.dp): Modifier =
    drawWithCache {
        val c = cell.toPx()
        val r = c * 0.30f
        val path = Path()
        val cols = (size.width / c).toInt() + 2
        val rows = (size.height / c).toInt() + 2
        for (i in -1 until cols) {
            for (j in -1 until rows) {
                val x = i * c
                val y = j * c
                path.addOctagram(x, y, r)
                path.moveTo(x + r, y); path.lineTo(x + c - r, y)
                path.moveTo(x, y + r); path.lineTo(x, y + c - r)
                path.addOctagram(x + c / 2f, y + c / 2f, c * 0.2f)
            }
        }
        val w = stroke.toPx()
        onDrawBehind { drawPath(path, color.copy(alpha = alpha), style = Stroke(width = w)) }
    }

/** Pointed mihrab-style arch: straight sides, two curves meeting at a point at the top. */
class ArchShape(private val springRatio: Float = 0.55f) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(archPath(size, springRatio))
}

fun archPath(size: Size, springRatio: Float = 0.55f): Path {
    val w = size.width
    val h = size.height
    val spring = (w * springRatio).coerceAtMost(h * 0.7f)
    return Path().apply {
        moveTo(0f, h)
        lineTo(0f, spring)
        cubicTo(0f, spring - w * 0.32f, w * 0.32f, w * 0.08f, w / 2f, 0f)
        cubicTo(w * 0.68f, w * 0.08f, w, spring - w * 0.32f, w, spring)
        lineTo(w, h)
        close()
    }
}

/** Decorative arch outline drawn inside a hero card. */
@Composable
fun ArchOutline(modifier: Modifier, color: Color, strokeWidth: Dp = 1.2.dp) {
    Canvas(modifier) {
        drawPath(archPath(size), color, style = Stroke(width = strokeWidth.toPx()))
        val inset = 6.dp.toPx()
        val inner = archPath(Size(size.width - inset * 2, size.height - inset))
        inner.translate(Offset(inset, inset))
        drawPath(inner, color.copy(alpha = color.alpha * 0.45f), style = Stroke(width = strokeWidth.toPx() * 0.7f))
    }
}

@Composable
fun Octagram(modifier: Modifier, color: Color, filled: Boolean = false, strokeWidth: Dp = 1.5.dp) {
    Canvas(modifier) {
        val r = size.minDimension / 2f
        val p = Path().apply { addOctagram(size.width / 2f, size.height / 2f, r * 0.98f) }
        if (filled) drawPath(p, color) else drawPath(p, color, style = Stroke(width = strokeWidth.toPx()))
    }
}

/** Ayah / surah number set inside an eight-pointed star medallion. */
@Composable
fun StarNumber(number: Int, modifier: Modifier = Modifier, size: Dp = 40.dp, color: Color = Deenora.extras.gold, textColor: Color = MaterialTheme.colorScheme.onSurface) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            val outer = Path().apply { addOctagram(this@Canvas.size.width / 2f, this@Canvas.size.height / 2f, r * 0.96f) }
            drawPath(outer, color.copy(alpha = 0.12f))
            drawPath(outer, color, style = Stroke(width = 1.3.dp.toPx()))
            val inner = Path().apply { addOctagram(this@Canvas.size.width / 2f, this@Canvas.size.height / 2f, r * 0.72f) }
            drawPath(inner, color.copy(alpha = 0.45f), style = Stroke(width = 0.8.dp.toPx()))
        }
        Text(
            text = localizedNumber(number),
            color = textColor,
            fontFamily = Jakarta,
            fontWeight = FontWeight.Bold,
            fontSize = when {
                number >= 100 -> (size.value * 0.27f).sp
                else -> (size.value * 0.32f).sp
            },
            textAlign = TextAlign.Center,
        )
    }
}

/** Thin gold rule with a star in the middle. */
@Composable
fun OrnamentDivider(modifier: Modifier = Modifier, color: Color = Deenora.extras.gold) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Canvas(Modifier.width(56.dp).size(56.dp, 2.dp)) {
            drawLine(
                Brush.horizontalGradient(listOf(Color.Transparent, color)),
                Offset(0f, size.height / 2), Offset(size.width, size.height / 2), strokeWidth = 1.dp.toPx(),
            )
        }
        Octagram(Modifier.size(14.dp), color, filled = true)
        Canvas(Modifier.width(56.dp).size(56.dp, 2.dp)) {
            drawLine(
                Brush.horizontalGradient(listOf(color, Color.Transparent)),
                Offset(0f, size.height / 2), Offset(size.width, size.height / 2), strokeWidth = 1.dp.toPx(),
            )
        }
    }
}

/** Western digits in English, Eastern Arabic-Indic (Urdu style) digits are not forced — numbers stay Latin for clarity. */
fun localizedNumber(n: Int): String = n.toString()
