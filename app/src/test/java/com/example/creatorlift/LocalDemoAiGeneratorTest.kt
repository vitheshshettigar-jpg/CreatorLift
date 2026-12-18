package com.example.creatorlift

import com.example.creatorlift.data.remote.LocalDemoAiGenerator
import com.example.creatorlift.domain.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalDemoAiGeneratorTest {

    @Test
    fun generateIdeas_returnsThreeDemoIdeasInEachSupportedLanguage() {
        AppLanguage.entries.forEach { language ->
            val ideas = LocalDemoAiGenerator.generateIdeas(
                niche = "Tech & Gadgets",
                audience = "College Students",
                platform = "Instagram Reels",
                language = language,
                topicHint = "Budget Mic"
            )
            assertEquals(3, ideas.size)
            ideas.forEach { idea ->
                assertEquals(language, idea.language)
                assertTrue(idea.isDemoGenerated)
                assertTrue(idea.title.isNotBlank())
                assertTrue(idea.hook.isNotBlank())
                assertTrue(idea.callToAction.isNotBlank())
            }
        }
    }

    @Test
    fun generateCaptions_includesCaptionsHooksHashtagsAndCta() {
        AppLanguage.entries.forEach { language ->
            val bundle = LocalDemoAiGenerator.generateCaptions(
                topic = "Phone Photography",
                niche = "Tech & Gadgets",
                platform = "YouTube Shorts",
                language = language
            )
            assertTrue(bundle.isDemoGenerated)
            assertEquals(language, bundle.language)
            assertTrue(bundle.instagramCaption.isNotBlank())
            assertTrue(bundle.youtubeDescription.isNotBlank())
            assertTrue(bundle.reelsHooks.isNotEmpty())
            assertTrue(bundle.hashtags.isNotEmpty())
            assertTrue(bundle.callToAction.isNotBlank())
        }
    }
}
