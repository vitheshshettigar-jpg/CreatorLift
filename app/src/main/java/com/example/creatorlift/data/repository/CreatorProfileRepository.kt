package com.example.creatorlift.data.repository

import com.example.creatorlift.domain.model.CreatorProfile
import kotlinx.coroutines.flow.StateFlow

interface CreatorProfileRepository {
    val profile: StateFlow<CreatorProfile?>

    suspend fun loadProfile(uid: String): Result<CreatorProfile?>
    suspend fun saveProfile(profile: CreatorProfile): Result<CreatorProfile>
    fun clearSession()
}
