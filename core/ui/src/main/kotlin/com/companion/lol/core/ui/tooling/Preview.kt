package com.companion.lol.core.ui.tooling

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.tooling.preview.PreviewWrapperProvider
import com.companion.lol.core.ui.theme.CompanionAppTheme
import kotlinx.coroutines.awaitCancellation

@Preview
// @Preview(uiMode = UI_MODE_NIGHT_YES)
@Preview(name = "Landscape", widthDp = 800, heightDp = 400)
// @Preview(name = "Landscape", widthDp = 800, heightDp = 400, uiMode = UI_MODE_NIGHT_YES)
@PreviewWrapper(CompanionAppPreviewWrapperProvider::class)
annotation class CompanionAppPreview

class CompanionAppPreviewWrapperProvider : PreviewWrapperProvider {
  @Composable
  override fun Wrap(content: @Composable () -> Unit) {
    // Wrap the content in a Material3 Scaffold to provide a standard app structure
    InterceptPlatformTextInput(interceptor = { _, _ -> awaitCancellation() }) {
      CompositionLocalProvider(
        LocalInspectionMode provides true,
      ) {
        CompanionAppTheme { content() }
      }
    }
  }
}
