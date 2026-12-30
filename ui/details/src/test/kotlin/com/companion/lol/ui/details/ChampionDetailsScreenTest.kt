package com.companion.lol.ui.details

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.companion.lol.core.model.ChampionId
import com.companion.lol.core.model.ChampionTag
import com.companion.lol.core.model.DdragonImage
import com.companion.lol.core.model.PartyType
import com.companion.lol.core.testutil.ComposeUiTest
import com.companion.lol.core.testutil.RobolectricUtils
import com.companion.lol.core.ui.preview.championColorCacheForPreview
import com.companion.lol.domain.model.Champion
import com.companion.lol.domain.model.ChampionDetails
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val LANDSCAPE = "w640dp-h360dp-land"

private const val NAME = "Bard"
private const val TITLE = "the Wandering Caretaker"
private const val LORE = "A traveler from beyond the stars."
private const val SKIN_NAME = "Elderwood Bard"
private val LONG_LORE = List(100) { LORE }.joinToString("\n\n")

private val championId = ChampionId(1)

private val champion =
  Champion(
    id = championId,
    name = NAME,
    keyName = NAME,
    title = TITLE,
    squareImage = DdragonImage.Square(imageUrl = ""),
    partyType = PartyType.MANA,
    isFavorite = false,
  )

private val details =
  ChampionDetails(
    lore = LORE,
    blurb = "",
    tags = listOf(ChampionTag.SUPPORT, ChampionTag.MAGE),
    skins = emptyList(),
  )

@RunWith(RobolectricTestRunner::class)
class ChampionDetailsScreenTest : ComposeUiTest() {
  private val partyTypeHeader = RobolectricUtils.getString(R.string.champion_details_party_type)
  private val classHeader = RobolectricUtils.getString(R.string.champion_details_class)
  private val loreHeader = RobolectricUtils.getString(R.string.champion_details_lore)
  private val skinPrefix = RobolectricUtils.getString(R.string.champion_skin_prefix)
  private val noSkin = RobolectricUtils.getString(R.string.champion_skin_unavailable)
  private val addFavoriteButton = RobolectricUtils.getString(R.string.champion_details_add_favorite)
  private val removeFavoriteButton =
    RobolectricUtils.getString(R.string.champion_details_remove_favorite)
  private val nextSkinButton = RobolectricUtils.getString(R.string.champion_details_next_skin)

