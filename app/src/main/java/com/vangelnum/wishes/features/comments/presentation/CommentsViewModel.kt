package com.vangelnum.wishes.features.comments.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.utils.ErrorParser
import com.vangelnum.wishes.features.comments.data.model.CommentDto
import com.vangelnum.wishes.features.comments.domain.repository.CommentsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CommentsUiState(
    val comments: UiState<List<CommentDto>> = UiState.Loading(),
    val isSending: Boolean = false,
    val errorMessage: String? = null
)

sealed class CommentsEvent {
    data object Refresh : CommentsEvent()
    data class Send(val text: String) : CommentsEvent()
    data class Update(val id: Long, val text: String) : CommentsEvent()
    data class Delete(val id: Long) : CommentsEvent()
    data object ClearError : CommentsEvent()
}

@HiltViewModel
class CommentsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: CommentsRepository,
    private val errorParser: ErrorParser
) : ViewModel() {

    private val wishId: Long = savedStateHandle.get<Long>("wishId") ?: 0L

    private val _uiState = MutableStateFlow(CommentsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        onEvent(CommentsEvent.Refresh)
    }

    fun onEvent(event: CommentsEvent) {
        when (event) {
            CommentsEvent.Refresh -> refresh()
            is CommentsEvent.Send -> send(event.text)
            is CommentsEvent.Update -> update(event.id, event.text)
            is CommentsEvent.Delete -> delete(event.id)
            CommentsEvent.ClearError -> _uiState.update { it.copy(errorMessage = null) }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(comments = UiState.Loading()) }
            try {
                _uiState.update { it.copy(comments = UiState.Success(repository.list(wishId))) }
            } catch (e: Exception) {
                _uiState.update { it.copy(comments = UiState.Error(errorParser.parseError(e))) }
            }
        }
    }

    private fun send(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSending = true) }
            try {
                repository.add(wishId, text.trim())
                refresh()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = errorParser.parseError(e)) }
            } finally {
                _uiState.update { it.copy(isSending = false) }
            }
        }
    }

    private fun update(id: Long, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            try {
                repository.update(id, text.trim())
                refresh()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = errorParser.parseError(e)) }
            }
        }
    }

    private fun delete(id: Long) {
        viewModelScope.launch {
            try {
                repository.delete(id)
                refresh()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = errorParser.parseError(e)) }
            }
        }
    }

}
