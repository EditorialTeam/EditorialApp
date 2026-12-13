package com.vladusecho.editorialapp.data.repository

import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.core.common.runCatchingAppResult
import com.vladusecho.editorialapp.core.datastore.SessionManager
import com.vladusecho.editorialapp.core.datastore.UserRole
import com.vladusecho.editorialapp.core.network.api.AdminApi
import com.vladusecho.editorialapp.core.network.api.ArticleApi
import com.vladusecho.editorialapp.core.network.api.EditorApi
import com.vladusecho.editorialapp.core.network.api.UserApi
import com.vladusecho.editorialapp.core.network.dto.EditAccountRequest
import com.vladusecho.editorialapp.core.network.dto.PatchProfileRequest
import com.vladusecho.editorialapp.core.network.dto.RejectReasonRequest
import com.vladusecho.editorialapp.data.mapper.toDomain
import com.vladusecho.editorialapp.data.mapper.toModerationItem
import com.vladusecho.editorialapp.domain.model.AdminUser
import com.vladusecho.editorialapp.domain.model.ArticleStatus
import com.vladusecho.editorialapp.domain.model.ModerationArticleItem
import com.vladusecho.editorialapp.domain.model.ModerationDecision
import com.vladusecho.editorialapp.domain.model.ModerationSortBy
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.domain.model.PagedData
import com.vladusecho.editorialapp.domain.model.UserProfile
import com.vladusecho.editorialapp.domain.repository.AdminRepository
import com.vladusecho.editorialapp.domain.repository.ModerationRepository
import com.vladusecho.editorialapp.domain.repository.UserRepository
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ModerationRepositoryImpl @Inject constructor(
    private val editorApi: EditorApi,
    private val articleApi: ArticleApi
) : ModerationRepository {

    override suspend fun getPendingArticles(
        page: Int,
        size: Int,
        sortBy: ModerationSortBy
    ): AppResult<PagedData<ModerationArticleItem>> =
        runCatchingAppResult {
            val resp = editorApi.getPendingArticles(page, size, sortBy.apiValue)
            PagedData(
                items = resp.content.map { it.toModerationItem() },
                page = resp.number,
                totalPages = resp.totalPages,
                totalElements = resp.totalElements,
                isLast = resp.last
            )
        }

    override suspend fun getArticleForReview(articleId: Long): AppResult<MyArticle> =
        runCatchingAppResult {
            val dto = articleApi.getArticleById(articleId)
            val firstAuthor = dto.authorInfo.entries.firstOrNull()
            MyArticle(
                localId = "remote_${dto.articleId}",
                remoteId = dto.articleId,
                title = dto.title,
                content = dto.content,
                authorAccountId = firstAuthor?.key?.toLongOrNull() ?: 0L,
                status = ArticleStatus.fromString(dto.status),
                createdAt = dto.createdAt,
                updatedAt = null,
                publishedAt = dto.publishedAt,
                coverObjectKey = dto.coverObjectKey,
                localCoverUri = null,
                rejectionReason = dto.rejectionReason
            )
        }

    override suspend fun moderateArticle(
        articleId: Long,
        decision: ModerationDecision,
        rejectionReason: String?
    ): AppResult<Unit> = runCatchingAppResult {
        val body = if (decision == ModerationDecision.REJECTED && !rejectionReason.isNullOrBlank()) {
            RejectReasonRequest(rejectionReason.trim())
        } else {
            null
        }
        editorApi.moderateArticle(articleId, decision.name, body)
    }
}

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi,
    private val sessionManager: SessionManager
) : UserRepository {

    override suspend fun getPublicProfile(accountId: Long): AppResult<UserProfile> =
        runCatchingAppResult {
            userApi.getPublicProfile(accountId).toDomain()
        }

    override suspend fun getMyProfile(): AppResult<UserProfile> = runCatchingAppResult {
        val dto = userApi.getMyProfile()
        sessionManager.updateProfileInfo(
            username = dto.username,
            displayName = dto.displayName,
            avatarObjectKey = dto.avatarObjectKey
        )
        dto.toDomain()
    }

    override suspend fun updateMyProfile(
        displayName: String?,
        profileDescription: String?
    ): AppResult<Unit> = runCatchingAppResult {
        val resp = userApi.updateMyProfile(
            PatchProfileRequest(
                displayName = displayName?.trim(),
                profileDescription = profileDescription?.trim()
            )
        )
        val current = sessionManager.getCurrentSession()
        if (current != null) {
            sessionManager.updateProfileInfo(
                username = current.username,
                displayName = resp.displayName,
                avatarObjectKey = current.avatarObjectKey
            )
        }
    }

    override suspend fun uploadAvatar(file: File, mimeType: String): AppResult<String> =
        runCatchingAppResult {
            val body = file.asRequestBody(mimeType.toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("file", file.name, body)
            val resp = userApi.uploadAvatar(part)
            val current = sessionManager.getCurrentSession()
            if (current != null) {
                sessionManager.updateProfileInfo(
                    username = current.username,
                    displayName = current.displayName,
                    avatarObjectKey = resp.objectKey
                )
            }
            resp.objectKey
        }
}

@Singleton
class AdminRepositoryImpl @Inject constructor(
    private val adminApi: AdminApi
) : AdminRepository {

    override suspend fun getAdminUsers(page: Int, size: Int): AppResult<PagedData<AdminUser>> =
        runCatchingAppResult {
            val accountsPage = adminApi.getAccounts(page, size)
            val profilesMap = runCatching {
                adminApi.getUserProfiles(page, size).content.associateBy { it.accountId }
            }.getOrDefault(emptyMap())

            val merged = accountsPage.content.map { acc ->
                val profile = profilesMap[acc.accountId]
                AdminUser(
                    accountId = acc.accountId,
                    username = acc.username,
                    email = acc.email,
                    role = UserRole.fromString(acc.role),
                    status = acc.status,
                    displayName = profile?.displayName,
                    avatarObjectKey = profile?.avatarObjectKey,
                    createdAt = acc.createdAt
                )
            }

            PagedData(
                items = merged,
                page = accountsPage.number,
                totalPages = accountsPage.totalPages,
                totalElements = accountsPage.totalElements,
                isLast = accountsPage.last
            )
        }

    override suspend fun updateUserRole(accountId: Long, role: UserRole): AppResult<Unit> =
        runCatchingAppResult {
            adminApi.editAccount(accountId, EditAccountRequest(role = role.name))
            Unit
        }

    override suspend fun setUserBanned(accountId: Long, ban: Boolean): AppResult<Unit> =
        runCatchingAppResult {
            if (ban) {
                adminApi.banAccount(accountId)
            } else {
                adminApi.unbanAccount(accountId)
            }
        }
}
