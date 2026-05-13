package com.vangelnum.wishes.features.comments.data.model

data class CommentAuthorDto(
    val id: Long,
    val name: String,
    val avatarUrl: String?
)

data class CommentDto(
    val id: Long,
    val wishId: Long,
    val author: CommentAuthorDto,
    val text: String,
    val createdAt: String,
    val updatedAt: String,
    val canEdit: Boolean,
    val canDelete: Boolean
)

data class CommentPage(
    val content: List<CommentDto> = emptyList(),
    val number: Int = 0,
    val size: Int = 0,
    val totalElements: Long = 0,
    val totalPages: Int = 0,
    val last: Boolean = true
)

data class CommentCreateRequest(val text: String)
data class CommentUpdateRequest(val text: String)
