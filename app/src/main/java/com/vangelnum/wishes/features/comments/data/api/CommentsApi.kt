package com.vangelnum.wishes.features.comments.data.api

import com.vangelnum.wishes.features.comments.data.model.CommentCreateRequest
import com.vangelnum.wishes.features.comments.data.model.CommentDto
import com.vangelnum.wishes.features.comments.data.model.CommentPage
import com.vangelnum.wishes.features.comments.data.model.CommentUpdateRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CommentsApi {

    @POST("/api/v1/wish/{wishId}/comments")
    suspend fun add(
        @Path("wishId") wishId: Long,
        @Body request: CommentCreateRequest
    ): CommentDto

    @GET("/api/v1/wish/{wishId}/comments")
    suspend fun list(
        @Path("wishId") wishId: Long,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50
    ): CommentPage

    @PUT("/api/v1/comments/{commentId}")
    suspend fun update(
        @Path("commentId") commentId: Long,
        @Body request: CommentUpdateRequest
    ): CommentDto

    @DELETE("/api/v1/comments/{commentId}")
    suspend fun delete(@Path("commentId") commentId: Long)
}
