package com.example.creatorlift.ui.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.creatorlift.core.common.UiState
import com.example.creatorlift.data.repository.AuthRepository
import com.example.creatorlift.data.repository.CreatorProfileRepository
import com.example.creatorlift.data.repository.InsightsRepository
import com.example.creatorlift.domain.model.CreatorAnalytics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class InsightsViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: CreatorProfileRepository,
    private val insightsRepository: InsightsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<CreatorAnalytics>>(UiState.Loading)
    val uiState: StateFlow<UiState<CreatorAnalytics>> = _uiState.asStateFlow()

    init {
        loadAnalytics()
    }

    fun loadAnalytics() {
        val uid = authRepository.currentUser.value?.uid.orEmpty()
        val profile = profileRepository.profile.value
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val result = insightsRepository.getAnalytics(
                uid = uid,
                niche = profile?.niche.orEmpty(),
                platform = profile?.platform.orEmpty()
            )
            result.fold(
                onSuccess = { data -> _uiState.value = UiState.Success(data) },
                onFailure = { err ->
                    _uiState.value = UiState.Error(err.localizedMessage ?: "Unable to load insights.")
                }
            )
        }
    }

    companion object {
        fun provideFactory(
            authRepository: AuthRepository,
            profileRepository: CreatorProfileRepository,
            insightsRepository: InsightsRepository
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return InsightsViewModel(authRepository, profileRepository, insightsRepository) as T
                }
            }
        }
    }
}
