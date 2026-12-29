package com.companion.lol.ui.champion

import app.cash.turbine.test
import com.companion.lol.core.model.ChampionId
import com.companion.lol.core.model.DdragonImage
import com.companion.lol.core.model.GridSize
import com.companion.lol.core.model.PartyType
import com.companion.lol.core.model.SortOrder
import com.companion.lol.core.ui.navigation.Navigator
import com.companion.lol.domain.model.Champion
import com.companion.lol.domain.model.UserSettings
import com.companion.lol.domain.usecase.DeleteFavorites
import com.companion.lol.domain.usecase.ObserveChampion
import com.companion.lol.domain.usecase.ObserveSettings
import com.companion.lol.domain.usecase.RefreshChampion
import com.companion.lol.domain.usecase.UpdateSettings
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private val AHRI = champion(id = 1, name = "Ahri", isFavorite = false)
private val ZED = champion(id = 2, name = "Zed", isFavorite = true)

private fun champion(id: Int, name: String, isFavorite: Boolean) =
  Champion(
    id = ChampionId(id),
    name = name,
    keyName = name,
    title = name,
    squareImage = DdragonImage.Square(imageUrl = ""),
    partyType = PartyType.NONE,
    isFavorite = isFavorite,
  )

@OptIn(ExperimentalCoroutinesApi::class)
class ChampionViewModelTest {
  private val champions = MutableSharedFlow<List<Champion>>(replay = 1)
  private val settings = MutableSharedFlow<UserSettings>(replay = 1)

  private val refreshChampion: RefreshChampion = mockk {
    coEvery { this@mockk.invoke(any()) } returns true
  }
  private val updateSettings: UpdateSettings = mockk(relaxUnitFun = true)
  private val deleteFavorites: DeleteFavorites = mockk(relaxUnitFun = true)
  private val observeChampion: ObserveChampion = mockk {
    every { this@mockk.invoke() } returns champions
  }
  private val observeSettings: ObserveSettings = mockk {
    every { this@mockk.invoke() } returns settings
  }
  private val navigator: Navigator = mockk(relaxUnitFun = true)

