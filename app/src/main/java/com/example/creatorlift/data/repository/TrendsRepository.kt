package com.example.creatorlift.data.repository

import com.example.creatorlift.domain.model.TrendsFeed

interface TrendsRepository {
    suspend fun getTrends(nicheFilter: String?): Result<TrendsFeed>
}
