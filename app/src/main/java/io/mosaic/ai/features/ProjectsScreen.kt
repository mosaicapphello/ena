package io.mosaic.ai.features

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import io.mosaic.ai.api.ProjectResponse
import io.mosaic.ai.compose.components.ErrorItem
import io.mosaic.ai.compose.components.LoadingOverlay
import io.mosaic.ai.compose.components.OnaAppCard
import io.mosaic.ai.compose.components.OnaCreateAppDialog
import io.mosaic.ai.compose.theme.Colors
import io.mosaic.ai.features.components.EditProjectBottomSheet
import io.mosaic.ai.features.components.PromptBottomSheet

@Composable
fun ProjectsScreen(
    onNavigateToProjectDetails: (String) -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToChatWithProject: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProjectsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ProjectsEvent.NavigateToProjectDetails -> {
                    onNavigateToProjectDetails(event.projectId)
                }
                is ProjectsEvent.NavigateToChat -> {
                    onNavigateToChatWithProject(event.projectId)
                }
                is ProjectsEvent.ShowError -> {
                    // Show error snackbar or dialog
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Colors.Ona.black,
                        Colors.Ona.purple950,
                        Colors.Ona.indigo950
                    ),
                    radius = 1000f
                )
            )
    ) {
        // Animated background particles
        AnimatedBackgroundParticles()

        when (val currentState = state) {
            is ProjectsState.Loading -> {
                LoadingOverlay(modifier = Modifier.fillMaxSize(), isLoading = true) {}
            }

            is ProjectsState.Error -> {
                ErrorItem(
                    modifier = Modifier.fillMaxSize(),
                    header = "Something Went Wrong",
                    onClickRetry = viewModel::onRetry
                )
            }

            is ProjectsState.Content -> {
                OnaProjectsContent(
                    projects = currentState.projects,
                    credits = currentState.user.credits,
                    isGenerating = currentState.isGenerating,
                    showPromptSheet = currentState.showPromptSheet,
                    onProjectClick = { f, s ->
                        viewModel.onProjectClick(f, s)
                    },
                    onNavigateToChat = onNavigateToChat,
                    onHidePromptSheet = viewModel::hidePromptSheet,
                    onGenerateApp = viewModel::generateApp,
                    currentState = currentState,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun AnimatedBackgroundParticles() {
    val infiniteTransition = rememberInfiniteTransition(label = "background_animation")
    
    val particle1Offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle1"
    )
    
    val particle2Offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle2"
    )
    
    val particle3Offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle3"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Particle 1
        Box(
            modifier = Modifier
                .size(384.dp)
                .offset(x = 40.dp, y = 80.dp)
                .offset(x = (particle1Offset * 0.5f).dp, y = (particle1Offset * 0.3f).dp)
                .background(
                    color = Colors.Ona.purple500Alpha20,
                    shape = RoundedCornerShape(192.dp)
                )
                .blur(64.dp)
        )
        
        // Particle 2
        Box(
            modifier = Modifier
                .size(384.dp)
                .offset(x = (-40).dp, y = 200.dp)
                .offset(x = (particle2Offset * -0.3f).dp, y = (particle2Offset * 0.4f).dp)
                .background(
                    color = Colors.Ona.cyan500Alpha20,
                    shape = RoundedCornerShape(192.dp)
                )
                .blur(64.dp)
        )
        
        // Particle 3
        Box(
            modifier = Modifier
                .size(384.dp)
                .offset(x = 100.dp, y = 400.dp)
                .offset(x = (particle3Offset * 0.4f).dp, y = (particle3Offset * -0.2f).dp)
                .background(
                    color = Colors.Ona.pink500Alpha10,
                    shape = RoundedCornerShape(192.dp)
                )
                .blur(64.dp)
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun OnaProjectsContent(
    projects: List<ProjectResponse>,
    credits: Int,
    isGenerating: Boolean,
    showPromptSheet: Boolean,
    onProjectClick: (String, Boolean) -> Unit,
    onNavigateToChat: () -> Unit,
    onHidePromptSheet: () -> Unit,
    onGenerateApp: (String) -> Unit,
    modifier: Modifier = Modifier,
    currentState: ProjectsState.Content,
    viewModel: ProjectsViewModel
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    // Create App Dialog
    OnaCreateAppDialog(
        isOpen = showCreateDialog,
        isGenerating = isGenerating,
        onClose = { showCreateDialog = false },
        onCreateApp = { description ->
            onGenerateApp(description)
            showCreateDialog = false
        }
    )

    if (showPromptSheet) {
        ModalBottomSheet(
            onDismissRequest = onHidePromptSheet,
            containerColor = Color.Transparent,
            dragHandle = null
        ) {
            PromptBottomSheet(
                isLoading = isGenerating,
                onGenerate = onGenerateApp,
                onDismiss = onHidePromptSheet,
                generationProgress = currentState.generationProgress,
            )
        }
    }

    if (currentState.showEditSheet && currentState.editingProject != null) {
        ModalBottomSheet(
            onDismissRequest = viewModel::hideEditSheet,
            containerColor = Color.Transparent,
            dragHandle = null
        ) {
            EditProjectBottomSheet(
                initialName = currentState.editingProject.name,
                initialEmoji = currentState.editingProject.emoji,
                isLoading = currentState.isEditing,
                onSave = viewModel::editProject,
                onDismiss = viewModel::hideEditSheet
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Ona",
                        tint = Colors.Ona.cyan400,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Ona",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Colors.Ona.purple400,
                                    Colors.Ona.cyan400
                                )
                            )
                        )
                    )
                }
                Text(
                    text = "personalized assistance",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Colors.Ona.purple300Alpha70
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Credits display
                Box(
                    modifier = Modifier
                        .background(
                            color = Colors.Ona.whiteAlpha5,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = Colors.Ona.whiteAlpha10,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Colors.Ona.cyan400,
                                            Colors.Ona.green400
                                        )
                                    ),
                                    shape = RoundedCornerShape(4.dp)
                                )
                        )
                        Text(
                            text = credits.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Colors.Ona.white,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Text(
                            text = "credits",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Colors.Ona.purple300Alpha70
                            )
                        )
                    }
                }

                // Profile icon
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
                        )
                        .padding(1.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                color = Colors.Ona.blackAlpha50,
                                shape = RoundedCornerShape(19.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = Colors.Ona.white,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Apps grid
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Your Apps",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = Colors.Ona.white.copy(alpha = 0.9f),
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(projects) { project ->
                    OnaAppCard(
                        project = project,
                        onClick = {
                            onProjectClick(project.projectId, project.wasChatOnly)
                        },
                        modifier = Modifier.height(180.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Create app button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Colors.Ona.whiteAlpha5,
                    shape = RoundedCornerShape(24.dp)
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
                    showCreateDialog = true
                }
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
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
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create app",
                        tint = Colors.Ona.white,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Create New App",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Colors.Ona.white,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}


