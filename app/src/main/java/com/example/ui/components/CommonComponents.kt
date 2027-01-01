package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ConcernStatus
import com.example.model.Conversation
import com.example.model.MessageDeliveryStatus
import com.example.model.PriorityLevel
import com.example.model.UserRole
import com.example.model.formatDuration
import com.example.ui.theme.CalmTealContainer
import com.example.ui.theme.MintContainer
import com.example.ui.theme.OnCalmTealContainer
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.OnSkyContainer
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoftAmber
import com.example.ui.theme.SoftAmberContainer
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftLavenderContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindBridgeTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    subtitle: String? = null,
    unreadNotifications: Int = 0,
    onNotificationsClick: (() -> Unit)? = null,
    onSwitchRoleClick: (() -> Unit)? = null
) {
    CenterAlignedTopAppBar(
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back)
                    )
                }
            }
        },
        actions = {
            if (onSwitchRoleClick != null) {
                IconButton(
                    onClick = onSwitchRoleClick,
                    modifier = Modifier.testTag("switch_role_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = stringResource(R.string.cd_switch_role),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (onNotificationsClick != null) {
                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier.testTag("notifications_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotifications > 0) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                ) {
                                    Text(unreadNotifications.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = stringResource(R.string.cd_notifications)
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

@Composable
fun MindBridgeBrandMark(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 36.dp else 48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = stringResource(R.string.cd_mindbridge_logo),
                tint = Color.White,
                modifier = Modifier.size(if (compact) 20.dp else 26.dp)
            )
        }
        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!compact) {
                Text(
                    text = "Safe student support",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun AvatarCircle(
    initials: String,
    containerColor: Color = SkyContainer,
    contentColor: Color = OnSkyContainer,
    sizeDp: Int = 48
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = contentColor
        )
    }
}

@Composable
fun StatusPill(
    status: ConcernStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        ConcernStatus.SENT -> SkyContainer to OnSkyContainer
        ConcernStatus.SEEN -> CalmTealContainer to OnCalmTealContainer
        ConcernStatus.IN_PROGRESS -> SoftAmberContainer to SoftAmber
        ConcernStatus.REPLIED -> MintContainer to OnMintContainer
        ConcernStatus.RESOLVED -> SoftLavenderContainer to SoftLavender
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PriorityPill(priority: PriorityLevel) {
    val (bg, fg) = when (priority) {
        PriorityLevel.GENTLE -> MintContainer to OnMintContainer
        PriorityLevel.CHECK_IN -> SkyContainer to OnSkyContainer
        PriorityLevel.PRIORITY -> SoftAmberContainer to SoftAmber
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = priority.label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun IdentityBadge(
    isHidden: Boolean,
    viewerRole: UserRole
) {
    val text = when {
        viewerRole == UserRole.SAFEGUARDING_OFFICER && isHidden -> "Protected safety view"
        isHidden -> "Name hidden"
        else -> "Name shared"
    }
    val icon = if (isHidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Badge
    val bg = if (isHidden) MintContainer else SkyContainer
    val fg = if (isHidden) OnMintContainer else OnSkyContainer

    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = fg
            )
        }
    }
}

@Composable
fun DeliveryIndicator(status: MessageDeliveryStatus, tint: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = if (status == MessageDeliveryStatus.SENT) Icons.Rounded.Check else Icons.Rounded.DoneAll,
            contentDescription = status.label,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = tint
        )
    }
}

@Composable
fun ConversationCard(
    conversation: Conversation,
    viewerRole: UserRole,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUnread = if (viewerRole == UserRole.STUDENT) {
        conversation.unreadForStudent
    } else {
        conversation.unreadForStaff
    }

    val titleText = if (viewerRole == UserRole.STUDENT) {
        conversation.recipientName
    } else {
        conversation.displayStudentNameFor(viewerRole)
    }

    val subtitleText = if (viewerRole == UserRole.STUDENT) {
        conversation.recipientRoleTitle
    } else {
        conversation.category.label
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("conversation_card_${conversation.id}"),
        shape = RoundedCornerShape(22.dp),
        color = if (isUnread) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isUnread) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    val initials = titleText.split(" ")
                        .take(2)
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .joinToString("")
                        .ifEmpty { "MB" }

                    AvatarCircle(
                        initials = initials,
                        containerColor = if (viewerRole == UserRole.STUDENT) SkyContainer else MintContainer,
                        contentColor = if (viewerRole == UserRole.STUDENT) OnSkyContainer else OnMintContainer,
                        sizeDp = 44
                    )
                    Column {
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = conversation.lastUpdated,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    StatusPill(status = conversation.status)
                }
            }

            Text(
                text = conversation.summaryTitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = conversation.lastMessagePreview,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IdentityBadge(
                    isHidden = conversation.hideIdentityFromRecipient,
                    viewerRole = viewerRole
                )
                if (isUnread) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = "New update",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Text(
                        text = conversation.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun VoiceBubblePlayer(
    durationSeconds: Int,
    isPlaying: Boolean,
    progress: Float,
    tintColor: Color,
    trackColor: Color,
    onTogglePlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        label = "voice_progress"
    )
    val buttonBg by animateColorAsState(
        targetValue = if (isPlaying) tintColor else tintColor.copy(alpha = 0.16f),
        label = "voice_button_bg"
    )
    val iconTint = if (isPlaying) Color.White else tintColor

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconButton(
            onClick = onTogglePlay,
            modifier = Modifier
                .clip(CircleShape)
                .background(buttonBg)
                .testTag("voice_play_toggle")
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = stringResource(
                    if (isPlaying) R.string.cd_pause_voice else R.string.cd_play_voice
                ),
                tint = iconTint
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = tintColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Voice note · ${formatDuration(durationSeconds)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = tintColor
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(trackColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceAtLeast(0.08f))
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(tintColor)
                )
            }
        }
    }
}

@Composable
fun PrivacyInfoBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MintContainer.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = OnMintContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = OnMintContainer
            )
        }
    }
}

