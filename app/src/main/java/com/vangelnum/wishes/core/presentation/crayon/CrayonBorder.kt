package com.vangelnum.wishes.core.presentation.crayon

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max

private fun wobble(seed: Int, i: Int, amount: Float): Float {
    val n = ((seed * 9301 + i * 49297) and 0x7fffffff) % 233280
    return ((n / 233280f) - 0.5f) * amount
}

private fun DrawScope.buildWobblyRect(
    cornerRadius: Float,
    seed: Int,
    wobbleAmount: Float
): Path {
    val w = size.width
    val h = size.height
    val cr = cornerRadius.coerceAtMost(minOf(w, h) / 2f)
    val path = Path()
    fun j(i: Int) = wobble(seed, i, wobbleAmount)

    path.moveTo(cr + j(1), 0f + j(2))
    path.lineTo(w - cr + j(3), 0f + j(4))
    path.cubicTo(
        w + j(5), 0f + j(6),
        w + j(7), cr + j(8),
        w + j(9), cr + j(10)
    )
    path.lineTo(w + j(11), h - cr + j(12))
    path.cubicTo(
        w + j(13), h + j(14),
        w - cr + j(15), h + j(16),
        w - cr + j(17), h + j(18)
    )
    path.lineTo(cr + j(19), h + j(20))
    path.cubicTo(
        0f + j(21), h + j(22),
        0f + j(23), h - cr + j(24),
        0f + j(25), h - cr + j(26)
    )
    path.lineTo(0f + j(27), cr + j(28))
    path.cubicTo(
        0f + j(29), 0f + j(30),
        cr + j(31), 0f + j(32),
        cr + j(33), 0f + j(34)
    )
    path.close()
    return path
}

fun Modifier.crayonBorder(
    color: Color,
    strokeWidth: Dp = 3.dp,
    cornerRadius: Dp = 22.dp,
    fill: Color = Color.Unspecified,
    seed: Int = 7,
    wobbleAmount: Float = 4f,
    shadow: Color? = null,
    shadowOffset: Dp = 4.dp
): Modifier = this.drawBehind {
    val sw = strokeWidth.toPx()
    val cr = cornerRadius.toPx()
    if (shadow != null) {
        val off = shadowOffset.toPx()
        val shadowPath = Path().apply { addPath(buildWobblyRect(cr, seed + 31, wobbleAmount), Offset(off, off)) }
        drawPath(shadowPath, color = shadow, style = Fill)
    }
    val path = buildWobblyRect(cr, seed, wobbleAmount)
    if (fill != Color.Unspecified) {
        drawPath(path, color = fill, style = Fill)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = sw)
    )
}

fun Modifier.crayonFill(
    color: Color,
    cornerRadius: Dp = 22.dp,
    seed: Int = 7,
    wobbleAmount: Float = 4f
): Modifier = this.drawBehind {
    val cr = cornerRadius.toPx()
    val path = buildWobblyRect(cr, seed, wobbleAmount)
    drawPath(path, color = color, style = Fill)
}

fun Modifier.crayonUnderline(
    color: Color,
    strokeWidth: Dp = 2.5.dp,
    seed: Int = 3,
    wobbleAmount: Float = 3f
): Modifier = this.drawWithContent {
    drawContent()
    val y = size.height - max(1f, strokeWidth.toPx() / 2f)
    val w = size.width
    val path = Path().apply {
        moveTo(0f, y + wobble(seed, 1, wobbleAmount))
        val mid1x = w * 0.33f
        val mid2x = w * 0.66f
        cubicTo(
            mid1x, y + wobble(seed, 2, wobbleAmount * 1.5f),
            mid2x, y + wobble(seed, 3, wobbleAmount * 1.5f),
            w, y + wobble(seed, 4, wobbleAmount)
        )
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth.toPx())
    )
}

@Composable
fun CrayonScribbleLine(
    modifier: Modifier = Modifier,
    color: Color,
    strokeWidth: Dp = 2.5.dp,
    seed: Int = 11
) {
    Box(
        modifier = modifier.drawBehind {
            val y = size.height / 2f
            val w = size.width
            val segments = 6
            val path = Path().apply {
                moveTo(0f, y + wobble(seed, 0, 6f))
                for (k in 1..segments) {
                    val x = w * k / segments
                    val controlX = w * (k - 0.5f) / segments
                    val controlY = y + wobble(seed, k * 2, 8f)
                    val endY = y + wobble(seed, k * 2 + 1, 4f)
                    quadraticBezierTo(controlX, controlY, x, endY)
                }
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = strokeWidth.toPx())
            )
        }
    )
}
