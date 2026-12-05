package com.vladusecho.editorialapp.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.vladusecho.editorialapp.core.database.entity.CommentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments WHERE articleId = :articleId AND parentId IS NULL ORDER BY createdAt DESC, id ASC")
    fun observeRootComments(articleId: Long): Flow<List<CommentEntity>>

    @Query("SELECT * FROM comments WHERE articleId = :articleId AND parentId = :parentId ORDER BY createdAt DESC, id ASC")
    fun observeReplies(articleId: Long, parentId: Long): Flow<List<CommentEntity>>

    @Upsert
    suspend fun upsertAll(comments: List<CommentEntity>)

    @Query("DELETE FROM comments WHERE articleId = :articleId")
    suspend fun deleteByArticleId(articleId: Long)
}
