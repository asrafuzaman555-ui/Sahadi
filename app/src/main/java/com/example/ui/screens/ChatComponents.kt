package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.MessageType
import com.example.model.ReceiptStatus
import com.example.ui.components.ContactAvatar
import com.example.ui.components.ReadReceiptIcon
import com.example.ui.theme.LocalVerveColors
import com.example.ui.theme.VerveDangerRed
import com.example.ui.theme.VerveEmeraldBright

@Composable
fun ChatTopBar(
    chat: ChatThread,
    isSearchOpen: Boolean,
    searchQuery: String,
    onSearchToggle: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onHeaderClick: () -> Unit,
    onVoiceCall: () -> Unit,
    onVideoCall: () -> Unit,
    showOverflow: Boolean,
    onToggleOverflow: (Boolean) -> Unit,
    onViewInfo: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleArchive: () -> Unit,
    onClearChat: () -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onHeaderClick)
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ContactAvatar(
                        initials = chat.initials,
                        palette = chat.palette,
                        size = 40.dp,
                        isOnline = chat.isOnline && !chat.isGroup
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = chat.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                chat.isGroup && chat.members.isNotEmpty() ->
                                    chat.members.joinToString(", ") { it.name.substringBefore(" ") }
                                chat.isOnline -> "online"
                                else -> chat.lastSeenText
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (chat.isOnline) VerveEmeraldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onSearchToggle, modifier = Modifier.testTag("chat_search_toggle")) {
                    Icon(Icons.Filled.Search, contentDescription = "Search in chat")
                }
                IconButton(onClick = onVideoCall, modifier = Modifier.testTag("chat_video_call")) {
                    Icon(Icons.Filled.Videocam, contentDescription = stringResource(R.string.cd_video_call))
                }
                IconButton(onClick = onVoiceCall, modifier = Modifier.testTag("chat_voice_call")) {
                    Icon(Icons.Filled.Call, contentDescription = stringResource(R.string.cd_voice_call))
                }
                Box {
                    IconButton(onClick = { onToggleOverflow(true) }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.cd_more_options))
                    }
                    DropdownMenu(expanded = showOverflow, onDismissRequest = { onToggleOverflow(false) }) {
                        DropdownMenuItem(
                            text = { Text(if (chat.isGroup) "Group info & admins" else "Contact info & safety") },
                            onClick = onViewInfo
                        )
                        DropdownMenuItem(
                            text = { Text(if (chat.isMuted) "Unmute notifications" else "Mute notifications") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null) },
                            onClick = onToggleMute
                        )
                        DropdownMenuItem(
                            text = { Text(if (chat.isArchived) "Unarchive chat" else "Archive chat") },
                            onClick = onToggleArchive
                        )
                        DropdownMenuItem(
                            text = { Text("Clear chat") },
                            onClick = onClearChat
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isSearchOpen) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search messages in ${chat.title}...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = {
                            if (searchQuery.isNotEmpty()) onSearchQueryChange("") else onSearchToggle()
                        }) {
                            Icon(Icons.Filled.Close, contentDescription = "Close search")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatMessageBubble(
    message: ChatMessage,
    showSenderName: Boolean,
    isPlayingVoice: Boolean,
    voiceProgress: Float,
    onPlayVoice: () -> Unit,
    onRetry: () -> Unit,
    onLongPress: () -> Unit,
    onReactionTap: (String) -> Unit
) {
    val verveColors = LocalVerveColors.current
    val bubbleColor = if (message.isFromMe) verveColors.sentBubble else verveColors.receivedBubble
    val textColor = if (message.isFromMe) verveColors.sentBubbleText else verveColors.receivedBubbleText
    val shape = if (message.isFromMe) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    } else {
        RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isFromMe) Alignment.End else Alignment.Start
    ) {
        if (message.type == MessageType.STICKER && !message.isDeleted) {
            Column(
                horizontalAlignment = if (message.isFromMe) Alignment.End else Alignment.Start,
                modifier = Modifier
                    .combinedClickable(onClick = {}, onLongClick = onLongPress)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Text(text = message.text, fontSize = 52.sp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = message.timestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.5.sp
                    )
                    if (message.isFromMe) {
                        ReadReceiptIcon(status = message.receiptStatus, size = 14.dp)
                    }
                }
            }
        } else {
            Surface(
                color = bubbleColor,
                shape = shape,
                tonalElevation = 1.dp,
                shadowElevation = 0.5.dp,
                modifier = Modifier
                    .widthIn(min = 96.dp, max = 305.dp)
                    .combinedClickable(onClick = {}, onLongClick = onLongPress)
                    .testTag("message_bubble_${message.id}")
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    if (message.isForwarded) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Forward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Forwarded",
                                style = MaterialTheme.typography.labelSmall,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                    }

                    if (showSenderName) {
                        Text(
                            text = message.senderName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }

                    if (message.replyToPreview != null && !message.isDeleted) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        ) {
                            Row(modifier = Modifier.padding(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(32.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(VerveEmeraldBright)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = message.replyToSender ?: "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = message.replyToPreview,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (message.isDeleted) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Block,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = message.text,
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        when (message.type) {
                            MessageType.IMAGE, MessageType.VIDEO -> {
                                val hasMedia = message.mediaUri != null || message.mediaDrawableRes != null
                                if (hasMedia) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(190.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    ) {
                                        if (message.mediaUri != null) {
                                            AsyncImage(
                                                model = message.mediaUri,
                                                contentDescription = message.text,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else if (message.mediaDrawableRes != null) {
                                            Image(
                                                painter = painterResource(id = message.mediaDrawableRes),
                                                contentDescription = message.text,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                    }
                                    if (message.text.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                }
                                if (message.text.isNotBlank()) {
                                    Text(text = message.text, style = MaterialTheme.typography.bodyLarge, color = textColor)
                                }
                            }

                            MessageType.VOICE -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(38.dp).clickable(onClick = onPlayVoice)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isPlayingVoice) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                contentDescription = "Play voice note",
                                                tint = Color.White
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().height(24.dp),
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val bars = message.waveformBars.ifEmpty {
                                                listOf(0.4f, 0.8f, 0.6f, 0.9f, 0.5f, 0.7f, 0.4f, 0.85f, 0.6f, 0.35f)
                                            }
                                            bars.forEachIndexed { idx, amp ->
                                                val barFrac = idx.toFloat() / bars.size
                                                val active = isPlayingVoice && barFrac <= voiceProgress
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height((8 + amp * 16).dp)
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(
                                                            if (active) VerveEmeraldBright
                                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                                        )
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "0:${message.voiceDurationSeconds.toString().padStart(2, '0')}" +
                                                if (message.localAudioPath != null) " • Audio saved" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            MessageType.DOCUMENT, MessageType.LOCATION, MessageType.POLL -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = when (message.type) {
                                                MessageType.DOCUMENT -> Icons.Filled.Description
                                                MessageType.LOCATION -> Icons.Filled.LocationOn
                                                else -> Icons.Filled.Poll
                                            },
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = message.attachmentTitle ?: message.text,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = textColor
                                            )
                                            if (!message.attachmentSubtitle.isNullOrBlank()) {
                                                Text(
                                                    text = message.attachmentSubtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            MessageType.TEXT, MessageType.STICKER -> {
                                Text(text = message.text, style = MaterialTheme.typography.bodyLarge, color = textColor)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (message.isPinned) {
                            Icon(
                                imageVector = Icons.Filled.PushPin,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        if (message.isStarred) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Starred",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        if (message.isEdited) {
                            Text(
                                text = "edited",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                        }
                        Text(
                            text = message.timestamp,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.5.sp
                        )
                        if (message.isFromMe) {
                            ReadReceiptIcon(status = message.receiptStatus, size = 14.dp)
                        }
                        if (message.receiptStatus == ReceiptStatus.FAILED) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Retry",
                                tint = VerveDangerRed,
                                modifier = Modifier.size(14.dp).clickable(onClick = onRetry)
                            )
                        }
                    }
                }
            }
        }

        if (message.reactions.isNotEmpty() && !message.isDeleted) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                message.reactions.distinct().forEach { emoji ->
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        modifier = Modifier.clickable { onReactionTap(emoji) }
                    ) {
                        Text(text = emoji, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ChatComposerBar(
    inputText: String,
    onInputTextChange: (String) -> Unit,
    replyingTo: ChatMessage?,
    editingMessage: ChatMessage?,
    onCancelReplyOrEdit: () -> Unit,
    isRecording: Boolean,
    recordingSeconds: Int,
    showEmojiTray: Boolean,
    enterIsSend: Boolean,
    onToggleEmojiTray: () -> Unit,
    onEmojiSelected: (String) -> Unit,
    onStickerSelected: (String) -> Unit,
    onAttachClick: () -> Unit,
    onCameraClick: () -> Unit,
    onSendClick: () -> Unit,
    onStartRecording: () -> Unit,
    onCancelRecording: () -> Unit,
    onSendRecording: () -> Unit
) {
    var trayTab by remember { mutableStateOf(0) } // 0 = Emoji, 1 = Stickers

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        val activeBanner = editingMessage ?: replyingTo
        AnimatedVisibility(visible = activeBanner != null) {
            activeBanner?.let { banner ->
                Surface(
                    shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 10.dp, bottomEnd = 10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(34.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(VerveEmeraldBright)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (editingMessage != null) "Editing message" else banner.senderName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = banner.text.ifBlank { "Media message" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = onCancelReplyOrEdit) {
                            Icon(Icons.Filled.Close, contentDescription = "Cancel", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        if (isRecording) {
            val pulse = rememberInfiniteTransition(label = "recPulse")
            val dotAlpha by pulse.animateFloat(
                initialValue = 0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
                label = "recAlpha"
            )
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(VerveDangerRed.copy(alpha = dotAlpha))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Recording 0:${recordingSeconds.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onCancelRecording) {
                        Text("Cancel", color = VerveDangerRed)
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(onClick = onSendRecording)
                            .testTag("send_voice_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send voice message", tint = Color.White)
                        }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onToggleEmojiTray, modifier = Modifier.testTag("emoji_toggle_button")) {
                            Icon(
                                imageVector = if (showEmojiTray) Icons.Filled.Keyboard else Icons.Filled.EmojiEmotions,
                                contentDescription = stringResource(R.string.cd_emoji_picker),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = onInputTextChange,
                            placeholder = { Text("Message") },
                            maxLines = 4,
                            keyboardOptions = KeyboardOptions(
                                imeAction = if (enterIsSend) ImeAction.Send else ImeAction.Default
                            ),
                            keyboardActions = KeyboardActions(
                                onSend = { if (enterIsSend && inputText.isNotBlank()) onSendClick() }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            modifier = Modifier.weight(1f).testTag("chat_message_input")
                        )
                        IconButton(onClick = onAttachClick, modifier = Modifier.testTag("chat_attach_button")) {
                            Icon(Icons.Filled.AttachFile, contentDescription = stringResource(R.string.cd_attach_file), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (inputText.isEmpty()) {
                            IconButton(onClick = onCameraClick, modifier = Modifier.testTag("chat_camera_button")) {
                                Icon(Icons.Filled.CameraAlt, contentDescription = stringResource(R.string.cd_camera), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .clickable { if (inputText.isNotBlank()) onSendClick() else onStartRecording() }
                        .testTag(if (inputText.isNotBlank()) "send_message_button" else "record_voice_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (inputText.isNotBlank()) Icons.AutoMirrored.Filled.Send else Icons.Filled.Mic,
                            contentDescription = if (inputText.isNotBlank()) stringResource(R.string.cd_send_message) else stringResource(R.string.cd_record_voice),
                            tint = Color.White
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = showEmojiTray && !isRecording) {
            val emojis = listOf(
                "😀", "😂", "🥹", "😍", "🤩", "😎", "🥳", "🤔",
                "👍", "👏", "🙌", "🔥", "❤️", "✨", "🎉", "☕",
                "🏔️", "🌿", "🎧", "📷", "🚀", "💯", "🙏", "✅"
            )
            val stickers = listOf("🌟", "🚀", "💚", "🎯", "🥳", "🫶", "🌈", "🐱")
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = trayTab == 0, onClick = { trayTab = 0 }, label = { Text("Emoji") })
                        FilterChip(selected = trayTab == 1, onClick = { trayTab = 1 }, label = { Text("Stickers") })
                    }
                    if (trayTab == 0) {
                        emojis.chunked(8).forEach { row ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                row.forEach { emoji ->
                                    Text(
                                        text = emoji,
                                        fontSize = 24.sp,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onEmojiSelected(emoji) }
                                            .padding(4.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            stickers.forEach { sticker ->
                                Text(
                                    text = sticker,
                                    fontSize = 30.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onStickerSelected(sticker) }
                                        .padding(6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActionSheetRow(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint)
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = label, style = MaterialTheme.typography.titleMedium, color = tint)
    }
}

@Composable
fun AttachmentGridItem(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(26.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium)
    }
}
