package com.example.creatorlift

import com.example.creatorlift.domain.model.DefaultPlanConfigs
import com.example.creatorlift.domain.model.PlanTier
import com.example.creatorlift.domain.model.PremiumFeature
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SubscriptionModelsTest {

    @Test
    fun planTierFromId_parsesKnownAndUnknownValuesSafely() {
        assertEquals(PlanTier.FREE, PlanTier.fromId("free"))
        assertEquals(PlanTier.PRO, PlanTier.fromId("PRO"))
        assertEquals(PlanTier.ELITE, PlanTier.fromId("elite"))
        assertEquals(PlanTier.FREE, PlanTier.fromId("unknown_tier"))
        assertEquals(PlanTier.FREE, PlanTier.fromId(null))
    }

    @Test
    fun defaultPlanConfigs_haveIncreasingLimitsAcrossTiers() {
        val free = DefaultPlanConfigs.configs.getValue(PlanTier.FREE)
        val pro = DefaultPlanConfigs.configs.getValue(PlanTier.PRO)
        val elite = DefaultPlanConfigs.configs.getValue(PlanTier.ELITE)

        assertTrue(free.dailyIdeaLimit < pro.dailyIdeaLimit)
        assertTrue(pro.dailyIdeaLimit < elite.dailyIdeaLimit)
        assertTrue(free.dailyCaptionLimit < pro.dailyCaptionLimit)
        assertTrue(pro.dailyCaptionLimit < elite.dailyCaptionLimit)
        assertTrue(free.maxBrandTemplates < pro.maxBrandTemplates)
        assertTrue(pro.maxBrandTemplates < elite.maxBrandTemplates)
    }

    @Test
    fun premiumFeatures_requireProOrElite() {
        assertEquals(PlanTier.PRO, PremiumFeature.ADVANCED_INSIGHTS.requiredTier)
        assertEquals(PlanTier.PRO, PremiumFeature.BRAND_COLLAB_PRO.requiredTier)
        assertEquals(PlanTier.ELITE, PremiumFeature.WEEKLY_AI_PLAN.requiredTier)
        assertEquals(PlanTier.ELITE, PremiumFeature.PRIORITY_STRATEGY.requiredTier)
    }
}
