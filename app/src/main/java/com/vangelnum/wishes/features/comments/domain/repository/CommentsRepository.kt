package com.vangelnum.wishes.features.comments.domain.repository

import com.vangelnum.wishes.features.comments.data.model.CommentDto

interface CommentsRepository {
    suspend fun list(wishId: Long): List<CommentDto>
    suspend fun add(wishId: Long, text: String): CommentDto
    suspend fun update(commentId: Long, text: String): CommentDto
    suspend fun delete(commentId: Long)
}
