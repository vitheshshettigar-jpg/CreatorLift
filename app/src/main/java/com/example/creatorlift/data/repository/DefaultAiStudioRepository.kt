package com.example.creatorlift.data.repository

import android.content.Context
import com.example.creatorlift.data.local.CreatorLiftDatabase
import com.example.creatorlift.data.local.SavedIdeaEntity
import com.example.creatorlift.data.remote.AiBackendService
import com.example.creatorlift.data.remote.GenerateCaptionsRequest
import com.example.creatorlift.data.remote.GenerateIdeasRequest
import com.example.creatorlift.data.remote.LocalDemoAiGenerator
import com.example.creatorlift.domain.model.AppLanguage
import com.example.creatorlift.domain.model.CaptionBundle
import com.example.creatorlift.domain.model.ContentIdea
import com.example.creatorlift.domain.model.SavedAiItem
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class DefaultAiStudioRepository(
    context: Context,
    private val subscriptionRepository: SubscriptionRepository
) : AiStudioRepository {

    private val appContext = context.applicationContext
    private val savedIdeaDao = CreatorLiftDatabase.getInstance(appContext).savedIdeaDao()

    private val backendService: AiBackendService? =
        AiBackendService.CONFIGURED_BACKEND_URL
            .takeIf { it.isNotBlank() }
            ?.let { AiBackendService.create(it) }

    private val isFirebaseConfigured: Boolean
        get() = FirebaseApp.getApps(appContext).isNotEmpty()

    override fun observeSavedItems(uid: String): Flow<List<SavedAiItem>> {
        return savedIdeaDao.observeSavedItems(uid).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun generateIdeas(
        uid: String,
        niche: String,
        audience: String,
        platform: String,
        language: AppLanguage,
        topicHint: String
    ): Result<List<ContentIdea>> {
        if (!subscriptionRepository.canUseAiIdea()) {
            val limit = subscriptionRepository.currentPlanConfig().dailyIdeaLimit
            return Result.failure(
                DailyLimitReachedException(
                    "You have reached your daily limit of $limit AI ideas on ${subscriptionRepository.subscription.value.tier.displayName}."
                )
            )
        }

        val ideas = try {
            if (backendService != null) {
                val response = backendService.generateIdeas(
                    GenerateIdeasRequest(
                        niche = niche,
                        audience = audience,
                        platform = platform,
                        languageCode = language.code,
                        topicHint = topicHint
                    )
                )
                response.ideas.map {
                    ContentIdea(
                        id = UUID.randomUUID().toString(),
                        title = it.title,
                        hook = it.hook,
                        description = it.description,
                        suggestedFormat = it.suggestedFormat,
                        callToAction = it.callToAction,
                        language = language,
                        isDemoGenerated = false
                    )
                }
            } else {
                LocalDemoAiGenerator.generateIdeas(niche, audience, platform, language, topicHint)
            }
        } catch (_: Exception) {
            LocalDemoAiGenerator.generateIdeas(niche, audience, platform, language, topicHint)
        }

        subscriptionRepository.recordAiIdeaUsage(uid)
        return Result.success(ideas)
    }

    override suspend fun generateCaptions(
        uid: String,
        topic: String,
        niche: String,
        platform: String,
        language: AppLanguage
    ): Result<CaptionBundle> {
        if (!subscriptionRepository.canUseAiCaption()) {
            val limit = subscriptionRepository.currentPlanConfig().dailyCaptionLimit
            return Result.failure(
                DailyLimitReachedException(
                    "You have reached your daily limit of $limit AI captions on ${subscriptionRepository.subscription.value.tier.displayName}."
                )
            )
        }

        val bundle = try {
            if (backendService != null) {
                val res = backendService.generateCaptions(
                    GenerateCaptionsRequest(
                        topic = topic,
                        niche = niche,
                        platform = platform,
                        languageCode = language.code
                    )
                )
                CaptionBundle(
                    id = UUID.randomUUID().toString(),
                    topic = topic,
                    instagramCaption = res.instagramCaption,
                    youtubeDescription = res.youtubeDescription,
                    reelsHooks = res.reelsHooks,
                    hashtags = res.hashtags,
                    callToAction = res.callToAction,
                    language = language,
                    isDemoGenerated = false
                )
            } else {
                LocalDemoAiGenerator.generateCaptions(topic, niche, platform, language)
            }
        } catch (_: Exception) {
            LocalDemoAiGenerator.generateCaptions(topic, niche, platform, language)
        }

        subscriptionRepository.recordAiCaptionUsage(uid)
        return Result.success(bundle)
    }

    override suspend fun saveItem(item: SavedAiItem): Result<Unit> {
        savedIdeaDao.insertItem(SavedIdeaEntity.fromDomain(item))

        if (isFirebaseConfigured) {
            try {
                FirebaseFirestore.getInstance()
                    .collection("saved_ideas")
                    .document(item.id)
                    .set(
                        mapOf(
                            "id" to item.id,
                            "uid" to item.uid,
                            "type" to item.type.name,
                            "title" to item.title,
                            "content" to item.content,
                            "subtitle" to item.subtitle,
                            "languageCode" to item.languageCode,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()
            } catch (_: Exception) {
                // Offline Room cache already saved the item
            }
        }
        return Result.success(Unit)
    }

    override suspend fun deleteSavedItem(id: String, uid: String): Result<Unit> {
        savedIdeaDao.deleteItem(id, uid)
        if (isFirebaseConfigured) {
            try {
                FirebaseFirestore.getInstance()
                    .collection("saved_ideas")
                    .document(id)
                    .delete()
                    .await()
            } catch (_: Exception) {
                // Ignore remote delete error when offline
            }
        }
        return Result.success(Unit)
    }
}
