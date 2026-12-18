package com.example.creatorlift

import android.app.Application
import com.example.creatorlift.core.common.ThemePreferences
import com.example.creatorlift.data.repository.AiStudioRepository
import com.example.creatorlift.data.repository.AuthRepository
import com.example.creatorlift.data.repository.CollabRepository
import com.example.creatorlift.data.repository.CreatorProfileRepository
import com.example.creatorlift.data.repository.DefaultAiStudioRepository
import com.example.creatorlift.data.repository.DefaultCollabRepository
import com.example.creatorlift.data.repository.DefaultInsightsRepository
import com.example.creatorlift.data.repository.DefaultPlannerRepository
import com.example.creatorlift.data.repository.DefaultTrendsRepository
import com.example.creatorlift.data.repository.FirebaseAuthRepository
import com.example.creatorlift.data.repository.FirebaseCreatorProfileRepository
import com.example.creatorlift.data.repository.FirebaseSubscriptionRepository
import com.example.creatorlift.data.repository.InsightsRepository
import com.example.creatorlift.data.repository.PlannerRepository
import com.example.creatorlift.data.repository.SubscriptionRepository
import com.example.creatorlift.data.repository.TrendsRepository

/**
 * Simple dependency container for CreatorLift.
 */
class AppContainer(application: Application) {
    val authRepository: AuthRepository by lazy {
        FirebaseAuthRepository(application)
    }

    val profileRepository: CreatorProfileRepository by lazy {
        FirebaseCreatorProfileRepository(application)
    }

    val subscriptionRepository: SubscriptionRepository by lazy {
        FirebaseSubscriptionRepository(application)
    }

    val aiStudioRepository: AiStudioRepository by lazy {
        DefaultAiStudioRepository(application, subscriptionRepository)
    }

    val trendsRepository: TrendsRepository by lazy {
        DefaultTrendsRepository(application)
    }

    val plannerRepository: PlannerRepository by lazy {
        DefaultPlannerRepository(application)
    }

    val insightsRepository: InsightsRepository by lazy {
        DefaultInsightsRepository(application)
    }

    val collabRepository: CollabRepository by lazy {
        DefaultCollabRepository(application)
    }

    val themePreferences: ThemePreferences by lazy {
        ThemePreferences(application)
    }
}

class CreatorLiftApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
