package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.MakeChatBrandLockup
import com.example.ui.components.MakeChatLogoMark
import com.example.ui.components.MakeChatLogoVariant
import com.example.ui.components.MakeChatSymbol
import com.example.ui.theme.InterFont
import com.example.ui.theme.MakeChatDarkBackground
import com.example.ui.theme.MakeChatDarkGreen
import com.example.ui.theme.MakeChatLightBackground
import com.example.ui.theme.MakeChatLightGreen
import com.example.ui.theme.MakeChatPrimaryGreen
import com.example.ui.theme.MakeChatWhite
import com.example.ui.theme.PlusJakartaSans
import kotlinx.coroutines.launch

private data class BrandColorSwatch(
    val name: String,
    val hex: String,
    val color: Color,
    val onColor: Color,
    val role: String
)

@Composable
fun BrandIdentityScreen(
    onBack: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val swatches = remember {
        listOf(
            BrandColorSwatch("Primary Green", "#16A765", MakeChatPrimaryGreen, MakeChatWhite, "Brand actions, logo, badges"),
            BrandColorSwatch("Dark Green", "#087F50", MakeChatDarkGreen, MakeChatWhite, "Contrast accents, dark bubbles"),
            BrandColorSwatch("Light Green", "#DDF8E9", MakeChatLightGreen, MakeChatDarkBackground, "Sent bubbles, active pills"),
            BrandColorSwatch("White", "#FFFFFF", MakeChatWhite, MakeChatDarkBackground, "Clean cards, symbol foreground"),
            BrandColorSwatch("Dark Background", "#101B17", MakeChatDarkBackground, MakeChatWhite, "Dark mode canvas & headers"),
            BrandColorSwatch("Light Background", "#F7FAF8", MakeChatLightBackground, MakeChatDarkBackground, "Light mode app canvas")
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("brand_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    Text("MakeChat Brand Identity", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Hero Brand Sheet
            item(key = "brand_hero") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(MakeChatDarkBackground, Color(0xFF0A3D28))
                                )
                            )
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        MakeChatBrandLockup(
                            variant = MakeChatLogoVariant.DARK_BACKGROUND,
                            showTagline = true,
                            iconSize = 52.dp
                        )
                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            BrandMetaBadge(label = "Official Name", value = "MakeChat")
                            BrandMetaBadge(label = "Bengali", value = "মেকচ্যাট")
                            BrandMetaBadge(label = "Category", value = "Messaging")
                        }
                    }
                }
            }

            // 1. Main MakeChat Logo
            item(key = "deliverable_main_logo") {
                SectionCard(
                    number = "01",
                    title = "Main MakeChat Logo",
                    subtitle = "Primary horizontal brand lockup combining the MakeChat monogram emblem and geometric wordmark."
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .padding(vertical = 26.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        MakeChatBrandLockup(
                            variant = MakeChatLogoVariant.MAIN,
                            showTagline = true,
                            iconSize = 54.dp
                        )
                    }
                }
            }

            // 2. Standalone Logo Symbol
            item(key = "deliverable_symbol") {
                SectionCard(
                    number = "02",
                    title = "Standalone Logo Symbol",
                    subtitle = "Smooth rounded chat silhouette paired with a dual-ribbon geometric \"M\" built for instant recognition at any scale."
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .padding(vertical = 22.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MakeChatPrimaryGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                MakeChatSymbol(size = 50.dp, tint = MakeChatWhite)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("On Green", style = MaterialTheme.typography.labelSmall)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MakeChatLightGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                MakeChatSymbol(size = 50.dp, tint = MakeChatDarkGreen)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("On Mint", style = MaterialTheme.typography.labelSmall)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MakeChatSymbol(size = 20.dp, tint = MakeChatPrimaryGreen)
                                MakeChatSymbol(size = 32.dp, tint = MakeChatPrimaryGreen)
                                MakeChatSymbol(size = 44.dp, tint = MakeChatPrimaryGreen)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Scale 20–44dp", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // 3. Android App Icon
            item(key = "deliverable_app_icon") {
                SectionCard(
                    number = "03",
                    title = "Android App Icon",
                    subtitle = "High-contrast rounded-square launcher icon with solid brand green surface and crisp white MakeChat symbol."
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painter = painterResource(id = R.drawable.img_makechat_icon),
                                contentDescription = "MakeChat Android app icon",
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(20.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Rounded Square", style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(CircleShape)
                                    .background(MakeChatPrimaryGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                MakeChatSymbol(size = 58.dp, tint = MakeChatWhite)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Adaptive Circle", style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            MakeChatLogoMark(size = 48.dp, useGradient = false)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Small 48dp", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // 4. Light Background Logo Version
            item(key = "deliverable_light_logo") {
                SectionCard(
                    number = "04",
                    title = "Light Background Logo Version",
                    subtitle = "Optimized for #F7FAF8 light canvases and #FFFFFF surfaces with deep forest typography."
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(MakeChatLightBackground)
                            .border(1.dp, Color(0xFFDCE7E1), RoundedCornerShape(18.dp))
                            .padding(vertical = 26.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        MakeChatBrandLockup(
                            variant = MakeChatLogoVariant.LIGHT_BACKGROUND,
                            showTagline = true,
                            iconSize = 48.dp
                        )
                    }
                }
            }

            // 5. Dark Background Logo Version
            item(key = "deliverable_dark_logo") {
                SectionCard(
                    number = "05",
                    title = "Dark Background Logo Version",
                    subtitle = "High-legibility white wordmark and fresh #16A765 emblem crafted for #101B17 dark surfaces."
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(MakeChatDarkBackground)
                            .padding(vertical = 26.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        MakeChatBrandLockup(
                            variant = MakeChatLogoVariant.DARK_BACKGROUND,
                            showTagline = true,
                            iconSize = 48.dp
                        )
                    }
                }
            }

            // 6. Brand Color Palette
            item(key = "deliverable_palette") {
                SectionCard(
                    number = "06",
                    title = "Brand Color Palette",
                    subtitle = "Tap any color swatch to copy its exact hex value."
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        swatches.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { swatch ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = swatch.color,
                                        tonalElevation = 1.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(
                                                width = 1.dp,
                                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .clickable {
                                                clipboard.setText(AnnotatedString(swatch.hex))
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Copied ${swatch.hex}")
                                                }
                                            }
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = swatch.hex,
                                                    fontFamily = PlusJakartaSans,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = swatch.onColor
                                                )
                                                Icon(
                                                    imageVector = Icons.Filled.ContentCopy,
                                                    contentDescription = "Copy ${swatch.hex}",
                                                    tint = swatch.onColor.copy(alpha = 0.75f),
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = swatch.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = swatch.onColor
                                            )
                                            Text(
                                                text = swatch.role,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = swatch.onColor.copy(alpha = 0.8f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 7. Typography System
            item(key = "deliverable_typography") {
                SectionCard(
                    number = "07",
                    title = "Typography System",
                    subtitle = "Clean geometric sans-serif pairing used consistently across wordmarks, headers, and chat threads."
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "DISPLAY & WORDMARK • PLUS JAKARTA SANS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MakeChatPrimaryGreen
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "MakeChat — Connect Simply. Chat Freely.",
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        Column {
                            Text(
                                text = "MESSAGING BODY • INTER",
                                style = MaterialTheme.typography.labelSmall,
                                color = MakeChatPrimaryGreen
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Crisp, high-legibility proportions designed for rapid scanning across light and dark conversations.",
                                fontFamily = InterFont,
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandMetaBadge(label: String, value: String) {
    Column {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF9AC5B2)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SectionCard(
    number: String,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MakeChatLightGreen
                ) {
                    Text(
                        text = number,
                        style = MaterialTheme.typography.labelMedium,
                        color = MakeChatDarkGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            content()
        }
    }
}
