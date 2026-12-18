package com.example.creatorlift.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SavedIdeaEntity::class, ContentPlanEntity::class, BrandCollabEntity::class],
    version = 3,
    exportSchema = false
)
abstract class CreatorLiftDatabase : RoomDatabase() {
    abstract fun savedIdeaDao(): SavedIdeaDao
    abstract fun contentPlanDao(): ContentPlanDao
    abstract fun brandCollabDao(): BrandCollabDao

    companion object {
        @Volatile
        private var instance: CreatorLiftDatabase? = null

        fun getInstance(context: Context): CreatorLiftDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CreatorLiftDatabase::class.java,
                    "creatorlift_db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
