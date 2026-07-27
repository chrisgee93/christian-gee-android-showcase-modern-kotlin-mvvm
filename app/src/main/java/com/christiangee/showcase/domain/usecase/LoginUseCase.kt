package com.christiangee.showcase.domain.usecase

import com.christiangee.showcase.domain.model.LoginResult
import com.christiangee.showcase.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        usernameOrEmail: String,
        password: String
    ): LoginResult {
        return authRepository.login(usernameOrEmail, password)
    }
}
