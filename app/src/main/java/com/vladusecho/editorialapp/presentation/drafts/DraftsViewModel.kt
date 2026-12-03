package com.vladusecho.editorialapp.presentation.drafts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.domain.model.ArticleStatus
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.domain.usecase.DeleteMyArticleUseCase
import com.vladusecho.editorialapp.domain.usecase.ObserveMyArticlesUseCase
import com.vladusecho.editorialapp.domain.usecase.ObserveSessionUseCase
import com.vladusecho.editorialapp.domain.usecase.RefreshMyArticlesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class DraftFilter(val label: String) {
    ALL("Все"),
    DRAFT("Черновики"),
    REJECTED("Возврат"),
    PENDING("На проверке"),
    PUBLISHED("Опубликованы")
}

data class DraftsUiState(
    val items: List<MyArticle> = emptyList(),
    val selectedFilter: DraftFilter = DraftFilter.ALL,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DraftsViewModel @Inject constructor(
    observeSessionUseCase: ObserveSessionUseCase,
    private val observeMyArticlesUseCase: ObserveMyArticlesUseCase,
    private val refreshMyArticlesUseCase: RefreshMyArticlesUseCase,
    private val deleteMyArticleUseCase: DeleteMyArticleUseCase
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(DraftFilter.ALL)
    private val refreshState = MutableStateFlow(false to (null as String?))

    private val myArticlesFlow = observeSessionUseCase().flatMapLatest { session ->
        if (session == null) flowOf(emptyList())
        else observeMyArticlesUseCase(session.accountId)
    }

    val uiState: StateFlow<DraftsUiState> = combine(
        myArticlesFlow,
        selectedFilter,
        refreshState
    ) { items, filter, (isRefreshing, error) ->
        val filtered = when (filter) {
            DraftFilter.ALL -> items
            DraftFilter.DRAFT -> items.filter { it.status == ArticleStatus.DRAFT }
            DraftFilter.REJECTED -> items.filter { it.status == ArticleStatus.REJECTED }
            DraftFilter.PENDING -> items.filter { it.status == ArticleStatus.PENDING_REVIEW }
            DraftFilter.PUBLISHED -> items.filter { it.status == ArticleStatus.PUBLISHED }
        }
        DraftsUiState(
            items = filtered,
            selectedFilter = filter,
            isRefreshing = isRefreshing,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DraftsUiState(isRefreshing = true)
    )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            refreshState.value = true to null
            when (val res = refreshMyArticlesUseCase()) {
                is AppResult.Success -> refreshState.value = false to null
                is AppResult.Error -> refreshState.value = false to res.message
            }
        }
    }

    fun selectFilter(filter: DraftFilter) {
        selectedFilter.value = filter
    }

    fun deleteArticle(article: MyArticle) {
        viewModelScope.launch {
            when (val res = deleteMyArticleUseCase(article.localId, article.remoteId)) {
                is AppResult.Success -> Unit
                is AppResult.Error -> refreshState.update { it.first to res.message }
            }
        }
    }
}
