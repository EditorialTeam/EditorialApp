package com.vladusecho.editorialapp.presentation.navigation

import android.net.Uri

object NavRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val VERIFY_EMAIL = "verify_email?email={email}&password={password}"
    const val RESET_PASSWORD = "reset_password?email={email}&isChange={isChange}"
    const val FEED = "feed"
    const val ARTICLE_DETAIL = "article/{articleId}"
    const val AUTHOR_PROFILE = "author/{accountId}"
    const val DRAFTS = "drafts"
    const val EDITOR = "editor?localId={localId}"
    const val MODERATION_QUEUE = "moderation"
    const val MODERATION_REVIEW = "moderation/{articleId}"
    const val PROFILE = "profile"
    const val PROFILE_SETTINGS = "profile/settings"
    const val ADMIN_ROLES = "admin/roles"

    fun verifyEmail(email: String, password: String? = null): String {
        val encEmail = Uri.encode(email)
        val encPass = password?.let { "&password=${Uri.encode(it)}" }.orEmpty()
        return "verify_email?email=$encEmail$encPass"
    }
    fun resetPassword(email: String = "", isChange: Boolean = false): String {
        val encEmail = Uri.encode(email)
        return "reset_password?email=$encEmail&isChange=$isChange"
    }
    fun articleDetail(articleId: Long) = "article/$articleId"
    fun authorProfile(accountId: Long) = "author/$accountId"
    fun editor(localId: String? = null) =
        if (localId.isNullOrBlank()) "editor" else "editor?localId=$localId"
    fun moderationReview(articleId: Long) = "moderation/$articleId"
}
