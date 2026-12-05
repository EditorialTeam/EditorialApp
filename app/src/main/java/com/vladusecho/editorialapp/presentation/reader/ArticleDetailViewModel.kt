package com.vladusecho.editorialapp.presentation.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.core.datastore.UserRole
import com.vladusecho.editorialapp.domain.model.Article
import com.vladusecho.editorialapp.domain.model.Comment
import com.vladusecho.editorialapp.domain.model.ReactionType
import com.vladusecho.editorialapp.domain.usecase.DeleteCommentUseCase
import com.vladusecho.editorialapp.domain.usecase.FetchArticleDetailUseCase
import com.vladusecho.editorialapp.domain.usecase.GetReactionsUseCase
import com.vladusecho.editorialapp.domain.usecase.GetRepliesUseCase
import com.vladusecho.editorialapp.domain.usecase.GetRootCommentsUseCase
import com.vladusecho.editorialapp.domain.usecase.ObserveArticleDetailUseCase
import com.vladusecho.editorialapp.domain.usecase.ObserveSessionUseCase
import com.vladusecho.editorialapp.domain.usecase.PostCommentUseCase
import com.vladusecho.editorialapp.domain.usecase.ToggleBookmarkUseCase
import com.vladusecho.editorialapp.domain.usecase.ToggleReactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ArticleDetailUiState(
    val article: Article? = null,
    val isLoading: Boolean = true,
    val isAuthenticated: Boolean = false,
    val reactions: Map<ReactionType, Long> = emptyMap(),
    val selectedReaction: ReactionType? = null,
    val rootComments: List<Comment> = emptyList(),
    val totalCommentsCount: Long = 0L,
    val repliesByCommentId: Map<Long, List<Comment>> = emptyMap(),
    val expandedRepliesIds: Set<Long> = emptySet(),
    val commentInput: String = "",
    val replyingTo: Comment? = null,
    val isSendingComment: Boolean = false,
    val currentAccountId: Long = 0L,
    val currentRole: UserRole = UserRole.USER,
    val errorMessage: String? = null
)

@HiltViewModel
class ArticleDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeArticleDetailUseCase: ObserveArticleDetailUseCase,
    private val observeSessionUseCase: ObserveSessionUseCase,
    private val fetchArticleDetailUseCase: FetchArticleDetailUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
    private val getReactionsUseCase: GetReactionsUseCase,
    private val toggleReactionUseCase: ToggleReactionUseCase,
    private val getRootCommentsUseCase: GetRootCommentsUseCase,
    private val getRepliesUseCase: GetRepliesUseCase,
    private val postCommentUseCase: PostCommentUseCase,
    private val deleteCommentUseCase: DeleteCommentUseCase
) : ViewModel() {

    private val articleId: Long = checkNotNull(savedStateHandle["articleId"])

    private val _uiState = MutableStateFlow(ArticleDetailUiState())
    val uiState: StateFlow<ArticleDetailUiState> = _uiState.asStateFlow()

    init {
        observeArticleDetailUseCase(articleId)
            .onEach { article ->
                _uiState.update { it.copy(article = article ?: it.article) }
            }
            .launchIn(viewModelScope)

        observeSessionUseCase()
            .onEach { session ->
                _uiState.update {
                    it.copy(
                        isAuthenticated = session != null,
                        currentAccountId = session?.accountId ?: 0L,
                        currentRole = session?.role ?: UserRole.USER
                    )
                }
            }
            .launchIn(viewModelScope)

        loadAll()
    }

    fun loadAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val hasSession = observeSessionUseCase().first() != null
            when (val articleRes = fetchArticleDetailUseCase(articleId)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(article = articleRes.data, isLoading = false) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = articleRes.message) }
                }
            }
            if (hasSession) {
                refreshReactions()
            }
            refreshComments()
        }
    }

    private suspend fun refreshReactions() {
        when (val res = getReactionsUseCase(articleId)) {
            is AppResult.Success -> _uiState.update { it.copy(reactions = res.data) }
            is AppResult.Error -> Unit
        }
    }

    private suspend fun refreshComments() {
        when (val res = getRootCommentsUseCase(articleId, page = 0, size = 50)) {
            is AppResult.Success -> {
                _uiState.update {
                    it.copy(
                        rootComments = res.data.items,
                        totalCommentsCount = res.data.totalElements
                    )
                }
            }
            is AppResult.Error -> Unit
        }
    }

    fun toggleBookmark() {
        viewModelScope.launch {
            toggleBookmarkUseCase(articleId)
        }
    }

    fun onReactionClick(type: ReactionType) {
        viewModelScope.launch {
            val previous = _uiState.value.selectedReaction
            val res = toggleReactionUseCase(articleId, type, previous)
            if (res is AppResult.Success) {
                _uiState.update { it.copy(selectedReaction = res.data) }
                refreshReactions()
            } else if (res is AppResult.Error) {
                _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun onCommentInputChange(text: String) {
        if (text.length <= 5000) {
            _uiState.update { it.copy(commentInput = text) }
        }
    }

    fun startReply(comment: Comment) {
        _uiState.update { it.copy(replyingTo = comment) }
    }

    fun cancelReply() {
        _uiState.update { it.copy(replyingTo = null) }
    }

    fun sendComment() {
        val state = _uiState.value
        val content = state.commentInput.trim()
        if (content.isBlank() || state.isSendingComment) return

        val parentId = state.replyingTo?.id
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingComment = true, errorMessage = null) }
            when (val res = postCommentUseCase(articleId, content, parentId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSendingComment = false,
                            commentInput = "",
                            replyingTo = null
                        )
                    }
                    refreshComments()
                    if (parentId != null) {
                        loadReplies(parentId, forceExpand = true)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isSendingComment = false, errorMessage = res.message)
                    }
                }
            }
        }
    }

    fun toggleReplies(commentId: Long) {
        val expanded = _uiState.value.expandedRepliesIds
        if (commentId in expanded) {
            _uiState.update { it.copy(expandedRepliesIds = expanded - commentId) }
        } else {
            viewModelScope.launch {
                loadReplies(commentId, forceExpand = true)
            }
        }
    }

    private suspend fun loadReplies(commentId: Long, forceExpand: Boolean) {
        when (val res = getRepliesUseCase(articleId, commentId, page = 0, size = 50)) {
            is AppResult.Success -> {
                _uiState.update { state ->
                    state.copy(
                        repliesByCommentId = state.repliesByCommentId + (commentId to res.data.items),
                        expandedRepliesIds = if (forceExpand) {
                            state.expandedRepliesIds + commentId
                        } else {
                            state.expandedRepliesIds
                        }
                    )
                }
            }
            is AppResult.Error -> Unit
        }
    }

    fun deleteComment(comment: Comment) {
        viewModelScope.launch {
            when (val res = deleteCommentUseCase(articleId, comment.id)) {
                is AppResult.Success -> {
                    refreshComments()
                    if (comment.parentId != null) {
                        loadReplies(comment.parentId, forceExpand = true)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(errorMessage = res.message) }
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
