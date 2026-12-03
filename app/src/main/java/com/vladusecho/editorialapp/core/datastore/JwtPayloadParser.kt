package com.vladusecho.editorialapp.core.datastore

import android.util.Base64
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class JwtClaims(
    val sub: String? = null,
    val role: String? = null,
    val exp: Long? = null
)

object JwtPayloadParser {
    private val json = Json { ignoreUnknownKeys = true }

    fun parse(token: String): JwtClaims? {
        return runCatching {
            val parts = token.split(".")
            if (parts.size < 2) return null
            val payloadBytes = Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val payloadJson = String(payloadBytes, Charsets.UTF_8)
            json.decodeFromString<JwtClaims>(payloadJson)
        }.getOrNull()
    }
}
