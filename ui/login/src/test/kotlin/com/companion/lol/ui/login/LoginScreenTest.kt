package com.companion.lol.ui.login

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import com.companion.lol.core.testutil.ComposeUiTest
import com.companion.lol.core.testutil.RobolectricUtils
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val VALID_EMAIL = "test@example.com"

@RunWith(RobolectricTestRunner::class)
class LoginScreenTest : ComposeUiTest() {
  private val welcome = RobolectricUtils.getString(R.string.login_welcome)
  private val signIn = RobolectricUtils.getString(R.string.login_sign_in)
  private val emailLabel = RobolectricUtils.getString(R.string.login_email_address)
  private val invalidEmail = RobolectricUtils.getString(R.string.login_invalid_email)
  private val continueButton = RobolectricUtils.getString(R.string.login_continue)

  private val changedEmails = mutableListOf<String>()
  private var loginClicks = 0

  private fun setScreen(email: String) {
    setScreen {
      LoginScreen(
        state = LoginState(email = email),
        onEmailChanged = { changedEmails += it },
        onLoginClicked = { loginClicks++ },
      )
    }
  }

  @Test
  fun `WHEN the screen is shown with no email THEN the content is displayed without an error`() {
    setScreen(email = "")

    composeTestRule.onNodeWithText(welcome).assertIsDisplayed()
    composeTestRule.onNodeWithText(signIn).assertIsDisplayed()
    composeTestRule.onNodeWithText(emailLabel).assertIsDisplayed()
    composeTestRule.onNodeWithText(continueButton).assertIsDisplayed().assertIsNotEnabled()
    composeTestRule.onNodeWithText(invalidEmail).assertDoesNotExist()
  }

  @Test
  fun `GIVEN an invalid email WHEN the screen is shown THEN the error is displayed and Continue is disabled`() {
    setScreen(email = "test@")

    composeTestRule.onNodeWithText("test@").assertIsDisplayed()
    composeTestRule.onNodeWithText(invalidEmail).assertIsDisplayed()
    composeTestRule.onNodeWithText(continueButton).assertIsNotEnabled()
  }

  @Test
  fun `GIVEN a valid email WHEN the screen is shown THEN Continue is enabled without an error`() {
    setScreen(email = VALID_EMAIL)

    composeTestRule.onNodeWithText(VALID_EMAIL).assertIsDisplayed()
    composeTestRule.onNodeWithText(invalidEmail).assertDoesNotExist()
    composeTestRule.onNodeWithText(continueButton).assertIsEnabled()
  }

  @Test
  fun `GIVEN a valid email WHEN Continue is clicked THEN onLoginClicked is called once`() {
    setScreen(email = VALID_EMAIL)

    composeTestRule.onNodeWithText(continueButton).performClick()

    assertEquals(1, loginClicks)
  }

  @Test
  fun `GIVEN an invalid email WHEN Continue is clicked THEN onLoginClicked is not called`() {
    setScreen(email = "test@")

    composeTestRule.onNodeWithText(continueButton).performClick()

    assertEquals(0, loginClicks)
  }

  @Test
  fun `GIVEN a valid email WHEN the keyboard Done action is used THEN onLoginClicked is called once`() {
    setScreen(email = VALID_EMAIL)

    composeTestRule.onNode(hasSetTextAction()).performImeAction()

    assertEquals(1, loginClicks)
  }

  @Test
  fun `WHEN text is typed in the email field THEN onEmailChanged receives it`() {
    setScreen(email = "")

    composeTestRule.onNode(hasSetTextAction()).performTextInput(VALID_EMAIL)

    assertEquals(listOf(VALID_EMAIL), changedEmails)
  }
}
