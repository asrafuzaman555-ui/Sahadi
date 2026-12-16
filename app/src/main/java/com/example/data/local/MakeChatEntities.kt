package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class ChatThreadEntity(
    @PrimaryKey val id: String,
    val title: String,
    val contactId: String?,
    val initials: String,
    val startColor: Long,
    val endColor: Long,
    val isGroup: Boolean,
    val isPinned: Boolean,
    val isArchived: Boolean,
    val isMuted: Boolean,
    val isFavorite: Boolean,
    val isOnline: Boolean,
    val lastSeenText: String,
    val unreadCount: Int,
    val lastMessagePreview: String,
    val lastMessageTime: String,
    val lastReceiptStatus: String?,
    val description: String,
    val communityId: String?,
    val inviteLink: String?,
    val adminOnlyMessages: Boolean,
    val updatedAtMs: Long
)

@Entity(tableName = "messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val isFromMe: Boolean,
    val text: String,
    val timestamp: String,
    val createdAtMs: Long,
    val type: String,
    val receiptStatus: String,
    val replyToId: String?,
    val replyToSender: String?,
    val replyToPreview: String?,
    val mediaDrawableRes: Int?,
    val mediaUri: String?,
    val localAudioPath: String?,
    val voiceDurationSeconds: Int,
    val waveformCsv: String,
    val attachmentTitle: String?,
    val attachmentSubtitle: String?,
    val reactionsCsv: String,
    val isStarred: Boolean,
    val isForwarded: Boolean,
    val isEdited: Boolean,
    val isPinned: Boolean,
    val isDeleted: Boolean
)

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val about: String,
    val initials: String,
    val startColor: Long,
    val endColor: Long,
    val isOnline: Boolean,
    val lastSeenText: String,
    val isVerified: Boolean,
    val isBlocked: Boolean
)

@Entity(tableName = "statuses")
data class StatusEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val initials: String,
    val startColor: Long,
    val endColor: Long,
    val timestamp: String,
    val createdAtMs: Long,
    val expiresAtMs: Long,
    val visibility: String,
    val caption: String,
    val backgroundStart: Long,
    val backgroundEnd: Long,
    val imageRes: Int?,
    val imageUri: String?,
    val isViewed: Boolean,
    val isMyStatus: Boolean,
    val reactionsCsv: String
)

@Entity(tableName = "calls")
data class CallRecordEntity(
    @PrimaryKey val id: String,
    val contactId: String,
    val name: String,
    val initials: String,
    val startColor: Long,
    val endColor: Long,
    val timestamp: String,
    val createdAtMs: Long,
    val durationText: String,
    val direction: String,
    val isVideo: Boolean,
    val count: Int
)

@Entity(tableName = "reports")
data class ModerationReportEntity(
    @PrimaryKey val id: String,
    val targetId: String,
    val targetName: String,
    val targetType: String,
    val reason: String,
    val createdAtLabel: String
)
