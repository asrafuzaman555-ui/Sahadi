package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.VerveSampleData
import com.example.model.ChannelItem
import com.example.model.StatusItem
import com.example.model.UserSettings
import com.example.ui.components.ContactAvatar
import com.example.ui.theme.LocalVerveColors
import com.example.ui.theme.VerveEmeraldBright

@Composable
fun UpdatesTabContent(
    userSettings: UserSettings,
    myStatuses: List<StatusItem>,
    statuses: List<StatusItem>,
    channels: List<ChannelItem>,
    searchQuery: String,
    onAddStatusClick: () -> Unit,
    onOpenStatus: (String) -> Unit,
    onDeleteMyStatus: (String) -> Unit,
    onToggleFollowChannel: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val verveColors = LocalVerveColors.current
    val q = searchQuery.trim()
    val filteredStatuses = statuses.filter {
        q.isEmpty() || it.authorName.contains(q, ignoreCase = true) || it.caption.contains(q, ignoreCase = true)
    }
    val recentUpdates = filteredStatuses.filter { !it.isViewed }
    val viewedUpdates = filteredStatuses.filter { it.isViewed }
    val filteredChannels = channels.filter {
        q.isEmpty() || it.name.contains(q, ignoreCase = true) || it.latestPost.contains(q, ignoreCase = true)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item(key = "status_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Status (24h)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Visible to: ${userSettings.statusVisibility}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // My Status Row
        item(key = "my_status_row") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (myStatuses.isNotEmpty()) {
                            onOpenStatus(myStatuses.first().id)
                        } else {
                            onAddStatusClick()
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("my_status_card"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(58.dp)) {
                    ContactAvatar(
                        initials = userSettings.displayName.take(2).uppercase(),
                        palette = VerveSampleData.paletteEmerald,
                        size = 54.dp,
                        photoUri = userSettings.profilePhotoUri,
                        showStatusRing = myStatuses.isNotEmpty(),
                        statusViewed = false
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(VerveEmeraldBright)
                            .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                            .clickable(onClick = onAddStatusClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add My Status",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.my_status),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (myStatuses.isEmpty()) {
                            stringResource(R.string.add_status_subtitle)
                        } else {
                            val hrsLeft = ((myStatuses.first().expiresAtMs - System.currentTimeMillis()) / 3_600_000L).coerceIn(1L, 24L)
                            "${myStatuses.size} update(s) • ${myStatuses.first().timestamp} (${hrsLeft}h left)"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = onAddStatusClick,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.testTag("add_status_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        if (myStatuses.isNotEmpty()) {
            items(myStatuses, key = { "mine_${it.id}" }) { mine ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenStatus(mine.id) }
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "• ${mine.caption.ifBlank { "Photo status" }} (${mine.visibility})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { onDeleteMyStatus(mine.id) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Text("Delete", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Quick horizontal circular status strip
        if (filteredStatuses.isNotEmpty()) {
            item(key = "status_carousel") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredStatuses, key = { "ring_${it.id}" }) { status ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(72.dp)
                                .clickable { onOpenStatus(status.id) }
                                .testTag("status_ring_${status.id}")
                        ) {
                            ContactAvatar(
                                initials = status.initials,
                                palette = status.palette,
                                size = 58.dp,
                                showStatusRing = true,
                                statusViewed = status.isViewed
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = status.authorName.substringBefore(" "),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (recentUpdates.isNotEmpty()) {
            item(key = "recent_header") {
                Text(
                    text = "Recent updates",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            items(recentUpdates, key = { "recent_${it.id}" }) { status ->
                StatusListRow(status = status, onClick = { onOpenStatus(status.id) })
            }
        }

        if (viewedUpdates.isNotEmpty()) {
            item(key = "viewed_header") {
                Text(
                    text = "Viewed updates",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            items(viewedUpdates, key = { "viewed_${it.id}" }) { status ->
                StatusListRow(status = status, onClick = { onOpenStatus(status.id) })
            }
        }

        item(key = "channels_divider") {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = verveColors.subtleDivider)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Channels",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Stay updated on topics you care about",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(filteredChannels, key = { it.id }) { channel ->
            ChannelRow(
                channel = channel,
                onToggleFollow = { onToggleFollowChannel(channel.id) }
            )
        }
    }
}

@Composable
private fun StatusListRow(
    status: StatusItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ContactAvatar(
            initials = status.initials,
            palette = status.palette,
            size = 52.dp,
            showStatusRing = true,
            statusViewed = status.isViewed
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = status.authorName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = status.timestamp,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .size(width = 36.dp, height = 46.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(status.backgroundStart), Color(status.backgroundEnd))
                    )
                )
        )
    }
}

@Composable
private fun ChannelRow(
    channel: ChannelItem,
    onToggleFollow: () -> Unit
) {
    val verveColors = LocalVerveColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ContactAvatar(
            initials = channel.initials,
            palette = channel.palette,
            size = 48.dp,
            isVerified = channel.isVerified
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (channel.isVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = VerveEmeraldBright,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = channel.latestPost,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${channel.followersText} • ${channel.time}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (channel.isFollowing) {
            OutlinedButton(
                onClick = onToggleFollow,
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text("Following", style = MaterialTheme.typography.labelMedium)
            }
        } else {
            FilledTonalButton(
                onClick = onToggleFollow,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text("Follow", style = MaterialTheme.typography.labelMedium)
            }
        }
        if (channel.unreadCount > 0) {
            Spacer(modifier = Modifier.width(6.dp))
            Surface(color = verveColors.unreadBadge, shape = CircleShape) {
                Text(
                    text = channel.unreadCount.toString(),
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}
