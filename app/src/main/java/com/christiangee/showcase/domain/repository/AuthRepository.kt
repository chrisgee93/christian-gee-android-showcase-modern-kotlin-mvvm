package com.christiangee.showcase.domain.repository

import com.christiangee.showcase.domain.model.LoginResult

interface AuthRepository {
    suspend fun login(
        usernameOrEmail: String,
        password: String
    ): LoginResult

    suspend fun isUserLoggedIn(): Boolean

    suspend fun logout()
}
