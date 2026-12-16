package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AvatarPalette
import com.example.model.ReceiptStatus
import com.example.ui.theme.LocalVerveColors
import com.example.ui.theme.MakeChatDarkBackground
import com.example.ui.theme.MakeChatDarkGreen
import com.example.ui.theme.MakeChatPrimaryGreen
import com.example.ui.theme.MakeChatWhite
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.VerveEmeraldBright
import com.example.ui.theme.VerveMintSignal

enum class MakeChatLogoVariant {
    MAIN,
    LIGHT_BACKGROUND,
    DARK_BACKGROUND
}

/**
 * Original MakeChat standalone geometric symbol:
 * A balanced rounded-rectangle speech bubble with a crisp bottom-left tail
 * enclosing an interlocking dual-ribbon geometric "M" monogram.
 */
@Composable
fun MakeChatSymbol(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    tint: Color = MakeChatWhite
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeMain = w * 0.095f
        val strokeInner = w * 0.085f

        // Smooth rounded chat bubble outline with bottom-left geometric speech tail
        val bubblePath = Path().apply {
            val left = w * 0.10f
            val right = w * 0.90f
            val top = h * 0.14f
            val bottom = h * 0.74f
            val r = w * 0.16f

            moveTo(left + r, top)
            lineTo(right - r, top)
            quadraticTo(right, top, right, top + r)
            lineTo(right, bottom - r)
            quadraticTo(right, bottom, right - r, bottom)
            // Tail transition at bottom-left
            lineTo(w * 0.40f, bottom)
            lineTo(w * 0.23f, h * 0.89f)
            quadraticTo(w * 0.20f, h * 0.91f, w * 0.20f, h * 0.86f)
            lineTo(w * 0.20f, bottom)
            quadraticTo(left, bottom, left, bottom - r)
            lineTo(left, top + r)
            quadraticTo(left, top, left + r, top)
            close()
        }

        drawPath(
            path = bubblePath,
            color = tint,
            style = Stroke(
                width = strokeMain,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Outer geometric "M" monogram inside bubble
        val outerM = Path().apply {
            moveTo(w * 0.30f, h * 0.58f)
            lineTo(w * 0.30f, h * 0.32f)
            lineTo(w * 0.50f, h * 0.46f)
            lineTo(w * 0.70f, h * 0.32f)
            lineTo(w * 0.70f, h * 0.58f)
        }
        drawPath(
            path = outerM,
            color = tint,
            style = Stroke(
                width = strokeInner,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Subtle inner secondary chevron creating MakeChat's signature layered "M" ribbon
        val innerChevron = Path().apply {
            moveTo(w * 0.39f, h * 0.58f)
            lineTo(w * 0.50f, h * 0.49f)
            lineTo(w * 0.61f, h * 0.58f)
        }
        drawPath(
            path = innerChevron,
            color = tint,
            style = Stroke(
                width = strokeInner * 0.82f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

/**
 * MakeChat rounded-square green app emblem (used in top bar & launcher icon previews).
 */
@Composable
fun MakeChatLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    useGradient: Boolean = true
) {
    val shape = RoundedCornerShape((size.value * 0.26f).dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                if (useGradient) {
                    Brush.linearGradient(
                        listOf(MakeChatPrimaryGreen, MakeChatDarkGreen)
                    )
                } else {
                    Brush.linearGradient(listOf(MakeChatPrimaryGreen, MakeChatPrimaryGreen))
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        MakeChatSymbol(size = size * 0.72f, tint = MakeChatWhite)
    }
}

/**
 * Complete MakeChat horizontal or stacked lockup supporting Main, Light BG, and Dark BG versions.
 */
@Composable
fun MakeChatBrandLockup(
    modifier: Modifier = Modifier,
    variant: MakeChatLogoVariant = MakeChatLogoVariant.MAIN,
    showTagline: Boolean = false,
    iconSize: Dp = 44.dp
) {
    val wordmarkColor = when (variant) {
        MakeChatLogoVariant.MAIN -> MaterialTheme.colorScheme.onSurface
        MakeChatLogoVariant.LIGHT_BACKGROUND -> MakeChatDarkBackground
        MakeChatLogoVariant.DARK_BACKGROUND -> MakeChatWhite
    }
    val taglineColor = when (variant) {
        MakeChatLogoVariant.MAIN -> MaterialTheme.colorScheme.onSurfaceVariant
        MakeChatLogoVariant.LIGHT_BACKGROUND -> Color(0xFF475B52)
        MakeChatLogoVariant.DARK_BACKGROUND -> Color(0xFFB5CEC2)
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        MakeChatLogoMark(
            size = iconSize,
            useGradient = variant == MakeChatLogoVariant.MAIN
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Make",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = (iconSize.value * 0.52f).sp,
                    letterSpacing = (-0.5).sp,
                    color = wordmarkColor
                )
                Text(
                    text = "Chat",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = (iconSize.value * 0.52f).sp,
                    letterSpacing = (-0.5).sp,
                    color = MakeChatPrimaryGreen
                )
            }
            if (showTagline) {
                Text(
                    text = "Connect Simply. Chat Freely.",
                    style = MaterialTheme.typography.labelMedium,
                    color = taglineColor
                )
            }
        }
    }
}

@Composable
fun VerveBrandLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 30.dp
) {
    MakeChatLogoMark(modifier = modifier, size = size)
}

@Composable
fun ContactAvatar(
    initials: String,
    palette: AvatarPalette,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    photoUri: String? = null,
    isOnline: Boolean = false,
    showStatusRing: Boolean = false,
    statusViewed: Boolean = false,
    isVerified: Boolean = false
) {
    val verveColors = LocalVerveColors.current
    val outerSize = if (showStatusRing) size + 8.dp else size

    Box(
        modifier = modifier.size(outerSize),
        contentAlignment = Alignment.Center
    ) {
        if (showStatusRing) {
            val ringBrush = if (statusViewed) {
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.outline,
                        MaterialTheme.colorScheme.outline
                    )
                )
            } else {
                Brush.linearGradient(listOf(VerveMintSignal, VerveEmeraldBright))
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(width = 2.5.dp, brush = ringBrush, shape = CircleShape)
            )
        }

        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(palette.startColor), Color(palette.endColor))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (!photoUri.isNullOrBlank()) {
                AsyncImage(
                    model = photoUri,
                    contentDescription = initials,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = initials.take(2).uppercase(),
                    color = Color.White,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.35f).sp
                )
            }
        }

        if (isOnline) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.28f).dp.coerceAtLeast(12.dp))
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(verveColors.onlineDot)
            )
        } else if (isVerified) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "Verified",
                tint = VerveEmeraldBright,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(1.dp)
            )
        }
    }
}

