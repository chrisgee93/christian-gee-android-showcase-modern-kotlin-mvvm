package com.christiangee.showcase.data.repository

import com.christiangee.showcase.data.local.session.SessionStorage
import com.christiangee.showcase.domain.model.LoginResult
import com.christiangee.showcase.domain.repository.AuthRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val sessionStorage: SessionStorage
) : AuthRepository {

    override suspend fun login(
        usernameOrEmail: String,
        password: String
    ): LoginResult {
        delay(600)

        val normalizedInput = usernameOrEmail.trim().lowercase()
        if (normalizedInput == NETWORK_ERROR_TRIGGER) {
            return LoginResult.NetworkError
        }

        val isValidUser = normalizedInput in VALID_USER_IDENTIFIERS
        val isValidPassword = password == DEMO_PASSWORD

        return if (isValidUser && isValidPassword) {
            sessionStorage.setLoggedIn(true)
            LoginResult.Success
        } else {
            LoginResult.InvalidCredentials
        }
    }

    override suspend fun isUserLoggedIn(): Boolean {
        return sessionStorage.isLoggedIn()
    }

    override suspend fun logout() {
        sessionStorage.setLoggedIn(false)
    }

    private companion object {
        const val DEMO_PASSWORD = "Password123!"
        const val NETWORK_ERROR_TRIGGER = "offline@demo.com"
        val VALID_USER_IDENTIFIERS = setOf(
            "chris@example.com",
            "christiangee",
            "christian.gee@example.com"
        )
    }
}
