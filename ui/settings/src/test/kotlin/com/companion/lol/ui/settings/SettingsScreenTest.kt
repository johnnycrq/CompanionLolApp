package com.companion.lol.ui.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.companion.lol.core.testutil.ComposeUiTest
import com.companion.lol.core.testutil.RobolectricUtils
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val EMAIL = "test@example.com"

@RunWith(RobolectricTestRunner::class)
class SettingsScreenTest : ComposeUiTest() {
  private val title = RobolectricUtils.getString(R.string.settings_title)
  private val emailLabel = RobolectricUtils.getString(R.string.settings_email)
  private val autoSyncLabel = RobolectricUtils.getString(R.string.settings_auto_sync)
  private val logoutButton = RobolectricUtils.getString(R.string.settings_logout)

  private val autoSyncChanges = mutableListOf<Boolean>()
  private var logoutClicks = 0

  private fun setScreen(state: SettingsState?) {
    setScreen {
      SettingsScreen(
        state = state,
        onAutoSyncChanged = { autoSyncChanges += it },
        onLogoutClicked = { logoutClicks++ },
      )
    }
  }

  @Test
  fun `WHEN the screen is shown with no state THEN only the title and Logout are displayed`() {
    setScreen(state = null)

    composeTestRule.onNodeWithText(title).assertIsDisplayed()
    composeTestRule.onNodeWithText(logoutButton).assertIsDisplayed().assertIsEnabled()
    composeTestRule.onNodeWithText(emailLabel).assertDoesNotExist()
    composeTestRule.onNodeWithText(autoSyncLabel).assertDoesNotExist()
  }

  @Test
  fun `GIVEN a loaded state WHEN the screen is shown THEN the content is displayed`() {
    setScreen(state = SettingsState(emailAddress = EMAIL, autoSync = false))

    composeTestRule.onNodeWithText(title).assertIsDisplayed()
    composeTestRule.onNodeWithText(emailLabel).assertIsDisplayed()
    composeTestRule.onNodeWithText(EMAIL).assertIsDisplayed()
    composeTestRule.onNodeWithText(autoSyncLabel).assertIsDisplayed()
    composeTestRule.onNodeWithText(logoutButton).assertIsDisplayed().assertIsEnabled()
  }

  @Test
  fun `GIVEN auto-sync is off WHEN the auto-sync row is clicked THEN onAutoSyncChanged receives true`() {
    setScreen(state = SettingsState(emailAddress = EMAIL, autoSync = false))

    composeTestRule.onNodeWithText(autoSyncLabel).performClick()

    assertEquals(listOf(true), autoSyncChanges)
  }

  @Test
  fun `GIVEN auto-sync is on WHEN the auto-sync row is clicked THEN onAutoSyncChanged receives false`() {
    setScreen(state = SettingsState(emailAddress = EMAIL, autoSync = true))

    composeTestRule.onNodeWithText(autoSyncLabel).performClick()

    assertEquals(listOf(false), autoSyncChanges)
  }

  @Test
  fun `WHEN Logout is clicked THEN onLogoutClicked is called once`() {
    setScreen(state = SettingsState(emailAddress = EMAIL, autoSync = false))

    composeTestRule.onNodeWithText(logoutButton).performClick()

    assertEquals(1, logoutClicks)
  }
}
