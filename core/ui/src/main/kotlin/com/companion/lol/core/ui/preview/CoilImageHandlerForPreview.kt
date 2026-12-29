package com.companion.lol.core.ui.preview

import androidx.annotation.DrawableRes
import androidx.compose.runtime.ProvidedValue
import coil3.annotation.ExperimentalCoilApi
import coil3.asImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler

fun coilImageHandlerForPreview(
  @DrawableRes imageRes: Int,
): ProvidedValue<*> {
  @OptIn(ExperimentalCoilApi::class)
  val previewHandler = AsyncImagePreviewHandler { request ->
    checkNotNull(request.context.getDrawable(imageRes)).asImage()
  }
  @OptIn(ExperimentalCoilApi::class)
  return LocalAsyncImagePreviewHandler provides previewHandler
}
