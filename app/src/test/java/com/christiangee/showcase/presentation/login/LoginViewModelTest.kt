package com.christiangee.showcase.presentation.login

import android.content.Context
import com.christiangee.showcase.MainDispatcherRule
import com.christiangee.showcase.R
import com.christiangee.showcase.domain.model.LoginResult
import com.christiangee.showcase.domain.usecase.GetUserSessionUseCase
import com.christiangee.showcase.domain.usecase.LoginUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `login click with blank fields shows validation errors`() = kotlinx.coroutines.test.runTest {
        val viewModel = createViewModel()

        viewModel.onLoginClicked()

        val state = viewModel.uiState.value

        assertNotNull(state.usernameOrEmailError)
        assertNotNull(state.passwordError)
        assertFalse(state.isLoginSuccessful)
    }

    @Test
    fun `invalid email shows validation error`() = kotlinx.coroutines.test.runTest {
        val viewModel = createViewModel()

        viewModel.onUsernameOrEmailChanged("invalid-email@")
        viewModel.onPasswordChanged("Password123!")

        viewModel.onLoginClicked()

        val state = viewModel.uiState.value
        assertEquals("Enter a valid email address", state.usernameOrEmailError)
        assertFalse(state.isLoginSuccessful)
    }

    @Test
    fun `weak password shows validation error`() = kotlinx.coroutines.test.runTest {
        val viewModel = createViewModel()

        viewModel.onUsernameOrEmailChanged("chris@example.com")
        viewModel.onPasswordChanged("password")

        viewModel.onLoginClicked()

        val state = viewModel.uiState.value
        assertEquals("Password must contain letters and numbers", state.passwordError)
        assertFalse(state.isLoginSuccessful)
    }

    @Test
    fun `valid form enables login button`() = kotlinx.coroutines.test.runTest {
        val viewModel = createViewModel()

        viewModel.onUsernameOrEmailChanged("chris@example.com")
        viewModel.onPasswordChanged("Password123!")

        assertTrue(viewModel.uiState.value.isLoginEnabled)
    }

    @Test
    fun `successful login updates state to success`() = kotlinx.coroutines.test.runTest {
        val loginUseCase = mockk<LoginUseCase>()
        coEvery { loginUseCase("chris@example.com", "Password123!") } returns LoginResult.Success

        val viewModel = createViewModel(loginUseCase = loginUseCase)
        viewModel.onUsernameOrEmailChanged("chris@example.com")
        viewModel.onPasswordChanged("Password123!")

        viewModel.onLoginClicked()
        testScheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isLoginSuccessful)
        assertEquals(LoginAuthState.Success, viewModel.uiState.value.authState)
    }

    @Test
    fun `invalid credentials updates state to error`() = kotlinx.coroutines.test.runTest {
        val loginUseCase = mockk<LoginUseCase>()
        coEvery { loginUseCase(any(), any()) } returns LoginResult.InvalidCredentials

        val viewModel = createViewModel(loginUseCase = loginUseCase)
        viewModel.onUsernameOrEmailChanged("chris@example.com")
        viewModel.onPasswordChanged("Password123!")

        viewModel.onLoginClicked()
        testScheduler.advanceUntilIdle()

        assertEquals(LoginAuthState.Error, viewModel.uiState.value.authState)
        assertNotNull(viewModel.uiState.value.authErrorMessage)
        assertFalse(viewModel.uiState.value.isLoginSuccessful)
    }

    @Test
    fun `existing session auto logs in on init`() = kotlinx.coroutines.test.runTest {
        val getUserSessionUseCase = mockk<GetUserSessionUseCase>()
        coEvery { getUserSessionUseCase() } returns true

        val viewModel = createViewModel(getUserSessionUseCase = getUserSessionUseCase)
        testScheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isLoginSuccessful)
        assertEquals(LoginAuthState.Success, viewModel.uiState.value.authState)
    }

    @Test
    fun `typing username clears username error only`() = kotlinx.coroutines.test.runTest {
        val viewModel = createViewModel()

        viewModel.onLoginClicked()

        viewModel.onUsernameOrEmailChanged("chris@example.com")

        val state = viewModel.uiState.value

        assertNull(state.usernameOrEmailError)
        assertNotNull(state.passwordError)
    }

    private fun createViewModel(
        loginUseCase: LoginUseCase = mockk {
            coEvery { this@mockk.invoke(any(), any()) } returns LoginResult.Success
        },
        getUserSessionUseCase: GetUserSessionUseCase = mockk {
            coEvery { this@mockk.invoke() } returns false
        },
        context: Context = createMockContext()
    ): LoginViewModel {
        return LoginViewModel(
            loginUseCase = loginUseCase,
            getUserSessionUseCase = getUserSessionUseCase,
            context = context
        )
    }

    private fun createMockContext(): Context {
        val context = mockk<Context>()
        every { context.getString(R.string.validation_username_or_email_empty) } returns "Username or Email cannot be empty"
        every { context.getString(R.string.validation_email_invalid) } returns "Enter a valid email address"
        every { context.getString(R.string.validation_password_empty) } returns "Password cannot be empty"
        every { context.getString(R.string.validation_password_length) } returns "Password must be at least 8 characters"
        every { context.getString(R.string.validation_password_letters_numbers) } returns "Password must contain letters and numbers"
        every { context.getString(R.string.login_error_invalid_credentials) } returns "Invalid credentials. Try chris@example.com / Password123!"
        every { context.getString(R.string.login_error_network) } returns "Network error. Check your connection and try again."
        return context
    }
}