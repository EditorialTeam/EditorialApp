package com.vladusecho.editorialapp.core.network.api

import com.vladusecho.editorialapp.core.network.dto.AccountRegisterResponse
import com.vladusecho.editorialapp.core.network.dto.AuthMeResponse
import com.vladusecho.editorialapp.core.network.dto.LoginRequest
import com.vladusecho.editorialapp.core.network.dto.LoginResponse
import com.vladusecho.editorialapp.core.network.dto.LogoutRequest
import com.vladusecho.editorialapp.core.network.dto.RefreshRequest
import com.vladusecho.editorialapp.core.network.dto.RefreshResponse
import com.vladusecho.editorialapp.core.network.dto.RegisterAccountRequest
import com.vladusecho.editorialapp.core.network.dto.ResendRequest
import com.vladusecho.editorialapp.core.network.dto.SendPasswordVerificationCodeRequest
import com.vladusecho.editorialapp.core.network.dto.VerifyCodeRequest
import com.vladusecho.editorialapp.core.network.dto.VerifyPasswordRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterAccountRequest): Response<Unit>

    @POST("api/auth/verify")
    suspend fun verify(@Body request: VerifyCodeRequest): Response<Unit>

    @POST("api/auth/resend")
    suspend fun resendVerificationCode(@Body request: ResendRequest): Response<Unit>

    @POST("api/auth/forgotten-password-send")
    suspend fun sendForgottenPasswordCode(@Body request: SendPasswordVerificationCodeRequest): Response<Unit>

    @POST("api/auth/verify-password")
    suspend fun verifyPassword(@Body request: VerifyPasswordRequest): Response<Unit>

    @POST("api/auth/resend-password-verification")
    suspend fun resendPasswordVerification(@Body request: ResendRequest): Response<Unit>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): RefreshResponse

    @POST("api/auth/logout")
    suspend fun logout(@Body request: LogoutRequest)

    @GET("api/auth/me")
    suspend fun me(): AuthMeResponse
}
