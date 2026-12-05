package com.vladusecho.editorialapp.core.network.api

import com.vladusecho.editorialapp.core.network.dto.PatchProfileRequest
import com.vladusecho.editorialapp.core.network.dto.PatchProfileResponse
import com.vladusecho.editorialapp.core.network.dto.UploadFileResponse
import com.vladusecho.editorialapp.core.network.dto.UserProfileDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface UserApi {
    @GET("api/users/{accountId}")
    suspend fun getPublicProfile(@Path("accountId") accountId: Long): UserProfileDto

    @GET("api/users/me")
    suspend fun getMyProfile(): UserProfileDto

    @PATCH("api/users/me")
    suspend fun updateMyProfile(@Body request: PatchProfileRequest): PatchProfileResponse

    @Multipart
    @POST("api/users/me/avatar")
    suspend fun uploadAvatar(@Part file: MultipartBody.Part): UploadFileResponse
}
