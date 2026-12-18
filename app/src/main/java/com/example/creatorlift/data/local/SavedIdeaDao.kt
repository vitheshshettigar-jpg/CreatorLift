package com.example.creatorlift.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedIdeaDao {
    @Query("SELECT * FROM saved_ai_items WHERE uid = :uid ORDER BY createdAtMillis DESC")
    fun observeSavedItems(uid: String): Flow<List<SavedIdeaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: SavedIdeaEntity)

    @Query("DELETE FROM saved_ai_items WHERE id = :id AND uid = :uid")
    suspend fun deleteItem(id: String, uid: String)
}
