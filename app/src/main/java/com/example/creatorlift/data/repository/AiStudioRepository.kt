package com.example.creatorlift.data.repository

import com.example.creatorlift.domain.model.AppLanguage
import com.example.creatorlift.domain.model.CaptionBundle
import com.example.creatorlift.domain.model.ContentIdea
import com.example.creatorlift.domain.model.SavedAiItem
import kotlinx.coroutines.flow.Flow

class DailyLimitReachedException(message: String) : Exception(message)

interface AiStudioRepository {
    fun observeSavedItems(uid: String): Flow<List<SavedAiItem>>

    suspend fun generateIdeas(
        uid: String,
        niche: String,
        audience: String,
        platform: String,
        language: AppLanguage,
        topicHint: String
    ): Result<List<ContentIdea>>

    suspend fun generateCaptions(
        uid: String,
        topic: String,
        niche: String,
        platform: String,
        language: AppLanguage
    ): Result<CaptionBundle>

    suspend fun saveItem(item: SavedAiItem): Result<Unit>
    suspend fun deleteSavedItem(id: String, uid: String): Result<Unit>
}
