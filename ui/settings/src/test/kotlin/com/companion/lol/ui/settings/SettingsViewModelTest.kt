package com.companion.lol.ui.settings

import app.cash.turbine.test
import com.companion.lol.core.io.SyncWorkerDispatcher
import com.companion.lol.domain.model.UserSession
import com.companion.lol.domain.usecase.DeleteSession
import com.companion.lol.domain.usecase.ObserveSession
import com.companion.lol.domain.usecase.UpdateSession
import io.mockk.Called
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

private const val EMAIL = "test@example.com"

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
  private val sessions = MutableSharedFlow<UserSession>(replay = 1)
  private val observeSession: ObserveSession = mockk()
  private val updateSession: UpdateSession = mockk(relaxUnitFun = true)
  private val deleteSession: DeleteSession = mockk(relaxUnitFun = true)
  private val syncWorkerDispatcher: SyncWorkerDispatcher = mockk(relaxUnitFun = true)

  private val viewModel by lazy {
    SettingsViewModel(
      observeSession = observeSession,
      updateSession = updateSession,
      deleteSession = deleteSession,
      syncWorkerDispatcher = syncWorkerDispatcher,
    )
  }

  @Before
  fun setup() {
    Dispatchers.setMain(StandardTestDispatcher())
    every { observeSession() } returns sessions
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  // state
  @Test
  fun `WHEN viewModel is created THEN state is null`() = runTest {
    viewModel.state.test { assertNull(awaitItem()) }
  }

  @Test
  fun `WHEN an authenticated session is emitted THEN state holds its values`() = runTest {
    viewModel.state.test {
      skipItems(1)

      sessions.emit(UserSession.Authenticated(emailAddress = EMAIL, autoSync = true))

      assertEquals(SettingsState(emailAddress = EMAIL, autoSync = true), awaitItem())
    }
  }

  @Test
  fun `GIVEN an authenticated session WHEN a logged out session is emitted THEN state is unchanged`() =
    runTest {
      sessions.emit(UserSession.Authenticated(emailAddress = EMAIL, autoSync = true))

      viewModel.state.test {
        skipItems(1)
        assertEquals(SettingsState(emailAddress = EMAIL, autoSync = true), awaitItem())

        sessions.emit(UserSession.LoggedOut)
        advanceUntilIdle()

        expectNoEvents()
      }
    }

  // onAutoSyncChanged
  @Test
  fun `WHEN auto sync is enabled THEN session is updated with auto sync on`() = runTest {
    viewModel.onAutoSyncChanged(true)
    advanceUntilIdle()

    coVerify(exactly = 1) { updateSession(autoSync = true) }
  }

  @Test
  fun `WHEN auto sync is enabled THEN periodic sync is scheduled once`() = runTest {
    viewModel.onAutoSyncChanged(true)
    advanceUntilIdle()

    verify(exactly = 1) { syncWorkerDispatcher.schedulePeriodicSync() }
    verify(exactly = 0) { syncWorkerDispatcher.cancelPeriodicSync() }
  }

  @Test
  fun `WHEN auto sync is disabled THEN session is updated with auto sync off`() = runTest {
    viewModel.onAutoSyncChanged(false)
    advanceUntilIdle()

    coVerify(exactly = 1) { updateSession(autoSync = false) }
  }

  @Test
  fun `WHEN auto sync is disabled THEN periodic sync is cancelled once`() = runTest {
    viewModel.onAutoSyncChanged(false)
    advanceUntilIdle()

    verify(exactly = 1) { syncWorkerDispatcher.cancelPeriodicSync() }
    verify(exactly = 0) { syncWorkerDispatcher.schedulePeriodicSync() }
  }

  // onLogoutClicked
  @Test
  fun `WHEN logout is clicked THEN session is deleted once`() = runTest {
    viewModel.onLogoutClicked()
    advanceUntilIdle()

    coVerify(exactly = 1) { deleteSession() }
  }

  @Test
  fun `WHEN logout is clicked THEN periodic sync is cancelled once`() = runTest {
    viewModel.onLogoutClicked()
    advanceUntilIdle()

    verify(exactly = 1) { syncWorkerDispatcher.cancelPeriodicSync() }
  }

  @Test
  fun `WHEN viewModel is created THEN session and sync are untouched`() = runTest {
    viewModel
    advanceUntilIdle()

    verify { listOf(updateSession, deleteSession, syncWorkerDispatcher) wasNot Called }
  }
}
