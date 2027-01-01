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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.VoiceNoteManager
import com.example.model.ChatMessage
import com.example.model.ConcernStatus
import com.example.model.Conversation
import com.example.model.UserRole
import com.example.ui.components.DeliveryIndicator
import com.example.ui.components.IdentityBadge
import com.example.ui.components.MindBridgeTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.VoiceBubblePlayer
import com.example.ui.theme.MintContainer
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.OnSkyContainer
import com.example.ui.theme.SkyContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PrivateMessagingScreen(
    conversation: Conversation?,
    viewerRole: UserRole,
    onSendMessage: (String) -> Unit,
    onOpenVoiceRecorder: () -> Unit,
    onUpdateStatus: (ConcernStatus) -> Unit,
    onConversationOpened: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    var messageDraft by remember { mutableStateOf("") }

    val voiceManager = remember(context) { VoiceNoteManager(context) }
    var playingMessageId by remember { mutableStateOf<String?>(null) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        onDispose {
            voiceManager.releaseAll()
        }
    }

    LaunchedEffect(conversation?.id) {
        if (conversation != null) {
            onConversationOpened()
        }
    }

    LaunchedEffect(conversation?.messages?.size) {
        val count = conversation?.messages?.size ?: 0
        if (count > 0) {
            listState.animateScrollToItem(count - 1)
        }
    }

    LaunchedEffect(playingMessageId) {
        while (playingMessageId != null) {
            val duration = voiceManager.getPlaybackDurationMs().coerceAtLeast(1)
            val position = voiceManager.getCurrentPlaybackPositionMs()
            playbackProgress = (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
            delay(120L)
        }
        playbackProgress = 0f
    }

    if (conversation == null) {
        Scaffold(
            topBar = { MindBridgeTopBar(title = "Conversation", onBackClick = onBackClick) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "We could not find this conversation.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        return
    }

    val partnerTitle = if (viewerRole == UserRole.STUDENT) {
        conversation.recipientName
    } else {
        conversation.displayStudentNameFor(viewerRole)
    }
    val partnerSubtitle = if (viewerRole == UserRole.STUDENT) {
        conversation.recipientRoleTitle
    } else {
        "${conversation.category.label} · ${conversation.priority.label}"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            MindBridgeTopBar(
                title = partnerTitle,
                subtitle = partnerSubtitle,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onOpenVoiceRecorder,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MintContainer)
                            .testTag("chat_voice_note_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = stringResource(R.string.cd_attach_voice),
                            tint = OnMintContainer
                        )
                    }

                    OutlinedTextField(
                        value = messageDraft,
                        onValueChange = { messageDraft = it },
                        placeholder = {
                            Text(
                                text = if (viewerRole == UserRole.STUDENT) "Write a message..."
                                else "Write a kind, supportive reply..."
                            )
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(22.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input")
                    )

                    IconButton(
                        onClick = {
                            if (messageDraft.isNotBlank()) {
                                onSendMessage(messageDraft)
                                messageDraft = ""
                            }
                        },
                        enabled = messageDraft.isNotBlank(),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (messageDraft.isNotBlank()) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .testTag("chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = stringResource(R.string.cd_send_message),
                            tint = if (messageDraft.isNotBlank()) Color.White
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Context header strip with privacy badge + status pill
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = conversation.summaryTitle,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        StatusPill(status = conversation.status)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IdentityBadge(
                            isHidden = conversation.hideIdentityFromRecipient,
                            viewerRole = viewerRole
                        )
                        Text(
                            text = conversation.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Staff can gently update the support status
                    if (viewerRole != UserRole.STUDENT) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                ConcernStatus.SEEN,
                                ConcernStatus.IN_PROGRESS,
                                ConcernStatus.REPLIED,
                                ConcernStatus.RESOLVED
                            ).forEach { statusOption ->
                                FilterChip(
                                    selected = conversation.status == statusOption,
                                    onClick = { onUpdateStatus(statusOption) },
                                    label = { Text(statusOption.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MintContainer,
                                        selectedLabelColor = OnMintContainer
                                    ),
                                    modifier = Modifier.testTag("status_chip_${statusOption.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(conversation.messages, key = { it.id }) { message ->
                    val isMine = (viewerRole == UserRole.STUDENT && message.isFromStudent) ||
                        (viewerRole != UserRole.STUDENT && !message.isFromStudent)
                    val isThisPlaying = playingMessageId == message.id

                    ChatBubble(
                        message = message,
                        isMine = isMine,
                        isPlaying = isThisPlaying,
                        progress = if (isThisPlaying) playbackProgress else 0f,
                        onToggleVoicePlay = {
                            if (isThisPlaying) {
                                voiceManager.stopPlayback()
                                playingMessageId = null
                            } else if (!message.voiceFilePath.isNullOrBlank()) {
                                val started = voiceManager.playFile(
                                    filePath = message.voiceFilePath,
                                    onCompletion = { playingMessageId = null },
                                    onError = {
                                        playingMessageId = null
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Could not play this voice note.")
                                        }
                                    }
                                )
                                if (started) {
                                    playingMessageId = message.id
                                }
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Sample demo voice note — record a new one with the mic button to play real audio.")
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    isMine: Boolean,
    isPlaying: Boolean,
    progress: Float,
    onToggleVoicePlay: () -> Unit
) {
    val bubbleColor = if (isMine) SkyContainer else MaterialTheme.colorScheme.surface
    val textColor = if (isMine) OnSkyContainer else MaterialTheme.colorScheme.onSurface
    val metaColor = if (isMine) OnSkyContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
    val bubbleShape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (isMine) 20.dp else 6.dp,
        bottomEnd = if (isMine) 6.dp else 20.dp
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        Text(
            text = if (isMine) "You" else message.senderLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
        Surface(
            modifier = Modifier.widthIn(max = 300.dp),
            shape = bubbleShape,
            color = bubbleColor,
            border = if (isMine) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (message.voiceDurationSeconds != null) {
                    VoiceBubblePlayer(
                        durationSeconds = message.voiceDurationSeconds,
                        isPlaying = isPlaying,
                        progress = progress,
                        tintColor = if (isMine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        trackColor = Color.White.copy(alpha = 0.85f),
                        onTogglePlay = onToggleVoicePlay
                    )
                }
                if (!message.text.isNullOrBlank()) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message.timestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = metaColor
                    )
                    if (isMine) {
                        Spacer(modifier = Modifier.size(6.dp))
                        DeliveryIndicator(status = message.deliveryStatus, tint = metaColor)
                    }
                }
            }
        }
    }
}
