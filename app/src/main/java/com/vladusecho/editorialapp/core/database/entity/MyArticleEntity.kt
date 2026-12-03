package com.vladusecho.editorialapp.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "my_articles")
data class MyArticleEntity(
    @PrimaryKey val localId: String,
    val remoteId: Long?,
    val title: String,
    val content: String,
    val authorAccountId: Long,
    val status: String,
    val createdAt: String,
    val updatedAt: String?,
    val publishedAt: String?,
    val coverObjectKey: String?,
    val localCoverUri: String?,
    val rejectionReason: String?,
    val isDirty: Boolean = false
)
