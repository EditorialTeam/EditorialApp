package com.vladusecho.editorialapp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vladusecho.editorialapp.core.database.entity.ArticleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {
    @Query("SELECT * FROM articles WHERE status = 'PUBLISHED' ORDER BY COALESCE(publishedAt, createdAt) DESC")
    fun observePublishedArticles(): Flow<List<ArticleEntity>>

    @Query(
        """
        SELECT a.* FROM articles a
        INNER JOIN bookmarks b ON a.id = b.articleId
        ORDER BY b.savedAt DESC
        """
    )
    fun observeBookmarkedArticles(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE id = :id")
    fun observeById(id: Long): Flow<ArticleEntity?>

    @Query("SELECT * FROM articles WHERE id = :id")
    suspend fun getById(id: Long): ArticleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(articles: List<ArticleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(article: ArticleEntity)

    @Query("UPDATE articles SET cachedReactionsCount = :reactionsCount WHERE id = :articleId")
    suspend fun updateReactionsCount(articleId: Long, reactionsCount: Int)

    @Query("UPDATE articles SET cachedCommentsCount = :commentsCount WHERE id = :articleId")
    suspend fun updateCommentsCount(articleId: Long, commentsCount: Int)

    @Query("DELETE FROM articles WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM articles")
    suspend fun clearAll()
}
