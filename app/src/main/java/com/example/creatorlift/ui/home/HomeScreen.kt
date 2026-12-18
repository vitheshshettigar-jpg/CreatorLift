package com.example.creatorlift.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.creatorlift.core.localization.LocalizedStrings
import com.example.creatorlift.domain.model.AppLanguage
import com.example.creatorlift.domain.model.CreatorProfile
import com.example.creatorlift.domain.model.DailyUsage
import com.example.creatorlift.domain.model.PlanConfig
import com.example.creatorlift.domain.model.PremiumFeature
import com.example.creatorlift.domain.model.UserSubscription
import com.example.creatorlift.ui.components.CreatorLiftCard
import com.example.creatorlift.ui.components.CreatorLiftGradientCard
import com.example.creatorlift.ui.components.SectionHeader

@Composable
fun HomeScreen(
    profile: CreatorProfile?,
    subscription: UserSubscription,
    usage: DailyUsage,
    planConfig: PlanConfig?,
    hasInsightsAccess: Boolean,
    hasWeeklyPlanAccess: Boolean,
    onOpenSubscription: () -> Unit,
    onOpenAiStudio: () -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenCollab: () -> Unit,
    onLockedFeatureClick: (PremiumFeature) -> Unit,
    modifier: Modifier = Modifier
) {
    val creatorName = profile?.creatorName?.ifBlank { "Creator" } ?: "Creator"
    val niche = profile?.niche?.ifBlank { "Content Creation" } ?: "Content Creation"
    val platform = profile?.platform?.ifBlank { "Social Media" } ?: "Social Media"
    val strings = LocalizedStrings.forLanguage(profile?.preferredLanguage ?: AppLanguage.ENGLISH)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Bold Gen-Z Welcome Header + Niche Pill
        Text(
            text = "${strings.welcomeGreeting}, $creatorName ✨",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = "$niche  •  $platform",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Realistic Glossy Membership Hero Card
        CreatorLiftGradientCard(onClick = onOpenSubscription) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.18f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = subscription.tier.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Demo Mode • Tap to switch",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.80f)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.20f)
                ) {
                    Text(
                        text = subscription.tier.name,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (planConfig != null) {
                Spacer(modifier = Modifier.height(18.dp))
                val ideaProgress = if (planConfig.dailyIdeaLimit > 0) {
                    (usage.ideasUsedToday.toFloat() / planConfig.dailyIdeaLimit).coerceIn(0.04f, 1f)
                } else 0.04f

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Daily AI Ideas",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Text(
                        text = "${usage.ideasUsedToday} / ${planConfig.dailyIdeaLimit} used",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { ideaProgress },
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.22f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Bento Quick Access Grid
        SectionHeader(title = strings.quickAccess)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BentoAccessTile(
                title = "AI Studio",
                subtitle = "Ideas & Hooks",
                icon = Icons.Rounded.AutoAwesome,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.primary,
                badgeText = null,
                onClick = onOpenAiStudio,
                modifier = Modifier.weight(1f)
            )
            BentoAccessTile(
                title = "Discover",
                subtitle = "Viral Trends",
                icon = Icons.Rounded.Explore,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.secondary,
                badgeText = null,
                onClick = onOpenDiscover,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BentoAccessTile(
                title = "Planner",
                subtitle = "Schedule & Alerts",
                icon = Icons.Rounded.CalendarMonth,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                iconTint = MaterialTheme.colorScheme.tertiary,
                badgeText = null,
                onClick = onOpenPlanner,
                modifier = Modifier.weight(1f)
            )
            BentoAccessTile(
                title = "Insights",
                subtitle = if (hasInsightsAccess) "Growth Charts" else "Analytics",
                icon = Icons.Rounded.Insights,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.primary,
                badgeText = if (hasInsightsAccess) null else "PRO",
                onClick = {
                    if (hasInsightsAccess) onOpenInsights()
                    else onLockedFeatureClick(PremiumFeature.ADVANCED_INSIGHTS)
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BentoAccessTile(
                title = "Brand Collab",
                subtitle = "Media Kit & Pitch",
                icon = Icons.Rounded.Handshake,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.secondary,
                badgeText = null,
                onClick = onOpenCollab,
                modifier = Modifier.weight(1f)
            )
            BentoAccessTile(
                title = "Weekly Plan",
                subtitle = if (hasWeeklyPlanAccess) "7-Day Strategy" else "AI Schedule",
                icon = Icons.Rounded.WorkspacePremium,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                iconTint = MaterialTheme.colorScheme.tertiary,
                badgeText = if (hasWeeklyPlanAccess) null else "ELITE",
                onClick = {
                    if (hasWeeklyPlanAccess) onOpenPlanner()
                    else onLockedFeatureClick(PremiumFeature.WEEKLY_AI_PLAN)
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Personalized Idea Preview
        SectionHeader(
            title = strings.todaysIdeaSpark,
            actionLabel = "AI Studio",
            onActionClick = onOpenAiStudio
        )
        Spacer(modifier = Modifier.height(8.dp))
        CreatorLiftCard {
            Text(
                text = "3 Mistakes Beginners Make in $niche",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Hook: \"Stop doing this if you want faster growth on $platform!\"",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            FilledTonalButton(onClick = onOpenAiStudio) {
                Text("Generate More Ideas")
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Sample Trending & Growth Preview
        SectionHeader(
            title = strings.growthAndTrends,
            actionLabel = "Discover",
            onActionClick = onOpenDiscover
        )
        Spacer(modifier = Modifier.height(8.dp))
        CreatorLiftCard {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "Sample Preview (Demo Data)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "• Short 30-sec regional storytelling reels are seeing higher saves.\n• Plan at least 3 posts this week in Planner to build consistency.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BentoAccessTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    badgeText: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CreatorLiftCard(
        onClick = onClick,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = containerColor
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(20.dp)
                )
            }
            if (badgeText != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
