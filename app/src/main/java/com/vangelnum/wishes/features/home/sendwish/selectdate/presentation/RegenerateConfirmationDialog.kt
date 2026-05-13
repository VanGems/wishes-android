package com.vangelnum.wishes.features.home.sendwish.selectdate.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.presentation.crayon.CrayonConfirmationDialog
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonSky

@Composable
fun RegenerateConfirmationDialog(
    onShowRegenerateConfirmationDialogChange: (Boolean) -> Unit,
    onRegenerateKey: () -> Unit,
) {
    CrayonConfirmationDialog(
        title = stringResource(R.string.regenerate_key_confirmation_dialog_title),
        message = stringResource(R.string.regenerate_key_confirmation_dialog_message),
        confirmLabel = stringResource(R.string.regenerate_key_confirmation_dialog_confirm_button),
        dismissLabel = stringResource(R.string.regenerate_key_confirmation_dialog_dismiss_button),
        onConfirm = {
            onRegenerateKey()
            onShowRegenerateConfirmationDialogChange(false)
        },
        onDismiss = { onShowRegenerateConfirmationDialogChange(false) },
        accent = CrayonCoral,
        confirmFill = CrayonCoral,
        dismissFill = CrayonSky,
        seed = 137
    )
}
