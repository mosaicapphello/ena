package io.mosaic.ai.features.details

import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import io.mosaic.ai.compose.components.ErrorItem
import io.mosaic.ai.compose.components.LoadingOverlay
import io.mosaic.ai.features.components.PromptBottomSheet
import io.mosaic.ai.features.components.VersionsBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailsScreenCompose(
    projectId: String,
    onNavigateBack: () -> Unit = {},
    onNavigateToChat: (String) -> Unit = {},
    onNavigateToVersions: (String) -> Unit = {},
    modifier: Modifier = Modifier.fillMaxSize(),
    viewModel: ProjectDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val event by viewModel.events.collectAsState(null)

    LaunchedEffect(projectId) {
        viewModel.loadProject(projectId)
    }

    LaunchedEffect(event) {
        when (val currentEvent = event) {
            is ProjectDetailsEvent.NavigateBack -> {
                onNavigateBack()
                viewModel.onEventHandled()
            }
            is ProjectDetailsEvent.NavigateToChat -> {
                onNavigateToChat(currentEvent.projectId)
                viewModel.onEventHandled()
            }
            is ProjectDetailsEvent.NavigateToVersions -> {
                onNavigateToVersions(currentEvent.projectId)
                viewModel.onEventHandled()
            }
                            is ProjectDetailsEvent.ShowError -> {
                    // Show error snackbar
                    viewModel.onEventHandled()
                }
                is ProjectDetailsEvent.ReloadWebView -> {
                    viewModel.onEventHandled()
                }
                null -> {}
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when (val currentState = state) {
            is ProjectDetailsState.Loading -> {
                LoadingOverlay(modifier = Modifier.fillMaxSize(), isLoading = true) {}
            }
            is ProjectDetailsState.Error -> {
                ErrorItem(
                    modifier = Modifier.fillMaxSize(),
                    header = "Something Went Wrong",
                    onClickRetry = { viewModel.loadProject(projectId) }
                )
            }
            is ProjectDetailsState.Content -> {
                if (currentState.showVersionsSheet) {
                    ModalBottomSheet(
                        onDismissRequest = viewModel::hideVersionsSheet,
                        containerColor = Color.Transparent,
                        dragHandle = null
                    ) {
                        VersionsBottomSheet(
                            versions = currentState.versions,
                            currentVersionId = currentState.currentVersionId.orEmpty(),
                            isRollbackLoading = currentState.isRollbackLoading,
                            rollbackingVersionId = currentState.rollbackingVersionId,
                            onRollback = viewModel::rollbackVersion,
                            onDismiss = viewModel::hideVersionsSheet
                        )
                    }
                }

                if (currentState.showPromptSheet) {
                    ModalBottomSheet(
                        onDismissRequest = viewModel::hidePromptSheet,
                        containerColor = Color.Transparent,
                        dragHandle = null
                    ) {
                        PromptBottomSheet(
                            isLoading = currentState.isGenerating,
//                            isEditMode = true,
//                            initialPrompt = "",
                            onGenerate = viewModel::generateNewVersion,
                            onDismiss = viewModel::hidePromptSheet,
                            generationProgress = emptyList()
                        )
                    }
                }
                
                Box(modifier = Modifier.fillMaxSize()) {
                    // Show pending placeholder if status is pending
                    if (currentState.project.status == "pending") {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black)
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = Color(0xFFE4A276),
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "Your app is being generated...",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "This might take a few moments. Please wait while we prepare your app.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        return@Box
                    }
                    
                    var isLoading by remember { mutableStateOf(true) }
                    var webView by remember { mutableStateOf<WebView?>(null) }

                    // Reload WebView when version changes or when receiving ReloadWebView event
                    LaunchedEffect(currentState.currentVersionId, event) {
                        when (event) {
                            is ProjectDetailsEvent.ReloadWebView -> {
                                (event as ProjectDetailsEvent.ReloadWebView)?.url?.let {
                                    webView?.loadUrl(it)
                                }
                            }
                            else -> {
                                // Still handle version changes
                                webView?.loadUrl(currentState.project.url)
                            }
                        }
                    }
                    
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { context ->
                                WebView(context).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    webViewClient = object : WebViewClient() {
                                        override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                            super.onPageStarted(view, url, favicon)
                                            isLoading = true
                                        }

                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            super.onPageFinished(view, url)
                                            isLoading = false
                                        }

                                        override fun onReceivedError(
                                            view: WebView?,
                                            request: android.webkit.WebResourceRequest?,
                                            error: android.webkit.WebResourceError?
                                        ) {
                                            super.onReceivedError(view, request, error)
                                            isLoading = false
                                        }
                                    }
                                    with(settings) {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        allowContentAccess = true
                                        allowFileAccess = true
                                        databaseEnabled = true
                                        loadsImagesAutomatically = true
                                        mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                        useWideViewPort = true
                                        loadWithOverviewMode = true
                                        setSupportZoom(false)
                                        builtInZoomControls = false
                                        displayZoomControls = false
                                        layoutAlgorithm = android.webkit.WebSettings.LayoutAlgorithm.NORMAL
                                    }
                                    loadUrl(currentState.project.url)
                                    webView = this
                                }
                            }
                        )

                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.7f)),
                                contentAlignment = Alignment.Center
                            ) {
                                LoadingOverlay(
                                    modifier = Modifier.fillMaxSize(),
                                    isLoading = true
                                ) {
                                    // Empty content while loading
                                }
                            }
                        }
                    }

                    // Bottom Bar Container
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(100.dp),
                        color = Color.White,
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Back Button
                            TextButton(
                                onClick = viewModel::onBackClick,
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = Color.Black
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back"
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Back")
                            }

                            // Edit Button
                            Button(
                                onClick = viewModel::onEditClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFE4A276)
                                ),
                                shape = RoundedCornerShape(100.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit"
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Edit",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // Versions Button
                            TextButton(
                                onClick = viewModel::onVersionsClick,
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = Color.Black
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Versions"
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Versions")
                            }
                        }
                    }
                }
            }
        }
    }
}