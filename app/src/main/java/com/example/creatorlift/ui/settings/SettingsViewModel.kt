package com.example.creatorlift.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.creatorlift.core.common.ThemeMode
import com.example.creatorlift.core.common.ThemePreferences
import com.example.creatorlift.data.repository.AuthRepository
import com.example.creatorlift.data.repository.CreatorProfileRepository
import com.example.creatorlift.data.repository.SubscriptionRepository
import com.example.creatorlift.domain.model.AuthUser
import com.example.creatorlift.domain.model.CreatorProfile
import com.example.creatorlift.domain.model.PlanTier
import com.example.creatorlift.domain.model.UserSubscription
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: CreatorProfileRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val themePreferences: ThemePreferences
) : ViewModel() {

    val currentUser: StateFlow<AuthUser?> = authRepository.currentUser
    val profile: StateFlow<CreatorProfile?> = profileRepository.profile
    val subscription: StateFlow<UserSubscription> = subscriptionRepository.subscription
    val themeMode: StateFlow<ThemeMode> = themePreferences.themeMode

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        themePreferences.setThemeMode(mode)
    }

    fun cancelSubscriptionToFree() {
        val uid = authRepository.currentUser.value?.uid ?: return
        viewModelScope.launch {
            _isProcessing.value = true
            val result = subscriptionRepository.switchDemoPlan(uid, PlanTier.FREE)
            _isProcessing.value = false
            result.fold(
                onSuccess = {
                    _statusMessage.value = "Subscription downgraded to Free Plan. No further demo charges apply."
                },
                onFailure = { err ->
                    _statusMessage.value = err.localizedMessage ?: "Failed to downgrade plan."
                }
            )
        }
    }

    fun deleteAccountPermanently(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isProcessing.value = true
            _statusMessage.value = null
            val result = authRepository.deleteAccount()
            _isProcessing.value = false
            result.fold(
                onSuccess = {
                    profileRepository.clearSession()
                    subscriptionRepository.clearSession()
                    onDeleted()
                },
                onFailure = { err ->
                    _statusMessage.value = if (err is FirebaseAuthRecentLoginRequiredException) {
                        "For security, please Sign Out and Sign In again before deleting your account."
                    } else {
                        err.localizedMessage ?: "Unable to delete account right now."
                    }
                }
            )
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    companion object {
        fun provideFactory(
            authRepository: AuthRepository,
            profileRepository: CreatorProfileRepository,
            subscriptionRepository: SubscriptionRepository,
            themePreferences: ThemePreferences
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(
                        authRepository = authRepository,
                        profileRepository = profileRepository,
                        subscriptionRepository = subscriptionRepository,
                        themePreferences = themePreferences
                    ) as T
                }
            }
        }
    }
}
