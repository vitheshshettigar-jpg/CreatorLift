package com.example.creatorlift.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.creatorlift.data.repository.CreatorProfileRepository
import com.example.creatorlift.data.repository.SubscriptionRepository
import com.example.creatorlift.data.repository.TrendsRepository
import com.example.creatorlift.domain.model.PlanTier
import com.example.creatorlift.domain.model.TrendingTopic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DiscoverUiState(
    val isLoading: Boolean = true,
    val selectedNiche: String = "All",
    val searchQuery: String = "",
    val risingOnly: Boolean = false,
    val sourceLabel: String = "Sample / Demo Trends (Not Live Real-Time Data)",
    val isLiveApiData: Boolean = false,
    val topics: List<TrendingTopic> = emptyList(),
    val errorMessage: String? = null
)

class DiscoverViewModel(
    profileRepository: CreatorProfileRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val trendsRepository: TrendsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    val userNiche: String = profileRepository.profile.value?.niche.orEmpty()
    val currentTier: StateFlow<com.example.creatorlift.domain.model.UserSubscription> =
        subscriptionRepository.subscription

    init {
        loadTrends("All")
    }

    fun selectNiche(niche: String) {
        _uiState.update { it.copy(selectedNiche = niche) }
        loadTrends(niche)
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleRisingOnly() {
        _uiState.update { it.copy(risingOnly = !it.risingOnly) }
    }

    fun hasProTrendAccess(): Boolean {
        return subscriptionRepository.subscription.value.tier.ordinal >= PlanTier.PRO.ordinal
    }

    fun loadTrends(niche: String = _uiState.value.selectedNiche) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = trendsRepository.getTrends(niche)
            result.fold(
                onSuccess = { feed ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            topics = feed.topics,
                            isLiveApiData = feed.isLiveApiData,
                            sourceLabel = feed.sourceLabel
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.localizedMessage ?: "Failed to load trends."
                        )
                    }
                }
            )
        }
    }

    companion object {
        fun provideFactory(
            profileRepository: CreatorProfileRepository,
            subscriptionRepository: SubscriptionRepository,
            trendsRepository: TrendsRepository
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DiscoverViewModel(profileRepository, subscriptionRepository, trendsRepository) as T
                }
            }
        }
    }
}
