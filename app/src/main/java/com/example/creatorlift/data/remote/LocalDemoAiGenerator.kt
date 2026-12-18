package com.example.creatorlift.data.remote

import com.example.creatorlift.domain.model.AppLanguage
import com.example.creatorlift.domain.model.CaptionBundle
import com.example.creatorlift.domain.model.ContentIdea
import java.util.UUID

/**
 * Generates personalized demo content ideas and captions locally in English, Hindi, or Kannada
 * when a live Gemini backend proxy is not configured or unavailable.
 */
object LocalDemoAiGenerator {

    fun generateIdeas(
        niche: String,
        audience: String,
        platform: String,
        language: AppLanguage,
        topicHint: String
    ): List<ContentIdea> {
        val cleanNiche = niche.ifBlank { "Creator Growth" }
        val cleanAudience = audience.ifBlank { "Beginners" }
        val cleanPlatform = platform.ifBlank { "Reels & Shorts" }
        val focus = topicHint.ifBlank { cleanNiche }

        return when (language) {
            AppLanguage.HINDI -> listOf(
                ContentIdea(
                    id = UUID.randomUUID().toString(),
                    title = "$focus में 3 बड़ी गलतियाँ जो $cleanAudience करते हैं",
                    hook = "\"अगर आप $cleanPlatform पर तेज़ी से बढ़ना चाहते हैं, तो ये 3 गलतियाँ आज ही रोक दें!\"",
                    description = "$cleanAudience के लिए आसान भाषा में बताएं कि $cleanNiche में शुरुआत करते समय क्या नहीं करना चाहिए और सही तरीका क्या है।",
                    suggestedFormat = "30–45 सेकंड $cleanPlatform टॉकिंग हेड + स्क्रीन टेक्स्ट",
                    callToAction = "इस वीडियो को सेव करें और कमेंट में 'START' लिखें!",
                    language = language,
                    isDemoGenerated = true
                ),
                ContentIdea(
                    id = UUID.randomUUID().toString(),
                    title = "मेरे शहर से $focus शुरू करने की असली कहानी",
                    hook = "\"बिना महंगे कैमरे के मैंने $cleanNiche में पहला स्टेप कैसे लिया...\"",
                    description = "अपनी असल यात्रा और छोटे शहर के अनुभव को साझा करें ताकि $cleanAudience आपसे जुड़ सकें।",
                    suggestedFormat = "स्टोरीटेलिंग वॉयसओवर + बी-रोल क्लिप्स",
                    callToAction = "ऐसे ही रियल टिप्स के लिए फॉलो ज़रूर करें!",
                    language = language,
                    isDemoGenerated = true
                ),
                ContentIdea(
                    id = UUID.randomUUID().toString(),
                    title = "$focus के लिए 1-मिनट का आसान चेकलिस्ट",
                    hook = "\"क्या आप भी $focus में कन्फ्यूज हैं? ये 4 पॉइंट्स नोट कर लें!\"",
                    description = "एक तेज़ और प्रैक्टिकल गाइड जो $cleanAudience तुरंत इस्तेमाल कर सकें।",
                    suggestedFormat = "कैरोसेल पोस्ट या क्विक कट्स रील",
                    callToAction = "अपने उस दोस्त को शेयर करें जिसे इसकी जरूरत है।",
                    language = language,
                    isDemoGenerated = true
                )
            )

            AppLanguage.KANNADA -> listOf(
                ContentIdea(
                    id = UUID.randomUUID().toString(),
                    title = "$focus ನಲ್ಲಿ $cleanAudience ಮಾಡುವ 3 ಸಾಮಾನ್ಯ ತಪ್ಪುಗಳು",
                    hook = "\"ನೀವು $cleanPlatform ನಲ್ಲಿ ವೇಗವಾಗಿ ಬೆಳೆಯಬೇಕೆಂದರೆ, ಇಂದೇ ಈ 3 ತಪ್ಪುಗಳನ್ನು ನಿಲ್ಲಿಸಿ!\"",
                    description = "$cleanNiche ಕ್ಷೇತ್ರದಲ್ಲಿ ಹೊಸದಾಗಿ ಪ್ರಾರಂಭಿಸುವ $cleanAudience ಗಾಗಿ ಸರಳ ಸಲಹೆಗಳು ಮತ್ತು ಸರಿಯಾದ ವಿಧಾನ.",
                    suggestedFormat = "30–45 ಸೆಕೆಂಡುಗಳ $cleanPlatform ಟಾಕಿಂಗ್ ಹೆಡ್ + ಟೆಕ್ಸ್ಟ್",
                    callToAction = "ಈ ವೀಡಿಯೊವನ್ನು ಸೇವ್ ಮಾಡಿ ಮತ್ತು ಕಾಮೆಂಟ್‌ನಲ್ಲಿ 'YES' ಎಂದು ಬರೆಯಿರಿ!",
                    language = language,
                    isDemoGenerated = true
                ),
                ContentIdea(
                    id = UUID.randomUUID().toString(),
                    title = "ಕಡಿಮೆ ಬಜೆಟ್‌ನಲ್ಲಿ $focus ಪ್ರಾರಂಭಿಸುವುದು ಹೇಗೆ?",
                    hook = "\"ದೊಡ್ಡ ಸ್ಟುಡಿಯೋ ಇಲ್ಲದೆ, ಕೇವಲ ಫೋನ್‌ನಿಂದ $cleanNiche ಕಂಟೆಂಟ್ ಮಾಡುವುದು ಹೇಗೆ ನೋಡಿ...\"",
                    description = "ಮೊಬೈಲ್ ಫೋನ್ ಮತ್ತು ಉಚಿತ ಟೂಲ್ಸ್ ಬಳಸಿ ಗುಣಮಟ್ಟದ ಕಂಟೆಂಟ್ ಮಾಡುವ ಪ್ರಾಯೋಗಿಕ ಮಾರ್ಗದರ್ಶಿ.",
                    suggestedFormat = "ಬಿಹೈಂಡ್ ದಿ ಸೀನ್ಸ್ + ವಾಯ್ಸ್‌ಓವರ್",
                    callToAction = "ಹೆಚ್ಚಿನ ಕ್ರಿಯೇಟರ್ ಟಿಪ್ಸ್‌ಗಾಗಿ ಫಾಲೋ ಮಾಡಿ!",
                    language = language,
                    isDemoGenerated = true
                ),
                ContentIdea(
                    id = UUID.randomUUID().toString(),
                    title = "$focus ಗಾಗಿ 5 ನಿಮಿಷಗಳ ಸಿಂಪಲ್ ಚೆಕ್‌ಲಿಸ್ಟ್",
                    hook = "\"ಪ್ರತಿ ದಿನ ಕಂಟೆಂಟ್ ಐಡಿಯಾ ಸಿಗುತ್ತಿಲ್ಲವೇ? ಈ ಫಾರ್ಮುಲಾ ಟ್ರೈ ಮಾಡಿ!\"",
                    description = "$cleanAudience ಸುಲಭವಾಗಿ ಅಳವಡಿಸಿಕೊಳ್ಳಬಹುದಾದ ಸ್ಟೆಪ್-ಬೈ-ಸ್ಟೆಪ್ ಐಡಿಯಾ.",
                    suggestedFormat = "ಶಾರ್ಟ್ ರೀಲ್ ಅಥವಾ ಕ್ಯಾರೌಸೆಲ್",
                    callToAction = "ನಿಮ್ಮ ಕ್ರಿಯೇಟರ್ ಸ್ನೇಹಿತರಿಗೆ ಶೇರ್ ಮಾಡಿ.",
                    language = language,
                    isDemoGenerated = true
                )
            )

            AppLanguage.ENGLISH -> listOf(
                ContentIdea(
                    id = UUID.randomUUID().toString(),
                    title = "3 Mistakes $cleanAudience Make in $focus",
                    hook = "\"Stop doing these 3 things if you want faster growth in $cleanNiche!\"",
                    description = "Break down 3 common beginner mistakes and show the simple fix in under 45 seconds for $cleanAudience.",
                    suggestedFormat = "30–45 sec $cleanPlatform Talking Head + Bold Captions",
                    callToAction = "Save this post for later and comment 'GUIDE' below!",
                    language = language,
                    isDemoGenerated = true
                ),
                ContentIdea(
                    id = UUID.randomUUID().toString(),
                    title = "How I Create $focus Content with Just a Phone",
                    hook = "\"You don't need an expensive camera to start in $cleanNiche—watch this setup.\"",
                    description = "Show your real, budget-friendly workflow using natural light and free mobile apps.",
                    suggestedFormat = "Behind-the-Scenes B-Roll + Voiceover",
                    callToAction = "Follow for more zero-budget creator tips!",
                    language = language,
                    isDemoGenerated = true
                ),
                ContentIdea(
                    id = UUID.randomUUID().toString(),
                    title = "Beginner's 1-Minute Checklist for $focus",
                    hook = "\"Before you post your next $cleanPlatform video, check these 4 things!\"",
                    description = "Give $cleanAudience a quick, actionable checklist they can follow before hitting publish.",
                    suggestedFormat = "Fast-Paced Listicle Reel / Carousel",
                    callToAction = "Share this with a friend who is starting their creator page!",
                    language = language,
                    isDemoGenerated = true
                )
            )
        }
    }

