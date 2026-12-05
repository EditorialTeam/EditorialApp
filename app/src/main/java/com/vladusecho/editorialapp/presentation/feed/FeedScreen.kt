package com.vladusecho.editorialapp.presentation.feed

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.vladusecho.editorialapp.core.common.ReadingMetrics
import com.vladusecho.editorialapp.core.network.FileUrlHelper
import com.vladusecho.editorialapp.core.ui.components.AuthRequiredDialog
import com.vladusecho.editorialapp.core.ui.components.AuthorAvatar
import com.vladusecho.editorialapp.core.ui.components.EditorialBrandLogo
import com.vladusecho.editorialapp.domain.model.Article
import com.vladusecho.editorialapp.ui.theme.EditorialBlack
import com.vladusecho.editorialapp.ui.theme.EditorialBorder
import com.vladusecho.editorialapp.ui.theme.EditorialSurface
import com.vladusecho.editorialapp.ui.theme.EditorialSurfaceVariant
import com.vladusecho.editorialapp.ui.theme.EditorialTextSecondary
import com.vladusecho.editorialapp.ui.theme.EditorialWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    onOpenArticle: (Long) -> Unit,
    onOpenAuthor: (Long) -> Unit,
    onOpenNewDraft: () -> Unit,
    onRequireLogin: () -> Unit,
    viewModel: FeedViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var guestPromptMessage by remember { mutableStateOf<String?>(null) }

    if (guestPromptMessage != null) {
        AuthRequiredDialog(
            message = guestPromptMessage.orEmpty(),
            onDismiss = { guestPromptMessage = null },
            onConfirmLogin = {
                guestPromptMessage = null
                onRequireLogin()
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EditorialWhite)
    ) {
        // Top Header matching PDF Page 1
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditorialBrandLogo()
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = viewModel::toggleSearchVisibility) {
                    Icon(
                        imageVector = if (state.isSearchVisible) Icons.Outlined.Close else Icons.Outlined.Search,
                        contentDescription = "Поиск",
                        tint = EditorialBlack
                    )
                }
                if (state.canWriteArticles) {
                    IconButton(onClick = onOpenNewDraft) {
                        Icon(
                            imageVector = Icons.Outlined.EditNote,
                            contentDescription = "Написать статью",
                            tint = EditorialBlack
                        )
                    }
                }
                if (!state.isAuthenticated) {
                    Spacer(modifier = Modifier.width(4.dp))
                    OutlinedButton(
                        onClick = onRequireLogin,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, EditorialBorder),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Войти",
                            style = MaterialTheme.typography.labelMedium,
                            color = EditorialBlack
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = EditorialBorder)

        if (state.isSearchVisible) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EditorialSurface)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Поиск по заголовку, тексту или автору...", color = EditorialTextSecondary) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = EditorialTextSecondary) },
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EditorialBlack,
                        unfocusedBorderColor = EditorialBorder,
                        focusedContainerColor = EditorialWhite,
                        unfocusedContainerColor = EditorialWhite
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !state.bookmarksOnly,
                        onClick = { if (state.bookmarksOnly) viewModel.toggleBookmarksOnly() },
                        label = { Text("Все публикации") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EditorialBlack,
                            selectedLabelColor = EditorialWhite
                        )
                    )
                    FilterChip(
                        selected = state.bookmarksOnly,
                        onClick = {
                            if (!state.isAuthenticated) {
                                guestPromptMessage = "Войдите в аккаунт, чтобы пользоваться закладками."
                            } else if (!state.bookmarksOnly) {
                                viewModel.toggleBookmarksOnly()
                            }
                        },
                        label = { Text("Закладки") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EditorialBlack,
                            selectedLabelColor = EditorialWhite
                        )
                    )
                }
            }
            HorizontalDivider(color = EditorialBorder)
        }

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize()
        ) {
            if (state.articles.isEmpty() && !state.isRefreshing) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (state.bookmarksOnly) "Нет сохранённых закладок" else "Публикаций пока нет",
                            style = MaterialTheme.typography.titleMedium,
                            color = EditorialTextSecondary
                        )
                        if (state.errorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = state.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = EditorialTextSecondary
                            )
                            TextButton(onClick = viewModel::refresh) {
                                Text("Повторить", color = EditorialBlack)
                            }
                        }
                    }
                }
            } else {
                val featured = state.articles.firstOrNull()
                val rest = state.articles.drop(1)
                val listState = rememberLazyListState()
                var lastTopId by remember { mutableStateOf<Long?>(null) }

                LaunchedEffect(featured?.id) {
                    val topId = featured?.id
                    if (topId != null && topId != lastTopId) {
                        if (lastTopId == null || listState.firstVisibleItemIndex <= 1) {
                            listState.scrollToItem(0)
                        }
                        lastTopId = topId
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (featured != null) {
                        item(key = "featured_${featured.id}") {
                            FeaturedArticleCard(
                                article = featured,
                                onClick = { onOpenArticle(featured.id) },
                                onAuthorClick = { onOpenAuthor(featured.authorAccountId) },
                                onToggleBookmark = {
                                    if (state.isAuthenticated) {
                                        viewModel.toggleBookmark(featured.id)
                                    } else {
                                        guestPromptMessage = "Войдите в аккаунт, чтобы сохранять статьи в закладки."
                                    }
                                }
                            )
                        }
                    }

                    if (rest.isNotEmpty()) {
                        item(key = "section_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "СВЕЖИЕ ПУБЛИКАЦИИ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EditorialTextSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = ReadingMetrics.formatMaterialsCount(rest.size),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EditorialTextSecondary
                                )
                            }
                        }

                        items(rest, key = { it.id }) { article ->
                            CompactArticleCard(
                                article = article,
                                onClick = { onOpenArticle(article.id) },
                                onAuthorClick = { onOpenAuthor(article.authorAccountId) },
                                onToggleBookmark = {
                                    if (state.isAuthenticated) {
                                        viewModel.toggleBookmark(article.id)
                                    } else {
                                        guestPromptMessage = "Войдите в аккаунт, чтобы сохранять статьи в закладки."
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = EditorialBorder)
                        }
                    }

                    if (state.canLoadMore && !state.bookmarksOnly && state.searchQuery.isBlank()) {
                        item(key = "load_more") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (state.isLoadingMore) {
                                    CircularProgressIndicator(
                                        color = EditorialBlack,
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    TextButton(onClick = viewModel::loadNextPage) {
                                        Text("Загрузить ещё", color = EditorialBlack)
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

@Composable
private fun FeaturedArticleCard(
    article: Article,
    onClick: () -> Unit,
    onAuthorClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val coverUrl = FileUrlHelper.resolveFileUrl(article.coverObjectKey)
    val authorName = article.authorDisplayName?.takeIf { it.isNotBlank() } ?: "Автор #${article.authorAccountId}"
    val minutes = ReadingMetrics.readingMinutes(article.content)
    val shortDate = ReadingMetrics.formatShortDate(article.publishedAt ?: article.createdAt)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = EditorialWhite,
        border = BorderStroke(1.dp, EditorialBorder)
    ) {
        Column {
            if (coverUrl != null) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = article.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .background(EditorialSurfaceVariant)
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onAuthorClick)
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AuthorAvatar(
                            displayName = authorName,
                            avatarObjectKey = article.authorAvatarKey,
                            size = 24.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = authorName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = EditorialBlack
                        )
                    }
                    Text(
                        text = "$minutes мин · $shortDate",
                        style = MaterialTheme.typography.labelSmall,
                        color = EditorialTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = article.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = EditorialBlack
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = ReadingMetrics.extractExcerpt(article.content),
                    style = MaterialTheme.typography.bodyMedium,
                    color = EditorialTextSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = EditorialBorder)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                tint = EditorialTextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = article.reactionsCount.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = EditorialTextSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = null,
                                tint = EditorialTextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = article.commentsCount.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = EditorialTextSecondary
                            )
                        }
                    }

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
        }
    }
}

@Composable
private fun CompactArticleCard(
    article: Article,
    onClick: () -> Unit,
    onAuthorClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val authorName = article.authorDisplayName?.takeIf { it.isNotBlank() } ?: "Автор #${article.authorAccountId}"
    val minutes = ReadingMetrics.readingMinutes(article.content)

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
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onAuthorClick)
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AuthorAvatar(
                    displayName = authorName,
                    avatarObjectKey = article.authorAvatarKey,
                    size = 22.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$authorName · $minutes мин",
                    style = MaterialTheme.typography.bodyMedium,
                    color = EditorialTextSecondary
                )
            }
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

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    tint = EditorialTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = article.reactionsCount.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = EditorialTextSecondary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = null,
                    tint = EditorialTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = article.commentsCount.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = EditorialTextSecondary
                )
            }
        }
    }
}
