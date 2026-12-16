package com.example.data.local

import com.example.data.VerveSampleData
import com.example.model.AvatarPalette
import com.example.model.CallDirection
import com.example.model.CallRecord
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.Contact
import com.example.model.MessageType
import com.example.model.ModerationReport
import com.example.model.ReceiptStatus
import com.example.model.StatusItem

fun ChatThread.toEntity(updatedAtMs: Long = System.currentTimeMillis()): ChatThreadEntity = ChatThreadEntity(
    id = id,
    title = title,
    contactId = contactId,
    initials = initials,
    startColor = palette.startColor,
    endColor = palette.endColor,
    isGroup = isGroup,
    isPinned = isPinned,
    isArchived = isArchived,
    isMuted = isMuted,
    isFavorite = isFavorite,
    isOnline = isOnline,
    lastSeenText = lastSeenText,
    unreadCount = unreadCount,
    lastMessagePreview = lastMessagePreview,
    lastMessageTime = lastMessageTime,
    lastReceiptStatus = lastReceiptStatus?.name,
    description = description,
    communityId = communityId,
    inviteLink = inviteLink,
    adminOnlyMessages = adminOnlyMessages,
    updatedAtMs = updatedAtMs
)

fun ChatThreadEntity.toDomain(membersLookup: Map<String, ChatThread> = emptyMap()): ChatThread {
    val seedMembers = membersLookup[id]?.members.orEmpty()
    return ChatThread(
        id = id,
        title = title,
        contactId = contactId,
        initials = initials,
        palette = AvatarPalette(startColor, endColor),
        isGroup = isGroup,
        isPinned = isPinned,
        isArchived = isArchived,
        isMuted = isMuted,
        isFavorite = isFavorite,
        isOnline = isOnline,
        lastSeenText = lastSeenText,
        unreadCount = unreadCount,
        lastMessagePreview = lastMessagePreview,
        lastMessageTime = lastMessageTime,
        lastReceiptStatus = lastReceiptStatus?.let { r ->
            ReceiptStatus.entries.firstOrNull { it.name == r }
        },
        description = description,
        communityId = communityId,
        inviteLink = inviteLink,
        adminOnlyMessages = adminOnlyMessages,
        members = seedMembers
    )
}

fun ChatMessage.toEntity(): ChatMessageEntity = ChatMessageEntity(
    id = id,
    chatId = chatId,
    senderId = senderId,
    senderName = senderName,
    isFromMe = isFromMe,
    text = text,
    timestamp = timestamp,
    createdAtMs = createdAtMs,
    type = type.name,
    receiptStatus = receiptStatus.name,
    replyToId = replyToId,
    replyToSender = replyToSender,
    replyToPreview = replyToPreview,
    mediaDrawableRes = mediaDrawableRes,
    mediaUri = mediaUri,
    localAudioPath = localAudioPath,
    voiceDurationSeconds = voiceDurationSeconds,
    waveformCsv = waveformBars.joinToString(","),
    attachmentTitle = attachmentTitle,
    attachmentSubtitle = attachmentSubtitle,
    reactionsCsv = reactions.joinToString("|"),
    isStarred = isStarred,
    isForwarded = isForwarded,
    isEdited = isEdited,
    isPinned = isPinned,
    isDeleted = isDeleted
)

fun ChatMessageEntity.toDomain(): ChatMessage = ChatMessage(
    id = id,
    chatId = chatId,
    senderId = senderId,
    senderName = senderName,
    isFromMe = isFromMe,
    text = text,
    timestamp = timestamp,
    createdAtMs = createdAtMs,
    type = MessageType.entries.firstOrNull { it.name == type } ?: MessageType.TEXT,
    receiptStatus = ReceiptStatus.entries.firstOrNull { it.name == receiptStatus } ?: ReceiptStatus.LOCAL_SAVED,
    replyToId = replyToId,
    replyToSender = replyToSender,
    replyToPreview = replyToPreview,
    mediaDrawableRes = mediaDrawableRes,
    mediaUri = mediaUri,
    localAudioPath = localAudioPath,
    voiceDurationSeconds = voiceDurationSeconds,
    waveformBars = waveformCsv.split(",").mapNotNull { it.toFloatOrNull() },
    attachmentTitle = attachmentTitle,
    attachmentSubtitle = attachmentSubtitle,
    reactions = if (reactionsCsv.isBlank()) emptyList() else reactionsCsv.split("|"),
    isStarred = isStarred,
    isForwarded = isForwarded,
    isEdited = isEdited,
    isPinned = isPinned,
    isDeleted = isDeleted
)

