package io.mosaic.ai.features.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.mosaic.ai.api.*
import io.mosaic.ai.features.chat.ChatState.Content
import io.mosaic.ai.features.chat.ChatState.Content.ChatMessage
import io.mosaic.ai.utils.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

sealed interface ChatState {
    data object Loading : ChatState
    data object Error : ChatState

    data class Content(
        val isGenerating: Boolean = false,
        val generatedProjectId: String? = null,
        val projectId: String? = null,
        val projectChat: ApiProjectChat? = null,
        val chatMessages: List<ChatMessage> = emptyList()
    ) : ChatState {
        data class ChatMessage(
            val id: String,
            val message: String,
            val type: String,            // user / initial / think / plan / code / file / done / build / end / tokens / error / assistant
            val isUser: Boolean,
            val createdAt: Long,
            val shouldAnimate: Boolean = true, // история false, новые true (для ассистента)
            val streamGroupKey: String? = null // для склейки стрим-чанков (например "think", "code:filename")
        )
    }
}

sealed interface ChatEvent {
    data class NavigateToProjectDetails(val projectId: String) : ChatEvent
    data class ShowError(val message: String) : ChatEvent
}

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: ApiRepository
) : ViewModel() {

    private val _state = MutableStateFlow<ChatState>(ChatState.Content())
    val state: StateFlow<ChatState> = _state.asStateFlow()

    private val _events = Channel<ChatEvent>()
    val events = _events.receiveAsFlow()

    private var currentGenerationJob: kotlinx.coroutines.Job? = null

    fun generateApp(prompt: String) {
        // отменяем предыдущую генерацию
        currentGenerationJob?.cancel()

        currentGenerationJob = viewModelScope.launch {
            try {
                val content = _state.value as? Content ?: return@launch

                // 1) кладём пользовательское сообщение (без анимации)
                val userMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    message = prompt,
                    type = "user",
                    isUser = true,
                    createdAt = System.currentTimeMillis(),
                    shouldAnimate = false
                )
                _state.value = content.copy(
                    isGenerating = true,
                    chatMessages = content.chatMessages + userMsg
                )

                // 2) запускаем стрим
                repository.generateApp(
                    StreamingGenerateRequest(
                        userId = Constants.USER_ID,
                        prompt = prompt,
                        projectId = content.projectId
                    )
                )
                    .flowOn(Dispatchers.IO)
                    .collect { resp ->
                        val s0 = _state.value as? Content ?: return@collect

                        when (resp) {
                            is InitialResponse -> {
                                appendNew(
                                    s0, ChatMessage(
                                        id = UUID.randomUUID().toString(),
                                        message = "🎨 ${resp.appName} ${resp.appEmoji}\n${resp.message}",
                                        type = "initial",
                                        isUser = false,
                                        createdAt = System.currentTimeMillis(),
                                        shouldAnimate = true
                                    )
                                )
                            }
                            is ThinkResponse -> {
                                upsertStreaming(
                                    s0,
                                    appendText = if (existsGroup(s0, "think")) "\n🤔 ${resp.message}" else "🤔 ${resp.message}",
                                    groupKey = "think",
                                    baseType = "think"
                                )
                            }
                            is TextResponse -> {
                                upsertStreaming(
                                    s0,
                                    appendText = resp.message,
                                    groupKey = "think",
                                    baseType = "think"
                                )
                            }
                            is PlanResponse -> {
                                val tasks = resp.tasks.joinToString("\n") { "  • ${it.description}" }
                                appendNew(
                                    s0, ChatMessage(
                                        id = UUID.randomUUID().toString(),
                                        message = "📋 Plan:\n$tasks",
                                        type = "plan",
                                        isUser = false,
                                        createdAt = System.currentTimeMillis(),
                                        shouldAnimate = true
                                    )
                                )
                            }
                            is CodeResponse -> {
                                val key = "code:${resp.filename}"
                                if (existsGroup(s0, key)) {
                                    // Если уже есть код с таким именем файла - дописываем контент
                                    upsertStreaming(
                                        s0,
                                        appendText = resp.content + if (resp.isEnd) "\n   Finished file" else "",
                                        groupKey = key,
                                        baseType = "code"
                                    )
                                } else {
                                    // Если это первый кусок кода - создаем новое сообщение
                                    appendNew(
                                        s0,
                                        ChatMessage(
                                            id = UUID.randomUUID().toString(),
                                            message = "📝 ${resp.filename}\n${resp.content}" + if (resp.isEnd) "\n   Finished file" else "",
                                            type = "code",
                                            isUser = false,
                                            createdAt = System.currentTimeMillis(),
                                            shouldAnimate = true,
                                            streamGroupKey = key
                                        )
                                    )
                                }
                            }
                            is CreateFileResponse -> {
                                appendNew(
                                    s0, ChatMessage(
                                        id = UUID.randomUUID().toString(),
                                        message = "📁 File created: ${resp.filename}",
                                        type = "file",
                                        isUser = false,
                                        createdAt = System.currentTimeMillis(),
                                        shouldAnimate = true
                                    )
                                )
                            }
                            is DoneResponse -> {
                                appendNew(
                                    s0, ChatMessage(
                                        id = UUID.randomUUID().toString(),
                                        message = "✅ ${resp.message}",
                                        type = "done",
                                        isUser = false,
                                        createdAt = System.currentTimeMillis(),
                                        shouldAnimate = true
                                    )
                                )
                            }
                            is BuildResponse -> {
                                appendNew(
                                    s0, ChatMessage(
                                        id = UUID.randomUUID().toString(),
                                        message = "🔨 ${resp.message}",
                                        type = "build",
                                        isUser = false,
                                        createdAt = System.currentTimeMillis(),
                                        shouldAnimate = true
                                    )
                                )
                            }
                            is StreamTokenUsage -> {
                                appendNew(
                                    s0, ChatMessage(
                                        id = UUID.randomUUID().toString(),
                                        message = "📊 Tokens - Input: ${resp.inputTokens}, Output: ${resp.outputTokens}",
                                        type = "tokens",
                                        isUser = false,
                                        createdAt = System.currentTimeMillis(),
                                        shouldAnimate = true
                                    )
                                )
                            }
                            is EndResponse -> {
                                appendNew(
                                    s0.copy(
                                        isGenerating = false,
                                        generatedProjectId = resp.apiResponse.projectId
                                    ),
                                    ChatMessage(
                                        id = UUID.randomUUID().toString(),
                                        message = if (!resp.apiResponse.wasChatOnly) "🎉 Success! Your app is ready!" else "🎉 Success!",
                                        type = "end",
                                        isUser = false,
                                        createdAt = System.currentTimeMillis(),
                                        shouldAnimate = true
                                    )
                                )
                                currentGenerationJob = null
                            }
                        }
                    }
            } catch (t: Throwable) {
                val s0 = _state.value as? Content ?: return@launch
                appendNew(
                    s0.copy(isGenerating = false),
                    ChatMessage(
                        id = UUID.randomUUID().toString(),
                        message = "❌ Error: ${t.message ?: "Unknown error"}",
                        type = "error",
                        isUser = false,
                        createdAt = System.currentTimeMillis(),
                        shouldAnimate = true
                    )
                )
                _events.trySend(ChatEvent.ShowError(t.message ?: "Generation failed"))
                currentGenerationJob = null
            }
        }
    }

    fun onOpenProjectClick(projectId: String) {
        viewModelScope.launch {
            _events.send(ChatEvent.NavigateToProjectDetails(projectId))
        }
    }

    fun loadProjectChat(projectId: String) {
        viewModelScope.launch {
            try {
                val project = repository.getProject(Constants.USER_ID, projectId)

                val chatMessages = project.chat?.messages?.map { apiMessage ->
                    when {
                        apiMessage.role == ChatRole.USER -> ChatMessage(
                            id = UUID.randomUUID().toString(),
                            message = apiMessage.content.orEmpty(),
                            type = "user",
                            isUser = true,
                            createdAt = apiMessage.createdAt,
                            shouldAnimate = false,
                            streamGroupKey = null
                        )

                        apiMessage.response != null -> {
                            val (message, type, key) = when (val r = apiMessage.response) {
                                is InitialResponse -> Triple("🎨 ${r.appName} ${r.appEmoji}\n${r.message}", "initial", null)
                                is ThinkResponse   -> Triple("🤔 ${r.message}", "think", "think")
                                is TextResponse    -> Triple(r.message, "think", "think")
                                is PlanResponse    -> {
                                    val tasks = r.tasks.joinToString("\n") { "  • ${it.description}" }
                                    Triple("📋 Plan:\n$tasks", "plan", null)
                                }
                                is CodeResponse    -> Triple("📝 ${r.filename}\n${r.content}", "code", "code:${r.filename}")
                                is CreateFileResponse -> Triple("📁 File created: ${r.filename}", "file", null)
                                is DoneResponse    -> Triple("✅ ${r.message}", "done", null)
                                is BuildResponse   -> Triple("🔨 ${r.message}", "build", null)
                                is EndResponse     -> Triple("🎉 Success!", "end", null)
                                is StreamTokenUsage-> Triple("📊 Tokens - Input: ${r.inputTokens}, Output: ${r.outputTokens}", "tokens", null)
                                else               -> Triple("", "", null)
                            }
                            ChatMessage(
                                id = UUID.randomUUID().toString(),
                                message = message,
                                type = type,
                                isUser = false,
                                createdAt = apiMessage.createdAt,
                                shouldAnimate = false,
                                streamGroupKey = key
                            )
                        }

                        else -> ChatMessage(
                            id = UUID.randomUUID().toString(),
                            message = apiMessage.content.orEmpty(),
                            type = "assistant",
                            isUser = false,
                            createdAt = apiMessage.createdAt,
                            shouldAnimate = false,
                            streamGroupKey = null
                        )
                    }
                }.orEmpty()

                _state.value = when (val current = _state.value) {
                    is Content -> current.copy(
                        projectId = projectId,
                        projectChat = project.chat,
                        chatMessages = chatMessages
                    )
                    else -> Content(
                        projectId = projectId,
                        projectChat = project.chat,
                        chatMessages = chatMessages
                    )
                }
            } catch (e: Exception) {
                _events.send(ChatEvent.ShowError(e.message ?: "Failed to load project chat"))
            }
        }
    }

    // ---------- helpers ----------

    private fun appendNew(s0: Content, msg: ChatMessage) {
        _state.value = s0.copy(chatMessages = s0.chatMessages + msg)
    }

    private fun existsGroup(s0: Content, key: String): Boolean =
        s0.chatMessages.any { it.streamGroupKey == key && !it.isUser }

    private fun upsertStreaming(
        s0: Content,
        appendText: String,
        groupKey: String,
        baseType: String
    ) {
        val idx = s0.chatMessages.indexOfLast { it.streamGroupKey == groupKey && !it.isUser }
        if (idx >= 0) {
            val old = s0.chatMessages[idx]
            val updated = old.copy(message = old.message + appendText)
            val newList = s0.chatMessages.toMutableList().apply { set(idx, updated) }
            _state.value = s0.copy(chatMessages = newList)
        } else {
            // первый чанк
            val msg = ChatMessage(
                id = UUID.randomUUID().toString(),
                message = appendText,
                type = baseType,
                isUser = false,
                createdAt = System.currentTimeMillis(),
                shouldAnimate = true,
                streamGroupKey = groupKey
            )
            _state.value = s0.copy(chatMessages = s0.chatMessages + msg)
        }
    }
}
