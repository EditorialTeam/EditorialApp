package com.vladusecho.editorialapp.presentation.editor

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.core.common.ReadingMetrics
import com.vladusecho.editorialapp.domain.model.ArticlePrediction
import com.vladusecho.editorialapp.domain.model.ArticleStatus
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.domain.model.PredictionStatus
import com.vladusecho.editorialapp.domain.usecase.GetArticlePredictionUseCase
import com.vladusecho.editorialapp.domain.usecase.GetMyArticleUseCase
import com.vladusecho.editorialapp.domain.usecase.ObserveSessionUseCase
import com.vladusecho.editorialapp.domain.usecase.SaveArticleRemoteUseCase
import com.vladusecho.editorialapp.domain.usecase.SaveLocalDraftUseCase
import com.vladusecho.editorialapp.domain.usecase.SubmitArticleUseCase
import com.vladusecho.editorialapp.domain.usecase.UploadArticleCoverUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

data class ArticleEditorUiState(
    val localId: String = UUID.randomUUID().toString(),
    val remoteId: Long? = null,
    val title: String = "",
    val content: String = "",
    val status: ArticleStatus = ArticleStatus.DRAFT,
    val coverObjectKey: String? = null,
    val localCoverUri: String? = null,
    val rejectionReason: String? = null,
    val updatedAt: String? = null,
    val isSaving: Boolean = false,
    val isUploadingCover: Boolean = false,
    val isSubmitted: Boolean = false,
    val statusMessage: String = "Черновик не сохранён",
    val errorMessage: String? = null,
    val prediction: ArticlePrediction? = null,
    val isPredictionLoading: Boolean = false,
    val predictionError: String? = null
)

