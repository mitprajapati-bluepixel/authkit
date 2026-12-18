package com.authkit.demo.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeAuthRepositoryTest {

    private val repository = FakeAuthRepository()

    @Test
    fun `demo credentials return success`() = runBlocking {
        val result = repository.login(
            FakeAuthRepository.DEMO_EMAIL,
            FakeAuthRepository.DEMO_PASSWORD
        )
        assertTrue(result is FakeAuthResult.Success)
    }

    @Test
    fun `locked account returns identifier error`() = runBlocking {
        val result = repository.login(FakeAuthRepository.LOCKED_EMAIL, "any")
        assertTrue(result is FakeAuthResult.Failure)
        val failure = result as FakeAuthResult.Failure
        assertTrue(!failure.identifierError.isNullOrBlank())
    }

    @Test
    fun `wrong password for demo email returns password error`() = runBlocking {
        val result = repository.login(FakeAuthRepository.DEMO_EMAIL, "wrong")
        assertTrue(result is FakeAuthResult.Failure)
        val failure = result as FakeAuthResult.Failure
        assertTrue(!failure.passwordError.isNullOrBlank())
    }

    @Test
    fun `unknown email returns general error`() = runBlocking {
        val result = repository.login("other@example.com", "wrong")
        assertTrue(result is FakeAuthResult.Failure)
        val failure = result as FakeAuthResult.Failure
        assertEquals(
            "Invalid credentials. Use ${FakeAuthRepository.DEMO_EMAIL} / ${FakeAuthRepository.DEMO_PASSWORD} to sign in.",
            failure.generalError
        )
    }
}
