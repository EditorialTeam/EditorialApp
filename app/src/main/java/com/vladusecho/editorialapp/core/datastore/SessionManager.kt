package com.vladusecho.editorialapp.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "editorial_session")

enum class UserRole(val title: String) {
    USER(
        "Пользователь"
    ),
    AUTHOR(
        "Автор"
    ),
    EDITOR(
        "Редактор"
    ),
    ADMIN(
        "Администратор"
    );

    val canWriteArticles: Boolean
        get() = this == AUTHOR || this == EDITOR || this == ADMIN

    val canModerate: Boolean
        get() = this == EDITOR || this == ADMIN

    val isAdmin: Boolean
        get() = this == ADMIN

    companion object {
        fun fromString(value: String?): UserRole {
            val normalized = value?.removePrefix("ROLE_")?.uppercase()
            return entries.firstOrNull { it.name == normalized } ?: USER
        }
    }
}

data class UserSession(
    val accessToken: String,
    val refreshToken: String,
    val accountId: Long,
    val role: UserRole,
    val email: String = "",
    val username: String = "",
    val displayName: String? = null,
    val avatarObjectKey: String? = null
)

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val ACCOUNT_ID = longPreferencesKey("account_id")
        val ROLE = stringPreferencesKey("role")
        val EMAIL = stringPreferencesKey("email")
        val USERNAME = stringPreferencesKey("username")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val AVATAR_OBJECT_KEY = stringPreferencesKey("avatar_object_key")
    }

    val sessionFlow: Flow<UserSession?> = context.dataStore.data.map { prefs ->
        val access = prefs[Keys.ACCESS_TOKEN]
        val refresh = prefs[Keys.REFRESH_TOKEN]
        val accountId = prefs[Keys.ACCOUNT_ID]
        if (access.isNullOrBlank() || refresh.isNullOrBlank() || accountId == null) {
            null
        } else {
            UserSession(
                accessToken = access,
                refreshToken = refresh,
                accountId = accountId,
                role = UserRole.fromString(prefs[Keys.ROLE]),
                email = prefs[Keys.EMAIL].orEmpty(),
                username = prefs[Keys.USERNAME].orEmpty(),
                displayName = prefs[Keys.DISPLAY_NAME],
                avatarObjectKey = prefs[Keys.AVATAR_OBJECT_KEY]
            )
        }
    }

    suspend fun getCurrentSession(): UserSession? = sessionFlow.first()

    suspend fun saveTokens(
        accessToken: String,
        refreshToken: String,
        email: String? = null
    ) {
        val claims = JwtPayloadParser.parse(accessToken)
        val accountId = claims?.sub?.toLongOrNull() ?: 0L
        val role = UserRole.fromString(claims?.role)
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
            if (accountId > 0L) prefs[Keys.ACCOUNT_ID] = accountId
            prefs[Keys.ROLE] = role.name
            if (!email.isNullOrBlank()) prefs[Keys.EMAIL] = email
        }
    }

    suspend fun updateProfileInfo(
        username: String,
        displayName: String?,
        avatarObjectKey: String?
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USERNAME] = username
            if (displayName != null) {
                prefs[Keys.DISPLAY_NAME] = displayName
            } else {
                prefs.remove(Keys.DISPLAY_NAME)
            }
            if (avatarObjectKey != null) {
                prefs[Keys.AVATAR_OBJECT_KEY] = avatarObjectKey
            } else {
                prefs.remove(Keys.AVATAR_OBJECT_KEY)
            }
        }
    }

    suspend fun updateRole(role: UserRole) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ROLE] = role.name
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