@Composable
fun ReadReceiptIcon(
    status: ReceiptStatus,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp
) {
    val verveColors = LocalVerveColors.current
    val (icon, tint) = when (status) {
        ReceiptStatus.SENDING -> Icons.Filled.Schedule to MaterialTheme.colorScheme.onSurfaceVariant
        ReceiptStatus.SENT -> Icons.Filled.Check to MaterialTheme.colorScheme.onSurfaceVariant
        ReceiptStatus.DELIVERED -> Icons.Filled.DoneAll to MaterialTheme.colorScheme.onSurfaceVariant
        ReceiptStatus.READ -> Icons.Filled.DoneAll to verveColors.readReceiptBlue
        ReceiptStatus.LOCAL_SAVED -> Icons.Filled.Check to MaterialTheme.colorScheme.primary
        ReceiptStatus.FAILED -> Icons.Filled.Schedule to MaterialTheme.colorScheme.error
    }
    Icon(
        imageVector = icon,
        contentDescription = status.name,
        tint = tint,
        modifier = modifier.size(size)
    )
}

@Composable
fun ServiceConfigBadge(
    isConfigured: Boolean,
    modifier: Modifier = Modifier,
    configuredLabel: String = "Local Active",
    notConfiguredLabel: String = "NOT CONFIGURED"
) {
    val bg = if (isConfigured) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val fg = if (isConfigured) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }
    androidx.compose.material3.Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = if (isConfigured) configuredLabel else notConfiguredLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun EmptyIllustrationCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_chats),
            contentDescription = title,
            modifier = Modifier
                .size(width = 220.dp, height = 165.dp)
                .clip(RoundedCornerShape(24.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onActionClick,
                shape = RoundedCornerShape(24.dp)
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun VerveShimmerPlaceholder(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmerAlpha"
    )
    val shimmerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(4) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(shimmerColor)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(shimmerColor)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(shimmerColor)
                    )
                }
            }
        }
    }
}
