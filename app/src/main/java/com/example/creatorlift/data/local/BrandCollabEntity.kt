package com.example.creatorlift.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.creatorlift.domain.model.BrandCollaboration
import com.example.creatorlift.domain.model.CollabStatus

@Entity(tableName = "brand_collaborations")
data class BrandCollabEntity(
    @PrimaryKey val id: String,
    val uid: String,
    val brandName: String,
    val brandEmail: String,
    val campaignNotes: String,
    val proposedRateInr: String,
    val status: String,
    val updatedAtMillis: Long
) {
    fun toDomain(): BrandCollaboration {
        return BrandCollaboration(
            id = id,
            uid = uid,
            brandName = brandName,
            brandEmail = brandEmail,
            campaignNotes = campaignNotes,
            proposedRateInr = proposedRateInr,
            status = CollabStatus.fromName(status),
            updatedAtMillis = updatedAtMillis
        )
    }

    companion object {
        fun fromDomain(collab: BrandCollaboration): BrandCollabEntity {
            return BrandCollabEntity(
                id = collab.id,
                uid = collab.uid,
                brandName = collab.brandName,
                brandEmail = collab.brandEmail,
                campaignNotes = collab.campaignNotes,
                proposedRateInr = collab.proposedRateInr,
                status = collab.status.name,
                updatedAtMillis = collab.updatedAtMillis
            )
        }
    }
}
