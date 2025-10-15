package io.mosaic.ai.compose.ripple

import androidx.compose.ui.unit.Dp
import io.mosaic.ai.R

sealed class BreakoutAppRipple {

    data class Ripple(
        val radius: Dp = Dp.Unspecified,
        val isBounded: Boolean = true,
        val color: RippleColor = RippleColor.ColorRes(colorRes = R.color.grey)
    ) : BreakoutAppRipple()

    object WithoutRipple : BreakoutAppRipple()
}
