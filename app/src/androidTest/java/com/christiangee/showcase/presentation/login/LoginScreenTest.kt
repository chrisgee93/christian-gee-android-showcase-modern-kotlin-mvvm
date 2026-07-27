package com.christiangee.showcase.presentation.login

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun showsValidationErrorsWhenProvidedInUiState() {
        val uiState = LoginUiState(
            usernameOrEmailError = "Username or Email cannot be empty",
            passwordError = "Password cannot be empty"
        )

        composeTestRule.setContent {
            MaterialTheme {
                LoginScreen(
                    uiState = uiState,
                    onUsernameOrEmailChanged = {},
                    onPasswordChanged = {},
                    onLoginClicked = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Username or Email cannot be empty")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Password cannot be empty")
            .assertIsDisplayed()
    }

    @Test
    fun loginButtonIsDisabledUntilFormIsValid() {
        var uiState by mutableStateOf(LoginUiState())

        composeTestRule.setContent {
            MaterialTheme {
                LoginScreen(
                    uiState = uiState,
                    onUsernameOrEmailChanged = { value ->
                        uiState = uiState.copy(
                            usernameOREmail = value,
                            isLoginEnabled = value.contains("@") &&
                                uiState.password.length >= 8 &&
                                uiState.password.any { it.isLetter() } &&
                                uiState.password.any { it.isDigit() }
                        )
                    },
                    onPasswordChanged = { value ->
                        uiState = uiState.copy(
                            password = value,
                            isLoginEnabled = uiState.usernameOREmail.contains("@") &&
                                value.length >= 8 &&
                                value.any { it.isLetter() } &&
                                value.any { it.isDigit() }
                        )
                    },
                    onLoginClicked = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Login")
            .assertIsNotEnabled()

        composeTestRule
            .onNodeWithText("Username or Email")
            .performTextInput("chris@example.com")

        composeTestRule
            .onNodeWithText("Password")
            .performTextInput("Password123!")

        composeTestRule
            .onNodeWithText("Login")
            .assertIsEnabled()
    }
}