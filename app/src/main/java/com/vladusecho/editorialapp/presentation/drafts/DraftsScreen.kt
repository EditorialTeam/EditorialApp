package com.vladusecho.editorialapp.presentation.drafts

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.vladusecho.editorialapp.domain.model.ArticleStatus
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.ui.theme.EditorialBlack
import com.vladusecho.editorialapp.ui.theme.EditorialBorder
import com.vladusecho.editorialapp.ui.theme.EditorialError
import com.vladusecho.editorialapp.ui.theme.EditorialErrorSurface
import com.vladusecho.editorialapp.ui.theme.EditorialTextSecondary
import com.vladusecho.editorialapp.ui.theme.EditorialWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DraftsScreen(
    onCreateNew: () -> Unit,
    onEditArticle: (String) -> Unit,
    onOpenPublishedArticle: (Long) -> Unit,
    viewModel: DraftsViewModel = hiltViewModel()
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Черновики",
                style = MaterialTheme.typography.headlineMedium,
                color = EditorialBlack
            )
            Button(
                onClick = onCreateNew,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EditorialBlack,
                    contentColor = EditorialWhite
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Создать")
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
            DraftFilter.entries.forEach { filter ->
                FilterChip(
                    selected = state.selectedFilter == filter,
                    onClick = { viewModel.selectFilter(filter) },
                    label = { Text(filter.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EditorialBlack,
                        selectedLabelColor = EditorialWhite
                    )
                )
            }
        }
        HorizontalDivider(color = EditorialBorder)

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize()
        ) {
            if (state.items.isEmpty() && !state.isRefreshing) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Материалов в этой категории пока нет",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EditorialTextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.items, key = { it.localId }) { article ->
                        MyArticleCard(
                            article = article,
                            onClick = {
                                if (article.status == ArticleStatus.PUBLISHED && article.remoteId != null) {
                                    onOpenPublishedArticle(article.remoteId)
                                } else if (article.status == ArticleStatus.DRAFT || article.status == ArticleStatus.REJECTED) {
                                    onEditArticle(article.localId)
                                }
                            },
                            onDelete = { viewModel.deleteArticle(article) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MyArticleCard(
    article: MyArticle,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val badgeText = when (article.status) {
        ArticleStatus.DRAFT -> "ЧЕРНОВИК"
        ArticleStatus.PENDING_REVIEW -> "НА ПРОВЕРКЕ"
        ArticleStatus.PUBLISHED -> "ОПУБЛИКОВАНА"
        ArticleStatus.REJECTED -> "ВОЗВРАТ"
        ArticleStatus.ARCHIVED -> "АРХИВ"
    }
    val words = ReadingMetrics.wordCount(article.content)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                StatusBadge(
                    text = badgeText,
                    isError = article.status == ArticleStatus.REJECTED,
                    isSuccess = article.status == ArticleStatus.PUBLISHED
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = ReadingMetrics.formatWordCount(words),
                        style = MaterialTheme.typography.labelSmall,
                        color = EditorialTextSecondary
                    )
                    if (article.status != ArticleStatus.PENDING_REVIEW) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Удалить",
                                tint = EditorialTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = article.title.ifBlank { "Без заголовка" },
                style = MaterialTheme.typography.titleLarge,
                color = EditorialBlack,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (article.content.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = ReadingMetrics.extractExcerpt(article.content, 110),
                    style = MaterialTheme.typography.bodyMedium,
                    color = EditorialTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (article.status == ArticleStatus.REJECTED && !article.rejectionReason.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EditorialErrorSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Причина возврата: ${article.rejectionReason}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EditorialError,
                        modifier = Modifier.padding(8.dp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
