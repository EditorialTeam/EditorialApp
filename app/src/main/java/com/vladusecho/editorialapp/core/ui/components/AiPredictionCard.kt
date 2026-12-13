package com.vladusecho.editorialapp.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vladusecho.editorialapp.domain.model.ArticlePrediction
import com.vladusecho.editorialapp.domain.model.EngagementLevel
import com.vladusecho.editorialapp.domain.model.PredictionStatus
import com.vladusecho.editorialapp.ui.theme.EditorialBlack
import com.vladusecho.editorialapp.ui.theme.EditorialBorder
import com.vladusecho.editorialapp.ui.theme.EditorialError
import com.vladusecho.editorialapp.ui.theme.EditorialSuccess
import com.vladusecho.editorialapp.ui.theme.EditorialSurface
import com.vladusecho.editorialapp.ui.theme.EditorialSurfaceVariant
import com.vladusecho.editorialapp.ui.theme.EditorialTextSecondary
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AiPredictionCard(
    prediction: ArticlePrediction?,
    isLoading: Boolean,
    errorMessage: String? = null,
    onRefresh: (() -> Unit)? = null,
    collapsible: Boolean = false,
    initiallyExpanded: Boolean = true,
    modifier: Modifier = Modifier
) {
    var expanded by remember(initiallyExpanded) { mutableStateOf(initiallyExpanded) }

    val statusText = when {
        prediction == null && isLoading -> "РАСЧЁТ..."
        prediction == null -> "НЕДОСТУПЕН"
        prediction.status == PredictionStatus.READY && !prediction.isStale -> "ГОТОВ"
        prediction.status == PredictionStatus.STALE || prediction.isStale -> "УСТАРЕЛ"
        else -> "РАСЧЁТ..."
    }
    val isReady = prediction?.status == PredictionStatus.READY && !prediction.isStale
    val isStaleOrPending = prediction?.status == PredictionStatus.STALE || prediction?.isStale == true

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = EditorialSurface,
        border = BorderStroke(1.dp, EditorialBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = EditorialBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "AI-прогноз",
                        style = MaterialTheme.typography.titleMedium,
                        color = EditorialBlack
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusBadge(
                        text = statusText,
                        isSuccess = isReady,
                        isError = false
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onRefresh != null) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = EditorialBlack,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp)
                                    .size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Обновить прогноз",
                                    tint = EditorialBlack,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    if (collapsible) {
                        IconButton(
                            onClick = { expanded = !expanded },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = if (expanded) "Свернуть" else "Развернуть",
                                tint = EditorialTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))

                when {
                    prediction == null && isLoading -> {
                        Text(
                            text = "Рассчитываем вероятность одобрения и вовлечённость...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EditorialTextSecondary
                        )
                    }
                    prediction == null && errorMessage != null -> {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = EditorialTextSecondary
                        )
                    }
                    prediction != null -> {
                        if (prediction.approvalProbability != null) {
                            val approvalPct = (prediction.approvalProbability * 100.0).roundToInt().coerceIn(0, 100)
                            val isGood = (prediction.recommendedApproved == true) || approvalPct >= 50

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Шанс одобрения",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EditorialTextSecondary
                                )
                                Text(
                                    text = "$approvalPct% · ${if (isGood) "Рекомендуется" else "Высокий риск"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isGood) EditorialSuccess else EditorialError
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (approvalPct / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (isGood) EditorialBlack else EditorialError,
                                trackColor = EditorialSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        } else if (prediction.status == PredictionStatus.PENDING || isStaleOrPending) {
                            Text(
                                text = "Прогноз ещё рассчитывается на сервере. Показаны актуальные рекомендации.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EditorialTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (prediction.engagementLevel != null || prediction.engagementScore != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Вовлечённость",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EditorialTextSecondary
                                )
                                val levelLabel = prediction.engagementLevel?.label ?: "—"
                                val scorePart = prediction.engagementScore?.let {
                                    String.format(Locale.US, " · %.1f баллов", it)
                                }.orEmpty()
                                Text(
                                    text = "$levelLabel$scorePart",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = EditorialBlack
                                )
                            }

                            if (prediction.engagementProbabilities.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                val low = ((prediction.engagementProbabilities[EngagementLevel.LOW] ?: 0.0) * 100).roundToInt()
                                val med = ((prediction.engagementProbabilities[EngagementLevel.MEDIUM] ?: 0.0) * 100).roundToInt()
                                val high = ((prediction.engagementProbabilities[EngagementLevel.HIGH] ?: 0.0) * 100).roundToInt()
                                Text(
                                    text = "Распределение: Низкая $low% · Средняя $med% · Высокая $high%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EditorialTextSecondary
                                )
                            }
                        }

                        if (prediction.recommendations.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = EditorialBorder)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Lightbulb,
                                    contentDescription = null,
                                    tint = EditorialBlack,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Рекомендации",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = EditorialBlack
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                prediction.recommendations.forEach { rec ->
                                    Text(
                                        text = "• $rec",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = EditorialTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
