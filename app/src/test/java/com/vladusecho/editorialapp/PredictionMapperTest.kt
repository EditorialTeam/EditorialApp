package com.vladusecho.editorialapp

import com.vladusecho.editorialapp.core.network.dto.ArticlePredictionDto
import com.vladusecho.editorialapp.core.network.dto.EditorArticleDto
import com.vladusecho.editorialapp.data.mapper.toDomain
import com.vladusecho.editorialapp.data.mapper.toModerationItem
import com.vladusecho.editorialapp.domain.model.ArticleStatus
import com.vladusecho.editorialapp.domain.model.EngagementLevel
import com.vladusecho.editorialapp.domain.model.PredictionStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PredictionMapperTest {

    @Test
    fun `ArticlePredictionDto maps READY state with probabilities and risk score`() {
        val dto = ArticlePredictionDto(
            articleId = 42L,
            status = "READY",
            stale = false,
            approvalProbability = 0.82,
            recommendedApproved = true,
            predictedEngagementLevel = "HIGH",
            predictedEngagementScore = 76.5,
            engagementProbabilities = mapOf(
                "LOW" to 0.08,
                "MEDIUM" to 0.22,
                "HIGH" to 0.70,
                "UNKNOWN_KEY" to 0.5
            ),
            recommendations = listOf("Добавьте иллюстрацию"),
            modelName = "editorial-clf",
            modelVersion = "1.2.0",
            calculatedAt = "2026-12-13T18:00:00Z"
        )

        val domain = dto.toDomain()

        assertEquals(42L, domain.articleId)
        assertEquals(PredictionStatus.READY, domain.status)
        assertFalse(domain.isStale)
        assertEquals(0.82, domain.approvalProbability!!, 0.0001)
        assertEquals(0.18, domain.riskScore!!, 0.0001)
        assertEquals(true, domain.recommendedApproved)
        assertEquals(EngagementLevel.HIGH, domain.engagementLevel)
        assertEquals(76.5, domain.engagementScore!!, 0.0001)
        assertEquals(3, domain.engagementProbabilities.size)
        assertEquals(0.70, domain.engagementProbabilities[EngagementLevel.HIGH]!!, 0.0001)
        assertEquals(listOf("Добавьте иллюстрацию"), domain.recommendations)
        assertEquals("1.2.0", domain.modelVersion)
    }

    @Test
    fun `ArticlePredictionDto maps PENDING and STALE states safely`() {
        val pendingDto = ArticlePredictionDto(
            articleId = 7L,
            status = "PENDING",
            stale = true
        )
        val pending = pendingDto.toDomain()
        assertEquals(PredictionStatus.PENDING, pending.status)
        assertTrue(pending.isStale)
        assertNull(pending.approvalProbability)
        assertNull(pending.riskScore)
        assertNull(pending.engagementLevel)

        val staleDto = ArticlePredictionDto(
            articleId = 7L,
            status = "STALE",
            stale = true,
            approvalProbability = 0.55,
            predictedEngagementLevel = "MEDIUM",
            predictedEngagementScore = 48.0
        )
        val stale = staleDto.toDomain()
        assertEquals(PredictionStatus.STALE, stale.status)
        assertTrue(stale.isStale)
        assertEquals(0.45, stale.riskScore!!, 0.0001)
        assertEquals(EngagementLevel.MEDIUM, stale.engagementLevel)
    }

    @Test
    fun `EditorArticleDto maps to ModerationArticleItem with prediction when fields present`() {
        val dto = EditorArticleDto(
            id = 101L,
            title = "Архитектура микросервисов",
            content = "Текст статьи",
            authorAccountId = 5L,
            status = "PENDING_REVIEW",
            createdAt = "2026-12-13T10:00:00Z",
            updatedAt = "2026-12-13T11:00:00Z",
            coverObjectKey = "covers/101.png",
            approvalProbability = 0.35,
            riskScore = 0.65,
            predictedEngagementLevel = "LOW",
            predictedEngagementScore = 24.3,
            predictionStatus = "READY",
            stale = false,
            modelVersion = "1.0.0",
            calculatedAt = "2026-12-13T11:05:00Z"
        )

        val item = dto.toModerationItem()

        assertEquals(101L, item.article.remoteId)
        assertEquals("Архитектура микросервисов", item.article.title)
        assertEquals(ArticleStatus.PENDING_REVIEW, item.article.status)
        assertEquals("covers/101.png", item.article.coverObjectKey)

        val prediction = item.prediction
        assertNotNull(prediction)
        assertEquals(PredictionStatus.READY, prediction!!.status)
        assertEquals(0.35, prediction.approvalProbability!!, 0.0001)
        assertEquals(0.65, prediction.riskScore!!, 0.0001)
        assertEquals(EngagementLevel.LOW, prediction.engagementLevel)
        assertEquals(24.3, prediction.engagementScore!!, 0.0001)
    }

    @Test
    fun `EditorArticleDto maps null prediction when no prediction fields exist`() {
        val dto = EditorArticleDto(
            id = 102L,
            title = "Без прогноза",
            content = "Текст",
            authorAccountId = 8L,
            status = "PENDING_REVIEW",
            createdAt = "2026-12-13T10:00:00Z"
        )

        val item = dto.toModerationItem()

        assertEquals(102L, item.article.remoteId)
        assertNull(item.prediction)
    }
}
