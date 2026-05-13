package com.vangelnum.wishes.features.buns.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.core.presentation.crayon.CrayonCard
import com.vangelnum.wishes.core.presentation.crayon.CrayonCandy
import com.vangelnum.wishes.core.presentation.crayon.CrayonFlower
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonLavender
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonPeach
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark

@Composable
fun BunsScreen(
    onNavigateToHomeScreen: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CrayonStar(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 24.dp, top = 60.dp),
            size = 28.dp, fillColor = CrayonSun, rotationDegrees = -14f, seed = 11
        )
        CrayonHeart(
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 28.dp, top = 96.dp),
            size = 22.dp, fillColor = CrayonCoral, rotationDegrees = 14f, seed = 19
        )
        CrayonCandy(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 26.dp, bottom = 140.dp),
            size = 36.dp, bodyColor = CrayonPeach, stripeColor = CrayonCoral, rotationDegrees = -18f
        )
        CrayonFlower(
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 32.dp, bottom = 80.dp),
            size = 30.dp, petalColor = CrayonLavender, rotationDegrees = 12f, seed = 23
        )

        Column(
            modifier = Modifier.padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .crayonBorder(
                            color = PencilDark,
                            strokeWidth = 3.5.dp,
                            cornerRadius = 80.dp,
                            fill = CrayonMint.copy(alpha = 0.35f),
                            seed = 49,
                            wobbleAmount = 4.5f,
                            shadow = CrayonCoral.copy(alpha = 0.7f),
                            shadowOffset = 6.dp
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.happystate),
                        contentDescription = null,
                        modifier = Modifier.size(120.dp)
                    )
                }
                CrayonSparkle(
                    modifier = Modifier.align(Alignment.TopEnd).padding(end = 6.dp, top = 6.dp),
                    size = 20.dp, color = CrayonSun
                )
            }
            Spacer(modifier = Modifier.height(22.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CrayonStar(size = 22.dp, fillColor = CrayonCoral, rotationDegrees = -10f, seed = 37)
                Text(
                    text = "+100",
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
                    color = PencilDark,
                    modifier = Modifier.crayonUnderline(
                        color = CrayonSun,
                        strokeWidth = 4.dp,
                        seed = 61,
                        wobbleAmount = 4f
                    )
                )
                Image(
                    painter = painterResource(R.drawable.coin),
                    contentDescription = null,
                    modifier = Modifier.size(38.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

            CrayonCard(
                fillColor = CrayonSky.copy(alpha = 0.30f),
                shadow = PencilDark.copy(alpha = 0.45f),
                seed = 73,
                cornerRadius = 28.dp
            ) {
                Text(
                    stringResource(R.string.buns_info),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PencilDark,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            CrayonButton(
                onClick = onNavigateToHomeScreen,
                modifier = Modifier.fillMaxWidth(),
                fillColor = CrayonCoral,
                seed = 91
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CrayonHeart(size = 18.dp, fillColor = PaperWhite, strokeColor = PencilDark, rotationDegrees = 8f, seed = 99)
                    Text(
                        stringResource(R.string.thanks),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = PencilDark
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    CrayonSparkle(size = 16.dp, color = CrayonSun)
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewBunsScreen() {
    BunsScreen(onNavigateToHomeScreen = {})
}
