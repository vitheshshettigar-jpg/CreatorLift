package com.example.creatorlift.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.creatorlift.domain.model.ContentPlan
import com.example.creatorlift.domain.model.PlanStatus

@Entity(tableName = "content_plans")
data class ContentPlanEntity(
    @PrimaryKey val id: String,
    val uid: String,
    val title: String,
    val description: String,
    val platform: String,
    val publishDateMillis: Long,
    val status: String,
    val reminderEnabled: Boolean,
    val createdAtMillis: Long
) {
    fun toDomain(): ContentPlan {
        return ContentPlan(
            id = id,
            uid = uid,
            title = title,
            description = description,
            platform = platform,
            publishDateMillis = publishDateMillis,
            status = PlanStatus.fromName(status),
            reminderEnabled = reminderEnabled,
            createdAtMillis = createdAtMillis
        )
    }

    companion object {
        fun fromDomain(plan: ContentPlan): ContentPlanEntity {
            return ContentPlanEntity(
                id = plan.id,
                uid = plan.uid,
                title = plan.title,
                description = plan.description,
                platform = plan.platform,
                publishDateMillis = plan.publishDateMillis,
                status = plan.status.name,
                reminderEnabled = plan.reminderEnabled,
                createdAtMillis = plan.createdAtMillis
            )
        }
    }
}
