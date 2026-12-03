package com.vladusecho.editorialapp.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.core.datastore.UserRole
import com.vladusecho.editorialapp.domain.model.AdminUser
import com.vladusecho.editorialapp.domain.usecase.GetAdminUsersUseCase
import com.vladusecho.editorialapp.domain.usecase.SetUserBannedUseCase
import com.vladusecho.editorialapp.domain.usecase.UpdateUserRoleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AdminRoleFilter(val label: String, val role: UserRole?) {
    ALL("Все", null),
    USER("ПОЛЬЗОВАТЕЛЬ", UserRole.USER),
    AUTHOR("АВТОР", UserRole.AUTHOR),
    EDITOR("МОДЕРАТОР", UserRole.EDITOR),
    ADMIN("АДМИН", UserRole.ADMIN)
}

data class AdminRolesUiState(
    val allUsers: List<AdminUser> = emptyList(),
    val filteredUsers: List<AdminUser> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: AdminRoleFilter = AdminRoleFilter.ALL,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class AdminRolesViewModel @Inject constructor(
    private val getAdminUsersUseCase: GetAdminUsersUseCase,
    private val updateUserRoleUseCase: UpdateUserRoleUseCase,
    private val setUserBannedUseCase: SetUserBannedUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminRolesUiState())
    val uiState: StateFlow<AdminRolesUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = getAdminUsersUseCase(page = 0, size = 100)) {
                is AppResult.Success -> {
                    _uiState.update { state ->
                        val users = res.data.items
                        state.copy(
                            allUsers = users,
                            filteredUsers = applyFilters(users, state.searchQuery, state.selectedFilter),
                            isLoading = false
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredUsers = applyFilters(state.allUsers, query, state.selectedFilter)
            )
        }
    }

    fun selectFilter(filter: AdminRoleFilter) {
        _uiState.update { state ->
            state.copy(
                selectedFilter = filter,
                filteredUsers = applyFilters(state.allUsers, state.searchQuery, filter)
            )
        }
    }

    fun changeRole(accountId: Long, newRole: UserRole) {
        viewModelScope.launch {
            when (val res = updateUserRoleUseCase(accountId, newRole)) {
                is AppResult.Success -> refresh()
                is AppResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun toggleBan(user: AdminUser) {
        val shouldBan = user.status != "BANNED"
        viewModelScope.launch {
            when (val res = setUserBannedUseCase(user.accountId, shouldBan)) {
                is AppResult.Success -> refresh()
                is AppResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    private fun applyFilters(
        users: List<AdminUser>,
        query: String,
        filter: AdminRoleFilter
    ): List<AdminUser> {
        val q = query.trim()
        return users.filter { user ->
            val matchesRole = filter.role == null || user.role == filter.role
            val matchesQuery = q.isEmpty() ||
                user.username.contains(q, ignoreCase = true) ||
                user.email.contains(q, ignoreCase = true) ||
                (user.displayName?.contains(q, ignoreCase = true) == true)
            matchesRole && matchesQuery
        }
    }
}
