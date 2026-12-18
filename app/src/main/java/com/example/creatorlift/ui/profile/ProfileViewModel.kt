package com.example.creatorlift.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.creatorlift.data.repository.CreatorProfileRepository
import com.example.creatorlift.domain.model.AppLanguage
import com.example.creatorlift.domain.model.CreatorProfile
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profileRepository: CreatorProfileRepository
) : ViewModel() {

    val profile: StateFlow<CreatorProfile?> = profileRepository.profile

    suspend fun loadProfileAndCheckOnboarding(uid: String): Boolean {
        val loaded = profileRepository.loadProfile(uid).getOrNull()
        return loaded?.onboardingCompleted == true
    }

    fun updateLanguage(language: AppLanguage) {
        val current = profileRepository.profile.value ?: return
        viewModelScope.launch {
            profileRepository.saveProfile(current.copy(preferredLanguage = language))
        }
    }

    fun clearSession() {
        profileRepository.clearSession()
    }

    companion object {
        fun provideFactory(profileRepository: CreatorProfileRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ProfileViewModel(profileRepository) as T
                }
            }
        }
    }
}
