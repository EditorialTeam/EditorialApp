package com.vladusecho.editorialapp.domain.repository

import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.core.datastore.UserSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val sessionFlow: Flow<UserSession?>

    suspend fun login(email: String, password: String): AppResult<UserSession>

    suspend fun register(
        username: String,
        email: String,
        password: String,
        displayName: String?
    ): AppResult<UserSession>

    suspend fun refreshSessionInfo(): AppResult<Unit>

    suspend fun logout(): AppResult<Unit>
}
