# Paparazzi screenshot tests

[Paparazzi](https://github.com/cashapp/paparazzi) renders Compose UI on the JVM, so screenshot tests
run without an emulator or device. Each test renders a screen and compares it with a committed
reference image (the *baseline*, or *golden*).

## Usage

**Record first, then test.** A test compares against the baseline images, so they must exist before
you run it.

1. Record the baseline:

   ```bash
   ./gradlew :ui:login:recordPaparazziDebug
   ```

2. Check the images in `ui/login/src/test/snapshots/images/` and commit them.
3. Run the test, from Android Studio or with:

   ```bash
   ./gradlew :ui:login:testDebugUnitTest
   ```

The test fails if a screen differs from its baseline or has no baseline. No separate verify step is
needed.

Record again only when you add a state or intend a visual change. Recording overwrites the baseline
with whatever is rendered, bugs included, so review the changed images before committing them.

For another module, replace `:ui:login` with its path. On Windows PowerShell or cmd, `.\gradlew`
also works.

## How it is set up

| File | Role |
| --- | --- |
| `gradle/libs.versions.toml` | Paparazzi version, library and plugin |
| `build.gradle.kts` (root) | Declares the plugin with `apply false` |
| `core/test-util/.../PaparazziScreenshotTest.kt` | Shared base class for screenshot tests |
| `core/ui/.../tooling/Preview.kt` | Wrapper that applies the app theme |
| `ui/login/build.gradle.kts` | Applies the plugin and depends on `:core:test-util` |
| `.gitattributes` | Stores the golden PNGs in Git LFS |

## The base class

`PaparazziScreenshotTest<S>` does the repetitive work. `S` is the UI state type of the screen.

- It captures every state in **portrait** and **landscape**, one test method for each.
- It **compares** with the goldens on every run, except under a `recordPaparazzi` task, where it
  writes them. It reads the `paparazzi.test.record` system property to tell the two apart.
- The default device is `PIXEL_5`. Landscape swaps the device's width and height.
- It wraps the content in `CompanionAppPreviewWrapperProvider`, the same wrapper that
  `@CompanionAppPreview` uses. The wrapper applies `CompanionAppTheme` and sets
  `LocalInspectionMode` to `true`.

A subclass provides three things:

| Member | Purpose |
| --- | --- |
| `states` | The states to capture |
| `snapshotName(state)` | A file name suffix, **unique** for each state |
| `Content(state)` | The composable under test |

## Example: the login screen

`../ui/login/src/test/kotlin/com/companion/lol/ui/login/LoginScreensKtTest.kt`

```kotlin
class LoginScreenshotTest : PaparazziScreenshotTest<LoginState>() {

  override val states = LoginParameterProvider().values

  override fun snapshotName(state: LoginState): String =
    when {
      state.email.isEmpty() -> "empty_email"
      state.isEmailValid -> "valid_email"
      else -> "invalid_email"
    }

  @Composable
  override fun Content(state: LoginState) {
    LoginScreen(state = state, onEmailChanged = {}, onLoginClicked = {})
  }
}
```

The states come from `LoginParameterProvider` (in `LoginPreview.kt`), which also feeds the Android
Studio preview. A state added there appears in both.

| State | Snapshot name |
| --- | --- |
| `LoginState()` | `empty_email` |
| `LoginState(email = "invalidEmail")` | `invalid_email` |
| `LoginState(email = "user@example.com")` | `valid_email` |

Three states in two orientations give six images. `snapshotName` distinguishes only these three
cases, so update it when you add a state of another kind. Two states with the same name write to the
same file.

The callbacks are empty because a screenshot test checks appearance, not behaviour.

## Where the files are

Goldens are in `ui/login/src/test/snapshots/images/`, named
`<package>_<class>_<test method>_<snapshot name>.png`:

```
com.companion.lol.ui.login_LoginScreenshotTest_portrait_portrait_empty_email.png
```

Build output, not committed:

| Path (under `ui/login/`) | Content |
| --- | --- |
| `build/reports/tests/testDebugUnitTest/index.html` | Test results |
| `build/paparazzi/failures/` | Diff images from a failed comparison |

## When a comparison fails

1. Open the diff image in `ui/login/build/paparazzi/failures/`.
2. If the change is a mistake, fix the code and run the test again.
3. If the change is intended, run record, review the new images and commit them with the code.

## Add screenshot tests to another module

1. In the module's `build.gradle.kts`:

   ```kotlin
   plugins {
     id("companion.android.library.ui")
     alias(libs.plugins.paparazzi)
   }

   dependencies {
     testImplementation(project(":core:test-util"))
   }
   ```

2. Create a `PreviewParameterProvider` for the screen's states.
3. Extend `PaparazziScreenshotTest` in `src/test/kotlin/`.
4. Run `recordPaparazziDebug` **before** the first test run, check the images, then commit them.

## Git LFS

The goldens are stored with [Git LFS](https://git-lfs.com/). Install it once per machine, before you
commit or check out images:

```bash
git lfs install
git lfs pull   # if the PNGs are small text pointer files
```

## CI

`.github/workflows` runs `./gradlew test` on pushes to `dev`, so CI compares the screenshots too.

- The `test` job sets `lfs: true` on its `actions/checkout` step. Without it, CI gets small pointer
  files instead of images and the screenshot tests fail.
- Expect possible small rendering differences between operating systems. CI runs on Linux, so
  goldens recorded on Windows or macOS may need to be checked there.
