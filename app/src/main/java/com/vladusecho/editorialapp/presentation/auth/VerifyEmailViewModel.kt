package com.vladusecho.editorialapp.presentation.auth

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.domain.usecase.VerifyEmailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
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
    val errorMessage: String? = null,
    val isVerifiedAndLoggedIn: Boolean = false,
    val isVerifiedNeedsLogin: Boolean = false
)

@HiltViewModel
class VerifyEmailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val verifyEmailUseCase: VerifyEmailUseCase
) : ViewModel() {

    private val initialEmail: String = savedStateHandle["email"] ?: ""
    private val password: String? = savedStateHandle["password"]

    private val _uiState = MutableStateFlow(VerifyEmailUiState(email = initialEmail))
    val uiState: StateFlow<VerifyEmailUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onCodeChange(value: String) {
        if (value.length <= 16) {
            _uiState.update { it.copy(code = value, errorMessage = null) }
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
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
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
}
