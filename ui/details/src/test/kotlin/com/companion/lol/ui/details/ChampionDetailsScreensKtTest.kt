package com.companion.lol.ui.details

import androidx.compose.runtime.Composable
import com.companion.lol.core.testutil.PaparazziScreenshotTest

class ChampionDetailsScreensKtTest : PaparazziScreenshotTest<ChampionDetailsPreviewData>() {

  override val states = ChampionDetailsParameterProvider().values

  override fun snapshotName(state: ChampionDetailsPreviewData): String {
    val champion = state.state.champion
    return when {
      champion == null -> "loading"
      state.state.details == null -> "loading_details"
      champion.name.length > 20 -> "long_text"
      champion.isFavorite -> "favorite"
      state.skinName == null -> "no_skin"
      else -> "content"
    }
  }

  @Composable
  override fun Content(state: ChampionDetailsPreviewData) {
    ChampionDetailsPreviewContent(state)
  }
}
