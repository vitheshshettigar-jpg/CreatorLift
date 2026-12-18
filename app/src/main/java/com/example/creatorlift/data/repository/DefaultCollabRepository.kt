package com.example.creatorlift.data.repository

import android.content.Context
import androidx.core.content.edit
import com.example.creatorlift.data.local.BrandCollabEntity
import com.example.creatorlift.data.local.CreatorLiftDatabase
import com.example.creatorlift.domain.model.BrandCollaboration
import com.example.creatorlift.domain.model.CollabStatus
import com.example.creatorlift.domain.model.MediaKit
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DefaultCollabRepository(context: Context) : CollabRepository {

    private val appContext = context.applicationContext
    private val dao = CreatorLiftDatabase.getInstance(appContext).brandCollabDao()
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val isFirebaseConfigured: Boolean
        get() = FirebaseApp.getApps(appContext).isNotEmpty()

    override fun observeCollaborations(uid: String): Flow<List<BrandCollaboration>> {
        return dao.observeCollaborations(uid).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun saveCollaboration(collab: BrandCollaboration): Result<Unit> {
        dao.upsertCollaboration(BrandCollabEntity.fromDomain(collab))

        if (isFirebaseConfigured) {
            try {
                FirebaseFirestore.getInstance()
                    .collection("collaborations")
                    .document(collab.id)
                    .set(
                        mapOf(
                            "id" to collab.id,
                            "uid" to collab.uid,
                            "brandName" to collab.brandName,
                            "brandEmail" to collab.brandEmail,
                            "campaignNotes" to collab.campaignNotes,
                            "proposedRateInr" to collab.proposedRateInr,
                            "status" to collab.status.name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                    .await()
            } catch (_: Exception) {
                // Room retains offline copy
            }
        }
        return Result.success(Unit)
    }

    override suspend fun updateCollabStatus(collab: BrandCollaboration, newStatus: CollabStatus): Result<Unit> {
        return saveCollaboration(
            collab.copy(status = newStatus, updatedAtMillis = System.currentTimeMillis())
        )
    }

    override suspend fun deleteCollaboration(collab: BrandCollaboration): Result<Unit> {
        dao.deleteCollaboration(collab.id, collab.uid)
        if (isFirebaseConfigured) {
            try {
                FirebaseFirestore.getInstance()
                    .collection("collaborations")
                    .document(collab.id)
                    .delete()
                    .await()
            } catch (_: Exception) {
                // Ignore remote delete error when offline
            }
        }
        return Result.success(Unit)
    }

    override fun loadMediaKit(uid: String): MediaKit {
        if (uid.isBlank()) return MediaKit()
        return MediaKit(
            uid = uid,
            creatorBio = prefs.getString("${uid}_bio", "").orEmpty(),
            reelRateInr = prefs.getString("${uid}_reel_rate", "₹1,500") ?: "₹1,500",
            storyRateInr = prefs.getString("${uid}_story_rate", "₹500") ?: "₹500",
            bundleRateInr = prefs.getString("${uid}_bundle_rate", "₹2,500") ?: "₹2,500",
            contactEmail = prefs.getString("${uid}_email", "").orEmpty()
        )
    }

    override suspend fun saveMediaKit(mediaKit: MediaKit): Result<Unit> {
        val uid = mediaKit.uid
        prefs.edit {
            putString("${uid}_bio", mediaKit.creatorBio)
            putString("${uid}_reel_rate", mediaKit.reelRateInr)
            putString("${uid}_story_rate", mediaKit.storyRateInr)
            putString("${uid}_bundle_rate", mediaKit.bundleRateInr)
            putString("${uid}_email", mediaKit.contactEmail)
        }

        if (isFirebaseConfigured && uid.isNotBlank()) {
            try {
                FirebaseFirestore.getInstance()
                    .collection("brands")
                    .document(uid)
                    .set(
                        mapOf(
                            "uid" to uid,
                            "creatorBio" to mediaKit.creatorBio,
                            "reelRateInr" to mediaKit.reelRateInr,
                            "storyRateInr" to mediaKit.storyRateInr,
                            "bundleRateInr" to mediaKit.bundleRateInr,
                            "contactEmail" to mediaKit.contactEmail,
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                    .await()
            } catch (_: Exception) {
                // Local cache retains saved media kit
            }
        }
        return Result.success(Unit)
    }

    private companion object {
        const val PREFS_NAME = "creatorlift_media_kit"
    }
}
