package com.example.creatorlift.data.repository

import android.content.Context
import com.example.creatorlift.domain.model.TrendingTopic
import com.example.creatorlift.domain.model.TrendsFeed
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Loads trending topics from Firestore `trends` collection if populated,
 * and otherwise provides clearly-labeled sample/demo trends for offline & MVP testing.
 */
class DefaultTrendsRepository(context: Context) : TrendsRepository {

    private val appContext = context.applicationContext
    private val isFirebaseConfigured: Boolean
        get() = FirebaseApp.getApps(appContext).isNotEmpty()

    override suspend fun getTrends(nicheFilter: String?): Result<TrendsFeed> {
        if (isFirebaseConfigured) {
            try {
                val snapshot = FirebaseFirestore.getInstance()
                    .collection("trends")
                    .get()
                    .await()

                if (!snapshot.isEmpty) {
                    val remoteTopics = snapshot.documents.mapNotNull { doc ->
                        val title = doc.getString("title") ?: return@mapNotNull null
                        TrendingTopic(
                            id = doc.id,
                            title = title,
                            niche = doc.getString("niche") ?: "General",
                            description = doc.getString("description").orEmpty(),
                            suggestedFormat = doc.getString("suggestedFormat") ?: "Short Video",
                            hashtags = (doc.get("hashtags") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                            isRising = doc.getBoolean("isRising") ?: false,
                            isProOnly = doc.getBoolean("isProOnly") ?: false,
                            isLiveApiData = doc.getBoolean("isLiveApiData") ?: false
                        )
                    }.filter { topic ->
                        nicheFilter.isNullOrBlank() ||
                            nicheFilter.equals("All", ignoreCase = true) ||
                            topic.niche.equals(nicheFilter, ignoreCase = true)
                    }

                    if (remoteTopics.isNotEmpty()) {
                        val hasLive = remoteTopics.any { it.isLiveApiData }
                        return Result.success(
                            TrendsFeed(
                                topics = remoteTopics,
                                isLiveApiData = hasLive,
                                sourceLabel = if (hasLive) "Live Firestore Trends" else "Curated Sample Trends (Firestore)"
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                // Fall back to local sample trends when offline
            }
        }

        val filteredDemo = sampleDemoTrends.filter { topic ->
            nicheFilter.isNullOrBlank() ||
                nicheFilter.equals("All", ignoreCase = true) ||
                topic.niche.equals(nicheFilter, ignoreCase = true)
        }

        return Result.success(
            TrendsFeed(
                topics = filteredDemo.ifEmpty { sampleDemoTrends },
                isLiveApiData = false,
                sourceLabel = "Sample / Demo Trends (Not Live Real-Time Data)"
            )
        )
    }

    private val sampleDemoTrends = listOf(
        TrendingTopic(
            id = "trend_1",
            title = "Zero-Budget Creator Setup Tours",
            niche = "Tech & Gadgets",
            description = "Creators showing how they shoot crisp reels with a budget phone, window light, and a ₹300 mic.",
            suggestedFormat = "30-sec Desk Tour + Gear Breakdown",
            hashtags = listOf("#CreatorSetup", "#BudgetTech", "#PhoneFilmmaking"),
            isRising = true,
            isProOnly = false
        ),
        TrendingTopic(
            id = "trend_2",
            title = "60-Second Exam & Study Hacks",
            niche = "Education & Study Tips",
            description = "Quick memory frameworks and daily revision timetables tailored for Indian college & competitive exam students.",
            suggestedFormat = "Talking Head + Screen Checklist",
            hashtags = listOf("#StudyTips", "#StudentLifeIndia", "#ExamPrep"),
            isRising = true,
            isProOnly = false
        ),
        TrendingTopic(
            id = "trend_3",
            title = "Regional Street Food Under ₹50",
            niche = "Cooking & Street Food",
            description = "Local hidden-gem food spots and quick 3-ingredient home recipes with strong local hooks.",
            suggestedFormat = "Fast-Cut POV + Voiceover",
            hashtags = listOf("#LocalFood", "#StreetFoodIndia", "#QuickRecipe"),
            isRising = false,
            isProOnly = false
        ),
        TrendingTopic(
            id = "trend_4",
            title = "AI Tools for Everyday Productivity",
            niche = "Tech & Gadgets",
            description = "Practical 3-step workflows using free AI tools for students, freelancers, and small shop owners.",
            suggestedFormat = "Screen Recording + Bold Subtitles",
            hashtags = listOf("#AITools", "#Productivity", "#TechHindi"),
            isRising = true,
            isProOnly = true
        ),
        TrendingTopic(
            id = "trend_5",
            title = "First Salary & Micro-Saving Rules",
            niche = "Personal Finance",
            description = "Simple budgeting and UPI spending-tracker breakdowns for young earners in Tier-2/3 cities.",
            suggestedFormat = "Carousel + Storytelling Reel",
            hashtags = listOf("#PersonalFinance", "#MoneyTipsIndia", "#SmartSaving"),
            isRising = true,
            isProOnly = true
        ),
        TrendingTopic(
            id = "trend_6",
            title = "Everyday Hostel & Family Comedy Skits",
            niche = "Comedy & Daily Skits",
            description = "Relatable 20-second dual-role dialogues in local accents that drive high shares.",
            suggestedFormat = "Dual-Role Skit Reel",
            hashtags = listOf("#DesiComedy", "#RelatableReels", "#HostelLife"),
            isRising = false,
            isProOnly = true
        ),
        TrendingTopic(
            id = "trend_7",
            title = "Weekend Budget Trips Under ₹2,000",
            niche = "Travel & Local Vlogs",
            description = "Mini-itineraries with bus/train timings, stay costs, and local food recommendations.",
            suggestedFormat = "Mini-Vlog + Cost Breakdown",
            hashtags = listOf("#BudgetTravel", "#WeekendGetaway", "#TravelIndia"),
            isRising = true,
            isProOnly = true
        )
    )
}
