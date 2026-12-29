package com.companion.lol.ui.login

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.companion.lol.core.ui.tooling.CompanionAppPreview

@Composable
@CompanionAppPreview
private fun LoginPreview(
  @PreviewParameter(LoginParameterProvider::class) state: LoginState,
) {
  LoginScreen(state = state, onEmailChanged = {}, onLoginClicked = {})
}

class LoginParameterProvider : PreviewParameterProvider<LoginState> {
  override val values =
    sequenceOf(
      LoginState(),
      LoginState(email = "invalidEmail"),
      LoginState(email = "user@example.com"),
    )
}
