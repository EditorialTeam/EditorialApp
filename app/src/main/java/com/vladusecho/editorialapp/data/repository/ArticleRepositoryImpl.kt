package com.vladusecho.editorialapp.data.repository

import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.core.common.runCatchingAppResult
import com.vladusecho.editorialapp.core.database.dao.ArticleDao
import com.vladusecho.editorialapp.core.database.dao.BookmarkDao
import com.vladusecho.editorialapp.core.database.dao.CommentDao
import com.vladusecho.editorialapp.core.database.dao.MyArticleDao
import com.vladusecho.editorialapp.core.database.entity.BookmarkEntity
import com.vladusecho.editorialapp.core.datastore.SessionManager
import com.vladusecho.editorialapp.core.network.api.ArticleApi
import com.vladusecho.editorialapp.core.network.dto.CreateArticleRequest
import com.vladusecho.editorialapp.core.network.dto.CreateReactionRequest
import com.vladusecho.editorialapp.core.network.dto.PatchCommentRequest
import com.vladusecho.editorialapp.core.network.dto.PostCommentRequest
import com.vladusecho.editorialapp.core.network.dto.UpdateArticleRequest
import com.vladusecho.editorialapp.data.mapper.toDomain
import com.vladusecho.editorialapp.data.mapper.toEntity
import com.vladusecho.editorialapp.data.mapper.toMyArticleDomain
import com.vladusecho.editorialapp.data.mapper.toMyArticleEntity
import com.vladusecho.editorialapp.domain.model.Article
import com.vladusecho.editorialapp.domain.model.ArticlePrediction
import com.vladusecho.editorialapp.domain.model.Comment
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.domain.model.PagedData
import com.vladusecho.editorialapp.domain.model.ReactionType
import com.vladusecho.editorialapp.domain.repository.ArticleRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArticleRepositoryImpl @Inject constructor(
    private val articleApi: ArticleApi,
    private val articleDao: ArticleDao,
    private val myArticleDao: MyArticleDao,
    private val bookmarkDao: BookmarkDao,
    private val commentDao: CommentDao,
    private val sessionManager: SessionManager
) : ArticleRepository {

    private val enrichmentScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun observePublishedFeed(): Flow<List<Article>> {
        return combine(
            articleDao.observePublishedArticles(),
            bookmarkDao.observeBookmarkedIds()
        ) { articles, bookmarkedIds ->
            val bookmarkSet = bookmarkedIds.toSet()
            articles.map { it.toDomain(isBookmarked = it.id in bookmarkSet) }
        }
    }

    override fun observeBookmarkedFeed(): Flow<List<Article>> {
        return articleDao.observeBookmarkedArticles().map { list ->
            list.map { it.toDomain(isBookmarked = true) }
        }
    }

    override fun observeArticle(articleId: Long): Flow<Article?> {
        return combine(
            articleDao.observeById(articleId),
            bookmarkDao.observeIsBookmarked(articleId)
        ) { entity, bookmarked ->
            entity?.toDomain(isBookmarked = bookmarked)
        }
    }

    override fun observeMyArticles(accountId: Long): Flow<List<MyArticle>> {
        return myArticleDao.observeMyArticles(accountId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun refreshFeed(page: Int, size: Int): AppResult<PagedData<Article>> =
        runCatchingAppResult {
            val response = articleApi.getArticles(status = "PUBLISHED", page = page, size = size)
            val entities = response.content.map { dto ->
                val existing = articleDao.getById(dto.articleId)
                dto.toEntity().copy(
                    cachedReactionsCount = existing?.cachedReactionsCount ?: 0,
                    cachedCommentsCount = existing?.cachedCommentsCount ?: 0
                )
            }
            articleDao.upsertAll(entities)
            enrichFeedCountsAsync(entities.map { it.id })
            PagedData(
                items = entities.map { entity ->
                    entity.toDomain(isBookmarked = bookmarkDao.isBookmarked(entity.id))
                },
                page = response.number,
                totalPages = response.totalPages,
                totalElements = response.totalElements,
                isLast = response.last
            )
        }

    override suspend fun getArticlesByAuthor(
        authorAccountId: Long,
        page: Int,
        size: Int
    ): AppResult<PagedData<Article>> = runCatchingAppResult {
        val response = articleApi.getArticles(
            status = "PUBLISHED",
            authorAccountId = authorAccountId,
            page = page,
            size = size
        )
        val entities = response.content.map { dto ->
            val existing = articleDao.getById(dto.articleId)
            dto.toEntity().copy(
                cachedReactionsCount = existing?.cachedReactionsCount ?: 0,
                cachedCommentsCount = existing?.cachedCommentsCount ?: 0
            )
        }
        articleDao.upsertAll(entities)
        PagedData(
            items = entities.map { entity ->
                entity.toDomain(isBookmarked = bookmarkDao.isBookmarked(entity.id))
            },
            page = response.number,
            totalPages = response.totalPages,
            totalElements = response.totalElements,
            isLast = response.last
        )
    }

    private fun enrichFeedCountsAsync(articleIds: List<Long>) {
        if (articleIds.isEmpty()) return
        enrichmentScope.launch {
            val isAuthenticated = sessionManager.getCurrentSession() != null
            articleIds.map { id ->
                async {
                    if (isAuthenticated) {
                        runCatching {
                            val reactions = articleApi.getReactions(id)
                            val totalReactions = reactions.reactions.values.sum().toInt()
                            articleDao.updateReactionsCount(id, totalReactions)
                        }
                    }
                    runCatching {
                        val comments = articleApi.getRootComments(id, page = 0, size = 1)
                        articleDao.updateCommentsCount(id, comments.totalElements.toInt())
                    }
                }
            }.awaitAll()
        }
    }

    override suspend fun fetchArticleDetail(articleId: Long): AppResult<Article> =
        runCatchingAppResult {
            val dto = articleApi.getArticleById(articleId)
            val existing = articleDao.getById(articleId)
            val entity = dto.toEntity().copy(
                cachedReactionsCount = existing?.cachedReactionsCount ?: 0,
                cachedCommentsCount = existing?.cachedCommentsCount ?: 0
            )
            articleDao.upsert(entity)
            entity.toDomain(isBookmarked = bookmarkDao.isBookmarked(articleId))
        }

    override suspend fun toggleBookmark(articleId: Long): Boolean {
        val exists = bookmarkDao.isBookmarked(articleId)
        if (exists) {
            bookmarkDao.removeBookmark(articleId)
            return false
        } else {
            bookmarkDao.addBookmark(BookmarkEntity(articleId = articleId))
            return true
        }
    }

    override suspend fun getReactions(articleId: Long): AppResult<Map<ReactionType, Long>> =
        runCatchingAppResult {
            val dto = articleApi.getReactions(articleId)
            val mapped = dto.reactions.mapNotNull { (key, count) ->
                ReactionType.fromString(key)?.let { it to count }
            }.toMap()
            val total = mapped.values.sum().toInt()
            articleDao.updateReactionsCount(articleId, total)
            mapped
        }

    override suspend fun putReaction(articleId: Long, type: ReactionType): AppResult<ReactionType> =
        runCatchingAppResult {
            val resp = articleApi.putReaction(articleId, CreateReactionRequest(type.name))
            ReactionType.fromString(resp.reactionType) ?: type
        }

    override suspend fun deleteReaction(articleId: Long): AppResult<Unit> =
        runCatchingAppResult {
            articleApi.deleteReaction(articleId)
        }

    override suspend fun getRootComments(
        articleId: Long,
        page: Int,
        size: Int
    ): AppResult<PagedData<Comment>> = runCatchingAppResult {
        val resp = articleApi.getRootComments(articleId, page, size)
        if (page == 0) {
            articleDao.updateCommentsCount(articleId, resp.totalElements.toInt())
        }
        commentDao.upsertAll(resp.content.map { it.toEntity() })
        PagedData(
            items = resp.content.map { it.toDomain() },
            page = resp.number,
            totalPages = resp.totalPages,
            totalElements = resp.totalElements,
            isLast = resp.last
        )
    }

    override suspend fun getReplies(
        articleId: Long,
        rootCommentId: Long,
        page: Int,
        size: Int
    ): AppResult<PagedData<Comment>> = runCatchingAppResult {
        val resp = articleApi.getReplies(articleId, rootCommentId, page, size)
        commentDao.upsertAll(resp.content.map { it.toEntity() })
        PagedData(
            items = resp.content.map { it.toDomain() },
            page = resp.number,
            totalPages = resp.totalPages,
            totalElements = resp.totalElements,
            isLast = resp.last
        )
    }

    override suspend fun postComment(
        articleId: Long,
        content: String,
        parentId: Long?
    ): AppResult<Comment> = runCatchingAppResult {
        val created = articleApi.postComment(articleId, PostCommentRequest(content.trim(), parentId))
        created.toDomain()
    }

    override suspend fun editComment(
        articleId: Long,
        commentId: Long,
        content: String
    ): AppResult<Unit> = runCatchingAppResult {
        articleApi.editComment(articleId, commentId, PatchCommentRequest(content.trim()))
        Unit
    }

    override suspend fun deleteComment(articleId: Long, commentId: Long): AppResult<Unit> =
        runCatchingAppResult {
            articleApi.deleteComment(articleId, commentId)
        }

    override suspend fun refreshMyArticles(page: Int, size: Int): AppResult<List<MyArticle>> =
        runCatchingAppResult {
            val resp = articleApi.getMyArticles(page, size)
            val entities = resp.content.map { dto ->
                val existing = myArticleDao.getByRemoteId(dto.id)
                dto.toMyArticleEntity(existingLocalId = existing?.localId)
            }
            myArticleDao.upsertAll(entities)
            entities.map { it.toDomain() }
        }

    override suspend fun getMyArticleByLocalId(localId: String): MyArticle? {
        return myArticleDao.getByLocalId(localId)?.toDomain()
    }

    override suspend fun saveLocalDraft(draft: MyArticle): MyArticle {
        myArticleDao.upsert(draft.toEntity())
        return draft
    }

    override suspend fun saveArticleRemote(
        localId: String,
        title: String,
        content: String
    ): AppResult<MyArticle> = runCatchingAppResult {
        val existing = myArticleDao.getByLocalId(localId)
        val remoteId = existing?.remoteId
        val dto = if (remoteId == null) {
            articleApi.createArticle(CreateArticleRequest(title.trim(), content))
        } else {
            articleApi.updateArticle(remoteId, UpdateArticleRequest(title.trim(), content))
        }
        val savedEntity = dto.toMyArticleEntity(existingLocalId = localId)
        myArticleDao.upsert(savedEntity)
        savedEntity.toDomain()
    }

    override suspend fun submitArticle(
        localId: String,
        title: String,
        content: String
    ): AppResult<MyArticle> = runCatchingAppResult {
        val existing = myArticleDao.getByLocalId(localId)
        val remoteId = existing?.remoteId
        val updatedDto = if (remoteId == null) {
            articleApi.createArticle(CreateArticleRequest(title.trim(), content))
        } else {
            articleApi.updateArticle(remoteId, UpdateArticleRequest(title.trim(), content))
        }
        articleApi.submitForReview(updatedDto.id)
        val submittedEntity = updatedDto.toMyArticleEntity(existingLocalId = localId).copy(
            status = "PENDING_REVIEW",
            rejectionReason = null,
            isDirty = false
        )
        myArticleDao.upsert(submittedEntity)
        submittedEntity.toDomain()
    }

    override suspend fun uploadArticleCover(
        articleId: Long,
        file: File,
        mimeType: String
    ): AppResult<String> = runCatchingAppResult {
        val body = file.asRequestBody(mimeType.toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("file", file.name, body)
        val resp = articleApi.uploadArticleFile(articleId, "COVER", part)
        myArticleDao.getByRemoteId(articleId)?.let { existing ->
            myArticleDao.upsert(existing.copy(coverObjectKey = resp.objectKey))
        }
        resp.objectKey
    }

    override suspend fun uploadArticleImage(
        articleId: Long,
        file: File,
        mimeType: String
    ): AppResult<String> = runCatchingAppResult {
        val body = file.asRequestBody(mimeType.toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("file", file.name, body)
        val resp = articleApi.uploadArticleFile(articleId, "ARTICLE_IMAGE", part)
        resp.objectKey
    }

    override suspend fun getArticlePrediction(articleId: Long): AppResult<ArticlePrediction> =
        runCatchingAppResult {
            articleApi.getArticlePrediction(articleId).toDomain()
        }

    override suspend fun deleteMyArticle(localId: String, remoteId: Long?): AppResult<Unit> =
        runCatchingAppResult {
            if (remoteId != null) {
                articleApi.deleteArticle(remoteId)
            }
            myArticleDao.deleteByLocalId(localId)
        }
}
