package com.example.data

import com.example.model.AppNotification
import com.example.model.ChatMessage
import com.example.model.ConcernCategory
import com.example.model.ConcernStatus
import com.example.model.Conversation
import com.example.model.DemoAccount
import com.example.model.MessageDeliveryStatus
import com.example.model.PriorityLevel
import com.example.model.Recipient
import com.example.model.UserRole

/**
 * Fictional local demo accounts and sample conversations for MindBridge.
 * No real database or network backend is connected yet.
 */
object MockRepository {

    val demoAccounts: List<DemoAccount> = listOf(
        DemoAccount(
            id = "student_maya",
            name = "Maya Lin",
            email = "maya.demo@school.local",
            role = UserRole.STUDENT,
            description = "Year 5 · Identity hidden by default when messaging",
            initials = "ML"
        ),
        DemoAccount(
            id = "teacher_rivera",
            name = "Ms. Rivera",
            email = "rivera.demo@school.local",
            role = UserRole.TEACHER,
            description = "Class Teacher · Sees only conversations sent to her",
            initials = "SR"
        ),
        DemoAccount(
            id = "counsellor_okafor",
            name = "Mr. Okafor",
            email = "okafor.demo@school.local",
            role = UserRole.COUNSELLOR,
            description = "School Counsellor · Calm support for big feelings",
            initials = "DO"
        ),
        DemoAccount(
            id = "safeguard_patel",
            name = "Mrs. Patel",
            email = "patel.demo@school.local",
            role = UserRole.SAFEGUARDING_OFFICER,
            description = "Safeguarding Officer · Handles assigned safety concerns",
            initials = "SP"
        )
    )

    val recipients: List<Recipient> = listOf(
        Recipient(
            id = "teacher_rivera",
            name = "Ms. Rivera",
            roleTitle = "Class Teacher",
            role = UserRole.TEACHER,
            friendlyNote = "Great for classwork worries, seating help, or playtime questions.",
            initials = "SR"
        ),
        Recipient(
            id = "counsellor_okafor",
            name = "Mr. Okafor",
            roleTitle = "School Counsellor",
            role = UserRole.COUNSELLOR,
            friendlyNote = "A calm listener for stress, sadness, friendships, or big feelings.",
            initials = "DO"
        ),
        Recipient(
            id = "safeguard_patel",
            name = "Mrs. Patel",
            roleTitle = "Safeguarding Officer",
            role = UserRole.SAFEGUARDING_OFFICER,
            friendlyNote = "Trained to help if someone feels unsafe or worried about bullying.",
            initials = "SP",
            identityAlwaysVisibleForSafety = true
        )
    )

