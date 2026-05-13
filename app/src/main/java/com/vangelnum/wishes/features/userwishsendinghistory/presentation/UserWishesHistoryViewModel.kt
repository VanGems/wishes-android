package com.vangelnum.wishes.features.userwishsendinghistory.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.utils.ErrorParser
import com.vangelnum.wishes.features.home.getwish.data.model.Wish
import com.vangelnum.wishes.features.userwishsendinghistory.data.model.WishUpdateRequest
import com.vangelnum.wishes.features.userwishsendinghistory.domain.repository.UserWishesHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WishEditUiState(
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class UserWishesHistoryViewModel @Inject constructor(
    private val userWishesHistoryRepository: UserWishesHistoryRepository,
    private val errorParser: ErrorParser
) : ViewModel() {

    private val _mySendingWishesState = MutableStateFlow<UiState<List<Wish>>>(UiState.Idle())
    val mySendingWishesState = _mySendingWishesState.asStateFlow()

    private val _editUiState = MutableStateFlow(WishEditUiState())
    val editUiState = _editUiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    init {
        onEvent(UserWishesHistoryEvent.OnGetMyWishes)
    }

    fun onEvent(event: UserWishesHistoryEvent) {
        when (event) {
            UserWishesHistoryEvent.OnGetMyWishes -> getSendingMyWishes()
            is UserWishesHistoryEvent.OnDeleteWish -> deleteWish(event.id)
            is UserWishesHistoryEvent.OnUpdateWish -> updateWish(event)
            UserWishesHistoryEvent.OnRefresh -> getSendingMyWishes()
            UserWishesHistoryEvent.OnConsumeUpdateMessage -> _editUiState.update {
                it.copy(errorMessage = null, successMessage = null)
            }
        }
    }

    private fun deleteWish(id: Int) {
        viewModelScope.launch {
            if (userWishesHistoryRepository.deleteWish(id).isSuccessful) {
                getSendingMyWishes()
            }
        }
    }

    private fun updateWish(event: UserWishesHistoryEvent.OnUpdateWish) {
        viewModelScope.launch {
            _editUiState.update { it.copy(isSaving = true, errorMessage = null, successMessage = null) }
            try {
                userWishesHistoryRepository.updateWish(
                    id = event.id,
                    request = WishUpdateRequest(
                        text = event.text,
                        openDate = event.openDate,
                        maxViewers = event.maxViewers,
                        isBlurred = event.isBlurred
                    )
                )
                _editUiState.update { it.copy(isSaving = false, successMessage = "saved") }
                getSendingMyWishes()
            } catch (e: Exception) {
                _editUiState.update {
                    it.copy(isSaving = false, errorMessage = errorParser.parseError(e))
                }
            }
        }
    }

    private fun getSendingMyWishes() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                userWishesHistoryRepository.getMyWishes().collect { state ->
                    _mySendingWishesState.value = state
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}