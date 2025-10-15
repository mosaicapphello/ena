package io.mosaic.ai.compose.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.mosaic.ai.compose.theme.Colors

@Composable
fun OnaCreateAppDialog(
    isOpen: Boolean,
    isGenerating: Boolean = false,
    onClose: () -> Unit,
    onCreateApp: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isOpen) return

    var appDescription by remember { mutableStateOf("") }

    // Animated glow effects
    val infiniteTransition = rememberInfiniteTransition(label = "glow_animation")
    val glowOffset1 by infiniteTransition.animateFloat(
        initialValue = -100f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow1"
    )
    val glowOffset2 by infiniteTransition.animateFloat(
        initialValue = 100f,
        targetValue = -100f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow2"
    )

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Colors.Ona.blackAlpha70)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onClose() },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Colors.Ona.purple900.copy(alpha = 0.95f),
                                Colors.Ona.indigo900.copy(alpha = 0.95f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Colors.Ona.whiteAlpha20,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* Prevent dialog dismiss when clicking inside */ }
            ) {
                // Animated glow backgrounds
                Box(
                    modifier = Modifier
                        .size(256.dp)
                        .offset(x = glowOffset1.dp, y = (-50).dp)
                        .background(
                            color = Colors.Ona.cyan500Alpha30,
                            shape = RoundedCornerShape(128.dp)
                        )
                        .blur(64.dp)
                )
                Box(
                    modifier = Modifier
                        .size(256.dp)
                        .offset(x = glowOffset2.dp, y = 50.dp)
                        .background(
                            color = Colors.Ona.purple500Alpha30,
                            shape = RoundedCornerShape(128.dp)
                        )
                        .blur(64.dp)
                )

                // Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                Colors.Ona.purple500,
                                                Colors.Ona.cyan500
                                            )
                                        ),
                                        shape = RoundedCornerShape(20.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Create app",
                                    tint = Colors.Ona.white,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "Create New App",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = Colors.Ona.white,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    color = Colors.Ona.whiteAlpha10,
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Colors.Ona.white,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Description
                    Text(
                        text = "Describe your app idea and I'll generate it for you in seconds.",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = Colors.Ona.purple300Alpha70
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Input field
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Colors.Ona.blackAlpha30,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = Colors.Ona.whiteAlpha10,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(16.dp)
                    ) {
                        BasicTextField(
                            value = appDescription,
                            onValueChange = { appDescription = it },
                            enabled = !isGenerating,
                            textStyle = TextStyle(
                                color = Colors.Ona.white,
                                fontSize = 16.sp,
                                lineHeight = 24.sp
                            ),
                            cursorBrush = SolidColor(Colors.Ona.cyan400),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                        ) { innerTextField ->
                            if (appDescription.isEmpty()) {
                                Text(
                                    text = "E.g., 'A habit tracker with daily reminders' or 'A recipe organizer'",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = Colors.Ona.purple300Alpha70.copy(alpha = 0.4f)
                                    )
                                )
                            }
                            innerTextField()
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Submit button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Colors.Ona.purple600,
                                        Colors.Ona.cyan600
                                    )
                                )
                            )
                            .clickable(
                                enabled = appDescription.trim().isNotEmpty() && !isGenerating
                            ) {
                                onCreateApp(appDescription.trim())
                            }
                            .padding(1.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Colors.Ona.purple700,
                                            Colors.Ona.indigo700
                                        )
                                    ),
                                    shape = RoundedCornerShape(15.dp)
                                )
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isGenerating) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Colors.Ona.white,
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = "Generating...",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = Colors.Ona.white,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Send,
                                        contentDescription = "Generate",
                                        tint = Colors.Ona.white,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Generate App",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = Colors.Ona.white,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Credits info
                    Text(
                        text = "Creating an app costs 5 credits",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Colors.Ona.purple300Alpha70.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}
