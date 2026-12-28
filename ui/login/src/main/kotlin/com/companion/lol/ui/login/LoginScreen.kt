package com.companion.lol.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.companion.lol.core.ui.material3.CompanionAppSurface
import com.companion.lol.core.ui.modifier.reportSnackBarPosition
import com.companion.lol.core.ui.tooling.CompanionAppPreview
import com.companion.lol.core.ui.window.isLandscape

@Composable
fun LoginScreen() {
  val viewModel: LoginViewModel = hiltViewModel()
  val state by viewModel.state.collectAsStateWithLifecycle()

  LoginScreen(
    state = state,
    onEmailChanged = viewModel::onEmailChanged,
    onLoginClicked = viewModel::onLoginClicked,
  )
}

@Composable
fun LoginScreen(state: LoginState, onEmailChanged: (String) -> Unit, onLoginClicked: () -> Unit) {
  val isLandscape = isLandscape()
  val widthModifier = Modifier.fillMaxWidth(if (isLandscape) 0.5f else 1f)

  CompanionAppSurface(modifier = Modifier.fillMaxSize()) {
    Column(modifier = Modifier.systemBarsPadding()) {
      Column(
        modifier = widthModifier.weight(1f),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = stringResource(R.string.login_welcome),
          style = MaterialTheme.typography.displaySmall,
          fontWeight = FontWeight.ExtraBold,
          color = MaterialTheme.colorScheme.onBackground,
          textAlign = TextAlign.Center,
        )

        Text(
          text = stringResource(R.string.login_sign_in),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(48.dp))

        val isError = !state.isEmailValid && state.email.isNotEmpty()

        OutlinedTextField(
          value = state.email,
          onValueChange = onEmailChanged,
          label = {
            Text(
              stringResource(R.string.login_email_address),
              color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            )
          },
          modifier = Modifier.padding(horizontal = 32.dp).fillMaxWidth(),
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          isError = isError,
          supportingText = {
            if (isError) {
              Text(
                text = stringResource(R.string.login_invalid_email),
                color = MaterialTheme.colorScheme.error,
              )
            }
          },
          colors =
            OutlinedTextFieldDefaults.colors(
              unfocusedLabelColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
              focusedContainerColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f),
              unfocusedContainerColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f),
              errorBorderColor = MaterialTheme.colorScheme.error
            ),
          keyboardOptions =
            KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
          keyboardActions = KeyboardActions(onDone = { onLoginClicked() }),
        )
      }

      Button(
        onClick = onLoginClicked,
        enabled = state.isEmailValid,
        modifier =
          Modifier.reportSnackBarPosition<LoginKey>()
            .fillMaxWidth()
            .then(if (isLandscape) Modifier else Modifier.imePadding())
            .padding(horizontal = 16.dp),
      ) {
        Text(text = stringResource(R.string.login_continue))
      }
    }
  }
}