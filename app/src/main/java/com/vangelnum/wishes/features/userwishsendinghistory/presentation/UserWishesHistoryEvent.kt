package com.vangelnum.wishes.features.userwishsendinghistory.presentation

sealed class UserWishesHistoryEvent {
    data object OnGetMyWishes: UserWishesHistoryEvent()
    data class OnDeleteWish(val id: Int): UserWishesHistoryEvent()
    data class OnUpdateWish(
        val id: Int,
        val text: String,
        val openDate: String,
        val maxViewers: Int?,
        val isBlurred: Boolean
    ): UserWishesHistoryEvent()
    data object OnRefresh : UserWishesHistoryEvent()
    data object OnConsumeUpdateMessage : UserWishesHistoryEvent()
}