package com.example.creatorlift.ui.aistudio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.creatorlift.data.repository.AiStudioRepository
import com.example.creatorlift.data.repository.AuthRepository
import com.example.creatorlift.data.repository.CreatorProfileRepository
import com.example.creatorlift.data.repository.DailyLimitReachedException
import com.example.creatorlift.data.repository.SubscriptionRepository
import com.example.creatorlift.domain.model.AppLanguage
import com.example.creatorlift.domain.model.CaptionBundle
import com.example.creatorlift.domain.model.ContentIdea
import com.example.creatorlift.domain.model.CreatorProfile
import com.example.creatorlift.domain.model.DailyUsage
import com.example.creatorlift.domain.model.PlanConfig
import com.example.creatorlift.domain.model.PlanTier
import com.example.creatorlift.domain.model.SavedAiItem
import com.example.creatorlift.domain.model.SavedAiType
import com.example.creatorlift.domain.model.UserSubscription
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

enum class AiStudioTab(val label: String) {
    IDEAS("Ideas"),
    CAPTIONS("Captions"),
    SAVED("Saved")
}

data class AiStudioUiState(
    val selectedTab: AiStudioTab = AiStudioTab.IDEAS,
    val topicInput: String = "",
    val selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    val isLoading: Boolean = false,
    val ideas: List<ContentIdea> = emptyList(),
    val captionBundle: CaptionBundle? = null,
    val errorMessage: String? = null,
    val limitReachedMessage: String? = null,
    val feedbackMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class AiStudioViewModel(
    private val authRepository: AuthRepository,
    profileRepository: CreatorProfileRepository,
    subscriptionRepository: SubscriptionRepository,
    private val aiStudioRepository: AiStudioRepository
) : ViewModel() {

    val profile: StateFlow<CreatorProfile?> = profileRepository.profile
    val subscription: StateFlow<UserSubscription> = subscriptionRepository.subscription
    val usage: StateFlow<DailyUsage> = subscriptionRepository.usage
    val planConfigs: StateFlow<Map<PlanTier, PlanConfig>> = subscriptionRepository.planConfigs

    private val _uiState = MutableStateFlow(
        AiStudioUiState(
            selectedLanguage = profileRepository.profile.value?.preferredLanguage ?: AppLanguage.ENGLISH
        )
    )
    val uiState: StateFlow<AiStudioUiState> = _uiState.asStateFlow()

    val savedItems: StateFlow<List<SavedAiItem>> = authRepository.currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else aiStudioRepository.observeSavedItems(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectTab(tab: AiStudioTab) {
        _uiState.update { it.copy(selectedTab = tab, errorMessage = null, feedbackMessage = null) }
    }

    fun updateTopicInput(value: String) {
        _uiState.update { it.copy(topicInput = value, errorMessage = null) }
    }

    fun updateLanguage(language: AppLanguage) {
        _uiState.update { it.copy(selectedLanguage = language) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null, errorMessage = null) }
    }

    fun dismissLimitPrompt() {
        _uiState.update { it.copy(limitReachedMessage = null) }
    }

    fun generateIdeas() {
        val uid = authRepository.currentUser.value?.uid ?: return
        val currentProfile = profile.value
        val state = _uiState.value

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, limitReachedMessage = null, feedbackMessage = null)
            }
            val result = aiStudioRepository.generateIdeas(
                uid = uid,
                niche = currentProfile?.niche.orEmpty(),
                audience = currentProfile?.audienceType.orEmpty(),
                platform = currentProfile?.platform.orEmpty(),
                language = state.selectedLanguage,
                topicHint = state.topicInput.trim()
            )
            result.fold(
                onSuccess = { ideas ->
                    _uiState.update { it.copy(isLoading = false, ideas = ideas) }
                },
                onFailure = { err ->
                    if (err is DailyLimitReachedException) {
                        _uiState.update { it.copy(isLoading = false, limitReachedMessage = err.message) }
                    } else {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Failed to generate ideas.")
                        }
                    }
                }
            )
        }
    }

    fun generateCaptions() {
        val uid = authRepository.currentUser.value?.uid ?: return
        val currentProfile = profile.value
        val state = _uiState.value
        val topic = state.topicInput.trim().ifBlank { currentProfile?.niche.orEmpty() }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, limitReachedMessage = null, feedbackMessage = null)
            }
            val result = aiStudioRepository.generateCaptions(
                uid = uid,
                topic = topic,
                niche = currentProfile?.niche.orEmpty(),
                platform = currentProfile?.platform.orEmpty(),
                language = state.selectedLanguage
            )
            result.fold(
                onSuccess = { bundle ->
                    _uiState.update { it.copy(isLoading = false, captionBundle = bundle) }
                },
                onFailure = { err ->
                    if (err is DailyLimitReachedException) {
                        _uiState.update { it.copy(isLoading = false, limitReachedMessage = err.message) }
                    } else {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Failed to generate captions.")
                        }
                    }
                }
            )
        }
    }

    fun saveIdea(idea: ContentIdea) {
        val uid = authRepository.currentUser.value?.uid ?: return
        val formattedContent = buildString {
            appendLine("Hook: ${idea.hook}")
            appendLine("Description: ${idea.description}")
            appendLine("Format: ${idea.suggestedFormat}")
            append("CTA: ${idea.callToAction}")
        }
        viewModelScope.launch {
            aiStudioRepository.saveItem(
                SavedAiItem(
                    id = idea.id,
                    uid = uid,
                    type = SavedAiType.IDEA,
                    title = idea.title,
                    content = formattedContent,
                    subtitle = "${idea.suggestedFormat} • ${idea.language.displayName}",
                    languageCode = idea.language.code,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            _uiState.update { it.copy(feedbackMessage = "Idea saved to Saved tab!") }
        }
    }

    fun saveCaptionBundle(bundle: CaptionBundle) {
        val uid = authRepository.currentUser.value?.uid ?: return
        val formattedContent = buildString {
            appendLine("Instagram Caption:\n${bundle.instagramCaption}\n")
            appendLine("YouTube Description:\n${bundle.youtubeDescription}\n")
            appendLine("Reels Hooks:\n${bundle.reelsHooks.joinToString("\n") { "• $it" }}\n")
            appendLine("Hashtags: ${bundle.hashtags.joinToString(" ")}")
            append("CTA: ${bundle.callToAction}")
        }
        viewModelScope.launch {
            aiStudioRepository.saveItem(
                SavedAiItem(
                    id = UUID.randomUUID().toString(),
                    uid = uid,
                    type = SavedAiType.CAPTION,
                    title = "Captions: ${bundle.topic}",
                    content = formattedContent,
                    subtitle = "${bundle.language.displayName} • ${bundle.hashtags.size} hashtags",
                    languageCode = bundle.language.code,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            _uiState.update { it.copy(feedbackMessage = "Captions saved to Saved tab!") }
        }
    }

    fun deleteSavedItem(id: String) {
        val uid = authRepository.currentUser.value?.uid ?: return
        viewModelScope.launch {
            aiStudioRepository.deleteSavedItem(id, uid)
        }
    }

    companion object {
        fun provideFactory(
            authRepository: AuthRepository,
            profileRepository: CreatorProfileRepository,
            subscriptionRepository: SubscriptionRepository,
            aiStudioRepository: AiStudioRepository
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AiStudioViewModel(
                        authRepository = authRepository,
                        profileRepository = profileRepository,
                        subscriptionRepository = subscriptionRepository,
                        aiStudioRepository = aiStudioRepository
                    ) as T
                }
            }
        }
    }
}
