package com.vladusecho.editorialapp.core.network.api

import com.vladusecho.editorialapp.core.network.dto.EditorArticleDto
import com.vladusecho.editorialapp.core.network.dto.PageResponse
import com.vladusecho.editorialapp.core.network.dto.RejectReasonRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface EditorApi {
    @GET("api/editor/articles")
    suspend fun getPendingArticles(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
        @Query("sortBy") sortBy: String? = null
    ): PageResponse<EditorArticleDto>

    @POST("api/editor/articles/{id}/moderate")
    suspend fun moderateArticle(
        @Path("id") id: Long,
        @Query("decision") decision: String,
        @Body request: RejectReasonRequest? = null
    )
}
