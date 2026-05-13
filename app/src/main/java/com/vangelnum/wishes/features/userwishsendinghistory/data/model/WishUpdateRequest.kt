package com.vangelnum.wishes.features.userwishsendinghistory.data.model

data class WishUpdateRequest(
    val text: String? = null,
    val wishDate: String? = null,
    val image: String? = null,
    val openDate: String? = null,
    val maxViewers: Int? = null,
    val isBlurred: Boolean? = null,
    val cost: Int? = null
)
