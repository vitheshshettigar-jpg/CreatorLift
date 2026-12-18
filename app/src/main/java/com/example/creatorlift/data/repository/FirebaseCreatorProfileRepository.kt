package com.example.creatorlift.data.repository

import android.content.Context
import androidx.core.content.edit
import com.example.creatorlift.domain.model.AppLanguage
import com.example.creatorlift.domain.model.CreatorProfile
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Manages [CreatorProfile] persistence using Cloud Firestore (`creator_profiles/{uid}`)
 * with a local SharedPreferences cache for offline access and Demo Auth Mode.
 */
class FirebaseCreatorProfileRepository(context: Context) : CreatorProfileRepository {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val isFirebaseConfigured: Boolean
        get() = FirebaseApp.getApps(appContext).isNotEmpty()

    private val _profile = MutableStateFlow<CreatorProfile?>(null)
    override val profile: StateFlow<CreatorProfile?> = _profile.asStateFlow()

    override suspend fun loadProfile(uid: String): Result<CreatorProfile?> {
        if (uid.isBlank()) return Result.success(null)

        // Load cached profile immediately for fast/offline display
        val cached = readLocalProfile(uid)
        if (cached != null) {
            _profile.value = cached
        }

        if (!isFirebaseConfigured) {
            return Result.success(cached)
        }

        return try {
            val snapshot = FirebaseFirestore.getInstance()
                .collection(COLLECTION_CREATOR_PROFILES)
                .document(uid)
                .get()
                .await()

            if (snapshot.exists()) {
                val remote = CreatorProfile(
                    uid = uid,
                    creatorName = snapshot.getString("creatorName").orEmpty(),
                    platform = snapshot.getString("platform").orEmpty(),
                    niche = snapshot.getString("niche").orEmpty(),
                    preferredLanguage = AppLanguage.fromNameOrCode(snapshot.getString("preferredLanguage")),
                    audienceType = snapshot.getString("audienceType").orEmpty(),
                    followerRange = snapshot.getString("followerRange").orEmpty(),
                    mainGoal = snapshot.getString("mainGoal").orEmpty(),
                    onboardingCompleted = snapshot.getBoolean("onboardingCompleted") ?: false
                )
                saveLocalProfile(remote)
                _profile.value = remote
                Result.success(remote)
            } else {
                Result.success(cached)
            }
        } catch (e: Exception) {
            // Return cached data if offline, otherwise propagate failure
            if (cached != null) Result.success(cached) else Result.failure(e)
        }
    }

    override suspend fun saveProfile(profile: CreatorProfile): Result<CreatorProfile> {
        val completedProfile = profile.copy(onboardingCompleted = true)
        saveLocalProfile(completedProfile)
        _profile.value = completedProfile

        if (!isFirebaseConfigured) {
            return Result.success(completedProfile)
        }

        return try {
            val db = FirebaseFirestore.getInstance()
            val batch = db.batch()

            val profileRef = db.collection(COLLECTION_CREATOR_PROFILES).document(completedProfile.uid)
            batch.set(
                profileRef,
                mapOf(
                    "uid" to completedProfile.uid,
                    "creatorName" to completedProfile.creatorName,
                    "platform" to completedProfile.platform,
                    "niche" to completedProfile.niche,
                    "preferredLanguage" to completedProfile.preferredLanguage.code,
                    "audienceType" to completedProfile.audienceType,
                    "followerRange" to completedProfile.followerRange,
                    "mainGoal" to completedProfile.mainGoal,
                    "onboardingCompleted" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )

            val userRef = db.collection(COLLECTION_USERS).document(completedProfile.uid)
            batch.set(
                userRef,
                mapOf(
                    "onboardingCompleted" to true,
                    "displayName" to completedProfile.creatorName,
                    "preferredLanguage" to completedProfile.preferredLanguage.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )

            batch.commit().await()
            Result.success(completedProfile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun clearSession() {
        _profile.value = null
    }

    private fun readLocalProfile(uid: String): CreatorProfile? {
        val completed = prefs.getBoolean("${uid}_completed", false)
        val name = prefs.getString("${uid}_name", null) ?: return null
        return CreatorProfile(
            uid = uid,
            creatorName = name,
            platform = prefs.getString("${uid}_platform", "").orEmpty(),
            niche = prefs.getString("${uid}_niche", "").orEmpty(),
            preferredLanguage = AppLanguage.fromNameOrCode(prefs.getString("${uid}_lang", "en")),
            audienceType = prefs.getString("${uid}_audience", "").orEmpty(),
            followerRange = prefs.getString("${uid}_followers", "").orEmpty(),
            mainGoal = prefs.getString("${uid}_goal", "").orEmpty(),
            onboardingCompleted = completed
        )
    }

    private fun saveLocalProfile(profile: CreatorProfile) {
        val uid = profile.uid
        prefs.edit {
            putString("${uid}_name", profile.creatorName)
            putString("${uid}_platform", profile.platform)
            putString("${uid}_niche", profile.niche)
            putString("${uid}_lang", profile.preferredLanguage.code)
            putString("${uid}_audience", profile.audienceType)
            putString("${uid}_followers", profile.followerRange)
            putString("${uid}_goal", profile.mainGoal)
            putBoolean("${uid}_completed", profile.onboardingCompleted)
        }
    }

    private companion object {
        const val PREFS_NAME = "creatorlift_profile_cache"
        const val COLLECTION_CREATOR_PROFILES = "creator_profiles"
        const val COLLECTION_USERS = "users"
    }
}
