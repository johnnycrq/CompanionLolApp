---
name: viewmodel
description: Testing standards for ViewModel unit tests in this project (WHEN/THEN names with optional GIVEN, MockK, StandardTestDispatcher, Turbine). Use whenever writing, editing or reviewing a ViewModel test.
---

# ViewModel unit test standards

Applies to ViewModel unit tests only. Screenshot, Compose UI, database and other
tests are out of scope.

Apply these rules to new tests and to tests you edit. Some existing tests predate
them, so do not copy a pattern from another test if it conflicts with this file.

## Setup

- File: `ui/<feature>/src/test/kotlin/<package of the ViewModel>/<ViewModel>Test.kt`.
- Libraries: JUnit 4, MockK, `kotlinx-coroutines-test`, Turbine. The module needs
  `testImplementation(libs.mockk)`.
- Run: `./gradlew :ui:<feature>:testDebugUnitTest`

## Test names

Test names are `WHEN <action> THEN <result>`, in backticks. Prefix
`GIVEN <starting state>` only when that state changes the result, and set it up in
the test. Never use filler such as "GIVEN a view model" or "GIVEN default state".
The name must match what the test asserts: if it says "twice", the assertion must
expect two.

## Test doubles

- Use MockK only. Do not write new hand-written fakes.
- Use `mockk(relaxUnitFun = true)` for dependencies whose `Unit` functions need no
  stubbing.
- Stub an observed flow with a `MutableSharedFlow(replay = 1)` or a
  `MutableStateFlow` held by the test class, and emit from the test.
- Declare mocks as properties of the test class.
- Create the ViewModel `by lazy`, so that it is built after `Dispatchers.setMain`
  and after any stubbing its `init` block depends on.

## Coroutines and state

- `Dispatchers.setMain(StandardTestDispatcher())` in `@Before`,
  `Dispatchers.resetMain()` in `@After`.
- Wrap each test in `runTest`.
- Assert state through Turbine (`viewModel.state.test { }`), not `state.value`.
- Call `advanceUntilIdle()` after an action that launches a coroutine and before
  verifying. Without it the coroutine has not run, and a `wasNot Called` check
  passes even when the code is wrong.

## Verification

- Verify with `coVerify(exactly = n)` or `verify(exactly = n)`, passing the real
  argument values rather than `any()`.
- For no interaction, use `wasNot Called`.
- `confirmVerified` is not required.

## Coverage

Cover:

- the initial state
- every public function
- success and failure paths

Add an edge case only when the code under test has a branch for it. Do not add a
test that repeats what another test already asserts.

## Layout

- One behavior per test.
- Separate arrange, act and assert with blank lines.
- Group tests with a comment naming the function under test.
- Put repeated literals in `private const val` at the top of the file.

## Example

```kotlin
private const val EMAIL = "test@example.com"

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
  private val updateSession: UpdateSession = mockk(relaxUnitFun = true)

  private val viewModel by lazy {
    LoginViewModel(updateSession = updateSession, savedStateHandle = SavedStateHandle())
  }

  @Before
  fun setup() {
    Dispatchers.setMain(StandardTestDispatcher())
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  // onEmailChanged
  @Test
  fun `WHEN email has surrounding spaces THEN state holds the trimmed email`() =
    runTest {
      viewModel.state.test {
        skipItems(1)

        viewModel.onEmailChanged("  $EMAIL  ")

        assertEquals(LoginState(EMAIL), awaitItem())
      }
    }

  // onLoginClicked
  @Test
  fun `GIVEN a valid email WHEN login is clicked twice THEN session is updated once`() = runTest {
    viewModel.onEmailChanged(EMAIL)

    viewModel.onLoginClicked()
    viewModel.onLoginClicked()
    advanceUntilIdle()

    coVerify(exactly = 1) { updateSession(emailAddress = EMAIL, autoSync = false) }
  }

  @Test
  fun `GIVEN no email WHEN login is clicked THEN session is not updated`() = runTest {
    viewModel.onLoginClicked()
    advanceUntilIdle()

    verify { updateSession wasNot Called }
  }
}
```