fun Contact.toEntity(): ContactEntity = ContactEntity(
    id = id,
    name = name,
    phone = phone,
    about = about,
    initials = initials,
    startColor = palette.startColor,
    endColor = palette.endColor,
    isOnline = isOnline,
    lastSeenText = lastSeenText,
    isVerified = isVerified,
    isBlocked = isBlocked
)

fun ContactEntity.toDomain(): Contact = Contact(
    id = id,
    name = name,
    phone = phone,
    about = about,
    initials = initials,
    palette = AvatarPalette(startColor, endColor),
    isOnline = isOnline,
    lastSeenText = lastSeenText,
    isVerified = isVerified,
    isBlocked = isBlocked
)

fun StatusItem.toEntity(): StatusEntity = StatusEntity(
    id = id,
    authorId = authorId,
    authorName = authorName,
    initials = initials,
    startColor = palette.startColor,
    endColor = palette.endColor,
    timestamp = timestamp,
    createdAtMs = createdAtMs,
    expiresAtMs = expiresAtMs,
    visibility = visibility,
    caption = caption,
    backgroundStart = backgroundStart,
    backgroundEnd = backgroundEnd,
    imageRes = imageRes,
    imageUri = imageUri,
    isViewed = isViewed,
    isMyStatus = isMyStatus,
    reactionsCsv = reactions.joinToString("|")
)

fun StatusEntity.toDomain(): StatusItem = StatusItem(
    id = id,
    authorId = authorId,
    authorName = authorName,
    initials = initials,
    palette = AvatarPalette(startColor, endColor),
    timestamp = timestamp,
    createdAtMs = createdAtMs,
    expiresAtMs = expiresAtMs,
    visibility = visibility,
    caption = caption,
    backgroundStart = backgroundStart,
    backgroundEnd = backgroundEnd,
    imageRes = imageRes,
    imageUri = imageUri,
    isViewed = isViewed,
    isMyStatus = isMyStatus,
    reactions = if (reactionsCsv.isBlank()) emptyList() else reactionsCsv.split("|")
)

fun CallRecord.toEntity(createdAtMs: Long = System.currentTimeMillis()): CallRecordEntity = CallRecordEntity(
    id = id,
    contactId = contactId,
    name = name,
    initials = initials,
    startColor = palette.startColor,
    endColor = palette.endColor,
    timestamp = timestamp,
    createdAtMs = createdAtMs,
    durationText = durationText,
    direction = direction.name,
    isVideo = isVideo,
    count = count
)

fun CallRecordEntity.toDomain(): CallRecord = CallRecord(
    id = id,
    contactId = contactId,
    name = name,
    initials = initials,
    palette = AvatarPalette(startColor, endColor),
    timestamp = timestamp,
    durationText = durationText,
    direction = CallDirection.entries.firstOrNull { it.name == direction } ?: CallDirection.OUTGOING,
    isVideo = isVideo,
    count = count
)

fun ModerationReportEntity.toDomain(): ModerationReport = ModerationReport(
    id = id,
    targetId = targetId,
    targetName = targetName,
    targetType = targetType,
    reason = reason,
    createdAtLabel = createdAtLabel
)

class MakeChatRepository(private val db: MakeChatDatabase) {
    val dao = db.makeChatDao()

    suspend fun ensureSeededIfEmpty() {
        if (dao.countChats() == 0) {
            val now = System.currentTimeMillis()
            dao.upsertContacts(VerveSampleData.contacts.map { it.toEntity() })
            dao.upsertChats(
                VerveSampleData.initialChats.mapIndexed { idx, chat ->
                    chat.toEntity(updatedAtMs = now - idx * 60_000L)
                }
            )
            val allMsgs = VerveSampleData.initialMessages.values.flatten().mapIndexed { idx, msg ->
                msg.copy(
                    createdAtMs = now - (50 - idx) * 60_000L,
                    receiptStatus = ReceiptStatus.LOCAL_SAVED
                ).toEntity()
            }
            dao.upsertMessages(allMsgs)
            dao.upsertStatuses(
                VerveSampleData.initialStatuses.mapIndexed { idx, status ->
                    status.copy(
                        createdAtMs = now - idx * 3_600_000L,
                        expiresAtMs = now + (24 - idx) * 3_600_000L
                    ).toEntity()
                }
            )
            dao.upsertCalls(
                VerveSampleData.initialCalls.mapIndexed { idx, call ->
                    call.toEntity(createdAtMs = now - idx * 7_200_000L)
                }
            )
        } else {
            dao.pruneExpiredStatuses(System.currentTimeMillis())
        }
    }

    suspend fun wipeAllData() {
        db.wipeAllData()
    }
}
