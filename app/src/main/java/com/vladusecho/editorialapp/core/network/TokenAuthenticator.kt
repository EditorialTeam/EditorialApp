package com.vladusecho.editorialapp.core.network

import com.vladusecho.editorialapp.core.datastore.SessionManager
import com.vladusecho.editorialapp.core.network.api.AuthApi
import com.vladusecho.editorialapp.core.network.dto.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val sessionManager: SessionManager,
    @Named("refreshAuthApi") private val refreshAuthApi: AuthApi
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/api/auth/login") ||
            path.endsWith("/api/auth/register") ||
            path.endsWith("/api/auth/refresh")
        ) {
            return null
        }

        if (responseCount(response) >= 2) {
            return null
        }

        synchronized(lock) {
            val currentSession = runBlocking { sessionManager.getCurrentSession() } ?: return null
            val requestAuth = response.request.header("Authorization")
            val currentToken = "Bearer ${currentSession.accessToken}"

            // If another thread already refreshed the token, retry with the new one
            if (requestAuth != null && requestAuth != currentToken) {
                return response.request.newBuilder()
                    .header("Authorization", currentToken)
                    .build()
            }

            val refreshed = runCatching {
                runBlocking {
                    refreshAuthApi.refresh(RefreshRequest(currentSession.refreshToken))
                }
            }.getOrNull()

            if (refreshed == null) {
                runBlocking { sessionManager.clear() }
                return null
            }

            runBlocking {
                sessionManager.saveTokens(
                    accessToken = refreshed.accessToken,
                    refreshToken = refreshed.refreshToken
                )
            }

            return response.request.newBuilder()
                .header("Authorization", "Bearer ${refreshed.accessToken}")
                .build()
        }
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }
}
