package io.mosaic.ai.compose.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun FloatingParticles(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(
        Color(0xFFFF1B6B),  // Deep pink
        Color(0xFFFF4593),  // Bright pink
        Color(0xFFFF699B)   // Light pink
    )
) {
    val particles = remember {
        List(30) {
            Particle(
                color = colors[Random.nextInt(colors.size)],
                initialX = Random.nextFloat(),
                initialY = Random.nextFloat(),
                initialVelocityX = (Random.nextFloat() - 0.5f) * 0.1f,
                initialVelocityY = (Random.nextFloat() - 0.5f) * 0.05f,
                initialRotation = Random.nextFloat() * 360,
                rotationSpeed = Random.nextFloat() * 10 - 5,
                size = Random.nextFloat() * 15 + 5,
                phaseOffset = Random.nextFloat() * 2 * Math.PI.toFloat()
            )
        }
    }

    var startTime by remember { mutableStateOf(0L) }
    var currentTime by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        startTime = System.nanoTime()
        while (true) {
            withFrameMillis { frameTime ->
                currentTime = System.nanoTime()
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val elapsedSeconds = (currentTime - startTime).toFloat() / 1_000_000_000f
        
        particles.forEach { particle ->
            val flowX = sin(elapsedSeconds + particle.phaseOffset) * 30
            val flowY = cos(elapsedSeconds * 0.5f + particle.phaseOffset) * 20
            
            val x = (particle.initialX * size.width + 
                    particle.initialVelocityX * size.width * elapsedSeconds + 
                    flowX + size.width) % size.width
            val y = (particle.initialY * size.height + 
                    particle.initialVelocityY * size.height * elapsedSeconds + 
                    flowY + size.height) % size.height
            
            val rotation = (particle.initialRotation + particle.rotationSpeed * elapsedSeconds) % 360
            val pulse = 1f + sin(elapsedSeconds * 1.5f + particle.phaseOffset) * 0.1f

            rotate(rotation) {
                scale(pulse) {
                    drawCircle(
                        color = particle.color.copy(alpha = 0.7f),
                        radius = particle.size,
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = particle.color.copy(alpha = 0.3f),
                        radius = particle.size * 1.2f,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}

private data class Particle(
    val color: Color,
    val initialX: Float,
    val initialY: Float,
    val initialVelocityX: Float,
    val initialVelocityY: Float,
    val initialRotation: Float,
    val rotationSpeed: Float,
    val size: Float,
    val phaseOffset: Float
) 