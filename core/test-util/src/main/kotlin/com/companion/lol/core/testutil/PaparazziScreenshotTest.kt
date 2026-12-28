package com.companion.lol.core.testutil

import androidx.compose.runtime.Composable
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import app.cash.paparazzi.SnapshotVerifier
import app.cash.paparazzi.detectMaxPercentDifferenceDefault
import com.android.resources.ScreenOrientation
import com.companion.lol.core.ui.tooling.CompanionAppPreviewWrapperProvider
import org.junit.Rule
import org.junit.Test

/**
 * Base class for Paparazzi screenshot tests. Every state in [states] is captured in portrait and
 * landscape, wrapped the same way as `@CompanionAppPreview`.
 *
 * @param S the UI state rendered by [Content].
 */
abstract class PaparazziScreenshotTest<S>(
  private val portraitDevice: DeviceConfig = DeviceConfig.PIXEL_5,
  private val landscapeDevice: DeviceConfig =
    portraitDevice.copy(
      screenWidth = portraitDevice.screenHeight,
      screenHeight = portraitDevice.screenWidth,
      orientation = ScreenOrientation.LANDSCAPE,
    ),
) {

  /** Set by the `recordPaparazzi` Gradle tasks. */
  private val isRecording = System.getProperty("paparazzi.test.record").toBoolean()

  /**
   * Records when run through a `recordPaparazzi` task. Any other run, including a plain unit test,
   * fails if a snapshot differs from its stored image or has none.
   */
  @get:Rule
  val paparazzi =
    if (isRecording) {
      Paparazzi(deviceConfig = portraitDevice)
    } else {
      Paparazzi(
        deviceConfig = portraitDevice,
        snapshotHandler = SnapshotVerifier(detectMaxPercentDifferenceDefault()),
      )
    }

  /** The states to capture, typically the values of a `PreviewParameterProvider`. */
  protected abstract val states: Sequence<S>

  /** Snapshot file name suffix for [state]. Must be unique within [states]. */
  protected abstract fun snapshotName(state: S): String

  /** The UI under test, rendered for [state]. */
  @Composable protected abstract fun Content(state: S)

  @Test
  fun portrait() {
    snapshotAllStates("portrait")
  }

  @Test
  fun landscape() {
    paparazzi.unsafeUpdateConfig(
      deviceConfig = landscapeDevice,
    )
    snapshotAllStates("landscape")
  }

  private fun snapshotAllStates(orientation: String) {
    states.forEach { state ->
      paparazzi.snapshot(name = "${orientation}_${snapshotName(state)}") {
        CompanionAppPreviewWrapperProvider().Wrap { Content(state) }
      }
    }
  }
}
