package com.example.creatorlift.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentPlanDao {
    @Query("SELECT * FROM content_plans WHERE uid = :uid ORDER BY publishDateMillis ASC")
    fun observePlans(uid: String): Flow<List<ContentPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlan(plan: ContentPlanEntity)

    @Query("DELETE FROM content_plans WHERE id = :id AND uid = :uid")
    suspend fun deletePlan(id: String, uid: String)
}
