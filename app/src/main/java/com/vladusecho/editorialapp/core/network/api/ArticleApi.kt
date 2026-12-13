package com.vladusecho.editorialapp.core.network.api

import com.vladusecho.editorialapp.core.network.dto.ArticleEntityDto
import com.vladusecho.editorialapp.core.network.dto.ArticleFeedDto
import com.vladusecho.editorialapp.core.network.dto.ArticleImageDto
import com.vladusecho.editorialapp.core.network.dto.ArticlePredictionDto
import com.vladusecho.editorialapp.core.network.dto.CommentDto
import com.vladusecho.editorialapp.core.network.dto.CreateArticleRequest
import com.vladusecho.editorialapp.core.network.dto.CreateReactionRequest
import com.vladusecho.editorialapp.core.network.dto.CreateReactionResponse
import com.vladusecho.editorialapp.core.network.dto.GetReactionsDto
import com.vladusecho.editorialapp.core.network.dto.PageResponse
import com.vladusecho.editorialapp.core.network.dto.PatchArticleRequest
import com.vladusecho.editorialapp.core.network.dto.PatchCommentRequest
import com.vladusecho.editorialapp.core.network.dto.PostCommentRequest
import com.vladusecho.editorialapp.core.network.dto.UpdateArticleRequest
import com.vladusecho.editorialapp.core.network.dto.UploadFileResponse
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ArticleApi {
    @GET("api/articles")
    suspend fun getArticles(
        @Query("status") status: String? = "PUBLISHED",
        @Query("authorAccountId") authorAccountId: Long? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageResponse<ArticleFeedDto>

    @GET("api/articles/my")
    suspend fun getMyArticles(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageResponse<ArticleEntityDto>

    @GET("api/articles/{id}")
    suspend fun getArticleById(@Path("id") id: Long): ArticleFeedDto

    @GET("api/articles/{id}/prediction")
    suspend fun getArticlePrediction(@Path("id") id: Long): ArticlePredictionDto

    @POST("api/articles")
    suspend fun createArticle(@Body request: CreateArticleRequest): ArticleEntityDto

    @PUT("api/articles/{id}")
    suspend fun updateArticle(
        @Path("id") id: Long,
        @Body request: UpdateArticleRequest
    ): ArticleEntityDto

    @PATCH("api/articles/{id}")
    suspend fun patchArticle(
        @Path("id") id: Long,
        @Body request: PatchArticleRequest
    ): ArticleEntityDto

    @DELETE("api/articles/{id}")
    suspend fun deleteArticle(@Path("id") id: Long)

    @POST("api/articles/{id}/submit")
    suspend fun submitForReview(@Path("id") id: Long)

    @POST("api/articles/{id}/archive")
    suspend fun archiveArticle(@Path("id") id: Long)

    @POST("api/articles/{id}/withdraw-from-review")
    suspend fun withdrawFromReview(@Path("id") id: Long)

    @Multipart
    @POST("api/articles/file/{articleId}")
    suspend fun uploadArticleFile(
        @Path("articleId") articleId: Long,
        @Query("category") category: String,
        @Part file: MultipartBody.Part
    ): UploadFileResponse

    @GET("api/articles/file/{articleId}")
    suspend fun getArticleImages(@Path("articleId") articleId: Long): List<ArticleImageDto>

    @Multipart
    @PUT("api/articles/file/{articleId}/{imageId}")
    suspend fun replaceArticleImage(
        @Path("articleId") articleId: Long,
        @Path("imageId") imageId: Long,
        @Part file: MultipartBody.Part
    ): UploadFileResponse

    @DELETE("api/articles/file/{articleId}/{imageId}")
    suspend fun deleteArticleImage(
        @Path("articleId") articleId: Long,
        @Path("imageId") imageId: Long
    )

    @GET("api/articles/{articleId}/reactions")
    suspend fun getReactions(@Path("articleId") articleId: Long): GetReactionsDto

    @PUT("api/articles/{articleId}/reactions")
    suspend fun putReaction(
        @Path("articleId") articleId: Long,
        @Body request: CreateReactionRequest
    ): CreateReactionResponse

    @DELETE("api/articles/{articleId}/reactions")
    suspend fun deleteReaction(@Path("articleId") articleId: Long)

    @GET("api/articles/{articleId}/comments")
    suspend fun getRootComments(
        @Path("articleId") articleId: Long,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageResponse<CommentDto>

    @GET("api/articles/{articleId}/comments/{rootCommentId}/replies")
    suspend fun getReplies(
        @Path("articleId") articleId: Long,
        @Path("rootCommentId") rootCommentId: Long,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageResponse<CommentDto>

    @POST("api/articles/{articleId}/comments")
    suspend fun postComment(
        @Path("articleId") articleId: Long,
        @Body request: PostCommentRequest
    ): CommentDto

    @PATCH("api/articles/{articleId}/comments/{commentId}")
    suspend fun editComment(
        @Path("articleId") articleId: Long,
        @Path("commentId") commentId: Long,
        @Body request: PatchCommentRequest
    ): PatchCommentRequest

    @DELETE("api/articles/{articleId}/comments/{commentId}")
    suspend fun deleteComment(
        @Path("articleId") articleId: Long,
        @Path("commentId") commentId: Long
    )
}
