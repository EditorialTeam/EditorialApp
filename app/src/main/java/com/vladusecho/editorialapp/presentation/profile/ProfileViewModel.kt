package com.vladusecho.editorialapp.presentation.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.core.datastore.UserRole
import com.vladusecho.editorialapp.domain.model.Article
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.domain.usecase.GetMyProfileUseCase
import com.vladusecho.editorialapp.domain.usecase.LogoutUseCase
import com.vladusecho.editorialapp.domain.usecase.ObserveFeedUseCase
import com.vladusecho.editorialapp.domain.usecase.ObserveMyArticlesUseCase
import com.vladusecho.editorialapp.domain.usecase.ObserveSessionUseCase
import com.vladusecho.editorialapp.domain.usecase.RefreshMyArticlesUseCase
import com.vladusecho.editorialapp.domain.usecase.RefreshSessionInfoUseCase
import com.vladusecho.editorialapp.domain.usecase.ToggleBookmarkUseCase
import com.vladusecho.editorialapp.domain.usecase.UpdateMyProfileUseCase
import com.vladusecho.editorialapp.domain.usecase.UploadAvatarUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

enum class ProfileContentTab(val label: String) {
    BOOKMARKS("Закладки"),
    MY_ARTICLES("Мои статьи")
}

data class ProfileUiState(
    val username: String = "",
    val email: String = "",
    val displayName: String = "",
    val bio: String = "",
    val avatarObjectKey: String? = null,
    val role: UserRole = UserRole.USER,
    val publicationsCount: Int = 0,
    val selectedTab: ProfileContentTab = ProfileContentTab.BOOKMARKS,
    val searchQuery: String = "",
    val bookmarkedArticles: List<Article> = emptyList(),
    val myArticles: List<MyArticle> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isUploadingAvatar: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null,
    val isLoggedOut: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProfileViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    observeSessionUseCase: ObserveSessionUseCase,
    observeFeedUseCase: ObserveFeedUseCase,
    observeMyArticlesUseCase: ObserveMyArticlesUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
    private val getMyProfileUseCase: GetMyProfileUseCase,
    private val updateMyProfileUseCase: UpdateMyProfileUseCase,
    private val uploadAvatarUseCase: UploadAvatarUseCase,
    private val refreshMyArticlesUseCase: RefreshMyArticlesUseCase,
    private val refreshSessionInfoUseCase: RefreshSessionInfoUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        observeSessionUseCase()
            .onEach { session ->
                if (session != null) {
                    _uiState.update { state ->
                        val nextTab = if (!session.role.canWriteArticles) {
                            ProfileContentTab.BOOKMARKS
                        } else {
                            state.selectedTab
                        }
                        state.copy(
                            email = session.email,
                            role = session.role,
                            selectedTab = nextTab,
                            username = session.username.ifBlank { state.username },
                            avatarObjectKey = session.avatarObjectKey ?: state.avatarObjectKey
                        )
                    }
                }
            }
            .launchIn(viewModelScope)

        observeFeedUseCase(bookmarksOnly = true)
            .onEach { bookmarks ->
                _uiState.update { it.copy(bookmarkedArticles = bookmarks) }
            }
            .launchIn(viewModelScope)

        observeSessionUseCase()
            .flatMapLatest { session ->
                if (session == null || !session.role.canWriteArticles) flowOf(emptyList())
                else observeMyArticlesUseCase(session.accountId)
            }
            .onEach { myList ->
                val publishedCount = myList.count { it.status.name == "PUBLISHED" }
                _uiState.update {
                    it.copy(
                        myArticles = myList,
                        publicationsCount = publishedCount
                    )
                }
            }
            .launchIn(viewModelScope)

        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            refreshSessionInfoUseCase()
            when (val res = getMyProfileUseCase()) {
                is AppResult.Success -> {
                    val profile = res.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            username = profile.username,
                            displayName = profile.displayName.orEmpty(),
                            bio = profile.profileDescription.orEmpty(),
                            avatarObjectKey = profile.avatarObjectKey
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }

            if (_uiState.value.role.canWriteArticles) {
                val articlesRes = refreshMyArticlesUseCase()
                if (articlesRes is AppResult.Success) {
                    val publishedCount = articlesRes.data.count { it.status.name == "PUBLISHED" }
                    _uiState.update { it.copy(publicationsCount = publishedCount) }
                }
            }
        }
    }

    fun selectTab(tab: ProfileContentTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleBookmark(articleId: Long) {
        viewModelScope.launch {
            toggleBookmarkUseCase(articleId)
        }
    }

    fun onDisplayNameChange(value: String) {
        if (value.length <= 40) {
            _uiState.update { it.copy(displayName = value, message = null, errorMessage = null) }
        }
    }

    fun onBioChange(value: String) {
        if (value.length <= 500) {
            _uiState.update { it.copy(bio = value, message = null, errorMessage = null) }
        }
    }

    fun saveProfile() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, message = null, errorMessage = null) }
            when (val res = updateMyProfileUseCase(state.displayName, state.bio)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSaving = false, message = "Профиль сохранён") }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun onAvatarSelected(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingAvatar = true, message = null, errorMessage = null) }
            val tempFile = copyUriToTempFile(uri)
            if (tempFile == null) {
                _uiState.update { it.copy(isUploadingAvatar = false, errorMessage = "Не удалось прочитать файл") }
                return@launch
            }
            val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
            when (val res = uploadAvatarUseCase(tempFile, mimeType)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isUploadingAvatar = false,
                            avatarObjectKey = res.data,
                            message = "Фото профиля обновлено"
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isUploadingAvatar = false, errorMessage = res.message) }
                }
            }
            tempFile.delete()
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _uiState.update { it.copy(isLoggedOut = true) }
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
            val file = File(context.cacheDir, "upload_avatar_${System.currentTimeMillis()}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
            file
        }.getOrNull()
    }
}