@HiltViewModel
class ArticleEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
    private val observeSessionUseCase: ObserveSessionUseCase,
    private val getMyArticleUseCase: GetMyArticleUseCase,
    private val saveLocalDraftUseCase: SaveLocalDraftUseCase,
    private val saveArticleRemoteUseCase: SaveArticleRemoteUseCase,
    private val submitArticleUseCase: SubmitArticleUseCase,
    private val uploadArticleCoverUseCase: UploadArticleCoverUseCase,
    private val getArticlePredictionUseCase: GetArticlePredictionUseCase
) : ViewModel() {

    private val argLocalId: String? = savedStateHandle["localId"]

    private val _uiState = MutableStateFlow(ArticleEditorUiState())
    val uiState: StateFlow<ArticleEditorUiState> = _uiState.asStateFlow()

    private var predictionJob: Job? = null

    init {
        if (!argLocalId.isNullOrBlank()) {
            viewModelScope.launch {
                val existing = getMyArticleUseCase(argLocalId)
                if (existing != null) {
                    _uiState.update {
                        it.copy(
                            localId = existing.localId,
                            remoteId = existing.remoteId,
                            title = existing.title,
                            content = existing.content,
                            status = existing.status,
                            coverObjectKey = existing.coverObjectKey,
                            localCoverUri = existing.localCoverUri,
                            rejectionReason = existing.rejectionReason,
                            updatedAt = existing.updatedAt,
                            statusMessage = if (existing.updatedAt != null) {
                                "Обновлено ${ReadingMetrics.formatRelativeTime(existing.updatedAt)}"
                            } else if (existing.remoteId != null) {
                                "Сохранено на сервере"
                            } else {
                                "Локальный черновик"
                            }
                        )
                    }
                    existing.remoteId?.let { loadPrediction(it, pollIfPending = true) }
                }
            }
        }
    }

    fun onTitleChange(value: String) {
        if (value.length <= 200) {
            _uiState.update { it.copy(title = value, errorMessage = null) }
            persistLocally()
        }
    }

    fun onContentChange(value: String) {
        if (value.length <= 10000) {
            _uiState.update { it.copy(content = value, errorMessage = null) }
            persistLocally()
        }
    }

    fun insertMarkdownSnippet(snippet: String) {
        val current = _uiState.value.content
        val separator = if (current.isEmpty() || current.endsWith("\n")) "" else "\n"
        val updated = (current + separator + snippet).take(10000)
        _uiState.update { it.copy(content = updated) }
        persistLocally()
    }

    private fun persistLocally() {
        val state = _uiState.value
        viewModelScope.launch {
            val accountId = observeSessionUseCase().first()?.accountId ?: 0L
            saveLocalDraftUseCase(
                MyArticle(
                    localId = state.localId,
                    remoteId = state.remoteId,
                    title = state.title,
                    content = state.content,
                    authorAccountId = accountId,
                    status = state.status,
                    createdAt = Instant.now().toString(),
                    updatedAt = Instant.now().toString(),
                    publishedAt = null,
                    coverObjectKey = state.coverObjectKey,
                    localCoverUri = state.localCoverUri,
                    rejectionReason = state.rejectionReason,
                    isDirty = true
                )
            )
        }
    }

    fun saveRemote() {
        val state = _uiState.value
        if (state.title.isBlank() || state.content.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Заполните заголовок и текст статьи") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val res = saveArticleRemoteUseCase(state.localId, state.title, state.content)) {
                is AppResult.Success -> {
                    val saved = res.data
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            remoteId = saved.remoteId,
                            status = saved.status,
                            updatedAt = saved.updatedAt,
                            statusMessage = "Сохранено"
                        )
                    }
                    saved.remoteId?.let { loadPrediction(it, pollIfPending = true) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun submitForReview() {
        val state = _uiState.value
        if (state.title.isBlank() || state.content.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Заполните заголовок и текст статьи перед отправкой") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val res = submitArticleUseCase(state.localId, state.title, state.content)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            remoteId = res.data.remoteId,
                            status = res.data.status,
                            isSubmitted = true
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun onCoverSelected(uri: Uri) {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.title.isBlank() || state.content.isBlank()) {
                _uiState.update {
                    it.copy(
                        localCoverUri = uri.toString(),
                        errorMessage = "Сначала введите заголовок и текст, чтобы сохранить статью и загрузить обложку"
                    )
                }
                return@launch
            }

            _uiState.update { it.copy(isUploadingCover = true, errorMessage = null) }

            val remoteId = state.remoteId ?: run {
                when (val saved = saveArticleRemoteUseCase(state.localId, state.title, state.content)) {
                    is AppResult.Success -> {
                        _uiState.update { it.copy(remoteId = saved.data.remoteId) }
                        saved.data.remoteId
                    }
                    is AppResult.Error -> {
                        _uiState.update { it.copy(isUploadingCover = false, errorMessage = saved.message) }
                        return@launch
                    }
                }
            } ?: return@launch

            val tempFile = copyUriToTempFile(uri)
            if (tempFile == null) {
                _uiState.update { it.copy(isUploadingCover = false, errorMessage = "Не удалось прочитать файл") }
                return@launch
            }
            val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"

            when (val uploadRes = uploadArticleCoverUseCase(remoteId, tempFile, mimeType)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isUploadingCover = false,
                            coverObjectKey = uploadRes.data,
                            localCoverUri = uri.toString(),
                            statusMessage = "Обложка загружена"
                        )
                    }
                    loadPrediction(remoteId, pollIfPending = true)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isUploadingCover = false, errorMessage = uploadRes.message) }
                }
            }
            tempFile.delete()
        }
    }

    fun refreshPrediction() {
        val remoteId = _uiState.value.remoteId ?: return
        loadPrediction(remoteId, pollIfPending = true)
    }

    private fun loadPrediction(articleId: Long, pollIfPending: Boolean) {
        predictionJob?.cancel()
        predictionJob = viewModelScope.launch {
            val maxAttempts = if (pollIfPending) 5 else 1
            for (attempt in 0 until maxAttempts) {
                _uiState.update { it.copy(isPredictionLoading = true, predictionError = null) }
                when (val res = getArticlePredictionUseCase(articleId)) {
                    is AppResult.Success -> {
                        val pred = res.data
                        _uiState.update {
                            it.copy(
                                prediction = pred,
                                isPredictionLoading = false,
                                predictionError = null
                            )
                        }
                        val needsMorePolling = pred.status == PredictionStatus.PENDING || pred.isStale
                        if (!needsMorePolling || attempt == maxAttempts - 1) {
                            break
                        }
                        delay(1500L)
                    }
                    is AppResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isPredictionLoading = false,
                                predictionError = res.message
                            )
                        }
                        break
                    }
                }
            }
        }
    }

    private fun copyUriToTempFile(uri: Uri): File? {
        return runCatching {
            val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
            val ext = when {
                mime.contains("png") -> "png"
                mime.contains("webp") -> "webp"
                mime.contains("gif") -> "gif"
                else -> "jpg"
            }
            val file = File(context.cacheDir, "upload_cover_${System.currentTimeMillis()}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
            file
        }.getOrNull()
    }
}
