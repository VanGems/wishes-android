package com.vangelnum.wishes.features.comments.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.ErrorScreen
import com.vangelnum.wishes.core.presentation.LoadingScreen
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.features.comments.data.model.CommentDto
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonLavender
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonPeach
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft

@Composable
fun CommentsScreen(
    state: CommentsUiState,
    onEvent: (CommentsEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<CommentDto?>(null) }
    var editingText by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf<Long?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            stringResource(R.string.comments_title),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
            color = PencilDark,
            modifier = Modifier.crayonUnderline(
                color = CrayonCoral,
                strokeWidth = 4.dp,
                seed = 503,
                wobbleAmount = 4f
            )
        )
        Spacer(Modifier.size(12.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (val s = state.comments) {
                is UiState.Loading -> LoadingScreen(stringResource(R.string.loading))
                is UiState.Error -> ErrorScreen(s.message)
                is UiState.Idle -> {}
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                stringResource(R.string.comments_empty),
                                color = PencilSoft
                            )
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(s.data, key = { it.id }) { comment ->
                                CommentRow(
                                    comment = comment,
                                    onEdit = {
                                        editing = comment
                                        editingText = comment.text
                                    },
                                    onDelete = { confirmDelete = comment.id }
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.size(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it.take(2000) },
                modifier = Modifier.weight(1f),
                placeholder = { Text(stringResource(R.string.comments_input_placeholder)) },
                enabled = !state.isSending,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                maxLines = 4
            )
            IconButton(
                onClick = {
                    if (input.isNotBlank()) {
                        onEvent(CommentsEvent.Send(input))
                        input = ""
                    }
                },
                enabled = !state.isSending && input.isNotBlank(),
                modifier = Modifier.crayonBorder(
                    color = PencilDark,
                    strokeWidth = 2.dp,
                    cornerRadius = 22.dp,
                    fill = CrayonMint.copy(alpha = 0.5f),
                    seed = 521,
                    wobbleAmount = 3f
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.comments_send),
                    tint = PencilDark
                )
            }
        }
    }

    editing?.let { current ->
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(stringResource(R.string.comments_edit)) },
            text = {
                OutlinedTextField(
                    value = editingText,
                    onValueChange = { editingText = it.take(2000) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 6
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEvent(CommentsEvent.Update(current.id, editingText))
                        editing = null
                    },
                    enabled = editingText.isNotBlank()
                ) { Text(stringResource(R.string.comments_save)) }
            },
            dismissButton = {
                TextButton(onClick = { editing = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    confirmDelete?.let { id ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text(stringResource(R.string.comments_delete)) },
            text = { Text(stringResource(R.string.comments_delete) + "?") },
            confirmButton = {
                TextButton(onClick = {
                    onEvent(CommentsEvent.Delete(id))
                    confirmDelete = null
                }) { Text(stringResource(R.string.confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    state.errorMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { onEvent(CommentsEvent.ClearError) },
            confirmButton = {
                TextButton(onClick = { onEvent(CommentsEvent.ClearError) }) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            text = { Text(msg) }
        )
    }
}

@Composable
private fun CommentRow(
    comment: CommentDto,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.dp,
                cornerRadius = 20.dp,
                fill = CrayonLavender.copy(alpha = 0.20f),
                seed = (comment.id * 37).toInt() and 0x7f,
                wobbleAmount = 3f
            )
            .padding(12.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White)
        ) {
            if (!comment.author.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = comment.author.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    comment.author.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    color = PencilDark,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    formatRelative(comment.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = PencilSoft
                )
            }
            Spacer(Modifier.size(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PaperWhite)
                    .padding(10.dp)
            ) {
                Text(comment.text, color = PencilDark)
            }
            if (comment.canEdit || comment.canDelete) {
                Spacer(Modifier.size(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (comment.canEdit) {
                        IconButton(onClick = onEdit) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = stringResource(R.string.comments_edit),
                                tint = PencilSoft
                            )
                        }
                    }
                    if (comment.canDelete) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.comments_delete),
                                tint = CrayonCoral
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatRelative(iso: String): String {
    return iso.take(16).replace('T', ' ')
}
