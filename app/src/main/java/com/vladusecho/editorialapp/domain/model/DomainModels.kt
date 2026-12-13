package com.vladusecho.editorialapp.domain.model

import com.vladusecho.editorialapp.core.datastore.UserRole

enum class ArticleStatus {
    DRAFT,
    PENDING_REVIEW,
    PUBLISHED,
    REJECTED,
    ARCHIVED;

    companion object {
        fun fromString(value: String?): ArticleStatus {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: DRAFT
        }
    }
}

enum class ReactionType(val emoji: String, val label: String) {
    LIKE("👍", "Нравится"),
    DISLIKE("👎", "Не нравится"),
    MELTING("🫠", "Таю"),
    MINDBLOWN("🤯", "Вау"),
    CRYING("😢", "Грустно"),
    THINKING("🤔", "Задумался"),
    HOT("🥵", "Горячо"),
    FIRE("🔥", "Огонь"),
    FROZEN("🥶", "Холодно");

    companion object {
        fun fromString(value: String?): ReactionType? {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
        }
    }
}

enum class ModerationDecision {
    APPROVED,
    REJECTED
}

data class Article(
    val id: Long,
    val title: String,
    val content: String,
    val coverObjectKey: String?,
    val authorAccountId: Long,
    val authorDisplayName: String?,
    val authorAvatarKey: String?,
    val status: ArticleStatus,
    val createdAt: String,
    val publishedAt: String?,
    val rejectionReason: String?,
    val isBookmarked: Boolean = false,
    val reactionsCount: Int = 0,
    val commentsCount: Int = 0
)

data class MyArticle(
    val localId: String,
    val remoteId: Long?,
    val title: String,
    val content: String,
    val authorAccountId: Long,
    val status: ArticleStatus,
    val createdAt: String,
    val updatedAt: String?,
    val publishedAt: String?,
    val coverObjectKey: String?,
    val localCoverUri: String?,
    val rejectionReason: String?,
    val isDirty: Boolean = false
)

data class Comment(
    val id: Long,
    val articleId: Long,
    val parentId: Long?,
    val authorAccountId: Long,
    val authorDisplayName: String?,
    val content: String,
    val createdAt: String,
    val updatedAt: String?,
    val deleted: Boolean
)

data class UserProfile(
    val accountId: Long,
    val username: String,
    val displayName: String?,
    val profileDescription: String?,
    val avatarObjectKey: String?,
    val createdAt: String
)

data class AdminUser(
    val accountId: Long,
    val username: String,
    val email: String,
    val role: UserRole,
    val status: String,
    val displayName: String?,
    val avatarObjectKey: String?,
    val createdAt: String
)

data class PagedData<T>(
    val items: List<T>,
    val page: Int,
    val totalPages: Int,
    val totalElements: Long,
    val isLast: Boolean
)

enum class PredictionStatus {
    READY,
    STALE,
    PENDING;

    companion object {
        fun fromString(value: String?): PredictionStatus {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PENDING
        }
    }
}

enum class EngagementLevel(val label: String) {
    LOW("Низкая"),
    MEDIUM("Средняя"),
    HIGH("Высокая");

    companion object {
        fun fromString(value: String?): EngagementLevel? {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
        }
    }
}

enum class ModerationSortBy(val apiValue: String?, val label: String) {
    DEFAULT(null, "По дате"),
    RISK("risk", "По риску"),
    ENGAGEMENT("engagement", "По вовлечённости")
}

data class ArticlePrediction(
    val articleId: Long,
    val status: PredictionStatus,
    val isStale: Boolean,
    val approvalProbability: Double?,
    val riskScore: Double?,
    val recommendedApproved: Boolean?,
    val engagementLevel: EngagementLevel?,
    val engagementScore: Double?,
    val engagementProbabilities: Map<EngagementLevel, Double> = emptyMap(),
    val recommendations: List<String> = emptyList(),
    val modelName: String? = null,
    val modelVersion: String? = null,
    val calculatedAt: String? = null
)

data class ModerationArticleItem(
    val article: MyArticle,
    val prediction: ArticlePrediction?
)
