package com.example.creatorlift.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.creatorlift.core.common.ThemePreferences
import com.example.creatorlift.data.repository.AiStudioRepository
import com.example.creatorlift.data.repository.AuthRepository
import com.example.creatorlift.data.repository.CollabRepository
import com.example.creatorlift.data.repository.CreatorProfileRepository
import com.example.creatorlift.data.repository.InsightsRepository
import com.example.creatorlift.data.repository.PlannerRepository
import com.example.creatorlift.data.repository.SubscriptionRepository
import com.example.creatorlift.data.repository.TrendsRepository
import com.example.creatorlift.domain.model.PremiumFeature
import com.example.creatorlift.ui.aistudio.AiStudioScreen
import com.example.creatorlift.ui.aistudio.AiStudioViewModel
import com.example.creatorlift.ui.auth.AuthViewModel
import com.example.creatorlift.ui.auth.ForgotPasswordScreen
import com.example.creatorlift.ui.auth.LoginScreen
import com.example.creatorlift.ui.auth.RegisterScreen
import com.example.creatorlift.ui.collab.CollabScreen
import com.example.creatorlift.ui.collab.CollabViewModel
import com.example.creatorlift.ui.discover.DiscoverScreen
import com.example.creatorlift.ui.discover.DiscoverViewModel
import com.example.creatorlift.ui.home.HomeScreen
import com.example.creatorlift.ui.home.HomeViewModel
import com.example.creatorlift.ui.insights.InsightsScreen
import com.example.creatorlift.ui.insights.InsightsViewModel
import com.example.creatorlift.ui.onboarding.OnboardingScreen
import com.example.creatorlift.ui.onboarding.OnboardingViewModel
import com.example.creatorlift.ui.planner.PlannerScreen
import com.example.creatorlift.ui.planner.PlannerViewModel
import com.example.creatorlift.ui.profile.ProfileScreen
import com.example.creatorlift.ui.profile.ProfileViewModel
import com.example.creatorlift.ui.settings.CreatorLiftLegalContent
import com.example.creatorlift.ui.settings.LegalDocumentScreen
import com.example.creatorlift.ui.settings.SettingsScreen
import com.example.creatorlift.ui.settings.SettingsViewModel
import com.example.creatorlift.ui.splash.SplashScreen
import com.example.creatorlift.ui.subscription.LockedFeatureDialog
import com.example.creatorlift.ui.subscription.SubscriptionScreen
import com.example.creatorlift.ui.subscription.SubscriptionViewModel
import kotlinx.coroutines.launch

