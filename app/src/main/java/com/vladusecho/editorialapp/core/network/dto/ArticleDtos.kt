package com.vladusecho.editorialapp.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserProfileInfoDto(
    val displayName: String? = null,
    val avatarObjectKey: String? = null
)

@Serializable
data class ArticleFeedDto(
    val articleId: Long,
    val title: String,
    val content: String,
    val coverObjectKey: String? = null,
    val authorInfo: Map<String, UserProfileInfoDto?> = emptyMap(),
    val status: String,
    val createdAt: String,
    val publishedAt: String? = null,
    val rejectionReason: String? = null
)

@Serializable
data class ArticleEntityDto(
    val id: Long,
    val title: String,
    val content: String,
    val authorAccountId: Long,
    val status: String,
    val createdAt: String,
    val updatedAt: String? = null,
    val publishedAt: String? = null,
    val coverObjectKey: String? = null,
    val rejectionReason: String? = null
)

@Serializable
data class CreateArticleRequest(
    val title: String,
    val content: String
)

@Serializable
data class UpdateArticleRequest(
    val title: String,
    val content: String
)

@Serializable
data class PatchArticleRequest(
    val title: String? = null,
    val content: String? = null
)

@Serializable
data class RejectReasonRequest(
    val rejectionReason: String? = null
)

@Serializable
data class UploadFileResponse(
    val objectKey: String
)

@Serializable
data class ArticleImageDto(
    val id: Long,
    val objectKey: String
)
