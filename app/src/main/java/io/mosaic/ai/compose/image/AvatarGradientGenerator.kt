package io.mosaic.ai.compose.image

import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import androidx.core.graphics.ColorUtils
import kotlin.math.absoluteValue

object AvatarGradientGenerator {

    fun create(string: String): Drawable {
        val hash = string.hashCode().absoluteValue
        val colors = hslTriad(hash % 360f)
        val color1 = ColorUtils.HSLToColor(colors[0])
        val color2 = ColorUtils.HSLToColor(colors[1])
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR, intArrayOf(color1, color2)
        ).apply {
            shape = GradientDrawable.RECTANGLE
        }
    }

    private fun hslTriad(h: Float): Array<FloatArray> {
        val s = 1f
        val l = 0.5f
        return arrayOf(
            floatArrayOf(h, s, l),
            floatArrayOf((h + 120) % 360, s, l),
            floatArrayOf((h + 240) % 360, s, l)
        )
    }
}
