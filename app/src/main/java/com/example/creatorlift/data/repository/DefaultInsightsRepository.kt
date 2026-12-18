package com.example.creatorlift.data.repository

import android.content.Context
import com.example.creatorlift.domain.model.ContentPerformanceItem
import com.example.creatorlift.domain.model.CreatorAnalytics
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Loads authorized creator analytics from Firestore `analytics/{uid}` when available,
 * and otherwise returns clearly-labeled sample demo analytics.
 */
class DefaultInsightsRepository(context: Context) : InsightsRepository {

    private val appContext = context.applicationContext
    private val isFirebaseConfigured: Boolean
        get() = FirebaseApp.getApps(appContext).isNotEmpty()

    override suspend fun getAnalytics(uid: String, niche: String, platform: String): Result<CreatorAnalytics> {
        if (isFirebaseConfigured && uid.isNotBlank()) {
            try {
                val doc = FirebaseFirestore.getInstance()
                    .collection("analytics")
                    .document(uid)
                    .get()
                    .await()

                if (doc.exists() && (doc.getBoolean("isLiveConnectedData") == true)) {
                    val followers = (doc.get("weeklyFollowerSeries") as? List<*>)
                        ?.mapNotNull { (it as? Number)?.toInt() }
                        ?: emptyList()
                    val reach = (doc.get("weeklyReachSeries") as? List<*>)
                        ?.mapNotNull { (it as? Number)?.toInt() }
                        ?: emptyList()

                    return Result.success(
                        CreatorAnalytics(
                            followerCountLabel = doc.getString("followerCountLabel") ?: "—",
                            reachLabel = doc.getString("reachLabel") ?: "—",
                            engagementRateLabel = doc.getString("engagementRateLabel") ?: "—",
                            weeklyFollowerSeries = followers,
                            weeklyReachSeries = reach,
                            topContent = emptyList(),
                            isLiveConnectedData = true,
                            sourceLabel = "Connected Platform Data"
                        )
                    )
                }
            } catch (_: Exception) {
                // Fall back to sample demo analytics when offline
            }
        }

        val cleanNiche = niche.ifBlank { "Creator Growth" }
        val cleanPlatform = platform.ifBlank { "Reels" }

        return Result.success(
            CreatorAnalytics(
                followerCountLabel = "2,480",
                reachLabel = "18.4K",
                engagementRateLabel = "6.8%",
                weeklyFollowerSeries = listOf(1820, 1910, 2040, 2150, 2260, 2390, 2480),
                weeklyReachSeries = listOf(9400, 11200, 10800, 13600, 15100, 16800, 18400),
                topContent = listOf(
                    ContentPerformanceItem(
                        title = "3 Mistakes Beginners Make in $cleanNiche",
                        format = "$cleanPlatform • 38s",
                        viewsLabel = "7.2K views",
                        engagementRate = "8.4% eng."
                    ),
                    ContentPerformanceItem(
                        title = "Zero-Budget Setup Tour",
                        format = "$cleanPlatform • 45s",
                        viewsLabel = "5.6K views",
                        engagementRate = "6.9% eng."
                    ),
                    ContentPerformanceItem(
                        title = "1-Minute Beginner Checklist",
                        format = "Carousel",
                        viewsLabel = "3.9K views",
                        engagementRate = "5.5% eng."
                    )
                ),
                isLiveConnectedData = false,
                sourceLabel = "Sample Analytics (Demo Data — Connect Authorized Platform API for Live Stats)"
            )
        )
    }
}
