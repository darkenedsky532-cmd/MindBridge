package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.MockRepository
import com.example.model.AppNotification
import com.example.model.ChatMessage
import com.example.model.ConcernCategory
import com.example.model.ConcernStatus
import com.example.model.Conversation
import com.example.model.DemoAccount
import com.example.model.FeelingCheckIn
import com.example.model.MessageDeliveryStatus
import com.example.model.PendingVoiceNote
import com.example.model.PriorityLevel
import com.example.model.Recipient
import com.example.model.UserRole
import com.example.model.formatDuration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ConcernDraft(
    val category: ConcernCategory = ConcernCategory.FEELINGS,
    val title: String = "",
    val description: String = "",
    val hideIdentity: Boolean = true,
    val selectedRecipientId: String = "counsellor_okafor",
    val voiceNote: PendingVoiceNote? = null
)

data class MindBridgeUiState(
    val demoAccounts: List<DemoAccount> = MockRepository.demoAccounts,
    val recipients: List<Recipient> = MockRepository.recipients,
    val currentUser: DemoAccount = MockRepository.demoAccounts.first(),
    val selectedFeeling: FeelingCheckIn? = null,
    val conversations: List<Conversation> = MockRepository.initialConversations(),
    val notifications: List<AppNotification> = MockRepository.initialNotifications(),
    val concernDraft: ConcernDraft = ConcernDraft(),
    val loginEmail: String = "maya.demo@school.local",
    val loginPassword: String = "••••••",
    val lastCreatedConversationId: String? = null
) {
    val activeRole: UserRole
        get() = currentUser.role

    val unreadNotificationCount: Int
        get() = notifications.count { it.targetRole == activeRole && !it.isRead }

    fun conversationsForCurrentRole(): List<Conversation> {
        return when (activeRole) {
            UserRole.STUDENT -> conversations.filter { it.studentId == currentUser.id }
            else -> conversations.filter { it.recipientId == currentUser.id }
        }
    }

    fun notificationsForCurrentRole(): List<AppNotification> {
        return notifications.filter { it.targetRole == activeRole }
    }

    fun findConversation(id: String): Conversation? {
        return conversations.firstOrNull { it.id == id }
    }
}

class MindBridgeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MindBridgeUiState())
    val uiState: StateFlow<MindBridgeUiState> = _uiState.asStateFlow()

    private var idCounter = 1000

    private fun nextId(prefix: String): String {
        idCounter += 1
        return "${prefix}_$idCounter"
    }

    private fun nowLabel(): String {
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
    }

    fun updateLoginEmail(email: String) {
        _uiState.update { it.copy(loginEmail = email) }
    }

    fun updateLoginPassword(password: String) {
        _uiState.update { it.copy(loginPassword = password) }
    }

    fun selectDemoRole(role: UserRole) {
        val account = _uiState.value.demoAccounts.firstOrNull { it.role == role }
            ?: _uiState.value.demoAccounts.first()
        _uiState.update {
            it.copy(
                currentUser = account,
                loginEmail = account.email
            )
        }
    }

    fun selectFeelingCheckIn(feeling: FeelingCheckIn) {
        _uiState.update { it.copy(selectedFeeling = feeling) }
    }

    fun updateDraftCategory(category: ConcernCategory) {
        val recommendedRecipient = when (category) {
            ConcernCategory.SCHOOLWORK -> "teacher_rivera"
            ConcernCategory.BULLYING, ConcernCategory.SAFETY -> "safeguard_patel"
            else -> "counsellor_okafor"
        }
        _uiState.update {
            it.copy(
                concernDraft = it.concernDraft.copy(
                    category = category,
                    selectedRecipientId = recommendedRecipient
                )
            )
        }
    }

    fun updateDraftTitle(title: String) {
        _uiState.update {
            it.copy(concernDraft = it.concernDraft.copy(title = title))
        }
    }

    fun updateDraftDescription(description: String) {
        _uiState.update {
            it.copy(concernDraft = it.concernDraft.copy(description = description))
        }
    }

    fun updateDraftHideIdentity(hide: Boolean) {
        _uiState.update {
            it.copy(concernDraft = it.concernDraft.copy(hideIdentity = hide))
        }
    }

    fun selectDraftRecipient(recipientId: String) {
        _uiState.update {
            it.copy(concernDraft = it.concernDraft.copy(selectedRecipientId = recipientId))
        }
    }

    fun attachDraftVoiceNote(voiceNote: PendingVoiceNote) {
        _uiState.update {
            it.copy(concernDraft = it.concernDraft.copy(voiceNote = voiceNote))
        }
    }

    fun clearDraftVoiceNote() {
        _uiState.update {
            it.copy(concernDraft = it.concernDraft.copy(voiceNote = null))
        }
    }

    fun submitConcernDraft(): String {
        val state = _uiState.value
        val draft = state.concernDraft
        val recipient = state.recipients.firstOrNull { it.id == draft.selectedRecipientId }
            ?: state.recipients.first()
        val time = nowLabel()
        val convId = nextId("conv")
        val studentAccount = state.demoAccounts.first { it.role == UserRole.STUDENT }
        val anonymousLabel = "Quiet Student #104"
        val cleanTitle = draft.title.trim().ifBlank { draft.category.label }
        val cleanBody = draft.description.trim()

        val initialMessages = mutableListOf<ChatMessage>()
        if (cleanBody.isNotBlank()) {
            initialMessages.add(
                ChatMessage(
                    id = nextId("msg"),
                    senderId = studentAccount.id,
                    senderLabel = if (draft.hideIdentity) anonymousLabel else studentAccount.name,
                    isFromStudent = true,
                    text = cleanBody,
                    timestamp = time,
                    deliveryStatus = MessageDeliveryStatus.DELIVERED
                )
            )
        }
        draft.voiceNote?.let { note ->
            initialMessages.add(
                ChatMessage(
                    id = nextId("msg"),
                    senderId = studentAccount.id,
                    senderLabel = if (draft.hideIdentity) anonymousLabel else studentAccount.name,
                    isFromStudent = true,
                    text = if (cleanBody.isBlank()) "Voice note attached" else null,
                    voiceDurationSeconds = note.durationSeconds,
                    voiceFilePath = note.filePath,
                    timestamp = time,
                    deliveryStatus = MessageDeliveryStatus.DELIVERED
                )
            )
        }
        if (initialMessages.isEmpty()) {
            initialMessages.add(
                ChatMessage(
                    id = nextId("msg"),
                    senderId = studentAccount.id,
                    senderLabel = if (draft.hideIdentity) anonymousLabel else studentAccount.name,
                    isFromStudent = true,
                    text = "I would like to talk about ${draft.category.label.lowercase()}.",
                    timestamp = time,
                    deliveryStatus = MessageDeliveryStatus.DELIVERED
                )
            )
        }

        val priority = when {
            draft.category == ConcernCategory.SAFETY || draft.category == ConcernCategory.BULLYING ->
                PriorityLevel.PRIORITY
            draft.category == ConcernCategory.FEELINGS || draft.category == ConcernCategory.FRIENDS ->
                PriorityLevel.CHECK_IN
            else -> PriorityLevel.GENTLE
        }

        val newConversation = Conversation(
            id = convId,
            studentId = studentAccount.id,
            studentRealName = studentAccount.name,
            studentAnonymousLabel = anonymousLabel,
            recipientId = recipient.id,
            recipientName = recipient.name,
            recipientRole = recipient.role,
            recipientRoleTitle = recipient.roleTitle,
            category = draft.category,
            summaryTitle = cleanTitle,
            hideIdentityFromRecipient = draft.hideIdentity,
            status = ConcernStatus.SENT,
            priority = priority,
            lastUpdated = time,
            unreadForStudent = false,
            unreadForStaff = true,
            messages = initialMessages
        )

        val staffNotif = AppNotification(
            id = nextId("notif"),
            targetRole = recipient.role,
            title = if (draft.voiceNote != null) "New message & voice note" else "New student message",
            message = "$cleanTitle · ${
                if (!draft.hideIdentity || recipient.role == UserRole.SAFEGUARDING_OFFICER) {
                    studentAccount.name
                } else {
                    anonymousLabel
                }
            }",
            timestamp = time,
            conversationId = convId,
            isRead = false
        )

        val studentNotif = AppNotification(
            id = nextId("notif"),
            targetRole = UserRole.STUDENT,
            title = "Sent to ${recipient.name}",
            message = "Your message \"$cleanTitle\" was safely delivered.",
            timestamp = time,
            conversationId = convId,
            isRead = false
        )

        _uiState.update {
            it.copy(
                conversations = listOf(newConversation) + it.conversations,
                notifications = listOf(staffNotif, studentNotif) + it.notifications,
                concernDraft = ConcernDraft(),
                lastCreatedConversationId = convId
            )
        }
        return convId
    }

    fun markConversationOpened(conversationId: String) {
        val role = _uiState.value.activeRole
        _uiState.update { state ->
            state.copy(
                conversations = state.conversations.map { conv ->
                    if (conv.id != conversationId) return@map conv
                    if (role == UserRole.STUDENT) {
                        conv.copy(unreadForStudent = false)
                    } else {
                        val updatedStatus = if (conv.status == ConcernStatus.SENT) {
                            ConcernStatus.SEEN
                        } else {
                            conv.status
                        }
                        val updatedMessages = conv.messages.map { msg ->
                            if (msg.isFromStudent && msg.deliveryStatus != MessageDeliveryStatus.SEEN) {
                                msg.copy(deliveryStatus = MessageDeliveryStatus.SEEN)
                            } else {
                                msg
                            }
                        }
                        conv.copy(
                            unreadForStaff = false,
                            status = updatedStatus,
                            messages = updatedMessages
                        )
                    }
                }
            )
        }
    }

    fun sendTextMessage(conversationId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val state = _uiState.value
        val role = state.activeRole
        val isStudent = role == UserRole.STUDENT
        val time = nowLabel()

        _uiState.update { current ->
            val targetConv = current.findConversation(conversationId) ?: return@update current
            val senderLabel = if (isStudent) {
                if (targetConv.hideIdentityFromRecipient) targetConv.studentAnonymousLabel
                else targetConv.studentRealName
            } else {
                current.currentUser.name
            }

            val newMessage = ChatMessage(
                id = nextId("msg"),
                senderId = current.currentUser.id,
                senderLabel = senderLabel,
                isFromStudent = isStudent,
                text = clean,
                timestamp = time,
                deliveryStatus = MessageDeliveryStatus.DELIVERED
            )

            val newStatus = if (isStudent) {
                targetConv.status
            } else {
                ConcernStatus.REPLIED
            }

            val notifTargetRole = if (isStudent) targetConv.recipientRole else UserRole.STUDENT
            val notifTitle = if (isStudent) "New reply in ${targetConv.summaryTitle}" else "${current.currentUser.name} replied"
            val newNotif = AppNotification(
                id = nextId("notif"),
                targetRole = notifTargetRole,
                title = notifTitle,
                message = clean.take(90),
                timestamp = time,
                conversationId = conversationId,
                isRead = false
            )

            current.copy(
                conversations = current.conversations.map { conv ->
                    if (conv.id != conversationId) conv
                    else conv.copy(
                        messages = conv.messages + newMessage,
                        status = newStatus,
                        lastUpdated = time,
                        unreadForStudent = !isStudent,
                        unreadForStaff = isStudent
                    )
                },
                notifications = listOf(newNotif) + current.notifications
            )
        }
    }

    fun sendVoiceMessage(conversationId: String, voiceNote: PendingVoiceNote) {
        val state = _uiState.value
        val role = state.activeRole
        val isStudent = role == UserRole.STUDENT
        val time = nowLabel()

        _uiState.update { current ->
            val targetConv = current.findConversation(conversationId) ?: return@update current
            val senderLabel = if (isStudent) {
                if (targetConv.hideIdentityFromRecipient) targetConv.studentAnonymousLabel
                else targetConv.studentRealName
            } else {
                current.currentUser.name
            }

            val newMessage = ChatMessage(
                id = nextId("msg"),
                senderId = current.currentUser.id,
                senderLabel = senderLabel,
                isFromStudent = isStudent,
                voiceDurationSeconds = voiceNote.durationSeconds,
                voiceFilePath = voiceNote.filePath,
                timestamp = time,
                deliveryStatus = MessageDeliveryStatus.DELIVERED
            )

            val notifTargetRole = if (isStudent) targetConv.recipientRole else UserRole.STUDENT
            val newNotif = AppNotification(
                id = nextId("notif"),
                targetRole = notifTargetRole,
                title = "Voice note (${formatDuration(voiceNote.durationSeconds)})",
                message = "$senderLabel sent a voice note in \"${targetConv.summaryTitle}\".",
                timestamp = time,
                conversationId = conversationId,
                isRead = false
            )

            current.copy(
                conversations = current.conversations.map { conv ->
                    if (conv.id != conversationId) conv
                    else conv.copy(
                        messages = conv.messages + newMessage,
                        status = if (isStudent) conv.status else ConcernStatus.REPLIED,
                        lastUpdated = time,
                        unreadForStudent = !isStudent,
                        unreadForStaff = isStudent
                    )
                },
                notifications = listOf(newNotif) + current.notifications
            )
        }
    }

    fun updateConversationStatus(conversationId: String, newStatus: ConcernStatus) {
        val time = nowLabel()
        _uiState.update { current ->
            val target = current.findConversation(conversationId) ?: return@update current
            val studentUpdate = AppNotification(
                id = nextId("notif"),
                targetRole = UserRole.STUDENT,
                title = "Status updated: ${newStatus.label}",
                message = "${target.recipientName} updated \"${target.summaryTitle}\".",
                timestamp = time,
                conversationId = conversationId,
                isRead = false
            )
            current.copy(
                conversations = current.conversations.map { conv ->
                    if (conv.id == conversationId) conv.copy(status = newStatus, lastUpdated = time)
                    else conv
                },
                notifications = listOf(studentUpdate) + current.notifications
            )
        }
    }

    fun markNotificationRead(notificationId: String) {
        _uiState.update { current ->
            current.copy(
                notifications = current.notifications.map { notif ->
                    if (notif.id == notificationId) notif.copy(isRead = true) else notif
                }
            )
        }
    }

    fun markAllNotificationsRead() {
        val role = _uiState.value.activeRole
        _uiState.update { current ->
            current.copy(
                notifications = current.notifications.map { notif ->
                    if (notif.targetRole == role) notif.copy(isRead = true) else notif
                }
            )
        }
    }
}
