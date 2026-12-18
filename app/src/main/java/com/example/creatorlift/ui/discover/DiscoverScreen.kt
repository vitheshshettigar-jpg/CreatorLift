package com.example.creatorlift.ui.discover

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.creatorlift.domain.model.CreatorOnboardingOptions
import com.example.creatorlift.domain.model.TrendingTopic
import com.example.creatorlift.ui.components.CreatorLiftCard
import com.example.creatorlift.ui.components.EmptyStateView
import com.example.creatorlift.ui.components.ErrorStateView
import com.example.creatorlift.ui.components.LoadingView

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiscoverScreen(
    uiState: DiscoverUiState,
    userNiche: String,
    hasProAccess: Boolean,
    onSelectNiche: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleRisingOnly: () -> Unit,
    onUseInAiStudio: () -> Unit,
    onUpgradeClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current

    when {
        uiState.isLoading -> LoadingView(message = "Loading trends...", modifier = modifier)
        uiState.errorMessage != null -> ErrorStateView(
            message = uiState.errorMessage,
            onRetry = onRetry,
            modifier = modifier
        )
        else -> {
            val nicheChips = buildList {
                add("All")
                if (userNiche.isNotBlank()) add(userNiche)
                CreatorOnboardingOptions.niches.take(5).forEach {
                    if (!contains(it)) add(it)
                }
            }

            val visibleTopics = uiState.topics.filter { topic ->
                val matchesSearch = uiState.searchQuery.isBlank() ||
                    topic.title.contains(uiState.searchQuery, ignoreCase = true) ||
                    topic.description.contains(uiState.searchQuery, ignoreCase = true) ||
                    topic.hashtags.any { it.contains(uiState.searchQuery, ignoreCase = true) }
                val matchesRising = !uiState.risingOnly || topic.isRising
                matchesSearch && matchesRising
            }

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Clear distinction between real API data and sample/demo data
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (uiState.isLiveApiData) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = if (uiState.isLiveApiData) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.sourceLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (uiState.isLiveApiData) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search topics or #hashtags...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.risingOnly,
                        onClick = onToggleRisingOnly,
                        label = { Text("Rising") },
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    )
                    nicheChips.forEach { niche ->
                        FilterChip(
                            selected = uiState.selectedNiche == niche,
                            onClick = { onSelectNiche(niche) },
                            label = { Text(niche) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (visibleTopics.isEmpty()) {
                    EmptyStateView(
                        title = "No matching topics",
                        description = "Try clearing your search or selecting 'All' niches."
                    )
                } else {
                    visibleTopics.forEach { topic ->
                        val isLocked = topic.isProOnly && !hasProAccess
                        if (isLocked) {
                            LockedTrendCard(
                                topic = topic,
                                onUpgradeClick = onUpgradeClick
                            )
                        } else {
                            TrendTopicCard(
                                topic = topic,
                                onCopyHashtags = {
                                    clipboardManager.setText(AnnotatedString(topic.hashtags.joinToString(" ")))
                                },
                                onUseInAiStudio = onUseInAiStudio
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TrendTopicCard(
    topic: TrendingTopic,
    onCopyHashtags: () -> Unit,
    onUseInAiStudio: () -> Unit
) {
    CreatorLiftCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = topic.niche,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (topic.isRising) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Rising",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = topic.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = topic.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Format: ${topic.suggestedFormat}",
            style = MaterialTheme.typography.labelMedium
        )

        if (topic.hashtags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                topic.hashtags.forEach { tag ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onCopyHashtags, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy Tags")
            }
            Button(onClick = onUseInAiStudio, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("AI Studio")
            }
        }
    }
}

@Composable
private fun LockedTrendCard(
    topic: TrendingTopic,
    onUpgradeClick: () -> Unit
) {
    CreatorLiftCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${topic.niche} • Creator Pro",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "Locked",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = topic.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Unlock full niche trend insights, formats, and hashtags with Creator Pro.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(onClick = onUpgradeClick, modifier = Modifier.fillMaxWidth()) {
            Text("Unlock with Creator Pro (Demo)")
        }
    }
}
