package com.example.creatorlift.data.repository

import com.example.creatorlift.domain.model.BrandCollaboration
import com.example.creatorlift.domain.model.CollabStatus
import com.example.creatorlift.domain.model.MediaKit
import kotlinx.coroutines.flow.Flow

interface CollabRepository {
    fun observeCollaborations(uid: String): Flow<List<BrandCollaboration>>
    suspend fun saveCollaboration(collab: BrandCollaboration): Result<Unit>
    suspend fun updateCollabStatus(collab: BrandCollaboration, newStatus: CollabStatus): Result<Unit>
    suspend fun deleteCollaboration(collab: BrandCollaboration): Result<Unit>

    fun loadMediaKit(uid: String): MediaKit
    suspend fun saveMediaKit(mediaKit: MediaKit): Result<Unit>
}
