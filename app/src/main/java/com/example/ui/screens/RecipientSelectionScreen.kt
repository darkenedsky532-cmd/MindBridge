package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.Recipient
import com.example.model.UserRole
import com.example.ui.components.AvatarCircle
import com.example.ui.components.MindBridgeTopBar
import com.example.ui.components.PrivacyInfoBanner
import com.example.ui.theme.CalmTealContainer
import com.example.ui.theme.MintContainer
import com.example.ui.theme.OnCalmTealContainer
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.OnSkyContainer
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoftAmber
import com.example.ui.theme.SoftAmberContainer
import com.example.viewmodel.ConcernDraft

@Composable
fun RecipientSelectionScreen(
    recipients: List<Recipient>,
    draft: ConcernDraft,
    onSelectRecipient: (String) -> Unit,
    onSendConcern: () -> Unit,
    onBackClick: () -> Unit
) {
    val selectedRecipient = recipients.firstOrNull { it.id == draft.selectedRecipientId }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MindBridgeTopBar(
                title = "Choose a Trusted Adult",
                subtitle = "Step 2 of 2 · Private delivery",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .widthIn(max = 580.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Who should receive this message?",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Only the person you choose can read or listen to your message.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            recipients.forEach { recipient ->
                val isSelected = recipient.id == draft.selectedRecipientId
                RecipientCard(
                    recipient = recipient,
                    isSelected = isSelected,
                    onClick = { onSelectRecipient(recipient.id) }
                )
            }

            PrivacyInfoBanner(
                text = if (selectedRecipient?.identityAlwaysVisibleForSafety == true) {
                    "If you pick the Safeguarding Officer, they may see your name only so they can help keep you safe."
                } else if (draft.hideIdentity) {
                    "Your real name stays hidden. ${selectedRecipient?.name ?: "This adult"} will only see \"Quiet Student #104\"."
                } else {
                    "You chose to share your name with ${selectedRecipient?.name ?: "this adult"}."
                }
            )

            // Quick summary strip
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "Sending: ${draft.title.ifBlank { draft.category.label }}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = buildString {
                                append(draft.category.label)
                                if (draft.voiceNote != null) append(" · Includes voice note")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Button(
                onClick = onSendConcern,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("recipient_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Send Safely to ${selectedRecipient?.name ?: "Staff"}",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun RecipientCard(
    recipient: Recipient,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val (bg, fg) = when (recipient.role) {
        UserRole.TEACHER -> MintContainer to OnMintContainer
        UserRole.COUNSELLOR -> CalmTealContainer to OnCalmTealContainer
        UserRole.SAFEGUARDING_OFFICER -> SoftAmberContainer to SoftAmber
        UserRole.STUDENT -> SkyContainer to OnSkyContainer
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("recipient_card_${recipient.id}"),
        shape = RoundedCornerShape(22.dp),
        color = if (isSelected) SkyContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AvatarCircle(
                initials = recipient.initials,
                containerColor = bg,
                contentColor = fg,
                sizeDp = 50
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = recipient.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = recipient.roleTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = recipient.friendlyNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (isSelected) "Selected" else "Not selected",
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}
