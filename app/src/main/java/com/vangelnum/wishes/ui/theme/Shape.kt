package com.vangelnum.wishes.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

class WobblyShape(
    private val cornerRadius: Float = 60f,
    private val wobbleSeed: Int = 7,
    private val wobbleAmount: Float = 6f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val cr = cornerRadius.coerceAtMost(size.minDimension / 2f)
        val path = Path()
        val w = size.width
        val h = size.height

        fun jitter(i: Int): Float {
            val n = ((wobbleSeed * 9301 + i * 49297) % 233280)
            return ((n / 233280f) - 0.5f) * wobbleAmount
        }

        path.moveTo(cr + jitter(1), 0f + jitter(2))
        path.lineTo(w - cr + jitter(3), 0f + jitter(4))
        path.cubicTo(
            w + jitter(5), 0f + jitter(6),
            w + jitter(7), cr + jitter(8),
            w + jitter(9), cr + jitter(10)
        )
        path.lineTo(w + jitter(11), h - cr + jitter(12))
        path.cubicTo(
            w + jitter(13), h + jitter(14),
            w - cr + jitter(15), h + jitter(16),
            w - cr + jitter(17), h + jitter(18)
        )
        path.lineTo(cr + jitter(19), h + jitter(20))
        path.cubicTo(
            0f + jitter(21), h + jitter(22),
            0f + jitter(23), h - cr + jitter(24),
            0f + jitter(25), h - cr + jitter(26)
        )
        path.lineTo(0f + jitter(27), cr + jitter(28))
        path.cubicTo(
            0f + jitter(29), 0f + jitter(30),
            cr + jitter(31), 0f + jitter(32),
            cr + jitter(33), 0f + jitter(34)
        )
        path.close()

        return Outline.Generic(path)
    }
}

class BlobShape(
    private val seed: Int = 13,
    private val bumps: Int = 8,
    private val variance: Float = 0.08f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseR = minOf(size.width, size.height) / 2f
        val path = Path()
        val step = (2 * PI / bumps).toFloat()

        for (i in 0 until bumps) {
            val angle = i * step
            val n = ((seed * 1103515245 + i * 12345) and 0x7fffffff)
            val pct = (n % 1000) / 1000f
            val r = baseR * (1f - variance + pct * variance * 2f)
            val x = cx + cos(angle.toDouble()).toFloat() * r
            val y = cy + sin(angle.toDouble()).toFloat() * r
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}
