package com.example.creatorlift.domain.model

data class TrendingTopic(
    val id: String,
    val title: String,
    val niche: String,
    val description: String,
    val suggestedFormat: String,
    val hashtags: List<String>,
    val isRising: Boolean = false,
    val isProOnly: Boolean = false,
    val isLiveApiData: Boolean = false
)

data class TrendsFeed(
    val topics: List<TrendingTopic>,
    val isLiveApiData: Boolean,
    val sourceLabel: String
)
