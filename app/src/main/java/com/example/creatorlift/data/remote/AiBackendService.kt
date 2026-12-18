package com.example.creatorlift.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

/**
 * Request/response DTOs for calling a secure Firebase Cloud Function / backend proxy
 * that holds the Gemini API key server-side.
 */
data class GenerateIdeasRequest(
    val niche: String,
    val audience: String,
    val platform: String,
    val languageCode: String,
    val topicHint: String
)

data class RemoteIdeaDto(
    val title: String,
    val hook: String,
    val description: String,
    val suggestedFormat: String,
    val callToAction: String
)

data class GenerateIdeasResponse(
    val ideas: List<RemoteIdeaDto>
)

data class GenerateCaptionsRequest(
    val topic: String,
    val niche: String,
    val platform: String,
    val languageCode: String
)

data class GenerateCaptionsResponse(
    val instagramCaption: String,
    val youtubeDescription: String,
    val reelsHooks: List<String>,
    val hashtags: List<String>,
    val callToAction: String
)

interface AiBackendService {
    @POST("generateIdeas")
    suspend fun generateIdeas(@Body request: GenerateIdeasRequest): GenerateIdeasResponse

    @POST("generateCaptions")
    suspend fun generateCaptions(@Body request: GenerateCaptionsRequest): GenerateCaptionsResponse

    companion object {
        /**
         * Set this to your deployed Firebase Cloud Function URL when ready
         * (e.g. "https://asia-south1-your-project.cloudfunctions.net/").
         * Leave blank to run in Local Demo AI Mode without network errors.
         */
        const val CONFIGURED_BACKEND_URL = ""

        fun create(baseUrl: String): AiBackendService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(AiBackendService::class.java)
        }
    }
}
