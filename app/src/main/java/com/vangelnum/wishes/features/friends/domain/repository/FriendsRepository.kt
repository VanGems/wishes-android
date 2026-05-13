package com.vangelnum.wishes.features.friends.domain.repository

import com.vangelnum.wishes.features.friends.data.model.FriendDto
import com.vangelnum.wishes.features.friends.data.model.UserSearchDto

interface FriendsRepository {
    suspend fun getFriends(): List<FriendDto>
    suspend fun getIncoming(): List<FriendDto>
    suspend fun getOutgoing(): List<FriendDto>
    suspend fun search(query: String): List<UserSearchDto>
    suspend fun sendRequest(userId: Long): FriendDto
    suspend fun accept(friendshipId: Long): FriendDto
    suspend fun remove(friendshipId: Long)
}
