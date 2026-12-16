package com.example.ui.screens

import android.Manifest
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AvatarPalette
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.Contact
import com.example.model.MessageType
import com.example.model.WallpaperTint
import com.example.ui.components.ContactAvatar
import com.example.ui.components.EmptyIllustrationCard
import com.example.ui.theme.LocalVerveColors
import com.example.ui.theme.ThemePreference
import com.example.ui.theme.VerveDangerRed
import com.example.ui.theme.VerveEmeraldBright
import com.example.viewmodel.VerveUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    chat: ChatThread,
    messages: List<ChatMessage>,
    uiState: VerveUiState,
    onBack: () -> Unit,
    onStartCall: (String, String, String, AvatarPalette, Boolean) -> Unit,
    onSendMessage: (String) -> Unit,
    onSendSticker: (String) -> Unit,
    onSendMedia: (caption: String, isVideo: Boolean, uri: String?, drawableRes: Int?) -> Unit,
    onSendAttachment: (MessageType, String, String) -> Unit,
    onStartRecording: () -> Unit,
    onCancelRecording: () -> Unit,
    onSendRecording: () -> Unit,
    onToggleVoicePlayback: (String, Int, String?) -> Unit,
    onSetReply: (ChatMessage?) -> Unit,
    onSetEdit: (ChatMessage?) -> Unit,
    onForwardMessage: (ChatMessage, String) -> Unit,
    onDeleteMessage: (String, Boolean) -> Unit,
    onToggleReaction: (String, String) -> Unit,
    onToggleStar: (String) -> Unit,
    onTogglePinMessage: (String) -> Unit,
    onRetryMessage: (ChatMessage) -> Unit,
    onToggleMute: () -> Unit,
    onToggleArchive: () -> Unit,
    onClearChat: () -> Unit,
    onToggleGroupMemberAdmin: (String) -> Unit,
    onRemoveGroupMember: (String) -> Unit,
    onAddGroupMember: (Contact) -> Unit,
    onLeaveGroup: () -> Unit,
    onToggleBlockContact: (String) -> Unit,
    onReportChatTarget: (String) -> Unit,
    onShowSnackbar: (String) -> Unit,
    onClearSnackbar: () -> Unit
) {
    val context = LocalContext.current
    val verveColors = LocalVerveColors.current
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var inputText by remember { mutableStateOf("") }
    var showEmojiTray by remember { mutableStateOf(false) }
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var isSearchOpen by remember { mutableStateOf(false) }
    var chatSearchQuery by remember { mutableStateOf("") }
    var selectedMessageForAction by remember { mutableStateOf<ChatMessage?>(null) }
    var messageToForward by remember { mutableStateOf<ChatMessage?>(null) }
    var messageToDelete by remember { mutableStateOf<ChatMessage?>(null) }
    var showGroupOrContactInfo by remember { mutableStateOf(false) }
    var showAddGroupMemberDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var pendingMediaPreview by remember { mutableStateOf<Pair<String?, Int?>?>(null) }
    var mediaCaption by remember { mutableStateOf("") }

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            mediaCaption = ""
            pendingMediaPreview = uri.toString() to null
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            var fileName = "Document"
            var sizeLabel = "Local file"
            runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0) fileName = cursor.getString(nameIdx) ?: fileName
                        if (sizeIdx >= 0) {
                            val bytes = cursor.getLong(sizeIdx)
                            sizeLabel = "${(bytes / 1024L).coerceAtLeast(1L)} KB • Picked document"
                        }
                    }
                }
            }
            onSendAttachment(MessageType.DOCUMENT, fileName, sizeLabel)
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onStartRecording()
    }

    val visibleMessages = remember(messages, chatSearchQuery) {
        val q = chatSearchQuery.trim()
        if (q.isEmpty()) messages
        else messages.filter { it.text.contains(q, ignoreCase = true) || (it.attachmentTitle?.contains(q, ignoreCase = true) == true) }
    }

    val pinnedMessage = remember(messages) { messages.lastOrNull { it.isPinned && !it.isDeleted } }

    val isScrolledUp by remember(visibleMessages.size) {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            visibleMessages.size > 4 && lastVisible < visibleMessages.lastIndex
        }
    }

    LaunchedEffect(uiState.editingMessage?.id) {
        uiState.editingMessage?.let { inputText = it.text }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty() && chatSearchQuery.isBlank()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearSnackbar()
        }
    }

    val darkActive = when (uiState.userSettings.themePreference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }

    val canvasBackground = when (uiState.userSettings.wallpaperTint) {
        WallpaperTint.CLASSIC -> verveColors.chatCanvas
        WallpaperTint.MINT -> if (darkActive) Color(0xFF0A1D18) else Color(0xFFE7F5EE)
        WallpaperTint.OCEAN -> if (darkActive) Color(0xFF0A1922) else Color(0xFFE6F2F6)
        WallpaperTint.OBSIDIAN -> if (darkActive) Color(0xFF060A0D) else Color(0xFFECEFF1)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().imePadding(),
        containerColor = canvasBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            AnimatedVisibility(visible = isScrolledUp) {
                SmallFloatingActionButton(
                    onClick = {
                        scope.launch {
                            if (visibleMessages.isNotEmpty()) {
                                listState.animateScrollToItem(visibleMessages.lastIndex)
                            }
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Scroll to latest")
                }
            }
        },
        topBar = {
            Column {
                ChatTopBar(
                    chat = chat,
                    isSearchOpen = isSearchOpen,
                    searchQuery = chatSearchQuery,
                    onSearchToggle = {
                        isSearchOpen = !isSearchOpen
                        if (!isSearchOpen) chatSearchQuery = ""
                    },
                    onSearchQueryChange = { chatSearchQuery = it },
                    onBack = onBack,
                    onHeaderClick = { showGroupOrContactInfo = true },
                    onVoiceCall = {
                        onStartCall(chat.contactId ?: chat.id, chat.title, chat.initials, chat.palette, false)
                    },
                    onVideoCall = {
                        onStartCall(chat.contactId ?: chat.id, chat.title, chat.initials, chat.palette, true)
                    },
                    showOverflow = showOverflowMenu,
                    onToggleOverflow = { showOverflowMenu = it },
                    onViewInfo = {
                        showOverflowMenu = false
                        showGroupOrContactInfo = true
                    },
                    onToggleMute = {
                        showOverflowMenu = false
                        onToggleMute()
                    },
                    onToggleArchive = {
                        showOverflowMenu = false
                        onToggleArchive()
                    },
                    onClearChat = {
                        showOverflowMenu = false
                        onClearChat()
                    }
                )
                pinnedMessage?.let { pinned ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val idx = visibleMessages.indexOfFirst { it.id == pinned.id }
                                if (idx >= 0) scope.launch { listState.animateScrollToItem(idx) }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.PushPin, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Pinned: ${pinned.text}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { onTogglePinMessage(pinned.id) }) {
                                Text("Unpin", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            ChatComposerBar(
                inputText = inputText,
                onInputTextChange = { inputText = it },
                replyingTo = uiState.replyingToMessage,
                editingMessage = uiState.editingMessage,
                onCancelReplyOrEdit = {
                    onSetReply(null)
                    onSetEdit(null)
                    if (uiState.editingMessage != null) inputText = ""
                },
                isRecording = uiState.isRecordingVoice,
                recordingSeconds = uiState.recordingSeconds,
                showEmojiTray = showEmojiTray,
                enterIsSend = uiState.userSettings.enterIsSend,
                onToggleEmojiTray = { showEmojiTray = !showEmojiTray },
                onEmojiSelected = { inputText += it },
                onStickerSelected = { sticker ->
                    showEmojiTray = false
                    onSendSticker(sticker)
                },
                onAttachClick = { showAttachmentSheet = true },
                onCameraClick = {
                    mediaPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                    )
                },
                onSendClick = {
                    onSendMessage(inputText)
                    inputText = ""
                },
                onStartRecording = {
                    recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                onCancelRecording = onCancelRecording,
                onSendRecording = onSendRecording
            )
        }
    ) { innerPadding ->
        if (visibleMessages.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                EmptyIllustrationCard(
                    title = if (chatSearchQuery.isNotBlank()) "No matching messages" else "Say hello to ${chat.title}",
                    subtitle = if (chatSearchQuery.isNotBlank()) {
                        "Try another search phrase."
                    } else {
                        "Saved locally on device with Room SQLite. Send a note, photo, or voice message."
                    }
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item(key = "encryption_notice") {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Local Workspace • Device EC P-256 Keys Active (Cloud E2EE Sync NOT CONFIGURED)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                items(visibleMessages, key = { it.id }) { msg ->
                    ChatMessageBubble(
                        message = msg,
                        showSenderName = chat.isGroup && !msg.isFromMe,
                        isPlayingVoice = uiState.playingVoiceMessageId == msg.id,
                        voiceProgress = if (uiState.playingVoiceMessageId == msg.id) uiState.voicePlaybackProgress else 0f,
                        onPlayVoice = { onToggleVoicePlayback(msg.id, msg.voiceDurationSeconds, msg.localAudioPath) },
                        onRetry = { onRetryMessage(msg) },
                        onLongPress = { selectedMessageForAction = msg },
                        onReactionTap = { emoji -> onToggleReaction(msg.id, emoji) }
                    )
                }
            }
        }
    }

    selectedMessageForAction?.let { msg ->
        ModalBottomSheet(onDismissRequest = { selectedMessageForAction = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf("❤️", "👍", "😂", "😮", "🙏", "🔥").forEach { emoji ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable {
                                    onToggleReaction(msg.id, emoji)
                                    selectedMessageForAction = null
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(emoji, fontSize = 20.sp) }
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

                ActionSheetRow(icon = Icons.AutoMirrored.Filled.Reply, label = "Reply") {
                    onSetReply(msg)
                    selectedMessageForAction = null
                }
                if (msg.isFromMe && msg.type == MessageType.TEXT && !msg.isDeleted) {
                    ActionSheetRow(icon = Icons.Filled.Edit, label = "Edit message") {
                        onSetEdit(msg)
                        selectedMessageForAction = null
                    }
                }
                ActionSheetRow(icon = Icons.Filled.PushPin, label = if (msg.isPinned) "Unpin message" else "Pin message") {
                    onTogglePinMessage(msg.id)
                    selectedMessageForAction = null
                }
                ActionSheetRow(icon = Icons.AutoMirrored.Filled.Forward, label = "Forward") {
                    messageToForward = msg
                    selectedMessageForAction = null
                }
                if (msg.text.isNotBlank() && !msg.isDeleted) {
                    ActionSheetRow(icon = Icons.Filled.ContentCopy, label = "Copy text") {
                        clipboard.setText(AnnotatedString(msg.text))
                        onShowSnackbar("Copied to clipboard")
                        selectedMessageForAction = null
                    }
                }
                ActionSheetRow(icon = Icons.Filled.Star, label = if (msg.isStarred) "Unstar message" else "Star message") {
                    onToggleStar(msg.id)
                    selectedMessageForAction = null
                }
                ActionSheetRow(icon = Icons.Filled.Delete, label = "Delete", tint = VerveDangerRed) {
                    messageToDelete = msg
                    selectedMessageForAction = null
                }
            }
        }
    }

    messageToForward?.let { msg ->
        AlertDialog(
            onDismissRequest = { messageToForward = null },
            title = { Text("Forward message to...") },
            text = {
                LazyColumn(modifier = Modifier.height(240.dp)) {
                    items(uiState.chats, key = { "fwd_${it.id}" }) { target ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onForwardMessage(msg, target.id)
                                    messageToForward = null
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ContactAvatar(initials = target.initials, palette = target.palette, size = 40.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(target.title, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { messageToForward = null }) { Text("Cancel") } }
        )
    }

    messageToDelete?.let { msg ->
        AlertDialog(
            onDismissRequest = { messageToDelete = null },
            title = { Text("Delete message?") },
            text = { Text("Choose whether to remove this message only for you or mark it deleted for everyone.") },
            confirmButton = {
                if (msg.isFromMe && !msg.isDeleted) {
                    TextButton(onClick = {
                        onDeleteMessage(msg.id, true)
                        messageToDelete = null
                    }) { Text("Delete for everyone", color = VerveDangerRed) }
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { messageToDelete = null }) { Text("Cancel") }
                    TextButton(onClick = {
                        onDeleteMessage(msg.id, false)
                        messageToDelete = null
                    }) { Text("Delete for me") }
                }
            }
        )
    }

    if (showAttachmentSheet) {
        ModalBottomSheet(onDismissRequest = { showAttachmentSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text("Share in chat", style = MaterialTheme.typography.titleLarge)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    AttachmentGridItem(
                        icon = Icons.Filled.PhotoLibrary,
                        label = "Gallery",
                        color = Color(0xFF7C3AED),
                        onClick = {
                            showAttachmentSheet = false
                            mediaPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        }
                    )
                    AttachmentGridItem(
                        icon = Icons.Filled.CameraAlt,
                        label = "Snap",
                        color = Color(0xFFEC4899),
                        onClick = {
                            showAttachmentSheet = false
                            mediaCaption = "Fresh snapshot!"
                            pendingMediaPreview = null to R.drawable.img_status_coffee
                        }
                    )
                    AttachmentGridItem(
                        icon = Icons.Filled.Description,
                        label = "Document",
                        color = Color(0xFF4F46E5),
                        onClick = {
                            showAttachmentSheet = false
                            documentPickerLauncher.launch(arrayOf("*/*"))
                        }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    AttachmentGridItem(
                        icon = Icons.Filled.LocationOn,
                        label = "Location",
                        color = VerveEmeraldBright,
                        onClick = {
                            showAttachmentSheet = false
                            onSendAttachment(MessageType.LOCATION, "Pinned Location", "Dhaka, Bangladesh • Local pin")
                        }
                    )
                    AttachmentGridItem(
                        icon = Icons.Filled.Poll,
                        label = "Poll",
                        color = Color(0xFFF59E0B),
                        onClick = {
                            showAttachmentSheet = false
                            onSendAttachment(MessageType.POLL, "Team sync tomorrow?", "10:00 AM • 3:00 PM")
                        }
                    )
                    Spacer(modifier = Modifier.width(64.dp))
                }
            }
        }
    }

    pendingMediaPreview?.let { (uriStr, drawableRes) ->
        AlertDialog(
            onDismissRequest = { pendingMediaPreview = null },
            title = { Text("Send media") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(16.dp))) {
                        if (uriStr != null) {
                            AsyncImage(model = uriStr, contentDescription = "Selected media", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        } else if (drawableRes != null) {
                            Image(painter = painterResource(id = drawableRes), contentDescription = "Sample photo", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                    }
                    OutlinedTextField(
                        value = mediaCaption,
                        onValueChange = { mediaCaption = it },
                        placeholder = { Text("Add a caption...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSendMedia(mediaCaption, false, uriStr, drawableRes)
                    pendingMediaPreview = null
                }) { Text("Send") }
            },
            dismissButton = { TextButton(onClick = { pendingMediaPreview = null }) { Text("Cancel") } }
        )
    }

    if (showGroupOrContactInfo) {
        val linkedContact = chat.contactId?.let { cid -> uiState.contacts.find { it.id == cid } }
        ModalBottomSheet(onDismissRequest = { showGroupOrContactInfo = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ContactAvatar(initials = chat.initials, palette = chat.palette, size = 76.dp, isOnline = chat.isOnline)
                Spacer(modifier = Modifier.height(12.dp))
                Text(chat.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = chat.description.ifBlank { chat.lastSeenText },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!chat.isGroup && linkedContact != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { onToggleBlockContact(linkedContact.id) }) {
                            Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (linkedContact.isBlocked) "Unblock" else "Block")
                        }
                        OutlinedButton(onClick = {
                            showGroupOrContactInfo = false
                            showReportDialog = true
                        }) {
                            Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Report")
                        }
                    }
                }

                if (chat.isGroup) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${chat.members.size} participants", style = MaterialTheme.typography.titleSmall)
                        TextButton(onClick = { showAddGroupMemberDialog = true }) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add member")
                        }
                    }
                    chat.members.forEach { member ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ContactAvatar(initials = member.initials, palette = member.palette, size = 40.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.name, style = MaterialTheme.typography.titleSmall)
                                Text(member.role, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            if (member.id != "me") {
                                IconButton(onClick = { onToggleGroupMemberAdmin(member.id) }) {
                                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = "Toggle admin")
                                }
                                IconButton(onClick = { onRemoveGroupMember(member.id) }) {
                                    Icon(Icons.Filled.PersonRemove, contentDescription = "Remove member", tint = VerveDangerRed)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = {
                            showGroupOrContactInfo = false
                            showReportDialog = true
                        }) { Text("Report group") }
                        Button(
                            onClick = {
                                showGroupOrContactInfo = false
                                onLeaveGroup()
                                onBack()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VerveDangerRed)
                        ) { Text("Leave group") }
                    }
                }
            }
        }
    }

    if (showAddGroupMemberDialog) {
        val existingIds = chat.members.map { it.id }.toSet()
        val candidates = uiState.contacts.filter { it.id !in existingIds && !it.isBlocked }
        AlertDialog(
            onDismissRequest = { showAddGroupMemberDialog = false },
            title = { Text("Add participant") },
            text = {
                if (candidates.isEmpty()) {
                    Text("All contacts are already in this group.")
                } else {
                    LazyColumn(modifier = Modifier.height(220.dp)) {
                        items(candidates, key = { it.id }) { c ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onAddGroupMember(c)
                                        showAddGroupMemberDialog = false
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ContactAvatar(initials = c.initials, palette = c.palette, size = 38.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(c.name, style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAddGroupMemberDialog = false }) { Text("Close") } }
        )
    }

    if (showReportDialog) {
        var reason by remember { mutableStateOf("Spam or abusive content") }
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report ${chat.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Report saved locally. Server moderation queue is NOT CONFIGURED.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onReportChatTarget(reason)
                    showReportDialog = false
                }) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { showReportDialog = false }) { Text("Cancel") } }
        )
    }
}
