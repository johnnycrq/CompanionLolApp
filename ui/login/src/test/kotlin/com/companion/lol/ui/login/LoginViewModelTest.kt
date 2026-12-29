package com.companion.lol.ui.login

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.companion.lol.domain.usecase.UpdateSession
import io.mockk.Called
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

private const val EMAIL = "test@example.com"
private const val OTHER_EMAIL = "other@example.com"

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
  private val updateSession: UpdateSession = mockk(relaxUnitFun = true)

  private val viewModel by lazy {
    LoginViewModel(updateSession = updateSession, savedStateHandle = SavedStateHandle())
  }

  @Before
  fun setup() {
    Dispatchers.setMain(StandardTestDispatcher())
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  // Initial state
  @Test
  fun `GIVEN no saved state WHEN ViewModel is created THEN state is the default LoginState`() =
    runTest {
      viewModel.state.test { assertEquals(LoginState(), awaitItem()) }
    }

  // onEmailChanged
  @Test
  fun `GIVEN default state WHEN email has surrounding whitespace THEN state holds the trimmed email`() =
    runTest {
      viewModel.state.test {
        skipItems(1)

        viewModel.onEmailChanged("  $EMAIL  ")

        assertEquals(LoginState(EMAIL), awaitItem())
      }
    }

  @Test
  fun `GIVEN an existing email WHEN email is changed THEN previous email is replaced`() = runTest {
    viewModel.state.test {
      viewModel.onEmailChanged(EMAIL)
      skipItems(2)

      viewModel.onEmailChanged(OTHER_EMAIL)

      assertEquals(LoginState(OTHER_EMAIL), awaitItem())
    }
  }

  // onLoginClicked
  @Test
  fun `GIVEN a valid email WHEN login is clicked THEN session is updated with that email`() =
    runTest {
      viewModel.onEmailChanged(EMAIL)

      viewModel.onLoginClicked()
      advanceUntilIdle()

      coVerify(exactly = 1) { updateSession(emailAddress = EMAIL, autoSync = false) }
    }

  @Test
  fun `GIVEN a valid email WHEN login is clicked twice THEN session is updated once`() = runTest {
    viewModel.onEmailChanged(EMAIL)

    viewModel.onLoginClicked()
    viewModel.onLoginClicked()
    advanceUntilIdle()

    coVerify(exactly = 1) { updateSession(emailAddress = EMAIL, autoSync = false) }
  }

  @Test
  fun `GIVEN no email WHEN login is clicked THEN session is not updated`() = runTest {
    viewModel.onLoginClicked()
    advanceUntilIdle()

    verify { updateSession wasNot Called }
  }

  @Test
  fun `GIVEN a malformed email WHEN login is clicked THEN session is not updated`() = runTest {
    viewModel.onEmailChanged("test@")

    viewModel.onLoginClicked()
    advanceUntilIdle()

    verify { updateSession wasNot Called }
  }
}
