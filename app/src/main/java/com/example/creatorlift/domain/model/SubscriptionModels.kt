package com.example.creatorlift.domain.model

enum class PlanTier(val id: String, val displayName: String, val priceLabel: String) {
    FREE("free", "Free Plan", "₹0 / month"),
    PRO("pro", "Creator Pro", "₹199 / month (Demo)"),
    ELITE("elite", "Creator Elite", "₹499 / month (Demo)");

    companion object {
        fun fromId(id: String?): PlanTier {
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: FREE
        }
    }
}

enum class PremiumFeature(
    val title: String,
    val description: String,
    val requiredTier: PlanTier
) {
    ADVANCED_INSIGHTS(
        title = "Advanced Creator Insights",
        description = "Unlock detailed engagement trends, reach breakdowns, and growth charts.",
        requiredTier = PlanTier.PRO
    ),
    WEEKLY_AI_PLAN(
        title = "Weekly AI Content Plan",
        description = "Generate a complete 7-day personalized content schedule in one tap.",
        requiredTier = PlanTier.ELITE
    ),
    BRAND_COLLAB_PRO(
        title = "Advanced Brand Collab Kit",
        description = "Unlock more brand pitch templates, rate cards, and outreach tracking.",
        requiredTier = PlanTier.PRO
    ),
    PRIORITY_STRATEGY(
        title = "Elite Growth Strategy",
        description = "Get priority access to deep strategy recommendations for your niche.",
        requiredTier = PlanTier.ELITE
    )
}

/**
 * Configurable plan limits. Loaded from Firestore `subscription_plans/{planId}` when available,
 * falling back to safe defaults offline.
 */
data class PlanConfig(
    val tier: PlanTier,
    val dailyIdeaLimit: Int,
    val dailyCaptionLimit: Int,
    val maxBrandTemplates: Int,
    val highlights: List<String>
)

data class UserSubscription(
    val uid: String = "",
    val tier: PlanTier = PlanTier.FREE,
    val status: String = "active",
    val expiresAtMillis: Long? = null,
    val isDemoMode: Boolean = true
)

data class DailyUsage(
    val uid: String = "",
    val ideasUsedToday: Int = 0,
    val captionsUsedToday: Int = 0,
    val lastResetDate: String = ""
)

object DefaultPlanConfigs {
    val configs: Map<PlanTier, PlanConfig> = mapOf(
        PlanTier.FREE to PlanConfig(
            tier = PlanTier.FREE,
            dailyIdeaLimit = 3,
            dailyCaptionLimit = 3,
            maxBrandTemplates = 2,
            highlights = listOf(
                "3 AI content ideas per day",
                "3 AI captions & hooks per day",
                "Basic content planner & reminders",
                "Basic trending topics & dashboard",
                "2 brand collaboration templates"
            )
        ),
        PlanTier.PRO to PlanConfig(
            tier = PlanTier.PRO,
            dailyIdeaLimit = 15,
            dailyCaptionLimit = 15,
            maxBrandTemplates = 10,
            highlights = listOf(
                "15 AI content ideas per day",
                "15 AI captions & Reels hooks per day",
                "Niche-based trend suggestions",
                "Advanced creator insights & charts",
                "10 brand collaboration templates"
            )
        ),
        PlanTier.ELITE to PlanConfig(
            tier = PlanTier.ELITE,
            dailyIdeaLimit = 50,
            dailyCaptionLimit = 50,
            maxBrandTemplates = 25,
            highlights = listOf(
                "50 AI content ideas & captions per day",
                "Weekly AI content plan generation",
                "Elite growth strategy recommendations",
                "Full brand collaboration assistance",
                "Priority access to new features"
            )
        )
    )
}
