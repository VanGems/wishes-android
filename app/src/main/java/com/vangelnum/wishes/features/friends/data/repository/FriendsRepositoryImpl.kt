package com.vangelnum.wishes.features.friends.data.repository

import com.vangelnum.wishes.features.friends.data.api.FriendsApi
import com.vangelnum.wishes.features.friends.data.model.FriendDto
import com.vangelnum.wishes.features.friends.data.model.UserSearchDto
import com.vangelnum.wishes.features.friends.domain.repository.FriendsRepository
import javax.inject.Inject

class FriendsRepositoryImpl @Inject constructor(
    private val api: FriendsApi
) : FriendsRepository {
    override suspend fun getFriends(): List<FriendDto> = api.getFriends()
    override suspend fun getIncoming(): List<FriendDto> = api.getIncoming()
    override suspend fun getOutgoing(): List<FriendDto> = api.getOutgoing()
    override suspend fun search(query: String): List<UserSearchDto> = api.searchUsers(query)
    override suspend fun sendRequest(userId: Long): FriendDto = api.sendRequest(userId)
    override suspend fun accept(friendshipId: Long): FriendDto = api.accept(friendshipId)
    override suspend fun remove(friendshipId: Long) = api.remove(friendshipId)
}
