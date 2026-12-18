package com.example.creatorlift.ui.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.creatorlift.data.repository.AuthRepository
import com.example.creatorlift.data.repository.CreatorProfileRepository
import com.example.creatorlift.data.repository.PlannerRepository
import com.example.creatorlift.domain.model.ContentPlan
import com.example.creatorlift.domain.model.PlanStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class PlannerViewModel(
    private val authRepository: AuthRepository,
    profileRepository: CreatorProfileRepository,
    private val plannerRepository: PlannerRepository
) : ViewModel() {

    val defaultPlatform: String =
        profileRepository.profile.value?.platform?.ifBlank { "Instagram Reels" } ?: "Instagram Reels"

    val plans: StateFlow<List<ContentPlan>> = authRepository.currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else plannerRepository.observePlans(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedStatusFilter = MutableStateFlow<PlanStatus?>(null)
    val selectedStatusFilter: StateFlow<PlanStatus?> = _selectedStatusFilter.asStateFlow()

    fun setStatusFilter(status: PlanStatus?) {
        _selectedStatusFilter.value = status
    }

    fun addPlan(
        title: String,
        description: String,
        platform: String,
        publishDateMillis: Long,
        reminderEnabled: Boolean
    ) {
        val uid = authRepository.currentUser.value?.uid ?: return
        if (title.isBlank()) return

        viewModelScope.launch {
            plannerRepository.savePlan(
                ContentPlan(
                    id = UUID.randomUUID().toString(),
                    uid = uid,
                    title = title.trim(),
                    description = description.trim(),
                    platform = platform.ifBlank { defaultPlatform },
                    publishDateMillis = publishDateMillis,
                    status = PlanStatus.PLANNED,
                    reminderEnabled = reminderEnabled
                )
            )
        }
    }

    fun updateStatus(plan: ContentPlan, newStatus: PlanStatus) {
        viewModelScope.launch {
            plannerRepository.updateStatus(plan, newStatus)
        }
    }

    fun deletePlan(plan: ContentPlan) {
        viewModelScope.launch {
            plannerRepository.deletePlan(plan)
        }
    }

    companion object {
        fun provideFactory(
            authRepository: AuthRepository,
            profileRepository: CreatorProfileRepository,
            plannerRepository: PlannerRepository
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PlannerViewModel(authRepository, profileRepository, plannerRepository) as T
                }
            }
        }
    }
}
