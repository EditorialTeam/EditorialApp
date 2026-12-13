package com.vladusecho.editorialapp.data.mapper

import com.vladusecho.editorialapp.core.database.entity.ArticleEntity
import com.vladusecho.editorialapp.core.database.entity.CommentEntity
import com.vladusecho.editorialapp.core.database.entity.MyArticleEntity
import com.vladusecho.editorialapp.core.network.dto.ArticleEntityDto
import com.vladusecho.editorialapp.core.network.dto.ArticleFeedDto
import com.vladusecho.editorialapp.core.network.dto.ArticlePredictionDto
import com.vladusecho.editorialapp.core.network.dto.CommentDto
import com.vladusecho.editorialapp.core.network.dto.EditorArticleDto
import com.vladusecho.editorialapp.core.network.dto.UserProfileDto
import com.vladusecho.editorialapp.domain.model.Article
import com.vladusecho.editorialapp.domain.model.ArticlePrediction
import com.vladusecho.editorialapp.domain.model.ArticleStatus
import com.vladusecho.editorialapp.domain.model.Comment
import com.vladusecho.editorialapp.domain.model.EngagementLevel
import com.vladusecho.editorialapp.domain.model.ModerationArticleItem
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.domain.model.PredictionStatus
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

fun ArticlePredictionDto.toDomain(): ArticlePrediction {
    val probs = engagementProbabilities.mapNotNull { (key, value) ->
        EngagementLevel.fromString(key)?.let { it to value }
    }.toMap()
    return ArticlePrediction(
        articleId = articleId,
        status = PredictionStatus.fromString(status),
        isStale = stale,
        approvalProbability = approvalProbability,
        riskScore = approvalProbability?.let { (1.0 - it).coerceIn(0.0, 1.0) },
        recommendedApproved = recommendedApproved,
        engagementLevel = EngagementLevel.fromString(predictedEngagementLevel),
        engagementScore = predictedEngagementScore,
        engagementProbabilities = probs,
        recommendations = recommendations,
        modelName = modelName,
        modelVersion = modelVersion,
        calculatedAt = calculatedAt
    )
}

fun EditorArticleDto.toModerationItem(): ModerationArticleItem {
    val myArticle = MyArticle(
        localId = "remote_$id",
        remoteId = id,
        title = title,
        content = content,
        authorAccountId = authorAccountId,
        status = ArticleStatus.fromString(status),
        createdAt = createdAt,
        updatedAt = updatedAt,
        publishedAt = null,
        coverObjectKey = coverObjectKey,
        localCoverUri = null,
        rejectionReason = null,
        isDirty = false
    )
    val hasAnyPredictionInfo = predictionStatus != null ||
        approvalProbability != null ||
        predictedEngagementLevel != null ||
        predictedEngagementScore != null

    val prediction = if (hasAnyPredictionInfo) {
        ArticlePrediction(
            articleId = id,
            status = PredictionStatus.fromString(predictionStatus),
            isStale = stale,
            approvalProbability = approvalProbability,
            riskScore = riskScore ?: approvalProbability?.let { (1.0 - it).coerceIn(0.0, 1.0) },
            recommendedApproved = approvalProbability?.let { it >= 0.5 },
            engagementLevel = EngagementLevel.fromString(predictedEngagementLevel),
            engagementScore = predictedEngagementScore,
            modelVersion = modelVersion,
            calculatedAt = calculatedAt
        )
    } else {
        null
    }
    return ModerationArticleItem(article = myArticle, prediction = prediction)
}
