package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class VerveSemanticColors(
    val sentBubble: Color,
    val receivedBubble: Color,
    val sentBubbleText: Color,
    val receivedBubbleText: Color,
    val chatCanvas: Color,
    val readReceiptBlue: Color,
    val unreadBadge: Color,
    val onlineDot: Color,
    val missedCallRed: Color,
    val subtleDivider: Color,
    val brandBannerStart: Color,
    val brandBannerEnd: Color
)

val LocalVerveColors = staticCompositionLocalOf {
    VerveSemanticColors(
        sentBubble = LightSentBubble,
        receivedBubble = LightReceivedBubble,
        sentBubbleText = LightOnSurface,
        receivedBubbleText = LightOnSurface,
        chatCanvas = LightChatCanvas,
        readReceiptBlue = VerveReadBlue,
        unreadBadge = MakeChatPrimaryGreen,
        onlineDot = VerveMintSignal,
        missedCallRed = VerveDangerRed,
        subtleDivider = LightOutline,
        brandBannerStart = MakeChatDarkGreen,
        brandBannerEnd = MakeChatPrimaryGreen
    )
}

private val LightVervePalette = VerveSemanticColors(
    sentBubble = LightSentBubble,
    receivedBubble = LightReceivedBubble,
    sentBubbleText = LightOnSurface,
    receivedBubbleText = LightOnSurface,
    chatCanvas = LightChatCanvas,
    readReceiptBlue = VerveReadBlue,
    unreadBadge = MakeChatPrimaryGreen,
    onlineDot = VerveMintSignal,
    missedCallRed = VerveDangerRed,
    subtleDivider = Color(0xFFE0ECE5),
    brandBannerStart = MakeChatDarkGreen,
    brandBannerEnd = MakeChatPrimaryGreen
)

private val DarkVervePalette = VerveSemanticColors(
    sentBubble = DarkSentBubble,
    receivedBubble = DarkReceivedBubble,
    sentBubbleText = MakeChatWhite,
    receivedBubbleText = DarkOnSurface,
    chatCanvas = DarkChatCanvas,
    readReceiptBlue = VerveReadBlue,
    unreadBadge = MakeChatPrimaryGreen,
    onlineDot = VerveMintSignal,
    missedCallRed = Color(0xFFFF6B6B),
    subtleDivider = Color(0xFF21342C),
    brandBannerStart = Color(0xFF0A3D29),
    brandBannerEnd = MakeChatDarkGreen
)

private val LightColorScheme = lightColorScheme(
    primary = MakeChatPrimaryGreen,
    onPrimary = MakeChatWhite,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = MakeChatDarkGreen,
    onSecondary = MakeChatWhite,
    secondaryContainer = Color(0xFFD6F3E4),
    onSecondaryContainer = Color(0xFF06442A),
    tertiary = MakeChatPrimaryGreen,
    onTertiary = MakeChatWhite,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = Color(0xFFE3EFE8),
    outline = LightOutline,
    error = VerveDangerRed,
    onError = MakeChatWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = MakeChatPrimaryGreen,
    onPrimary = MakeChatWhite,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = MakeChatLightGreen,
    onSecondary = MakeChatDarkBackground,
    secondaryContainer = Color(0xFF18382B),
    onSecondaryContainer = MakeChatLightGreen,
    tertiary = VerveReadBlue,
    onTertiary = Color(0xFF003549),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = Color(0xFF22362E),
    outline = DarkOutline,
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF410002)
)

val VerveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

enum class ThemePreference {
    SYSTEM, LIGHT, DARK
}

@Composable
fun VerveTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    fontScale: Float = 1f,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val verveColors = if (darkTheme) DarkVervePalette else LightVervePalette

    CompositionLocalProvider(LocalVerveColors provides verveColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildVerveTypography(fontScale),
            shapes = VerveShapes,
            content = content
        )
    }
}
