package com.vangelnum.wishes.features.friends.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.ErrorScreen
import com.vangelnum.wishes.core.presentation.LoadingScreen
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.features.friends.data.model.FriendDto
import com.vangelnum.wishes.features.friends.data.model.UserSearchDto
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonLavender
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonPeach
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft

@Composable
fun FriendsScreen(
    state: FriendsUiState,
    onEvent: (FriendsEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSearch by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.friends),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = PencilDark,
                modifier = Modifier.crayonUnderline(
                    color = CrayonCoral,
                    strokeWidth = 4.dp,
                    seed = 401,
                    wobbleAmount = 4f
                )
            )
            IconButton(
                onClick = { showSearch = true },
                modifier = Modifier.crayonBorder(
                    color = PencilDark,
                    strokeWidth = 2.dp,
                    cornerRadius = 22.dp,
                    fill = CrayonSky.copy(alpha = 0.5f),
                    seed = 419,
                    wobbleAmount = 3f
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = stringResource(R.string.friends_search_users),
                    tint = PencilDark
                )
            }
        }
        Spacer(modifier = Modifier.size(12.dp))
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = PaperWhite,
            contentColor = PencilDark
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(stringResource(R.string.friends_tab_mine)) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    val incomingCount = (state.incoming as? UiState.Success)?.data?.size ?: 0
                    Text(
                        if (incomingCount > 0) "${stringResource(R.string.friends_tab_incoming)} ($incomingCount)"
                        else stringResource(R.string.friends_tab_incoming)
                    )
                }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text(stringResource(R.string.friends_tab_outgoing)) }
            )
        }
        Spacer(modifier = Modifier.size(8.dp))
        when (selectedTab) {
            0 -> FriendsList(
                state = state.friends,
                emptyText = stringResource(R.string.friends_no_friends),
                trailing = { friend -> FriendRowActions(friend, onEvent, isFriend = true) }
            )
            1 -> FriendsList(
                state = state.incoming,
                emptyText = stringResource(R.string.friends_no_incoming),
                trailing = { friend ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CrayonButton(
                            text = stringResource(R.string.friends_accept),
                            onClick = { onEvent(FriendsEvent.Accept(friend.friendshipId)) },
                            fillColor = CrayonMint,
                            seed = (friend.friendshipId * 11).toInt() and 0xff
                        )
                        CrayonButton(
                            text = stringResource(R.string.friends_decline),
                            onClick = { onEvent(FriendsEvent.Remove(friend.friendshipId)) },
                            fillColor = CrayonPeach,
                            seed = (friend.friendshipId * 13).toInt() and 0xff
                        )
                    }
                }
            )
            else -> FriendsList(
                state = state.outgoing,
                emptyText = stringResource(R.string.friends_no_outgoing),
                trailing = { friend ->
                    CrayonButton(
                        text = stringResource(R.string.friends_cancel_request),
                        onClick = { onEvent(FriendsEvent.Remove(friend.friendshipId)) },
                        fillColor = CrayonPeach,
                        seed = (friend.friendshipId * 17).toInt() and 0xff
                    )
                }
            )
        }
    }

    if (showSearch) {
        SearchUsersDialog(
            state = state.searchResults,
            onSearch = { onEvent(FriendsEvent.Search(it)) },
            onSendRequest = { onEvent(FriendsEvent.SendRequest(it)) },
            onDismiss = {
                showSearch = false
                onEvent(FriendsEvent.ClearSearch)
            }
        )
    }

    state.errorMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { onEvent(FriendsEvent.ClearError) },
            confirmButton = {
                TextButton(onClick = { onEvent(FriendsEvent.ClearError) }) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            text = { Text(msg) }
        )
    }
}

@Composable
private fun FriendsList(
    state: UiState<List<FriendDto>>,
    emptyText: String,
    trailing: @Composable (FriendDto) -> Unit
) {
    when (state) {
        is UiState.Loading -> LoadingScreen(stringResource(R.string.loading))
        is UiState.Error -> ErrorScreen(state.message)
        is UiState.Idle -> {}
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emptyText, color = PencilSoft, style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.data, key = { it.friendshipId }) { friend ->
                        FriendRow(friend = friend, trailing = { trailing(friend) })
                    }
                }
            }
        }
    }
}

@Composable
private fun FriendRow(
    friend: FriendDto,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.5.dp,
                cornerRadius = 22.dp,
                fill = CrayonLavender.copy(alpha = 0.25f),
                seed = (friend.friendshipId * 19).toInt() and 0x7f,
                wobbleAmount = 3f,
                shadow = PencilDark.copy(alpha = 0.4f),
                shadowOffset = 3.dp
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White)
        ) {
            if (!friend.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = friend.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                friend.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = PencilDark
            )
            Text(
                friend.email,
                style = MaterialTheme.typography.bodySmall,
                color = PencilSoft
            )
        }
        trailing()
    }
}

@Composable
private fun FriendRowActions(friend: FriendDto, onEvent: (FriendsEvent) -> Unit, isFriend: Boolean) {
    CrayonButton(
        text = stringResource(R.string.friends_remove),
        onClick = { onEvent(FriendsEvent.Remove(friend.friendshipId)) },
        fillColor = CrayonPeach,
        seed = (friend.friendshipId * 23).toInt() and 0xff
    )
}

@Composable
private fun SearchUsersDialog(
    state: UiState<List<UserSearchDto>>,
    onSearch: (String) -> Unit,
    onSendRequest: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    LaunchedEffect(query) {
        kotlinx.coroutines.delay(300)
        onSearch(query)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.friends_search_users))
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.friends_close_search),
                        tint = PencilDark
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(50) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.friends_search_placeholder)) },
                    singleLine = true
                )
                SearchResults(
                    state = state,
                    onSendRequest = onSendRequest
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.ok)) }
        }
    )
}

@Composable
private fun SearchResults(
    state: UiState<List<UserSearchDto>>,
    onSendRequest: (Long) -> Unit
) {
    when (state) {
        is UiState.Idle -> Text(
            stringResource(R.string.friends_empty_search),
            color = PencilSoft,
            style = MaterialTheme.typography.bodySmall
        )
        is UiState.Loading -> LoadingScreen(stringResource(R.string.loading))
        is UiState.Error -> Text(state.message, color = CrayonCoral)
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                Text(
                    stringResource(R.string.friends_empty_search_results),
                    color = PencilSoft,
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(state.data, key = { it.id }) { user ->
                        SearchResultRow(user = user, onSendRequest = onSendRequest)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(user: UserSearchDto, onSendRequest: (Long) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White)
        ) {
            if (!user.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = user.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                user.name,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = PencilDark
            )
            Text(user.email, style = MaterialTheme.typography.bodySmall, color = PencilSoft)
        }
        when (user.relation) {
            "FRIENDS" -> Text(
                stringResource(R.string.friends_already),
                color = CrayonMint,
                style = MaterialTheme.typography.labelMedium
            )
            "REQUEST_OUTGOING" -> Text(
                stringResource(R.string.friends_tab_outgoing),
                color = PencilSoft,
                style = MaterialTheme.typography.labelMedium
            )
            "REQUEST_INCOMING" -> Text(
                stringResource(R.string.friends_tab_incoming),
                color = CrayonSun,
                style = MaterialTheme.typography.labelMedium
            )
            else -> CrayonButton(
                text = stringResource(R.string.friends_send_request),
                onClick = { onSendRequest(user.id) },
                fillColor = CrayonMint,
                seed = (user.id * 29).toInt() and 0xff
            )
        }
    }
}
