package com.example.creatorlift.domain.model

enum class PlanStatus(val label: String) {
    PLANNED("Planned"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    companion object {
        fun fromName(value: String?): PlanStatus {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: PLANNED
        }
    }
}

data class ContentPlan(
    val id: String,
    val uid: String,
    val title: String,
    val description: String,
    val platform: String,
    val publishDateMillis: Long,
    val status: PlanStatus = PlanStatus.PLANNED,
    val reminderEnabled: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)
