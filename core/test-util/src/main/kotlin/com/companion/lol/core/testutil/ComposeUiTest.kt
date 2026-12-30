package com.companion.lol.core.testutil

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.companion.lol.core.ui.theme.CompanionAppTheme
import org.junit.Rule

abstract class ComposeUiTest {
  @get:Rule val composeTestRule = createComposeRule()

  @SuppressLint("ComposableNaming")
  fun setScreen(
    content: @Composable () -> Unit,
  ) {
    composeTestRule.setContent {
      CompanionAppTheme {
        content()
      }
    }
  }
}
