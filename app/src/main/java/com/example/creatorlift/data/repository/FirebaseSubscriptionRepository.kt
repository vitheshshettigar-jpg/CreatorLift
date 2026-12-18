package com.example.creatorlift.data.repository

import android.content.Context
import androidx.core.content.edit
import com.example.creatorlift.domain.model.DailyUsage
import com.example.creatorlift.domain.model.DefaultPlanConfigs
import com.example.creatorlift.domain.model.PlanConfig
import com.example.creatorlift.domain.model.PlanTier
import com.example.creatorlift.domain.model.PremiumFeature
import com.example.creatorlift.domain.model.UserSubscription
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Manages subscription plans, backend-configurable limits, and daily AI usage.
 * Uses Firestore (`subscription_plans`, `subscriptions`, `usage`) when Firebase is connected,
 * with a local SharedPreferences cache for offline resilience and Demo Mode.
 */
class FirebaseSubscriptionRepository(context: Context) : SubscriptionRepository {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val isFirebaseConfigured: Boolean
        get() = FirebaseApp.getApps(appContext).isNotEmpty()

    private val _planConfigs = MutableStateFlow(DefaultPlanConfigs.configs)
    override val planConfigs: StateFlow<Map<PlanTier, PlanConfig>> = _planConfigs.asStateFlow()

    private val _subscription = MutableStateFlow(UserSubscription())
    override val subscription: StateFlow<UserSubscription> = _subscription.asStateFlow()

    private val _usage = MutableStateFlow(DailyUsage(lastResetDate = todayDateString()))
    override val usage: StateFlow<DailyUsage> = _usage.asStateFlow()

    override suspend fun loadSubscriptionAndUsage(uid: String) {
        if (uid.isBlank()) return

        // Load local cache first
        val cachedSub = readLocalSubscription(uid)
        val cachedUsage = normalizeDailyReset(readLocalUsage(uid))
        _subscription.value = cachedSub
        _usage.value = cachedUsage

        if (!isFirebaseConfigured) return

        val db = FirebaseFirestore.getInstance()
        try {
            // 1. Load backend-configurable plan limits if present
            val plansSnap = db.collection(COLLECTION_PLANS).get().await()
            if (!plansSnap.isEmpty) {
                val updated = _planConfigs.value.toMutableMap()
                for (doc in plansSnap.documents) {
                    val tier = PlanTier.fromId(doc.id)
                    val base = updated[tier] ?: continue
                    updated[tier] = base.copy(
                        dailyIdeaLimit = doc.getLong("dailyIdeaLimit")?.toInt() ?: base.dailyIdeaLimit,
                        dailyCaptionLimit = doc.getLong("dailyCaptionLimit")?.toInt() ?: base.dailyCaptionLimit,
                        maxBrandTemplates = doc.getLong("maxBrandTemplates")?.toInt() ?: base.maxBrandTemplates
                    )
                }
                _planConfigs.value = updated
            }

            // 2. Load user subscription
            val subDoc = db.collection(COLLECTION_SUBSCRIPTIONS).document(uid).get().await()
            if (subDoc.exists()) {
                val remoteSub = UserSubscription(
                    uid = uid,
                    tier = PlanTier.fromId(subDoc.getString("planId")),
                    status = subDoc.getString("status") ?: "active",
                    expiresAtMillis = subDoc.getLong("expiresAtMillis"),
                    isDemoMode = subDoc.getBoolean("isDemoMode") ?: true
                )
                saveLocalSubscription(remoteSub)
                _subscription.value = remoteSub
            }

            // 3. Load user daily usage & reset if it's a new day
            val usageDoc = db.collection(COLLECTION_USAGE).document(uid).get().await()
            if (usageDoc.exists()) {
                val remoteUsage = DailyUsage(
                    uid = uid,
                    ideasUsedToday = usageDoc.getLong("dailyIdeasUsed")?.toInt() ?: 0,
                    captionsUsedToday = usageDoc.getLong("dailyCaptionsUsed")?.toInt() ?: 0,
                    lastResetDate = usageDoc.getString("lastResetDate") ?: todayDateString()
                )
                val normalized = normalizeDailyReset(remoteUsage)
                saveLocalUsage(normalized)
                _usage.value = normalized
                if (normalized.lastResetDate != remoteUsage.lastResetDate) {
                    syncUsageToFirestore(normalized)
                }
            }
        } catch (_: Exception) {
            // Keep cached offline values if network/Firestore is unavailable
        }
    }

