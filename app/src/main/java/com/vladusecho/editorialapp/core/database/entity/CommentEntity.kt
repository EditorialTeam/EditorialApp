package com.vladusecho.editorialapp.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "comments",
    foreignKeys = [
        ForeignKey(
            entity = ArticleEntity::class,
            parentColumns = ["id"],
            childColumns = ["articleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("articleId"), Index("parentId")]
)
data class CommentEntity(
    @PrimaryKey val id: Long,
    val articleId: Long,
    val parentId: Long?,
    val authorAccountId: Long,
    val authorDisplayName: String?,
    val content: String,
    val createdAt: String,
    val updatedAt: String?,
    val deleted: Boolean
)
