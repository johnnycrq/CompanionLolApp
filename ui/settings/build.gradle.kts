plugins {
  id("companion.android.library.ui")
  alias(libs.plugins.paparazzi)
}

android {
  namespace = "com.companion.lol.ui.settings"
}

dependencies {
  implementation(project(":core:io"))

  testImplementation(project(":core:test-util"))
  testImplementation(libs.mockk)
}
