package com.vladusecho.editorialapp.presentation.moderation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vladusecho.editorialapp.core.common.ReadingMetrics
import com.vladusecho.editorialapp.core.ui.components.StatusBadge
import com.vladusecho.editorialapp.domain.model.ModerationSortBy
import com.vladusecho.editorialapp.domain.model.PredictionStatus
import com.vladusecho.editorialapp.ui.theme.EditorialBlack
import com.vladusecho.editorialapp.ui.theme.EditorialBorder
import com.vladusecho.editorialapp.ui.theme.EditorialTextSecondary
import com.vladusecho.editorialapp.ui.theme.EditorialWhite
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModerationQueueScreen(
    onBack: (() -> Unit)?,
    onOpenReview: (Long) -> Unit,
    viewModel: ModerationQueueViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EditorialWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Очередь проверки",
                style = MaterialTheme.typography.headlineMedium,
                color = EditorialBlack
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {  }) {

                }
            }
        }

        HorizontalDivider(color = EditorialBorder)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModerationSortBy.entries.forEach { sortOption ->
                FilterChip(
                    selected = state.selectedSort == sortOption,
                    onClick = { viewModel.selectSort(sortOption) },
                    label = { Text(sortOption.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EditorialBlack,
                        selectedLabelColor = EditorialWhite
                    )
                )
            }
        }
        HorizontalDivider(color = EditorialBorder)

        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
        ) {
            if (state.articles.isEmpty() && !state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = state.errorMessage ?: "Нет статей на проверке",
                        color = EditorialTextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(EditorialWhite),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.articles, key = { it.article.remoteId ?: it.article.localId }) { item ->
                        val article = item.article
                        val prediction = item.prediction
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { article.remoteId?.let(onOpenReview) },
                            shape = RoundedCornerShape(12.dp),
                            color = EditorialWhite,
                            border = BorderStroke(1.dp, EditorialBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(text = "НА ПРОВЕРКЕ")
                                    Text(
                                        text = ReadingMetrics.formatRelativeTime(article.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EditorialTextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = article.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = EditorialBlack
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = ReadingMetrics.extractExcerpt(article.content, 120),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EditorialTextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                if (prediction != null) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (prediction.approvalProbability != null) {
                                            val risk = prediction.riskScore ?: (1.0 - prediction.approvalProbability)
                                            val isHighRisk = risk >= 0.5
                                            val badgeLabel = if (isHighRisk) {
                                                "Риск ${(risk * 100).roundToInt()}%"
                                            } else {
                                                "Одобрение ${(prediction.approvalProbability * 100).roundToInt()}%"
                                            }
                                            StatusBadge(
                                                text = badgeLabel,
                                                isError = isHighRisk,
                                                isSuccess = !isHighRisk
                                            )
                                        }
                                        if (prediction.engagementLevel != null) {
                                            val scorePart = prediction.engagementScore?.let {
                                                String.format(Locale.US, " · %.1f", it)
                                            }.orEmpty()
                                            StatusBadge(
                                                text = "Вовлечённость: ${prediction.engagementLevel.label}$scorePart"
                                            )
                                        }
                                        if (prediction.status == PredictionStatus.PENDING && prediction.approvalProbability == null) {
                                            StatusBadge(text = "AI: расчёт...")
                                        } else if (prediction.status == PredictionStatus.STALE || prediction.isStale) {
                                            StatusBadge(text = "AI: устарел")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
