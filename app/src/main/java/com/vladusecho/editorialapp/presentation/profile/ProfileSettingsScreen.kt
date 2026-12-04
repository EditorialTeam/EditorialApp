package com.vladusecho.editorialapp.presentation.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vladusecho.editorialapp.core.common.ReadingMetrics
import com.vladusecho.editorialapp.core.ui.components.AuthorAvatar
import com.vladusecho.editorialapp.core.ui.components.StatusBadge
import com.vladusecho.editorialapp.core.ui.components.UnsupportedFeatureDialog
import com.vladusecho.editorialapp.ui.theme.EditorialBlack
import com.vladusecho.editorialapp.ui.theme.EditorialBorder
import com.vladusecho.editorialapp.ui.theme.EditorialError
import com.vladusecho.editorialapp.ui.theme.EditorialErrorSurface
import com.vladusecho.editorialapp.ui.theme.EditorialSuccess
import com.vladusecho.editorialapp.ui.theme.EditorialSuccessSurface
import com.vladusecho.editorialapp.ui.theme.EditorialSurfaceVariant
import com.vladusecho.editorialapp.ui.theme.EditorialTextSecondary
import com.vladusecho.editorialapp.ui.theme.EditorialWhite

@Composable
fun ProfileSettingsScreen(
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    onOpenModeration: () -> Unit,
    onOpenAdminRoles: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showChangePasswordDialog by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.onAvatarSelected(uri)
    }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    LaunchedEffect(state.isLoggedOut) {
        if (state.isLoggedOut) onLoggedOut()
    }

    if (showChangePasswordDialog) {
        UnsupportedFeatureDialog(
            title = "Смена пароля",
            message = "Изменение пароля через мобильное приложение пока не поддерживается сервером. Обратитесь к администратору для смены учётных данных.",
            onDismiss = { showChangePasswordDialog = false }
        )
    }

    val headerName = state.displayName.ifBlank { state.username.ifBlank { "Пользователь" } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EditorialWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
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
                    text = "Настройки профиля",
                    style = MaterialTheme.typography.titleLarge,
                    color = EditorialBlack
                )
            }
            StatusBadge(text = state.role.name)
        }
        HorizontalDivider(color = EditorialBorder)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AuthorAvatar(
                    displayName = headerName,
                    avatarObjectKey = state.avatarObjectKey,
                    size = 72.dp
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headerName,
                        style = MaterialTheme.typography.titleLarge,
                        color = EditorialBlack
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "@${state.username} · ${ReadingMetrics.formatPublicationsCount(state.publicationsCount)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EditorialTextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !state.isUploadingAvatar,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, EditorialBorder),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (state.isUploadingAvatar) "Загрузка..." else "Обновить фото",
                            style = MaterialTheme.typography.labelMedium,
                            color = EditorialBlack
                        )
                    }
                }
            }

            if (state.message != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EditorialSuccessSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.message.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = EditorialSuccess,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (state.errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EditorialErrorSurface,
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

            if (state.role.canModerate || state.role.isAdmin) {
                HorizontalDivider(color = EditorialBorder)
                Text(
                    text = "ИНСТРУМЕНТЫ РЕДАКЦИИ",
                    style = MaterialTheme.typography.labelSmall,
                    color = EditorialTextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.role.canModerate) {
                        OutlinedButton(
                            onClick = onOpenModeration,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EditorialBorder)
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.FactCheck, contentDescription = null, tint = EditorialBlack)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Очередь модерации", color = EditorialBlack)
                        }
                    }
                    if (state.role.isAdmin) {
                        OutlinedButton(
                            onClick = onOpenAdminRoles,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EditorialBorder)
                        ) {
                            Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, tint = EditorialBlack)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Роли и доступ", color = EditorialBlack)
                        }
                    }
                }
            }

            HorizontalDivider(color = EditorialBorder)

            Text(
                text = "ПУБЛИЧНАЯ ИНФОРМАЦИЯ",
                style = MaterialTheme.typography.labelSmall,
                color = EditorialTextSecondary,
                fontWeight = FontWeight.SemiBold
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Отображаемое имя",
                    style = MaterialTheme.typography.labelMedium,
                    color = EditorialBlack
                )
                OutlinedTextField(
                    value = state.displayName,
                    onValueChange = viewModel::onDisplayNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Иван Иванов", color = EditorialTextSecondary) },
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EditorialBlack,
                        unfocusedBorderColor = EditorialBorder
                    )
                )

                Text(
                    text = "Имя пользователя",
                    style = MaterialTheme.typography.labelMedium,
                    color = EditorialBlack
                )
                OutlinedTextField(
                    value = state.username,
                    onValueChange = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledContainerColor = EditorialSurfaceVariant,
                        disabledBorderColor = EditorialBorder,
                        disabledTextColor = EditorialTextSecondary
                    )
                )

                Text(
                    text = "О себе",
                    style = MaterialTheme.typography.labelMedium,
                    color = EditorialBlack
                )
                OutlinedTextField(
                    value = state.bio,
                    onValueChange = viewModel::onBioChange,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    placeholder = { Text("Расскажите о себе и темах ваших статей...", color = EditorialTextSecondary) },
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EditorialBlack,
                        unfocusedBorderColor = EditorialBorder
                    )
                )

                Text(
                    text = "Отображается на странице автора и под статьями.",
                    style = MaterialTheme.typography.labelSmall,
                    color = EditorialTextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = viewModel::saveProfile,
                        enabled = !state.isSaving,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EditorialBlack,
                            contentColor = EditorialWhite
                        )
                    ) {
                        Text(if (state.isSaving) "Сохранение..." else "Сохранить профиль")
                    }
                }
            }

            HorizontalDivider(color = EditorialBorder)

            Text(
                text = "УЧЁТНАЯ ЗАПИСЬ И БЕЗОПАСНОСТЬ",
                style = MaterialTheme.typography.labelSmall,
                color = EditorialTextSecondary,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Электронная почта",
                style = MaterialTheme.typography.labelMedium,
                color = EditorialBlack
            )
            OutlinedTextField(
                value = state.email.ifBlank { "Не указана" },
                onValueChange = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Outlined.Email, contentDescription = null, tint = EditorialTextSecondary)
                },
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledContainerColor = EditorialWhite,
                    disabledBorderColor = EditorialBorder,
                    disabledTextColor = EditorialBlack
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Пароль и вход",
                        style = MaterialTheme.typography.titleMedium,
                        color = EditorialBlack
                    )
                    Text(
                        text = "Управление паролем учётной записи",
                        style = MaterialTheme.typography.labelSmall,
                        color = EditorialTextSecondary
                    )
                }
                OutlinedButton(
                    onClick = { showChangePasswordDialog = true },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, EditorialBorder)
                ) {
                    Text("Изменить", color = EditorialBlack)
                }
            }

            HorizontalDivider(color = EditorialBorder)

            OutlinedButton(
                onClick = viewModel::logout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, EditorialBorder)
            ) {
                Text(
                    text = "Выйти из аккаунта",
                    style = MaterialTheme.typography.titleMedium,
                    color = EditorialBlack
                )
            }
        }
    }
}
