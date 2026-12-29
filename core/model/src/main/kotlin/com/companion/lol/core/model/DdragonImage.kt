package com.companion.lol.core.model

import androidx.compose.runtime.Immutable

@Immutable
interface DdragonImage {
  val data: Any

  @Immutable
  data class Square(val imageUrl: String) : DdragonImage {
    override val data: Any = imageUrl
  }

  @Immutable
  data class Skin(val skinName: String, val imageUrl: String) : DdragonImage {
    override val data: Any = imageUrl
  }

  @Immutable
  data class Drawable(val imageRes: Int) : DdragonImage {
    override val data: Any = imageRes
  }
}
