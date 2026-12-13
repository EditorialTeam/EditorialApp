package com.vladusecho.editorialapp.presentation.moderation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.vladusecho.editorialapp.core.common.ReadingMetrics
import com.vladusecho.editorialapp.core.network.FileUrlHelper
import com.vladusecho.editorialapp.core.ui.components.AiPredictionCard
import com.vladusecho.editorialapp.core.ui.components.AuthorAvatar
import com.vladusecho.editorialapp.core.ui.components.MarkdownArticleView
import com.vladusecho.editorialapp.core.ui.components.StatusBadge
import com.vladusecho.editorialapp.ui.theme.EditorialBlack
import com.vladusecho.editorialapp.ui.theme.EditorialBorder
import com.vladusecho.editorialapp.ui.theme.EditorialError
import com.vladusecho.editorialapp.ui.theme.EditorialErrorSurface
import com.vladusecho.editorialapp.ui.theme.EditorialSurface
import com.vladusecho.editorialapp.ui.theme.EditorialSurfaceVariant
import com.vladusecho.editorialapp.ui.theme.EditorialTextSecondary
import com.vladusecho.editorialapp.ui.theme.EditorialWhite

@Composable
fun ModerationReviewScreen(
    articleId: Long,
    onBack: () -> Unit,
    onModerated: () -> Unit,
    viewModel: ModerationReviewViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(articleId) {
        viewModel.load(articleId)
    }

    LaunchedEffect(state.isCompleted) {
        if (state.isCompleted) onModerated()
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
                            text = "Проверка",
                            style = MaterialTheme.typography.titleLarge,
                            color = EditorialBlack
                        )
                    }
                    StatusBadge(text = "НА ПРОВЕРКЕ")
                }
                HorizontalDivider(color = EditorialBorder)
            }
        },
        bottomBar = {
            if (state.article != null) {
                Column {
                    HorizontalDivider(color = EditorialBorder)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EditorialWhite)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "РЕШЕНИЕ РЕДАКТОРА",
                            style = MaterialTheme.typography.labelSmall,
                            color = EditorialTextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Комментарий или причина возврата",
                            style = MaterialTheme.typography.labelMedium,
                            color = EditorialBlack
                        )
                        OutlinedTextField(
                            value = state.rejectionReason,
                            onValueChange = viewModel::onReasonChange,
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 4,
                            placeholder = {
                                Text(
                                    "Обязательно при возврате: укажите, что нужно доработать автору...",
                                    color = EditorialTextSecondary
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EditorialBlack,
                                unfocusedBorderColor = EditorialBorder
                            )
                        )
                        if (state.errorMessage != null) {
                            Text(
                                text = state.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = EditorialError
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = viewModel::rejectArticle,
                                enabled = !state.isSubmitting,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EditorialErrorSurface,
                                    contentColor = EditorialError
                                )
                            ) {
                                Text("Вернуть автору", fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = viewModel::approveArticle,
                                enabled = !state.isSubmitting,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EditorialBlack,
                                    contentColor = EditorialWhite
                                )
                            ) {
                                Text("Опубликовать", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (state.isLoading && state.article == null) {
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

        val article = state.article ?: return@Scaffold
        val words = ReadingMetrics.wordCount(article.content)
        val minutes = ReadingMetrics.readingMinutes(article.content)
        val coverUrl = FileUrlHelper.resolveFileUrl(article.coverObjectKey)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EditorialSurface,
                border = BorderStroke(1.dp, EditorialBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AuthorAvatar(
                                displayName = "Автор #${article.authorAccountId}",
                                avatarObjectKey = null,
                                size = 32.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Автор #${article.authorAccountId}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EditorialBlack
                                )
                                Text(
                                    text = ReadingMetrics.formatRelativeTime(article.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EditorialTextSecondary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = EditorialBorder)
                    Spacer(modifier = Modifier.height(8.dp))
                    val coverLabel = if (coverUrl != null) "1 обложка" else "без обложки"
                    Text(
                        text = "${ReadingMetrics.formatWordCount(words)} · $minutes мин чтения · $coverLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = EditorialTextSecondary
                    )
                }
            }

            AiPredictionCard(
                prediction = state.prediction,
                isLoading = state.isPredictionLoading,
                errorMessage = state.predictionError,
                onRefresh = viewModel::refreshPrediction,
                collapsible = true,
                initiallyExpanded = true
            )

            Text(
                text = article.title,
                style = MaterialTheme.typography.headlineLarge,
                color = EditorialBlack
            )

            if (coverUrl != null) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = article.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(EditorialSurfaceVariant)
                )
            }

            MarkdownArticleView(content = article.content)
        }
    }
}
