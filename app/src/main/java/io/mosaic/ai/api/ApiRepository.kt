package io.mosaic.ai.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources
import java.util.concurrent.TimeUnit


interface ApiRepository {
    suspend fun generateApp(requestBody: StreamingGenerateRequest): Flow<StreamResponse>
    suspend fun getUserProjects(userId: String): List<ProjectResponse>
    suspend fun getProject(userId: String, projectId: String): ProjectResponse
    suspend fun getUserProfile(userId: String): VibeUserResponse
    suspend fun getProjectVersions(userId: String, projectId: String): List<ProjectVersionResponse>
    suspend fun deleteProject(userId: String, projectId: String)
    suspend fun rollbackVersion(userId: String, projectId: String, versionId: String): ApiResponse
    suspend fun updateProject(
        userId: String,
        projectId: String,
        name: String,
        emoji: String
    ): ApiResponse
}

class ApiRepositoryImpl @Inject constructor(
    private val client: HttpClient,
) : ApiRepository {
    private val baseUrl: String = "https://choizzy.io"
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val okHttpClient = OkHttpClient.Builder()
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .connectTimeout(60, TimeUnit.SECONDS)
        .build()

    override suspend fun generateApp(requestBody: StreamingGenerateRequest): Flow<StreamResponse> = channelFlow {

        val jsonBody = json.encodeToString(requestBody)

        val httpRequest = Request.Builder()
            .url("$baseUrl/api/vibeApp/generate/stream")
            .post(jsonBody.toRequestBody("application/json".toMediaType()))
            .build()

        val eventSource = EventSources.createFactory(okHttpClient.newBuilder()
            .connectTimeout(0, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.SECONDS)
            .writeTimeout(0, TimeUnit.SECONDS)
            .build())
            .newEventSource(
                httpRequest,
                object : EventSourceListener() {
                    override fun onEvent(
                        eventSource: EventSource,
                        id: String?,
                        type: String?,
                        data: String
                    ) {
                        try {
                            val baseJson = json.parseToJsonElement(data).jsonObject
                            val responseType = baseJson["type"]?.jsonPrimitive?.content
                            println("event: $responseType")
                            val parsed = when (responseType) {
                                "initial" -> json.decodeFromString<InitialResponse>(data)
                                "think" -> json.decodeFromString<ThinkResponse>(data)
                                "plan" -> json.decodeFromString<PlanResponse>(data)
                                "code" -> json.decodeFromString<CodeResponse>(data)
                                "create_file" -> json.decodeFromString<CreateFileResponse>(data)
                                "done" -> json.decodeFromString<DoneResponse>(data)
                                "build" -> json.decodeFromString<BuildResponse>(data)
                                "end" -> json.decodeFromString<EndResponse>(data)
                                "usage" -> json.decodeFromString<StreamTokenUsage>(data)
                                "text" -> json.decodeFromString<TextResponse>(data)
                                else -> null
                            }

                            if (parsed != null) {
                                trySend(parsed)
                                println(">>> SENT TO FLOW: $parsed")

                                // Если это EndResponse - закрываем стрим
                                if (parsed is EndResponse) {
                                    close()
                                    eventSource.cancel()
                                    return
                                }
                            }
                        } catch (t: Throwable) {

                        }
                    }

                            override fun onFailure(
                                eventSource: EventSource,
                                t: Throwable?,
                                response: Response?
                            ) {
                                println("EVENT ERROR: $t")
                                close(t ?: Exception("Unknown error"))
                            }
                    }
            )

        awaitClose {
            println("Channel closed, cancelling EventSource")
            eventSource.cancel()
        }
    }


    override suspend fun getUserProjects(userId: String): List<ProjectResponse> {
        return client.get("/api/vibeApp/projects") {
            parameter("userId", userId)
        }.body()
    }

    override suspend fun getProject(userId: String, projectId: String): ProjectResponse {
        return client.get("/api/vibeApp/project") {
            parameter("userId", userId)
            parameter("projectId", projectId)
        }.body()
    }

    override suspend fun getUserProfile(userId: String): VibeUserResponse {
        return client.get("/api/vibeApp/profile") {
            parameter("userId", userId)
        }.body()
    }

    override suspend fun getProjectVersions(
        userId: String,
        projectId: String
    ): List<ProjectVersionResponse> {
        return client.get("/api/vibeApp/projects/versions") {
            parameter("userId", userId)
            parameter("projectId", projectId)
        }.body()
    }

    override suspend fun deleteProject(userId: String, projectId: String) {
        client.get("/api/vibeApp/projects/delete") {
            parameter("userId", userId)
            parameter("projectId", projectId)
        }
    }

    override suspend fun rollbackVersion(
        userId: String,
        projectId: String,
        versionId: String
    ): ApiResponse {
        return client.post("/api/vibeApp/projects/$projectId/rollback/$versionId") {
            parameter("userId", userId)
        }.body()
    }

    override suspend fun updateProject(
        userId: String,
        projectId: String,
        name: String,
        emoji: String
    ): ApiResponse {
        return client.post("/api/vibeApp/projects/$projectId/update") {
            parameter("userId", userId)
            contentType(ContentType.Application.Json)
            setBody(
                mapOf(
                    "name" to name,
                    "emoji" to emoji
                )
            )
        }.body()
    }
} 