  private val viewModel by lazy {
    ChampionViewModel(
      refreshChampions = refreshChampion,
      updateSettings = updateSettings,
      deleteFavorites = deleteFavorites,
      observeChampions = observeChampion,
      navigator = navigator,
      observeSettings = observeSettings,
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
  fun `WHEN view model is created THEN state is the refreshing default`() = runTest {
    viewModel.state.test { assertEquals(ChampionState(), awaitItem()) }
  }

  @Test
  fun `WHEN view model is created THEN champions are refreshed without forcing`() = runTest {
    startViewModel()

    coVerify(exactly = 1) { refreshChampion(false) }
  }

  @Test
  fun `WHEN the initial refresh succeeds THEN state is not refreshing and shows no error`() =
    runTest {
      emitData(champions = emptyList())

      viewModel.state.test {
        advanceUntilIdle()
        val state = expectMostRecentItem()

        assertFalse(state.isRefreshing)
        assertFalse(state.showError)
      }
    }

  @Test
  fun `GIVEN no champions WHEN refresh fails THEN state shows the error`() = runTest {
    coEvery { refreshChampion(false) } returns false
    emitData(champions = emptyList())

    viewModel.state.test {
      advanceUntilIdle()
      val state = expectMostRecentItem()

      assertFalse(state.isRefreshing)
      assertTrue(state.showError)
    }
  }

  @Test
  fun `GIVEN cached champions WHEN refresh fails THEN state shows no error`() = runTest {
    coEvery { refreshChampion(false) } returns false
    emitData(champions = listOf(AHRI))

    viewModel.state.test {
      advanceUntilIdle()

      assertFalse(expectMostRecentItem().showError)
    }
  }

  // state
  @Test
  fun `WHEN sort order is ascending THEN champions are sorted by name`() = runTest {
    emitData(champions = listOf(ZED, AHRI), sortOrder = SortOrder.ASC)

    viewModel.state.test {
      advanceUntilIdle()

      assertEquals(listOf(AHRI, ZED), expectMostRecentItem().champions)
    }
  }

  @Test
  fun `WHEN sort order is favorites THEN favorite champions come first`() = runTest {
    emitData(champions = listOf(AHRI, ZED), sortOrder = SortOrder.FAVORITES)

    viewModel.state.test {
      advanceUntilIdle()

      assertEquals(listOf(ZED, AHRI), expectMostRecentItem().champions)
    }
  }

  @Test
  fun `WHEN settings are emitted THEN state holds the grid size and sort order`() = runTest {
    emitData(gridSize = GridSize.LARGE, sortOrder = SortOrder.FAVORITES)

    viewModel.state.test {
      advanceUntilIdle()
      val state = expectMostRecentItem()

      assertEquals(GridSize.LARGE, state.gridSize)
      assertEquals(SortOrder.FAVORITES, state.sortOrder)
    }
  }

  // onRefresh
  @Test
  fun `WHEN refresh is requested THEN champions are force refreshed`() = runTest {
    startViewModel()

    viewModel.onRefresh()
    advanceUntilIdle()

    coVerify(exactly = 1) { refreshChampion(true) }
  }

  @Test
  fun `GIVEN a refresh in progress WHEN refresh is requested THEN state is refreshing`() = runTest {
    coEvery { refreshChampion(true) } coAnswers { awaitCancellation() }
    emitData()

    viewModel.state.test {
      advanceUntilIdle()
      assertFalse(expectMostRecentItem().isRefreshing)

      viewModel.onRefresh()
      advanceUntilIdle()

      assertTrue(expectMostRecentItem().isRefreshing)
    }
  }

  // onRetry
  @Test
  fun `GIVEN a failed refresh WHEN retry succeeds THEN the error is cleared`() = runTest {
    coEvery { refreshChampion(false) } returns false
    emitData(champions = emptyList())

    viewModel.state.test {
      advanceUntilIdle()
      assertTrue(expectMostRecentItem().showError)

      viewModel.onRetry()
      advanceUntilIdle()

      assertFalse(expectMostRecentItem().showError)
      coVerify(exactly = 1) { refreshChampion(true) }
    }
  }

  // changeGridSize
  @Test
  fun `GIVEN the largest grid size WHEN grid size is changed THEN it wraps to the smallest`() =
    runTest {
      emitData(gridSize = GridSize.LARGE)
      startViewModel()

      viewModel.changeGridSize()
      advanceUntilIdle()

      coVerify(exactly = 1) { updateSettings(gridSize = GridSize.SMALL) }
    }

  @Test
  fun `GIVEN a medium grid size WHEN grid size is changed THEN the large size is saved`() =
    runTest {
      emitData(gridSize = GridSize.MEDIUM)
      startViewModel()

      viewModel.changeGridSize()
      advanceUntilIdle()

      coVerify(exactly = 1) { updateSettings(gridSize = GridSize.LARGE) }
    }

  // onSortMenuItemClicked
  @Test
  fun `GIVEN ascending order WHEN sort is clicked THEN favorites order is saved`() = runTest {
    emitData(sortOrder = SortOrder.ASC)
    startViewModel()

    viewModel.onSortMenuItemClicked()
    advanceUntilIdle()

    coVerify(exactly = 1) { updateSettings(sortOrder = SortOrder.FAVORITES) }
  }

  @Test
  fun `GIVEN favorites order WHEN sort is clicked THEN ascending order is saved`() = runTest {
    emitData(sortOrder = SortOrder.FAVORITES)
    startViewModel()

    viewModel.onSortMenuItemClicked()
    advanceUntilIdle()

    coVerify(exactly = 1) { updateSettings(sortOrder = SortOrder.ASC) }
  }

  // onFavoritesClearClicked
  @Test
  fun `WHEN clear favorites is clicked THEN favorites are deleted`() = runTest {
    viewModel.onFavoritesClearClicked()
    advanceUntilIdle()

    coVerify(exactly = 1) { deleteFavorites() }
  }

  // onCardClick
  @Test
  fun `WHEN a card is clicked THEN champion details are opened`() = runTest {
    viewModel.onCardClick(AHRI.id)

    verify(exactly = 1) { navigator.navigateToChampionDetails(AHRI.id) }
  }

  private fun TestScope.startViewModel() {
    viewModel
    advanceUntilIdle()
  }

  private fun emitData(
    champions: List<Champion> = listOf(AHRI),
    gridSize: GridSize = GridSize.MEDIUM,
    sortOrder: SortOrder = SortOrder.ASC,
  ) {
    this.champions.tryEmit(champions)
    settings.tryEmit(UserSettings(championGridSize = gridSize, championSortOrder = sortOrder))
  }
}
