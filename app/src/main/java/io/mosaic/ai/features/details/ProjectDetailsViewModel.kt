package io.mosaic.ai.features.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.mosaic.ai.api.ApiRepository
import io.mosaic.ai.api.ProjectResponse
import io.mosaic.ai.api.ProjectVersionResponse
import io.mosaic.ai.api.StreamingGenerateRequest
import io.mosaic.ai.utils.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

sealed interface ProjectDetailsState {
    data object Loading : ProjectDetailsState
    data object Error : ProjectDetailsState
    data class Content(
        val project: ProjectResponse,
        val versions: List<ProjectVersionResponse> = emptyList(),
        val isGenerating: Boolean = false,
        val isRollbackLoading: Boolean = false,
        val rollbackingVersionId: String? = null,
        val showPromptSheet: Boolean = false,
        val showVersionsSheet: Boolean = false,
        val currentVersionId: String? = project.versionId // Track current version
    ) : ProjectDetailsState
}

sealed interface ProjectDetailsEvent {
    data object NavigateBack : ProjectDetailsEvent
    data class NavigateToVersions(val projectId: String) : ProjectDetailsEvent
    data class NavigateToChat(val projectId: String) : ProjectDetailsEvent
    data class ShowError(val message: String) : ProjectDetailsEvent
    data class ReloadWebView(val url: String) : ProjectDetailsEvent
}

@HiltViewModel
class ProjectDetailsViewModel @Inject constructor(
    private val repository: ApiRepository
) : ViewModel() {

    private val _state = MutableStateFlow<ProjectDetailsState>(ProjectDetailsState.Loading)
    val state: StateFlow<ProjectDetailsState> = _state.asStateFlow()

    private val _events = Channel<ProjectDetailsEvent?>()
    val events = _events.receiveAsFlow()

    fun loadProject(projectId: String) {
        viewModelScope.launch {
            try {
                // Use the new getProject endpoint to fetch project details
                val project = repository.getProject(Constants.USER_ID, projectId)
                val versions = repository.getProjectVersions(Constants.USER_ID, projectId)
                    .distinctBy { it.versionId } // Ensure unique versions

                _state.value = ProjectDetailsState.Content(
                    project = project,
                    versions = versions,
                    currentVersionId = project.versionId ?: "" // Use the current version from project
                )

                // If we have a frontend URL, notify the WebView to reload
                if (project.url.isNotEmpty()) {
                    _events.send(ProjectDetailsEvent.ReloadWebView(project.url))
                }
            } catch (e: Exception) {
                _state.value = ProjectDetailsState.Error
                _events.send(ProjectDetailsEvent.ShowError(e.message ?: "Unknown error"))
            }
        }
    }

    fun onBackClick() {
        viewModelScope.launch {
            _events.send(ProjectDetailsEvent.NavigateBack)
        }
    }

    fun showPromptSheet() {
        val currentState = _state.value as? ProjectDetailsState.Content ?: return
        _state.value = currentState.copy(showPromptSheet = true)
    }

    fun hidePromptSheet() {
        val currentState = _state.value as? ProjectDetailsState.Content ?: return
        _state.value = currentState.copy(showPromptSheet = false)
    }

    fun onEditClick() {
        val currentState = _state.value as? ProjectDetailsState.Content ?: return
        viewModelScope.launch {
            _events.send(ProjectDetailsEvent.NavigateToChat(currentState.project.projectId))
        }
    }

    fun generateNewVersion(prompt: String) {
        viewModelScope.launch {
            try {
                val currentState = _state.value as? ProjectDetailsState.Content ?: return@launch
                _state.value = currentState.copy(isGenerating = true)

                val request = StreamingGenerateRequest(
                    userId = Constants.USER_ID,
                    prompt = prompt,
                    projectId = currentState.project.projectId
                )

                val response = repository.generateApp(request)
                
                // Update state with new version
//                _state.value = currentState.copy(
//                    isGenerating = false,
//                    showPromptSheet = false,
//                    project = currentState.project.copy(
//                        url = response.frontendUrl,
//                        currentVersionId = response.projectId // Using projectId as version id
//                    ),
//                    currentVersionId = response.projectId
//                )
//
//                // Reload full project data in background
//                loadProject(response.projectId)
            } catch (e: Exception) {
                val currentState = _state.value as? ProjectDetailsState.Content ?: return@launch
                _state.value = currentState.copy(isGenerating = false)
                _events.send(ProjectDetailsEvent.ShowError(e.message ?: "Unknown error"))
            }
        }
    }

    fun showVersionsSheet() {
        val currentState = _state.value as? ProjectDetailsState.Content ?: return
        _state.value = currentState.copy(showVersionsSheet = true)
    }

    fun hideVersionsSheet() {
        val currentState = _state.value as? ProjectDetailsState.Content ?: return
        _state.value = currentState.copy(showVersionsSheet = false)
    }

    fun onVersionsClick() {
        showVersionsSheet()
    }

    fun rollbackVersion(versionId: String) {
        viewModelScope.launch {
            try {
                val currentState = _state.value as? ProjectDetailsState.Content ?: return@launch
                _state.value = currentState.copy(
                    isRollbackLoading = true,
                    rollbackingVersionId = versionId
                )

                val response = repository.rollbackVersion(
                    userId = Constants.USER_ID,
                    projectId = currentState.project.projectId,
                    versionId = versionId
                )
                
                // After rollback, fetch the latest project data
                val updatedProject = repository.getProject(Constants.USER_ID, currentState.project.projectId)
                
                _state.value = currentState.copy(
                    isRollbackLoading = false,
                    showVersionsSheet = false,
                    project = updatedProject,
                    currentVersionId = versionId
                )
                
                // Notify WebView to reload with new URL
                if (updatedProject.url.isNotEmpty()) {
                    _events.send(ProjectDetailsEvent.ReloadWebView(updatedProject.url))
                }
            } catch (e: Exception) {
                val currentState = _state.value as? ProjectDetailsState.Content ?: return@launch
                _state.value = currentState.copy(
                    isRollbackLoading = false,
                    rollbackingVersionId = null
                )
                _events.send(ProjectDetailsEvent.ShowError(e.message ?: "Unknown error"))
            }
        }
    }

    // No longer needed with Channel
    fun onEventHandled() {}
}