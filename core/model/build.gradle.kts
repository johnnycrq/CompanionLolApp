plugins {
  alias(libs.plugins.android.library)
}

android {
  namespace = "com.companion.lol.core.model"
  compileSdk {
    version = release(libs.versions.compileSdk.get().toInt()) {
      minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
    }
  }
}

dependencies {
  compileOnly(libs.androidx.compose.runtime.annotation)
  implementation(libs.kotlinx.serialization.json)
}
