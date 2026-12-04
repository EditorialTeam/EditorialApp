package com.vladusecho.editorialapp.presentation.navigation

import android.net.Uri

object NavRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val VERIFY_EMAIL = "verify_email?email={email}&password={password}"
    const val FEED = "feed"
    const val ARTICLE_DETAIL = "article/{articleId}"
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
    fun articleDetail(articleId: Long) = "article/$articleId"
    fun editor(localId: String? = null) =
        if (localId.isNullOrBlank()) "editor" else "editor?localId=$localId"
    fun moderationReview(articleId: Long) = "moderation/$articleId"
}
