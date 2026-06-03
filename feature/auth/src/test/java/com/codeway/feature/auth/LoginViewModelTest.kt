package com.codeway.feature.auth

import com.codeway.core.common.test.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel() = LoginViewModel()

    @Test
    fun `initial state should be empty`() {
        val viewModel = createViewModel()
        val state = viewModel.uiState.value

        assertEquals("", state.email)
        assertEquals("", state.password)
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertFalse(state.isLoginSuccess)
        assertFalse(state.isFormValid)
    }

    @Test
    fun `email change should update state`() {
        val viewModel = createViewModel()
        viewModel.onEvent(LoginEvent.EmailChanged("test@email.com"))

        assertEquals("test@email.com", viewModel.uiState.value.email)
    }

    @Test
    fun `password change should update state`() {
        val viewModel = createViewModel()
        viewModel.onEvent(LoginEvent.PasswordChanged("123456"))

        assertEquals("123456", viewModel.uiState.value.password)
    }

    @Test
    fun `form should be valid with email and password 6+ chars`() {
        val viewModel = createViewModel()
        viewModel.onEvent(LoginEvent.EmailChanged("user@test.com"))
        viewModel.onEvent(LoginEvent.PasswordChanged("123456"))

        assertTrue(viewModel.uiState.value.isFormValid)
    }

    @Test
    fun `form should be invalid with short password`() {
        val viewModel = createViewModel()
        viewModel.onEvent(LoginEvent.EmailChanged("user@test.com"))
        viewModel.onEvent(LoginEvent.PasswordChanged("123"))

        assertFalse(viewModel.uiState.value.isFormValid)
    }

    @Test
    fun `form should be invalid with empty email`() {
        val viewModel = createViewModel()
        viewModel.onEvent(LoginEvent.PasswordChanged("123456"))

        assertFalse(viewModel.uiState.value.isFormValid)
    }

    @Test
    fun `login with invalid form should show error`() {
        val viewModel = createViewModel()
        viewModel.onEvent(LoginEvent.LoginClicked)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.error != null)
    }

    @Test
    fun `login with valid form should start loading`() = runTest {
        val viewModel = createViewModel()
        viewModel.onEvent(LoginEvent.EmailChanged("user@test.com"))
        viewModel.onEvent(LoginEvent.PasswordChanged("123456"))
        viewModel.onEvent(LoginEvent.LoginClicked)

        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `successful login should set isLoginSuccess`() = runTest {
        val viewModel = createViewModel()
        viewModel.onEvent(LoginEvent.EmailChanged("user@test.com"))
        viewModel.onEvent(LoginEvent.PasswordChanged("123456"))
        viewModel.onEvent(LoginEvent.LoginClicked)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isLoginSuccess)
    }

    @Test
    fun `error dismissed should clear error`() {
        val viewModel = createViewModel()
        viewModel.onEvent(LoginEvent.LoginClicked) // triggers error
        assertTrue(viewModel.uiState.value.error != null)

        viewModel.onEvent(LoginEvent.ErrorDismissed)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `email change should clear previous error`() {
        val viewModel = createViewModel()
        viewModel.onEvent(LoginEvent.LoginClicked) // triggers error
        assertTrue(viewModel.uiState.value.error != null)

        viewModel.onEvent(LoginEvent.EmailChanged("new@email.com"))
        assertNull(viewModel.uiState.value.error)
    }
}
