package com.vladusecho.editorialapp.presentation.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vladusecho.editorialapp.core.ui.components.EditorialBrandLogo
import com.vladusecho.editorialapp.core.ui.components.EditorialPrimaryButton
import com.vladusecho.editorialapp.ui.theme.EditorialBlack
import com.vladusecho.editorialapp.ui.theme.EditorialBorder
import com.vladusecho.editorialapp.ui.theme.EditorialError
import com.vladusecho.editorialapp.ui.theme.EditorialErrorBorder
import com.vladusecho.editorialapp.ui.theme.EditorialErrorSurface
import com.vladusecho.editorialapp.ui.theme.EditorialSuccess
import com.vladusecho.editorialapp.ui.theme.EditorialSuccessSurface
import com.vladusecho.editorialapp.ui.theme.EditorialSurfaceVariant
import com.vladusecho.editorialapp.ui.theme.EditorialTextSecondary
import com.vladusecho.editorialapp.ui.theme.EditorialWhite

@Composable
fun ResetPasswordScreen(
    isChangeMode: Boolean,
    onBack: () -> Unit,
    onResetSuccess: () -> Unit,
    viewModel: ResetPasswordViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isResetSuccess) {
        if (state.isResetSuccess) onResetSuccess()
    }

    Scaffold(
        containerColor = EditorialWhite
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Назад",
                        tint = EditorialBlack
                    )
                }
                EditorialBrandLogo()
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = if (isChangeMode) "Смена пароля" else "Восстановление пароля",
                style = MaterialTheme.typography.headlineLarge,
                color = EditorialBlack
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (!state.isCodeSent) {
                    "Отправим код подтверждения на вашу электронную почту."
                } else {
                    "Введите код из письма и задайте новый пароль."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = EditorialTextSecondary
            )

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "Электронная почта",
                style = MaterialTheme.typography.labelMedium,
                color = EditorialBlack
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                enabled = !state.isEmailLocked && !state.isCodeSent,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("name@editorial.site", color = EditorialTextSecondary) },
                leadingIcon = {
                    Icon(Icons.Outlined.AlternateEmail, contentDescription = null, tint = EditorialTextSecondary)
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { if (!state.isCodeSent) viewModel.sendCode() }
                ),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EditorialBlack,
                    unfocusedBorderColor = EditorialBorder,
                    disabledContainerColor = EditorialSurfaceVariant,
                    disabledBorderColor = EditorialBorder,
                    disabledTextColor = EditorialTextSecondary
                )
            )

            if (state.isCodeSent) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Код из письма",
                    style = MaterialTheme.typography.labelMedium,
                    color = EditorialBlack
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = state.code,
                    onValueChange = viewModel::onCodeChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("До 6 символов", color = EditorialTextSecondary) },
                    leadingIcon = {
                        Icon(Icons.Outlined.Pin, contentDescription = null, tint = EditorialTextSecondary)
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EditorialBlack,
                        unfocusedBorderColor = EditorialBorder
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Новый пароль",
                    style = MaterialTheme.typography.labelMedium,
                    color = EditorialBlack
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = state.newPassword,
                    onValueChange = viewModel::onPasswordChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Минимум 6 символов", color = EditorialTextSecondary) },
                    leadingIcon = {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = EditorialTextSecondary)
                    },
                    trailingIcon = {
                        IconButton(onClick = viewModel::togglePasswordVisibility) {
                            Icon(
                                imageVector = if (state.isPasswordVisible) {
                                    Icons.Outlined.VisibilityOff
                                } else {
                                    Icons.Outlined.Visibility
                                },
                                contentDescription = "Показать пароль",
                                tint = EditorialTextSecondary
                            )
                        }
                    },
                    visualTransformation = if (state.isPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { viewModel.submitNewPassword() }),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EditorialBlack,
                        unfocusedBorderColor = EditorialBorder
                    )
                )
            }

            if (state.infoMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EditorialSuccessSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.infoMessage.orEmpty(),
                        color = EditorialSuccess,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EditorialErrorSurface,
                    border = BorderStroke(1.dp, EditorialErrorBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.errorMessage.orEmpty(),
                        color = EditorialError,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (state.isLoading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = EditorialBlack,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            } else {
                EditorialPrimaryButton(
                    text = if (!state.isCodeSent) "Отправить код" else "Сохранить новый пароль",
                    onClick = if (!state.isCodeSent) viewModel::sendCode else viewModel::submitNewPassword
                )
            }

            if (state.isCodeSent) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    val resendEnabled = !state.isResending && state.resendCooldownSeconds == 0
                    TextButton(
                        onClick = viewModel::resendCode,
                        enabled = resendEnabled
                    ) {
                        val resendText = when {
                            state.isResending -> "Отправка..."
                            state.resendCooldownSeconds > 0 -> "Повторная отправка через ${state.resendCooldownSeconds} с"
                            else -> "Отправить код повторно"
                        }
                        Text(
                            text = resendText,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (resendEnabled) EditorialBlack else EditorialTextSecondary
                        )
                    }
                }
            }
        }
    }
}
