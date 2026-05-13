package com.vangelnum.wishes.core.presentation.crayon

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonLavender
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonPeach
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PencilDark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun jitter(seed: Int, i: Int, amount: Float): Float {
    val n = ((seed * 9301 + i * 49297) and 0x7fffffff) % 233280
    return ((n / 233280f) - 0.5f) * amount
}

private fun DrawScope.drawStarPath(
    cx: Float,
    cy: Float,
    rOuter: Float,
    rInner: Float,
    fill: Color,
    stroke: Color,
    strokeWidthPx: Float,
    seed: Int = 5
) {
    val path = Path()
    val points = 5
    val step = (PI / points).toFloat()
    val rotOffset = -PI.toFloat() / 2f
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) rOuter else rInner
        val a = rotOffset + i * step
        val j1 = jitter(seed, i * 2, rOuter * 0.06f)
        val j2 = jitter(seed, i * 2 + 1, rOuter * 0.06f)
        val x = cx + cos(a.toDouble()).toFloat() * r + j1
        val y = cy + sin(a.toDouble()).toFloat() * r + j2
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = fill, style = Fill)
    drawPath(path, color = stroke, style = Stroke(width = strokeWidthPx))
}

@Composable
fun CrayonStar(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    fillColor: Color = CrayonSun,
    strokeColor: Color = PencilDark,
    strokeWidth: Dp = 2.dp,
    seed: Int = 5,
    rotationDegrees: Float = 0f
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val rOuter = this.size.minDimension / 2f * 0.92f
        val rInner = rOuter * 0.42f
        rotate(rotationDegrees, pivot = Offset(cx, cy)) {
            drawStarPath(cx, cy, rOuter, rInner, fillColor, strokeColor, strokeWidth.toPx(), seed)
        }
    }
}

@Composable
fun CrayonHeart(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    fillColor: Color = CrayonCoral,
    strokeColor: Color = PencilDark,
    strokeWidth: Dp = 2.dp,
    seed: Int = 9,
    rotationDegrees: Float = 0f
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        rotate(rotationDegrees, pivot = Offset(w / 2f, h / 2f)) {
            val path = Path().apply {
                fun j(i: Int) = jitter(seed, i, w * 0.04f)
                moveTo(w / 2f, h * 0.85f + j(0))
                cubicTo(
                    w * -0.05f + j(1), h * 0.55f + j(2),
                    w * 0.18f + j(3), h * 0.05f + j(4),
                    w / 2f, h * 0.30f + j(5)
                )
                cubicTo(
                    w * 0.82f + j(6), h * 0.05f + j(7),
                    w * 1.05f + j(8), h * 0.55f + j(9),
                    w / 2f, h * 0.85f + j(10)
                )
                close()
            }
            drawPath(path, color = fillColor, style = Fill)
            drawPath(path, color = strokeColor, style = Stroke(width = strokeWidth.toPx()))
        }
    }
}

@Composable
fun CrayonCloud(
    modifier: Modifier = Modifier,
    size: Dp = 60.dp,
    fillColor: Color = Color.White,
    strokeColor: Color = PencilDark,
    strokeWidth: Dp = 2.dp,
    seed: Int = 13
) {
    Canvas(modifier = modifier.size(size, size * 0.65f)) {
        val w = this.size.width
        val h = this.size.height
        fun j(i: Int) = jitter(seed, i, w * 0.025f)
        val path = Path().apply {
            moveTo(w * 0.15f + j(0), h * 0.75f + j(1))
            cubicTo(w * -0.05f + j(2), h * 0.75f + j(3), w * -0.05f + j(4), h * 0.45f + j(5), w * 0.18f + j(6), h * 0.45f + j(7))
            cubicTo(w * 0.15f + j(8), h * 0.05f + j(9), w * 0.55f + j(10), h * 0.05f + j(11), w * 0.55f + j(12), h * 0.40f + j(13))
            cubicTo(w * 0.65f + j(14), h * 0.10f + j(15), w * 0.95f + j(16), h * 0.20f + j(17), w * 0.85f + j(18), h * 0.50f + j(19))
            cubicTo(w * 1.08f + j(20), h * 0.55f + j(21), w * 1.05f + j(22), h * 0.78f + j(23), w * 0.85f + j(24), h * 0.78f + j(25))
            lineTo(w * 0.15f + j(26), h * 0.75f + j(27))
            close()
        }
        drawPath(path, color = fillColor, style = Fill)
        drawPath(path, color = strokeColor, style = Stroke(width = strokeWidth.toPx()))
    }
}

