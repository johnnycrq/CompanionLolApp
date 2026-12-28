plugins {
  alias(libs.plugins.android.library)
  alias(libs.plugins.io.sqldelight)
}

android {
  namespace = "com.companion.lol.sqldelight"
  compileSdk {
    version = release(libs.versions.compileSdk.get().toInt()) {
      minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
    }
  }
}

sqldelight {
  databases {
    create("LolAppDb"){
      packageName.set("com.companion.lol.storage.sqldelight")

    }
  }
}

dependencies {
  implementation(project(":core:model"))
  api(libs.io.sqldelight.android)
  api(libs.io.sqldelight.adapters)
  api(libs.io.sqldelight.coroutines)
  api(libs.kotlinx.datetime)

  compileOnly(libs.androidx.compose.runtime.annotation)
}
