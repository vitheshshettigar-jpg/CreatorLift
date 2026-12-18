package com.example.creatorlift.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.creatorlift.ui.components.CreatorLiftCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalDocumentScreen(
    title: String,
    sections: List<Pair<String, String>>,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            sections.forEach { (heading, body) ->
                CreatorLiftCard {
                    Text(
                        text = heading,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

object CreatorLiftLegalContent {
    val privacyPolicy = listOf(
        "1. Information We Collect" to
            "CreatorLift collects your account email, creator profile preferences (niche, platform, language, audience, follower range, and goals), saved AI ideas, content plans, and brand collaboration records to personalize your experience.",
        "2. How Your Data Is Stored" to
            "Your data is stored locally on your device for offline access and synced securely to your authenticated Firebase account (protected by owner-only Firestore security rules).",
        "3. AI & Analytics Transparency" to
            "Sample analytics and Demo AI responses are clearly labeled in the app. CreatorLift never sells your personal data or shares private creator metrics with third parties.",
        "4. Account Deletion" to
            "You can permanently delete your CreatorLift account and associated records anytime from Settings > Delete Account Permanently."
    )

    val termsAndConditions = listOf(
        "1. Acceptance of Terms" to
            "By using CreatorLift, you agree to use the app responsibly for content planning, idea generation, and creator workflow management.",
        "2. Subscription & Demo Mode" to
            "CreatorLift currently operates with Demo Subscription Mode for testing Free, Creator Pro, and Creator Elite features. No real payments are processed in this version, and you can downgrade to the Free Plan anytime.",
        "3. Content Ownership" to
            "You retain full ownership of all content plans, captions, media kits, and brand pitch emails you create or save inside CreatorLift.",
        "4. Reminders & Notifications" to
            "Local content reminders are scheduled on your device via WorkManager. CreatorLift does not auto-publish to your social media accounts."
    )
}
