package com.example.creatorlift.ui.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.creatorlift.data.repository.AuthRepository
import com.example.creatorlift.data.repository.SubscriptionRepository
import com.example.creatorlift.domain.model.DailyUsage
import com.example.creatorlift.domain.model.PlanConfig
import com.example.creatorlift.domain.model.PlanTier
import com.example.creatorlift.domain.model.UserSubscription
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SubscriptionViewModel(
    private val authRepository: AuthRepository,
    private val subscriptionRepository: SubscriptionRepository
) : ViewModel() {

    val subscription: StateFlow<UserSubscription> = subscriptionRepository.subscription
    val usage: StateFlow<DailyUsage> = subscriptionRepository.usage
    val planConfigs: StateFlow<Map<PlanTier, PlanConfig>> = subscriptionRepository.planConfigs

    private val _isSwitching = MutableStateFlow(false)
    val isSwitching: StateFlow<Boolean> = _isSwitching.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun switchDemoPlan(tier: PlanTier) {
        val uid = authRepository.currentUser.value?.uid ?: return
        viewModelScope.launch {
            _isSwitching.value = true
            _statusMessage.value = null
            val result = subscriptionRepository.switchDemoPlan(uid, tier)
            result.fold(
                onSuccess = {
                    _isSwitching.value = false
                    _statusMessage.value = "Switched to ${tier.displayName} (Demo Mode)."
                },
                onFailure = { err ->
                    _isSwitching.value = false
                    _statusMessage.value = err.localizedMessage ?: "Failed to update demo plan."
                }
            )
        }
    }

    companion object {
        fun provideFactory(
            authRepository: AuthRepository,
            subscriptionRepository: SubscriptionRepository
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SubscriptionViewModel(authRepository, subscriptionRepository) as T
                }
            }
        }
    }
}
