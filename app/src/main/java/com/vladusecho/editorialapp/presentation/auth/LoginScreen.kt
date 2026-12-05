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
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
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
import com.vladusecho.editorialapp.ui.theme.EditorialTextSecondary
import com.vladusecho.editorialapp.ui.theme.EditorialWhite

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onNavigateToVerify: (email: String, password: String) -> Unit,
    onNavigateToForgotPassword: (email: String) -> Unit,
    onContinueAsGuest: () -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) onLoginSuccess()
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
            EditorialBrandLogo()

            Spacer(modifier = Modifier.height(64.dp))

            Text(
                text = "Вход в Editorial",
                style = MaterialTheme.typography.headlineLarge,
                color = EditorialBlack
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Войдите, чтобы продолжить чтение, управлять черновиками или проверять материалы.",
                style = MaterialTheme.typography.bodyMedium,
                color = EditorialTextSecondary
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Электронная почта",
                style = MaterialTheme.typography.labelMedium,
                color = EditorialBlack
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("elena.morozova@editorial.site", color = EditorialTextSecondary) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.AlternateEmail,
                        contentDescription = null,
                        tint = EditorialTextSecondary
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EditorialBlack,
                    unfocusedBorderColor = EditorialBorder,
                    focusedContainerColor = EditorialWhite,
                    unfocusedContainerColor = EditorialWhite
                )
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Пароль",
                    style = MaterialTheme.typography.labelMedium,
                    color = EditorialBlack
                )
                TextButton(
                    onClick = { onNavigateToForgotPassword(state.email.trim()) },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Забыли пароль?",
                        style = MaterialTheme.typography.labelMedium,
                        color = EditorialTextSecondary
                    )
                }
            }

            OutlinedTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Введите пароль", color = EditorialTextSecondary) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = EditorialTextSecondary
                    )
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
                keyboardActions = KeyboardActions(onDone = { viewModel.submit() }),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EditorialBlack,
                    unfocusedBorderColor = EditorialBorder,
                    focusedContainerColor = EditorialWhite,
                    unfocusedContainerColor = EditorialWhite
                )
            )

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EditorialErrorSurface,
                    border = BorderStroke(1.dp, EditorialErrorBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = state.errorMessage.orEmpty(),
                            color = EditorialError,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (state.isPendingActivation) {
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(
                                onClick = {
                                    onNavigateToVerify(state.email.trim().lowercase(), state.password)
                                },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = "Ввести код подтверждения из письма →",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = EditorialBlack
                                )
                            }
                        }
                    }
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
                    text = if (state.isPendingActivation) "Повторить вход" else "Войти",
                    onClick = viewModel::submit
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = EditorialBorder)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Нет аккаунта?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = EditorialTextSecondary
                )
                TextButton(onClick = onNavigateToRegister) {
                    Text(
                        text = "Создать",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = EditorialBlack
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onContinueAsGuest,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, EditorialBorder)
            ) {
                Text(
                    text = "Читать как гость",
                    style = MaterialTheme.typography.titleMedium,
                    color = EditorialBlack
                )
            }
        }
    }
}
