package com.christiangee.showcase.presentation.login

enum class LoginAuthState {
    Idle,
    Loading,
    Success,
    Error
}

data class LoginUiState(
    val usernameOREmail: String = "",
    val password: String = "",
    val usernameOrEmailError: String? = null,
    val passwordError: String? = null,
    val authErrorMessage: String? = null,
    val authState: LoginAuthState = LoginAuthState.Idle,
    val isLoginSuccessful: Boolean = false,
    val isLoginEnabled: Boolean = false
)
