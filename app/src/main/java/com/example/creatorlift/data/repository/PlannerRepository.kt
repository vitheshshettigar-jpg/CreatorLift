package com.example.creatorlift.data.repository

import com.example.creatorlift.domain.model.ContentPlan
import com.example.creatorlift.domain.model.PlanStatus
import kotlinx.coroutines.flow.Flow

interface PlannerRepository {
    fun observePlans(uid: String): Flow<List<ContentPlan>>
    suspend fun savePlan(plan: ContentPlan): Result<Unit>
    suspend fun updateStatus(plan: ContentPlan, newStatus: PlanStatus): Result<Unit>
    suspend fun deletePlan(plan: ContentPlan): Result<Unit>
}
