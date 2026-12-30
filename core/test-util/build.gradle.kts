plugins {
  alias(libs.plugins.android.library)
  alias(libs.plugins.kotlin.compose)
}

android {
  namespace = "com.companion.lol.core.testutil"
  compileSdk {
    version = release(libs.versions.compileSdk.get().toInt()) {
      minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
    }
  }
  defaultConfig { minSdk = libs.versions.minSdk.get().toInt() }
}

dependencies {
  api(libs.junit)
  api(libs.paparazzi)
  api(platform(libs.androidx.compose.bom))
  api(libs.androidx.compose.ui)
  implementation(project(":core:ui"))
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.robolectric)
  implementation(libs.androidx.compose.ui.test.junit4)
  api(libs.mockk)
}
