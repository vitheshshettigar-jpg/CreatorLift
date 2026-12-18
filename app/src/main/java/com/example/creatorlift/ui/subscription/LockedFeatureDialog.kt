package com.example.creatorlift.ui.subscription

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.example.creatorlift.domain.model.PremiumFeature

/**
 * Shown whenever a user tries to access a feature locked behind Creator Pro or Creator Elite.
 */
@Composable
fun LockedFeatureDialog(
    feature: PremiumFeature,
    onUpgradeClick: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(text = "${feature.title} Locked")
        },
        text = {
            Text(
                text = "${feature.description}\n\nRequires: ${feature.requiredTier.displayName} (available in Demo Subscription Mode)."
            )
        },
        confirmButton = {
            Button(onClick = onUpgradeClick) {
                Text("View Plans")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Not Now")
            }
        }
    )
}
