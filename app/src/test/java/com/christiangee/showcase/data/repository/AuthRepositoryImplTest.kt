package com.christiangee.showcase.data.repository

import com.christiangee.showcase.data.local.session.SessionStorage
import com.christiangee.showcase.domain.model.LoginResult
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthRepositoryImplTest {

    private val sessionStorage = mockk<SessionStorage>(relaxed = true)
    private val repository = AuthRepositoryImpl(sessionStorage)

    @Test
    fun `logout clears persisted session`() = runTest {
        repository.logout()

        verify(exactly = 1) {
            sessionStorage.setLoggedIn(false)
        }
    }

    @Test
    fun `successful login stores logged-in state`() = runTest {
        val result = repository.login(
            usernameOrEmail = "chris@example.com",
            password = "Password123!"
        )

        assertEquals(LoginResult.Success, result)
        verify(exactly = 1) {
            sessionStorage.setLoggedIn(true)
        }
    }

    @Test
    fun `isUserLoggedIn reads from session storage`() = runTest {
        every { sessionStorage.isLoggedIn() } returns true

        val result = repository.isUserLoggedIn()

        assertEquals(true, result)
    }
}