    override suspend fun switchDemoPlan(uid: String, newTier: PlanTier): Result<UserSubscription> {
        if (uid.isBlank()) return Result.failure(IllegalStateException("User not signed in."))

        val expiryMillis = if (newTier == PlanTier.FREE) {
            null
        } else {
            System.currentTimeMillis() + THIRTY_DAYS_MILLIS
        }

        val updated = UserSubscription(
            uid = uid,
            tier = newTier,
            status = "active",
            expiresAtMillis = expiryMillis,
            isDemoMode = true
        )
        saveLocalSubscription(updated)
        _subscription.value = updated

        if (isFirebaseConfigured) {
            try {
                FirebaseFirestore.getInstance()
                    .collection(COLLECTION_SUBSCRIPTIONS)
                    .document(uid)
                    .set(
                        mapOf(
                            "uid" to uid,
                            "planId" to newTier.id,
                            "planName" to newTier.displayName,
                            "status" to "active",
                            "expiresAtMillis" to expiryMillis,
                            "isDemoMode" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                    .await()
            } catch (e: Exception) {
                return Result.failure(e)
            }
        }
        return Result.success(updated)
    }

    override fun currentPlanConfig(): PlanConfig {
        val tier = _subscription.value.tier
        return _planConfigs.value[tier] ?: DefaultPlanConfigs.configs.getValue(PlanTier.FREE)
    }

    override fun hasFeatureAccess(feature: PremiumFeature): Boolean {
        return _subscription.value.tier.ordinal >= feature.requiredTier.ordinal
    }

    override fun canUseAiIdea(): Boolean {
        val normalized = normalizeDailyReset(_usage.value)
        _usage.value = normalized
        return normalized.ideasUsedToday < currentPlanConfig().dailyIdeaLimit
    }

    override fun canUseAiCaption(): Boolean {
        val normalized = normalizeDailyReset(_usage.value)
        _usage.value = normalized
        return normalized.captionsUsedToday < currentPlanConfig().dailyCaptionLimit
    }

    override suspend fun recordAiIdeaUsage(uid: String): Result<DailyUsage> {
        val current = normalizeDailyReset(_usage.value)
        val updated = current.copy(uid = uid, ideasUsedToday = current.ideasUsedToday + 1)
        saveLocalUsage(updated)
        _usage.value = updated
        if (isFirebaseConfigured) {
            syncUsageToFirestore(updated)
        }
        return Result.success(updated)
    }

    override suspend fun recordAiCaptionUsage(uid: String): Result<DailyUsage> {
        val current = normalizeDailyReset(_usage.value)
        val updated = current.copy(uid = uid, captionsUsedToday = current.captionsUsedToday + 1)
        saveLocalUsage(updated)
        _usage.value = updated
        if (isFirebaseConfigured) {
            syncUsageToFirestore(updated)
        }
        return Result.success(updated)
    }

    override fun clearSession() {
        _subscription.value = UserSubscription()
        _usage.value = DailyUsage(lastResetDate = todayDateString())
    }

    private suspend fun syncUsageToFirestore(usage: DailyUsage) {
        try {
            FirebaseFirestore.getInstance()
                .collection(COLLECTION_USAGE)
                .document(usage.uid)
                .set(
                    mapOf(
                        "uid" to usage.uid,
                        "dailyIdeasUsed" to usage.ideasUsedToday,
                        "dailyCaptionsUsed" to usage.captionsUsedToday,
                        "lastResetDate" to usage.lastResetDate,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                .await()
        } catch (_: Exception) {
            // Local cache retains updated counts
        }
    }

    private fun normalizeDailyReset(usage: DailyUsage): DailyUsage {
        val today = todayDateString()
        return if (usage.lastResetDate != today) {
            usage.copy(ideasUsedToday = 0, captionsUsedToday = 0, lastResetDate = today)
        } else {
            usage
        }
    }

    private fun readLocalSubscription(uid: String): UserSubscription {
        val tierId = prefs.getString("${uid}_plan_id", PlanTier.FREE.id)
        val expires = prefs.getLong("${uid}_expires_at", -1L).let { if (it > 0L) it else null }
        return UserSubscription(
            uid = uid,
            tier = PlanTier.fromId(tierId),
            status = prefs.getString("${uid}_status", "active") ?: "active",
            expiresAtMillis = expires,
            isDemoMode = true
        )
    }

    private fun saveLocalSubscription(sub: UserSubscription) {
        prefs.edit {
            putString("${sub.uid}_plan_id", sub.tier.id)
            putString("${sub.uid}_status", sub.status)
            putLong("${sub.uid}_expires_at", sub.expiresAtMillis ?: -1L)
        }
    }

    private fun readLocalUsage(uid: String): DailyUsage {
        return DailyUsage(
            uid = uid,
            ideasUsedToday = prefs.getInt("${uid}_ideas_used", 0),
            captionsUsedToday = prefs.getInt("${uid}_captions_used", 0),
            lastResetDate = prefs.getString("${uid}_reset_date", todayDateString()) ?: todayDateString()
        )
    }

    private fun saveLocalUsage(usage: DailyUsage) {
        prefs.edit {
            putInt("${usage.uid}_ideas_used", usage.ideasUsedToday)
            putInt("${usage.uid}_captions_used", usage.captionsUsedToday)
            putString("${usage.uid}_reset_date", usage.lastResetDate)
        }
    }

    private fun todayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    private companion object {
        const val PREFS_NAME = "creatorlift_subscription_cache"
        const val COLLECTION_PLANS = "subscription_plans"
        const val COLLECTION_SUBSCRIPTIONS = "subscriptions"
        const val COLLECTION_USAGE = "usage"
        const val THIRTY_DAYS_MILLIS = 30L * 24L * 60L * 60L * 1000L
    }
}
