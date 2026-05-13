package com.vangelnum.wishes.core.presentation.crayon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft

@Composable
fun CrayonDialog(
    onDismissRequest: () -> Unit,
    title: String? = null,
    properties: DialogProperties = DialogProperties(),
    seed: Int = 41,
    accent: Color = CrayonCoral,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest, properties = properties) {
        Box(
            modifier = Modifier
                .padding(8.dp)
                .crayonBorder(
                    color = PencilDark,
                    strokeWidth = 3.dp,
                    cornerRadius = 28.dp,
                    fill = PaperWhite,
                    seed = seed,
                    wobbleAmount = 4f,
                    shadow = accent.copy(alpha = 0.55f),
                    shadowOffset = 6.dp
                )
                .padding(20.dp)
        ) {
            CompositionLocalProvider(LocalContentColor provides PencilDark) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (title != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CrayonSparkle(size = 18.dp, color = accent)
                            Text(
                                title,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                color = PencilDark,
                                modifier = Modifier.crayonUnderline(
                                    color = accent,
                                    strokeWidth = 3.dp,
                                    seed = seed + 5,
                                    wobbleAmount = 3.5f
                                )
                            )
                        }
                    }
                    content()
                }
            }
        }
    }
}

@Composable
fun CrayonConfirmationDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    accent: Color = CrayonCoral,
    confirmFill: Color = CrayonCoral,
    dismissFill: Color = CrayonSky,
    seed: Int = 53
) {
    CrayonDialog(
        onDismissRequest = onDismiss,
        title = title,
        accent = accent,
        seed = seed
    ) {
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = PencilSoft
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CrayonButton(
                text = dismissLabel,
                onClick = onDismiss,
                fillColor = dismissFill.copy(alpha = 0.45f),
                modifier = Modifier.weight(1f),
                seed = seed + 11
            )
            CrayonButton(
                text = confirmLabel,
                onClick = onConfirm,
                fillColor = confirmFill,
                modifier = Modifier.weight(1f),
                seed = seed + 17
            )
        }
    }
}
