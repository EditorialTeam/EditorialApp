package com.vladusecho.editorialapp.core.network

import com.vladusecho.editorialapp.core.datastore.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath

        val isPublicAuth = path.endsWith("/api/auth/login") ||
            path.endsWith("/api/auth/register") ||
            path.endsWith("/api/auth/verify") ||
            path.endsWith("/api/auth/resend") ||
            path.endsWith("/api/auth/forgotten-password-send") ||
            path.endsWith("/api/auth/verify-password") ||
            path.endsWith("/api/auth/resend-password-verification") ||
            path.endsWith("/api/auth/refresh") ||
            path.endsWith("/api/auth/logout") ||
            path.endsWith("/api/files")

        if (isPublicAuth) {
            return chain.proceed(original)
        }

        val token = runBlocking { sessionManager.getCurrentSession()?.accessToken }
        val request = if (!token.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        return chain.proceed(request)
    }
}
