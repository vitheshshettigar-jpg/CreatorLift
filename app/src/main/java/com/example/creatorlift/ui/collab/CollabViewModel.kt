package com.example.creatorlift.ui.collab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.creatorlift.data.repository.AuthRepository
import com.example.creatorlift.data.repository.CollabRepository
import com.example.creatorlift.data.repository.CreatorProfileRepository
import com.example.creatorlift.data.repository.SubscriptionRepository
import com.example.creatorlift.domain.model.BrandCollaboration
import com.example.creatorlift.domain.model.BrandEmailTemplate
import com.example.creatorlift.domain.model.BrandEmailTemplates
import com.example.creatorlift.domain.model.CollabStatus
import com.example.creatorlift.domain.model.CreatorProfile
import com.example.creatorlift.domain.model.MediaKit
import com.example.creatorlift.domain.model.PlanTier
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class CollabTab(val label: String) {
    MEDIA_KIT("Media Kit"),
    PITCH("Pitch Email"),
    DEALS("Deals")
}

data class CollabUiState(
    val selectedTab: CollabTab = CollabTab.MEDIA_KIT,
    val mediaKit: MediaKit = MediaKit(),
    val targetBrandName: String = "",
    val targetBrandEmail: String = "",
    val selectedTemplate: BrandEmailTemplate = BrandEmailTemplates.all.first(),
    val generatedSubject: String = "",
    val generatedBody: String = "",
    val feedbackMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class CollabViewModel(
    private val authRepository: AuthRepository,
    profileRepository: CreatorProfileRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val collabRepository: CollabRepository
) : ViewModel() {

    val profile: StateFlow<CreatorProfile?> = profileRepository.profile

    val collaborations: StateFlow<List<BrandCollaboration>> = authRepository.currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else collabRepository.observeCollaborations(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(CollabUiState())
    val uiState: StateFlow<CollabUiState> = _uiState.asStateFlow()

    init {
        val user = authRepository.currentUser.value
        val uid = user?.uid.orEmpty()
        val loadedKit = collabRepository.loadMediaKit(uid).let { kit ->
            if (kit.contactEmail.isBlank() && user != null) {
                kit.copy(contactEmail = user.email)
            } else kit
        }
        _uiState.update { it.copy(mediaKit = loadedKit) }
    }

    fun selectTab(tab: CollabTab) {
        _uiState.update { it.copy(selectedTab = tab, feedbackMessage = null) }
    }

    fun updateMediaKit(updateBlock: (MediaKit) -> MediaKit) {
        _uiState.update { it.copy(mediaKit = updateBlock(it.mediaKit), feedbackMessage = null) }
    }

    fun saveMediaKit() {
        val uid = authRepository.currentUser.value?.uid ?: return
        val kit = _uiState.value.mediaKit.copy(uid = uid)
        viewModelScope.launch {
            collabRepository.saveMediaKit(kit)
            _uiState.update { it.copy(mediaKit = kit, feedbackMessage = "Media Kit saved!") }
        }
    }

    fun updateTargetBrandName(value: String) {
        _uiState.update { it.copy(targetBrandName = value) }
    }

    fun updateTargetBrandEmail(value: String) {
        _uiState.update { it.copy(targetBrandEmail = value) }
    }

    fun selectTemplate(template: BrandEmailTemplate) {
        _uiState.update { it.copy(selectedTemplate = template) }
    }

    fun hasProTemplateAccess(): Boolean {
        return subscriptionRepository.subscription.value.tier.ordinal >= PlanTier.PRO.ordinal
    }

    fun generatePitchEmail() {
        val state = _uiState.value
        val creatorProfile = profile.value
        val creatorName = creatorProfile?.creatorName?.ifBlank { "Creator" } ?: "Creator"
        val niche = creatorProfile?.niche?.ifBlank { "Digital Content" } ?: "Digital Content"
        val platform = creatorProfile?.platform?.ifBlank { "Instagram & YouTube" } ?: "Instagram & YouTube"
        val followers = creatorProfile?.followerRange?.ifBlank { "Growing Creator" } ?: "Growing Creator"
        val audience = creatorProfile?.audienceType?.ifBlank { "Engaged Youth" } ?: "Engaged Youth"
        val brand = state.targetBrandName.ifBlank { "Team" }
        val kit = state.mediaKit

        val subject = "${state.selectedTemplate.subjectPrefix}: $creatorName x $brand"
        val bioLine = if (kit.creatorBio.isNotBlank()) "\n${kit.creatorBio}\n" else ""

        val body = when (state.selectedTemplate.id) {
            "product_review" -> """
Hi $brand Team,

I'm $creatorName, a $niche creator on $platform ($followers) reaching $audience.$bioLine
I love your brand and would love to create an authentic, relatable product review reel showing how your product fits into everyday life for my audience.

Standard Collaboration Rates:
• Dedicated Reel / Short: ${kit.reelRateInr}
• Story Mention Set: ${kit.storyRateInr}
• Combo Package: ${kit.bundleRateInr}

Would you be open to exploring a collaboration this month? Looking forward to hearing from you!

Best regards,
$creatorName
${kit.contactEmail}
            """.trimIndent()

            "regional_campaign" -> """
Hi $brand Team,

I'm $creatorName, a regional $niche creator on $platform ($followers) connecting directly with $audience.$bioLine
Regional audiences trust creators who speak their language and share practical recommendations. I'd love to partner with $brand on a high-engagement local awareness campaign.

Rate Card:
• Reel / Short Integration: ${kit.reelRateInr}
• Story Series: ${kit.storyRateInr}
• Full Campaign Bundle: ${kit.bundleRateInr}

Happy to share content ideas tailored for $brand!

Warm regards,
$creatorName
${kit.contactEmail}
            """.trimIndent()

            "barter_to_paid" -> """
Hello $brand Marketing Team,

I'm $creatorName ($niche on $platform | $followers). My primary audience is $audience.$bioLine
I am sharing my Media Kit & Rate Card for upcoming creator campaigns:
• Reel / Short: ${kit.reelRateInr}
• Story Frames: ${kit.storyRateInr}
• Reel + Story Package: ${kit.bundleRateInr}

Let me know if you're currently onboarding creators for upcoming launches!

Regards,
$creatorName
${kit.contactEmail}
            """.trimIndent()

            else -> """
Hi $brand Team,

I'm $creatorName, a $niche content creator on $platform ($followers) with a community of $audience.$bioLine
I genuinely enjoy what $brand is building and would love to collaborate on engaging content for your upcoming campaign.

My starting collaboration rates:
• Reel / Short: ${kit.reelRateInr}
• Story Set: ${kit.storyRateInr}
• Bundle: ${kit.bundleRateInr}

Let's connect if this aligns with your goals!

Best,
$creatorName
${kit.contactEmail}
            """.trimIndent()
        }

        _uiState.update {
            it.copy(
                generatedSubject = subject,
                generatedBody = body,
                feedbackMessage = "Pitch email generated!"
            )
        }
    }

    fun addCollaboration(
        brandName: String,
        brandEmail: String,
        notes: String,
        rateInr: String
    ) {
        val uid = authRepository.currentUser.value?.uid ?: return
        if (brandName.isBlank()) return

        viewModelScope.launch {
            collabRepository.saveCollaboration(
                BrandCollaboration(
                    id = UUID.randomUUID().toString(),
                    uid = uid,
                    brandName = brandName.trim(),
                    brandEmail = brandEmail.trim(),
                    campaignNotes = notes.trim(),
                    proposedRateInr = rateInr.ifBlank { _uiState.value.mediaKit.reelRateInr },
                    status = CollabStatus.PROSPECT
                )
            )
        }
    }

    fun updateCollabStatus(collab: BrandCollaboration, newStatus: CollabStatus) {
        viewModelScope.launch {
            collabRepository.updateCollabStatus(collab, newStatus)
        }
    }

    fun deleteCollaboration(collab: BrandCollaboration) {
        viewModelScope.launch {
            collabRepository.deleteCollaboration(collab)
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    companion object {
        fun provideFactory(
            authRepository: AuthRepository,
            profileRepository: CreatorProfileRepository,
            subscriptionRepository: SubscriptionRepository,
            collabRepository: CollabRepository
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CollabViewModel(
                        authRepository = authRepository,
                        profileRepository = profileRepository,
                        subscriptionRepository = subscriptionRepository,
                        collabRepository = collabRepository
                    ) as T
                }
            }
        }
    }
}
