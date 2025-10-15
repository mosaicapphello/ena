package io.mosaic.ai.navigation

import kotlinx.serialization.Serializable

@Serializable
data object ProjectsScreen

@Serializable
data class ChatScreen(
    val projectId: String? = null
)

@Serializable
data class ProjectDetailsScreen(
    val id: String
)
