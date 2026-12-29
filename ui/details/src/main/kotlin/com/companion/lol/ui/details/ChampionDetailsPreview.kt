package com.companion.lol.ui.details

import android.annotation.SuppressLint
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.companion.lol.core.model.ChampionId
import com.companion.lol.core.model.ChampionTag
import com.companion.lol.core.model.DdragonImage
import com.companion.lol.core.model.PartyType
import com.companion.lol.core.ui.preview.championColorCacheForPreview
import com.companion.lol.core.ui.preview.coilImageHandlerForPreview
import com.companion.lol.core.ui.tooling.CompanionAppPreview
import com.companion.lol.domain.model.Champion
import com.companion.lol.domain.model.ChampionDetails

@Composable
@CompanionAppPreview
private fun ChampionDetailsPreview(
  @PreviewParameter(ChampionDetailsParameterProvider::class) data: ChampionDetailsPreviewData,
) {
  ChampionDetailsPreviewContent(data)
}

/** The screen's state plus the skin name, which the screen receives separately. */
@Stable
data class ChampionDetailsPreviewData(
  val state: ChampionDetailsState,
  val skinName: String? = null,
)

/** Renders the screen with `sample_skin` in place of the downloaded skin image. */
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
internal fun ChampionDetailsPreviewContent(data: ChampionDetailsPreviewData) {
  val coilImageHandler =
    coilImageHandlerForPreview(
      R.drawable.sample_skin,
    )

  val championColorCache =
    championColorCacheForPreview(
      Color.Green.copy(alpha = 0.25f),
    )

  CompositionLocalProvider(coilImageHandler, championColorCache) {
    Surface {
      ChampionDetailsScreen(
        state = data.state,
        skinsProvider = previewSkinProvider(data.skinName),
        onFavoritesClicked = {},
      )
    }
  }
}

private fun previewSkinProvider(skinName: String?) =
  object : ChampionSkinProvider {
    override val image = skinName?.let { DdragonImage.Skin(skinName = it, imageUrl = "") }

    override fun toggleSkin() = Unit
  }

class ChampionDetailsParameterProvider : PreviewParameterProvider<ChampionDetailsPreviewData> {
  private val championId = ChampionId(1)

  private val champion =
    Champion(
      id = championId,
      name = "Bard",
      keyName = "Bard",
      title = "the Wandering Caretaker",
      squareImage = DdragonImage.Square(""),
      partyType = PartyType.MANA,
      isFavorite = false,
    )

  private val details =
    ChampionDetails(
      lore =
        "A traveler from beyond the stars, Bard is an agent of serendipity who fights to " +
          "maintain a balance where life can endure the indifference of chaos. Many sing " +
          "songs that ponder his extraordinary nature, yet they all agree that the cosmic " +
          "vagabond is drawn to artifacts with great magical power.",
      blurb = "",
      tags = listOf(ChampionTag.SUPPORT, ChampionTag.MAGE),
      skins = emptyList(),
    )

  private val loaded =
    ChampionDetailsPreviewData(
      state = ChampionDetailsState(championId, champion, details),
      skinName = "Elderwood Bard",
    )

  override val values =
    sequenceOf(
      // initial load
      ChampionDetailsPreviewData(ChampionDetailsState(championId)),
      // champion known, details still loading
      ChampionDetailsPreviewData(ChampionDetailsState(championId, champion)),
      loaded,
      loaded.copy(state = loaded.state.copy(champion = champion.copy(isFavorite = true))),
      // no skin to show
      loaded.copy(skinName = null),
      // layout stress
      ChampionDetailsPreviewData(
        state =
          ChampionDetailsState(
            championId = championId,
            champion =
              champion.copy(
                name = "Bard the Extremely Long Named",
                title = "the Wandering Caretaker of Everything Beyond the Farthest Stars",
                partyType = PartyType.CRIMSON_RUSH,
              ),
            details =
              details.copy(
                lore = List(6) { details.lore }.joinToString("\n\n"),
                tags = ChampionTag.entries.take(3),
              ),
          ),
        skinName = "Elderwood Bard of the Extremely Long Skin Name Collection",
      ),
    )
}
