package com.example.creatorlift.domain.model

data class ContentIdea(
    val id: String,
    val title: String,
    val hook: String,
    val description: String,
    val suggestedFormat: String,
    val callToAction: String,
    val language: AppLanguage,
    val isDemoGenerated: Boolean = true
)

data class CaptionBundle(
    val id: String,
    val topic: String,
    val instagramCaption: String,
    val youtubeDescription: String,
    val reelsHooks: List<String>,
    val hashtags: List<String>,
    val callToAction: String,
    val language: AppLanguage,
    val isDemoGenerated: Boolean = true
)

enum class SavedAiType {
    IDEA,
    CAPTION
}

data class SavedAiItem(
    val id: String,
    val uid: String,
    val type: SavedAiType,
    val title: String,
    val content: String,
    val subtitle: String,
    val languageCode: String,
    val createdAtMillis: Long
)
