package com.example.model

import androidx.annotation.DrawableRes
import com.example.ui.theme.ThemePreference

enum class HomeTab {
    CHATS, UPDATES, COMMUNITIES, CALLS, SETTINGS
}

enum class ChatFilter(val label: String) {
    ALL("All"),
    UNREAD("Unread"),
    FAVORITES("Favorites"),
    GROUPS("Groups"),
    ARCHIVED("Archived")
}

enum class MessageType {
    TEXT, IMAGE, VIDEO, VOICE, DOCUMENT, LOCATION, POLL, STICKER
}

enum class ReceiptStatus {
    SENDING, SENT, DELIVERED, READ, LOCAL_SAVED, FAILED
}

enum class CallDirection {
    INCOMING, OUTGOING, MISSED
}

enum class FontSizeOption(val label: String, val scale: Float) {
    SMALL("Small", 0.9f),
    MEDIUM("Medium", 1.0f),
    LARGE("Large", 1.14f)
}

enum class WallpaperTint(val label: String) {
    CLASSIC("Classic Sand"),
    MINT("Emerald Mist"),
    OCEAN("Slate Teal"),
    OBSIDIAN("Deep Night")
}

data class AvatarPalette(
    val startColor: Long,
    val endColor: Long
)

data class Contact(
    val id: String,
    val name: String,
    val phone: String,
    val about: String,
    val initials: String,
    val palette: AvatarPalette,
    val isOnline: Boolean = false,
    val lastSeenText: String = "last seen today at 2:15 PM",
    val isVerified: Boolean = false,
    val isBlocked: Boolean = false
)

data class GroupMember(
    val id: String,
    val name: String,
    val role: String, // "Admin", "Moderator", "Member"
    val about: String,
    val initials: String,
    val palette: AvatarPalette
)

data class ChatMessage(
    val id: String,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val isFromMe: Boolean,
    val text: String,
    val timestamp: String,
    val createdAtMs: Long = System.currentTimeMillis(),
    val type: MessageType = MessageType.TEXT,
    val receiptStatus: ReceiptStatus = ReceiptStatus.LOCAL_SAVED,
    val replyToId: String? = null,
    val replyToSender: String? = null,
    val replyToPreview: String? = null,
    @DrawableRes val mediaDrawableRes: Int? = null,
    val mediaUri: String? = null,
    val localAudioPath: String? = null,
    val voiceDurationSeconds: Int = 0,
    val waveformBars: List<Float> = emptyList(),
    val attachmentTitle: String? = null,
    val attachmentSubtitle: String? = null,
    val reactions: List<String> = emptyList(),
    val isStarred: Boolean = false,
    val isForwarded: Boolean = false,
    val isEdited: Boolean = false,
    val isPinned: Boolean = false,
    val isDeleted: Boolean = false
)

data class ChatThread(
    val id: String,
    val title: String,
    val contactId: String?,
    val initials: String,
    val palette: AvatarPalette,
    val isGroup: Boolean = false,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isMuted: Boolean = false,
    val isFavorite: Boolean = false,
    val isOnline: Boolean = false,
    val lastSeenText: String = "",
    val unreadCount: Int = 0,
    val lastMessagePreview: String,
    val lastMessageTime: String,
    val lastReceiptStatus: ReceiptStatus? = null,
    val isTyping: Boolean = false,
    val description: String = "",
    val communityId: String? = null,
    val inviteLink: String? = null,
    val adminOnlyMessages: Boolean = false,
    val members: List<GroupMember> = emptyList()
)

data class StatusItem(
    val id: String,
    val authorId: String,
    val authorName: String,
    val initials: String,
    val palette: AvatarPalette,
    val timestamp: String,
    val createdAtMs: Long = System.currentTimeMillis(),
    val expiresAtMs: Long = System.currentTimeMillis() + 24L * 60L * 60L * 1000L,
    val visibility: String = "My contacts",
    val caption: String,
    val backgroundStart: Long,
    val backgroundEnd: Long,
    @DrawableRes val imageRes: Int? = null,
    val imageUri: String? = null,
    val isViewed: Boolean = false,
    val isMyStatus: Boolean = false,
    val reactions: List<String> = emptyList()
)

data class ChannelItem(
    val id: String,
    val name: String,
    val followersText: String,
    val latestPost: String,
    val time: String,
    val initials: String,
    val palette: AvatarPalette,
    val isFollowing: Boolean = false,
    val unreadCount: Int = 0,
    val isVerified: Boolean = true
)

data class CommunityGroup(
    val chatId: String,
    val name: String,
    val description: String,
    val lastMessage: String,
    val time: String,
    val unreadCount: Int = 0,
    val isAnnouncement: Boolean = false
)

data class Community(
    val id: String,
    val name: String,
    val description: String,
    val memberCount: Int,
    val initials: String,
    val palette: AvatarPalette,
    val groups: List<CommunityGroup>
)

data class CallRecord(
    val id: String,
    val contactId: String,
    val name: String,
    val initials: String,
    val palette: AvatarPalette,
    val timestamp: String,
    val durationText: String,
    val direction: CallDirection,
    val isVideo: Boolean,
    val count: Int = 1
)

data class ActiveCallState(
    val contactId: String,
    val contactName: String,
    val initials: String,
    val palette: AvatarPalette,
    val isVideo: Boolean,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isCameraFront: Boolean = true,
    val isVideoPaused: Boolean = false,
    val isBlurEnabled: Boolean = true,
    val durationSeconds: Int = 0,
    val statusText: String = "Signaling NOT CONFIGURED (Preview)"
)

data class AppNotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val category: String,
    val timeLabel: String,
    val isRead: Boolean = false
)

data class ModerationReport(
    val id: String,
    val targetId: String,
    val targetName: String,
    val targetType: String, // "USER" or "GROUP"
    val reason: String,
    val createdAtLabel: String
)

data class UserSettings(
    val isWorkspaceUnlocked: Boolean = false,
    val isProfileCompleted: Boolean = false,
    val localUserId: String = "local_user_1",
    val displayName: String = "MakeChat User",
    val username: String = "@makechat",
    val about: String = "Connect Simply. Chat Freely.",
    val phone: String = "+8801712345678",
    val countryIso: String = "BD",
    val accountCreatedAt: String = "Dec 16, 2026",
    val profilePhotoUri: String? = null,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val language: String = "English",
    val fontSizeOption: FontSizeOption = FontSizeOption.MEDIUM,
    val wallpaperTint: WallpaperTint = WallpaperTint.CLASSIC,
    val lastSeenVisibility: String = "My contacts",
    val onlineStatusVisibility: String = "Everyone",
    val profilePhotoVisibility: String = "Everyone",
    val aboutVisibility: String = "My contacts",
    val statusVisibility: String = "My contacts",
    val contactDiscoveryEnabled: Boolean = true,
    val unknownMessageRequests: Boolean = true,
    val readReceiptsEnabled: Boolean = true,
    val disappearingTimer: String = "Off",
    val appLockEnabled: Boolean = false,
    val securityNotificationsEnabled: Boolean = true,
    val twoStepEnabled: Boolean = false,
    val passkeyEnabled: Boolean = false,
    val conversationTones: Boolean = true,
    val highPriorityNotifications: Boolean = true,
    val vibrateEnabled: Boolean = true,
    val callRingtone: String = "Emerald Chime",
    val enterIsSend: Boolean = false,
    val mediaVisibility: Boolean = true,
    val autoDownloadWifi: Boolean = true,
    val autoDownloadMobile: Boolean = false,
    val lowDataCalls: Boolean = false
)
