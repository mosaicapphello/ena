package io.mosaic.ai.compose.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color

@Composable
fun LoadingOverlay(
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier) {
        // Main content
        content()

        // Loading overlay with shimmer effect
        if (isLoading) {
            ShimmerEffect(
                baseColor = Color(0x40000000),
                highlightColor = Color(0x40FFFFFF)
            )
        }
    }
} 