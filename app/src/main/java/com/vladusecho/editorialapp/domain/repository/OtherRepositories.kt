package com.vladusecho.editorialapp.domain.repository

import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.core.datastore.UserRole
import com.vladusecho.editorialapp.domain.model.AdminUser
import com.vladusecho.editorialapp.domain.model.ModerationArticleItem
import com.vladusecho.editorialapp.domain.model.ModerationDecision
import com.vladusecho.editorialapp.domain.model.ModerationSortBy
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.domain.model.PagedData
import com.vladusecho.editorialapp.domain.model.UserProfile
import java.io.File

interface ModerationRepository {
    suspend fun getPendingArticles(
        page: Int = 0,
        size: Int = 20,
        sortBy: ModerationSortBy = ModerationSortBy.DEFAULT
    ): AppResult<PagedData<ModerationArticleItem>>
    suspend fun getArticleForReview(articleId: Long): AppResult<MyArticle>
    suspend fun moderateArticle(
        articleId: Long,
        decision: ModerationDecision,
        rejectionReason: String?
    ): AppResult<Unit>
}

interface UserRepository {
    suspend fun getPublicProfile(accountId: Long): AppResult<UserProfile>
    suspend fun getMyProfile(): AppResult<UserProfile>
    suspend fun updateMyProfile(displayName: String?, profileDescription: String?): AppResult<Unit>
    suspend fun uploadAvatar(file: File, mimeType: String): AppResult<String>
}

interface AdminRepository {
    suspend fun getAdminUsers(page: Int = 0, size: Int = 50): AppResult<PagedData<AdminUser>>
    suspend fun updateUserRole(accountId: Long, role: UserRole): AppResult<Unit>
    suspend fun setUserBanned(accountId: Long, ban: Boolean): AppResult<Unit>
}
