package com.vladusecho.editorialapp.presentation.reader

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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.vladusecho.editorialapp.core.common.ReadingMetrics
import com.vladusecho.editorialapp.core.datastore.UserRole
import com.vladusecho.editorialapp.core.network.FileUrlHelper
import com.vladusecho.editorialapp.core.ui.components.AuthRequiredDialog
import com.vladusecho.editorialapp.core.ui.components.AuthorAvatar
import com.vladusecho.editorialapp.core.ui.components.MarkdownArticleView
import com.vladusecho.editorialapp.core.ui.components.StatusBadge
import com.vladusecho.editorialapp.domain.model.Comment
import com.vladusecho.editorialapp.domain.model.ReactionType
import com.vladusecho.editorialapp.ui.theme.EditorialBlack
import com.vladusecho.editorialapp.ui.theme.EditorialBorder
import com.vladusecho.editorialapp.ui.theme.EditorialSurface
import com.vladusecho.editorialapp.ui.theme.EditorialSurfaceVariant
import com.vladusecho.editorialapp.ui.theme.EditorialTextSecondary
import com.vladusecho.editorialapp.ui.theme.EditorialWhite

@Composable
fun ArticleDetailScreen(
    onBack: () -> Unit,
    onOpenAuthor: (Long) -> Unit,
    onRequireLogin: () -> Unit,
    viewModel: ArticleDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val article = state.article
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

    Scaffold(
        containerColor = EditorialWhite,
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Назад",
                                tint = EditorialBlack
                            )
                        }
                        Text(
                            text = "Чтение",
                            style = MaterialTheme.typography.titleLarge,
                            color = EditorialBlack
                        )
                    }
                    if (article != null) {
                        IconButton(
                            onClick = {
                                if (state.isAuthenticated) {
                                    viewModel.toggleBookmark()
                                } else {
                                    guestPromptMessage = "Войдите в аккаунт, чтобы сохранять статьи в закладки."
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (article.isBookmarked) {
                                    Icons.Outlined.Bookmark
                                } else {
                                    Icons.Outlined.BookmarkBorder
                                },
                                contentDescription = "Закладка",
                                tint = EditorialBlack
                            )
                        }
                    }
                }
                HorizontalDivider(color = EditorialBorder)
            }
        }
    ) { padding ->
        if (state.isLoading && article == null) {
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

        if (article == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = state.errorMessage ?: "Статья не найдена",
                        color = EditorialTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = viewModel::loadAll) {
                        Text("Повторить", color = EditorialBlack)
                    }
                }
            }
            return@Scaffold
        }

        val authorName = article.authorDisplayName?.takeIf { it.isNotBlank() } ?: "Автор #${article.authorAccountId}"
        val words = ReadingMetrics.wordCount(article.content)
        val minutes = ReadingMetrics.readingMinutes(article.content)
        val dateStr = ReadingMetrics.formatShortDate(article.publishedAt ?: article.createdAt)
        val totalReactions = state.reactions.values.sum().toInt()
        val coverUrl = FileUrlHelper.resolveFileUrl(article.coverObjectKey)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header") {
                Column {
                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = EditorialBlack
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenAuthor(article.authorAccountId) }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AuthorAvatar(
                                displayName = authorName,
                                avatarObjectKey = article.authorAvatarKey,
                                size = 36.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = authorName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EditorialBlack
                                )
                                Text(
                                    text = "$dateStr · $minutes мин чтения",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EditorialTextSecondary
                                )
                            }
                        }
                        StatusBadge(text = ReadingMetrics.formatWordCount(words))
                    }
                }
            }

            if (coverUrl != null) {
                item(key = "cover") {
                    AsyncImage(
                        model = coverUrl,
                        contentDescription = article.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(EditorialSurfaceVariant)
                    )
                }
            }

            item(key = "content") {
                MarkdownArticleView(content = article.content)
            }

            item(key = "reactions") {
                Column {
                    HorizontalDivider(color = EditorialBorder)
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "РЕАКЦИИ ЧИТАТЕЛЕЙ",
                            style = MaterialTheme.typography.labelSmall,
                            color = EditorialTextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = ReadingMetrics.formatReactionsCount(totalReactions),
                            style = MaterialTheme.typography.labelSmall,
                            color = EditorialTextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReactionType.entries.chunked(5).forEach { rowReactions ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowReactions.forEach { reaction ->
                                    val count = state.reactions[reaction] ?: 0L
                                    val isSelected = state.selectedReaction == reaction
                                    Surface(
                                        modifier = Modifier.clickable {
                                            if (state.isAuthenticated) {
                                                viewModel.onReactionClick(reaction)
                                            } else {
                                                guestPromptMessage = "Войдите в аккаунт, чтобы оценивать статьи реакциями."
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) EditorialSurfaceVariant else EditorialWhite,
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) EditorialBlack else EditorialBorder
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = reaction.emoji, fontSize = 14.sp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = count.toString(),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = EditorialBlack
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "comments_header") {
                Column {
                    HorizontalDivider(color = EditorialBorder)
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Комментарии",
                            style = MaterialTheme.typography.titleLarge,
                            color = EditorialBlack
                        )
                        Text(
                            text = state.totalCommentsCount.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = EditorialTextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    if (!state.isAuthenticated) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EditorialSurface,
                            border = BorderStroke(1.dp, EditorialBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Войдите, чтобы оставлять комментарии",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EditorialTextSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Button(
                                    onClick = onRequireLogin,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EditorialBlack,
                                        contentColor = EditorialWhite
                                    )
                                ) {
                                    Text("Войти")
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EditorialSurface,
                            border = BorderStroke(1.dp, EditorialBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (state.replyingTo != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Ответ для ${state.replyingTo?.authorDisplayName ?: "пользователя"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EditorialTextSecondary
                                    )
                                    IconButton(
                                        onClick = viewModel::cancelReply,
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Отменить ответ",
                                            tint = EditorialTextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "Добавить комментарий",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EditorialTextSecondary,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }

                            OutlinedTextField(
                                value = state.commentInput,
                                onValueChange = viewModel::onCommentInputChange,
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                maxLines = 5,
                                placeholder = {
                                    Text("Поделитесь мнением или вопросом...", color = EditorialTextSecondary)
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EditorialBlack,
                                    unfocusedBorderColor = EditorialBorder,
                                    focusedContainerColor = EditorialWhite,
                                    unfocusedContainerColor = EditorialWhite
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = viewModel::sendComment,
                                    enabled = state.commentInput.isNotBlank() && !state.isSendingComment,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EditorialBlack,
                                        contentColor = EditorialWhite
                                    )
                                ) {
                                    Text(if (state.isSendingComment) "Отправка..." else "Отправить")
                                }
                            }
                        }
                        }
                    }
                }
            }

            items(state.rootComments, key = { it.id }) { comment ->
                val canDeleteRoot = canDeleteComment(
                    comment = comment,
                    articleAuthorId = article.authorAccountId,
                    currentUserId = state.currentAccountId,
                    role = state.currentRole
                )
                val replies = state.repliesByCommentId[comment.id].orEmpty()
                val isExpanded = comment.id in state.expandedRepliesIds

                Column(modifier = Modifier.fillMaxWidth()) {
                    CommentRow(
                        comment = comment,
                        isArticleAuthor = comment.authorAccountId == article.authorAccountId,
                        canDelete = canDeleteRoot,
                        onReply = {
                            if (state.isAuthenticated) {
                                viewModel.startReply(comment)
                            } else {
                                guestPromptMessage = "Войдите в аккаунт, чтобы отвечать на комментарии."
                            }
                        },
                        onDelete = { viewModel.deleteComment(comment) },
                        onToggleReplies = { viewModel.toggleReplies(comment.id) },
                        isRepliesExpanded = isExpanded
                    )

                    if (isExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 24.dp, top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (replies.isEmpty()) {
                                Text(
                                    text = "Ответов пока нет",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EditorialTextSecondary
                                )
                            } else {
                                replies.forEach { reply ->
                                    CommentRow(
                                        comment = reply,
                                        isArticleAuthor = reply.authorAccountId == article.authorAccountId,
                                        canDelete = canDeleteComment(
                                            comment = reply,
                                            articleAuthorId = article.authorAccountId,
                                            currentUserId = state.currentAccountId,
                                            role = state.currentRole
                                        ),
                                        onReply = {
                            if (state.isAuthenticated) {
                                viewModel.startReply(comment)
                            } else {
                                guestPromptMessage = "Войдите в аккаунт, чтобы отвечать на комментарии."
                            }
                        },
                                        onDelete = { viewModel.deleteComment(reply) },
                                        onToggleReplies = null,
                                        isRepliesExpanded = false
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = EditorialBorder)
                }
            }
        }
    }
}

@Composable
private fun CommentRow(
    comment: Comment,
    isArticleAuthor: Boolean,
    canDelete: Boolean,
    onReply: () -> Unit,
    onDelete: () -> Unit,
    onToggleReplies: (() -> Unit)?,
    isRepliesExpanded: Boolean
) {
    val name = comment.authorDisplayName?.takeIf { it.isNotBlank() } ?: "Читатель #${comment.authorAccountId}"

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AuthorAvatar(displayName = name, avatarObjectKey = null, size = 24.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 14.sp,
                    color = EditorialBlack
                )
                if (isArticleAuthor) {
                    Spacer(modifier = Modifier.width(6.dp))
                    StatusBadge(text = "Автор")
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = ReadingMetrics.formatRelativeTime(comment.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = EditorialTextSecondary
                )
                if (canDelete && !comment.deleted) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Удалить",
                            tint = EditorialTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (comment.deleted) "Комментарий удалён" else comment.content,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontStyle = if (comment.deleted) FontStyle.Italic else FontStyle.Normal
            ),
            color = if (comment.deleted) EditorialTextSecondary else EditorialBlack
        )

        if (!comment.deleted) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onReply,
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Ответить",
                        style = MaterialTheme.typography.labelMedium,
                        color = EditorialTextSecondary
                    )
                }
                if (onToggleReplies != null) {
                    TextButton(
                        onClick = onToggleReplies,
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isRepliesExpanded) "Скрыть ответы" else "Ответы",
                            style = MaterialTheme.typography.labelMedium,
                            color = EditorialBlack
                        )
                    }
                }
            }
        }
    }
}

private fun canDeleteComment(
    comment: Comment,
    articleAuthorId: Long,
    currentUserId: Long,
    role: UserRole
): Boolean {
    if (comment.deleted) return false
    return when (role) {
        UserRole.ADMIN -> true
        UserRole.AUTHOR -> articleAuthorId == currentUserId || comment.authorAccountId == currentUserId
        UserRole.EDITOR, UserRole.USER -> comment.authorAccountId == currentUserId
    }
}
