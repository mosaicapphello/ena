package io.mosaic.ai.compose.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.mosaic.ai.R

@Immutable
data class BreakoutTypography(
    val header: TextStyle,
    val title1: TextStyle,
    val title2: TextStyle,
    val title3: TextStyle,
    val body1: TextStyle,
    val body2: TextStyle,
    val caption: TextStyle
) {

    companion object {
        fun default() = BreakoutTypography(
            header = TextStyle.Default,
            title1 = TextStyle.Default,
            title2 = TextStyle.Default,
            title3 = TextStyle.Default,
            body1 = TextStyle.Default,
            body2 = TextStyle.Default,
            caption = TextStyle.Default
        )
    }
}

val LocalBreakoutTypographyInter = staticCompositionLocalOf {
    BreakoutTypography.default()
}

val InterFamily = FontFamily(
    Font(R.font.inter_semibold, weight = FontWeight.Bold),
    Font(R.font.inter_medium, weight = FontWeight.Normal)
)

fun breakoutTypography(
    fontFamily: FontFamily
): BreakoutTypography {
    val baseStyle = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal
    )
    return BreakoutTypography(
        header = baseStyle.copy(
            fontSize = 40.sp,
            lineHeight = 42.sp
        ),
        title1 = baseStyle.copy(
            fontSize = 32.sp,
            lineHeight = 35.sp
        ),
        title2 = baseStyle.copy(
            fontSize = 28.sp,
            lineHeight = 31.sp
        ),
        title3 = baseStyle.copy(
            fontSize = 24.sp,
            lineHeight = 27.sp
        ),
        body1 = baseStyle.copy(
            fontSize = 20.sp,
            lineHeight = 26.sp
        ),
        body2 = baseStyle.copy(
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        caption = baseStyle.copy(
            fontSize = 13.sp,
            lineHeight = 16.sp
        )
    )
}