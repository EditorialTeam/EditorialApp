package com.vladusecho.editorialapp

import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.core.datastore.UserRole
import com.vladusecho.editorialapp.core.datastore.UserSession
import com.vladusecho.editorialapp.domain.repository.AuthRepository
import com.vladusecho.editorialapp.domain.usecase.LoginUseCase
import com.vladusecho.editorialapp.presentation.auth.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `submit with invalid email sets validation error without calling repository`() = runTest {
        val fakeRepo = FakeAuthRepository()
        val vm = LoginViewModel(LoginUseCase(fakeRepo))

        vm.onEmailChange("not-an-email")
        vm.onPasswordChange("secret123")
        vm.submit()

        assertEquals("Введите корректный email", vm.uiState.value.errorMessage)
        assertFalse(fakeRepo.loginCalled)
    }

    @Test
    fun `submit with valid credentials updates isSuccess on success`() = runTest {
        val fakeRepo = FakeAuthRepository()
        val vm = LoginViewModel(LoginUseCase(fakeRepo))

        vm.onEmailChange("elena@editorial.site")
        vm.onPasswordChange("secret123")
        vm.submit()
        advanceUntilIdle()

        assertTrue(fakeRepo.loginCalled)
        assertTrue(vm.uiState.value.isSuccess)
        assertEquals(null, vm.uiState.value.errorMessage)
    }

    @Test
    fun `submit sets isPendingActivation when backend returns ACCOUNT_STILL_PENDING`() = runTest {
        val fakeRepo = FakeAuthRepository(
            nextLoginResult = AppResult.Error(
                message = "Профиль ещё активируется",
                code = "ACCOUNT_STILL_PENDING",
                httpStatus = 401
            )
        )
        val vm = LoginViewModel(LoginUseCase(fakeRepo))

        vm.onEmailChange("elena@editorial.site")
        vm.onPasswordChange("secret123")
        vm.submit()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.isPendingActivation)
        assertFalse(vm.uiState.value.isSuccess)
    }

    private class FakeAuthRepository(
        private val nextLoginResult: AppResult<UserSession> = AppResult.Success(
            UserSession(
                accessToken = "access",
                refreshToken = "refresh",
                accountId = 1L,
                role = UserRole.USER,
                email = "elena@editorial.site"
            )
        )
    ) : AuthRepository {
        var loginCalled = false
        override val sessionFlow: Flow<UserSession?> = MutableStateFlow(null)

        override suspend fun login(email: String, password: String): AppResult<UserSession> {
            loginCalled = true
            return nextLoginResult
        }

        override suspend fun register(
            username: String,
            email: String,
            password: String,
            displayName: String?
        ): AppResult<Unit> = AppResult.Success(Unit)

        override suspend fun verifyEmail(
            email: String,
            code: String,
            password: String?
        ): AppResult<UserSession?> = AppResult.Success(null)

        override suspend fun resendVerificationCode(email: String): AppResult<Unit> =
            AppResult.Success(Unit)

        override suspend fun sendPasswordResetCode(email: String): AppResult<Unit> =
            AppResult.Success(Unit)

        override suspend fun verifyPasswordReset(
            email: String,
            code: String,
            newPassword: String
        ): AppResult<Unit> = AppResult.Success(Unit)

        override suspend fun resendPasswordResetCode(email: String): AppResult<Unit> =
            AppResult.Success(Unit)

        override suspend fun refreshSessionInfo(): AppResult<Unit> = AppResult.Success(Unit)

        override suspend fun logout(): AppResult<Unit> = AppResult.Success(Unit)
    }
}