    fun initialConversations(): List<Conversation> = listOf(
        Conversation(
            id = "conv_1",
            studentId = "student_maya",
            studentRealName = "Maya Lin",
            studentAnonymousLabel = "Quiet Student #104",
            recipientId = "teacher_rivera",
            recipientName = "Ms. Rivera",
            recipientRole = UserRole.TEACHER,
            recipientRoleTitle = "Class Teacher",
            category = ConcernCategory.SCHOOLWORK,
            summaryTitle = "Worried about reading aloud in class",
            hideIdentityFromRecipient = true,
            status = ConcernStatus.REPLIED,
            priority = PriorityLevel.GENTLE,
            lastUpdated = "10:18 AM",
            unreadForStudent = true,
            unreadForStaff = false,
            messages = listOf(
                ChatMessage(
                    id = "m_101",
                    senderId = "student_maya",
                    senderLabel = "Quiet Student #104",
                    isFromStudent = true,
                    text = "I get really nervous when it is my turn to read aloud in English. Could I sit near the front or read with a partner?",
                    timestamp = "9:42 AM",
                    deliveryStatus = MessageDeliveryStatus.SEEN
                ),
                ChatMessage(
                    id = "m_102",
                    senderId = "teacher_rivera",
                    senderLabel = "Ms. Rivera",
                    isFromStudent = false,
                    text = "Thank you for telling me. You never have to feel rushed. Starting today, reading in pairs is completely fine, and you can skip aloud turns anytime by giving me a quiet thumbs-down.",
                    timestamp = "10:18 AM",
                    deliveryStatus = MessageDeliveryStatus.DELIVERED
                )
            )
        ),
        Conversation(
            id = "conv_2",
            studentId = "student_maya",
            studentRealName = "Maya Lin",
            studentAnonymousLabel = "Quiet Student #104",
            recipientId = "counsellor_okafor",
            recipientName = "Mr. Okafor",
            recipientRole = UserRole.COUNSELLOR,
            recipientRoleTitle = "School Counsellor",
            category = ConcernCategory.FRIENDS,
            summaryTitle = "Feeling left out at lunch break",
            hideIdentityFromRecipient = true,
            status = ConcernStatus.IN_PROGRESS,
            priority = PriorityLevel.CHECK_IN,
            lastUpdated = "Yesterday",
            unreadForStudent = false,
            unreadForStaff = true,
            messages = listOf(
                ChatMessage(
                    id = "m_201",
                    senderId = "student_maya",
                    senderLabel = "Quiet Student #104",
                    isFromStudent = true,
                    text = "My friends started a new game at lunch and didn't save me a spot. I left a short voice note too.",
                    timestamp = "Yesterday",
                    deliveryStatus = MessageDeliveryStatus.SEEN
                ),
                ChatMessage(
                    id = "m_202",
                    senderId = "student_maya",
                    senderLabel = "Quiet Student #104",
                    isFromStudent = true,
                    voiceDurationSeconds = 18,
                    timestamp = "Yesterday",
                    deliveryStatus = MessageDeliveryStatus.SEEN
                ),
                ChatMessage(
                    id = "m_203",
                    senderId = "counsellor_okafor",
                    senderLabel = "Mr. Okafor",
                    isFromStudent = false,
                    text = "Thank you for sharing how you felt. That can really sting. Would you like a quiet colouring pass for the Library Club tomorrow lunch while we think of ideas?",
                    timestamp = "Yesterday",
                    deliveryStatus = MessageDeliveryStatus.DELIVERED
                )
            )
        ),
        Conversation(
            id = "conv_3",
            studentId = "student_maya",
            studentRealName = "Maya Lin",
            studentAnonymousLabel = "Quiet Student #104",
            recipientId = "safeguard_patel",
            recipientName = "Mrs. Patel",
            recipientRole = UserRole.SAFEGUARDING_OFFICER,
            recipientRoleTitle = "Safeguarding Officer",
            category = ConcernCategory.BULLYING,
            summaryTitle = "Unkind comments near the bus stop",
            hideIdentityFromRecipient = true,
            status = ConcernStatus.SEEN,
            priority = PriorityLevel.PRIORITY,
            lastUpdated = "Tue · 3:15 PM",
            unreadForStudent = false,
            unreadForStaff = true,
            messages = listOf(
                ChatMessage(
                    id = "m_301",
                    senderId = "student_maya",
                    senderLabel = "Quiet Student #104",
                    isFromStudent = true,
                    text = "Two older kids keep laughing and taking my backpack strap when we wait for bus 4. I just wanted a grown-up to know.",
                    timestamp = "Tue · 3:15 PM",
                    deliveryStatus = MessageDeliveryStatus.SEEN
                )
            )
        ),
        // Additional fictional student threads strictly assigned to individual staff members
        Conversation(
            id = "conv_4",
            studentId = "student_leo",
            studentRealName = "Leo Carter",
            studentAnonymousLabel = "Kind Learner #208",
            recipientId = "teacher_rivera",
            recipientName = "Ms. Rivera",
            recipientRole = UserRole.TEACHER,
            recipientRoleTitle = "Class Teacher",
            category = ConcernCategory.SCHOOLWORK,
            summaryTitle = "Missed maths worksheet while away",
            hideIdentityFromRecipient = true,
            status = ConcernStatus.SENT,
            priority = PriorityLevel.GENTLE,
            lastUpdated = "11:04 AM",
            unreadForStaff = true,
            messages = listOf(
                ChatMessage(
                    id = "m_401",
                    senderId = "student_leo",
                    senderLabel = "Kind Learner #208",
                    isFromStudent = true,
                    text = "I was sick on Monday and I'm confused by the fractions sheet. Can I ask you before break?",
                    timestamp = "11:04 AM",
                    deliveryStatus = MessageDeliveryStatus.DELIVERED
                )
            )
        ),
        Conversation(
            id = "conv_5",
            studentId = "student_sam",
            studentRealName = "Samira Noor",
            studentAnonymousLabel = "Calm Star #319",
            recipientId = "counsellor_okafor",
            recipientName = "Mr. Okafor",
            recipientRole = UserRole.COUNSELLOR,
            recipientRoleTitle = "School Counsellor",
            category = ConcernCategory.FEELINGS,
            summaryTitle = "Nervous about the school assembly",
            hideIdentityFromRecipient = false,
            status = ConcernStatus.REPLIED,
            priority = PriorityLevel.CHECK_IN,
            lastUpdated = "Mon",
            unreadForStaff = false,
            messages = listOf(
                ChatMessage(
                    id = "m_501",
                    senderId = "student_sam",
                    senderLabel = "Samira Noor",
                    isFromStudent = true,
                    voiceDurationSeconds = 24,
                    timestamp = "Mon",
                    deliveryStatus = MessageDeliveryStatus.SEEN
                ),
                ChatMessage(
                    id = "m_502",
                    senderId = "counsellor_okafor",
                    senderLabel = "Mr. Okafor",
                    isFromStudent = false,
                    text = "I heard your voice note, Samira. Feeling butterflies before an assembly is very normal. Let's practice two calm breathing tricks together.",
                    timestamp = "Mon",
                    deliveryStatus = MessageDeliveryStatus.DELIVERED
                )
            )
        ),
        Conversation(
            id = "conv_6",
            studentId = "student_theo",
            studentRealName = "Theo Brooks",
            studentAnonymousLabel = "Safe Voice #412",
            recipientId = "safeguard_patel",
            recipientName = "Mrs. Patel",
            recipientRole = UserRole.SAFEGUARDING_OFFICER,
            recipientRoleTitle = "Safeguarding Officer",
            category = ConcernCategory.SAFETY,
            summaryTitle = "Broken gate latch by the lower field",
            hideIdentityFromRecipient = true,
            status = ConcernStatus.IN_PROGRESS,
            priority = PriorityLevel.CHECK_IN,
            lastUpdated = "Yesterday",
            unreadForStaff = false,
            messages = listOf(
                ChatMessage(
                    id = "m_601",
                    senderId = "student_theo",
                    senderLabel = "Safe Voice #412",
                    isFromStudent = true,
                    text = "The side gate latch near the lower field doesn't click shut anymore and balls roll into the lane.",
                    timestamp = "Yesterday",
                    deliveryStatus = MessageDeliveryStatus.SEEN
                ),
                ChatMessage(
                    id = "m_602",
                    senderId = "safeguard_patel",
                    senderLabel = "Mrs. Patel",
                    isFromStudent = false,
                    text = "Thank you for speaking up right away. I have notified the caretaker to check and secure the gate today.",
                    timestamp = "Yesterday",
                    deliveryStatus = MessageDeliveryStatus.DELIVERED
                )
            )
        )
    )

