package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ConcernStatus
import com.example.model.Conversation
import com.example.model.PriorityLevel
import com.example.model.UserRole
import com.example.ui.components.ConversationCard
import com.example.ui.components.MainNavTab
import com.example.ui.components.MindBridgeBottomBar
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

private enum class StaffFilter(val label: String) {
    ALL("All"),
    UNREAD("Unread"),
    VOICE("Voice notes"),
    PRIORITY("Priority")
}

@Composable
fun TeacherDashboardScreen(
    staffName: String,
    conversations: List<Conversation>,
    unreadNotifications: Int,
    onConversationClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onSwitchRoleClick: () -> Unit
) {
    StaffDashboardTemplate(
        role = UserRole.TEACHER,
        staffName = staffName,
        headerTitle = "Teacher Inbox",
        headerDescription = "Only messages sent directly to your class appear here. Student names stay hidden by default.",
        bannerText = "Human-first support: Listen warmly, keep replies simple, and follow school guidance if a worry needs extra care.",
        accentBg = MintContainer,
        accentFg = OnMintContainer,
        headerIcon = Icons.Rounded.School,
        conversations = conversations,
        unreadNotifications = unreadNotifications,
        onConversationClick = onConversationClick,
        onNotificationsClick = onNotificationsClick,
        onSwitchRoleClick = onSwitchRoleClick
    )
}

@Composable
fun CounsellorDashboardScreen(
    staffName: String,
    conversations: List<Conversation>,
    unreadNotifications: Int,
    onConversationClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onSwitchRoleClick: () -> Unit
) {
    StaffDashboardTemplate(
        role = UserRole.COUNSELLOR,
        staffName = staffName,
        headerTitle = "Counsellor Space",
        headerDescription = "Assigned well-being check-ins and voice notes from students who asked to talk with you.",
        bannerText = "Students can speak at their own pace. Names remain hidden unless a student chooses to share theirs.",
        accentBg = CalmTealContainer,
        accentFg = OnCalmTealContainer,
        headerIcon = Icons.Rounded.Psychology,
        conversations = conversations,
        unreadNotifications = unreadNotifications,
        onConversationClick = onConversationClick,
        onNotificationsClick = onNotificationsClick,
        onSwitchRoleClick = onSwitchRoleClick
    )
}

@Composable
fun SafeguardingDashboardScreen(
    staffName: String,
    conversations: List<Conversation>,
    unreadNotifications: Int,
    onConversationClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onSwitchRoleClick: () -> Unit
) {
    StaffDashboardTemplate(
        role = UserRole.SAFEGUARDING_OFFICER,
        staffName = staffName,
        headerTitle = "Safeguarding Hub",
        headerDescription = "Assigned safety and bullying concerns. All decisions are reviewed by trained staff — no automated AI triage.",
        bannerText = "Protective access enabled: Safeguarding Officers see student names on assigned safety cases to provide timely care.",
        accentBg = SoftAmberContainer,
        accentFg = SoftAmber,
        headerIcon = Icons.Rounded.Security,
        conversations = conversations,
        unreadNotifications = unreadNotifications,
        onConversationClick = onConversationClick,
        onNotificationsClick = onNotificationsClick,
        onSwitchRoleClick = onSwitchRoleClick
    )
}

@Composable
private fun StaffDashboardTemplate(
    role: UserRole,
    staffName: String,
    headerTitle: String,
    headerDescription: String,
    bannerText: String,
    accentBg: Color,
    accentFg: Color,
    headerIcon: ImageVector,
    conversations: List<Conversation>,
    unreadNotifications: Int,
    onConversationClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onSwitchRoleClick: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf(StaffFilter.ALL) }

    val filteredConversations = remember(conversations, selectedFilter) {
        when (selectedFilter) {
            StaffFilter.ALL -> conversations
            StaffFilter.UNREAD -> conversations.filter { it.unreadForStaff }
            StaffFilter.VOICE -> conversations.filter { conv ->
                conv.messages.any { it.voiceDurationSeconds != null }
            }
            StaffFilter.PRIORITY -> conversations.filter {
                it.priority == PriorityLevel.PRIORITY || it.status == ConcernStatus.IN_PROGRESS
            }
        }
    }

    val unreadCount = conversations.count { it.unreadForStaff }
    val voiceCount = conversations.count { conv ->
        conv.messages.any { it.voiceDurationSeconds != null }
    }
    val openCount = conversations.count { it.status != ConcernStatus.RESOLVED }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MindBridgeTopBar(
                title = headerTitle,
                subtitle = "$staffName · Demo",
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
                        MainNavTab.MESSAGES -> filteredConversations.firstOrNull()?.let { onConversationClick(it.id) }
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Calm role header card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = accentBg.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, accentFg.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = headerIcon,
                                contentDescription = null,
                                tint = accentFg,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Welcome, $staffName",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = headerDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Summary metric cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StaffStatCard(
                        label = "Assigned",
                        value = openCount.toString(),
                        bg = SkyContainer,
                        fg = OnSkyContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StaffStatCard(
                        label = "Unread",
                        value = unreadCount.toString(),
                        bg = accentBg,
                        fg = accentFg,
                        modifier = Modifier.weight(1f)
                    )
                    StaffStatCard(
                        label = "Voice notes",
                        value = voiceCount.toString(),
                        bg = MintContainer,
                        fg = OnMintContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Privacy/practice reminder
            item {
                PrivacyInfoBanner(text = bannerText)
            }

            // Filter chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StaffFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SkyContainer,
                                selectedLabelColor = OnSkyContainer
                            ),
                            modifier = Modifier.testTag("staff_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Assigned Conversations",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${filteredConversations.size} shown",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (filteredConversations.isEmpty()) {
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
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = "All caught up",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "No assigned messages match this filter right now.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredConversations, key = { it.id }) { conversation ->
                    ConversationCard(
                        conversation = conversation,
                        viewerRole = role,
                        onClick = { onConversationClick(conversation.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun StaffStatCard(
    label: String,
    value: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = bg.copy(alpha = 0.72f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = fg
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.9f)
            )
        }
    }
}
