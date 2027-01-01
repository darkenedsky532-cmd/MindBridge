package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.SentimentNeutral
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.SentimentVeryDissatisfied
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.Conversation
import com.example.model.FeelingCheckIn
import com.example.model.UserRole
import com.example.ui.components.ConversationCard
import com.example.ui.components.MainNavTab
import com.example.ui.components.MindBridgeBottomBar
import com.example.ui.components.MindBridgeTopBar
import com.example.ui.theme.MintContainer
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.OnSkyContainer
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoftAmber
import com.example.ui.theme.SoftAmberContainer

@Composable
fun StudentHomeScreen(
    studentName: String,
    selectedFeeling: FeelingCheckIn?,
    conversations: List<Conversation>,
    unreadNotifications: Int,
    onSelectFeeling: (FeelingCheckIn) -> Unit,
    onNewConcernClick: () -> Unit,
    onQuickVoiceNoteClick: () -> Unit,
    onConversationClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onSwitchRoleClick: () -> Unit
) {
    val firstName = studentName.substringBefore(" ")
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_safe_space_banner_1798801676010)
    } else {
        null
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MindBridgeTopBar(
                title = "MindBridge",
                subtitle = "Student Space · Demo",
                unreadNotifications = unreadNotifications,
                onNotificationsClick = onNotificationsClick,
                onSwitchRoleClick = onSwitchRoleClick
            )
        },
        bottomBar = {
            MindBridgeBottomBar(
                selectedTab = MainNavTab.HOME,
                unreadNotifications = unreadNotifications,
                onSelectTab = { tab ->
                    when (tab) {
                        MainNavTab.HOME -> Unit
                        MainNavTab.MESSAGES -> conversations.firstOrNull()?.let { onConversationClick(it.id) }
                            ?: onNewConcernClick()
                        MainNavTab.ALERTS -> onNotificationsClick()
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Hi $firstName",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "This is your quiet, safe space. Share anytime you are ready.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Friendly safe-space banner card with generated artwork
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SkyContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = R.drawable.img_safe_space_banner_1798801676010,
                            contentDescription = stringResource(R.string.cd_safe_space_banner),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 7.5f)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.62f)
                                .align(Alignment.CenterStart)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "You do not have to talk face-to-face",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = OnSkyContainer
                            )
                            Text(
                                text = "Your name stays hidden from teachers and counsellors unless you choose to share it.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSkyContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Primary actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onNewConcernClick,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("student_share_concern_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddComment,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = "Share a Concern or Worry",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    OutlinedButton(
                        onClick = onQuickVoiceNoteClick,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MintContainer.copy(alpha = 0.45f),
                            contentColor = OnMintContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("student_quick_voice_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Record a Voice Note Instead",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }

            // Gentle daily feeling check-in
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "How are you feeling right now?",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FeelingCheckIn.entries.forEach { feeling ->
                                FeelingChip(
                                    feeling = feeling,
                                    isSelected = selectedFeeling == feeling,
                                    onClick = { onSelectFeeling(feeling) }
                                )
                            }
                        }
                        AnimatedVisibility(visible = selectedFeeling != null) {
                            selectedFeeling?.let { feeling ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MintContainer.copy(alpha = 0.65f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Cloud,
                                            contentDescription = null,
                                            tint = OnMintContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = feeling.gentleReply,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnMintContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Conversation History header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Your Conversations",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${conversations.size} total",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (conversations.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forum,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No messages yet",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Whenever something is on your mind, tap Share a Concern above.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(conversations, key = { it.id }) { conversation ->
                    ConversationCard(
                        conversation = conversation,
                        viewerRole = UserRole.STUDENT,
                        onClick = { onConversationClick(conversation.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun FeelingChip(
    feeling: FeelingCheckIn,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val icon: ImageVector = when (feeling) {
        FeelingCheckIn.HAPPY -> Icons.Rounded.SentimentVerySatisfied
        FeelingCheckIn.CALM -> Icons.Rounded.SentimentSatisfied
        FeelingCheckIn.WORRIED -> Icons.Rounded.SentimentNeutral
        FeelingCheckIn.SAD -> Icons.Rounded.SentimentDissatisfied
        FeelingCheckIn.UPSET -> Icons.Rounded.SentimentVeryDissatisfied
    }
    val selectedBg = when (feeling) {
        FeelingCheckIn.HAPPY, FeelingCheckIn.CALM -> MintContainer
        FeelingCheckIn.WORRIED -> SoftAmberContainer
        FeelingCheckIn.SAD, FeelingCheckIn.UPSET -> SkyContainer
    }
    val selectedFg = when (feeling) {
        FeelingCheckIn.HAPPY, FeelingCheckIn.CALM -> OnMintContainer
        FeelingCheckIn.WORRIED -> SoftAmber
        FeelingCheckIn.SAD, FeelingCheckIn.UPSET -> OnSkyContainer
    }

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("feeling_chip_${feeling.name.lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) selectedBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) selectedFg.copy(alpha = 0.5f) else Color.Transparent
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White else Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = feeling.label,
                    tint = if (isSelected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = feeling.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isSelected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
