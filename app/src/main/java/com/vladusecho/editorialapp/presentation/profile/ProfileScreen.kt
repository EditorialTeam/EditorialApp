package com.vladusecho.editorialapp.presentation.profile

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vladusecho.editorialapp.core.common.ReadingMetrics
import com.vladusecho.editorialapp.core.datastore.UserRole
import com.vladusecho.editorialapp.core.ui.components.AuthorAvatar
import com.vladusecho.editorialapp.core.ui.components.StatusBadge
import com.vladusecho.editorialapp.domain.model.Article
import com.vladusecho.editorialapp.domain.model.ArticleStatus
import com.vladusecho.editorialapp.domain.model.MyArticle
import com.vladusecho.editorialapp.ui.theme.EditorialBlack
import com.vladusecho.editorialapp.ui.theme.EditorialBorder
import com.vladusecho.editorialapp.ui.theme.EditorialError
import com.vladusecho.editorialapp.ui.theme.EditorialErrorSurface
import com.vladusecho.editorialapp.ui.theme.EditorialSurface
import com.vladusecho.editorialapp.ui.theme.EditorialSurfaceVariant
import com.vladusecho.editorialapp.ui.theme.EditorialTextSecondary
import com.vladusecho.editorialapp.ui.theme.EditorialWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onOpenSettings: () -> Unit,
    onOpenAdminRoles: () -> Unit,
    onOpenArticle: (Long) -> Unit,
    onEditDraft: (String) -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    val headerName = state.displayName.ifBlank { state.username.ifBlank { "Пользователь" } }
    val roleLabel = when (state.role) {
        UserRole.USER -> "Читатель"
        UserRole.AUTHOR -> "Автор"
        UserRole.EDITOR -> "Редактор"
        UserRole.ADMIN -> "Админ"
    }

    val query = state.searchQuery.trim()
    val filteredBookmarks = if (query.isEmpty()) {
        state.bookmarkedArticles
    } else {
        state.bookmarkedArticles.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.content.contains(query, ignoreCase = true) ||
                (it.authorDisplayName?.contains(query, ignoreCase = true) == true)
        }
    }
    val filteredMyArticles = if (query.isEmpty()) {
        state.myArticles
    } else {
        state.myArticles.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.content.contains(query, ignoreCase = true)
        }
    }

    val activeTab = if (state.role.canWriteArticles) state.selectedTab else ProfileContentTab.BOOKMARKS
    val activeCount = if (activeTab == ProfileContentTab.BOOKMARKS) filteredBookmarks.size else filteredMyArticles.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EditorialWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Профиль",
                style = MaterialTheme.typography.headlineMedium,
                color = EditorialBlack
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(text = roleLabel)
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Настройки профиля",
                        tint = EditorialBlack
                    )
                }
            }
        }
        HorizontalDivider(color = EditorialBorder)

        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = viewModel::loadProfile,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "profile_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AuthorAvatar(
                                displayName = headerName,
                                avatarObjectKey = state.avatarObjectKey,
                                size = 64.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = headerName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = EditorialBlack
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val subtitle = if (state.role.canWriteArticles) {
                                    "@${state.username} · ${ReadingMetrics.formatPublicationsCount(state.publicationsCount)}"
                                } else {
                                    "@${state.username}"
                                }
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EditorialTextSecondary
                                )
                            }
                        }

                        if (state.role.isAdmin) {
                            OutlinedButton(
                                onClick = onOpenAdminRoles,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, EditorialBorder)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = EditorialBlack
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Управление пользователями",
                                    color = EditorialBlack,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        HorizontalDivider(color = EditorialBorder)

                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = viewModel::onSearchQueryChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = {
                                Text(
                                    text = if (activeTab == ProfileContentTab.BOOKMARKS) {
                                        "Поиск по закладкам и авторам..."
                                    } else {
                                        "Поиск по своим статьям..."
                                    },
                                    color = EditorialTextSecondary
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = EditorialTextSecondary
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EditorialBlack,
                                unfocusedBorderColor = EditorialBorder,
                                focusedContainerColor = EditorialSurface,
                                unfocusedContainerColor = EditorialSurface
                            )
                        )

                        if (state.role.canWriteArticles) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EditorialSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ProfileContentTab.entries.forEach { tab ->
                                        val selected = activeTab == tab
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { viewModel.selectTab(tab) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (selected) EditorialWhite else EditorialSurfaceVariant,
                                            shadowElevation = if (selected) 1.dp else 0.dp
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = tab.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                                    color = if (selected) EditorialBlack else EditorialTextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (activeTab == ProfileContentTab.BOOKMARKS) "ЗАКЛАДКИ" else "МОИ СТАТЬИ",
                                style = MaterialTheme.typography.labelSmall,
                                color = EditorialTextSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = ReadingMetrics.formatMaterialsCount(activeCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = EditorialTextSecondary
                            )
                        }
                    }
                }

                if (activeTab == ProfileContentTab.BOOKMARKS) {
                    if (filteredBookmarks.isEmpty()) {
                        item(key = "empty_bookmarks") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (query.isBlank()) "У вас пока нет сохранённых закладок" else "Ничего не найдено",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EditorialTextSecondary
                                )
                            }
                        }
                    } else {
                        items(filteredBookmarks, key = { "bm_${it.id}" }) { article ->
                            ProfileBookmarkCard(
                                article = article,
                                onClick = { onOpenArticle(article.id) },
                                onRemoveBookmark = { viewModel.toggleBookmark(article.id) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            if (state.role.isAdmin) {
                            OutlinedButton(
                                onClick = onOpenAdminRoles,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, EditorialBorder)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = EditorialBlack
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Управление пользователями",
                                    color = EditorialBlack,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        HorizontalDivider(color = EditorialBorder)
                        }
                    }
                } else {
                    if (filteredMyArticles.isEmpty()) {
                        item(key = "empty_my_articles") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (query.isBlank()) "У вас пока нет собственных статей" else "Ничего не найдено",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EditorialTextSecondary
                                )
                            }
                        }
                    } else {
                        items(filteredMyArticles, key = { "my_${it.localId}" }) { myArticle ->
                            ProfileMyArticleCard(
                                article = myArticle,
                                onClick = {
                                    if (myArticle.status == ArticleStatus.PUBLISHED && myArticle.remoteId != null) {
                                        onOpenArticle(myArticle.remoteId)
                                    } else if (myArticle.status == ArticleStatus.DRAFT || myArticle.status == ArticleStatus.REJECTED) {
                                        onEditDraft(myArticle.localId)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileBookmarkCard(
    article: Article,
    onClick: () -> Unit,
    onRemoveBookmark: () -> Unit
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
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                onClick = onRemoveBookmark,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Bookmark,
                    contentDescription = "Убрать из закладок",
                    tint = EditorialBlack,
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

@Composable
private fun ProfileMyArticleCard(
    article: MyArticle,
    onClick: () -> Unit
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
                Text(
                    text = ReadingMetrics.formatWordCount(words),
                    style = MaterialTheme.typography.labelSmall,
                    color = EditorialTextSecondary
                )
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
