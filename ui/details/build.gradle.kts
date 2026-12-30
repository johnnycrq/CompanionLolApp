plugins {
  id("companion.android.library.ui")
  alias(libs.plugins.paparazzi)
}

android {
  namespace = "com.companion.lol.ui.details"
}

dependencies {
  implementation(project(":core:model"))
  implementation(libs.androidx.compose.material.icons.extended)

  implementation(libs.io.coil)

  testImplementation(project(":core:test-util"))
  testImplementation(libs.junit)
}
