package com.vladusecho.editorialapp.presentation.navigation

object NavRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FEED = "feed"
    const val ARTICLE_DETAIL = "article/{articleId}"
    const val DRAFTS = "drafts"
    const val EDITOR = "editor?localId={localId}"
    const val MODERATION_QUEUE = "moderation"
    const val MODERATION_REVIEW = "moderation/{articleId}"
    const val PROFILE = "profile"
    const val ADMIN_ROLES = "admin/roles"

    fun articleDetail(articleId: Long) = "article/$articleId"
    fun editor(localId: String? = null) =
        if (localId.isNullOrBlank()) "editor" else "editor?localId=$localId"
    fun moderationReview(articleId: Long) = "moderation/$articleId"
}
