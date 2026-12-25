package com.tourisain.xiangu.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class Glyph { SETTINGS, BACK, PLUS, EDIT, TRASH, CLOSE, CHECK, IMAGE, SEARCH }

/** Hand-drawn line glyphs keep the UI free of a generic icon pack. */
@Composable
fun GlyphIcon(
    glyph: Glyph,
    modifier: Modifier = Modifier,
    tint: Color = Ink,
    strokeWidth: Dp = 1.45.dp
) {
    Canvas(modifier.size(21.dp)) {
        val w = size.width
        val h = size.height
        val sw = strokeWidth.toPx()
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (glyph) {
            Glyph.SETTINGS -> {
                val xs = floatArrayOf(0.16f, 0.84f)
                val ys = floatArrayOf(0.30f, 0.52f, 0.74f)
                val knobs = floatArrayOf(0.64f, 0.37f, 0.70f)
                ys.forEachIndexed { i, y ->
                    drawLine(tint, Offset(w * xs[0], h * y), Offset(w * xs[1], h * y), sw, StrokeCap.Round)
                    drawCircle(tint, radius = w * 0.062f, center = Offset(w * knobs[i], h * y))
                    drawCircle(
                        LimeWhiteLight,
                        radius = w * 0.022f,
                        center = Offset(w * knobs[i], h * y)
                    )
                }
            }

            Glyph.BACK -> {
                val p = Path().apply {
                    moveTo(w * 0.62f, h * 0.21f)
                    lineTo(w * 0.36f, h * 0.50f)
                    lineTo(w * 0.62f, h * 0.79f)
                }
                drawPath(p, tint, style = stroke)
            }

            Glyph.PLUS -> {
                drawLine(tint, Offset(w * 0.50f, h * 0.23f), Offset(w * 0.50f, h * 0.77f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.23f, h * 0.50f), Offset(w * 0.77f, h * 0.50f), sw, StrokeCap.Round)
            }

            Glyph.EDIT -> {
                val p = Path().apply {
                    moveTo(w * 0.25f, h * 0.75f)
                    lineTo(w * 0.31f, h * 0.56f)
                    lineTo(w * 0.66f, h * 0.21f)
                    lineTo(w * 0.79f, h * 0.34f)
                    lineTo(w * 0.44f, h * 0.69f)
                    close()
                }
                drawPath(p, tint, style = stroke)
                drawLine(tint, Offset(w * 0.34f, h * 0.53f), Offset(w * 0.47f, h * 0.66f), sw * 0.8f)
            }

            Glyph.TRASH -> {
                drawLine(tint, Offset(w * 0.26f, h * 0.30f), Offset(w * 0.74f, h * 0.30f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.41f, h * 0.22f), Offset(w * 0.59f, h * 0.22f), sw, StrokeCap.Round)
                val p = Path().apply {
                    moveTo(w * 0.34f, h * 0.34f)
                    lineTo(w * 0.38f, h * 0.80f)
                    lineTo(w * 0.62f, h * 0.80f)
                    lineTo(w * 0.66f, h * 0.34f)
                }
                drawPath(p, tint, style = stroke)
                drawLine(tint, Offset(w * 0.46f, h * 0.43f), Offset(w * 0.47f, h * 0.71f), sw * 0.7f)
                drawLine(tint, Offset(w * 0.54f, h * 0.43f), Offset(w * 0.53f, h * 0.71f), sw * 0.7f)
            }

            Glyph.CLOSE -> {
                drawLine(tint, Offset(w * 0.28f, h * 0.28f), Offset(w * 0.72f, h * 0.72f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.72f, h * 0.28f), Offset(w * 0.28f, h * 0.72f), sw, StrokeCap.Round)
            }

            Glyph.CHECK -> {
                val p = Path().apply {
                    moveTo(w * 0.24f, h * 0.52f)
                    lineTo(w * 0.43f, h * 0.70f)
                    lineTo(w * 0.77f, h * 0.31f)
                }
                drawPath(p, tint, style = stroke)
            }

            Glyph.SEARCH -> {
                drawCircle(
                    tint,
                    radius = w * 0.16f,
                    center = Offset(w * 0.43f, h * 0.43f),
                    style = stroke
                )
                drawLine(
                    tint,
                    Offset(w * 0.55f, h * 0.55f),
                    Offset(w * 0.80f, h * 0.80f),
                    sw,
                    StrokeCap.Round
                )
            }

            Glyph.IMAGE -> {
                val left = w * 0.18f
                val top = h * 0.24f
                val right = w * 0.82f
                val bottom = h * 0.76f
                drawLine(tint, Offset(left, top), Offset(right, top), sw, StrokeCap.Round)
                drawLine(tint, Offset(right, top), Offset(right, bottom), sw, StrokeCap.Round)
                drawLine(tint, Offset(right, bottom), Offset(left, bottom), sw, StrokeCap.Round)
                drawLine(tint, Offset(left, bottom), Offset(left, top), sw, StrokeCap.Round)
                drawCircle(tint, radius = w * 0.042f, center = Offset(w * 0.33f, h * 0.38f))
                val p = Path().apply {
                    moveTo(w * 0.25f, h * 0.68f)
                    lineTo(w * 0.43f, h * 0.49f)
                    lineTo(w * 0.55f, h * 0.61f)
                    lineTo(w * 0.64f, h * 0.51f)
                    lineTo(w * 0.76f, h * 0.68f)
                }
                drawPath(p, tint, style = stroke)
            }
        }
    }
}

@Composable
fun StarRating(
    value: Int,
    modifier: Modifier = Modifier,
    onValueChange: ((Int) -> Unit)? = null,
    starSize: Dp = 15.dp,
    spacing: Dp = 4.dp,
    tint: Color = Ink
) {
    Row(
        modifier = modifier.semantics {
            contentDescription = "评分 $value / 5"
            if (onValueChange != null) role = Role.Button
        },
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(5) { index ->
            val filled = index < value
            Box(
                modifier = Modifier
                    .size(if (onValueChange != null) 30.dp else starSize + 1.dp)
                    .then(
                        if (onValueChange != null) {
                            Modifier.clickable(
                                interactionSource = null,
                                indication = null,
                                onClick = { onValueChange(if (value == index + 1) 0 else index + 1) }
                            )
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(starSize)) {
                    val path = starPath(
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.minDimension * 0.47f,
                        innerRadius = size.minDimension * 0.205f
                    )
                    if (filled) {
                        drawPath(path, tint)
                    } else {
                        drawPath(
                            path,
                            tint.copy(alpha = 0.34f),
                            style = Stroke(width = 0.9.dp.toPx(), join = StrokeJoin.Round)
                        )
                    }
                }
            }
        }
    }
}

private fun starPath(center: Offset, radius: Float, innerRadius: Float): Path {
    val path = Path()
    val points = 5
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) radius else innerRadius
        val angle = -PI / 2 + i * PI / points
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
