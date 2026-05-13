package com.vangelnum.wishes.features.friends.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.utils.ErrorParser
import com.vangelnum.wishes.features.friends.data.model.FriendDto
import com.vangelnum.wishes.features.friends.data.model.UserSearchDto
import com.vangelnum.wishes.features.friends.domain.repository.FriendsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FriendsUiState(
    val friends: UiState<List<FriendDto>> = UiState.Loading(),
    val incoming: UiState<List<FriendDto>> = UiState.Loading(),
    val outgoing: UiState<List<FriendDto>> = UiState.Loading(),
    val searchResults: UiState<List<UserSearchDto>> = UiState.Idle(),
    val actionInProgress: Boolean = false,
    val errorMessage: String? = null
)

sealed class FriendsEvent {
    data object LoadAll : FriendsEvent()
    data class Search(val query: String) : FriendsEvent()
    data class SendRequest(val userId: Long) : FriendsEvent()
    data class Accept(val friendshipId: Long) : FriendsEvent()
    data class Remove(val friendshipId: Long) : FriendsEvent()
    data object ClearError : FriendsEvent()
    data object ClearSearch : FriendsEvent()
}

@HiltViewModel
class FriendsViewModel @Inject constructor(
    private val repository: FriendsRepository,
    private val errorParser: ErrorParser
) : ViewModel() {

    private val _uiState = MutableStateFlow(FriendsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        onEvent(FriendsEvent.LoadAll)
    }

    fun onEvent(event: FriendsEvent) {
        when (event) {
            FriendsEvent.LoadAll -> loadAll()
            is FriendsEvent.Search -> search(event.query)
            is FriendsEvent.SendRequest -> sendRequest(event.userId)
            is FriendsEvent.Accept -> accept(event.friendshipId)
            is FriendsEvent.Remove -> remove(event.friendshipId)
            FriendsEvent.ClearError -> _uiState.update { it.copy(errorMessage = null) }
            FriendsEvent.ClearSearch -> _uiState.update { it.copy(searchResults = UiState.Idle()) }
        }
    }

    private fun loadAll() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    friends = UiState.Loading(),
                    incoming = UiState.Loading(),
                    outgoing = UiState.Loading()
                )
            }
            val friends = runCatching { repository.getFriends() }
            val incoming = runCatching { repository.getIncoming() }
            val outgoing = runCatching { repository.getOutgoing() }
            _uiState.update {
                it.copy(
                    friends = friends.fold(
                        { list -> UiState.Success(list) },
                        { err -> UiState.Error(errorParser.parseError(err as Exception)) }
                    ),
                    incoming = incoming.fold(
                        { list -> UiState.Success(list) },
                        { err -> UiState.Error(errorParser.parseError(err as Exception)) }
                    ),
                    outgoing = outgoing.fold(
                        { list -> UiState.Success(list) },
                        { err -> UiState.Error(errorParser.parseError(err as Exception)) }
                    )
                )
            }
        }
    }

    private fun search(query: String) {
        if (query.length < 2) {
            _uiState.update { it.copy(searchResults = UiState.Idle()) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(searchResults = UiState.Loading()) }
            try {
                val results = repository.search(query)
                _uiState.update { it.copy(searchResults = UiState.Success(results)) }
            } catch (e: Exception) {
                _uiState.update { it.copy(searchResults = UiState.Error(errorParser.parseError(e))) }
            }
        }
    }

    private fun sendRequest(userId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = true) }
            try {
                repository.sendRequest(userId)
                loadAll()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = errorParser.parseError(e)) }
            } finally {
                _uiState.update { it.copy(actionInProgress = false) }
            }
        }
    }

    private fun accept(friendshipId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = true) }
            try {
                repository.accept(friendshipId)
                loadAll()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = errorParser.parseError(e)) }
            } finally {
                _uiState.update { it.copy(actionInProgress = false) }
            }
        }
    }

    private fun remove(friendshipId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = true) }
            try {
                repository.remove(friendshipId)
                loadAll()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = errorParser.parseError(e)) }
            } finally {
                _uiState.update { it.copy(actionInProgress = false) }
            }
        }
    }
}
