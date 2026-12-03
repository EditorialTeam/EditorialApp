package com.vladusecho.editorialapp.data.mapper

import com.vladusecho.editorialapp.core.database.entity.ArticleEntity
import com.vladusecho.editorialapp.core.database.entity.CommentEntity
import com.vladusecho.editorialapp.core.database.entity.MyArticleEntity
import com.vladusecho.editorialapp.core.network.dto.ArticleEntityDto
import com.vladusecho.editorialapp.core.network.dto.ArticleFeedDto
import com.vladusecho.editorialapp.core.network.dto.CommentDto
import com.vladusecho.editorialapp.core.network.dto.UserProfileDto
import com.vladusecho.editorialapp.domain.model.Article
import com.vladusecho.editorialapp.domain.model.ArticleStatus
import com.vladusecho.editorialapp.domain.model.Comment
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.domain.model.UserProfile

fun ArticleFeedDto.toEntity(): ArticleEntity {
    val firstAuthor = authorInfo.entries.firstOrNull()
    val authorId = firstAuthor?.key?.toLongOrNull() ?: 0L
    val profile = firstAuthor?.value
    return ArticleEntity(
        id = articleId,
        title = title,
        content = content,
        coverObjectKey = coverObjectKey,
        authorAccountId = authorId,
        authorDisplayName = profile?.displayName,
        authorAvatarKey = profile?.avatarObjectKey,
        status = status,
        createdAt = createdAt,
        publishedAt = publishedAt,
        rejectionReason = rejectionReason
    )
}

fun ArticleEntity.toDomain(isBookmarked: Boolean = false): Article = Article(
    id = id,
    title = title,
    content = content,
    coverObjectKey = coverObjectKey,
    authorAccountId = authorAccountId,
    authorDisplayName = authorDisplayName,
    authorAvatarKey = authorAvatarKey,
    status = ArticleStatus.fromString(status),
    createdAt = createdAt,
    publishedAt = publishedAt,
    rejectionReason = rejectionReason,
    isBookmarked = isBookmarked,
    reactionsCount = cachedReactionsCount,
    commentsCount = cachedCommentsCount
)

fun ArticleEntityDto.toMyArticleEntity(existingLocalId: String? = null): MyArticleEntity =
    MyArticleEntity(
        localId = existingLocalId ?: "remote_$id",
        remoteId = id,
        title = title,
        content = content,
        authorAccountId = authorAccountId,
        status = status,
        createdAt = createdAt,
        updatedAt = updatedAt,
        publishedAt = publishedAt,
        coverObjectKey = coverObjectKey,
        localCoverUri = null,
        rejectionReason = rejectionReason,
        isDirty = false
    )

fun ArticleEntityDto.toMyArticleDomain(): MyArticle = MyArticle(
    localId = "remote_$id",
    remoteId = id,
    title = title,
    content = content,
    authorAccountId = authorAccountId,
    status = ArticleStatus.fromString(status),
    createdAt = createdAt,
    updatedAt = updatedAt,
    publishedAt = publishedAt,
    coverObjectKey = coverObjectKey,
    localCoverUri = null,
    rejectionReason = rejectionReason,
    isDirty = false
)

fun MyArticleEntity.toDomain(): MyArticle = MyArticle(
    localId = localId,
    remoteId = remoteId,
    title = title,
    content = content,
    authorAccountId = authorAccountId,
    status = ArticleStatus.fromString(status),
    createdAt = createdAt,
    updatedAt = updatedAt,
    publishedAt = publishedAt,
    coverObjectKey = coverObjectKey,
    localCoverUri = localCoverUri,
    rejectionReason = rejectionReason,
    isDirty = isDirty
)

fun MyArticle.toEntity(): MyArticleEntity = MyArticleEntity(
    localId = localId,
    remoteId = remoteId,
    title = title,
    content = content,
    authorAccountId = authorAccountId,
    status = status.name,
    createdAt = createdAt,
    updatedAt = updatedAt,
    publishedAt = publishedAt,
    coverObjectKey = coverObjectKey,
    localCoverUri = localCoverUri,
    rejectionReason = rejectionReason,
    isDirty = isDirty
)

fun CommentDto.toDomain(): Comment = Comment(
    id = id,
    articleId = articleId,
    parentId = parentId,
    authorAccountId = authorAccountId,
    authorDisplayName = authorDisplayName,
    content = content,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deleted = deleted
)

fun CommentDto.toEntity(): CommentEntity = CommentEntity(
    id = id,
    articleId = articleId,
    parentId = parentId,
    authorAccountId = authorAccountId,
    authorDisplayName = authorDisplayName,
    content = content,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deleted = deleted
)

fun UserProfileDto.toDomain(): UserProfile = UserProfile(
    accountId = accountId,
    username = username,
    displayName = displayName,
    profileDescription = profileDescription,
    avatarObjectKey = avatarObjectKey,
    createdAt = createdAt
)
