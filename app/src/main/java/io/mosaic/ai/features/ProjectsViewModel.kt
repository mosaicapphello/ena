package io.mosaic.ai.features

import android.util.Log.e
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.mosaic.ai.api.ApiRepository
import io.mosaic.ai.api.BuildResponse
import io.mosaic.ai.api.CodeResponse
import io.mosaic.ai.api.CreateFileResponse
import io.mosaic.ai.api.DoneResponse
import io.mosaic.ai.api.EndResponse
import io.mosaic.ai.api.InitialResponse
import io.mosaic.ai.api.PlanResponse
import io.mosaic.ai.api.ProjectResponse
import io.mosaic.ai.api.StreamTokenUsage
import io.mosaic.ai.api.StreamingGenerateRequest
import io.mosaic.ai.api.TextResponse
import io.mosaic.ai.api.ThinkResponse
import io.mosaic.ai.api.VibeUserResponse
import io.mosaic.ai.features.ProjectsState.GenerationProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import io.mosaic.ai.utils.Constants
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ProjectsState {
    data object Loading : ProjectsState
    data object Error : ProjectsState
    data class GenerationProgress(
        val message: String,
        val type: String
    )

    data class Content(
        val projects: List<ProjectResponse>,
        val user: VibeUserResponse,
        val isGenerating: Boolean = false,
        val isRefreshing: Boolean = false,
        val showPromptSheet: Boolean = false,
        val isEditMode: Boolean = false,
        val showEditSheet: Boolean = false,
        val editingProject: ProjectResponse? = null,
        val isEditing: Boolean = false,
        val generationProgress: List<GenerationProgress> = emptyList(),
        val generatedProjectId: String? = null // ID of generated project for "Open" button
    ) : ProjectsState
}

sealed interface ProjectsEvent {
    data class NavigateToProjectDetails(val projectId: String) : ProjectsEvent
    data class NavigateToChat(val projectId: String) : ProjectsEvent
    data class ShowError(val message: String) : ProjectsEvent
}

