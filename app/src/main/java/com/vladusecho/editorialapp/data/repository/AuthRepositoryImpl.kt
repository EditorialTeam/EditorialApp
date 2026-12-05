package com.vladusecho.editorialapp.data.repository

import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.core.common.runCatchingAppResult
import com.vladusecho.editorialapp.core.database.dao.ArticleDao
import com.vladusecho.editorialapp.core.database.dao.BookmarkDao
import com.vladusecho.editorialapp.core.database.dao.MyArticleDao
import com.vladusecho.editorialapp.core.datastore.SessionManager
import com.vladusecho.editorialapp.core.datastore.UserRole
import com.vladusecho.editorialapp.core.datastore.UserSession
import com.vladusecho.editorialapp.core.network.api.AuthApi
import com.vladusecho.editorialapp.core.network.api.UserApi
import com.vladusecho.editorialapp.core.network.dto.LoginRequest
import com.vladusecho.editorialapp.core.network.dto.LogoutRequest
import com.vladusecho.editorialapp.core.network.dto.RefreshRequest
import com.vladusecho.editorialapp.core.network.dto.RegisterAccountRequest
import com.vladusecho.editorialapp.core.network.dto.ResendRequest
import com.vladusecho.editorialapp.core.network.dto.SendPasswordVerificationCodeRequest
import com.vladusecho.editorialapp.core.network.dto.VerifyCodeRequest
import com.vladusecho.editorialapp.core.network.dto.VerifyPasswordRequest
import com.vladusecho.editorialapp.domain.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val userApi: UserApi,
    private val sessionManager: SessionManager,
    private val articleDao: ArticleDao,
    private val myArticleDao: MyArticleDao,
    private val bookmarkDao: BookmarkDao
) : AuthRepository {

    override val sessionFlow: Flow<UserSession?> = sessionManager.sessionFlow

    override suspend fun login(email: String, password: String): AppResult<UserSession> {
        val cleanEmail = email.trim().lowercase()
        val result = runCatchingAppResult {
            val response = authApi.login(LoginRequest(cleanEmail, password))
            sessionManager.saveTokens(
                accessToken = response.accessToken,
                refreshToken = response.refreshToken,
                email = cleanEmail
            )
            runCatching {
                val profile = userApi.getMyProfile()
                sessionManager.updateProfileInfo(
                    username = profile.username,
                    displayName = profile.displayName,
                    avatarObjectKey = profile.avatarObjectKey
                )
            }
            sessionManager.getCurrentSession()
                ?: error("Не удалось сохранить сессию")
        }
        return result
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String,
        displayName: String?
    ): AppResult<Unit> = runCatchingAppResult {
        val cleanEmail = email.trim().lowercase()
        val cleanUsername = username.trim()
        val cleanDisplay = displayName?.trim()?.takeIf { it.isNotEmpty() }

        val response = authApi.register(
            RegisterAccountRequest(
                username = cleanUsername,
                email = cleanEmail,
                password = password,
                displayName = cleanDisplay
            )
        )
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }

    override suspend fun verifyEmail(
        email: String,
        code: String,
        password: String?
    ): AppResult<UserSession?> {
        val cleanEmail = email.trim().lowercase()
        val verifyResult = runCatchingAppResult {
            val response = authApi.verify(VerifyCodeRequest(cleanEmail, code.trim()))
            if (!response.isSuccessful) {
                throw HttpException(response)
            }
        }
        if (verifyResult is AppResult.Error) {
            return verifyResult
        }

        if (password.isNullOrBlank()) {
            return AppResult.Success(null)
        }

        // Wait for async Kafka profile activation (ACCOUNT_STILL_PENDING -> ACTIVE)
        repeat(6) { attempt ->
            val loginResult = login(cleanEmail, password)
            if (loginResult is AppResult.Success) {
                return loginResult
            }
            if (loginResult is AppResult.Error && loginResult.code != "ACCOUNT_STILL_PENDING") {
                return loginResult
            }
            if (attempt < 5) delay(1000L)
        }

        return AppResult.Error(
            message = "Почта подтверждена! Профиль ещё активируется — попробуйте войти через пару секунд.",
            code = "ACCOUNT_STILL_PENDING"
        )
    }

    override suspend fun resendVerificationCode(email: String): AppResult<Unit> =
        runCatchingAppResult {
            val response = authApi.resendVerificationCode(ResendRequest(email.trim().lowercase()))
            if (!response.isSuccessful) {
                throw HttpException(response)
            }
        }

    override suspend fun sendPasswordResetCode(email: String): AppResult<Unit> =
        runCatchingAppResult {
            val response = authApi.sendForgottenPasswordCode(
                SendPasswordVerificationCodeRequest(email.trim().lowercase())
            )
            if (!response.isSuccessful) {
                throw HttpException(response)
            }
        }

    override suspend fun verifyPasswordReset(
        email: String,
        code: String,
        newPassword: String
    ): AppResult<Unit> = runCatchingAppResult {
        val response = authApi.verifyPassword(
            VerifyPasswordRequest(
                email = email.trim().lowercase(),
                emailCode = code.trim(),
                password = newPassword
            )
        )
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }

    override suspend fun resendPasswordResetCode(email: String): AppResult<Unit> =
        runCatchingAppResult {
            val response = authApi.resendPasswordVerification(ResendRequest(email.trim().lowercase()))
            if (!response.isSuccessful) {
                throw HttpException(response)
            }
        }

    override suspend fun refreshSessionInfo(): AppResult<Unit> = runCatchingAppResult {
        val currentSession = sessionManager.getCurrentSession()
        val me = authApi.me()
        val latestRole = UserRole.fromString(me.role)
        if (currentSession != null && latestRole != currentSession.role) {
            // Mint a fresh accessToken carrying the updated role from auth-service DB
            val refreshed = authApi.refresh(RefreshRequest(currentSession.refreshToken))
            sessionManager.saveTokens(
                accessToken = refreshed.accessToken,
                refreshToken = refreshed.refreshToken
            )
        } else {
            sessionManager.updateRole(latestRole)
        }
        val profile = userApi.getMyProfile()
        sessionManager.updateProfileInfo(
            username = profile.username,
            displayName = profile.displayName,
            avatarObjectKey = profile.avatarObjectKey
        )
    }

    override suspend fun logout(): AppResult<Unit> {
        val refreshToken = sessionManager.getCurrentSession()?.refreshToken
        if (!refreshToken.isNullOrBlank()) {
            runCatching { authApi.logout(LogoutRequest(refreshToken)) }
        }
        sessionManager.clear()
        bookmarkDao.clearAll()
        myArticleDao.clearAll()
        articleDao.clearAll()
        return AppResult.Success(Unit)
    }
}
