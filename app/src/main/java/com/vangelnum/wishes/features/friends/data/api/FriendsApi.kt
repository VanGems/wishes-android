package com.vangelnum.wishes.features.friends.data.api

import com.vangelnum.wishes.features.friends.data.model.FriendDto
import com.vangelnum.wishes.features.friends.data.model.UserSearchDto
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FriendsApi {

    @GET("/api/v1/friends")
    suspend fun getFriends(): List<FriendDto>

    @GET("/api/v1/friends/requests/incoming")
    suspend fun getIncoming(): List<FriendDto>

    @GET("/api/v1/friends/requests/outgoing")
    suspend fun getOutgoing(): List<FriendDto>

    @GET("/api/v1/friends/search")
    suspend fun searchUsers(@Query("q") query: String): List<UserSearchDto>

    @POST("/api/v1/friends/request/{userId}")
    suspend fun sendRequest(@Path("userId") userId: Long): FriendDto

    @POST("/api/v1/friends/{friendshipId}/accept")
    suspend fun accept(@Path("friendshipId") friendshipId: Long): FriendDto

    @DELETE("/api/v1/friends/{friendshipId}")
    suspend fun remove(@Path("friendshipId") friendshipId: Long)
}
