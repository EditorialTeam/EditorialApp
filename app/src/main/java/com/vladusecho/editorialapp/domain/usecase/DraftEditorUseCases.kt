package com.vladusecho.editorialapp.domain.usecase

import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.domain.model.ArticlePrediction
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.domain.repository.ArticleRepository
import kotlinx.coroutines.flow.Flow
import java.io.File
import javax.inject.Inject

class ObserveMyArticlesUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    operator fun invoke(accountId: Long): Flow<List<MyArticle>> =
        articleRepository.observeMyArticles(accountId)
}

class RefreshMyArticlesUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(): AppResult<List<MyArticle>> =
        articleRepository.refreshMyArticles()
}

class GetMyArticleUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(localId: String): MyArticle? =
        articleRepository.getMyArticleByLocalId(localId)
}

class SaveLocalDraftUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(draft: MyArticle): MyArticle =
        articleRepository.saveLocalDraft(draft)
}

class SaveArticleRemoteUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(localId: String, title: String, content: String): AppResult<MyArticle> =
        articleRepository.saveArticleRemote(localId, title, content)
}

class SubmitArticleUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(localId: String, title: String, content: String): AppResult<MyArticle> =
        articleRepository.submitArticle(localId, title, content)
}

class UploadArticleCoverUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(articleId: Long, file: File, mimeType: String): AppResult<String> =
        articleRepository.uploadArticleCover(articleId, file, mimeType)
}

class UploadArticleImageUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(articleId: Long, file: File, mimeType: String): AppResult<String> =
        articleRepository.uploadArticleImage(articleId, file, mimeType)
}

class GetArticlePredictionUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(articleId: Long): AppResult<ArticlePrediction> =
        articleRepository.getArticlePrediction(articleId)
}

class DeleteMyArticleUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(localId: String, remoteId: Long?): AppResult<Unit> =
        articleRepository.deleteMyArticle(localId, remoteId)
}
