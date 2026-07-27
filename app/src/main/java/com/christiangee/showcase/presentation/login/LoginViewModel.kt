package com.christiangee.showcase.presentation.login

import android.content.Context
import com.christiangee.showcase.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.christiangee.showcase.domain.model.LoginResult
import com.christiangee.showcase.domain.usecase.GetUserSessionUseCase
import com.christiangee.showcase.domain.usecase.LoginUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val getUserSessionUseCase: GetUserSessionUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    init {
        checkExistingSession()
    }

    fun onUsernameOrEmailChanged(value: String) {
        _uiState.update { current ->
            val usernameError = validateUsernameOrEmail(
                value = value,
                showBlankError = false
            )
            val updated = current.copy(
                usernameOREmail = value,
                usernameOrEmailError = usernameError,
                authErrorMessage = null,
                authState = if (current.authState == LoginAuthState.Error) {
                    LoginAuthState.Idle
                } else {
                    current.authState
                }
            )
            updated.copy(
                isLoginEnabled = canSubmit(updated)
            )
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { current ->
            val passwordError = validatePassword(
                value = value,
                showBlankError = false
            )
            val updated = current.copy(
                password = value,
                passwordError = passwordError,
                authErrorMessage = null,
                authState = if (current.authState == LoginAuthState.Error) {
                    LoginAuthState.Idle
                } else {
                    current.authState
                }
            )
            updated.copy(
                isLoginEnabled = canSubmit(updated)
            )
        }
    }

    fun onLoginClicked() {
        val currentState = _uiState.value
        val usernameOrEmailError = validateUsernameOrEmail(
            value = currentState.usernameOREmail,
            showBlankError = true
        )
        val passwordError = validatePassword(
            value = currentState.password,
            showBlankError = true
        )

        if (usernameOrEmailError != null || passwordError != null) {
            _uiState.update { current ->
                val updated = current.copy(
                    usernameOrEmailError = usernameOrEmailError,
                    passwordError = passwordError,
                    authErrorMessage = null,
                    authState = LoginAuthState.Idle,
                    isLoginSuccessful = false
                )
                updated.copy(isLoginEnabled = canSubmit(updated))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    authState = LoginAuthState.Loading,
                    authErrorMessage = null,
                    isLoginSuccessful = false,
                    isLoginEnabled = false
                )
            }

            val result = loginUseCase(
                usernameOrEmail = currentState.usernameOREmail.trim(),
                password = currentState.password
            )

            _uiState.update { state ->
                when (result) {
                    LoginResult.Success -> {
                        state.copy(
                            authState = LoginAuthState.Success,
                            isLoginSuccessful = true,
                            authErrorMessage = null,
                            isLoginEnabled = false
                        )
                    }

                    LoginResult.InvalidCredentials -> {
                        val updated = state.copy(
                            authState = LoginAuthState.Error,
                            isLoginSuccessful = false,
                            authErrorMessage = context.getString(R.string.login_error_invalid_credentials)
                        )
                        updated.copy(isLoginEnabled = canSubmit(updated))
                    }

                    LoginResult.NetworkError -> {
                        val updated = state.copy(
                            authState = LoginAuthState.Error,
                            isLoginSuccessful = false,
                            authErrorMessage = context.getString(R.string.login_error_network)
                        )
                        updated.copy(isLoginEnabled = canSubmit(updated))
                    }
                }
            }
        }
    }

    private fun checkExistingSession() {
        viewModelScope.launch {
            if (getUserSessionUseCase()) {
                _uiState.update {
                    it.copy(
                        authState = LoginAuthState.Success,
                        isLoginSuccessful = true,
                        isLoginEnabled = false
                    )
                }
            }
        }
    }

    private fun canSubmit(state: LoginUiState): Boolean {
        return validateUsernameOrEmail(
            value = state.usernameOREmail,
            showBlankError = true
        ) == null &&
            validatePassword(
                value = state.password,
                showBlankError = true
            ) == null &&
            state.authState != LoginAuthState.Loading
    }

    private fun validateUsernameOrEmail(
        value: String,
        showBlankError: Boolean
    ): String? {
        val normalized = value.trim()
        if (normalized.isBlank() && showBlankError) {
            return context.getString(R.string.validation_username_or_email_empty)
        }

        if (normalized.contains("@") && !EMAIL_REGEX.matches(normalized)) {
            return context.getString(R.string.validation_email_invalid)
        }

        return null
    }

    private fun validatePassword(
        value: String,
        showBlankError: Boolean
    ): String? {
        if (value.isBlank() && showBlankError) {
            return context.getString(R.string.validation_password_empty)
        }

        if (value.isBlank()) {
            return null
        }

        if (value.length < 8) {
            return context.getString(R.string.validation_password_length)
        }

        if (value.none { it.isLetter() } || value.none { it.isDigit() }) {
            return context.getString(R.string.validation_password_letters_numbers)
        }

        return null
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")
    }
}