@Composable
fun CreatorLiftNavGraph(
    navController: NavHostController,
    authRepository: AuthRepository,
    profileRepository: CreatorProfileRepository,
    subscriptionRepository: SubscriptionRepository,
    aiStudioRepository: AiStudioRepository,
    trendsRepository: TrendsRepository,
    plannerRepository: PlannerRepository,
    insightsRepository: InsightsRepository,
    collabRepository: CollabRepository,
    themePreferences: ThemePreferences,
    authViewModel: AuthViewModel,
    profileViewModel: ProfileViewModel,
    modifier: Modifier = Modifier
) {
    val authUiState by authViewModel.uiState.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val creatorProfile by profileViewModel.profile.collectAsState()
    val subscription by subscriptionRepository.subscription.collectAsState()
    val scope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                uid = currentUser?.uid,
                onCheckOnboardingCompleted = { uid ->
                    subscriptionRepository.loadSubscriptionAndUsage(uid)
                    profileViewModel.loadProfileAndCheckOnboarding(uid)
                },
                onNavigateToHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                uiState = authUiState,
                onSignInClick = { email, password ->
                    authViewModel.signIn(email, password) {
                        scope.launch {
                            val uid = authViewModel.currentUser.value?.uid
                            val completed = if (uid != null) {
                                subscriptionRepository.loadSubscriptionAndUsage(uid)
                                profileViewModel.loadProfileAndCheckOnboarding(uid)
                            } else false
                            val destination = if (completed) Routes.HOME else Routes.ONBOARDING
                            navController.navigate(destination) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                    }
                },
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(Routes.REGISTER)
                },
                onNavigateToForgotPassword = {
                    authViewModel.clearMessages()
                    navController.navigate(Routes.FORGOT_PASSWORD)
                },
                onClearMessages = authViewModel::clearMessages
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                uiState = authUiState,
                onRegisterClick = { name, email, password, confirm ->
                    authViewModel.register(name, email, password, confirm) {
                        scope.launch {
                            val uid = authViewModel.currentUser.value?.uid
                            if (uid != null) {
                                subscriptionRepository.loadSubscriptionAndUsage(uid)
                            }
                            navController.navigate(Routes.ONBOARDING) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                    }
                },
                onNavigateBack = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                },
                onClearMessages = authViewModel::clearMessages
            )
        }

        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                uiState = authUiState,
                onSendResetClick = authViewModel::sendPasswordReset,
                onNavigateBack = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                },
                onClearMessages = authViewModel::clearMessages
            )
        }

        composable(Routes.ONBOARDING) {
            val onboardingViewModel: OnboardingViewModel = viewModel(
                factory = OnboardingViewModel.provideFactory(authRepository, profileRepository)
            )
            val onboardingState by onboardingViewModel.uiState.collectAsState()
            OnboardingScreen(
                uiState = onboardingState,
                isEditMode = false,
                onNameChange = onboardingViewModel::updateCreatorName,
                onPlatformSelect = onboardingViewModel::updatePlatform,
                onNicheSelect = onboardingViewModel::updateNiche,
                onLanguageSelect = onboardingViewModel::updateLanguage,
                onAudienceSelect = onboardingViewModel::updateAudienceType,
                onFollowerRangeSelect = onboardingViewModel::updateFollowerRange,
                onGoalSelect = onboardingViewModel::updateMainGoal,
                onValidationError = onboardingViewModel::setError,
                onFinish = {
                    onboardingViewModel.saveOnboarding {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.EDIT_PROFILE) {
            val onboardingViewModel: OnboardingViewModel = viewModel(
                factory = OnboardingViewModel.provideFactory(authRepository, profileRepository)
            )
            val onboardingState by onboardingViewModel.uiState.collectAsState()
            OnboardingScreen(
                uiState = onboardingState,
                isEditMode = true,
                onNameChange = onboardingViewModel::updateCreatorName,
                onPlatformSelect = onboardingViewModel::updatePlatform,
                onNicheSelect = onboardingViewModel::updateNiche,
                onLanguageSelect = onboardingViewModel::updateLanguage,
                onAudienceSelect = onboardingViewModel::updateAudienceType,
                onFollowerRangeSelect = onboardingViewModel::updateFollowerRange,
                onGoalSelect = onboardingViewModel::updateMainGoal,
                onValidationError = onboardingViewModel::setError,
                onFinish = {
                    onboardingViewModel.saveOnboarding {
                        navController.popBackStack()
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.provideFactory(
                    authRepository = authRepository,
                    profileRepository = profileRepository,
                    subscriptionRepository = subscriptionRepository
                )
            )
            val homeProfile by homeViewModel.profile.collectAsState()
            val homeSub by homeViewModel.subscription.collectAsState()
            val homeUsage by homeViewModel.usage.collectAsState()
            val homeConfigs by homeViewModel.planConfigs.collectAsState()
            val lockedFeature by homeViewModel.lockedFeaturePrompt.collectAsState()

            HomeScreen(
                profile = homeProfile,
                subscription = homeSub,
                usage = homeUsage,
                planConfig = homeConfigs[homeSub.tier],
                hasInsightsAccess = homeViewModel.hasFeatureAccess(PremiumFeature.ADVANCED_INSIGHTS),
                hasWeeklyPlanAccess = homeViewModel.hasFeatureAccess(PremiumFeature.WEEKLY_AI_PLAN),
                onOpenSubscription = { navController.navigate(Routes.SUBSCRIPTION) },
                onOpenAiStudio = { navigateToTab(navController, Routes.AI_STUDIO) },
                onOpenDiscover = { navigateToTab(navController, Routes.DISCOVER) },
                onOpenPlanner = { navigateToTab(navController, Routes.PLANNER) },
                onOpenInsights = { navController.navigate(Routes.INSIGHTS) },
                onOpenCollab = { navController.navigate(Routes.COLLAB) },
                onLockedFeatureClick = homeViewModel::requestLockedFeature
            )

            lockedFeature?.let { feature ->
                LockedFeatureDialog(
                    feature = feature,
                    onUpgradeClick = {
                        homeViewModel.dismissLockedFeaturePrompt()
                        navController.navigate(Routes.SUBSCRIPTION)
                    },
                    onDismiss = homeViewModel::dismissLockedFeaturePrompt
                )
            }
        }

        composable(Routes.SUBSCRIPTION) {
            val subViewModel: SubscriptionViewModel = viewModel(
                factory = SubscriptionViewModel.provideFactory(authRepository, subscriptionRepository)
            )
            val sub by subViewModel.subscription.collectAsState()
            val usage by subViewModel.usage.collectAsState()
            val configs by subViewModel.planConfigs.collectAsState()
            val isSwitching by subViewModel.isSwitching.collectAsState()
            val statusMessage by subViewModel.statusMessage.collectAsState()

            SubscriptionScreen(
                subscription = sub,
                usage = usage,
                planConfigs = configs,
                isSwitching = isSwitching,
                statusMessage = statusMessage,
                onSwitchPlan = subViewModel::switchDemoPlan,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.INSIGHTS) {
            val insightsViewModel: InsightsViewModel = viewModel(
                factory = InsightsViewModel.provideFactory(
                    authRepository = authRepository,
                    profileRepository = profileRepository,
                    insightsRepository = insightsRepository
                )
            )
            val insightsState by insightsViewModel.uiState.collectAsState()
            InsightsScreen(
                uiState = insightsState,
                onRetry = insightsViewModel::loadAnalytics,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.COLLAB) {
            val collabViewModel: CollabViewModel = viewModel(
                factory = CollabViewModel.provideFactory(
                    authRepository = authRepository,
                    profileRepository = profileRepository,
                    subscriptionRepository = subscriptionRepository,
                    collabRepository = collabRepository
                )
            )
            val collabState by collabViewModel.uiState.collectAsState()
            val collabProfile by collabViewModel.profile.collectAsState()
            val collaborations by collabViewModel.collaborations.collectAsState()

            CollabScreen(
                uiState = collabState,
                profile = collabProfile,
                collaborations = collaborations,
                hasProTemplates = collabViewModel.hasProTemplateAccess(),
                onSelectTab = collabViewModel::selectTab,
                onUpdateMediaKit = collabViewModel::updateMediaKit,
                onSaveMediaKit = collabViewModel::saveMediaKit,
                onBrandNameChange = collabViewModel::updateTargetBrandName,
                onBrandEmailChange = collabViewModel::updateTargetBrandEmail,
                onSelectTemplate = collabViewModel::selectTemplate,
                onGenerateEmail = collabViewModel::generatePitchEmail,
                onAddCollab = collabViewModel::addCollaboration,
                onUpdateStatus = collabViewModel::updateCollabStatus,
                onDeleteCollab = collabViewModel::deleteCollaboration,
                onUpgradeClick = { navController.navigate(Routes.SUBSCRIPTION) },
                onClearFeedback = collabViewModel::clearFeedback,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.DISCOVER) {
            val discoverViewModel: DiscoverViewModel = viewModel(
                factory = DiscoverViewModel.provideFactory(
                    profileRepository = profileRepository,
                    subscriptionRepository = subscriptionRepository,
                    trendsRepository = trendsRepository
                )
            )
            val discoverState by discoverViewModel.uiState.collectAsState()
            val subState by discoverViewModel.currentTier.collectAsState()
            val hasPro = subState.tier.ordinal >= com.example.creatorlift.domain.model.PlanTier.PRO.ordinal

            DiscoverScreen(
                uiState = discoverState,
                userNiche = discoverViewModel.userNiche,
                hasProAccess = hasPro,
                onSelectNiche = discoverViewModel::selectNiche,
                onSearchChange = discoverViewModel::updateSearchQuery,
                onToggleRisingOnly = discoverViewModel::toggleRisingOnly,
                onUseInAiStudio = { navigateToTab(navController, Routes.AI_STUDIO) },
                onUpgradeClick = { navController.navigate(Routes.SUBSCRIPTION) },
                onRetry = { discoverViewModel.loadTrends() }
            )
        }
        composable(Routes.PLANNER) {
            val plannerViewModel: PlannerViewModel = viewModel(
                factory = PlannerViewModel.provideFactory(
                    authRepository = authRepository,
                    profileRepository = profileRepository,
                    plannerRepository = plannerRepository
                )
            )
            val plans by plannerViewModel.plans.collectAsState()
            val selectedFilter by plannerViewModel.selectedStatusFilter.collectAsState()

            PlannerScreen(
                plans = plans,
                selectedFilter = selectedFilter,
                defaultPlatform = plannerViewModel.defaultPlatform,
                onFilterChange = plannerViewModel::setStatusFilter,
                onAddPlan = plannerViewModel::addPlan,
                onUpdateStatus = plannerViewModel::updateStatus,
                onDeletePlan = plannerViewModel::deletePlan
            )
        }
        composable(Routes.AI_STUDIO) {
            val aiViewModel: AiStudioViewModel = viewModel(
                factory = AiStudioViewModel.provideFactory(
                    authRepository = authRepository,
                    profileRepository = profileRepository,
                    subscriptionRepository = subscriptionRepository,
                    aiStudioRepository = aiStudioRepository
                )
            )
            val uiState by aiViewModel.uiState.collectAsState()
            val savedItems by aiViewModel.savedItems.collectAsState()
            val aiSub by aiViewModel.subscription.collectAsState()
            val aiUsage by aiViewModel.usage.collectAsState()
            val aiConfigs by aiViewModel.planConfigs.collectAsState()

            AiStudioScreen(
                uiState = uiState,
                savedItems = savedItems,
                usage = aiUsage,
                planConfig = aiConfigs[aiSub.tier],
                onSelectTab = aiViewModel::selectTab,
                onTopicChange = aiViewModel::updateTopicInput,
                onLanguageChange = aiViewModel::updateLanguage,
                onGenerateIdeas = aiViewModel::generateIdeas,
                onGenerateCaptions = aiViewModel::generateCaptions,
                onSaveIdea = aiViewModel::saveIdea,
                onSaveCaptionBundle = aiViewModel::saveCaptionBundle,
                onDeleteSavedItem = aiViewModel::deleteSavedItem,
                onOpenSubscription = { navController.navigate(Routes.SUBSCRIPTION) },
                onDismissLimitPrompt = aiViewModel::dismissLimitPrompt,
                onClearFeedback = aiViewModel::clearFeedback
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                currentUser = currentUser,
                creatorProfile = creatorProfile,
                subscription = subscription,
                onManageSubscriptionClick = { navController.navigate(Routes.SUBSCRIPTION) },
                onLanguageChange = profileViewModel::updateLanguage,
                onSignOutClick = {
                    profileViewModel.clearSession()
                    subscriptionRepository.clearSession()
                    authViewModel.signOut()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SETTINGS) {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.provideFactory(
                    authRepository = authRepository,
                    profileRepository = profileRepository,
                    subscriptionRepository = subscriptionRepository,
                    themePreferences = themePreferences
                )
            )
            val sUser by settingsViewModel.currentUser.collectAsState()
            val sProfile by settingsViewModel.profile.collectAsState()
            val sSub by settingsViewModel.subscription.collectAsState()
            val sTheme by settingsViewModel.themeMode.collectAsState()
            val sProcessing by settingsViewModel.isProcessing.collectAsState()
            val sMessage by settingsViewModel.statusMessage.collectAsState()

            SettingsScreen(
                currentUser = sUser,
                profile = sProfile,
                subscription = sSub,
                themeMode = sTheme,
                isProcessing = sProcessing,
                statusMessage = sMessage,
                onThemeChange = settingsViewModel::setThemeMode,
                onEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },
                onManageSubscription = { navController.navigate(Routes.SUBSCRIPTION) },
                onCancelSubscription = settingsViewModel::cancelSubscriptionToFree,
                onOpenPrivacyPolicy = { navController.navigate(Routes.PRIVACY_POLICY) },
                onOpenTerms = { navController.navigate(Routes.TERMS) },
                onSignOut = {
                    profileViewModel.clearSession()
                    subscriptionRepository.clearSession()
                    authViewModel.signOut()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onDeleteAccount = {
                    settingsViewModel.deleteAccountPermanently {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onClearMessage = settingsViewModel::clearStatusMessage,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PRIVACY_POLICY) {
            LegalDocumentScreen(
                title = "Privacy Policy",
                sections = CreatorLiftLegalContent.privacyPolicy,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.TERMS) {
            LegalDocumentScreen(
                title = "Terms & Conditions",
                sections = CreatorLiftLegalContent.termsAndConditions,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

private fun navigateToTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
