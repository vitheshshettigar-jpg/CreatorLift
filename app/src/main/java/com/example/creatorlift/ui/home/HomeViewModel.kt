package com.example.creatorlift.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.creatorlift.data.repository.AuthRepository
import com.example.creatorlift.data.repository.CreatorProfileRepository
import com.example.creatorlift.data.repository.SubscriptionRepository
import com.example.creatorlift.domain.model.CreatorProfile
import com.example.creatorlift.domain.model.DailyUsage
import com.example.creatorlift.domain.model.PlanConfig
import com.example.creatorlift.domain.model.PlanTier
import com.example.creatorlift.domain.model.PremiumFeature
import com.example.creatorlift.domain.model.UserSubscription
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val authRepository: AuthRepository,
    profileRepository: CreatorProfileRepository,
    private val subscriptionRepository: SubscriptionRepository
) : ViewModel() {

    val profile: StateFlow<CreatorProfile?> = profileRepository.profile
    val subscription: StateFlow<UserSubscription> = subscriptionRepository.subscription
    val usage: StateFlow<DailyUsage> = subscriptionRepository.usage
    val planConfigs: StateFlow<Map<PlanTier, PlanConfig>> = subscriptionRepository.planConfigs

    private val _lockedFeaturePrompt = MutableStateFlow<PremiumFeature?>(null)
    val lockedFeaturePrompt: StateFlow<PremiumFeature?> = _lockedFeaturePrompt.asStateFlow()

    init {
        refreshSubscription()
    }

    fun refreshSubscription() {
        val uid = authRepository.currentUser.value?.uid ?: return
        viewModelScope.launch {
            subscriptionRepository.loadSubscriptionAndUsage(uid)
        }
    }

    fun hasFeatureAccess(feature: PremiumFeature): Boolean {
        return subscriptionRepository.hasFeatureAccess(feature)
    }

    fun requestLockedFeature(feature: PremiumFeature) {
        _lockedFeaturePrompt.value = feature
    }

    fun dismissLockedFeaturePrompt() {
        _lockedFeaturePrompt.value = null
    }

    companion object {
        fun provideFactory(
            authRepository: AuthRepository,
            profileRepository: CreatorProfileRepository,
            subscriptionRepository: SubscriptionRepository
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(authRepository, profileRepository, subscriptionRepository) as T
                }
            }
        }
    }
}
