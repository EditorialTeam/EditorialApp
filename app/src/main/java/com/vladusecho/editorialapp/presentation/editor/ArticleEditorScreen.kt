package com.vladusecho.editorialapp.presentation.editor

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FormatBold
import androidx.compose.material.icons.outlined.FormatItalic
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.vladusecho.editorialapp.core.common.ReadingMetrics
import com.vladusecho.editorialapp.core.network.FileUrlHelper
import com.vladusecho.editorialapp.core.ui.components.AiPredictionCard
import com.vladusecho.editorialapp.core.ui.components.StatusBadge
import com.vladusecho.editorialapp.domain.model.ArticleStatus
import com.vladusecho.editorialapp.ui.theme.EditorialBlack
import com.vladusecho.editorialapp.ui.theme.EditorialBorder
import com.vladusecho.editorialapp.ui.theme.EditorialError
import com.vladusecho.editorialapp.ui.theme.EditorialErrorBorder
import com.vladusecho.editorialapp.ui.theme.EditorialErrorSurface
import com.vladusecho.editorialapp.ui.theme.EditorialSurface
import com.vladusecho.editorialapp.ui.theme.EditorialSurfaceVariant
import com.vladusecho.editorialapp.ui.theme.EditorialTextMuted
import com.vladusecho.editorialapp.ui.theme.EditorialTextSecondary
import com.vladusecho.editorialapp.ui.theme.EditorialWhite

@Composable
fun ArticleEditorScreen(
    onBack: () -> Unit,
    onSubmitted: () -> Unit,
    viewModel: ArticleEditorViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.onCoverSelected(uri)
    }

    LaunchedEffect(state.isSubmitted) {
        if (state.isSubmitted) onSubmitted()
    }

    val isRejected = state.status == ArticleStatus.REJECTED
    val badgeText = if (isRejected) "ВОЗВРАТ" else "ЧЕРНОВИК"
    val submitLabel = if (isRejected) "Отправить" else "На проверку"
    val coverModel: Any? = state.localCoverUri ?: FileUrlHelper.resolveFileUrl(state.coverObjectKey)
    val words = ReadingMetrics.wordCount(state.content)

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
                        StatusBadge(text = badgeText, isError = isRejected)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = viewModel::saveRemote,
                            enabled = !state.isSaving
                        ) {
                            Text("Сохранить", color = EditorialBlack)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Button(
                            onClick = viewModel::submitForReview,
                            enabled = !state.isSaving,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EditorialBlack,
                                contentColor = EditorialWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(submitLabel, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                HorizontalDivider(color = EditorialBorder)
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = EditorialBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EditorialWhite)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.statusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = EditorialTextSecondary
                    )
                    Text(
                        text = ReadingMetrics.formatWordCount(words),
                        style = MaterialTheme.typography.labelSmall,
                        color = EditorialTextSecondary
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isRejected && !state.rejectionReason.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EditorialErrorSurface,
                    border = BorderStroke(1.dp, EditorialErrorBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = EditorialError,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Причина возврата",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = EditorialError
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = state.rejectionReason.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = EditorialError
                        )
                    }
                }
            }

            if (coverModel != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsyncImage(
                        model = coverModel,
                        contentDescription = "Обложка статьи",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(EditorialSurfaceVariant)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.coverObjectKey?.substringAfterLast('/') ?: "Выбранная обложка",
                            style = MaterialTheme.typography.labelSmall,
                            color = EditorialTextSecondary
                        )
                        OutlinedButton(
                            onClick = {
                                coverPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !state.isUploadingCover,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, EditorialBorder),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (state.isUploadingCover) "Загрузка..." else "Заменить обложку",
                                style = MaterialTheme.typography.labelMedium,
                                color = EditorialBlack
                            )
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clickable(enabled = !state.isUploadingCover) {
                            coverPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = EditorialSurface,
                    border = BorderStroke(1.dp, EditorialBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (state.isUploadingCover) {
                            CircularProgressIndicator(color = EditorialBlack, modifier = Modifier.size(28.dp))
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = EditorialTextSecondary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Добавить обложку статьи",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EditorialBlack
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "JPG, PNG или WebP · до 10 МБ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EditorialTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            if (state.remoteId != null) {
                AiPredictionCard(
                    prediction = state.prediction,
                    isLoading = state.isPredictionLoading,
                    errorMessage = state.predictionError,
                    onRefresh = viewModel::refreshPrediction,
                    collapsible = true,
                    initiallyExpanded = false
                )
            }

            if (state.errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EditorialErrorSurface,
                    border = BorderStroke(1.dp, EditorialErrorBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = EditorialError,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            BasicTextField(
                value = state.title,
                onValueChange = viewModel::onTitleChange,
                textStyle = MaterialTheme.typography.headlineMedium.copy(color = EditorialBlack),
                cursorBrush = SolidColor(EditorialBlack),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { innerTextField ->
                    if (state.title.isEmpty()) {
                        Text(
                            text = "Заголовок статьи",
                            style = MaterialTheme.typography.headlineMedium,
                            color = EditorialTextMuted
                        )
                    }
                    innerTextField()
                }
            )

            HorizontalDivider(color = EditorialBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (state.title.isBlank()) "Обязательное поле" else "Заголовок заполнен",
                    style = MaterialTheme.typography.labelSmall,
                    color = EditorialTextSecondary
                )
                Text(
                    text = "${state.title.length} / 200",
                    style = MaterialTheme.typography.labelSmall,
                    color = EditorialTextSecondary
                )
            }

            HorizontalDivider(color = EditorialBorder)

            // Formatting toolbar matching PDF Page 4 / Page 9
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.insertMarkdownSnippet("**жирный текст**") }) {
                    Icon(Icons.Outlined.FormatBold, contentDescription = "Жирный", tint = EditorialBlack)
                }
                IconButton(onClick = { viewModel.insertMarkdownSnippet("*курсив*") }) {
                    Icon(Icons.Outlined.FormatItalic, contentDescription = "Курсив", tint = EditorialBlack)
                }
                IconButton(onClick = { viewModel.insertMarkdownSnippet("## Подзаголовок") }) {
                    Icon(Icons.Outlined.Title, contentDescription = "Заголовок", tint = EditorialBlack)
                }
                IconButton(onClick = { viewModel.insertMarkdownSnippet("> Выносная цитата") }) {
                    Icon(Icons.Outlined.FormatQuote, contentDescription = "Цитата", tint = EditorialBlack)
                }
                IconButton(onClick = { viewModel.insertMarkdownSnippet("```\n// код\n```") }) {
                    Icon(Icons.Outlined.Code, contentDescription = "Блок кода", tint = EditorialBlack)
                }
            }

            HorizontalDivider(color = EditorialBorder)

            BasicTextField(
                value = state.content,
                onValueChange = viewModel::onContentChange,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = EditorialBlack),
                cursorBrush = SolidColor(EditorialBlack),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                decorationBox = { innerTextField ->
                    if (state.content.isEmpty()) {
                        Text(
                            text = "Начните писать материал. Используйте выносные цитаты, подзаголовки и примеры кода для ясности изложения...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = EditorialTextMuted
                        )
                    }
                    innerTextField()
                }
            )
        }
    }
}
