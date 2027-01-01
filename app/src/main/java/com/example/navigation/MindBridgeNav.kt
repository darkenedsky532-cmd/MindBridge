package com.example.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.UserRole
import com.example.ui.screens.CounsellorDashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NewConcernScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PrivateMessagingScreen
import com.example.ui.screens.RecipientSelectionScreen
import com.example.ui.screens.RoleSelectionScreen
import com.example.ui.screens.SafeguardingDashboardScreen
import com.example.ui.screens.StudentHomeScreen
import com.example.ui.screens.TeacherDashboardScreen
import com.example.ui.screens.VoiceRecorderScreen
import com.example.ui.screens.WelcomeScreen
import com.example.viewmodel.MindBridgeViewModel

object MindBridgeRoutes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val ROLE_SELECTION = "role_selection"
    const val STUDENT_HOME = "student_home"
    const val NEW_CONCERN = "new_concern"
    const val RECIPIENT_SELECTION = "recipient_selection"
    const val PRIVATE_MESSAGING = "private_messaging/{conversationId}"
    const val VOICE_RECORDER = "voice_recorder/{mode}/{conversationId}"
    const val TEACHER_DASHBOARD = "teacher_dashboard"
    const val COUNSELLOR_DASHBOARD = "counsellor_dashboard"
    const val SAFEGUARDING_DASHBOARD = "safeguarding_dashboard"
    const val NOTIFICATIONS = "notifications"

    fun messagingRoute(conversationId: String): String = "private_messaging/$conversationId"
    fun voiceRecorderForNewConcern(): String = "voice_recorder/draft_new/none"
    fun voiceRecorderForExistingDraft(): String = "voice_recorder/draft_back/none"
    fun voiceRecorderForConversation(conversationId: String): String =
        "voice_recorder/message/$conversationId"

    fun dashboardRouteFor(role: UserRole): String = when (role) {
        UserRole.STUDENT -> STUDENT_HOME
        UserRole.TEACHER -> TEACHER_DASHBOARD
        UserRole.COUNSELLOR -> COUNSELLOR_DASHBOARD
        UserRole.SAFEGUARDING_OFFICER -> SAFEGUARDING_DASHBOARD
    }
}

