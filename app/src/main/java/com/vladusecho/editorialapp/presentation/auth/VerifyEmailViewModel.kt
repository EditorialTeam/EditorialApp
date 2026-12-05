package com.vladusecho.editorialapp.presentation.auth

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.domain.usecase.ResendVerificationCodeUseCase
import com.vladusecho.editorialapp.domain.usecase.VerifyEmailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VerifyEmailUiState(
    val email: String = "",
    val code: String = "",
    val isLoading: Boolean = false,
    val isResending: Boolean = false,
    val resendCooldownSeconds: Int = 0,
    val infoMessage: String? = null,
    val errorMessage: String? = null,
    val isVerifiedAndLoggedIn: Boolean = false,
    val isVerifiedNeedsLogin: Boolean = false
)

@HiltViewModel
class VerifyEmailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val verifyEmailUseCase: VerifyEmailUseCase,
    private val resendVerificationCodeUseCase: ResendVerificationCodeUseCase
) : ViewModel() {

    private val initialEmail: String = savedStateHandle["email"] ?: ""
    private val password: String? = savedStateHandle["password"]

    private val _uiState = MutableStateFlow(VerifyEmailUiState(email = initialEmail))
    val uiState: StateFlow<VerifyEmailUiState> = _uiState.asStateFlow()

    private var cooldownJob: Job? = null

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null, infoMessage = null) }
    }

    fun onCodeChange(value: String) {
        if (value.length <= 16) {
            _uiState.update { it.copy(code = value, errorMessage = null, infoMessage = null) }
        }
    }

    fun submit() {
        val state = _uiState.value
        val cleanEmail = state.email.trim()
        val cleanCode = state.code.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Введите корректный email") }
            return
        }
        if (cleanCode.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Введите код из письма") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (val res = verifyEmailUseCase(cleanEmail, cleanCode, password)) {
                is AppResult.Success -> {
                    val session = res.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isVerifiedAndLoggedIn = session != null,
                            isVerifiedNeedsLogin = session == null
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = res.message)
                    }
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
            when (val res = resendVerificationCodeUseCase(cleanEmail)) {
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
