plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.companion.lol.domain"
    compileSdk {
      version = release(libs.versions.compileSdk.get().toInt()) {
        minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
      }
    }

    testFixtures {
        enable = true
    }
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":data:network"))
    implementation(project(":data:storage:impl"))
    implementation(libs.io.timber)

    implementation(libs.dagger.hilt.android)
    ksp(libs.dagger.hilt.compiler)

    compileOnly(libs.androidx.compose.runtime.annotation)

    testFixturesImplementation(project(":core:model"))
    testFixturesImplementation(libs.kotlinx.coroutines)
}
