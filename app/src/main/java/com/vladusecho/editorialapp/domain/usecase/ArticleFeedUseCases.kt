package com.vladusecho.editorialapp.domain.usecase

import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.domain.model.Article
import com.vladusecho.editorialapp.domain.model.Comment
import com.vladusecho.editorialapp.domain.model.PagedData
import com.vladusecho.editorialapp.domain.model.ReactionType
import com.vladusecho.editorialapp.domain.repository.ArticleRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveFeedUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    operator fun invoke(bookmarksOnly: Boolean = false): Flow<List<Article>> =
        if (bookmarksOnly) articleRepository.observeBookmarkedFeed()
        else articleRepository.observePublishedFeed()
}

class RefreshFeedUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(page: Int = 0, size: Int = 20): AppResult<PagedData<Article>> =
        articleRepository.refreshFeed(page, size)
}

class GetAuthorArticlesUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(authorAccountId: Long, page: Int = 0, size: Int = 20): AppResult<PagedData<Article>> =
        articleRepository.getArticlesByAuthor(authorAccountId, page, size)
}

class ObserveArticleDetailUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    operator fun invoke(articleId: Long): Flow<Article?> =
        articleRepository.observeArticle(articleId)
}

class FetchArticleDetailUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(articleId: Long): AppResult<Article> =
        articleRepository.fetchArticleDetail(articleId)
}

class ToggleBookmarkUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(articleId: Long): Boolean =
        articleRepository.toggleBookmark(articleId)
}

class GetReactionsUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(articleId: Long): AppResult<Map<ReactionType, Long>> =
        articleRepository.getReactions(articleId)
}

class ToggleReactionUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(
        articleId: Long,
        type: ReactionType,
        currentlySelected: ReactionType?
    ): AppResult<ReactionType?> {
        return if (currentlySelected == type) {
            when (val res = articleRepository.deleteReaction(articleId)) {
                is AppResult.Success -> AppResult.Success(null)
                is AppResult.Error -> res
            }
        } else {
            when (val res = articleRepository.putReaction(articleId, type)) {
                is AppResult.Success -> AppResult.Success(res.data)
                is AppResult.Error -> res
            }
        }
    }
}

class GetRootCommentsUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(articleId: Long, page: Int = 0, size: Int = 20): AppResult<PagedData<Comment>> =
        articleRepository.getRootComments(articleId, page, size)
}

class GetRepliesUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(
        articleId: Long,
        rootCommentId: Long,
        page: Int = 0,
        size: Int = 20
    ): AppResult<PagedData<Comment>> = articleRepository.getReplies(articleId, rootCommentId, page, size)
}

class PostCommentUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(articleId: Long, content: String, parentId: Long? = null): AppResult<Comment> =
        articleRepository.postComment(articleId, content, parentId)
}

class DeleteCommentUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(articleId: Long, commentId: Long): AppResult<Unit> =
        articleRepository.deleteComment(articleId, commentId)
}
