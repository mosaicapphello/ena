package io.mosaic.ai.features.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.mosaic.ai.compose.components.MaterialButton
import io.mosaic.ai.features.ProjectsState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromptBottomSheet(
    isLoading: Boolean,
    generationProgress: List<ProjectsState.GenerationProgress>,
    onGenerate: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var prompt by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()
    var currentIndex by remember { mutableStateOf(0) }
    var isAnimating by remember { mutableStateOf(false) }
    
    LaunchedEffect(generationProgress.size) {
        if (generationProgress.isNotEmpty() && currentIndex < generationProgress.size && !isAnimating) {
            isAnimating = true
            currentIndex++
            delay(100)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    Surface(
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        color = Color(0xFF1E1E1E)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Create New App",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            )

            TextField(
                value = prompt,
                onValueChange = { prompt = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Describe your app idea...", color = Color.White.copy(alpha = 0.5f)) },
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFF2A2A2A),
                    focusedContainerColor = Color(0xFF2A2A2A),
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                minLines = 3
            )

            if (generationProgress.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .background(Color(0xFF2A2A2A), RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    generationProgress.take(currentIndex).forEach { progress ->
                        AnimatedProgressBlock(
                            progress = progress,
                            onComplete = {
                                isAnimating = false
                            }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                ) {
                    Text("Cancel")
                }

                Button(
                    onClick = { onGenerate(prompt) },
                    modifier = Modifier.weight(1f),
                    enabled = prompt.isNotBlank() && !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE4A276),
                        contentColor = Color.White
                    )
                ) {
                    Text(if (isLoading) "Generating..." else "Generate")
                }
            }
        }
    }
}

@Composable
fun AnimatedProgressBlock(
    progress: ProjectsState.GenerationProgress,
    onComplete: () -> Unit
) {
    var visibleChars by remember { mutableStateOf(0) }

    LaunchedEffect(progress.message) {
        repeat(progress.message.length) {
            visibleChars = it + 1
            delay(10)
        }
        onComplete()
    }

    val (background, textStyle) = when (progress.type) {
        "code", "think" -> Color(0xFF2F2F2F) to MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FontFamily.Monospace
        )
        else -> Color.Transparent to MaterialTheme.typography.bodyMedium
    }

    val color = when (progress.type) {
        "initial" -> Color(0xFFFFB74D)
        "plan" -> Color(0xFF81C784)
        "file" -> Color(0xFF4FC3F7)
        "done" -> Color(0xFF4DB6AC)
        "build" -> Color(0xFFFFB74D)
        "end" -> Color(0xFF81C784)
        "tokens" -> Color(0xFF9E9E9E)
        "code" -> Color(0xFFBA68C8)
        "think" -> Color(0xFF90CAF9)
        else -> Color.White
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text(
            text = progress.message.take(visibleChars),
            style = textStyle,
            color = color
        )
    }
}