enum class MainNavTab(val label: String) {
    HOME("Home"),
    MESSAGES("Messages"),
    ALERTS("Alerts")
}

@Composable
fun MindBridgeBottomBar(
    selectedTab: MainNavTab,
    unreadNotifications: Int,
    onSelectTab: (MainNavTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == MainNavTab.HOME,
            onClick = { onSelectTab(MainNavTab.HOME) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MainNavTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                    contentDescription = "Home"
                )
            },
            label = { Text(MainNavTab.HOME.label, style = MaterialTheme.typography.labelSmall) },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = SkyContainer,
                selectedIconColor = OnSkyContainer,
                selectedTextColor = OnSkyContainer
            ),
            modifier = Modifier.testTag("nav_tab_home")
        )
        NavigationBarItem(
            selected = selectedTab == MainNavTab.MESSAGES,
            onClick = { onSelectTab(MainNavTab.MESSAGES) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MainNavTab.MESSAGES) Icons.Rounded.Forum else Icons.Outlined.Forum,
                    contentDescription = "Messages"
                )
            },
            label = { Text(MainNavTab.MESSAGES.label, style = MaterialTheme.typography.labelSmall) },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = MintContainer,
                selectedIconColor = OnMintContainer,
                selectedTextColor = OnMintContainer
            ),
            modifier = Modifier.testTag("nav_tab_messages")
        )
        NavigationBarItem(
            selected = selectedTab == MainNavTab.ALERTS,
            onClick = { onSelectTab(MainNavTab.ALERTS) },
            icon = {
                BadgedBox(
                    badge = {
                        if (unreadNotifications > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = Color.White
                            ) {
                                Text(unreadNotifications.toString())
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (selectedTab == MainNavTab.ALERTS) Icons.Rounded.Notifications else Icons.Outlined.Notifications,
                        contentDescription = "Alerts"
                    )
                }
            },
            label = { Text(MainNavTab.ALERTS.label, style = MaterialTheme.typography.labelSmall) },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = SkyContainer,
                selectedIconColor = OnSkyContainer,
                selectedTextColor = OnSkyContainer
            ),
            modifier = Modifier.testTag("nav_tab_alerts")
        )
    }
}

@Composable
fun DemoBannerPill(
    text: String = stringResource(R.string.demo_mode_notice),
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
