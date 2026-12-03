package com.vladusecho.editorialapp.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val content: String,
    val coverObjectKey: String?,
    val authorAccountId: Long,
    val authorDisplayName: String?,
    val authorAvatarKey: String?,
    val status: String,
    val createdAt: String,
    val publishedAt: String?,
    val rejectionReason: String?,
    val cachedReactionsCount: Int = 0,
    val cachedCommentsCount: Int = 0
)
