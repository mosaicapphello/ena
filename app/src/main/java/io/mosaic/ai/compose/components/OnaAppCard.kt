package io.mosaic.ai.compose.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.mosaic.ai.api.ProjectResponse
import io.mosaic.ai.compose.theme.Colors

@Composable
fun OnaAppCard(
    project: ProjectResponse,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 1.05f else 1f,
        animationSpec = tween(300),
        label = "card_scale"
    )

    // Get gradient colors based on project
    val gradientColors = getGradientColors(project.projectId)

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Colors.Ona.whiteAlpha20,
                        Colors.Ona.whiteAlpha5
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Colors.Ona.whiteAlpha10,
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                isPressed = !isPressed
                onClick()
            }
    ) {
        // Glassy card background with backdrop blur effect
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = Colors.Ona.blackAlpha40,
                    shape = RoundedCornerShape(24.dp)
                )
                .border(
                    width = 1.dp,
                    color = Colors.Ona.whiteAlpha10,
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(20.dp)
        ) {
            // Glow effect overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.linearGradient(
                            colors = gradientColors.map { it.copy(alpha = 0.2f) }
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // App icon with gradient background
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            brush = Brush.linearGradient(colors = gradientColors),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = project.emoji,
                        fontSize = 32.sp
                    )
                }

                // App name
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Colors.Ona.white.copy(alpha = 0.9f)
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp)
                )

                // Status indicator if not completed
                if (project.status != "completed") {
                    Row(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .background(
                                color = when (project.status) {
                                    "pending" -> Colors.Ona.yellow500.copy(alpha = 0.15f)
                                    "failed" -> Colors.Ona.red500.copy(alpha = 0.15f)
                                    else -> Color.Transparent
                                },
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    color = when (project.status) {
                                        "pending" -> Colors.Ona.yellow500
                                        "failed" -> Colors.Ona.red500
                                        else -> Color.Transparent
                                    },
                                    shape = RoundedCornerShape(3.dp)
                                )
                        )
                        Text(
                            text = when (project.status) {
                                "pending" -> "In Progress"
                                "failed" -> "Failed"
                                else -> ""
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = when (project.status) {
                                    "pending" -> Colors.Ona.yellow500
                                    "failed" -> Colors.Ona.red500
                                    else -> Color.Transparent
                                }
                            )
                        )
                    }
                }
            }

            // Arrow icon (appears on hover/press)
            if (isPressed) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(24.dp)
                        .background(
                            color = Colors.Ona.whiteAlpha10,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Open app",
                        tint = Colors.Ona.white,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

private fun getGradientColors(projectId: String): List<Color> {
    val gradients = listOf(
        listOf(Colors.Ona.purple500, Colors.Ona.pink500),
        listOf(Colors.Ona.cyan500, Colors.Ona.blue500),
        listOf(Colors.Ona.green500, Colors.Ona.emerald500),
        listOf(Colors.Ona.orange500, Colors.Ona.red500),
        listOf(Colors.Ona.yellow500, Colors.Ona.orange500),
        listOf(Colors.Ona.indigo500, Colors.Ona.purple500)
    )
    
    return gradients[projectId.hashCode().mod(gradients.size)]
}
