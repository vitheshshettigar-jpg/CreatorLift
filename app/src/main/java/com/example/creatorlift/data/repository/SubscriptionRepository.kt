package com.example.creatorlift.data.repository

import com.example.creatorlift.domain.model.DailyUsage
import com.example.creatorlift.domain.model.PlanConfig
import com.example.creatorlift.domain.model.PlanTier
import com.example.creatorlift.domain.model.PremiumFeature
import com.example.creatorlift.domain.model.UserSubscription
import kotlinx.coroutines.flow.StateFlow

/**
 * Abstraction for future real payment gateway integration (e.g., Google Play Billing).
 * In the college MVP, Demo Subscription Mode is used instead of live payments.
 */
interface PaymentGatewayAdapter {
    suspend fun initiateCheckout(uid: String, targetTier: PlanTier): Result<String>
}

interface SubscriptionRepository {
    val subscription: StateFlow<UserSubscription>
    val usage: StateFlow<DailyUsage>
    val planConfigs: StateFlow<Map<PlanTier, PlanConfig>>

    suspend fun loadSubscriptionAndUsage(uid: String)
    suspend fun switchDemoPlan(uid: String, newTier: PlanTier): Result<UserSubscription>

    fun currentPlanConfig(): PlanConfig
    fun hasFeatureAccess(feature: PremiumFeature): Boolean
    fun canUseAiIdea(): Boolean
    fun canUseAiCaption(): Boolean
    suspend fun recordAiIdeaUsage(uid: String): Result<DailyUsage>
    suspend fun recordAiCaptionUsage(uid: String): Result<DailyUsage>
    fun clearSession()
}
