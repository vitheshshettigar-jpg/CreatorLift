package com.example.creatorlift.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.creatorlift.data.repository.AuthRepository
import com.example.creatorlift.data.repository.CreatorProfileRepository
import com.example.creatorlift.domain.model.AppLanguage
import com.example.creatorlift.domain.model.CreatorProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val creatorName: String = "",
    val platform: String = "",
    val niche: String = "",
    val preferredLanguage: AppLanguage = AppLanguage.ENGLISH,
    val audienceType: String = "",
    val followerRange: String = "",
    val mainGoal: String = "",
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

class OnboardingViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: CreatorProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    val profile: StateFlow<CreatorProfile?> = profileRepository.profile

    init {
        val user = authRepository.currentUser.value
        val existing = profileRepository.profile.value
        _uiState.update {
            OnboardingUiState(
                creatorName = existing?.creatorName?.ifBlank { user?.displayName.orEmpty() }
                    ?: user?.displayName.orEmpty(),
                platform = existing?.platform.orEmpty(),
                niche = existing?.niche.orEmpty(),
                preferredLanguage = existing?.preferredLanguage ?: AppLanguage.ENGLISH,
                audienceType = existing?.audienceType.orEmpty(),
                followerRange = existing?.followerRange.orEmpty(),
                mainGoal = existing?.mainGoal.orEmpty()
            )
        }
    }

    fun updateCreatorName(value: String) = _uiState.update { it.copy(creatorName = value, errorMessage = null) }
    fun updatePlatform(value: String) = _uiState.update { it.copy(platform = value, errorMessage = null) }
    fun updateNiche(value: String) = _uiState.update { it.copy(niche = value, errorMessage = null) }
    fun updateLanguage(value: AppLanguage) = _uiState.update { it.copy(preferredLanguage = value, errorMessage = null) }
    fun updateAudienceType(value: String) = _uiState.update { it.copy(audienceType = value, errorMessage = null) }
    fun updateFollowerRange(value: String) = _uiState.update { it.copy(followerRange = value, errorMessage = null) }
    fun updateMainGoal(value: String) = _uiState.update { it.copy(mainGoal = value, errorMessage = null) }

    fun setError(message: String) = _uiState.update { it.copy(errorMessage = message) }

    fun saveOnboarding(onSuccess: () -> Unit) {
        val state = _uiState.value
        val uid = authRepository.currentUser.value?.uid
        if (uid.isNullOrBlank()) {
            _uiState.update { it.copy(errorMessage = "Session expired. Please sign in again.") }
            return
        }
        if (state.creatorName.isBlank() || state.platform.isBlank() || state.niche.isBlank() ||
            state.audienceType.isBlank() || state.followerRange.isBlank() || state.mainGoal.isBlank()
        ) {
            _uiState.update { it.copy(errorMessage = "Please complete all fields before continuing.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = profileRepository.saveProfile(
                CreatorProfile(
                    uid = uid,
                    creatorName = state.creatorName.trim(),
                    platform = state.platform,
                    niche = state.niche,
                    preferredLanguage = state.preferredLanguage,
                    audienceType = state.audienceType,
                    followerRange = state.followerRange,
                    mainGoal = state.mainGoal,
                    onboardingCompleted = true
                )
            )
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isSaving = false) }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = err.localizedMessage ?: "Failed to save creator profile."
                        )
                    }
                }
            )
        }
    }

    companion object {
        fun provideFactory(
            authRepository: AuthRepository,
            profileRepository: CreatorProfileRepository
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return OnboardingViewModel(authRepository, profileRepository) as T
                }
            }
        }
    }
}
