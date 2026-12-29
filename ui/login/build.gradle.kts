plugins {
  id("companion.android.library.ui")
  alias(libs.plugins.paparazzi)
}

android {
  namespace = "com.companion.lol.ui.login"
}

dependencies {
  implementation(project(":core:io"))
  implementation(libs.commons.validator)

  testImplementation(project(":core:test-util"))
  testImplementation(libs.mockk)
}
