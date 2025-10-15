package io.mosaic.ai.compose.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import io.mosaic.ai.compose.image.CandyImage
import io.mosaic.ai.compose.theme.Colors
import kotlin.math.*
import kotlin.random.Random

@Composable
fun AnimatedLoadingImage(
    url: String,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    Box(modifier = modifier) {
        // Base image with wave effect
        val waveAnim by rememberInfiniteTransition(label = "wave").animateFloat(
            initialValue = 0f,
            targetValue = 2f * PI.toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(3000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wave"
        )

        CandyImage(
            url = url,
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    if (isLoading) {
                        drawWaveEffect(waveAnim)
                    }
                },
            contentScale = contentScale
        )

        if (isLoading) {
            // Magical stars layer
            StarField()

            // Shimmering transformation effect
            ShimmeringOverlay()
        }
    }
}

@Composable
private fun StarField() {
    val numStars = 30
    repeat(numStars) { index ->
        var randomX by remember { mutableStateOf(Random.nextFloat()) }
        var randomY by remember { mutableStateOf(Random.nextFloat()) }
        
        val infiniteTransition = rememberInfiniteTransition(label = "star$index")
        
        val scale by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = (1000 + Random.nextInt(1000)),
                    easing = FastOutSlowInEasing,
                    delayMillis = Random.nextInt(1000)
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "starScale$index"
        )

        val movement by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 5000 + Random.nextInt(5000),
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "starMove$index"
        )

        LaunchedEffect(movement) {
            if (movement == 1f) {
                randomX = Random.nextFloat()
                randomY = Random.nextFloat()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = size.width * randomX
                    translationY = size.height * randomY
                }
        ) {
            Box(
                modifier = Modifier
                    .size((2 + Random.nextInt(3)).dp)
                    .scale(scale)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Colors.ActionColorApp,
                                Colors.ActionColorApp.copy(alpha = 0.7f),
                                Colors.ActionColorApp.copy(alpha = 0f)
                            )
                        ),
                        shape = CircleShape
                    )
            )
        }
    }
}

@Composable
private fun ShimmeringOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    
    val shimmerAnim by infiniteTransition.animateFloat(
        initialValue = -1000f,
        targetValue = 2000f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerAnim"
    )

    val rotationAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotationAnim"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                rotationZ = rotationAnim
            }
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0x00FFFFFF),
                        Color(0x20FFFFFF),
                        Color(0x40FFFFFF),
                        Color(0x20FFFFFF),
                        Color(0x00FFFFFF)
                    ),
                    start = Offset(shimmerAnim, 0f),
                    end = Offset(shimmerAnim + 500f, 500f)
                )
            )
    )
}

private fun DrawScope.drawWaveEffect(phase: Float) {
    val waveAmplitude = size.height * 0.05f
    val waveLength = size.width * 0.5f
    
    val path = Path()
    path.moveTo(0f, size.height)
    
    for (x in 0..size.width.toInt() step 5) {
        val xFloat = x.toFloat()
        val y = size.height - (
            sin(phase + xFloat * 2 * PI.toFloat() / waveLength) * waveAmplitude +
            sin(phase * 0.5f + xFloat * 4 * PI.toFloat() / waveLength) * waveAmplitude * 0.5f
        )
        path.lineTo(xFloat, y)
    }
    
    path.lineTo(size.width, size.height)
    path.close()
    
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(
                Colors.ActionColorApp.copy(alpha = 0.2f),
                Colors.ActionColorApp.copy(alpha = 0.1f),
                Colors.ActionColorApp.copy(alpha = 0f)
            )
        ),
        blendMode = BlendMode.Plus
    )
} 