@Composable
fun MindBridgeNavHost(
    viewModel: MindBridgeViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = MindBridgeRoutes.WELCOME
    ) {
        // 1. Welcome Screen
        composable(MindBridgeRoutes.WELCOME) {
            WelcomeScreen(
                onGetStartedClick = { navController.navigate(MindBridgeRoutes.LOGIN) },
                onExploreDemoRolesClick = { navController.navigate(MindBridgeRoutes.ROLE_SELECTION) }
            )
        }

        // 2. Login Screen
        composable(MindBridgeRoutes.LOGIN) {
            LoginScreen(
                email = uiState.loginEmail,
                password = uiState.loginPassword,
                onEmailChange = viewModel::updateLoginEmail,
                onPasswordChange = viewModel::updateLoginPassword,
                onSignInClick = {
                    val dest = MindBridgeRoutes.dashboardRouteFor(uiState.activeRole)
                    navController.navigate(dest) {
                        popUpTo(MindBridgeRoutes.WELCOME) { inclusive = false }
                    }
                },
                onGoToRoleSelection = { navController.navigate(MindBridgeRoutes.ROLE_SELECTION) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 3. Role Selection Screen (Demo)
        composable(MindBridgeRoutes.ROLE_SELECTION) {
            RoleSelectionScreen(
                demoAccounts = uiState.demoAccounts,
                onRoleSelected = { role ->
                    viewModel.selectDemoRole(role)
                    val dest = MindBridgeRoutes.dashboardRouteFor(role)
                    navController.navigate(dest) {
                        popUpTo(MindBridgeRoutes.WELCOME) { inclusive = false }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 4. Student Home Dashboard
        composable(MindBridgeRoutes.STUDENT_HOME) {
            StudentHomeScreen(
                studentName = uiState.currentUser.name,
                selectedFeeling = uiState.selectedFeeling,
                conversations = uiState.conversationsForCurrentRole(),
                unreadNotifications = uiState.unreadNotificationCount,
                onSelectFeeling = viewModel::selectFeelingCheckIn,
                onNewConcernClick = { navController.navigate(MindBridgeRoutes.NEW_CONCERN) },
                onQuickVoiceNoteClick = {
                    navController.navigate(MindBridgeRoutes.voiceRecorderForNewConcern())
                },
                onConversationClick = { convId ->
                    navController.navigate(MindBridgeRoutes.messagingRoute(convId))
                },
                onNotificationsClick = { navController.navigate(MindBridgeRoutes.NOTIFICATIONS) },
                onSwitchRoleClick = { navController.navigate(MindBridgeRoutes.ROLE_SELECTION) }
            )
        }

        // 5. New Concern Submission Screen
        composable(MindBridgeRoutes.NEW_CONCERN) {
            NewConcernScreen(
                draft = uiState.concernDraft,
                onCategorySelected = viewModel::updateDraftCategory,
                onTitleChange = viewModel::updateDraftTitle,
                onDescriptionChange = viewModel::updateDraftDescription,
                onHideIdentityChange = viewModel::updateDraftHideIdentity,
                onOpenVoiceRecorder = {
                    navController.navigate(MindBridgeRoutes.voiceRecorderForExistingDraft())
                },
                onRemoveVoiceNote = viewModel::clearDraftVoiceNote,
                onNextChooseRecipient = {
                    navController.navigate(MindBridgeRoutes.RECIPIENT_SELECTION)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 6. Recipient Selection Screen
        composable(MindBridgeRoutes.RECIPIENT_SELECTION) {
            RecipientSelectionScreen(
                recipients = uiState.recipients,
                draft = uiState.concernDraft,
                onSelectRecipient = viewModel::selectDraftRecipient,
                onSendConcern = {
                    val createdId = viewModel.submitConcernDraft()
                    navController.navigate(MindBridgeRoutes.messagingRoute(createdId)) {
                        popUpTo(MindBridgeRoutes.STUDENT_HOME) { inclusive = false }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 7. Private Messaging Screen
        composable(
            route = MindBridgeRoutes.PRIVATE_MESSAGING,
            arguments = listOf(navArgument("conversationId") { type = NavType.StringType })
        ) { entry ->
            val conversationId = entry.arguments?.getString("conversationId").orEmpty()
            val conversation = uiState.findConversation(conversationId)

            PrivateMessagingScreen(
                conversation = conversation,
                viewerRole = uiState.activeRole,
                onSendMessage = { text -> viewModel.sendTextMessage(conversationId, text) },
                onOpenVoiceRecorder = {
                    navController.navigate(MindBridgeRoutes.voiceRecorderForConversation(conversationId))
                },
                onUpdateStatus = { newStatus ->
                    viewModel.updateConversationStatus(conversationId, newStatus)
                },
                onConversationOpened = { viewModel.markConversationOpened(conversationId) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 8. Voice Note Recording Screen
        composable(
            route = MindBridgeRoutes.VOICE_RECORDER,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType },
                navArgument("conversationId") { type = NavType.StringType }
            )
        ) { entry ->
            val mode = entry.arguments?.getString("mode") ?: "draft_back"
            val conversationId = entry.arguments?.getString("conversationId").orEmpty()

            val primaryLabel = if (mode == "message") "Send Voice Note" else "Attach to My Concern"

            VoiceRecorderScreen(
                primaryActionLabel = primaryLabel,
                onConfirmVoiceNote = { voiceNote ->
                    when (mode) {
                        "message" -> {
                            viewModel.sendVoiceMessage(conversationId, voiceNote)
                            navController.popBackStack()
                        }
                        "draft_new" -> {
                            viewModel.attachDraftVoiceNote(voiceNote)
                            navController.navigate(MindBridgeRoutes.NEW_CONCERN) {
                                popUpTo(MindBridgeRoutes.STUDENT_HOME) { inclusive = false }
                            }
                        }
                        else -> {
                            viewModel.attachDraftVoiceNote(voiceNote)
                            navController.popBackStack()
                        }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 9. Teacher Dashboard
        composable(MindBridgeRoutes.TEACHER_DASHBOARD) {
            TeacherDashboardScreen(
                staffName = uiState.currentUser.name,
                conversations = uiState.conversationsForCurrentRole(),
                unreadNotifications = uiState.unreadNotificationCount,
                onConversationClick = { convId ->
                    navController.navigate(MindBridgeRoutes.messagingRoute(convId))
                },
                onNotificationsClick = { navController.navigate(MindBridgeRoutes.NOTIFICATIONS) },
                onSwitchRoleClick = { navController.navigate(MindBridgeRoutes.ROLE_SELECTION) }
            )
        }

        // 10. Counsellor Dashboard
        composable(MindBridgeRoutes.COUNSELLOR_DASHBOARD) {
            CounsellorDashboardScreen(
                staffName = uiState.currentUser.name,
                conversations = uiState.conversationsForCurrentRole(),
                unreadNotifications = uiState.unreadNotificationCount,
                onConversationClick = { convId ->
                    navController.navigate(MindBridgeRoutes.messagingRoute(convId))
                },
                onNotificationsClick = { navController.navigate(MindBridgeRoutes.NOTIFICATIONS) },
                onSwitchRoleClick = { navController.navigate(MindBridgeRoutes.ROLE_SELECTION) }
            )
        }

        // 11. Safeguarding Officer Dashboard
        composable(MindBridgeRoutes.SAFEGUARDING_DASHBOARD) {
            SafeguardingDashboardScreen(
                staffName = uiState.currentUser.name,
                conversations = uiState.conversationsForCurrentRole(),
                unreadNotifications = uiState.unreadNotificationCount,
                onConversationClick = { convId ->
                    navController.navigate(MindBridgeRoutes.messagingRoute(convId))
                },
                onNotificationsClick = { navController.navigate(MindBridgeRoutes.NOTIFICATIONS) },
                onSwitchRoleClick = { navController.navigate(MindBridgeRoutes.ROLE_SELECTION) }
            )
        }

        // 12. Notification Screen
        composable(MindBridgeRoutes.NOTIFICATIONS) {
            NotificationsScreen(
                roleLabel = uiState.activeRole.displayName,
                notifications = uiState.notificationsForCurrentRole(),
                onNotificationClick = { notif ->
                    viewModel.markNotificationRead(notif.id)
                    navController.navigate(MindBridgeRoutes.messagingRoute(notif.conversationId))
                },
                onMarkAllRead = viewModel::markAllNotificationsRead,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
