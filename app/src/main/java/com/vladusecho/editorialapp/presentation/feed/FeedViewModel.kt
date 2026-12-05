package com.vladusecho.editorialapp.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.domain.model.Article
import com.vladusecho.editorialapp.domain.usecase.ObserveFeedUseCase
import com.vladusecho.editorialapp.domain.usecase.ObserveSessionUseCase
import com.vladusecho.editorialapp.domain.usecase.RefreshFeedUseCase
import com.vladusecho.editorialapp.domain.usecase.ToggleBookmarkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FeedUiState(
    val articles: List<Article> = emptyList(),
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
    val bookmarksOnly: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val canLoadMore: Boolean = true,
    val currentPage: Int = 0,
    val errorMessage: String? = null,
    val isAuthenticated: Boolean = false,
    val canWriteArticles: Boolean = false
)

private data class FeedFilterState(
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
    val bookmarksOnly: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val canLoadMore: Boolean = true,
    val currentPage: Int = 0,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FeedViewModel @Inject constructor(
    private val observeFeedUseCase: ObserveFeedUseCase,
    private val refreshFeedUseCase: RefreshFeedUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
    observeSessionUseCase: ObserveSessionUseCase
) : ViewModel() {

    private val filterState = MutableStateFlow(FeedFilterState())

    private val articlesFlow = filterState
        .flatMapLatest { state -> observeFeedUseCase(bookmarksOnly = state.bookmarksOnly) }

    val uiState: StateFlow<FeedUiState> = combine(
        articlesFlow,
        filterState,
        observeSessionUseCase()
    ) { articles, filter, session ->
        val query = filter.searchQuery.trim()
        val filtered = if (query.isEmpty()) {
            articles
        } else {
            articles.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.content.contains(query, ignoreCase = true) ||
                    (it.authorDisplayName?.contains(query, ignoreCase = true) == true)
            }
        }
        FeedUiState(
            articles = filtered,
            searchQuery = filter.searchQuery,
            isSearchVisible = filter.isSearchVisible,
            bookmarksOnly = filter.bookmarksOnly,
            isRefreshing = filter.isRefreshing,
            isLoadingMore = filter.isLoadingMore,
            canLoadMore = filter.canLoadMore,
            currentPage = filter.currentPage,
            errorMessage = filter.errorMessage,
            isAuthenticated = session != null,
            canWriteArticles = session?.role?.canWriteArticles == true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FeedUiState(isRefreshing = true)
    )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            filterState.update { it.copy(isRefreshing = true, errorMessage = null) }
            when (val res = refreshFeedUseCase(page = 0, size = 20)) {
                is AppResult.Success -> {
                    filterState.update {
                        it.copy(
                            isRefreshing = false,
                            currentPage = 0,
                            canLoadMore = !res.data.isLast
                        )
                    }
                }
                is AppResult.Error -> {
                    filterState.update {
                        it.copy(isRefreshing = false, errorMessage = res.message)
                    }
                }
            }
        }
    }

    fun loadNextPage() {
        val current = filterState.value
        if (current.isLoadingMore || !current.canLoadMore || current.bookmarksOnly) return
        val nextPage = current.currentPage + 1
        viewModelScope.launch {
            filterState.update { it.copy(isLoadingMore = true) }
            when (val res = refreshFeedUseCase(page = nextPage, size = 20)) {
                is AppResult.Success -> {
                    filterState.update {
                        it.copy(
                            isLoadingMore = false,
                            currentPage = nextPage,
                            canLoadMore = !res.data.isLast
                        )
                    }
                }
                is AppResult.Error -> {
                    filterState.update { it.copy(isLoadingMore = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun toggleSearchVisibility() {
        filterState.update {
            val next = !it.isSearchVisible
            it.copy(
                isSearchVisible = next,
                searchQuery = if (!next) "" else it.searchQuery
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun toggleBookmarksOnly() {
        filterState.update { it.copy(bookmarksOnly = !it.bookmarksOnly) }
    }

    fun toggleBookmark(articleId: Long) {
        viewModelScope.launch {
            toggleBookmarkUseCase(articleId)
        }
    }
}
