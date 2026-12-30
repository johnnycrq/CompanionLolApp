package com.companion.lol.core.testutil

import androidx.annotation.StringRes
import org.robolectric.RuntimeEnvironment

object RobolectricUtils {

  fun getString(@StringRes id: Int): String = RuntimeEnvironment.getApplication().getString(id)
}
