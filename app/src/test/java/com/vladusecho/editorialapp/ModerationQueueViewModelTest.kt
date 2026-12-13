package com.vladusecho.editorialapp

import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.domain.model.ArticlePrediction
import com.vladusecho.editorialapp.domain.model.ArticleStatus
import com.vladusecho.editorialapp.domain.model.EngagementLevel
import com.vladusecho.editorialapp.domain.model.ModerationArticleItem
import com.vladusecho.editorialapp.domain.model.ModerationDecision
import com.vladusecho.editorialapp.domain.model.ModerationSortBy
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.domain.model.PagedData
import com.vladusecho.editorialapp.domain.model.PredictionStatus
import com.vladusecho.editorialapp.domain.repository.ModerationRepository
import com.vladusecho.editorialapp.domain.usecase.GetPendingModerationArticlesUseCase
import com.vladusecho.editorialapp.presentation.moderation.ModerationQueueViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ModerationQueueViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init loads queue with DEFAULT sort`() = runTest {
        val fakeRepo = FakeModerationRepository()
        val vm = ModerationQueueViewModel(GetPendingModerationArticlesUseCase(fakeRepo))

        advanceUntilIdle()

        assertEquals(listOf(ModerationSortBy.DEFAULT), fakeRepo.requestedSorts)
        assertEquals(ModerationSortBy.DEFAULT, vm.uiState.value.selectedSort)
        assertEquals(1, vm.uiState.value.articles.size)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `selectSort reloads with RISK and ENGAGEMENT and ignores duplicate selection`() = runTest {
        val fakeRepo = FakeModerationRepository()
        val vm = ModerationQueueViewModel(GetPendingModerationArticlesUseCase(fakeRepo))
        advanceUntilIdle()

        vm.selectSort(ModerationSortBy.RISK)
        advanceUntilIdle()

        assertEquals(ModerationSortBy.RISK, vm.uiState.value.selectedSort)
        assertEquals(listOf(ModerationSortBy.DEFAULT, ModerationSortBy.RISK), fakeRepo.requestedSorts)

        // Selecting the already active sort should be a no-op
        vm.selectSort(ModerationSortBy.RISK)
        advanceUntilIdle()
        assertEquals(listOf(ModerationSortBy.DEFAULT, ModerationSortBy.RISK), fakeRepo.requestedSorts)

        vm.selectSort(ModerationSortBy.ENGAGEMENT)
        advanceUntilIdle()

        assertEquals(ModerationSortBy.ENGAGEMENT, vm.uiState.value.selectedSort)
        assertEquals(
            listOf(ModerationSortBy.DEFAULT, ModerationSortBy.RISK, ModerationSortBy.ENGAGEMENT),
            fakeRepo.requestedSorts
        )
        assertEquals("ENGAGEMENT", vm.uiState.value.articles.first().article.title)
    }

    private class FakeModerationRepository : ModerationRepository {
        val requestedSorts = mutableListOf<ModerationSortBy>()

        override suspend fun getPendingArticles(
            page: Int,
            size: Int,
            sortBy: ModerationSortBy
        ): AppResult<PagedData<ModerationArticleItem>> {
            requestedSorts += sortBy
            val item = ModerationArticleItem(
                article = MyArticle(
                    localId = "remote_1",
                    remoteId = 1L,
                    title = sortBy.name,
                    content = "Content",
                    authorAccountId = 2L,
                    status = ArticleStatus.PENDING_REVIEW,
                    createdAt = "2026-12-13T10:00:00Z",
                    updatedAt = null,
                    publishedAt = null,
                    coverObjectKey = null,
                    localCoverUri = null,
                    rejectionReason = null
                ),
                prediction = ArticlePrediction(
                    articleId = 1L,
                    status = PredictionStatus.READY,
                    isStale = false,
                    approvalProbability = 0.4,
                    riskScore = 0.6,
                    recommendedApproved = false,
                    engagementLevel = EngagementLevel.MEDIUM,
                    engagementScore = 51.0
                )
            )
            return AppResult.Success(
                PagedData(
                    items = listOf(item),
                    page = 0,
                    totalPages = 1,
                    totalElements = 1L,
                    isLast = true
                )
            )
        }

        override suspend fun getArticleForReview(articleId: Long): AppResult<MyArticle> {
            error("Not needed in this test")
        }

        override suspend fun moderateArticle(
            articleId: Long,
            decision: ModerationDecision,
            rejectionReason: String?
        ): AppResult<Unit> {
            return AppResult.Success(Unit)
        }
    }
}
