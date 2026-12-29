package com.companion.lol.ui.champion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.companion.lol.core.model.ChampionId
import com.companion.lol.core.model.DdragonImage
import com.companion.lol.core.model.GridSize
import com.companion.lol.core.model.PartyType
import com.companion.lol.core.model.SortOrder
import com.companion.lol.core.ui.preview.championColorCacheForPreview
import com.companion.lol.core.ui.preview.coilImageHandlerForPreview
import com.companion.lol.core.ui.tooling.CompanionAppPreview
import com.companion.lol.domain.model.Champion

@Composable
@CompanionAppPreview
fun ChampionPreview(
  @PreviewParameter(ChampionParameterProvider::class) state: ChampionState,
) {

  val coilImageHandler =
    coilImageHandlerForPreview(
      R.drawable.sample_square_champion,
    )

  val championColorCache = championColorCacheForPreview()

  CompositionLocalProvider(coilImageHandler, championColorCache) {
    ChampionListScreen(
      state = state,
      onCardClick = {},
      onGridSizeItemMenuClicked = {},
      onSortMenuItemClicked = {},
      onFavoritesClearClicked = {},
      onRefresh = {},
      onRetry = {},
    )
  }
}

class ChampionParameterProvider : PreviewParameterProvider<ChampionState> {
  private val champions =
    listOf(
        "Bard",
        "Akshan",
        "Amumu",
        "Annie",
        "Aphelios",
        "Aurora",
        "Bel'Veth",
        "Brand",
        "Braum",
        "Briar",
        "Caitlyn",
        "Camille",
        "Cassiopeia",
        "Cho'Gath",
      )
      .mapIndexed { index, name ->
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

  private val idle = ChampionRefreshState(refreshing = false)

  override val values =
    sequenceOf(
      // initial load
      ChampionState(),
      // sync failed with nothing to show
      ChampionState(refreshState = ChampionRefreshState(refreshing = false, hasError = true)),
      // empty list
      ChampionState(refreshState = idle),
      ChampionState(champions = champions, gridSize = GridSize.SMALL, refreshState = idle),
      ChampionState(champions = champions, gridSize = GridSize.MEDIUM, refreshState = idle),
      ChampionState(champions = champions, gridSize = GridSize.LARGE, refreshState = idle),
      // refreshing over existing content
      ChampionState(
        champions = champions,
        refreshState = ChampionRefreshState(refreshing = true, userTriggered = true),
      ),
      // favorites first
      ChampionState(
        champions =
          champions
            .mapIndexed { index, champion -> champion.copy(isFavorite = index % 3 == 0) }
            .sortedByDescending { it.isFavorite },
        sortOrder = SortOrder.FAVORITES,
        refreshState = idle,
      ),
      // single item
      ChampionState(champions = champions.take(1), refreshState = idle),
      // ellipsized names
      ChampionState(
        champions = champions.map { it.copy(name = "${it.name} the Extremely Long Named") },
        refreshState = idle,
      ),
    )
}