@HiltViewModel
class ProjectsViewModel @Inject constructor(
    private val repository: ApiRepository
) : ViewModel() {

    private val _state = MutableStateFlow<ProjectsState>(ProjectsState.Loading)
    val state: StateFlow<ProjectsState> = _state.asStateFlow()

    private val _events = Channel<ProjectsEvent>()
    val events = _events.receiveAsFlow()

    init {
        loadData()
    }

    private fun loadData(isRefresh: Boolean = false) {
        viewModelScope.launch {
            try {
                if (isRefresh) {
                    val currentState = _state.value as? ProjectsState.Content ?: return@launch
                    _state.value = currentState.copy(isRefreshing = true)
                }

                val projects = repository.getUserProjects(Constants.USER_ID)
                val user = repository.getUserProfile(Constants.USER_ID)
                
                _state.value = when (val currentState = _state.value) {
                    is ProjectsState.Content -> currentState.copy(
                        projects = projects,
                        user = user,
                        isRefreshing = false
                    )
                    else -> ProjectsState.Content(projects, user)
                }
                    } catch (e: Exception) {
                when (val currentState = _state.value) {
                    is ProjectsState.Content -> {
                        _state.value = currentState.copy(isRefreshing = false)
                        _events.send(ProjectsEvent.ShowError(e.message ?: "Unknown error"))
                    }
                    else -> {
                        _state.value = ProjectsState.Error
                        _events.send(ProjectsEvent.ShowError(e.message ?: "Unknown error"))
                    }
                }
            }
        }
    }

    fun refresh() {
        loadData(isRefresh = true)
    }

    fun showPromptSheet() {
        val currentState = _state.value as? ProjectsState.Content ?: return
        _state.value = currentState.copy(showPromptSheet = true)
    }

    fun hidePromptSheet() {
        val currentState = _state.value as? ProjectsState.Content ?: return
        _state.value = currentState.copy(
            showPromptSheet = false,
            generatedProjectId = null,
            generationProgress = emptyList()
        )
    }

    fun generateApp(prompt: String) {
        viewModelScope.launch {
            try {
                val currentState = _state.value as? ProjectsState.Content ?: return@launch
                _state.value = currentState.copy(
                    isGenerating = true,
                    generationProgress = emptyList()
                )

                repository.generateApp(StreamingGenerateRequest(Constants.USER_ID, "single line hello world app"))
                    .flowOn(Dispatchers.IO)
                    .collect { response ->
                        println("RECEIVED: $response")
                        val updatedState = _state.value as? ProjectsState.Content ?: return@collect
                        val currentProgress = updatedState.generationProgress.toMutableList()

                        when (response) {
                            is InitialResponse -> {
                                currentProgress.add(
                                    GenerationProgress(
                                        "🎨 ${response.appName} ${response.appEmoji}\n${response.message}",
                                        "initial"
                                    )
                                )
                                _state.value =
                                    updatedState.copy(generationProgress = currentProgress)
                            }

                            is ThinkResponse -> {
                                currentProgress.add(
                                    GenerationProgress(
                                        "🤔 ${response.message}",
                                        "think"
                                    )
                                )
                                _state.value =
                                    updatedState.copy(generationProgress = currentProgress)
                            }

                            is PlanResponse -> {
                                val tasks =
                                    response.tasks.joinToString("\n") { "  • ${it.description}" }
                                currentProgress.add(
                                    GenerationProgress(
                                        "📋 Plan:\n$tasks",
                                        "plan"
                                    )
                                )
                                _state.value =
                                    updatedState.copy(generationProgress = currentProgress)
                            }

                            is CodeResponse -> {
                                currentProgress.add(
                                    GenerationProgress(
                                        "📝 ${response.filename}\n${response.content}" + if (response.isEnd) "\n   Finished file" else "",
                                        "code"
                                    )
                                )
                                _state.value =
                                    updatedState.copy(generationProgress = currentProgress)
                            }

                            is CreateFileResponse -> {
                                currentProgress.add(
                                    GenerationProgress(
                                        "📁 File created: ${response.filename}",
                                        "file"
                                    )
                                )
                                _state.value =
                                    updatedState.copy(generationProgress = currentProgress)
                            }

                            is DoneResponse -> {
                                currentProgress.add(
                                    GenerationProgress(
                                        "✅ ${response.message}",
                                        "done"
                                    )
                                )
                                _state.value =
                                    updatedState.copy(generationProgress = currentProgress)
                            }

                            is BuildResponse -> {
                                currentProgress.add(
                                    GenerationProgress(
                                        "🔨 ${response.message}",
                                        "build"
                                    )
                                )
                                _state.value =
                                    updatedState.copy(generationProgress = currentProgress)
                            }

                            is EndResponse -> {
                                currentProgress.add(
                                    GenerationProgress(
                                        "🎉 Success!",
                                        "end"
                                    )
                                )
                                _state.value = updatedState.copy(
                                    isGenerating = false,
                                    showPromptSheet = false,
                                    generationProgress = currentProgress,
                                    generatedProjectId = response.apiResponse.projectId
                                )
                                // Refresh projects list
                                loadData(isRefresh = true)
                            }

                            is StreamTokenUsage -> {
                                currentProgress.add(
                                    GenerationProgress(
                                        "📊 Tokens - Input: ${response.inputTokens}, Output: ${response.outputTokens}",
                                        "tokens"
                                    )
                                )
                                _state.value =
                                    updatedState.copy(generationProgress = currentProgress)
                            }

                            is TextResponse ->
                            {
                                currentProgress.add(
                                    GenerationProgress(
                                        "${response.message}",
                                        "think"
                                    )
                                )
                                _state.value =
                                    updatedState.copy(generationProgress = currentProgress)
                            }
                        }
                    }
            } catch (e: Throwable) {
                println("GENERATION ERROR: $e")
                val errorState = _state.value as? ProjectsState.Content ?: return@launch
                val errorProgress = errorState.generationProgress.toMutableList()
                errorProgress.add(
                    GenerationProgress(
                        "❌ Error: ${e.message ?: "Unknown error"}",
                        "error"
                    )
                )
                _state.value = errorState.copy(
                    isGenerating = false,
                    generationProgress = errorProgress
                )
                _events.send(ProjectsEvent.ShowError(e.message ?: "Generation failed"))
            }
        }
    }

    fun onProjectClick(projectId: String, wasChatOnly: Boolean) {
        viewModelScope.launch {
            if (wasChatOnly) {
                _events.send(ProjectsEvent.NavigateToChat(projectId))
            } else {
                _events.send(ProjectsEvent.NavigateToProjectDetails(projectId))
            }
        }
    }

    fun onRetry() {
        loadData()
    }

    fun toggleEditMode() {
        val currentState = _state.value as? ProjectsState.Content ?: return
        _state.value = currentState.copy(isEditMode = !currentState.isEditMode)
    }

    fun showEditSheet(project: ProjectResponse) {
        val currentState = _state.value as? ProjectsState.Content ?: return
        _state.value = currentState.copy(
            showEditSheet = true,
            editingProject = project
        )
    }

    fun hideEditSheet() {
        val currentState = _state.value as? ProjectsState.Content ?: return
        _state.value = currentState.copy(
            showEditSheet = false,
            editingProject = null,
            isEditing = false
        )
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            try {
                repository.deleteProject(Constants.USER_ID, projectId)
                loadData() // Reload projects after deletion
            } catch (e: Exception) {
                _events.send(ProjectsEvent.ShowError(e.message ?: "Failed to delete project"))
            }
        }
    }

    fun editProject(name: String, emoji: String) {
        viewModelScope.launch {
            try {
                val currentState = _state.value as? ProjectsState.Content ?: return@launch
                val project = currentState.editingProject ?: return@launch
                
                _state.value = currentState.copy(isEditing = true)
                
                // Call API to update project
                repository.updateProject(
                    userId = Constants.USER_ID,
                    projectId = project.projectId,
                    name = name,
                    emoji = emoji
                )
                
                // Reload data and close sheet
                loadData()
                hideEditSheet()
            } catch (e: Exception) {
                val currentState = _state.value as? ProjectsState.Content ?: return@launch
                _state.value = currentState.copy(isEditing = false)
                _events.send(ProjectsEvent.ShowError(e.message ?: "Failed to edit project"))
            }
        }
    }
} 