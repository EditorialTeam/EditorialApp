package com.vladusecho.editorialapp.domain.repository

import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.domain.model.Article
import com.vladusecho.editorialapp.domain.model.ArticlePrediction
import com.vladusecho.editorialapp.domain.model.Comment
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.domain.model.PagedData
import com.vladusecho.editorialapp.domain.model.ReactionType
import kotlinx.coroutines.flow.Flow
import java.io.File

interface ArticleRepository {
    fun observePublishedFeed(): Flow<List<Article>>
    fun observeBookmarkedFeed(): Flow<List<Article>>
    fun observeArticle(articleId: Long): Flow<Article?>
    fun observeMyArticles(accountId: Long): Flow<List<MyArticle>>

    suspend fun refreshFeed(page: Int = 0, size: Int = 20): AppResult<PagedData<Article>>
    suspend fun getArticlesByAuthor(authorAccountId: Long, page: Int = 0, size: Int = 20): AppResult<PagedData<Article>>
    suspend fun fetchArticleDetail(articleId: Long): AppResult<Article>
    suspend fun toggleBookmark(articleId: Long): Boolean

    suspend fun getReactions(articleId: Long): AppResult<Map<ReactionType, Long>>
    suspend fun putReaction(articleId: Long, type: ReactionType): AppResult<ReactionType>
    suspend fun deleteReaction(articleId: Long): AppResult<Unit>

    suspend fun getRootComments(articleId: Long, page: Int = 0, size: Int = 20): AppResult<PagedData<Comment>>
    suspend fun getReplies(articleId: Long, rootCommentId: Long, page: Int = 0, size: Int = 20): AppResult<PagedData<Comment>>
    suspend fun postComment(articleId: Long, content: String, parentId: Long?): AppResult<Comment>
    suspend fun editComment(articleId: Long, commentId: Long, content: String): AppResult<Unit>
    suspend fun deleteComment(articleId: Long, commentId: Long): AppResult<Unit>

    suspend fun refreshMyArticles(page: Int = 0, size: Int = 50): AppResult<List<MyArticle>>
    suspend fun getMyArticleByLocalId(localId: String): MyArticle?
    suspend fun saveLocalDraft(draft: MyArticle): MyArticle
    suspend fun saveArticleRemote(localId: String, title: String, content: String): AppResult<MyArticle>
    suspend fun submitArticle(localId: String, title: String, content: String): AppResult<MyArticle>
    suspend fun uploadArticleCover(articleId: Long, file: File, mimeType: String): AppResult<String>
    suspend fun uploadArticleImage(articleId: Long, file: File, mimeType: String): AppResult<String>
    suspend fun getArticlePrediction(articleId: Long): AppResult<ArticlePrediction>
    suspend fun deleteMyArticle(localId: String, remoteId: Long?): AppResult<Unit>
}