    fun generateCaptions(
        topic: String,
        niche: String,
        platform: String,
        language: AppLanguage
    ): CaptionBundle {
        val cleanTopic = topic.ifBlank { niche.ifBlank { "Creator Growth" } }
        val nicheTag = niche.replace(Regex("[^A-Za-z0-9]"), "").ifBlank { "CreatorLife" }
        val hashtags = listOf(
            "#$nicheTag",
            "#CreatorLift",
            "#IndianCreators",
            "#ContentTips",
            "#SmallTownCreator",
            "#ReelsIndia"
        )

        return when (language) {
            AppLanguage.HINDI -> CaptionBundle(
                id = UUID.randomUUID().toString(),
                topic = cleanTopic,
                instagramCaption = "$cleanTopic के बारे में सबसे आसान और काम की बात!\n\nशुरुआत में परफेक्ट होने का इंतज़ार मत कीजिए — आज पहला स्टेप लीजिए। छोटे शहर से भी बड़ी पहचान बनाई जा सकती है। ✨\n\nआपको इनमें से कौन सा पॉइंट सबसे अच्छा लगा? कमेंट में बताएं!",
                youtubeDescription = "$cleanTopic | $niche टिप्स ($platform)\n\nइस वीडियो में मैंने $cleanTopic को आसान भाषा में समझाया है ताकि नए क्रिएटर्स बिना कन्फ्यूजन के शुरुआत कर सकें।\n\nअगर वीडियो पसंद आए तो Like और Subscribe ज़रूर करें!",
                reelsHooks = listOf(
                    "\"90% लोग $cleanTopic में ये एक गलती करते हैं...\"",
                    "\"सिर्फ 30 सेकंड में $cleanTopic का सबसे आसान तरीका सीखें!\"",
                    "\"अगर आप अभी शुरुआत कर रहे हैं, तो इसे मिस मत करना!\""
                ),
                hashtags = hashtags,
                callToAction = "इस पोस्ट को सेव करें और अपने क्रिएटर दोस्त को भेजें!",
                language = language,
                isDemoGenerated = true
            )

            AppLanguage.KANNADA -> CaptionBundle(
                id = UUID.randomUUID().toString(),
                topic = cleanTopic,
                instagramCaption = "$cleanTopic ಬಗ್ಗೆ ನೀವು ತಿಳಿಯಲೇಬೇಕಾದ ಸರಳ ಮಾಹಿತಿ! ✨\n\nಪರ್ಫೆಕ್ಟ್ ಆಗಲು ಕಾಯಬೇಡಿ — ಇಂದೇ ನಿಮ್ಮ ಮೊದಲ ಹೆಜ್ಜೆ ಇಡಿ. ನಿಮ್ಮ ಅಭಿಪ್ರಾಯವನ್ನು ಕಾಮೆಂಟ್‌ನಲ್ಲಿ ತಿಳಿಸಿ!",
                youtubeDescription = "$cleanTopic | $niche ಗೈಡ್ ($platform)\n\nಈ ವೀಡಿಯೊದಲ್ಲಿ $cleanTopic ಕುರಿತು ಆರಂಭಿಕ ಕ್ರಿಯೇಟರ್‌ಗಳಿಗೆ ಉಪಯುಕ್ತವಾದ ಸರಳ ಸಲಹೆಗಳನ್ನು ಹಂಚಿಕೊಂಡಿದ್ದೇನೆ.\n\nಇಷ್ಟವಾದರೆ Like, Share ಮತ್ತು Subscribe ಮಾಡಿ!",
                reelsHooks = listOf(
                    "\"$cleanTopic ನಲ್ಲಿ ಹೆಚ್ಚಿನವರು ಮಾಡುವ ಒಂದು ದೊಡ್ಡ ತಪ್ಪು ಇದೇ ನೋಡಿ...\"",
                    "\"ಕೇವಲ 30 ಸೆಕೆಂಡ್‌ನಲ್ಲಿ $cleanTopic ಸೀಕ್ರೆಟ್ ತಿಳಿದುಕೊಳ್ಳಿ!\"",
                    "\"ನೀವು ಹೊಸ ಕ್ರಿಯೇಟರ್ ಆಗಿದ್ದರೆ ಈ ವೀಡಿಯೊ ಸೇವ್ ಮಾಡಿಕೊಳ್ಳಿ!\""
                ),
                hashtags = hashtags,
                callToAction = "ಈ ಪೋಸ್ಟ್ ಸೇವ್ ಮಾಡಿ ಮತ್ತು ಫಾಲೋ ಬಟನ್ ಒತ್ತಿ!",
                language = language,
                isDemoGenerated = true
            )

            AppLanguage.ENGLISH -> CaptionBundle(
                id = UUID.randomUUID().toString(),
                topic = cleanTopic,
                instagramCaption = "Everything you need to know about $cleanTopic — simplified! ✨\n\nYou don't need fancy gear to start; you just need clarity and consistency. Save this post for your next shoot day and drop your questions below!",
                youtubeDescription = "$cleanTopic | Practical $niche Guide for $platform\n\nIn this video, we break down $cleanTopic step-by-step for beginner and growing creators.\n\nSubscribe for weekly creator tips, hooks, and growth strategies!",
                reelsHooks = listOf(
                    "\"90% of beginners miss this simple detail about $cleanTopic...\"",
                    "\"Watch this 30-second breakdown before your next post!\"",
                    "\"Here is the exact $cleanTopic framework I wish I knew earlier.\""
                ),
                hashtags = hashtags,
                callToAction = "Save this for later & tag a creator who needs to see it!",
                language = language,
                isDemoGenerated = true
            )
        }
    }
}
