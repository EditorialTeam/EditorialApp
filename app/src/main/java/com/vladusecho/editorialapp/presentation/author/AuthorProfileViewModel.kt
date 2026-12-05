package com.vladusecho.editorialapp.presentation.author

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.domain.model.Article
import com.vladusecho.editorialapp.domain.model.UserProfile
import com.vladusecho.editorialapp.domain.usecase.GetAuthorArticlesUseCase
import com.vladusecho.editorialapp.domain.usecase.GetPublicProfileUseCase
import com.vladusecho.editorialapp.domain.usecase.ToggleBookmarkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthorProfileUiState(
    val profile: UserProfile? = null,
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class AuthorProfileViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPublicProfileUseCase: GetPublicProfileUseCase,
    private val getAuthorArticlesUseCase: GetAuthorArticlesUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase
) : ViewModel() {

    private val accountId: Long = checkNotNull(savedStateHandle["accountId"])

    private val _uiState = MutableStateFlow(AuthorProfileUiState())
    val uiState: StateFlow<AuthorProfileUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val profileRes = getPublicProfileUseCase(accountId)
            val articlesRes = getAuthorArticlesUseCase(accountId, page = 0, size = 50)

            _uiState.update { state ->
                val profile = (profileRes as? AppResult.Success)?.data ?: state.profile
                val articles = (articlesRes as? AppResult.Success)?.data?.items ?: state.articles
                val error = (profileRes as? AppResult.Error)?.message
                    ?: (articlesRes as? AppResult.Error)?.message
                state.copy(
                    profile = profile,
                    articles = articles,
                    isLoading = false,
                    errorMessage = if (profile == null && articles.isEmpty()) error else null
                )
            }
        }
    }

    fun toggleBookmark(articleId: Long) {
        viewModelScope.launch {
            val isNowBookmarked = toggleBookmarkUseCase(articleId)
            _uiState.update { state ->
                state.copy(
                    articles = state.articles.map {
                        if (it.id == articleId) it.copy(isBookmarked = isNowBookmarked) else it
                    }
                )
            }
        }
    }
}
