package com.example.creatorlift.core.localization

import com.example.creatorlift.domain.model.AppLanguage
import com.example.creatorlift.ui.navigation.BottomNavItem

data class AppStrings(
    val navHome: String,
    val navDiscover: String,
    val navPlanner: String,
    val navAiStudio: String,
    val navProfile: String,
    val welcomeGreeting: String,
    val quickAccess: String,
    val todaysIdeaSpark: String,
    val growthAndTrends: String
) {
    fun labelFor(item: BottomNavItem): String = when (item) {
        BottomNavItem.HOME -> navHome
        BottomNavItem.DISCOVER -> navDiscover
        BottomNavItem.PLANNER -> navPlanner
        BottomNavItem.AI_STUDIO -> navAiStudio
        BottomNavItem.PROFILE -> navProfile
    }
}

object LocalizedStrings {
    fun forLanguage(language: AppLanguage): AppStrings = when (language) {
        AppLanguage.HINDI -> AppStrings(
            navHome = "होम",
            navDiscover = "खोजें",
            navPlanner = "प्लानर",
            navAiStudio = "AI स्टूडियो",
            navProfile = "प्रोफ़ाइल",
            welcomeGreeting = "नमस्ते",
            quickAccess = "त्वरित पहुँच",
            todaysIdeaSpark = "आज का कंटेंट आइडिया",
            growthAndTrends = "ग्रोथ और ट्रेंड्स"
        )
        AppLanguage.KANNADA -> AppStrings(
            navHome = "ಮುಖಪುಟ",
            navDiscover = "ಹುಡುಕಿ",
            navPlanner = "ಪ್ಲಾನರ್",
            navAiStudio = "AI ಸ್ಟುಡಿಯೋ",
            navProfile = "ಪ್ರೊಫೈಲ್",
            welcomeGreeting = "ನಮಸ್ಕಾರ",
            quickAccess = "ತ್ವರಿತ ಪ್ರವೇಶ",
            todaysIdeaSpark = "ಇಂದಿನ ಕಂಟೆಂಟ್ ಐಡಿಯಾ",
            growthAndTrends = "ಬೆಳವಣಿಗೆ ಮತ್ತು ಟ್ರೆಂಡ್‌ಗಳು"
        )
        AppLanguage.ENGLISH -> AppStrings(
            navHome = "Home",
            navDiscover = "Discover",
            navPlanner = "Planner",
            navAiStudio = "AI Studio",
            navProfile = "Profile",
            welcomeGreeting = "Namaste",
            quickAccess = "Quick Access",
            todaysIdeaSpark = "Today's Idea Spark",
            growthAndTrends = "Growth & Trends Snapshot"
        )
    }
}
