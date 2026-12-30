package com.companion.lol.ui.champion

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import com.companion.lol.core.model.ChampionId
import com.companion.lol.core.model.DdragonImage
import com.companion.lol.core.model.PartyType
import com.companion.lol.core.model.SortOrder
import com.companion.lol.core.testutil.ComposeUiTest
import com.companion.lol.core.testutil.RobolectricUtils
import com.companion.lol.core.ui.preview.championColorCacheForPreview
import com.companion.lol.domain.model.Champion
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val LANDSCAPE = "w640dp-h360dp-land"

private const val FIRST_NAME = "Annie"
private const val SECOND_NAME = "Bard"

private const val PULL_DISTANCE_PX = 1000f

private val champions =
  listOf(FIRST_NAME, SECOND_NAME).mapIndexed { index, name ->
    Champion(
      id = ChampionId(index),
      name = name,
      keyName = name,
      title = "",
      squareImage = DdragonImage.Square(imageUrl = ""),
      partyType = PartyType.NONE,
      isFavorite = false,
    )
  }

@RunWith(RobolectricTestRunner::class)
class ChampionScreenTest : ComposeUiTest() {
  private val title = RobolectricUtils.getString(R.string.champion)
  private val menuButton = RobolectricUtils.getString(R.string.champion_more_options)
  private val gridSizeItem = RobolectricUtils.getString(R.string.champion_grid_count)
  private val sortFavoritesItem = RobolectricUtils.getString(R.string.champion_sort_favorites)
  private val sortAlphabeticallyItem =
    RobolectricUtils.getString(R.string.champion_sort_alphabetically)
  private val clearFavoritesItem = RobolectricUtils.getString(R.string.champion_clear_favorites)
  private val errorTitle = RobolectricUtils.getString(R.string.sync_error_title)
  private val errorDescription = RobolectricUtils.getString(R.string.sync_error_description)
  private val retryButton = RobolectricUtils.getString(R.string.sync_error_retry_button)

  private val clickedCards = mutableListOf<ChampionId>()
  private var gridSizeClicks = 0
  private var sortClicks = 0
  private var clearFavoritesClicks = 0
  private var refreshes = 0
  private var retries = 0

  private fun setScreen(
    champions: List<Champion> = emptyList(),
    sortOrder: SortOrder = SortOrder.ASC,
    isRefreshing: Boolean = false,
    hasError: Boolean = false,
  ) {
    val state =
      ChampionState(
        champions = champions,
        sortOrder = sortOrder,
        refreshState = ChampionRefreshState(refreshing = isRefreshing, hasError = hasError),
      )

    setScreen {
      CompositionLocalProvider(championColorCacheForPreview()) {
        ChampionListScreen(
          state = state,
          onCardClick = { clickedCards += it },
          onGridSizeItemMenuClicked = { gridSizeClicks++ },
          onSortMenuItemClicked = { sortClicks++ },
          onFavoritesClearClicked = { clearFavoritesClicks++ },
          onRefresh = { refreshes++ },
          onRetry = { retries++ },
        )
      }
    }
  }

  private fun openMenu() {
    composeTestRule.onNodeWithContentDescription(menuButton).performClick()
  }

  private fun pullDown() {
    // starts on a card, a swipe over the whole screen would start on the toolbar
    composeTestRule.onNodeWithText(FIRST_NAME).performTouchInput {
      swipeDown(startY = centerY, endY = centerY + PULL_DISTANCE_PX)
    }
  }

  @Test
  fun `GIVEN champions WHEN the screen is shown THEN the title and champions are displayed`() {
    setScreen(champions = champions)

    composeTestRule.onNodeWithText(title).assertIsDisplayed()
    composeTestRule.onNodeWithText(FIRST_NAME).assertIsDisplayed()
    composeTestRule.onNodeWithText(SECOND_NAME).assertIsDisplayed()
    composeTestRule.onNodeWithText(errorTitle).assertDoesNotExist()
    composeTestRule.onNodeWithText(retryButton).assertDoesNotExist()
  }

  @Test
  fun `GIVEN no champions WHEN the screen is shown THEN no champion or error is displayed`() {
    setScreen()

    composeTestRule.onNodeWithText(title).assertIsDisplayed()
    composeTestRule.onNodeWithText(FIRST_NAME).assertDoesNotExist()
    composeTestRule.onNodeWithText(errorTitle).assertDoesNotExist()
    composeTestRule.onNodeWithText(retryButton).assertDoesNotExist()
  }

  @Test
  fun `GIVEN a failed sync WHEN the screen is shown THEN the error is displayed`() {
    setScreen(hasError = true)

    composeTestRule.onNodeWithText(errorTitle).assertIsDisplayed()
    composeTestRule.onNodeWithText(errorDescription).assertIsDisplayed()
    composeTestRule.onNodeWithText(retryButton).assertIsDisplayed()
    composeTestRule.onNode(hasScrollAction()).assertDoesNotExist()
  }

