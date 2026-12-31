package com.glasslauncher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

enum class Glyph { SEARCH, WIFI, BLUETOOTH, FLASHLIGHT, SUN, SPEAKER }

/** Small original line icons, drawn so no icon library is needed. */
@Composable
fun GlyphIcon(glyph: Glyph, size: Dp = 24.dp, color: Color = Color.White) {
    Canvas(Modifier.size(size)) {
        val s = this.size.minDimension
        val w = s * 0.09f
        fun at(x: Float, y: Float) = Offset(x * s, y * s)
        fun line(a: Offset, b: Offset) = drawLine(color, a, b, w, StrokeCap.Round)
        when (glyph) {
            Glyph.SEARCH -> {
                drawCircle(color, s * 0.28f, at(0.43f, 0.43f), style = Stroke(w))
                line(at(0.64f, 0.64f), at(0.86f, 0.86f))
            }
            Glyph.WIFI -> {
                listOf(0.62f, 0.40f, 0.18f).forEach { r ->
                    drawArc(
                        color, 225f, 90f, false,
                        topLeft = at(0.5f - r, 0.78f - r),
                        size = Size(2 * r * s, 2 * r * s),
                        style = Stroke(w, cap = StrokeCap.Round),
                    )
                }
                drawCircle(color, w * 0.8f, at(0.5f, 0.78f))
            }
            Glyph.BLUETOOTH -> {
                val path = Path().apply {
                    moveTo(0.28f * s, 0.30f * s)
                    lineTo(0.72f * s, 0.70f * s)
                    lineTo(0.50f * s, 0.90f * s)
                    lineTo(0.50f * s, 0.10f * s)
                    lineTo(0.72f * s, 0.30f * s)
                    lineTo(0.28f * s, 0.70f * s)
                }
                drawPath(path, color, style = Stroke(w, cap = StrokeCap.Round))
            }
            Glyph.FLASHLIGHT -> {
                drawRoundRect(color, at(0.30f, 0.10f), Size(0.40f * s, 0.20f * s), CornerRadius(w))
                drawRoundRect(color, at(0.38f, 0.36f), Size(0.24f * s, 0.54f * s), CornerRadius(w))
            }
            Glyph.SUN -> {
                drawCircle(color, s * 0.18f, at(0.5f, 0.5f))
                for (i in 0 until 8) {
                    val a = i * Math.PI.toFloat() / 4f
                    line(
                        at(0.5f + 0.30f * cos(a), 0.5f + 0.30f * sin(a)),
                        at(0.5f + 0.42f * cos(a), 0.5f + 0.42f * sin(a)),
                    )
                }
            }
            Glyph.SPEAKER -> {
                val path = Path().apply {
                    moveTo(0.10f * s, 0.36f * s)
                    lineTo(0.28f * s, 0.36f * s)
                    lineTo(0.52f * s, 0.16f * s)
                    lineTo(0.52f * s, 0.84f * s)
                    lineTo(0.28f * s, 0.64f * s)
                    lineTo(0.10f * s, 0.64f * s)
                    close()
                }
                drawPath(path, color)
                listOf(0.18f, 0.32f).forEach { r ->
                    drawArc(
                        color, -45f, 90f, false,
                        topLeft = at(0.56f - r, 0.5f - r),
                        size = Size(2 * r * s, 2 * r * s),
                        style = Stroke(w, cap = StrokeCap.Round),
                    )
                }
            }
        }
    }
}
