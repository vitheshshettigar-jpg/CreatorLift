package com.example.creatorlift.ui.aistudio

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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.creatorlift.domain.model.AppLanguage
import com.example.creatorlift.domain.model.CaptionBundle
import com.example.creatorlift.domain.model.ContentIdea
import com.example.creatorlift.domain.model.DailyUsage
import com.example.creatorlift.domain.model.PlanConfig
import com.example.creatorlift.domain.model.SavedAiItem
import com.example.creatorlift.ui.components.CreatorLiftCard
import com.example.creatorlift.ui.components.EmptyStateView

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiStudioScreen(
    uiState: AiStudioUiState,
    savedItems: List<SavedAiItem>,
    usage: DailyUsage,
    planConfig: PlanConfig?,
    onSelectTab: (AiStudioTab) -> Unit,
    onTopicChange: (String) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onGenerateIdeas: () -> Unit,
    onGenerateCaptions: () -> Unit,
    onSaveIdea: (ContentIdea) -> Unit,
    onSaveCaptionBundle: (CaptionBundle) -> Unit,
    onDeleteSavedItem: (String) -> Unit,
    onOpenSubscription: () -> Unit,
    onDismissLimitPrompt: () -> Unit,
    onClearFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            AiStudioTab.entries.forEachIndexed { index, tab ->
                SegmentedButton(
                    selected = uiState.selectedTab == tab,
                    onClick = { onSelectTab(tab) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = AiStudioTab.entries.size),
                    label = {
                        val label = if (tab == AiStudioTab.SAVED && savedItems.isNotEmpty()) {
                            "${tab.label} (${savedItems.size})"
                        } else tab.label
                        Text(label)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quota + Mode Banner
        if (planConfig != null && uiState.selectedTab != AiStudioTab.SAVED) {
            val quotaText = if (uiState.selectedTab == AiStudioTab.IDEAS) {
                "Ideas today: ${usage.ideasUsedToday} / ${planConfig.dailyIdeaLimit}"
            } else {
                "Captions today: ${usage.captionsUsedToday} / ${planConfig.dailyCaptionLimit}"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "Demo AI Mode (Local)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = quotaText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (uiState.feedbackMessage != null) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.feedbackMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onClearFeedback) { Text("OK") }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (uiState.selectedTab != AiStudioTab.SAVED) {
            OutlinedTextField(
                value = uiState.topicInput,
                onValueChange = onTopicChange,
                label = {
                    Text(
                        if (uiState.selectedTab == AiStudioTab.IDEAS) "Topic or trend (optional)"
                        else "Video / Post topic"
                    )
                },
                placeholder = { Text("e.g., Budget phone camera tips, Study routine...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = uiState.selectedLanguage == lang,
                        onClick = { onLanguageChange(lang) },
                        label = { Text("${lang.displayName} (${lang.nativeLabel})") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = {
                    if (uiState.selectedTab == AiStudioTab.IDEAS) onGenerateIdeas()
                    else onGenerateCaptions()
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (uiState.selectedTab == AiStudioTab.IDEAS) "Generate Content Ideas"
                        else "Generate Captions & Hooks"
                    )
                }
            }

            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
        }

        when (uiState.selectedTab) {
            AiStudioTab.IDEAS -> {
                if (uiState.ideas.isEmpty()) {
                    CreatorLiftCard {
                        Text(
                            text = "Tap 'Generate Content Ideas' to get tailored hooks, formats, and CTAs for your niche.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    uiState.ideas.forEach { idea ->
                        IdeaResultCard(
                            idea = idea,
                            onCopy = {
                                val text = "${idea.title}\n\nHook: ${idea.hook}\n${idea.description}\nFormat: ${idea.suggestedFormat}\nCTA: ${idea.callToAction}"
                                clipboardManager.setText(AnnotatedString(text))
                            },
                            onSave = { onSaveIdea(idea) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            AiStudioTab.CAPTIONS -> {
                val bundle = uiState.captionBundle
                if (bundle == null) {
                    CreatorLiftCard {
                        Text(
                            text = "Enter a topic and tap 'Generate Captions & Hooks' for Instagram captions, YouTube descriptions, Reels hooks, and hashtags.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    CaptionBundleCards(
                        bundle = bundle,
                        onCopyText = { text -> clipboardManager.setText(AnnotatedString(text)) },
                        onSaveAll = { onSaveCaptionBundle(bundle) }
                    )
                }
            }

            AiStudioTab.SAVED -> {
                if (savedItems.isEmpty()) {
                    EmptyStateView(
                        title = "No saved AI content yet",
                        description = "Save generated ideas or captions to access them offline anytime."
                    )
                } else {
                    savedItems.forEach { item ->
                        CreatorLiftCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Row {
                                    IconButton(onClick = { clipboardManager.setText(AnnotatedString(item.content)) }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy")
                                    }
                                    IconButton(onClick = { onDeleteSavedItem(item.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete")
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = item.content,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }

    if (uiState.limitReachedMessage != null) {
        AlertDialog(
            onDismissRequest = onDismissLimitPrompt,
            icon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Daily AI Limit Reached") },
            text = { Text(uiState.limitReachedMessage) },
            confirmButton = {
                Button(onClick = {
                    onDismissLimitPrompt()
                    onOpenSubscription()
                }) {
                    Text("Upgrade Plan")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissLimitPrompt) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun IdeaResultCard(
    idea: ContentIdea,
    onCopy: () -> Unit,
    onSave: () -> Unit
) {
    CreatorLiftCard {
        Text(
            text = idea.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Hook: ${idea.hook}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = idea.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Format: ${idea.suggestedFormat}",
            style = MaterialTheme.typography.labelMedium
        )
        Text(
            text = "CTA: ${idea.callToAction}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.tertiary
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onCopy, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy")
            }
            Button(onClick = onSave, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save")
            }
        }
    }
}

@Composable
private fun CaptionBundleCards(
    bundle: CaptionBundle,
    onCopyText: (String) -> Unit,
    onSaveAll: () -> Unit
) {
    CreatorLiftCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Instagram Caption", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            IconButton(onClick = { onCopyText(bundle.instagramCaption) }) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Instagram Caption")
            }
        }
        Text(bundle.instagramCaption, style = MaterialTheme.typography.bodySmall)
    }
    Spacer(modifier = Modifier.height(12.dp))

    CreatorLiftCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("YouTube Description", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            IconButton(onClick = { onCopyText(bundle.youtubeDescription) }) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy YouTube Description")
            }
        }
        Text(bundle.youtubeDescription, style = MaterialTheme.typography.bodySmall)
    }
    Spacer(modifier = Modifier.height(12.dp))

    CreatorLiftCard {
        val hooksAndTags = buildString {
            appendLine("Reels Hooks:")
            bundle.reelsHooks.forEach { appendLine("• $it") }
            appendLine("\nHashtags:")
            appendLine(bundle.hashtags.joinToString(" "))
            append("\nCTA: ${bundle.callToAction}")
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Hooks, Hashtags & CTA", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            IconButton(onClick = { onCopyText(hooksAndTags) }) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Hooks & Hashtags")
            }
        }
        Text(hooksAndTags, style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onSaveAll, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save Full Caption Pack")
        }
    }
}
