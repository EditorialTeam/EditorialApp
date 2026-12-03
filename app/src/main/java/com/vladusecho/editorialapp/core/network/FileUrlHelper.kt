package com.vladusecho.editorialapp.core.network

import com.vladusecho.editorialapp.BuildConfig
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object FileUrlHelper {
    fun resolveFileUrl(objectKey: String?): String? {
        if (objectKey.isNullOrBlank()) return null
        val encoded = URLEncoder.encode(objectKey, StandardCharsets.UTF_8.toString())
        return "${BuildConfig.BASE_URL}api/files?key=$encoded"
    }
}
