package com.vladusecho.editorialapp.core.network.api

import com.vladusecho.editorialapp.core.network.dto.AdminAccountDto
import com.vladusecho.editorialapp.core.network.dto.EditAccountRequest
import com.vladusecho.editorialapp.core.network.dto.EditAccountResponse
import com.vladusecho.editorialapp.core.network.dto.PageResponse
import com.vladusecho.editorialapp.core.network.dto.PatchProfileRequest
import com.vladusecho.editorialapp.core.network.dto.PatchProfileResponse
import com.vladusecho.editorialapp.core.network.dto.UserProfileDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface AdminApi {
    @GET("api/admin/accounts")
    suspend fun getAccounts(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50
    ): PageResponse<AdminAccountDto>

    @GET("api/admin/accounts/{accountId}")
    suspend fun getAccountById(@Path("accountId") accountId: Long): AdminAccountDto

    @PATCH("api/admin/accounts/{accountId}")
    suspend fun editAccount(
        @Path("accountId") accountId: Long,
        @Body request: EditAccountRequest
    ): EditAccountResponse

    @POST("api/admin/accounts/{accountId}/ban")
    suspend fun banAccount(@Path("accountId") accountId: Long)

    @POST("api/admin/accounts/{accountId}/unban")
    suspend fun unbanAccount(@Path("accountId") accountId: Long)

    @GET("api/admin/users")
    suspend fun getUserProfiles(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50
    ): PageResponse<UserProfileDto>

    @PATCH("api/admin/users/{accountId}")
    suspend fun editUserProfile(
        @Path("accountId") accountId: Long,
        @Body request: PatchProfileRequest
    ): PatchProfileResponse
}
