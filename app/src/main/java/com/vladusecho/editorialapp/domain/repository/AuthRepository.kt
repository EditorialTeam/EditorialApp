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
    ): AppResult<Unit>

    suspend fun verifyEmail(
        email: String,
        code: String,
        password: String? = null
    ): AppResult<UserSession?>

    suspend fun resendVerificationCode(email: String): AppResult<Unit>

    suspend fun sendPasswordResetCode(email: String): AppResult<Unit>

    suspend fun verifyPasswordReset(email: String, code: String, newPassword: String): AppResult<Unit>

    suspend fun resendPasswordResetCode(email: String): AppResult<Unit>

    suspend fun refreshSessionInfo(): AppResult<Unit>

    suspend fun logout(): AppResult<Unit>
}