@Composable
fun CrayonFlower(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    petalColor: Color = CrayonCoral,
    centerColor: Color = CrayonSun,
    strokeColor: Color = PencilDark,
    strokeWidth: Dp = 1.8.dp,
    seed: Int = 21,
    petals: Int = 5,
    rotationDegrees: Float = 0f
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val petalR = this.size.minDimension / 2f * 0.4f
        val centerR = this.size.minDimension / 2f * 0.28f
        val orbit = this.size.minDimension / 2f * 0.55f
        rotate(rotationDegrees, pivot = Offset(cx, cy)) {
            for (i in 0 until petals) {
                val angle = i * (2 * PI / petals).toFloat()
                val px = cx + cos(angle.toDouble()).toFloat() * orbit
                val py = cy + sin(angle.toDouble()).toFloat() * orbit
                val j1 = jitter(seed, i, petalR * 0.1f)
                val j2 = jitter(seed, i + 100, petalR * 0.1f)
                val path = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            left = px - petalR + j1,
                            top = py - petalR + j2,
                            right = px + petalR + j1,
                            bottom = py + petalR + j2
                        )
                    )
                }
                drawPath(path, color = petalColor, style = Fill)
                drawPath(path, color = strokeColor, style = Stroke(width = strokeWidth.toPx()))
            }
            val centerPath = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = cx - centerR,
                        top = cy - centerR,
                        right = cx + centerR,
                        bottom = cy + centerR
                    )
                )
            }
            drawPath(centerPath, color = centerColor, style = Fill)
            drawPath(centerPath, color = strokeColor, style = Stroke(width = strokeWidth.toPx()))
        }
    }
}

@Composable
fun CrayonCandy(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    bodyColor: Color = CrayonPeach,
    stripeColor: Color = CrayonCoral,
    strokeColor: Color = PencilDark,
    strokeWidth: Dp = 1.8.dp,
    rotationDegrees: Float = -15f
) {
    Canvas(modifier = modifier.size(size, size * 0.55f)) {
        val w = this.size.width
        val h = this.size.height
        rotate(rotationDegrees, pivot = Offset(w / 2f, h / 2f)) {
            val body = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = w * 0.18f,
                        top = h * 0.18f,
                        right = w * 0.82f,
                        bottom = h * 0.82f
                    )
                )
            }
            drawPath(body, color = bodyColor, style = Fill)
            drawPath(body, color = strokeColor, style = Stroke(width = strokeWidth.toPx()))

            val leftWrap = Path().apply {
                moveTo(w * 0.18f, h * 0.5f)
                lineTo(0f, h * 0.15f)
                lineTo(w * 0.08f, h * 0.5f)
                lineTo(0f, h * 0.85f)
                close()
            }
            val rightWrap = Path().apply {
                moveTo(w * 0.82f, h * 0.5f)
                lineTo(w, h * 0.15f)
                lineTo(w * 0.92f, h * 0.5f)
                lineTo(w, h * 0.85f)
                close()
            }
            drawPath(leftWrap, color = bodyColor, style = Fill)
            drawPath(leftWrap, color = strokeColor, style = Stroke(width = strokeWidth.toPx()))
            drawPath(rightWrap, color = bodyColor, style = Fill)
            drawPath(rightWrap, color = strokeColor, style = Stroke(width = strokeWidth.toPx()))

            for (k in 0 until 3) {
                val xStart = w * (0.30f + k * 0.18f)
                drawLine(
                    color = stripeColor,
                    start = Offset(xStart, h * 0.25f),
                    end = Offset(xStart + w * 0.05f, h * 0.75f),
                    strokeWidth = strokeWidth.toPx() * 1.5f
                )
            }
        }
    }
}

@Composable
fun CrayonSparkle(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    color: Color = CrayonSun,
    strokeWidth: Dp = 2.2.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension / 2f * 0.9f
        val sw = strokeWidth.toPx()
        drawLine(color = color, start = Offset(cx, cy - r), end = Offset(cx, cy + r), strokeWidth = sw)
        drawLine(color = color, start = Offset(cx - r, cy), end = Offset(cx + r, cy), strokeWidth = sw)
        drawLine(color = color, start = Offset(cx - r * 0.6f, cy - r * 0.6f), end = Offset(cx + r * 0.6f, cy + r * 0.6f), strokeWidth = sw)
        drawLine(color = color, start = Offset(cx - r * 0.6f, cy + r * 0.6f), end = Offset(cx + r * 0.6f, cy - r * 0.6f), strokeWidth = sw)
    }
}

object CrayonPalette {
    val all = listOf(CrayonCoral, CrayonSky, CrayonSun, CrayonMint, CrayonLavender, CrayonPeach)
    fun pick(seed: Int): Color {
        val idx = ((seed * 2654435761L) and 0x7fffffff).toInt() % all.size
        return all[idx]
    }
}
