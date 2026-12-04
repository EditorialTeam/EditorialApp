package com.vladusecho.editorialapp.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.editorialapp.core.datastore.UserSession
import com.vladusecho.editorialapp.domain.usecase.ObserveSessionUseCase
import com.vladusecho.editorialapp.domain.usecase.RefreshSessionInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AuthGateState {
    data object Loading : AuthGateState
    data object Unauthenticated : AuthGateState
    data class Authenticated(val session: UserSession) : AuthGateState
}

@HiltViewModel
class MainViewModel @Inject constructor(
    observeSessionUseCase: ObserveSessionUseCase,
    private val refreshSessionInfoUseCase: RefreshSessionInfoUseCase
) : ViewModel() {

    init {
        viewModelScope.launch {
            if (observeSessionUseCase().first() != null) {
                refreshSessionInfoUseCase()
            }
        }
    }

    val authState: StateFlow<AuthGateState> = observeSessionUseCase()
        .map { session ->
            if (session == null) AuthGateState.Unauthenticated
            else AuthGateState.Authenticated(session)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AuthGateState.Loading
        )
}
