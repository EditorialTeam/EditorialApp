package com.vladusecho.editorialapp.domain.usecase

import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.core.datastore.UserRole
import com.vladusecho.editorialapp.domain.model.AdminUser
import com.vladusecho.editorialapp.domain.model.ModerationArticleItem
import com.vladusecho.editorialapp.domain.model.ModerationDecision
import com.vladusecho.editorialapp.domain.model.ModerationSortBy
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.domain.model.PagedData
import com.vladusecho.editorialapp.domain.model.UserProfile
import com.vladusecho.editorialapp.domain.repository.AdminRepository
import com.vladusecho.editorialapp.domain.repository.ModerationRepository
import com.vladusecho.editorialapp.domain.repository.UserRepository
import java.io.File
import javax.inject.Inject

class GetPendingModerationArticlesUseCase @Inject constructor(
    private val moderationRepository: ModerationRepository
) {
    suspend operator fun invoke(
        page: Int = 0,
        size: Int = 20,
        sortBy: ModerationSortBy = ModerationSortBy.DEFAULT
    ): AppResult<PagedData<ModerationArticleItem>> =
        moderationRepository.getPendingArticles(page, size, sortBy)
}

class GetArticleForReviewUseCase @Inject constructor(
    private val moderationRepository: ModerationRepository
) {
    suspend operator fun invoke(articleId: Long): AppResult<MyArticle> =
        moderationRepository.getArticleForReview(articleId)
}

class ModerateArticleUseCase @Inject constructor(
    private val moderationRepository: ModerationRepository
) {
    suspend operator fun invoke(
        articleId: Long,
        decision: ModerationDecision,
        rejectionReason: String?
    ): AppResult<Unit> = moderationRepository.moderateArticle(articleId, decision, rejectionReason)
}

class GetPublicProfileUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(accountId: Long): AppResult<UserProfile> =
        userRepository.getPublicProfile(accountId)
}

class GetMyProfileUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): AppResult<UserProfile> = userRepository.getMyProfile()
}

class UpdateMyProfileUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(displayName: String?, profileDescription: String?): AppResult<Unit> =
        userRepository.updateMyProfile(displayName, profileDescription)
}

class UploadAvatarUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(file: File, mimeType: String): AppResult<String> =
        userRepository.uploadAvatar(file, mimeType)
}

class GetAdminUsersUseCase @Inject constructor(
    private val adminRepository: AdminRepository
) {
    suspend operator fun invoke(page: Int = 0, size: Int = 50): AppResult<PagedData<AdminUser>> =
        adminRepository.getAdminUsers(page, size)
}

class UpdateUserRoleUseCase @Inject constructor(
    private val adminRepository: AdminRepository
) {
    suspend operator fun invoke(accountId: Long, role: UserRole): AppResult<Unit> =
        adminRepository.updateUserRole(accountId, role)
}

class SetUserBannedUseCase @Inject constructor(
    private val adminRepository: AdminRepository
) {
    suspend operator fun invoke(accountId: Long, ban: Boolean): AppResult<Unit> =
        adminRepository.setUserBanned(accountId, ban)
}
