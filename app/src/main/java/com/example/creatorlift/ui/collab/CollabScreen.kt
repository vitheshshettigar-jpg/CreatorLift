package com.example.creatorlift.ui.collab

import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.creatorlift.domain.model.BrandCollaboration
import com.example.creatorlift.domain.model.BrandEmailTemplate
import com.example.creatorlift.domain.model.BrandEmailTemplates
import com.example.creatorlift.domain.model.CollabStatus
import com.example.creatorlift.domain.model.CreatorProfile
import com.example.creatorlift.domain.model.MediaKit
import com.example.creatorlift.ui.components.CreatorLiftCard
import com.example.creatorlift.ui.components.EmptyStateView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollabScreen(
    uiState: CollabUiState,
    profile: CreatorProfile?,
    collaborations: List<BrandCollaboration>,
    hasProTemplates: Boolean,
    onSelectTab: (CollabTab) -> Unit,
    onUpdateMediaKit: ((MediaKit) -> MediaKit) -> Unit,
    onSaveMediaKit: () -> Unit,
    onBrandNameChange: (String) -> Unit,
    onBrandEmailChange: (String) -> Unit,
    onSelectTemplate: (BrandEmailTemplate) -> Unit,
    onGenerateEmail: () -> Unit,
    onAddCollab: (brandName: String, email: String, notes: String, rate: String) -> Unit,
    onUpdateStatus: (BrandCollaboration, CollabStatus) -> Unit,
    onDeleteCollab: (BrandCollaboration) -> Unit,
    onUpgradeClick: () -> Unit,
    onClearFeedback: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Brand Collaboration Hub") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            if (uiState.selectedTab == CollabTab.DEALS) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add Brand")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    CollabTab.entries.forEachIndexed { index, tab ->
                        SegmentedButton(
                            selected = uiState.selectedTab == tab,
                            onClick = { onSelectTab(tab) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = CollabTab.entries.size),
                            label = { Text(tab.label) }
                        )
                    }
                }

                if (uiState.feedbackMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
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
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (uiState.selectedTab) {
                    CollabTab.MEDIA_KIT -> MediaKitTab(
                        profile = profile,
                        mediaKit = uiState.mediaKit,
                        onUpdateMediaKit = onUpdateMediaKit,
                        onSave = onSaveMediaKit
                    )
                    CollabTab.PITCH -> PitchEmailTab(
                        uiState = uiState,
                        hasProTemplates = hasProTemplates,
                        onBrandNameChange = onBrandNameChange,
                        onBrandEmailChange = onBrandEmailChange,
                        onSelectTemplate = onSelectTemplate,
                        onGenerateEmail = onGenerateEmail,
                        onUpgradeClick = onUpgradeClick
                    )
                    CollabTab.DEALS -> DealsTrackerTab(
                        collaborations = collaborations,
                        onAddClick = { showAddDialog = true },
                        onUpdateStatus = onUpdateStatus,
                        onDelete = onDeleteCollab
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddCollabDialog(
            defaultRate = uiState.mediaKit.reelRateInr,
            onDismiss = { showAddDialog = false },
            onSave = { name, email, notes, rate ->
                onAddCollab(name, email, notes, rate)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun MediaKitTab(
    profile: CreatorProfile?,
    mediaKit: MediaKit,
    onUpdateMediaKit: ((MediaKit) -> MediaKit) -> Unit,
    onSave: () -> Unit
) {
    CreatorLiftCard {
        Text(
            text = profile?.creatorName?.ifBlank { "Creator Media Kit" } ?: "Creator Media Kit",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${profile?.niche.orEmpty().ifBlank { "Creator" }} • ${profile?.platform.orEmpty().ifBlank { "Social Media" }} • ${profile?.followerRange.orEmpty()}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = mediaKit.creatorBio,
            onValueChange = { bio -> onUpdateMediaKit { it.copy(creatorBio = bio) } },
            label = { Text("Short Creator Bio / Pitch Summary") },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = mediaKit.contactEmail,
            onValueChange = { email -> onUpdateMediaKit { it.copy(contactEmail = email) } },
            label = { Text("Business Contact Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = mediaKit.reelRateInr,
                onValueChange = { rate -> onUpdateMediaKit { it.copy(reelRateInr = rate) } },
                label = { Text("Reel Rate") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = mediaKit.storyRateInr,
                onValueChange = { rate -> onUpdateMediaKit { it.copy(storyRateInr = rate) } },
                label = { Text("Story Rate") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = mediaKit.bundleRateInr,
            onValueChange = { rate -> onUpdateMediaKit { it.copy(bundleRateInr = rate) } },
            label = { Text("Combo Package Rate") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
            Text("Save Media Kit")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PitchEmailTab(
    uiState: CollabUiState,
    hasProTemplates: Boolean,
    onBrandNameChange: (String) -> Unit,
    onBrandEmailChange: (String) -> Unit,
    onSelectTemplate: (BrandEmailTemplate) -> Unit,
    onGenerateEmail: () -> Unit,
    onUpgradeClick: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    OutlinedTextField(
        value = uiState.targetBrandName,
        onValueChange = onBrandNameChange,
        label = { Text("Brand Name") },
        placeholder = { Text("e.g., Boat, Mamaearth, Local Cafe...") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(10.dp))
    OutlinedTextField(
        value = uiState.targetBrandEmail,
        onValueChange = onBrandEmailChange,
        label = { Text("Brand Email (optional)") },
        placeholder = { Text("collab@brand.com") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(14.dp))
    Text("Email Templates", style = MaterialTheme.typography.titleSmall)
    Spacer(modifier = Modifier.height(8.dp))

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BrandEmailTemplates.all.forEach { template ->
            val locked = template.isProOnly && !hasProTemplates
            FilterChip(
                selected = uiState.selectedTemplate.id == template.id,
                onClick = {
                    if (locked) onUpgradeClick() else onSelectTemplate(template)
                },
                label = { Text(template.name) },
                leadingIcon = if (locked) {
                    { Icon(Icons.Rounded.Lock, contentDescription = "Pro", modifier = Modifier.size(16.dp)) }
                } else null
            )
        }
    }

    Spacer(modifier = Modifier.height(14.dp))
    Button(onClick = onGenerateEmail, modifier = Modifier.fillMaxWidth()) {
        Text("Generate Brand Pitch Email")
    }

    if (uiState.generatedBody.isNotBlank()) {
        Spacer(modifier = Modifier.height(16.dp))
        CreatorLiftCard {
            Text(
                text = "Subject: ${uiState.generatedSubject}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.generatedBody,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        val full = "Subject: ${uiState.generatedSubject}\n\n${uiState.generatedBody}"
                        clipboard.setText(AnnotatedString(full))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy")
                }
                Button(
                    onClick = {
                        val recipient = uiState.targetBrandEmail.trim()
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = "mailto:$recipient".toUri()
                            putExtra(Intent.EXTRA_SUBJECT, uiState.generatedSubject)
                            putExtra(Intent.EXTRA_TEXT, uiState.generatedBody)
                        }
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Email App")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DealsTrackerTab(
    collaborations: List<BrandCollaboration>,
    onAddClick: () -> Unit,
    onUpdateStatus: (BrandCollaboration, CollabStatus) -> Unit,
    onDelete: (BrandCollaboration) -> Unit
) {
    if (collaborations.isEmpty()) {
        EmptyStateView(
            title = "No brand collaborations tracked yet",
            description = "Tap + to save brand contacts, proposed rates, and track deal progress.",
            icon = Icons.Rounded.Handshake,
            actionLabel = "Add Brand",
            onActionClick = onAddClick
        )
    } else {
        collaborations.forEach { collab ->
            CreatorLiftCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = collab.brandName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (collab.brandEmail.isNotBlank()) {
                            Text(
                                text = collab.brandEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = { onDelete(collab) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete")
                    }
                }
                if (collab.campaignNotes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = collab.campaignNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Proposed Rate: ${collab.proposedRateInr}",
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CollabStatus.entries.forEach { status ->
                        FilterChip(
                            selected = collab.status == status,
                            onClick = { onUpdateStatus(collab, status) },
                            label = { Text(status.label) }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        Spacer(modifier = Modifier.height(72.dp))
    }
}

@Composable
private fun AddCollabDialog(
    defaultRate: String,
    onDismiss: () -> Unit,
    onSave: (brandName: String, email: String, notes: String, rate: String) -> Unit
) {
    var brandName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf(defaultRate) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Brand Collaboration") },
        text = {
            Column {
                OutlinedTextField(
                    value = brandName,
                    onValueChange = { brandName = it },
                    label = { Text("Brand name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Contact email (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = rate,
                    onValueChange = { rate = it },
                    label = { Text("Proposed rate") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Campaign notes (optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(brandName, email, notes, rate) },
                enabled = brandName.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
