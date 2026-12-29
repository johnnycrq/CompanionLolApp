---
name: screenshot
description: Screenshot testing standards for Compose screens in this project (Paparazzi, PaparazziScreenshotTest, PreviewParameterProvider with extensive state variants, CompanionAppPreview; record goldens before running tests). Use whenever writing, editing or reviewing a screenshot test or a Compose preview, adding a UI state, or changing how a screen looks.
---

# Screenshot test standards

Applies to Paparazzi screenshot tests and the previews that feed them. ViewModel
tests are out of scope. Background on setup, Git LFS and CI: `doc/paparazzi.md`.

A screen needs two files that share one list of states:

| File | Holds |
| --- | --- |
| `ui/<feature>/src/main/kotlin/<package>/<Feature>Preview.kt` | Preview function and `PreviewParameterProvider` |
| `ui/<feature>/src/test/kotlin/<package>/<Feature>ScreensKtTest.kt` | Screenshot test |

## Record first, then test

A test compares against golden images. It fails if an image differs **or does not
exist**, so record before the first run.

1. Record: `./gradlew :ui:<feature>:recordPaparazziDebug`
2. Open the images in `ui/<feature>/src/test/snapshots/images/` and check them.
3. Test: `./gradlew :ui:<feature>:testDebugUnitTest`

Record again only when you add or rename a state, or intend a visual change.
Recording overwrites the goldens with whatever renders, bugs included. Never
record just to make a failing test pass: open the diff in
`ui/<feature>/build/paparazzi/failures/` first. Commit goldens with the code that
changed them.

## Module setup

```kotlin
plugins {
  id("companion.android.library.ui")
  alias(libs.plugins.paparazzi)
}

dependencies {
  testImplementation(project(":core:test-util"))
}
```

## Preview file

```kotlin
@Composable
@CompanionAppPreview
private fun LoginPreview(
  @PreviewParameter(LoginParameterProvider::class) state: LoginState,
) {
  LoginScreen(state = state, onEmailChanged = {}, onLoginClicked = {})
}

class LoginParameterProvider : PreviewParameterProvider<LoginState> {
  override val values =
    sequenceOf(
      LoginState(),
      LoginState(email = "invalidEmail"),
      LoginState(email = "user@example.com"),
    )
}
```

- Preview the stateless screen composable, the one that takes state and callbacks.
  Pass empty lambdas. No ViewModel, injection or navigation.
- Annotate with `@CompanionAppPreview`, not `@Preview`. It gives a portrait and a
  landscape (800x400dp) preview, and its wrapper applies `CompanionAppTheme` and
  sets `LocalInspectionMode` to `true`. Do not wrap the content in the theme again.
- Feed states with `@PreviewParameter(<Feature>ParameterProvider::class)`. Do not
  write one preview function per state.
- The preview function is `private`. The provider is not, because the test uses it.

## State variants

The provider is the single list of states for both Android Studio and the test.
Be extensive: add a variant for every state that looks different.

- initial or empty state
- each branch in the composable (loading, content, error, `null` state)
- each validation result, such as valid and invalid input
- enabled and disabled controls, toggles on and off
- layout stress: long text, empty list, one item, many items

Use fixed, fake data (`user@example.com`): no current time, random values, network
data or real personal data. Do not add two states that render the same image.

## Test class

```kotlin
class LoginScreensKtTest : PaparazziScreenshotTest<LoginState>() {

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

- Extend `PaparazziScreenshotTest<S>`, where `S` is the state type. Do not declare
  your own `Paparazzi` rule or `@Test` methods: the base class captures every state
  in portrait and landscape on a Pixel 5. For another device, pass
  `portraitDevice` to its constructor.
- `states` comes from the provider. Never repeat the list in the test.
- `snapshotName` must return a **unique** snake_case name for each state. States
  with the same name share one file. Check this whenever you add a state: a long
  valid email would also be `valid_email` above and needs its own branch.
- `Content` calls the screen the same way the preview does. Do not add the theme,
  the base class applies it.

## Check before finishing

- Image count is number of states x 2. Fewer means two names collide.
- After renaming or removing a state, delete its old PNGs.
- `testDebugUnitTest` passes after recording.
