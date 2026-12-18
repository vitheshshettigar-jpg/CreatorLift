package com.example.creatorlift.data.repository

import com.example.creatorlift.domain.model.CreatorAnalytics

interface InsightsRepository {
    suspend fun getAnalytics(uid: String, niche: String, platform: String): Result<CreatorAnalytics>
}