    fun initialNotifications(): List<AppNotification> = listOf(
        AppNotification(
            id = "n_1",
            targetRole = UserRole.STUDENT,
            title = "Ms. Rivera replied",
            message = "You have a warm reply about reading aloud in class.",
            timestamp = "10:18 AM",
            conversationId = "conv_1",
            isRead = false
        ),
        AppNotification(
            id = "n_2",
            targetRole = UserRole.STUDENT,
            title = "Message seen by Mrs. Patel",
            message = "Your safety note about the bus stop has been seen.",
            timestamp = "Tue · 3:20 PM",
            conversationId = "conv_3",
            isRead = true
        ),
        AppNotification(
            id = "n_3",
            targetRole = UserRole.TEACHER,
            title = "New anonymous message",
            message = "Kind Learner #208 asked for help with the fractions worksheet.",
            timestamp = "11:04 AM",
            conversationId = "conv_4",
            isRead = false
        ),
        AppNotification(
            id = "n_4",
            targetRole = UserRole.COUNSELLOR,
            title = "Voice note waiting",
            message = "Quiet Student #104 shared an 18-second voice note about lunch break.",
            timestamp = "Yesterday",
            conversationId = "conv_2",
            isRead = false
        ),
        AppNotification(
            id = "n_5",
            targetRole = UserRole.SAFEGUARDING_OFFICER,
            title = "Assigned case to review",
            message = "Unkind comments near the bus stop needs a friendly follow-up.",
            timestamp = "Tue · 3:15 PM",
            conversationId = "conv_3",
            isRead = false
        )
    )
}
