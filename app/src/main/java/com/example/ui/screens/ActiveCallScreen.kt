package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ActiveCallState
import com.example.ui.components.ContactAvatar
import com.example.ui.theme.VerveDangerRed
import com.example.ui.theme.VerveEmeraldBright

@Composable
fun ActiveCallScreen(
    callState: ActiveCallState,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onSwitchToVideo: () -> Unit,
    onToggleCamera: () -> Unit,
    onToggleVideoPaused: () -> Unit,
    onToggleBlur: () -> Unit,
    onEndCall: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "callPulse")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
        label = "ringScale"
    )

    val mins = callState.durationSeconds / 60
    val secs = callState.durationSeconds % 60
    val timerText = "Local Preview ${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (callState.isVideo) {
                    Brush.verticalGradient(
                        listOf(Color(0xFF0A231E), Color(0xFF102A33), Color(0xFF061116))
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(Color(0xFF0A2E25), Color(0xFF0B1C22), Color(0xFF071014))
                    )
                }
            )
    ) {
        // Top Header: Honest WebRTC/Signaling status + Video Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = callState.statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.84f)
                )
            }

            if (callState.isVideo) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = callState.contactName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = timerText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = VerveEmeraldBright,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CallPillIcon(
                            icon = Icons.Filled.AutoFixHigh,
                            active = callState.isBlurEnabled,
                            label = "Background blur",
                            onClick = onToggleBlur
                        )
                        CallPillIcon(
                            icon = Icons.Filled.FlipCameraAndroid,
                            active = false,
                            label = "Flip camera",
                            onClick = onToggleCamera
                        )
                    }
                }
            }
        }

        // Center Stage
        if (callState.isVideo) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ContactAvatar(
                        initials = callState.initials,
                        palette = callState.palette,
                        size = 128.dp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Black.copy(alpha = 0.45f)
                    ) {
                        Text(
                            text = "Video Signaling NOT CONFIGURED (Preview)",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.90f),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Local Self-View PiP Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF1A2B32),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(end = 18.dp, bottom = 128.dp)
                    .size(width = 104.dp, height = 146.dp)
                    .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0E4D3E), Color(0xFF172B36))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (callState.isVideoPaused) {
                        Icon(
                            imageVector = Icons.Filled.VideocamOff,
                            contentDescription = "Camera paused",
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(32.dp)
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Self view",
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (callState.isCameraFront) "Front" else "Rear",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        } else {
            // Voice Call Centerpiece with Pulsing Rings
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(164.dp)
                            .scale(ringScale)
                            .clip(CircleShape)
                            .background(VerveEmeraldBright.copy(alpha = 0.14f))
                    )
                    Box(
                        modifier = Modifier
                            .size(136.dp)
                            .clip(CircleShape)
                            .background(VerveEmeraldBright.copy(alpha = 0.22f))
                    )
                    ContactAvatar(
                        initials = callState.initials,
                        palette = callState.palette,
                        size = 112.dp
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = callState.contactName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = timerText,
                    style = MaterialTheme.typography.titleMedium,
                    color = VerveEmeraldBright
                )
            }
        }

        // Bottom Frosted Control Deck
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = Color(0xFF1A272D).copy(alpha = 0.92f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (callState.isVideo) {
                    CallControlButton(
                        icon = if (callState.isVideoPaused) Icons.Filled.VideocamOff else Icons.Filled.Videocam,
                        label = if (callState.isVideoPaused) "Cam Off" else "Video",
                        active = callState.isVideoPaused,
                        onClick = onToggleVideoPaused
                    )
                    CallControlButton(
                        icon = Icons.Filled.FlipCameraAndroid,
                        label = "Flip",
                        active = false,
                        onClick = onToggleCamera
                    )
                } else {
                    CallControlButton(
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        label = "Speaker",
                        active = callState.isSpeakerOn,
                        onClick = onToggleSpeaker
                    )
                    CallControlButton(
                        icon = Icons.Filled.Videocam,
                        label = "Video",
                        active = false,
                        onClick = onSwitchToVideo
                    )
                }

                CallControlButton(
                    icon = if (callState.isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                    label = if (callState.isMuted) "Muted" else "Mute",
                    active = callState.isMuted,
                    onClick = onToggleMute
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(VerveDangerRed)
                            .clickable(onClick = onEndCall)
                            .testTag("end_call_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CallEnd,
                            contentDescription = "End call",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("End", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun CallPillIcon(
    icon: ImageVector,
    active: Boolean,
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(if (active) VerveEmeraldBright else Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun CallControlButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (active) Color.White else Color.White.copy(alpha = 0.14f))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color(0xFF111B21) else Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.86f)
        )
    }
}
