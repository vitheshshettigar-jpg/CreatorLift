package com.example.creatorlift.domain.model

data class ContentPerformanceItem(
    val title: String,
    val format: String,
    val viewsLabel: String,
    val engagementRate: String
)

data class CreatorAnalytics(
    val followerCountLabel: String,
    val reachLabel: String,
    val engagementRateLabel: String,
    val weeklyFollowerSeries: List<Int>,
    val weeklyReachSeries: List<Int>,
    val topContent: List<ContentPerformanceItem>,
    val isLiveConnectedData: Boolean,
    val sourceLabel: String
)
