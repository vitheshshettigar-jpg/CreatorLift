package com.example.creatorlift.domain.model

enum class CollabStatus(val label: String) {
    PROSPECT("Prospect"),
    PITCHED("Pitched"),
    IN_TALKS("In Talks"),
    CONFIRMED("Confirmed"),
    COMPLETED("Completed");

    companion object {
        fun fromName(value: String?): CollabStatus {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: PROSPECT
        }
    }
}

data class MediaKit(
    val uid: String = "",
    val creatorBio: String = "",
    val reelRateInr: String = "₹1,500",
    val storyRateInr: String = "₹500",
    val bundleRateInr: String = "₹2,500",
    val contactEmail: String = ""
)

data class BrandCollaboration(
    val id: String,
    val uid: String,
    val brandName: String,
    val brandEmail: String,
    val campaignNotes: String,
    val proposedRateInr: String,
    val status: CollabStatus = CollabStatus.PROSPECT,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class BrandEmailTemplate(
    val id: String,
    val name: String,
    val subjectPrefix: String,
    val isProOnly: Boolean = false
)

object BrandEmailTemplates {
    val all = listOf(
        BrandEmailTemplate(
            id = "intro",
            name = "Friendly Creator Introduction",
            subjectPrefix = "Collaboration Opportunity",
            isProOnly = false
        ),
        BrandEmailTemplate(
            id = "product_review",
            name = "Product Review / Reel Pitch",
            subjectPrefix = "Product Review Reel Proposal",
            isProOnly = false
        ),
        BrandEmailTemplate(
            id = "regional_campaign",
            name = "Regional Audience Campaign Pitch",
            subjectPrefix = "Hyper-Local Regional Creator Partnership",
            isProOnly = true
        ),
        BrandEmailTemplate(
            id = "barter_to_paid",
            name = "Paid Package & Rate Card Pitch",
            subjectPrefix = "Creator Partnership & Media Kit",
            isProOnly = true
        )
    )
}
