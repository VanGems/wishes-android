package com.vangelnum.wishes.features.comments.data.repository

import com.vangelnum.wishes.features.comments.data.api.CommentsApi
import com.vangelnum.wishes.features.comments.data.model.CommentCreateRequest
import com.vangelnum.wishes.features.comments.data.model.CommentDto
import com.vangelnum.wishes.features.comments.data.model.CommentUpdateRequest
import com.vangelnum.wishes.features.comments.domain.repository.CommentsRepository
import javax.inject.Inject

class CommentsRepositoryImpl @Inject constructor(
    private val api: CommentsApi
) : CommentsRepository {
    override suspend fun list(wishId: Long): List<CommentDto> = api.list(wishId).content
    override suspend fun add(wishId: Long, text: String): CommentDto =
        api.add(wishId, CommentCreateRequest(text))
    override suspend fun update(commentId: Long, text: String): CommentDto =
        api.update(commentId, CommentUpdateRequest(text))
    override suspend fun delete(commentId: Long) = api.delete(commentId)
}
