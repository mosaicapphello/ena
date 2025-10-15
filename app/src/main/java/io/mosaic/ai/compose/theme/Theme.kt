package io.mosaic.ai.compose.theme

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.material3.MaterialTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BreakoutTheme(
    content: @Composable () -> Unit,
) {
    val isDarkTheme: Boolean = true

    val colors = remember {
        if (isDarkTheme) {
            darkColors()
        } else {
            lightColors()
        }
    }

    val typographyInter = remember {
        breakoutTypography(InterFamily)
    }

    CompositionLocalProvider(
        LocalBreakoutTypographyInter provides typographyInter,
        LocalColors provides colors,
    ) {
        MaterialTheme(content = content)
    }
}

object BreakoutTheme {
    val TypographyInter: BreakoutTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalBreakoutTypographyInter.current
    val Colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalColors.current
}
