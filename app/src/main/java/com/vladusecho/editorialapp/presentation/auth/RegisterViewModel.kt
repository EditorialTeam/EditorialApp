package com.vladusecho.editorialapp.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val username: String = "",
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        if (value.length <= 20) {
            _uiState.update { it.copy(username = value, errorMessage = null) }
        }
    }

    fun onDisplayNameChange(value: String) {
        if (value.length <= 40) {
            _uiState.update { it.copy(displayName = value, errorMessage = null) }
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        if (value.length <= 100) {
            _uiState.update { it.copy(password = value, errorMessage = null) }
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun submit() {
        val state = _uiState.value
        val username = state.username.trim()
        val email = state.email.trim()
        val password = state.password

        when {
            username.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Введите имя пользователя (до 20 символов)") }
                return
            }
            email.isBlank() || !email.contains("@") -> {
                _uiState.update { it.copy(errorMessage = "Введите корректный email") }
                return
            }
            password.length < 6 -> {
                _uiState.update { it.copy(errorMessage = "Пароль должен содержать минимум 6 символов") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = registerUseCase(username, email, password, state.displayName)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }
}
