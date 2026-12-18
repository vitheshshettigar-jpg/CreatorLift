package com.example.creatorlift.domain.model

/**
 * Supported content/UI languages in CreatorLift.
 */
enum class AppLanguage(val displayName: String, val nativeLabel: String, val code: String) {
    ENGLISH("English", "English", "en"),
    HINDI("Hindi", "हिन्दी", "hi"),
    KANNADA("Kannada", "ಕನ್ನಡ", "kn");

    companion object {
        fun fromNameOrCode(value: String?): AppLanguage {
            return entries.find {
                it.name.equals(value, ignoreCase = true) ||
                    it.code.equals(value, ignoreCase = true) ||
                    it.displayName.equals(value, ignoreCase = true)
            } ?: ENGLISH
        }
    }
}

/**
 * Stores creator onboarding & personalization details in `creator_profiles/{uid}`.
 */
data class CreatorProfile(
    val uid: String = "",
    val creatorName: String = "",
    val platform: String = "",
    val niche: String = "",
    val preferredLanguage: AppLanguage = AppLanguage.ENGLISH,
    val audienceType: String = "",
    val followerRange: String = "",
    val mainGoal: String = "",
    val onboardingCompleted: Boolean = false
)

object CreatorOnboardingOptions {
    val platforms = listOf(
        "Instagram Reels",
        "YouTube / Shorts",
        "Instagram + YouTube",
        "ShareChat / Moj / Josh",
        "LinkedIn"
    )

    val niches = listOf(
        "Tech & Gadgets",
        "Education & Study Tips",
        "Cooking & Street Food",
        "Comedy & Daily Skits",
        "Fashion & Beauty",
        "Fitness & Health",
        "Personal Finance",
        "Travel & Local Vlogs",
        "Gaming",
        "Motivation & Career"
    )

    val audienceTypes = listOf(
        "College Students",
        "Young Professionals",
        "Homemakers & Families",
        "Small Business Owners",
        "Local / Regional Youth"
    )

    val followerRanges = listOf(
        "Just Starting (0 – 1K)",
        "Nano Creator (1K – 10K)",
        "Micro Creator (10K – 50K)",
        "Growing Creator (50K+)"
    )

    val mainGoals = listOf(
        "Grow Followers Consistently",
        "Get First Brand Deals",
        "Improve Content Ideas & Hooks",
        "Stay Consistent with a Schedule",
        "Build a Loyal Regional Community"
    )
}
