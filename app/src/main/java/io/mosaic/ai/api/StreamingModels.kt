package io.mosaic.ai.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StreamingGenerateRequest(
    val userId: String,
    val prompt: String,
    val projectId: String? = null,
)

///// SCOPE STEPS //////
enum class StreamingType(val value: String) {
    INITIAL("initial"),
    THINK("think"),
    TEXT("text"),
    PLAN("plan"),
    CREATE_FILE("create_file"),
    CODE("code"),
    DONE("done"),
    BUILD("build"),
    END("end"),
    STREAM_END("stream_end");
}



@Serializable
sealed class StreamResponse

@Serializable
@SerialName("initial")
data class InitialResponse(
    val message: String,
    val appName: String,
    val appEmoji: String
) : StreamResponse()

@Serializable
@SerialName("think")
data class ThinkResponse(
    val message: String
) : StreamResponse()

@Serializable
@SerialName("text")
data class TextResponse(
    val message: String
) : StreamResponse()

@Serializable
@SerialName("plan")
data class PlanResponse(
    val tasks: List<PlanTask>
) : StreamResponse()

@Serializable
data class PlanTask(
    val id: String,
    val description: String
)

@Serializable
@SerialName("code")
data class CodeResponse(
    val filename: String,
    val content: String,
    val isEnd: Boolean,
) : StreamResponse()

@Serializable
@SerialName("done")
data class DoneResponse(
    val message: String
) : StreamResponse()

@Serializable
@SerialName("build")
data class BuildResponse(
    val message: String
) : StreamResponse()

@Serializable
@SerialName("end")
data class EndResponse(
    val message: String,
    val apiResponse: ApiResponse,
) : StreamResponse()

@Serializable
@SerialName("create_file")
data class CreateFileResponse(
    val filename: String,
    val description: String
) : StreamResponse()

@Serializable
@SerialName("stream_end")
data class StreamTokenUsage(
    val inputTokens: Int,
    val outputTokens: Int,
): StreamResponse()