package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.audio.VoiceNoteManager
import com.example.model.PendingVoiceNote
import com.example.model.formatDuration
import com.example.ui.components.MindBridgeTopBar
import com.example.ui.theme.MintContainer
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.OnSkyContainer
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftCoralContainer
import kotlinx.coroutines.delay

private enum class RecorderPhase {
    IDLE,
    RECORDING,
    REVIEW
}

@Composable
fun VoiceRecorderScreen(
    primaryActionLabel: String,
    onConfirmVoiceNote: (PendingVoiceNote) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val voiceManager = remember(context) { VoiceNoteManager(context) }

    var phase by remember { mutableStateOf(RecorderPhase.IDLE) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var recordedNote by remember { mutableStateOf<PendingVoiceNote?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }
    var helperMessage by remember { mutableStateOf<String?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }

    fun beginRecording() {
        permissionDenied = false
        helperMessage = null
        voiceManager.stopPlayback()
        isPlaying = false
        val result = voiceManager.startRecording()
        if (result.isSuccess) {
            elapsedSeconds = 0
            recordedNote = null
            phase = RecorderPhase.RECORDING
        } else {
            phase = RecorderPhase.IDLE
            helperMessage = "Microphone is not available on this device right now. You can still send a written message."
        }
    }

    // Request RECORD_AUDIO permission ONLY when the user explicitly taps the record button
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            beginRecording()
        } else {
            permissionDenied = true
            helperMessage = "Microphone permission was turned off. Tap Record again anytime if you would like to allow it."
        }
    }

    fun onRecordButtonPressed() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            beginRecording()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun onStopRecordingPressed() {
        val file = voiceManager.stopRecordingAndKeep()
        if (file != null) {
            recordedNote = PendingVoiceNote(
                filePath = file.absolutePath,
                durationSeconds = elapsedSeconds.coerceAtLeast(1),
                isRealAudio = true
            )
            phase = RecorderPhase.REVIEW
            helperMessage = "Tap Play to listen before sending, or Delete to try again."
        } else {
            phase = RecorderPhase.IDLE
            helperMessage = "That recording was too short. Hold on for a second or two and try again."
        }
    }

    fun onDeleteUnsentRecording() {
        voiceManager.stopPlayback()
        isPlaying = false
        playbackProgress = 0f
        voiceManager.deleteFile(recordedNote?.filePath)
        recordedNote = null
        elapsedSeconds = 0
        phase = RecorderPhase.IDLE
        helperMessage = "Recording deleted. Nothing was sent."
    }

    // Live timer while recording
    LaunchedEffect(phase) {
        if (phase == RecorderPhase.RECORDING) {
            while (phase == RecorderPhase.RECORDING) {
                delay(1000L)
                elapsedSeconds += 1
            }
        }
    }

    // Live playback progress while reviewing
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            val dur = voiceManager.getPlaybackDurationMs().coerceAtLeast(1)
            val pos = voiceManager.getCurrentPlaybackPositionMs()
            playbackProgress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
            delay(100L)
        }
        playbackProgress = 0f
    }

    // Clean up hardware resources if user leaves without sending
    DisposableEffect(Unit) {
        onDispose {
            voiceManager.stopPlayback()
            if (phase == RecorderPhase.RECORDING) {
                voiceManager.cancelRecording()
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MindBridgeTopBar(
                title = "Voice Note",
                subtitle = "Never records until you press the button",
                onBackClick = {
                    if (phase == RecorderPhase.RECORDING) {
                        voiceManager.cancelRecording()
                    }
                    voiceManager.stopPlayback()
                    onBackClick()
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Calm reassurance header
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MintContainer.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = OnMintContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Your voice note is private. You can listen first and delete it before sending.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnMintContainer
                    )
                }
            }

            // Center interactive recorder studio
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = when (phase) {
                        RecorderPhase.IDLE -> "Ready when you are"
                        RecorderPhase.RECORDING -> "Listening now..."
                        RecorderPhase.REVIEW -> "Listen to your note"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = formatDuration(recordedNote?.durationSeconds ?: elapsedSeconds),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (phase == RecorderPhase.RECORDING) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.testTag("voice_recorder_timer")
                )

                // Giant kid-friendly microphone / stop button
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(164.dp)
                ) {
                    if (phase == RecorderPhase.RECORDING) {
                        Box(
                            modifier = Modifier
                                .size(152.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(SkyContainer)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(144.dp)
                                .clip(CircleShape)
                                .background(
                                    if (phase == RecorderPhase.REVIEW) MintContainer.copy(alpha = 0.7f)
                                    else SkyContainer.copy(alpha = 0.7f)
                                )
                        )
                    }

                    Surface(
                        onClick = {
                            when (phase) {
                                RecorderPhase.IDLE -> onRecordButtonPressed()
                                RecorderPhase.RECORDING -> onStopRecordingPressed()
                                RecorderPhase.REVIEW -> {
                                    val note = recordedNote ?: return@Surface
                                    if (isPlaying) {
                                        voiceManager.stopPlayback()
                                        isPlaying = false
                                    } else {
                                        val started = voiceManager.playFile(
                                            filePath = note.filePath,
                                            onCompletion = { isPlaying = false },
                                            onError = {
                                                isPlaying = false
                                                helperMessage = "Could not play this recording."
                                            }
                                        )
                                        isPlaying = started
                                    }
                                }
                            }
                        },
                        shape = CircleShape,
                        color = when (phase) {
                            RecorderPhase.IDLE -> MaterialTheme.colorScheme.primary
                            RecorderPhase.RECORDING -> SoftCoral
                            RecorderPhase.REVIEW -> MaterialTheme.colorScheme.secondary
                        },
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(112.dp)
                            .testTag(
                                when (phase) {
                                    RecorderPhase.IDLE -> "voice_record_button"
                                    RecorderPhase.RECORDING -> "voice_stop_button"
                                    RecorderPhase.REVIEW -> "voice_preview_play_button"
                                }
                            )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when (phase) {
                                    RecorderPhase.IDLE -> Icons.Rounded.Mic
                                    RecorderPhase.RECORDING -> Icons.Rounded.Stop
                                    RecorderPhase.REVIEW -> if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow
                                },
                                contentDescription = stringResource(
                                    when (phase) {
                                        RecorderPhase.IDLE -> R.string.cd_record_voice
                                        RecorderPhase.RECORDING -> R.string.cd_stop_recording
                                        RecorderPhase.REVIEW -> if (isPlaying) R.string.cd_pause_voice else R.string.cd_play_voice
                                    }
                                ),
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                }

                // Playback progress strip during review
                if (phase == RecorderPhase.REVIEW) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MintContainer)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(playbackProgress.coerceAtLeast(0.06f))
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                    }
                }

                Text(
                    text = helperMessage ?: when (phase) {
                        RecorderPhase.IDLE -> "Tap the big blue microphone button to start speaking."
                        RecorderPhase.RECORDING -> "Tap the stop button when you are finished speaking."
                        RecorderPhase.REVIEW -> "Tap play to listen back to your message."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (permissionDenied) SoftCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }

            // Bottom accessible action controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (phase == RecorderPhase.REVIEW && recordedNote != null) {
                    Button(
                        onClick = {
                            voiceManager.stopPlayback()
                            isPlaying = false
                            recordedNote?.let(onConfirmVoiceNote)
                        },
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("voice_confirm_send_button")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.Send, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(primaryActionLabel, style = MaterialTheme.typography.titleMedium)
                    }

                    OutlinedButton(
                        onClick = { onDeleteUnsentRecording() },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, SoftCoral.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SoftCoralContainer.copy(alpha = 0.45f),
                            contentColor = SoftCoral
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("voice_delete_unsent_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.DeleteOutline, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Delete & Start Over", style = MaterialTheme.typography.titleSmall)
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = SkyContainer.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = if (phase == RecorderPhase.IDLE)
                                "Tip: Take a slow breath. Say what happened in your own words."
                            else
                                "Recording stays only on your phone until you choose to send it.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSkyContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}
