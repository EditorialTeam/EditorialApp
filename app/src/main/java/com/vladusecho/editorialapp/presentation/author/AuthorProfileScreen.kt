package com.vladusecho.editorialapp.presentation.author

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vladusecho.editorialapp.core.common.ReadingMetrics
import com.vladusecho.editorialapp.core.ui.components.AuthorAvatar
import com.vladusecho.editorialapp.domain.model.Article
import com.vladusecho.editorialapp.ui.theme.EditorialBlack
import com.vladusecho.editorialapp.ui.theme.EditorialBorder
import com.vladusecho.editorialapp.ui.theme.EditorialTextSecondary
import com.vladusecho.editorialapp.ui.theme.EditorialWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthorProfileScreen(
    onBack: () -> Unit,
    onOpenArticle: (Long) -> Unit,
    canBookmark: Boolean = true,
    viewModel: AuthorProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = EditorialWhite,
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Назад",
                            tint = EditorialBlack
                        )
                    }
                    Text(
                        text = "Профиль автора",
                        style = MaterialTheme.typography.titleLarge,
                        color = EditorialBlack
                    )
                }
                HorizontalDivider(color = EditorialBorder)
            }
        }
    ) { padding ->
        if (state.isLoading && state.profile == null && state.articles.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = EditorialBlack)
            }
            return@Scaffold
        }

        if (state.errorMessage != null && state.profile == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.errorMessage.orEmpty(), color = EditorialTextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = viewModel::refresh) {
                        Text("Повторить", color = EditorialBlack)
                    }
                }
            }
            return@Scaffold
        }

        val profile = state.profile
        val displayName = profile?.displayName?.takeIf { it.isNotBlank() }
            ?: profile?.username
            ?: "Автор"

        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(EditorialWhite)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "author_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AuthorAvatar(
                                displayName = displayName,
                                avatarObjectKey = profile?.avatarObjectKey,
                                size = 64.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = EditorialBlack
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val usernamePart = profile?.username?.let { "@$it · " }.orEmpty()
                                Text(
                                    text = "$usernamePart${ReadingMetrics.formatPublicationsCount(state.articles.size)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EditorialTextSecondary
                                )
                            }
                        }

                        if (!profile?.profileDescription.isNullOrBlank()) {
                            Text(
                                text = profile?.profileDescription.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = EditorialBlack
                            )
                        }

                        HorizontalDivider(color = EditorialBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ПУБЛИКАЦИИ АВТОРА",
                                style = MaterialTheme.typography.labelSmall,
                                color = EditorialTextSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = ReadingMetrics.formatMaterialsCount(state.articles.size),
                                style = MaterialTheme.typography.labelSmall,
                                color = EditorialTextSecondary
                            )
                        }
                    }
                }

                if (state.articles.isEmpty()) {
                    item(key = "empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Опубликованных статей пока нет",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EditorialTextSecondary
                            )
                        }
                    }
                } else {
                    items(state.articles, key = { it.id }) { article ->
                        AuthorArticleItem(
                            article = article,
                            canBookmark = canBookmark,
                            onClick = { onOpenArticle(article.id) },
                            onToggleBookmark = { viewModel.toggleBookmark(article.id) }
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = EditorialBorder)
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthorArticleItem(
    article: Article,
    canBookmark: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val minutes = ReadingMetrics.readingMinutes(article.content)
    val shortDate = ReadingMetrics.formatShortDate(article.publishedAt ?: article.createdAt)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$shortDate · $minutes мин чтения",
                style = MaterialTheme.typography.labelSmall,
                color = EditorialTextSecondary
            )
            if (canBookmark) {
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (article.isBookmarked) {
                            Icons.Outlined.Bookmark
                        } else {
                            Icons.Outlined.BookmarkBorder
                        },
                        contentDescription = "Закладка",
                        tint = if (article.isBookmarked) EditorialBlack else EditorialTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = article.title,
            style = MaterialTheme.typography.titleLarge,
            color = EditorialBlack
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = ReadingMetrics.extractExcerpt(article.content),
            style = MaterialTheme.typography.bodyMedium,
            color = EditorialTextSecondary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}
