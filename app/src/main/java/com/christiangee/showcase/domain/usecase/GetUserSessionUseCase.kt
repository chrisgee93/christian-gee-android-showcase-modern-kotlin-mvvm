package com.christiangee.showcase.domain.usecase

import com.christiangee.showcase.domain.repository.AuthRepository
import javax.inject.Inject

class GetUserSessionUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Boolean {
        return authRepository.isUserLoggedIn()
    }
}
