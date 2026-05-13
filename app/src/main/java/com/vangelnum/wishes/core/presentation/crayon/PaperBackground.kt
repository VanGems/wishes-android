package com.vangelnum.wishes.core.presentation.crayon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonLavender
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonPeach
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilFaint

@Composable
fun PaperBackground(
    modifier: Modifier = Modifier,
    showDots: Boolean = true,
    dotColor: Color = PencilFaint.copy(alpha = 0.25f),
    background: Color = PaperWhite,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(background)
            .then(
                if (showDots) Modifier.drawBehind {
                    val step = 28.dp.toPx()
                    val radius = 1.4.dp.toPx()
                    val cols = (size.width / step).toInt() + 1
                    val rows = (size.height / step).toInt() + 1
                    for (r in 0..rows) {
                        for (c in 0..cols) {
                            drawCircle(
                                color = dotColor,
                                radius = radius,
                                center = Offset(c * step + step / 2f, r * step + step / 2f)
                            )
                        }
                    }
                } else Modifier
            ),
        content = content
    )
}

@Composable
fun BoxScope.PaperDecorations(alpha: Float = 0.6f) {
    Box(modifier = Modifier.fillMaxSize().alpha(alpha)) {
        CrayonStar(
            modifier = Modifier.offset(x = 24.dp, y = 80.dp),
            size = 26.dp,
            fillColor = CrayonSun,
            rotationDegrees = -12f
        )
        CrayonHeart(
            modifier = Modifier.offset(x = 300.dp, y = 60.dp),
            size = 22.dp,
            fillColor = CrayonCoral,
            rotationDegrees = 18f
        )
        CrayonCloud(
            modifier = Modifier.offset(x = 260.dp, y = 160.dp),
            size = 56.dp
        )
        CrayonSparkle(
            modifier = Modifier.offset(x = 180.dp, y = 110.dp),
            size = 18.dp,
            color = CrayonLavender
        )
        CrayonFlower(
            modifier = Modifier.offset(x = 40.dp, y = 540.dp),
            size = 38.dp,
            petalColor = CrayonLavender,
            rotationDegrees = 14f
        )
        CrayonStar(
            modifier = Modifier.offset(x = 320.dp, y = 520.dp),
            size = 20.dp,
            fillColor = CrayonMint,
            rotationDegrees = 24f
        )
        CrayonCandy(
            modifier = Modifier.offset(x = 280.dp, y = 660.dp),
            size = 36.dp,
            bodyColor = CrayonPeach,
            stripeColor = CrayonCoral,
            rotationDegrees = -22f
        )
        CrayonHeart(
            modifier = Modifier.offset(x = 70.dp, y = 720.dp),
            size = 18.dp,
            fillColor = CrayonSky,
            rotationDegrees = -8f
        )
    }
}
