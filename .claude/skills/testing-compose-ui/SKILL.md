---
name: compose-ui
description: Jetpack Compose UI testing standards for this project (Robolectric, ComposeUiTest base class, RobolectricUtils strings, stateless screen, GIVEN/WHEN/THEN names). Use whenever writing, editing or reviewing a Compose UI test, or testing clicks, text input, keyboard actions or what a screen displays.
---

# Compose UI test standards

Applies to Compose UI tests: what a screen shows for a state, and which callbacks
user actions call. They run on the JVM with Robolectric, no device needed. Visual
appearance belongs to screenshot tests, and logic (validation, state changes) to
ViewModel tests.

## Module setup

`ui/login/build.gradle.kts` is the reference. A module needs all of this:

```kotlin
android {
  testOptions {
    unitTests {
      // Robolectric needs the merged resources to resolve stringResource()
      isIncludeAndroidResources = true
      // Robolectric and Paparazzi can't share a JVM, so every test class gets its own
      all { it.forkEvery = 1 }
    }
  }
}

dependencies {
  testImplementation(project(":core:test-util"))
  testImplementation(libs.robolectric)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
}
```

`core:test-util` already exposes MockK and JUnit, do not add them again.

- File: `ui/<feature>/src/test/kotlin/<package of the screen>/<Screen>Test.kt`.
- Run: `./gradlew :ui:<feature>:testDebugUnitTest`

## Test class

- Annotate with `@RunWith(RobolectricTestRunner::class)`.
- Extend `ComposeUiTest`. It owns `composeTestRule`, and its `setScreen { }` applies
  `CompanionAppTheme`. Do not declare your own rule or wrap the theme again.
- Test the stateless screen composable, the one that takes state and callbacks. No
  ViewModel, Hilt or navigation.
- Add one private `setScreen(...)` helper whose parameters are only what the tests
  vary. It builds the state and records the callbacks.
- Record callbacks in class properties: a counter for `() -> Unit`, a list for
  callbacks with an argument.

## Test names

`WHEN <action> THEN <result>`, in backticks. Prefix `GIVEN <starting state>` only
when that state changes the result. The name must match the assertions: "called
once" asserts a count of one, not a boolean.

## Finding nodes

- Read text with `RobolectricUtils.getString(R.string.x)`. Never hardcode UI copy.
  Test data such as an email address is a literal.
- Prefer what the user perceives: text, then content description, then semantics
  (`hasSetTextAction()`, only while the screen has one text field).
- Add `Modifier.testTag` only when none of those identifies the node.

## Assertions

- Assert both sides of a condition: `assertIsDisplayed` when shown,
  `assertDoesNotExist` when not. Same for `assertIsEnabled` / `assertIsNotEnabled`.
- A "not called" test only means something next to a "called once" test for the same
  action.
- Assert callback arguments with `assertEquals` on the whole list, which also checks
  the call count.
- The state is fixed, so typing does not change what the screen shows. Assert the
  value passed to the callback, not the field text.
- The default Robolectric screen is small and portrait. For scrollable content, call
  `performScrollTo()` before asserting or clicking.

## Coverage

Cover:

- each branch in the composable (initial, error, loading, content, empty)
- each enabled and disabled control
- each callback, through every way of triggering it (button and keyboard action)

Do not assert colors, sizes or positions. One behavior per test, with arrange, act
and assert separated by blank lines.

## Example

```kotlin
private const val VALID_EMAIL = "test@example.com"

@RunWith(RobolectricTestRunner::class)
class LoginScreenTest : ComposeUiTest() {
  private val continueButton = RobolectricUtils.getString(R.string.login_continue)

  private val changedEmails = mutableListOf<String>()
  private var loginClicks = 0

  private fun setScreen(email: String) {
    setScreen {
      LoginScreen(
        state = LoginState(email = email),
        onEmailChanged = { changedEmails += it },
        onLoginClicked = { loginClicks++ },
      )
    }
  }

  @Test
  fun `GIVEN a valid email WHEN Continue is clicked THEN onLoginClicked is called once`() {
    setScreen(email = VALID_EMAIL)

    composeTestRule.onNodeWithText(continueButton).performClick()

    assertEquals(1, loginClicks)
  }

  @Test
  fun `WHEN text is typed in the email field THEN onEmailChanged receives it`() {
    setScreen(email = "")

    composeTestRule.onNode(hasSetTextAction()).performTextInput(VALID_EMAIL)

    assertEquals(listOf(VALID_EMAIL), changedEmails)
  }
}
```
