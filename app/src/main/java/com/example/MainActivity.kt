package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.AuthStep
import com.example.i18n.LocalMakeChatStrings
import com.example.i18n.stringsForLanguage
import com.example.ui.components.ContactAvatar
import com.example.ui.screens.ActiveCallScreen
import com.example.ui.screens.BrandIdentityScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CommunityDetailScreen
import com.example.ui.screens.ContactsDiscoveryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MakeChatAuthFlow
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.SettingsDetailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SettingsSection
import com.example.ui.screens.StatusViewerScreen
import com.example.ui.theme.VerveTheme
import com.example.viewmodel.VerveViewModel

object VerveRoutes {
    const val HOME = "home"
    const val CHAT = "chat/{chatId}"
    const val STATUS = "status/{statusId}"
    const val COMMUNITY = "community/{communityId}"
    const val CONTACTS = "contacts"
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"
    const val SETTINGS_DETAIL = "settings/{section}"
    const val BRAND_IDENTITY = "brand_identity"

    fun chat(chatId: String) = "chat/$chatId"
    fun status(statusId: String) = "status/$statusId"
    fun community(communityId: String) = "community/$communityId"
    fun settingsDetail(section: SettingsSection) = "settings/${section.name}"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: VerveViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val makeChatStrings = stringsForLanguage(uiState.userSettings.language)
            val layoutDirection = if (uiState.userSettings.language == "العربية") {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            CompositionLocalProvider(
                LocalMakeChatStrings provides makeChatStrings,
                LocalLayoutDirection provides layoutDirection
            ) {
                VerveTheme(
                    themePreference = uiState.userSettings.themePreference,
                    fontScale = uiState.userSettings.fontSizeOption.scale
                ) {
                    VerveAppContent(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun VerveAppContent(viewModel: VerveViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.authStep != AuthStep.AUTHENTICATED_LOCAL) {
        MakeChatAuthFlow(
            uiState = uiState,
            onNavigateStep = viewModel::navigateAuthStep,
            onSelectCountry = viewModel::selectCountry,
            onPhoneInputChange = viewModel::updatePhoneInput,
            onRequestOtp = viewModel::requestPhoneOtp,
            onOtpChange = viewModel::updateOtpCode,
            onResendOtp = viewModel::resendOtp,
            onSubmitOtp = viewModel::submitOtpVerification,
            onEnterLocalWorkspace = viewModel::enterLocalWorkspace,
            onCompleteProfile = viewModel::completeProfileSetup,
            onSelectLanguage = { lang ->
                viewModel.updateSettings { it.copy(language = lang) }
            }
        )
        return
    }

    val navController = rememberNavController()
    var pendingQuickMediaUri by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = VerveRoutes.HOME,
            enterTransition = { slideInHorizontally { it / 4 } + fadeIn() },
            exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() },
            popExitTransition = { slideOutHorizontally { it / 4 } + fadeOut() }
        ) {
            composable(VerveRoutes.HOME) {
                HomeScreen(
                    uiState = uiState,
                    onSelectTab = viewModel::selectTab,
                    onToggleSearch = viewModel::toggleSearch,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onSelectFilter = viewModel::selectFilter,
                    onOpenChat = { chatId ->
                        viewModel.openChat(chatId)
                        navController.navigate(VerveRoutes.chat(chatId))
                    },
                    onStartChatWithContact = { contact ->
                        val chatId = viewModel.startOrOpenChatWithContact(contact)
                        navController.navigate(VerveRoutes.chat(chatId))
                    },
                    onCreateGroup = { name, selected, desc, adminOnly ->
                        val chatId = viewModel.createNewGroup(name, selected, desc, adminOnly)
                        navController.navigate(VerveRoutes.chat(chatId))
                    },
                    onPinChat = viewModel::togglePinChat,
                    onArchiveChat = viewModel::toggleArchiveChat,
                    onMuteChat = viewModel::toggleMuteChat,
                    onClearChat = viewModel::clearChatMessages,
                    onOpenStatus = { statusId -> navController.navigate(VerveRoutes.status(statusId)) },
                    onAddStatus = viewModel::addMyStatus,
                    onDeleteMyStatus = viewModel::deleteMyStatus,
                    onToggleFollowChannel = viewModel::toggleFollowChannel,
                    onCreateCommunity = viewModel::createCommunity,
                    onOpenCommunityDetail = { communityId -> navController.navigate(VerveRoutes.community(communityId)) },
                    onStartCall = viewModel::startCall,
                    onOpenContactsDiscovery = { navController.navigate(VerveRoutes.CONTACTS) },
                    onOpenNotifications = { navController.navigate(VerveRoutes.NOTIFICATIONS) },
                    onOpenSettings = { navController.navigate(VerveRoutes.SETTINGS) },
                    onOpenSettingsSection = { section -> navController.navigate(VerveRoutes.settingsDetail(section)) },
                    onOpenBrandIdentity = { navController.navigate(VerveRoutes.BRAND_IDENTITY) },
                    onUpdateSettings = viewModel::updateSettings,
                    onShowSnackbar = viewModel::showSnackbar,
                    onClearSnackbar = viewModel::clearSnackbar,
                    onQuickMediaPicked = { uri -> pendingQuickMediaUri = uri }
                )
            }

            composable(
                route = VerveRoutes.CHAT,
                arguments = listOf(navArgument("chatId") { type = NavType.StringType })
            ) { backStackEntry ->
                val chatId = backStackEntry.arguments?.getString("chatId") ?: return@composable
                val chat = uiState.chats.find { it.id == chatId }
                if (chat != null) {
                    ChatScreen(
                        chat = chat,
                        messages = uiState.messagesByChat[chatId].orEmpty(),
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onStartCall = viewModel::startCall,
                        onSendMessage = { text -> viewModel.sendTextMessage(chatId, text) },
                        onSendSticker = { sticker -> viewModel.sendStickerMessage(chatId, sticker) },
                        onSendMedia = { caption, isVideo, uri, drawableRes ->
                            viewModel.sendMediaMessage(chatId, caption, isVideo, uri, drawableRes)
                        },
                        onSendAttachment = { type, title, subtitle ->
                            viewModel.sendAttachmentMessage(chatId, type, title, subtitle)
                        },
                        onStartRecording = viewModel::startVoiceRecording,
                        onCancelRecording = viewModel::cancelVoiceRecording,
                        onSendRecording = { viewModel.sendVoiceRecording(chatId) },
                        onToggleVoicePlayback = viewModel::toggleVoicePlayback,
                        onSetReply = viewModel::setReplyMessage,
                        onSetEdit = viewModel::setEditingMessage,
                        onForwardMessage = viewModel::forwardMessage,
                        onDeleteMessage = { msgId, forEveryone ->
                            viewModel.deleteMessage(chatId, msgId, forEveryone)
                        },
                        onToggleReaction = { msgId, emoji ->
                            viewModel.toggleMessageReaction(chatId, msgId, emoji)
                        },
                        onToggleStar = { msgId -> viewModel.toggleStarMessage(chatId, msgId) },
                        onTogglePinMessage = { msgId -> viewModel.togglePinMessage(chatId, msgId) },
                        onRetryMessage = { msg -> viewModel.retryMessage(chatId, msg) },
                        onToggleMute = { viewModel.toggleMuteChat(chatId) },
                        onToggleArchive = { viewModel.toggleArchiveChat(chatId) },
                        onClearChat = { viewModel.clearChatMessages(chatId) },
                        onToggleGroupMemberAdmin = { memberId -> viewModel.toggleGroupMemberAdmin(chatId, memberId) },
                        onRemoveGroupMember = { memberId -> viewModel.removeGroupMember(chatId, memberId) },
                        onAddGroupMember = { contact -> viewModel.addGroupMember(chatId, contact) },
                        onLeaveGroup = { viewModel.leaveGroup(chatId) },
                        onToggleBlockContact = viewModel::toggleBlockContact,
                        onReportChatTarget = { reason ->
                            viewModel.reportTarget(
                                targetId = chat.contactId ?: chat.id,
                                targetName = chat.title,
                                targetType = if (chat.isGroup) "GROUP" else "USER",
                                reason = reason
                            )
                        },
                        onShowSnackbar = viewModel::showSnackbar,
                        onClearSnackbar = viewModel::clearSnackbar
                    )
                }
            }

            composable(
                route = VerveRoutes.STATUS,
                arguments = listOf(navArgument("statusId") { type = NavType.StringType })
            ) { backStackEntry ->
                val statusId = backStackEntry.arguments?.getString("statusId") ?: return@composable
                val allStatuses = uiState.myStatuses + uiState.statuses
                StatusViewerScreen(
                    statuses = allStatuses,
                    initialStatusId = statusId,
                    onMarkViewed = viewModel::markStatusViewed,
                    onReplyStatus = { status, reply -> viewModel.replyToStatus(status, reply) },
                    onDeleteStatus = viewModel::deleteMyStatus,
                    onClose = { navController.popBackStack() }
                )
            }

            composable(
                route = VerveRoutes.COMMUNITY,
                arguments = listOf(navArgument("communityId") { type = NavType.StringType })
            ) { backStackEntry ->
                val communityId = backStackEntry.arguments?.getString("communityId") ?: return@composable
                val community = uiState.communities.find { it.id == communityId }
                if (community != null) {
                    CommunityDetailScreen(
                        community = community,
                        onBack = { navController.popBackStack() },
                        onOpenGroupChat = { chatId ->
                            viewModel.openChat(chatId)
                            navController.navigate(VerveRoutes.chat(chatId))
                        },
                        onInviteMember = {
                            viewModel.showSnackbar("Community invite link copied")
                            navController.popBackStack()
                        },
                        onLeaveCommunity = {
                            viewModel.leaveCommunity(communityId)
                            navController.popBackStack()
                        }
                    )
                }
            }

            composable(VerveRoutes.CONTACTS) {
                ContactsDiscoveryScreen(
                    contacts = uiState.contacts,
                    onBack = { navController.popBackStack() },
                    onSyncDeviceContacts = viewModel::syncDeviceContacts,
                    onAddManualContact = viewModel::addManualContact,
                    onStartChat = { contact ->
                        val chatId = viewModel.startOrOpenChatWithContact(contact)
                        navController.navigate(VerveRoutes.chat(chatId))
                    },
                    onStartCall = viewModel::startCall,
                    onToggleBlock = viewModel::toggleBlockContact,
                    onReportContact = { contact, reason ->
                        viewModel.reportTarget(contact.id, contact.name, "USER", reason)
                    }
                )
            }

            composable(VerveRoutes.NOTIFICATIONS) {
                NotificationsScreen(
                    notifications = uiState.notifications,
                    onBack = { navController.popBackStack() },
                    onMarkAllRead = viewModel::markAllNotificationsRead,
                    onTriggerLocalTestNotification = viewModel::triggerLocalTestNotification
                )
            }

            composable(VerveRoutes.SETTINGS) {
                SettingsScreen(
                    userSettings = uiState.userSettings,
                    showBackButton = true,
                    onBack = { navController.popBackStack() },
                    onOpenSection = { section -> navController.navigate(VerveRoutes.settingsDetail(section)) },
                    onOpenBrandIdentity = { navController.navigate(VerveRoutes.BRAND_IDENTITY) },
                    onUpdateSettings = viewModel::updateSettings
                )
            }

            composable(VerveRoutes.BRAND_IDENTITY) {
                BrandIdentityScreen(onBack = { navController.popBackStack() })
            }

            composable(
                route = VerveRoutes.SETTINGS_DETAIL,
                arguments = listOf(navArgument("section") { type = NavType.StringType })
            ) { backStackEntry ->
                val rawSection = backStackEntry.arguments?.getString("section")
                val section = runCatching { SettingsSection.valueOf(rawSection ?: "") }
                    .getOrDefault(SettingsSection.PRIVACY)

                SettingsDetailScreen(
                    section = section,
                    userSettings = uiState.userSettings,
                    cryptoStatus = uiState.cryptoStatus,
                    localStorageBytes = uiState.localStorageBytes,
                    blockedContacts = uiState.blockedContacts,
                    onBack = { navController.popBackStack() },
                    onUpdateSettings = viewModel::updateSettings,
                    onRegenerateKeys = viewModel::regenerateEncryptionKeys,
                    onToggleBlockContact = viewModel::toggleBlockContact,
                    onClearCache = viewModel::clearLocalMediaCache,
                    onTriggerTestNotification = viewModel::triggerLocalTestNotification,
                    onLogout = viewModel::logoutLocalSession,
                    onDeleteAccount = viewModel::deleteAccountAndWipeData
                )
            }
        }

        pendingQuickMediaUri?.let { uriStr ->
            AlertDialog(
                onDismissRequest = { pendingQuickMediaUri = null },
                title = { Text("Send media to...") },
                text = {
                    LazyColumn(modifier = Modifier.height(240.dp)) {
                        items(uiState.chats, key = { "qsend_${it.id}" }) { chat ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.sendMediaMessage(
                                            chatId = chat.id,
                                            caption = "",
                                            isVideo = false,
                                            mediaUri = uriStr
                                        )
                                        pendingQuickMediaUri = null
                                        navController.navigate(VerveRoutes.chat(chat.id))
                                    }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ContactAvatar(initials = chat.initials, palette = chat.palette, size = 38.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(chat.title, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { pendingQuickMediaUri = null }) { Text("Cancel") } }
            )
        }

        AnimatedVisibility(
            visible = uiState.activeCall != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            uiState.activeCall?.let { callState ->
                BackHandler { viewModel.endActiveCall() }
                ActiveCallScreen(
                    callState = callState,
                    onToggleMute = viewModel::toggleCallMute,
                    onToggleSpeaker = viewModel::toggleCallSpeaker,
                    onSwitchToVideo = viewModel::switchToVideoCall,
                    onToggleCamera = viewModel::toggleCallCamera,
                    onToggleVideoPaused = viewModel::toggleCallVideoPaused,
                    onToggleBlur = viewModel::toggleCallBlur,
                    onEndCall = viewModel::endActiveCall
                )
            }
        }
    }
}
