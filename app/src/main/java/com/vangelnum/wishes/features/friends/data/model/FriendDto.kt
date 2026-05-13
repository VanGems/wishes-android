package com.vangelnum.wishes.features.friends.data.model

data class FriendDto(
    val friendshipId: Long,
    val userId: Long,
    val name: String,
    val email: String,
    val avatarUrl: String?,
    val status: String,
    val direction: String,
    val since: String
)

data class UserSearchDto(
    val id: Long,
    val name: String,
    val email: String,
    val avatarUrl: String?,
    val relation: String
)
