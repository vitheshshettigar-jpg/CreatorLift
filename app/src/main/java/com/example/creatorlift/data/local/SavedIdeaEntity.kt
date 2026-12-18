package com.example.creatorlift.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.creatorlift.domain.model.SavedAiItem
import com.example.creatorlift.domain.model.SavedAiType

@Entity(tableName = "saved_ai_items")
data class SavedIdeaEntity(
    @PrimaryKey val id: String,
    val uid: String,
    val type: String,
    val title: String,
    val content: String,
    val subtitle: String,
    val languageCode: String,
    val createdAtMillis: Long
) {
    fun toDomain(): SavedAiItem {
        val parsedType = runCatching { SavedAiType.valueOf(type) }.getOrDefault(SavedAiType.IDEA)
        return SavedAiItem(
            id = id,
            uid = uid,
            type = parsedType,
            title = title,
            content = content,
            subtitle = subtitle,
            languageCode = languageCode,
            createdAtMillis = createdAtMillis
        )
    }

    companion object {
        fun fromDomain(item: SavedAiItem): SavedIdeaEntity {
            return SavedIdeaEntity(
                id = item.id,
                uid = item.uid,
                type = item.type.name,
                title = item.title,
                content = item.content,
                subtitle = item.subtitle,
                languageCode = item.languageCode,
                createdAtMillis = item.createdAtMillis
            )
        }
    }
}
