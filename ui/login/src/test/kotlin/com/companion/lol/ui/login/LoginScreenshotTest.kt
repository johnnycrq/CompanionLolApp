package com.companion.lol.ui.login

import androidx.compose.runtime.Composable
import com.companion.lol.core.testutil.PaparazziScreenshotTest

class LoginScreenshotTest : PaparazziScreenshotTest<LoginState>() {

  override val states = LoginParameterProvider().values

  override fun snapshotName(state: LoginState): String =
    when {
      state.email.isEmpty() -> "empty_email"
      state.isEmailValid -> "valid_email"
      else -> "invalid_email"
    }

  @Composable
  override fun Content(state: LoginState) {
    LoginScreen(state = state, onEmailChanged = {}, onLoginClicked = {})
  }
}
