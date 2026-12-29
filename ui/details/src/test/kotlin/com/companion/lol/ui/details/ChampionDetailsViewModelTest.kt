package com.companion.lol.ui.details

import app.cash.turbine.test
import com.companion.lol.core.model.ChampionId
import com.companion.lol.core.model.DdragonImage
import com.companion.lol.core.model.PartyType
import com.companion.lol.core.ui.MessagePoster
import com.companion.lol.core.ui.UiError
import com.companion.lol.core.ui.navigation.BackStack
import com.companion.lol.domain.model.Champion
import com.companion.lol.domain.model.ChampionDetails
import com.companion.lol.domain.model.ChampionWithDetails
import com.companion.lol.domain.usecase.ObserveChampionDetails
import com.companion.lol.domain.usecase.RefreshChampionDetails
import com.companion.lol.domain.usecase.UpdateFavorites
import io.mockk.Called
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

private val CHAMPION_ID = ChampionId(1)

private val CHAMPION =
  Champion(
    id = CHAMPION_ID,
    name = "Ahri",
    keyName = "Ahri",
    title = "the Nine-Tailed Fox",
    squareImage = DdragonImage.Square(imageUrl = ""),
    partyType = PartyType.NONE,
    isFavorite = false,
  )

private val DETAILS =
  ChampionDetails(lore = "lore", blurb = "blurb", tags = emptyList(), skins = emptyList())

@OptIn(ExperimentalCoroutinesApi::class)
class ChampionDetailsViewModelTest {
  private val championDetails = MutableSharedFlow<ChampionWithDetails>(replay = 1)

  private val messagePoster: MessagePoster = mockk(relaxUnitFun = true)
  private val backStack: BackStack = mockk { every { goBack() } returns true }
  private val refreshChampionDetails: RefreshChampionDetails = mockk {
    coEvery {
      this@mockk.invoke(retry = 2, retryDelay = 2.seconds, championId = CHAMPION_ID)
    } returns true
  }
  private val observeChampionDetails: ObserveChampionDetails = mockk {
    every { this@mockk.invoke(championId = CHAMPION_ID) } returns championDetails
  }
  private val updateFavorites: UpdateFavorites = mockk(relaxUnitFun = true)

  private val viewModel by lazy {
    ChampionDetailsViewModel(
      championId = CHAMPION_ID,
      messagePoster = messagePoster,
      backStack = backStack,
      refreshChampionDetails = refreshChampionDetails,
      observeChampionDetails = observeChampionDetails,
      updateFavorites = updateFavorites,
    )
  }

  @Before
  fun setup() {
    Dispatchers.setMain(StandardTestDispatcher())
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  // init
  @Test
  fun `WHEN view model is created THEN state holds only the champion id`() = runTest {
    viewModel.state.test {
      assertEquals(ChampionDetailsState(championId = CHAMPION_ID), awaitItem())
    }
  }

  @Test
  fun `WHEN view model is created THEN details are refreshed with two retries`() = runTest {
    startViewModel()

    coVerify(exactly = 1) {
      refreshChampionDetails(retry = 2, retryDelay = 2.seconds, championId = CHAMPION_ID)
    }
  }

  @Test
  fun `WHEN the refresh succeeds THEN no error is posted and the screen stays open`() = runTest {
    startViewModel()

    verify { messagePoster wasNot Called }
    verify { backStack wasNot Called }
  }

  @Test
  fun `GIVEN no data WHEN the refresh fails THEN an error is posted and the screen is closed`() =
    runTest {
      givenRefreshFails()

      startViewModel()

      verifyErrorPostedAndScreenClosed()
    }

  @Test
  fun `GIVEN a champion without details WHEN the refresh fails THEN an error is posted and the screen is closed`() =
    runTest {
      givenRefreshFails()
      emit(champion = CHAMPION, details = null)

      startViewModel()

      verifyErrorPostedAndScreenClosed()
    }

  @Test
  fun `GIVEN cached data WHEN the refresh fails THEN no error is posted and the screen stays open`() =
    runTest {
      givenRefreshFails()
      emit(champion = CHAMPION, details = DETAILS)

      startViewModel()

      verify { messagePoster wasNot Called }
      verify { backStack wasNot Called }
    }

  // state
  @Test
  fun `WHEN champion details are emitted THEN state holds the champion and details`() = runTest {
    viewModel.state.test {
      skipItems(1)

      emit(champion = CHAMPION, details = DETAILS)

      assertEquals(ChampionDetailsState(CHAMPION_ID, CHAMPION, DETAILS), awaitItem())
    }
  }

  // onFavoritesClicked
  @Test
  fun `GIVEN a champion that is not a favorite WHEN favorites is clicked THEN it is added`() =
    runTest {
      emit(champion = CHAMPION)
      startViewModel()

      viewModel.onFavoritesClicked()
      advanceUntilIdle()

      coVerify(exactly = 1) { updateFavorites(championId = CHAMPION_ID, isFavorite = true) }
    }

  @Test
  fun `GIVEN a favorite champion WHEN favorites is clicked THEN it is removed`() = runTest {
    emit(champion = CHAMPION.copy(isFavorite = true))
    startViewModel()

    viewModel.onFavoritesClicked()
    advanceUntilIdle()

    coVerify(exactly = 1) { updateFavorites(championId = CHAMPION_ID, isFavorite = false) }
  }

  @Test
  fun `GIVEN no champion WHEN favorites is clicked THEN favorites are not updated`() = runTest {
    startViewModel()

    viewModel.onFavoritesClicked()
    advanceUntilIdle()

    verify { updateFavorites wasNot Called }
  }

  private fun TestScope.startViewModel() {
    viewModel
    advanceUntilIdle()
  }

  private fun givenRefreshFails() {
    coEvery {
      refreshChampionDetails(retry = 2, retryDelay = 2.seconds, championId = CHAMPION_ID)
    } returns false
  }

  private fun emit(champion: Champion? = null, details: ChampionDetails? = null) {
    championDetails.tryEmit(ChampionWithDetails(champion = champion, details = details))
  }

  private fun verifyErrorPostedAndScreenClosed() {
    verify(exactly = 1) {
      messagePoster.postMessage(
        UiError.Resource(resourceId = R.string.champion_details_error_load),
      )
    }
    verify(exactly = 1) { backStack.goBack() }
  }
}
