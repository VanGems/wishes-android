package com.vangelnum.wishes.core.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonPeach
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PencilDark

@Composable
fun ErrorScreen(
    errorMessage: String? = null,
    buttonMessage: String? = null,
    onButtonClick: (() -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
    contentAlignment: Alignment = Alignment.TopCenter,
    textStyle: TextStyle = LocalTextStyle.current,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") buttonShape: Shape? = null,
    customPadding: Dp? = null
) {
    Box(modifier = modifier, contentAlignment = contentAlignment) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
            modifier = Modifier
                .fillMaxSize()
                .padding(customPadding ?: 16.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CrayonHeart(size = 28.dp, fillColor = CrayonPeach, rotationDegrees = -10f, seed = 19)
                CrayonSparkle(size = 22.dp, color = CrayonSun)
                CrayonHeart(size = 24.dp, fillColor = CrayonCoral, rotationDegrees = 12f, seed = 47)
            }
            if (errorMessage != null) {
                Text(
                    errorMessage,
                    textAlign = TextAlign.Center,
                    color = PencilDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 8.dp),
                    style = textStyle.copy(fontWeight = FontWeight.Bold)
                )
            }
            if (buttonMessage != null && onButtonClick != null) {
                CrayonButton(
                    text = buttonMessage,
                    onClick = onButtonClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                )
            }
            if (content != null) content()
        }
    }
}
