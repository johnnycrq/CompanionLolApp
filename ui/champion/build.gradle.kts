plugins {
  id("companion.android.library.ui")
  alias(libs.plugins.paparazzi)
}

android {
  namespace = "com.companion.lol.ui.champion"
}

dependencies {
  implementation(project(":core:model"))
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.io.lottie)

  // the preview's fake ChampionColorCache implements a function taking a coil3.Image
  debugImplementation(libs.io.coil)

  testImplementation(project(":core:test-util"))
  testImplementation(libs.mockk)
}
