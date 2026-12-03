package com.vladusecho.editorialapp.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserProfileDto(
    val username: String,
    val displayName: String? = null,
    val createdAt: String,
    val accountId: Long,
    val profileDescription: String? = null,
    val avatarObjectKey: String? = null
)

@Serializable
data class PatchProfileRequest(
    val displayName: String? = null,
    val profileDescription: String? = null
)

@Serializable
data class PatchProfileResponse(
    val displayName: String? = null,
    val profileDescription: String? = null
)

@Serializable
data class AdminAccountDto(
    val accountId: Long,
    val email: String,
    val username: String,
    val createdAt: String,
    val role: String,
    val status: String
)

@Serializable
data class EditAccountRequest(
    val email: String? = null,
    val username: String? = null,
    val role: String? = null
)

@Serializable
data class EditAccountResponse(
    val email: String? = null,
    val username: String? = null,
    val role: String? = null
)
