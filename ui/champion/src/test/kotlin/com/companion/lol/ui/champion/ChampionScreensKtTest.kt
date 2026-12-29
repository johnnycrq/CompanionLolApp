package com.companion.lol.ui.champion

import androidx.compose.runtime.Composable
import com.companion.lol.core.testutil.PaparazziScreenshotTest

class ChampionScreensKtTest : PaparazziScreenshotTest<ChampionState>() {

  override val states = ChampionParameterProvider().values

  override fun snapshotName(state: ChampionState): String =
    when {
      state.showError -> "error"
      state.isRefreshing && state.champions.isEmpty() -> "loading"
      state.isRefreshing -> "refreshing"
      state.champions.isEmpty() -> "empty_list"
      state.champions.size == 1 -> "single_champion"
      state.champions.any { it.name.length > 20 } -> "long_names"
      state.champions.any { it.isFavorite } -> "favorites"
      else -> "grid_${state.gridSize.name.lowercase()}"
    }

  @Composable
  override fun Content(state: ChampionState) {
    ChampionPreview(state = state)
  }
}
