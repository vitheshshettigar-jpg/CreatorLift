package com.example.creatorlift

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.creatorlift.core.common.ThemeMode
import com.example.creatorlift.core.common.ThemePreferences
import com.example.creatorlift.core.localization.LocalizedStrings
import com.example.creatorlift.domain.model.AppLanguage
import com.example.creatorlift.data.repository.AiStudioRepository
import com.example.creatorlift.data.repository.AuthRepository
import com.example.creatorlift.data.repository.CollabRepository
import com.example.creatorlift.data.repository.CreatorProfileRepository
import com.example.creatorlift.data.repository.InsightsRepository
import com.example.creatorlift.data.repository.PlannerRepository
import com.example.creatorlift.data.repository.SubscriptionRepository
import com.example.creatorlift.data.repository.TrendsRepository
import com.example.creatorlift.ui.auth.AuthViewModel
import com.example.creatorlift.ui.components.CreatorLiftBottomBar
import com.example.creatorlift.ui.components.WateryAuroraBackground
import com.example.creatorlift.ui.navigation.BottomNavItem
import com.example.creatorlift.ui.navigation.CreatorLiftNavGraph
import com.example.creatorlift.ui.navigation.Routes
import com.example.creatorlift.ui.profile.ProfileViewModel
import com.example.creatorlift.ui.theme.CreatorLiftTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as CreatorLiftApp).container
        setContent {
            val themeMode by container.themePreferences.themeMode.collectAsState()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            CreatorLiftTheme(darkTheme = darkTheme) {
                CreatorLiftAppShell(
                    authRepository = container.authRepository,
                    profileRepository = container.profileRepository,
                    subscriptionRepository = container.subscriptionRepository,
                    aiStudioRepository = container.aiStudioRepository,
                    trendsRepository = container.trendsRepository,
                    plannerRepository = container.plannerRepository,
                    insightsRepository = container.insightsRepository,
                    collabRepository = container.collabRepository,
                    themePreferences = container.themePreferences
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorLiftAppShell(
    authRepository: AuthRepository,
    profileRepository: CreatorProfileRepository,
    subscriptionRepository: SubscriptionRepository,
    aiStudioRepository: AiStudioRepository,
    trendsRepository: TrendsRepository,
    plannerRepository: PlannerRepository,
    insightsRepository: InsightsRepository,
    collabRepository: CollabRepository,
    themePreferences: ThemePreferences
) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.provideFactory(authRepository)
    )
    val profileViewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModel.provideFactory(profileRepository)
    )
    val profile by profileViewModel.profile.collectAsState()
    val appStrings = LocalizedStrings.forLanguage(profile?.preferredLanguage ?: AppLanguage.ENGLISH)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val currentTab = BottomNavItem.entries.find { it.route == currentRoute }
    val showChrome = currentTab != null

    WateryAuroraBackground {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                if (showChrome) {
                    val titleText = if (currentTab == BottomNavItem.HOME) {
                        "CreatorLift"
                    } else {
                        appStrings.labelFor(currentTab)
                    }
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        actions = {
                            if (currentTab == BottomNavItem.PROFILE) {
                                IconButton(onClick = { navController.navigate(Routes.SETTINGS) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Settings"
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = androidx.compose.ui.graphics.Color.Transparent,
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        )
                    )
                }
            },
            bottomBar = {
                if (showChrome) {
                    CreatorLiftBottomBar(
                        currentRoute = currentRoute,
                        strings = appStrings,
                        onNavigate = { item ->
                            navController.navigate(item.route) {
                                popUpTo(Routes.HOME) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            CreatorLiftNavGraph(
                navController = navController,
                authRepository = authRepository,
                profileRepository = profileRepository,
                subscriptionRepository = subscriptionRepository,
                aiStudioRepository = aiStudioRepository,
                trendsRepository = trendsRepository,
                plannerRepository = plannerRepository,
                insightsRepository = insightsRepository,
                collabRepository = collabRepository,
                themePreferences = themePreferences,
                authViewModel = authViewModel,
                profileViewModel = profileViewModel,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
