plugins {
  id("companion.android.library.ui")
  alias(libs.plugins.paparazzi)
}

android {
  namespace = "com.companion.lol.ui.champion"

  testOptions {
    unitTests {
      // Robolectric needs the merged resources to resolve stringResource()
      isIncludeAndroidResources = true
      // Robolectric and Paparazzi can't share a JVM, so every test class gets its own
      all { it.forkEvery = 1 }
    }
  }
}

dependencies {
  implementation(project(":core:model"))
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.io.lottie)

  implementation(libs.io.coil)

  testImplementation(project(":core:test-util"))
  testImplementation(libs.robolectric)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
}
