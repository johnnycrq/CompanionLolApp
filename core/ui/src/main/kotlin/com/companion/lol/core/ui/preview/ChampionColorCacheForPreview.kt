package com.companion.lol.core.ui.preview

import androidx.compose.runtime.ProvidedValue
import androidx.compose.ui.graphics.Color
import coil3.Image
import com.companion.lol.core.model.ChampionId
import com.companion.lol.core.ui.ChampionColorCache
import com.companion.lol.core.ui.LocalChampionColorCache

fun championColorCacheForPreview(
  defaultColor: Color = Color(0xFF1E2A38),
): ProvidedValue<*> {
  val cache =
    object : ChampionColorCache {
      override val defaultColor = defaultColor

      override fun getColor(id: ChampionId): Color = defaultColor

      override fun isDefaultColor(id: ChampionId): Boolean = true

      override fun putColor(id: ChampionId, color: Color) = Unit

      override fun extractColor(input: Image, championId: ChampionId) = Unit
    }
  return LocalChampionColorCache provides cache
}