  private val progressIndicator = hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)

  private var favoriteClicks = 0
  private var skinToggles = 0

  private fun setScreen(
    champion: Champion? = null,
    details: ChampionDetails? = null,
    skinName: String? = null,
  ) {
    val state = ChampionDetailsState(championId, champion, details)
    val skinsProvider =
      object : ChampionSkinProvider {
        override val image = skinName?.let { DdragonImage.Skin(skinName = it, imageUrl = "") }

        override fun toggleSkin() {
          skinToggles++
        }
      }

    setScreen {
      CompositionLocalProvider(championColorCacheForPreview()) {
        ChampionDetailsScreen(
          state = state,
          skinsProvider = skinsProvider,
          onFavoritesClicked = { favoriteClicks++ },
        )
      }
    }
  }

  private fun swipeContentUp() {
    composeTestRule.onNode(hasScrollAction()).performTouchInput { swipeUp() }
  }

  private fun assertContentDisplayed() {
    composeTestRule.onNodeWithText(partyTypeHeader).assertIsDisplayed()
    composeTestRule.onNodeWithText(PartyType.MANA.label).assertIsDisplayed()
    composeTestRule.onNodeWithText(classHeader).assertIsDisplayed()
    composeTestRule.onNodeWithText(ChampionTag.SUPPORT.label).assertIsDisplayed()
    composeTestRule.onNodeWithText(ChampionTag.MAGE.label).assertIsDisplayed()
    composeTestRule.onNodeWithText(loreHeader).assertIsDisplayed()
    composeTestRule.onNodeWithText(LORE).assertIsDisplayed()
  }

  private fun assertContentDoesNotExist() {
    composeTestRule.onNodeWithText(partyTypeHeader).assertDoesNotExist()
    composeTestRule.onNodeWithText(classHeader).assertDoesNotExist()
    composeTestRule.onNodeWithText(loreHeader).assertDoesNotExist()
    composeTestRule.onNodeWithText(LORE).assertDoesNotExist()
  }

  @Test
  fun `WHEN the screen is shown with no data THEN it is loading with the buttons disabled`() {
    setScreen()

    composeTestRule.onNode(progressIndicator).assertIsDisplayed()
    composeTestRule.onNodeWithContentDescription(addFavoriteButton).assertIsNotEnabled()
    composeTestRule.onNodeWithContentDescription(nextSkinButton).assertIsNotEnabled()
    composeTestRule.onNodeWithText(NAME).assertDoesNotExist()
    assertContentDoesNotExist()
  }

  @Test
  fun `GIVEN no details yet WHEN the screen is shown THEN only the header is displayed while loading`() {
    setScreen(champion = champion)

    composeTestRule.onNodeWithText(NAME).assertIsDisplayed()
    composeTestRule.onNodeWithText(TITLE).assertIsDisplayed()
    composeTestRule.onNode(progressIndicator).assertIsDisplayed()
    composeTestRule.onNodeWithContentDescription(addFavoriteButton).assertIsNotEnabled()
    composeTestRule.onNodeWithContentDescription(nextSkinButton).assertIsNotEnabled()
    assertContentDoesNotExist()
  }

  @Test
  fun `GIVEN loaded data WHEN the screen is shown THEN the header and content are displayed`() {
    setScreen(champion = champion, details = details, skinName = SKIN_NAME)

    composeTestRule.onNodeWithText(NAME).assertIsDisplayed()
    composeTestRule.onNodeWithText(TITLE).assertIsDisplayed()
    composeTestRule.onNodeWithText("$skinPrefix $SKIN_NAME").assertIsDisplayed()
    composeTestRule.onNode(progressIndicator).assertDoesNotExist()
    composeTestRule.onNodeWithContentDescription(addFavoriteButton).assertIsEnabled()
    composeTestRule.onNodeWithContentDescription(removeFavoriteButton).assertDoesNotExist()
    composeTestRule.onNodeWithContentDescription(nextSkinButton).assertIsEnabled()
    assertContentDisplayed()
  }

  @Test
  fun `GIVEN no skin WHEN the screen is shown THEN the skin is marked unavailable`() {
    setScreen(champion = champion, details = details, skinName = null)

    composeTestRule.onNodeWithText("$skinPrefix $noSkin").assertIsDisplayed()
  }

  @Test
  fun `GIVEN loaded data WHEN the favorite button is clicked THEN onFavoritesClicked is called once`() {
    setScreen(champion = champion, details = details)

    composeTestRule.onNodeWithContentDescription(addFavoriteButton).performClick()

    assertEquals(1, favoriteClicks)
  }

  @Test
  fun `GIVEN no details yet WHEN the favorite button is clicked THEN onFavoritesClicked is not called`() {
    setScreen(champion = champion)

    composeTestRule.onNodeWithContentDescription(addFavoriteButton).performClick()

    assertEquals(0, favoriteClicks)
  }

  @Test
  fun `GIVEN loaded data WHEN the skin button is clicked THEN toggleSkin is called once`() {
    setScreen(champion = champion, details = details)

    composeTestRule.onNodeWithContentDescription(nextSkinButton).performClick()

    assertEquals(1, skinToggles)
  }

  @Test
  fun `GIVEN no details yet WHEN the skin button is clicked THEN toggleSkin is not called`() {
    setScreen(champion = champion)

    composeTestRule.onNodeWithContentDescription(nextSkinButton).performClick()

    assertEquals(0, skinToggles)
  }

  @Test
  @Config(qualifiers = LANDSCAPE)
  fun `GIVEN landscape and loaded data WHEN the screen is shown THEN the header and content are displayed`() {
    setScreen(champion = champion, details = details)

    composeTestRule.onNodeWithText(NAME).assertExists()
    composeTestRule.onNodeWithContentDescription(addFavoriteButton).assertIsDisplayed()
    assertContentDisplayed()
  }

  @Test
  @Config(qualifiers = LANDSCAPE)
  fun `GIVEN landscape and no data WHEN the screen is shown THEN the content does not exist`() {
    setScreen()

    composeTestRule.onNode(progressIndicator).assertExists()
    assertContentDoesNotExist()
  }

  @Test
  fun `GIVEN a favorite champion WHEN the screen is shown THEN removing the favorite is offered`() {
    setScreen(champion = champion.copy(isFavorite = true), details = details)

    composeTestRule.onNodeWithContentDescription(removeFavoriteButton).assertIsDisplayed()
    composeTestRule.onNodeWithContentDescription(addFavoriteButton).assertDoesNotExist()
  }

  @Test
  fun `GIVEN a favorite champion WHEN the favorite button is clicked THEN onFavoritesClicked is called once`() {
    setScreen(champion = champion.copy(isFavorite = true), details = details)

    composeTestRule.onNodeWithContentDescription(removeFavoriteButton).performClick()

    assertEquals(1, favoriteClicks)
  }

  @Test
  fun `GIVEN long lore WHEN the content is swiped up THEN it scrolls`() {
    setScreen(champion = champion, details = details.copy(lore = LONG_LORE))

    swipeContentUp()

    composeTestRule.onNodeWithText(partyTypeHeader).assertIsNotDisplayed()
  }

  @Test
  @Config(qualifiers = LANDSCAPE)
  fun `GIVEN landscape and long lore WHEN the content is swiped up THEN it scrolls`() {
    setScreen(champion = champion, details = details.copy(lore = LONG_LORE))

    swipeContentUp()

    composeTestRule.onNodeWithText(partyTypeHeader).assertIsNotDisplayed()
  }
}
