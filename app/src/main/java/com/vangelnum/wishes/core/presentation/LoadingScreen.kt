package com.vangelnum.wishes.core.presentation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonLavender
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PencilDark

@Composable
private fun CrayonSpinner(size: Dp, strokeWidth: Dp = 4.dp) {
    val infinite = rememberInfiniteTransition(label = "spinner")
    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinner_rotation"
    )
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer { rotationZ = rotation },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = this.size.minDimension / 2f * 0.85f
            val sw = strokeWidth.toPx()
            val colors = listOf(CrayonCoral, CrayonSky, CrayonSun, CrayonMint, CrayonLavender)
            val arcCount = 5
            val sweep = (2 * Math.PI / arcCount).toFloat()
            for (i in 0 until arcCount) {
                val a = i * sweep
                val a2 = a + sweep * 0.75f
                val path = Path().apply {
                    val x1 = cx + r * kotlin.math.cos(a.toDouble()).toFloat()
                    val y1 = cy + r * kotlin.math.sin(a.toDouble()).toFloat()
                    val x2 = cx + r * kotlin.math.cos(a2.toDouble()).toFloat()
                    val y2 = cy + r * kotlin.math.sin(a2.toDouble()).toFloat()
                    moveTo(x1, y1)
                    val mid = (a + a2) / 2f
                    val ctrlR = r * 1.2f
                    val cxC = cx + ctrlR * kotlin.math.cos(mid.toDouble()).toFloat()
                    val cyC = cy + ctrlR * kotlin.math.sin(mid.toDouble()).toFloat()
                    quadraticBezierTo(cxC, cyC, x2, y2)
                }
                drawPath(
                    path = path,
                    color = colors[i % colors.size],
                    style = Stroke(width = sw)
                )
            }
            drawCircle(
                color = PencilDark.copy(alpha = 0.0f),
                radius = r,
                center = Offset(cx, cy)
            )
        }
    }
}

@Composable
fun LoadingScreen(
    loadingText: String? = null,
    contentAlignment: Alignment = Alignment.Center,
    textAlign: TextAlign = TextAlign.Center,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = contentAlignment) {
        Column(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                CrayonSpinner(size = 88.dp, strokeWidth = 5.dp)
                val infinite = rememberInfiniteTransition(label = "heart")
                val scale by infinite.animateFloat(
                    initialValue = 0.85f,
                    targetValue = 1.15f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 700, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "heart_scale"
                )
                CrayonHeart(
                    modifier = Modifier.graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
                    size = 32.dp,
                    fillColor = CrayonCoral,
                    rotationDegrees = -6f
                )
            }
            if (loadingText != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CrayonStar(size = 16.dp, fillColor = CrayonSun, rotationDegrees = -14f, seed = 7)
                    Text(
                        loadingText,
                        textAlign = textAlign,
                        color = PencilDark,
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black
                        )
                    )
                    CrayonStar(size = 16.dp, fillColor = CrayonSky, rotationDegrees = 14f, seed = 41)
                }
            }
        }
    }
}

@Composable
fun SmallLoadingIndicator(modifier: Modifier = Modifier, text: String? = null) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CrayonSpinner(size = 40.dp, strokeWidth = 3.dp)
            if (text != null) {
                Text(
                    text,
                    color = PencilDark,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
fun CrayonLoadingDots(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "dots")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dots_t"
    )
    Row(
        modifier = modifier.height(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val colors = listOf(CrayonCoral, CrayonSky, CrayonSun)
        repeat(3) { idx ->
            val phase = (t + idx * 0.18f) % 1f
            val bump = kotlin.math.sin((phase * 2 * Math.PI).toFloat()).coerceAtLeast(0f)
            Box(
                modifier = Modifier
                    .size((8 + bump * 6).dp)
                    .graphicsLayer { translationY = -bump * 6.dp.toPx() }
            ) {
                CrayonSparkle(size = (8 + bump * 6).dp, color = colors[idx])
            }
        }
    }
}
