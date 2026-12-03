package com.vladusecho.editorialapp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vladusecho.editorialapp.core.database.entity.MyArticleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MyArticleDao {
    @Query("SELECT * FROM my_articles WHERE authorAccountId = :accountId ORDER BY COALESCE(updatedAt, createdAt) DESC")
    fun observeMyArticles(accountId: Long): Flow<List<MyArticleEntity>>

    @Query("SELECT * FROM my_articles WHERE localId = :localId")
    suspend fun getByLocalId(localId: String): MyArticleEntity?

    @Query("SELECT * FROM my_articles WHERE remoteId = :remoteId")
    suspend fun getByRemoteId(remoteId: Long): MyArticleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MyArticleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MyArticleEntity)

    @Query("DELETE FROM my_articles WHERE localId = :localId")
    suspend fun deleteByLocalId(localId: String)

    @Query("DELETE FROM my_articles WHERE remoteId = :remoteId")
    suspend fun deleteByRemoteId(remoteId: Long)

    @Query("DELETE FROM my_articles")
    suspend fun clearAll()
}
