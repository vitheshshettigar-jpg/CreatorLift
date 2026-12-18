package com.example.creatorlift

import com.example.creatorlift.domain.model.AppLanguage
import com.example.creatorlift.domain.model.CollabStatus
import com.example.creatorlift.domain.model.PlanStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class DomainEnumsTest {

    @Test
    fun appLanguage_parsesCodesNamesAndFallbacks() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromNameOrCode("en"))
        assertEquals(AppLanguage.HINDI, AppLanguage.fromNameOrCode("hi"))
        assertEquals(AppLanguage.KANNADA, AppLanguage.fromNameOrCode("kn"))
        assertEquals(AppLanguage.KANNADA, AppLanguage.fromNameOrCode("Kannada"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromNameOrCode(null))
    }

    @Test
    fun planStatus_parsesValuesSafely() {
        assertEquals(PlanStatus.PLANNED, PlanStatus.fromName("PLANNED"))
        assertEquals(PlanStatus.IN_PROGRESS, PlanStatus.fromName("in_progress"))
        assertEquals(PlanStatus.COMPLETED, PlanStatus.fromName("COMPLETED"))
        assertEquals(PlanStatus.PLANNED, PlanStatus.fromName("invalid"))
    }

    @Test
    fun collabStatus_parsesValuesSafely() {
        assertEquals(CollabStatus.PROSPECT, CollabStatus.fromName("PROSPECT"))
        assertEquals(CollabStatus.PITCHED, CollabStatus.fromName("pitched"))
        assertEquals(CollabStatus.IN_TALKS, CollabStatus.fromName("IN_TALKS"))
        assertEquals(CollabStatus.CONFIRMED, CollabStatus.fromName("CONFIRMED"))
        assertEquals(CollabStatus.COMPLETED, CollabStatus.fromName("COMPLETED"))
        assertEquals(CollabStatus.PROSPECT, CollabStatus.fromName(null))
    }
}
