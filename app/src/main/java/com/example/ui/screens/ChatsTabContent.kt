package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ChatFilter
import com.example.model.ChatThread
import com.example.ui.components.ContactAvatar
import com.example.ui.components.EmptyIllustrationCard
import com.example.ui.components.ReadReceiptIcon
import com.example.ui.theme.LocalVerveColors

@Composable
fun ChatsTabContent(
    chats: List<ChatThread>,
    activeFilter: ChatFilter,
    searchQuery: String,
    onSelectFilter: (ChatFilter) -> Unit,
    onChatClick: (String) -> Unit,
    onPinChat: (String) -> Unit,
    onArchiveChat: (String) -> Unit,
    onMuteChat: (String) -> Unit,
    onClearChat: (String) -> Unit,
    onNewChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val verveColors = LocalVerveColors.current
    val filteredChats = remember(chats, activeFilter, searchQuery) {
        chats
            .filter { chat ->
                val matchesFilter = when (activeFilter) {
                    ChatFilter.ALL -> !chat.isArchived
                    ChatFilter.UNREAD -> !chat.isArchived && chat.unreadCount > 0
                    ChatFilter.FAVORITES -> !chat.isArchived && chat.isFavorite
                    ChatFilter.GROUPS -> !chat.isArchived && chat.isGroup
                    ChatFilter.ARCHIVED -> chat.isArchived
                }
                val q = searchQuery.trim()
                val matchesSearch = q.isEmpty() ||
                    chat.title.contains(q, ignoreCase = true) ||
                    chat.lastMessagePreview.contains(q, ignoreCase = true)
                matchesFilter && matchesSearch
            }
            .sortedByDescending { it.isPinned }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item(key = "filter_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChatFilter.entries.forEach { filter ->
                    val selected = activeFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectFilter(filter) },
                        label = {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = null,
                        modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (filteredChats.isEmpty()) {
            item(key = "empty_chats") {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    EmptyIllustrationCard(
                        title = if (searchQuery.isNotBlank() || activeFilter != ChatFilter.ALL) {
                            stringResource(R.string.empty_search_title)
                        } else {
                            stringResource(R.string.empty_chats_title)
                        },
                        subtitle = if (searchQuery.isNotBlank() || activeFilter != ChatFilter.ALL) {
                            stringResource(R.string.empty_search_subtitle)
                        } else {
                            stringResource(R.string.empty_chats_subtitle)
                        },
                        actionLabel = if (searchQuery.isNotBlank() || activeFilter != ChatFilter.ALL) {
                            "Show all chats"
                        } else {
                            "Start a new chat"
                        },
                        onActionClick = {
                            if (searchQuery.isNotBlank() || activeFilter != ChatFilter.ALL) {
                                onSelectFilter(ChatFilter.ALL)
                            } else {
                                onNewChatClick()
                            }
                        }
                    )
                }
            }
        } else {
            items(filteredChats, key = { it.id }) { chat ->
                ChatListRow(
                    chat = chat,
                    onClick = { onChatClick(chat.id) },
                    onPin = { onPinChat(chat.id) },
                    onArchive = { onArchiveChat(chat.id) },
                    onMute = { onMuteChat(chat.id) },
                    onClear = { onClearChat(chat.id) }
                )
            }

            item(key = "e2ee_footer") {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    color = verveColors.subtleDivider
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp, horizontal = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Local Workspace • Saved on device (Cloud E2EE sync NOT CONFIGURED)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatListRow(
    chat: ChatThread,
    onClick: () -> Unit,
    onPin: () -> Unit,
    onArchive: () -> Unit,
    onMute: () -> Unit,
    onClear: () -> Unit
) {
    val verveColors = LocalVerveColors.current
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = { showMenu = true }
            )
            .testTag("chat_row_${chat.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ContactAvatar(
                initials = chat.initials,
                palette = chat.palette,
                size = 54.dp,
                isOnline = chat.isOnline && !chat.isGroup
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = chat.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = chat.lastMessageTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (chat.unreadCount > 0) {
                            verveColors.unreadBadge
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = if (chat.unreadCount > 0) FontWeight.SemiBold else FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (chat.lastReceiptStatus != null && chat.unreadCount == 0) {
                        ReadReceiptIcon(
                            status = chat.lastReceiptStatus,
                            size = 16.dp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    Text(
                        text = if (chat.isTyping) "typing..." else chat.lastMessagePreview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (chat.isTyping) {
                            verveColors.unreadBadge
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (chat.isMuted) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = "Muted",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        if (chat.isPinned) {
                            Icon(
                                imageVector = Icons.Filled.PushPin,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        if (chat.unreadCount > 0) {
                            Surface(
                                color = verveColors.unreadBadge,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = chat.unreadCount.toString(),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text(if (chat.isPinned) "Unpin chat" else "Pin chat") },
                leadingIcon = { Icon(Icons.Filled.PushPin, contentDescription = null) },
                onClick = {
                    showMenu = false
                    onPin()
                }
            )
            DropdownMenuItem(
                text = { Text(if (chat.isArchived) "Unarchive chat" else "Archive chat") },
                leadingIcon = { Icon(Icons.Filled.Archive, contentDescription = null) },
                onClick = {
                    showMenu = false
                    onArchive()
                }
            )
            DropdownMenuItem(
                text = { Text(if (chat.isMuted) "Unmute notifications" else "Mute notifications") },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null) },
                onClick = {
                    showMenu = false
                    onMute()
                }
            )
            DropdownMenuItem(
                text = { Text("Clear messages") },
                leadingIcon = { Icon(Icons.Filled.DeleteSweep, contentDescription = null) },
                onClick = {
                    showMenu = false
                    onClear()
                }
            )
        }
    }
}
