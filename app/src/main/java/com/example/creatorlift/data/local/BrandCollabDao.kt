package com.example.creatorlift.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BrandCollabDao {
    @Query("SELECT * FROM brand_collaborations WHERE uid = :uid ORDER BY updatedAtMillis DESC")
    fun observeCollaborations(uid: String): Flow<List<BrandCollabEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCollaboration(collab: BrandCollabEntity)

    @Query("DELETE FROM brand_collaborations WHERE id = :id AND uid = :uid")
    suspend fun deleteCollaboration(id: String, uid: String)
}
