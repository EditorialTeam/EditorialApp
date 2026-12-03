package com.vladusecho.editorialapp.core.common

import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max

object ReadingMetrics {
    private val ruLocale = Locale.forLanguageTag("ru")
    private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM", ruLocale)
        .withZone(ZoneId.systemDefault())

    fun wordCount(text: String): Int {
        if (text.isBlank()) return 0
        return text.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }

    fun readingMinutes(text: String): Int {
        val words = wordCount(text)
        return max(1, ceil(words / 200.0).toInt())
    }

    fun formatWordCount(words: Int): String {
        val formatted = String.format(ruLocale, "%,d", words).replace('\u00A0', ' ')
        val wordLabel = pluralize(words, "слово", "слова", "слов")
        return "$formatted $wordLabel"
    }

    fun formatMaterialsCount(count: Int): String {
        val label = pluralize(count, "материал", "материала", "материалов")
        return "$count $label"
    }

    fun formatReactionsCount(count: Int): String {
        val label = pluralize(count, "реакция", "реакции", "реакций")
        return "$count $label"
    }

    fun formatPublicationsCount(count: Int): String {
        val label = pluralize(count, "публикация", "публикации", "публикаций")
        return "$count $label"
    }

    fun formatAccountsCount(count: Int): String {
        val label = pluralize(count, "аккаунт", "аккаунта", "аккаунтов")
        return "$count $label"
    }

    fun formatShortDate(isoInstant: String?): String {
        if (isoInstant.isNullOrBlank()) return ""
        return runCatching {
            val instant = Instant.parse(isoInstant)
            shortDateFormatter.format(instant).trimEnd('.')
        }.getOrDefault("")
    }

    fun formatRelativeTime(isoInstant: String?): String {
        if (isoInstant.isNullOrBlank()) return ""
        return runCatching {
            val instant = Instant.parse(isoInstant)
            val duration = Duration.between(instant, Instant.now())
            val minutes = duration.toMinutes()
            val hours = duration.toHours()
            val days = duration.toDays()
            when {
                minutes < 1 -> "только что"
                minutes < 60 -> "$minutes мин назад"
                hours < 24 -> "$hours ч назад"
                days < 7 -> "$days д назад"
                else -> shortDateFormatter.format(instant).trimEnd('.')
            }
        }.getOrDefault("")
    }

    fun extractExcerpt(markdown: String, maxLength: Int = 150): String {
        val plain = markdown
            .replace(Regex("```[\\s\\S]*?```"), " ")
            .replace(Regex("`([^`]*)`"), "$1")
            .replace(Regex("^#+\\s*", RegexOption.MULTILINE), "")
            .replace(Regex("^>\\s*", RegexOption.MULTILINE), "")
            .replace(Regex("[*_~]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
        return if (plain.length <= maxLength) plain else plain.take(maxLength).trimEnd() + "…"
    }

    fun pluralize(count: Int, one: String, few: String, many: String): String {
        val mod100 = kotlin.math.abs(count) % 100
        val mod10 = mod100 % 10
        return when {
            mod100 in 11..19 -> many
            mod10 == 1 -> one
            mod10 in 2..4 -> few
            else -> many
        }
    }
}
