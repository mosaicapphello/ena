package io.mosaic.ai.features.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.mosaic.ai.compose.components.ErrorItem
import io.mosaic.ai.compose.components.LoadingOverlay
import kotlinx.coroutines.delay

@Composable
fun ChatScreen(
    onNavigateBack: () -> Unit,
    onNavigateToProjectDetails: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel = hiltViewModel(),
    projectId: String? = null
) {
    LaunchedEffect(projectId) {
        if (projectId != null) viewModel.loadProjectChat(projectId)
    }

    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { ev ->
            when (ev) {
                is ChatEvent.NavigateToProjectDetails -> onNavigateToProjectDetails(ev.projectId)
                is ChatEvent.ShowError -> { /* TODO snackbar */ }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .windowInsetsPadding(WindowInsets.ime)
    ) {
        when (val s = state) {
            is ChatState.Loading -> LoadingOverlay(isLoading = true) {}
            is ChatState.Error -> ErrorItem(
                modifier = Modifier.fillMaxSize(),
                header = "Something Went Wrong",
                onClickRetry = { /* TODO */ }
            )
            is ChatState.Content -> ChatContent(
                isGenerating = s.isGenerating,
                messages = s.chatMessages,
                generatedProjectId = s.generatedProjectId,
                onNavigateBack = onNavigateBack,
                onGenerate = viewModel::generateApp,
                onOpenProject = viewModel::onOpenProjectClick
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatContent(
    isGenerating: Boolean,
    messages: List<ChatState.Content.ChatMessage>,
    generatedProjectId: String?,
    onNavigateBack: () -> Unit,
    onGenerate: (String) -> Unit,
    onOpenProject: (String) -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    // Очередь: показываем по одному анимируемому, неанимируемые пролетают сразу.
    var released by remember { mutableStateOf(0) }        // сколько элементов «выпущено» в UI
    var waitingAnimation by remember { mutableStateOf(false) }

    // Когда список растёт — выпускаем всё, что не требует анимации, и ровно один анимируемый.
    LaunchedEffect(messages.size) {
        // быстро пробегаем историю/юзер-сообщения без анимации
        while (released < messages.size) {
            val next = messages[released]
            if (next.shouldAnimate && !next.isUser) {
                waitingAnimation = true
                released += 1     // выпустили этот — и ждём его onComplete()
                break
            } else {
                released += 1     // не требует анимации — мгновенно показали и идём дальше
            }
        }
        // автоскролл
        delay(30)
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    // Когда прошлый анимируемый закончил — выпускаем следующий анимируемый (и между ними — все неаним.)
    fun onAnimatedBlockComplete() {
        waitingAnimation = false
        // запустить тот же цикл, что и в LaunchedEffect(messages.size), но локально
        // (пока есть новые элементы)
        // Эта логика короткая, поэтому можно прямо здесь:
        // NB: используем snapshot текущего messages
        var idx = released
        while (idx < messages.size) {
            val next = messages[idx]
            if (next.shouldAnimate && !next.isUser) {
                waitingAnimation = true
                idx += 1
                break
            } else {
                idx += 1
            }
        }
        released = idx
    }

    // Автоскролл на рост контента
    LaunchedEffect(scrollState.maxValue) {
        if (scrollState.maxValue > 0) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    val displayList = remember(messages, released) { messages.take(released) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text("Create New App", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .windowInsetsPadding(WindowInsets.ime),
                color = Color(0xFF1E1E1E),
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                if (isGenerating) "Generating your app..." else "Describe your app idea...",
                                color = Color.White.copy(alpha = if (isGenerating) 0.3f else 0.5f)
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = if (isGenerating) Color(0xFF1A1A1A) else Color(0xFF2A2A2A),
                            focusedContainerColor = if (isGenerating) Color(0xFF1A1A1A) else Color(0xFF2A2A2A),
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedTextColor = if (isGenerating) Color.White.copy(alpha = 0.5f) else Color.White,
                            focusedTextColor = if (isGenerating) Color.White.copy(alpha = 0.5f) else Color.White,
                            disabledContainerColor = Color(0xFF1A1A1A),
                            disabledTextColor = Color.White.copy(alpha = 0.5f),
                            disabledPlaceholderColor = Color.White.copy(alpha = 0.3f),
                            disabledIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(24.dp),
                        enabled = !isGenerating,
                        singleLine = true
                    )

                    FloatingActionButton(
                        onClick = {
                            if (prompt.isNotBlank() && !isGenerating) {
                                onGenerate(prompt)
                                prompt = ""
                            }
                        },
                        containerColor = if (isGenerating) Color(0xFF1A1A1A) else Color(0xFFE4A276),
                        contentColor = if (isGenerating) Color.White.copy(alpha = 0.3f) else Color.White
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send")
                    }
                }
            }
        },
        containerColor = Color.Black
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Spacer(Modifier.height(16.dp))

                displayList.forEach { msg ->
                    if (msg.shouldAnimate && !msg.isUser) {
                        AnimatedProgressBlock(
                            message = msg,
                            onComplete = { onAnimatedBlockComplete() }
                        )
                    } else {
                        ChatMessageBlock(message = msg)
                        // неанимируемые сами «пропихивают» очередь, так как выше в цикле мы их выпускаем пачкой
                    }
                    Spacer(Modifier.height(8.dp))
                }

                if (generatedProjectId != null && !isGenerating) {
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { onOpenProject(generatedProjectId) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE4A276))
                    ) { Text("Open your app") }
                }

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun AnimatedProgressBlock(
    message: ChatState.Content.ChatMessage,
    onComplete: () -> Unit
) {
    var shown by remember(message.id) { mutableStateOf(0) }
    val textToType = remember(message.message, message.type) { message.message }

    LaunchedEffect(textToType) {
        while (shown < textToType.length) {
            shown++
            delay(8)
        }
        delay(40)
        onComplete()
    }

    val (bg, textStyle) = when (message.type) {
        "code"  -> Color(0xFF1E2127) to MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontSize = MaterialTheme.typography.bodyMedium.fontSize * 0.9f,
            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.2f
        )
        "think" -> Color(0xFF2F2F2F) to MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
        else    -> Color.Transparent to MaterialTheme.typography.bodyMedium
    }

    val color = when (message.type) {
        "user"    -> Color.White
        "initial" -> Color(0xFFFFB74D)
        "plan"    -> Color(0xFF81C784)
        "file"    -> Color(0xFF4FC3F7)
        "done"    -> Color(0xFF4DB6AC)
        "build"   -> Color(0xFFFFB74D)
        "end"     -> Color(0xFF81C784)
        "tokens"  -> Color(0xFF9E9E9E)
        "code"    -> Color(0xFF98C379) // One Dark Pro green
        "think"   -> Color(0xFF90CAF9)
        "error"   -> Color(0xFFE57373)
        else      -> Color.White
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) { Text(text = textToType.take(shown), style = textStyle, color = color) }
}

@Composable
private fun ChatMessageBlock(
    message: ChatState.Content.ChatMessage,
    modifier: Modifier = Modifier
) {
    val (bg, textStyle) = when {
        message.isUser          -> Color(0xFF2A2A2A) to MaterialTheme.typography.bodyMedium
        message.type == "code"  -> Color(0xFF2F2F2F) to MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
        else                    -> Color(0xFF2F2F2F) to MaterialTheme.typography.bodyMedium
    }

    val color = when (message.type) {
        "user"    -> Color.White
        "initial" -> Color(0xFFFFB74D)
        "plan"    -> Color(0xFF81C784)
        "file"    -> Color(0xFF4FC3F7)
        "done"    -> Color(0xFF4DB6AC)
        "build"   -> Color(0xFFFFB74D)
        "end"     -> Color(0xFF81C784)
        "tokens"  -> Color(0xFF9E9E9E)
        "code"    -> Color(0xFF98C379) // One Dark Pro green
        "think"   -> Color(0xFF90CAF9)
        "error"   -> Color(0xFFE57373)
        else      -> Color.White
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) { Text(text = message.message, style = textStyle, color = color) }
}
