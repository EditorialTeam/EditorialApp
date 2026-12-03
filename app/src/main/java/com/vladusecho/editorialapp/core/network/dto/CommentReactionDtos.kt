package com.vladusecho.editorialapp.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class PostCommentRequest(
    val content: String,
    val parentId: Long? = null
)

@Serializable
data class PatchCommentRequest(
    val content: String
)

@Serializable
data class CommentDto(
    val id: Long,
    val articleId: Long,
    val parentId: Long? = null,
    val authorAccountId: Long,
    val authorDisplayName: String? = null,
    val content: String,
    val createdAt: String,
    val updatedAt: String? = null,
    val deleted: Boolean = false
)

@Serializable
data class CreateReactionRequest(
    val reactionType: String
)

@Serializable
data class CreateReactionResponse(
    val reactionType: String
)

@Serializable
data class GetReactionsDto(
    val reactions: Map<String, Long> = emptyMap()
)
