package com.companion.lol.ui.champion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import coil3.Image
import com.companion.lol.core.model.ChampionId
import com.companion.lol.core.model.DdragonImage
import com.companion.lol.core.model.GridSize
import com.companion.lol.core.model.PartyType
import com.companion.lol.core.model.SortOrder
import com.companion.lol.core.ui.ChampionColorCache
import com.companion.lol.core.ui.LocalChampionColorCache
import com.companion.lol.core.ui.tooling.CompanionAppPreview
import com.companion.lol.domain.model.Champion

@Composable
@CompanionAppPreview
fun ChampionPreview(
  @PreviewParameter(ChampionParameterProvider::class) state: ChampionState,
) {
  CompositionLocalProvider(LocalChampionColorCache provides championColorCache) {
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

private val championColorCache =
  object : ChampionColorCache {
    override val defaultColor = Color(0xFF1E2A38)

    override fun getColor(id: ChampionId): Color = defaultColor

    override fun isDefaultColor(id: ChampionId): Boolean = true

    override fun putColor(id: ChampionId, color: Color) = Unit

    override fun extractColor(input: Image, championId: ChampionId) = Unit
  }

class ChampionParameterProvider : PreviewParameterProvider<ChampionState> {
  private val champions = buildList {
    repeat(5) {
      addAll(
        listOf(
          "Bard" to R.drawable.bard,
          "Akshan" to R.drawable.akshan,
          "Amumu" to R.drawable.amumu,
          "Annie" to R.drawable.annie,
          "Aphelios" to R.drawable.aphelios,
          "Aurora" to R.drawable.aurora,
          "Bel'Veth" to R.drawable.belveth,
          "Brand" to R.drawable.brand,
          "Braum" to R.drawable.braum,
          "Briar" to R.drawable.briar,
          "Caitlyn" to R.drawable.caitlyn,
          "Camille" to R.drawable.camille,
          "Cassiopeia" to R.drawable.cassiopeia,
          "Cho'Gath" to R.drawable.chogath,
        ),
      )
    }
  }
    .mapIndexed { index, [name, imageRes] ->
      Champion(
        id = ChampionId(index),
        name = name,
        keyName = name,
        title = "",
        squareImage = DdragonImage.Drawable(imageRes),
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
