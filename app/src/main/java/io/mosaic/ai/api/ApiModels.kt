package io.mosaic.ai.api

import kotlinx.serialization.Serializable


@Serializable
data class ApiResponse(
    val projectId: String,
    val creditsUsed: Int,
    val frontendUrl: String?,
    val name: String?,
    val emoji: String?,
    val wasChatOnly: Boolean = false
)

@Serializable
data class UpdateProjectRequest(
    val name: String? = null,
    val emoji: String? = null
)

@Serializable
data class ApiChatMessage(
    val role: ChatRole,
    val content: String? = null,
    val response: StreamResponse? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class ApiProjectChat(
    val messages: List<ApiChatMessage> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class ProjectResponse(
    val projectId: String,
    val name: String,
    val emoji: String,
    val url: String,
    val createdAt: Long,
    val updatedAt: Long?,
    val status: String,
    val wasChatOnly: Boolean,
    val versionId: String?,
    val chat: ApiProjectChat? = null
)

@Serializable
data class VibeUserResponse(
    val id: String,
    val credits: Int,
    val createdAt: Long,
)

@Serializable
data class ProjectVersionResponse(
    val versionId: String,
    val prompt: String,
    val createdAt: Long,
)

@Serializable
enum class ChatRole {
    USER,
    ASSISTANT
}