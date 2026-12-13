package com.vladusecho.editorialapp.presentation.moderation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.domain.model.ArticlePrediction
import com.vladusecho.editorialapp.domain.model.ModerationArticleItem
import com.vladusecho.editorialapp.domain.model.ModerationDecision
import com.vladusecho.editorialapp.domain.model.ModerationSortBy
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.domain.usecase.GetArticleForReviewUseCase
import com.vladusecho.editorialapp.domain.usecase.GetArticlePredictionUseCase
import com.vladusecho.editorialapp.domain.usecase.GetPendingModerationArticlesUseCase
import com.vladusecho.editorialapp.domain.usecase.ModerateArticleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ModerationQueueUiState(
    val articles: List<ModerationArticleItem> = emptyList(),
    val selectedSort: ModerationSortBy = ModerationSortBy.DEFAULT,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

data class ModerationReviewUiState(
    val article: MyArticle? = null,
    val prediction: ArticlePrediction? = null,
    val isPredictionLoading: Boolean = false,
    val predictionError: String? = null,
    val rejectionReason: String = "",
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val isCompleted: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ModerationQueueViewModel @Inject constructor(
    private val getPendingModerationArticlesUseCase: GetPendingModerationArticlesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ModerationQueueUiState())
    val uiState: StateFlow<ModerationQueueUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun selectSort(sortBy: ModerationSortBy) {
        if (_uiState.value.selectedSort == sortBy) return
        _uiState.update { it.copy(selectedSort = sortBy) }
        refresh()
    }

    fun refresh() {
        val currentSort = _uiState.value.selectedSort
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = getPendingModerationArticlesUseCase(page = 0, size = 50, sortBy = currentSort)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(articles = res.data.items, isLoading = false) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }
}

@HiltViewModel
class ModerationReviewViewModel @Inject constructor(
    private val getArticleForReviewUseCase: GetArticleForReviewUseCase,
    private val getArticlePredictionUseCase: GetArticlePredictionUseCase,
    private val moderateArticleUseCase: ModerateArticleUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ModerationReviewUiState())
    val uiState: StateFlow<ModerationReviewUiState> = _uiState.asStateFlow()

    fun load(articleId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isCompleted = false) }
            when (val res = getArticleForReviewUseCase(articleId)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(article = res.data, isLoading = false) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
        loadPrediction(articleId)
    }

    fun refreshPrediction() {
        val id = _uiState.value.article?.remoteId ?: return
        loadPrediction(id)
    }

    private fun loadPrediction(articleId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isPredictionLoading = true, predictionError = null) }
            when (val res = getArticlePredictionUseCase(articleId)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(prediction = res.data, isPredictionLoading = false) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isPredictionLoading = false, predictionError = res.message) }
                }
            }
        }
    }

    fun onReasonChange(value: String) {
        _uiState.update { it.copy(rejectionReason = value, errorMessage = null) }
    }

    fun rejectArticle() {
        val articleId = _uiState.value.article?.remoteId ?: return
        val reason = _uiState.value.rejectionReason.trim()
        if (reason.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Укажите причину возврата для автора")
            }
            return
        }
        submitVerdict(articleId, ModerationDecision.REJECTED, reason)
    }

    fun approveArticle() {
        val articleId = _uiState.value.article?.remoteId ?: return
        submitVerdict(articleId, ModerationDecision.APPROVED, null)
    }

    private fun submitVerdict(articleId: Long, decision: ModerationDecision, reason: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = moderateArticleUseCase(articleId, decision, reason)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, isCompleted = true) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
                }
            }
        }
    }
}
