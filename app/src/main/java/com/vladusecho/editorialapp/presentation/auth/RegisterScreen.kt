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
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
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
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToVerify: (email: String, password: String) -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            onNavigateToVerify(state.email.trim().lowercase(), state.password)
        }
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

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = "Создать аккаунт",
                style = MaterialTheme.typography.headlineLarge,
                color = EditorialBlack
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Присоединяйтесь к редакции: читайте лонгриды, оставляйте реакции и публикуйте материалы.",
                style = MaterialTheme.typography.bodyMedium,
                color = EditorialTextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Имя пользователя",
                style = MaterialTheme.typography.labelMedium,
                color = EditorialBlack
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = state.username,
                onValueChange = viewModel::onUsernameChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("elena_morozova", color = EditorialTextSecondary) },
                leadingIcon = {
                    Icon(Icons.Outlined.AlternateEmail, contentDescription = null, tint = EditorialTextSecondary)
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EditorialBlack,
                    unfocusedBorderColor = EditorialBorder
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Отображаемое имя",
                style = MaterialTheme.typography.labelMedium,
                color = EditorialBlack
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = state.displayName,
                onValueChange = viewModel::onDisplayNameChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Елена Морозова", color = EditorialTextSecondary) },
                leadingIcon = {
                    Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = EditorialTextSecondary)
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EditorialBlack,
                    unfocusedBorderColor = EditorialBorder
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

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
                placeholder = { Text("name@editorial.site", color = EditorialTextSecondary) },
                leadingIcon = {
                    Icon(Icons.Outlined.Email, contentDescription = null, tint = EditorialTextSecondary)
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EditorialBlack,
                    unfocusedBorderColor = EditorialBorder
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Пароль",
                style = MaterialTheme.typography.labelMedium,
                color = EditorialBlack
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = state.password,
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
                keyboardActions = KeyboardActions(onDone = { viewModel.submit() }),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EditorialBlack,
                    unfocusedBorderColor = EditorialBorder
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "От 6 до 100 символов.",
                style = MaterialTheme.typography.bodyMedium,
                color = EditorialTextSecondary
            )

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(14.dp))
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

            Spacer(modifier = Modifier.height(22.dp))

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
                    text = "Зарегистрироваться",
                    onClick = viewModel::submit
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = EditorialBorder)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Уже есть аккаунт?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = EditorialTextSecondary
                )
                TextButton(onClick = onNavigateToLogin) {
                    Text(
                        text = "Войти",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = EditorialBlack
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Создавая аккаунт, вы принимаете правила редакции Editorial.",
                style = MaterialTheme.typography.labelSmall,
                color = EditorialTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
