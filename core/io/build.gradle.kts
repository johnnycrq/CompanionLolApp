plugins {
  alias(libs.plugins.android.library)
}

android {
  namespace = "com.companion.lol.core.io"
  compileSdk {
    version = release(libs.versions.compileSdk.get().toInt()) {
      minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
    }
  }
}

dependencies{
  implementation(libs.kotlinx.coroutines)
  implementation(libs.androidx.lifecycle.viewmodel.navigation3)

}
