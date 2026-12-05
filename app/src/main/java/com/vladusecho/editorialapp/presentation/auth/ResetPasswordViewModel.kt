package com.vladusecho.editorialapp.presentation.auth

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.domain.usecase.ResendPasswordResetCodeUseCase
import com.vladusecho.editorialapp.domain.usecase.SendPasswordResetCodeUseCase
import com.vladusecho.editorialapp.domain.usecase.VerifyPasswordResetUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResetPasswordUiState(
    val email: String = "",
    val isEmailLocked: Boolean = false,
    val isCodeSent: Boolean = false,
    val code: String = "",
    val newPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val isResending: Boolean = false,
    val resendCooldownSeconds: Int = 0,
    val infoMessage: String? = null,
    val errorMessage: String? = null,
    val isResetSuccess: Boolean = false
)

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sendPasswordResetCodeUseCase: SendPasswordResetCodeUseCase,
    private val verifyPasswordResetUseCase: VerifyPasswordResetUseCase,
    private val resendPasswordResetCodeUseCase: ResendPasswordResetCodeUseCase
) : ViewModel() {

    private val initialEmail: String = savedStateHandle["email"] ?: ""
    private val isLoggedInChange: Boolean = savedStateHandle["isChange"] ?: false

    private val _uiState = MutableStateFlow(
        ResetPasswordUiState(
            email = initialEmail,
            isEmailLocked = isLoggedInChange && initialEmail.isNotBlank()
        )
    )
    val uiState: StateFlow<ResetPasswordUiState> = _uiState.asStateFlow()

    private var cooldownJob: Job? = null

    fun onEmailChange(value: String) {
        if (!_uiState.value.isEmailLocked) {
            _uiState.update { it.copy(email = value, errorMessage = null, infoMessage = null) }
        }
    }

    fun onCodeChange(value: String) {
        if (value.length <= 6) {
            _uiState.update { it.copy(code = value, errorMessage = null, infoMessage = null) }
        }
    }

    fun onPasswordChange(value: String) {
        if (value.length <= 100) {
            _uiState.update { it.copy(newPassword = value, errorMessage = null, infoMessage = null) }
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun sendCode() {
        val cleanEmail = _uiState.value.email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Введите корректный email") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (val res = sendPasswordResetCodeUseCase(cleanEmail)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isCodeSent = true,
                            infoMessage = "Код для смены пароля отправлен на $cleanEmail"
                        )
                    }
                    startCooldown()
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun resendCode() {
        val state = _uiState.value
        if (state.isResending || state.resendCooldownSeconds > 0) return
        val cleanEmail = state.email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Введите корректный email") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isResending = true, errorMessage = null, infoMessage = null) }
            when (val res = resendPasswordResetCodeUseCase(cleanEmail)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isResending = false,
                            infoMessage = "Новый код отправлен на $cleanEmail"
                        )
                    }
                    startCooldown()
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isResending = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun submitNewPassword() {
        val state = _uiState.value
        val cleanEmail = state.email.trim()
        val cleanCode = state.code.trim()
        when {
            cleanEmail.isBlank() || !cleanEmail.contains("@") -> {
                _uiState.update { it.copy(errorMessage = "Введите корректный email") }
                return
            }
            cleanCode.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Введите код из письма") }
                return
            }
            state.newPassword.length < 6 -> {
                _uiState.update { it.copy(errorMessage = "Пароль должен содержать минимум 6 символов") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (val res = verifyPasswordResetUseCase(cleanEmail, cleanCode, state.newPassword)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isResetSuccess = true) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    private fun startCooldown() {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            for (sec in 60 downTo 1) {
                _uiState.update { it.copy(resendCooldownSeconds = sec) }
                delay(1000L)
            }
            _uiState.update { it.copy(resendCooldownSeconds = 0) }
        }
    }
}
