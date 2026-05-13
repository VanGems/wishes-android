package com.vangelnum.wishes.features.home.sendwish.createwish.presentation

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.core.presentation.crayon.CrayonCard
import com.vangelnum.wishes.core.presentation.crayon.CrayonFlower
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.features.auth.core.utils.shareWish
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonLavender
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft

@Composable
fun SuccessSendWishContent(
    modifier: Modifier,
    key: String,
    wishImage: String,
    wishText: String,
    onNavigateToHomeScreen: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    Box(modifier = modifier.fillMaxSize()) {
        CrayonStar(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 26.dp, top = 24.dp),
            size = 24.dp, fillColor = CrayonSun, rotationDegrees = -10f, seed = 9
        )
        CrayonHeart(
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 26.dp, top = 48.dp),
            size = 20.dp, fillColor = CrayonCoral, rotationDegrees = 14f, seed = 7
        )
        CrayonFlower(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 28.dp, bottom = 80.dp),
            size = 28.dp, petalColor = CrayonLavender, rotationDegrees = -14f, seed = 23
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Center,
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
                            seed = 31,
                            wobbleAmount = 4.5f,
                            shadow = CrayonCoral.copy(alpha = 0.7f),
                            shadowOffset = 6.dp
                        )
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.happystate),
                        contentDescription = null,
                        modifier = Modifier.size(110.dp)
                    )
                }
                CrayonSparkle(
                    modifier = Modifier.align(Alignment.TopEnd),
                    size = 18.dp,
                    color = CrayonSun
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                stringResource(R.string.success_wish_created_title),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                color = PencilDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.crayonUnderline(
                    color = CrayonCoral,
                    strokeWidth = 4.dp,
                    seed = 43,
                    wobbleAmount = 4f
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            CrayonCard(
                modifier = Modifier.fillMaxWidth(),
                fillColor = CrayonSky.copy(alpha = 0.30f),
                shadow = PencilDark.copy(alpha = 0.4f),
                seed = 53,
                cornerRadius = 22.dp
            ) {
                Text(
                    stringResource(R.string.success_wish_created_instruction),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = PencilSoft,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(20.dp))

            CrayonButton(
                onClick = {
                    shareWish(key = key, wishText = wishText, wishImage = wishImage, context, scope)
                },
                modifier = Modifier.fillMaxWidth(),
                fillColor = CrayonSky,
                seed = 71
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CrayonHeart(size = 16.dp, fillColor = PaperWhite, strokeColor = PencilDark, rotationDegrees = -8f, seed = 87)
                    Text(
                        stringResource(R.string.share_the_wish),
                        color = PencilDark,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            CrayonButton(
                onClick = onNavigateToHomeScreen,
                modifier = Modifier.fillMaxWidth(),
                fillColor = CrayonCoral,
                seed = 99
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CrayonSparkle(size = 16.dp, color = CrayonSun)
                    Text(
                        stringResource(R.string.navigate_to_home_screen_button),
                        color = PencilDark,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                    )
                }
            }
        }
    }
}
