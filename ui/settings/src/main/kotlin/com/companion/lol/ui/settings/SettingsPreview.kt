package com.companion.lol.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.companion.lol.core.ui.tooling.CompanionAppPreview

@Composable
@CompanionAppPreview
private fun SettingsPreview(
  @PreviewParameter(SettingsParameterProvider::class) state: SettingsState,
) {
  SettingsScreen(
    state = state,
    onAutoSyncChanged = {},
    onLogoutClicked = {},
  )
}

class SettingsParameterProvider : PreviewParameterProvider<SettingsState?> {
  override val values =
    sequenceOf(
      null,
      SettingsState(emailAddress = "", autoSync = true),
      SettingsState(emailAddress = "valid@email.com", autoSync = false),
    )
}
