package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.StatusItem
import com.example.ui.components.ContactAvatar
import kotlinx.coroutines.delay

@Composable
fun StatusViewerScreen(
    statuses: List<StatusItem>,
    initialStatusId: String,
    onMarkViewed: (String) -> Unit,
    onReplyStatus: (StatusItem, String) -> Unit,
    onDeleteStatus: ((String) -> Unit)? = null,
    onClose: () -> Unit
) {
    if (statuses.isEmpty()) {
        LaunchedEffect(Unit) { onClose() }
        return
    }

    val startIdx = statuses.indexOfFirst { it.id == initialStatusId }.coerceAtLeast(0)
    var currentIndex by remember { mutableIntStateOf(startIdx.coerceIn(0, statuses.lastIndex)) }
    var progress by remember { mutableFloatStateOf(0f) }
    var isPaused by remember { mutableStateOf(false) }
    var replyText by remember { mutableStateOf("") }

    val safeIndex = currentIndex.coerceIn(0, statuses.lastIndex)
    val currentStatus = statuses[safeIndex]

    LaunchedEffect(currentStatus.id) {
        onMarkViewed(currentStatus.id)
        progress = 0f
    }

    LaunchedEffect(safeIndex, isPaused, replyText) {
        while (true) {
            delay(50)
            if (!isPaused && replyText.isBlank()) {
                progress += 0.01f // ~5 seconds per story
                if (progress >= 1f) {
                    if (safeIndex < statuses.lastIndex) {
                        currentIndex = safeIndex + 1
                        progress = 0f
                    } else {
                        onClose()
                        break
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(currentStatus.backgroundStart),
                        Color(currentStatus.backgroundEnd)
                    )
                )
            )
            .imePadding()
    ) {
        // Optional Media Layer
        if (currentStatus.imageUri != null) {
            AsyncImage(
                model = currentStatus.imageUri,
                contentDescription = currentStatus.caption,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else if (currentStatus.imageRes != null) {
            Image(
                painter = painterResource(id = currentStatus.imageRes),
                contentDescription = currentStatus.caption,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        // Top & Bottom scrims for legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.55f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.7f)
                        )
                    )
                )
        )

        // Tap left / right zones to navigate stories, long-press to pause
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight()
                    .pointerInput(safeIndex) {
                        detectTapGestures(
                            onPress = {
                                isPaused = true
                                tryAwaitRelease()
                                isPaused = false
                            },
                            onTap = {
                                if (safeIndex > 0) {
                                    currentIndex = safeIndex - 1
                                    progress = 0f
                                } else {
                                    progress = 0f
                                }
                            }
                        )
                    }
            )
            Box(
                modifier = Modifier
                    .weight(0.65f)
                    .fillMaxHeight()
                    .pointerInput(safeIndex) {
                        detectTapGestures(
                            onPress = {
                                isPaused = true
                                tryAwaitRelease()
                                isPaused = false
                            },
                            onTap = {
                                if (safeIndex < statuses.lastIndex) {
                                    currentIndex = safeIndex + 1
                                    progress = 0f
                                } else {
                                    onClose()
                                }
                            }
                        )
                    }
            )
        }

        // Text-only status centered message when no image
        if (currentStatus.imageRes == null && currentStatus.imageUri == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = currentStatus.caption,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Top Progress Bars + Author Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                statuses.forEachIndexed { idx, _ ->
                    val segProgress = when {
                        idx < safeIndex -> 1f
                        idx == safeIndex -> progress
                        else -> 0f
                    }
                    LinearProgressIndicator(
                        progress = { segProgress },
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.35f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ContactAvatar(
                    initials = currentStatus.initials,
                    palette = currentStatus.palette,
                    size = 40.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentStatus.authorName,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "${currentStatus.timestamp} • ${currentStatus.visibility}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                if (currentStatus.isMyStatus && onDeleteStatus != null) {
                    IconButton(
                        onClick = {
                            onDeleteStatus(currentStatus.id)
                            if (statuses.size <= 1) onClose()
                        },
                        modifier = Modifier.testTag("delete_status_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete status",
                            tint = Color.White
                        )
                    }
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_status_viewer")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close status viewer",
                        tint = Color.White
                    )
                }
            }
        }

        // Bottom Caption + Reply Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if ((currentStatus.imageRes != null || currentStatus.imageUri != null) &&
                currentStatus.caption.isNotBlank()
            ) {
                Text(
                    text = currentStatus.caption,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!currentStatus.isMyStatus) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("🔥", "❤️", "👏", "😂").forEach { emoji ->
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.18f),
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .size(40.dp)
                                .clickable {
                                    onReplyStatus(currentStatus, emoji)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(emoji, fontSize = 18.sp)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        placeholder = {
                            Text(
                                "Reply to ${currentStatus.authorName.substringBefore(" ")}...",
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(26.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.White.copy(alpha = 0.7f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                            focusedContainerColor = Color.Black.copy(alpha = 0.35f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    if (replyText.isNotBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF00A884),
                            modifier = Modifier
                                .size(48.dp)
                                .clickable {
                                    onReplyStatus(currentStatus, replyText)
                                    replyText = ""
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send status reply",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
