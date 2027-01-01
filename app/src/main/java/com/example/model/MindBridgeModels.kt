package com.example.model

enum class UserRole(
    val displayName: String,
    val shortLabel: String,
    val subtitle: String,
    val demoBadge: String
) {
    STUDENT(
        displayName = "Student",
        shortLabel = "Student",
        subtitle = "Share a worry or send a voice note safely",
        demoBadge = "Year 5 Demo"
    ),
    TEACHER(
        displayName = "Teacher",
        shortLabel = "Teacher",
        subtitle = "Reply to messages assigned to your class",
        demoBadge = "Ms. Rivera · Demo"
    ),
    COUNSELLOR(
        displayName = "School Counsellor",
        shortLabel = "Counsellor",
        subtitle = "Support students with feelings and stress",
        demoBadge = "Mr. Okafor · Demo"
    ),
    SAFEGUARDING_OFFICER(
        displayName = "Safeguarding Officer",
        shortLabel = "Safeguarding",
        subtitle = "Review assigned safety concerns carefully",
        demoBadge = "Mrs. Patel · Demo"
    )
}

data class DemoAccount(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val description: String,
    val initials: String
)

data class Recipient(
    val id: String,
    val name: String,
    val roleTitle: String,
    val role: UserRole,
    val friendlyNote: String,
    val initials: String,
    val identityAlwaysVisibleForSafety: Boolean = false
)

enum class ConcernCategory(
    val label: String,
    val simpleHint: String
) {
    FRIENDS("Friends & Playtime", "Left out, arguments, or friendship worries"),
    BULLYING("Teasing or Bullying", "Someone is being unkind or hurting feelings"),
    SCHOOLWORK("Schoolwork Stress", "Finding lessons, tests, or homework hard"),
    FEELINGS("Big Feelings", "Feeling sad, worried, scared, or tired"),
    SAFETY("Safety Worry", "Something feels unsafe at school or outside"),
    OTHER("Something Else", "Anything else you want to talk about")
}

enum class FeelingCheckIn(
    val label: String,
    val gentleReply: String
) {
    HAPPY("Happy", "It is lovely to hear you are having a bright day!"),
    CALM("Okay", "Glad you are checking in. We are always here if you need us."),
    WORRIED("Worried", "It is okay to feel worried. You can share it here anytime."),
    SAD("Sad", "Sending a gentle hug. Talking to a trusted adult can help."),
    UPSET("Upset", "Take a slow breath. You do not have to carry this alone.")
}

enum class ConcernStatus(val label: String) {
    SENT("Sent"),
    SEEN("Seen"),
    IN_PROGRESS("In Support"),
    REPLIED("Replied"),
    RESOLVED("Checked In")
}

enum class MessageDeliveryStatus(val label: String) {
    SENT("Sent"),
    DELIVERED("Delivered"),
    SEEN("Seen")
}

enum class PriorityLevel(val label: String) {
    GENTLE("Standard"),
    CHECK_IN("Needs Care"),
    PRIORITY("Priority")
}

data class PendingVoiceNote(
    val filePath: String,
    val durationSeconds: Int,
    val isRealAudio: Boolean = true
)

data class ChatMessage(
    val id: String,
    val senderId: String,
    val senderLabel: String,
    val isFromStudent: Boolean,
    val text: String? = null,
    val voiceDurationSeconds: Int? = null,
    val voiceFilePath: String? = null,
    val timestamp: String,
    val deliveryStatus: MessageDeliveryStatus = MessageDeliveryStatus.SENT
)

data class Conversation(
    val id: String,
    val studentId: String,
    val studentRealName: String,
    val studentAnonymousLabel: String,
    val recipientId: String,
    val recipientName: String,
    val recipientRole: UserRole,
    val recipientRoleTitle: String,
    val category: ConcernCategory,
    val summaryTitle: String,
    val hideIdentityFromRecipient: Boolean,
    val status: ConcernStatus,
    val priority: PriorityLevel,
    val lastUpdated: String,
    val unreadForStudent: Boolean = false,
    val unreadForStaff: Boolean = false,
    val messages: List<ChatMessage>
) {
    /**
     * Ordinary recipients (Teachers and Counsellors) do not see the student's real name
     * when the student keeps identity hidden by default. Safeguarding officers can view
     * protective context for assigned safety cases.
     */
    fun displayStudentNameFor(viewerRole: UserRole): String {
        return if (!hideIdentityFromRecipient || viewerRole == UserRole.SAFEGUARDING_OFFICER) {
            studentRealName
        } else {
            studentAnonymousLabel
        }
    }

    val lastMessagePreview: String
        get() {
            val last = messages.lastOrNull() ?: return summaryTitle
            return when {
                last.voiceDurationSeconds != null && last.text.isNullOrBlank() ->
                    "Voice note (${formatDuration(last.voiceDurationSeconds)})"
                !last.text.isNullOrBlank() -> last.text
                else -> summaryTitle
            }
        }
}

data class AppNotification(
    val id: String,
    val targetRole: UserRole,
    val title: String,
    val message: String,
    val timestamp: String,
    val conversationId: String,
    val isRead: Boolean = false
)

fun formatDuration(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%d:%02d".format(mins, secs)
}