  @Test
  fun `GIVEN a failed sync WHEN Retry is clicked THEN onRetry is called once`() {
    setScreen(hasError = true)

    composeTestRule.onNodeWithText(retryButton).performClick()

    assertEquals(1, retries)
  }

  @Test
  fun `WHEN a champion card is clicked THEN onCardClick receives its id`() {
    setScreen(champions = champions)

    composeTestRule.onNodeWithText(SECOND_NAME).performClick()

    assertEquals(listOf(champions[1].id), clickedCards)
  }

  @Test
  fun `WHEN the screen is shown THEN the menu is closed`() {
    setScreen(champions = champions)

    composeTestRule.onNodeWithText(gridSizeItem).assertDoesNotExist()
    composeTestRule.onNodeWithText(clearFavoritesItem).assertDoesNotExist()
  }

  @Test
  fun `GIVEN alphabetical order WHEN the menu is opened THEN Sort by Favorites is offered`() {
    setScreen(sortOrder = SortOrder.ASC)

    openMenu()

    composeTestRule.onNodeWithText(gridSizeItem).assertIsDisplayed()
    composeTestRule.onNodeWithText(sortFavoritesItem).assertIsDisplayed()
    composeTestRule.onNodeWithText(sortAlphabeticallyItem).assertDoesNotExist()
    composeTestRule.onNodeWithText(clearFavoritesItem).assertIsDisplayed()
  }

  @Test
  fun `GIVEN favorites order WHEN the menu is opened THEN Sort Alphabetically is offered`() {
    setScreen(sortOrder = SortOrder.FAVORITES)

    openMenu()

    composeTestRule.onNodeWithText(sortAlphabeticallyItem).assertIsDisplayed()
    composeTestRule.onNodeWithText(sortFavoritesItem).assertDoesNotExist()
  }

  @Test
  fun `WHEN the grid size item is clicked THEN its callback is called once and the menu closes`() {
    setScreen(champions = champions)
    openMenu()

    composeTestRule.onNodeWithText(gridSizeItem).performClick()

    assertEquals(1, gridSizeClicks)
    composeTestRule.onNodeWithText(gridSizeItem).assertDoesNotExist()
  }

  @Test
  fun `GIVEN alphabetical order WHEN the sort item is clicked THEN its callback is called once and the menu closes`() {
    setScreen(sortOrder = SortOrder.ASC)
    openMenu()

    composeTestRule.onNodeWithText(sortFavoritesItem).performClick()

    assertEquals(1, sortClicks)
    composeTestRule.onNodeWithText(sortFavoritesItem).assertDoesNotExist()
  }

  @Test
  fun `GIVEN favorites order WHEN the sort item is clicked THEN its callback is called once`() {
    setScreen(sortOrder = SortOrder.FAVORITES)
    openMenu()

    composeTestRule.onNodeWithText(sortAlphabeticallyItem).performClick()

    assertEquals(1, sortClicks)
  }

  @Test
  fun `WHEN Clear Favorites is clicked THEN its callback is called once and the menu closes`() {
    setScreen(champions = champions)
    openMenu()

    composeTestRule.onNodeWithText(clearFavoritesItem).performClick()

    assertEquals(1, clearFavoritesClicks)
    composeTestRule.onNodeWithText(clearFavoritesItem).assertDoesNotExist()
  }

  @Test
  fun `WHEN the list is pulled down THEN onRefresh is called once`() {
    setScreen(champions = champions)

    pullDown()

    assertEquals(1, refreshes)
  }

  @Test
  fun `GIVEN a refresh in progress WHEN the list is pulled down THEN onRefresh is not called`() {
    setScreen(champions = champions, isRefreshing = true)

    pullDown()

    assertEquals(0, refreshes)
  }

  @Test
  fun `GIVEN no refresh in progress WHEN the screen is shown THEN the list can be scrolled`() {
    setScreen(champions = champions)

    composeTestRule.onNode(hasScrollAction()).assertExists()
  }

  @Test
  fun `GIVEN a refresh in progress WHEN the screen is shown THEN the list cannot be scrolled`() {
    setScreen(champions = champions, isRefreshing = true)

    composeTestRule.onNodeWithText(FIRST_NAME).assertIsDisplayed()
    composeTestRule.onNode(hasScrollAction()).assertDoesNotExist()
  }

  @Test
  @Config(qualifiers = LANDSCAPE)
  fun `GIVEN landscape WHEN the screen is shown THEN only the champions are displayed`() {
    setScreen(champions = champions)

    composeTestRule.onNodeWithText(FIRST_NAME).assertIsDisplayed()
    composeTestRule.onNodeWithText(title).assertDoesNotExist()
    composeTestRule.onNodeWithContentDescription(menuButton).assertDoesNotExist()
  }

  @Test
  @Config(qualifiers = LANDSCAPE)
  fun `GIVEN landscape WHEN the list is pulled down THEN onRefresh is not called`() {
    setScreen(champions = champions)

    pullDown()

    assertEquals(0, refreshes)
  }
}
