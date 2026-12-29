package com.companion.lol.ui.settings

import androidx.compose.runtime.Composable
import com.companion.lol.core.testutil.PaparazziScreenshotTest

class SettingsScreensKtTest : PaparazziScreenshotTest<SettingsState?>() {

  override val states = SettingsParameterProvider().values

  override fun snapshotName(state: SettingsState?): String =
    when {
      state == null -> "init_state"
      state.autoSync -> "autoSync_on"
      else -> "email_address"
    }

  @Composable
  override fun Content(state: SettingsState?) {
    SettingsScreen(state = state, onAutoSyncChanged = {}, onLogoutClicked = {})
  }
}
