package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.VerveSampleData
import com.example.i18n.LocalMakeChatStrings
import com.example.model.UserSettings
import com.example.ui.components.ContactAvatar
import com.example.ui.components.ServiceConfigBadge
import com.example.ui.theme.LocalVerveColors
import com.example.ui.theme.ThemePreference

@Composable
fun SettingsScreen(
    userSettings: UserSettings,
    showBackButton: Boolean = true,
    onBack: () -> Unit,
    onOpenSection: (SettingsSection) -> Unit,
    onOpenBrandIdentity: () -> Unit,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit
) {
    val verveColors = LocalVerveColors.current
    val strings = LocalMakeChatStrings.current
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateSettings { it.copy(profilePhotoUri = uri.toString()) }
        }
    }

    val content: @Composable (PaddingValues) -> Unit = { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "profile_card") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clickable {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("edit_profile_photo")
                        ) {
                            ContactAvatar(
                                initials = userSettings.displayName.take(2).uppercase(),
                                palette = VerveSampleData.paletteEmerald,
                                size = 68.dp,
                                photoUri = userSettings.profilePhotoUri
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CameraAlt,
                                    contentDescription = "Change profile photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(userSettings.displayName, style = MaterialTheme.typography.titleLarge)
                            Text(
                                "${userSettings.username} • ${userSettings.phone}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                userSettings.about,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = { showEditProfileDialog = true },
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            item(key = "workspace_status_banner") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSection(SettingsSection.ACCOUNT) }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.offlineNoticeTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Tap to inspect backend & security readiness",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ServiceConfigBadge(isConfigured = false, notConfiguredLabel = "Cloud NOT CONFIGURED")
                    }
                }
            }

            item(key = "settings_account_group") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        SettingsRowItem(
                            icon = Icons.Filled.ManageAccounts,
                            iconBg = Color(0xFF16A765),
                            title = strings.accountLabel,
                            subtitle = "Integration audit, log out, delete account",
                            onClick = { onOpenSection(SettingsSection.ACCOUNT) },
                            tag = "settings_account"
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = verveColors.subtleDivider)
                        SettingsRowItem(
                            icon = Icons.Filled.Lock,
                            iconBg = Color(0xFF0EA5E9),
                            title = strings.privacyLabel,
                            subtitle = "Blocked users, visibility, read receipts, app lock",
                            onClick = { onOpenSection(SettingsSection.PRIVACY) },
                            tag = "settings_privacy"
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = verveColors.subtleDivider)
                        SettingsRowItem(
                            icon = Icons.Filled.Security,
                            iconBg = Color(0xFF087F50),
                            title = strings.securityLabel,
                            subtitle = "Device EC P-256 keys, AES-GCM verification, 2-step",
                            onClick = { onOpenSection(SettingsSection.SECURITY) },
                            tag = "settings_security"
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = verveColors.subtleDivider)
                        SettingsRowItem(
                            icon = Icons.Filled.Notifications,
                            iconBg = Color(0xFFF59E0B),
                            title = strings.notificationsLabel,
                            subtitle = "Channels, test local alert, tones, ringtone",
                            onClick = { onOpenSection(SettingsSection.NOTIFICATIONS) },
                            tag = "settings_notifications"
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = verveColors.subtleDivider)
                        SettingsRowItem(
                            icon = Icons.AutoMirrored.Filled.Chat,
                            iconBg = Color(0xFF8B5CF6),
                            title = strings.chatsLabel,
                            subtitle = "Font size (${userSettings.fontSizeOption.label}), wallpaper, media",
                            onClick = { onOpenSection(SettingsSection.CHATS) },
                            tag = "settings_chats"
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = verveColors.subtleDivider)
                        SettingsRowItem(
                            icon = Icons.Filled.Storage,
                            iconBg = Color(0xFF06B6D4),
                            title = strings.storageDataLabel,
                            subtitle = "Local Room & audio cache, auto-download",
                            onClick = { onOpenSection(SettingsSection.STORAGE) },
                            tag = "settings_storage"
                        )
                    }
                }
            }

            item(key = "settings_appearance_group") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        SettingsRowItem(
                            icon = Icons.Filled.DarkMode,
                            iconBg = Color(0xFF334155),
                            title = strings.appearanceLabel,
                            subtitle = when (userSettings.themePreference) {
                                ThemePreference.SYSTEM -> "System default"
                                ThemePreference.LIGHT -> "Light mode"
                                ThemePreference.DARK -> "Dark mode"
                            },
                            onClick = { showThemeDialog = true },
                            tag = "settings_theme"
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = verveColors.subtleDivider)
                        SettingsRowItem(
                            icon = Icons.Filled.Language,
                            iconBg = Color(0xFFEC4899),
                            title = strings.languageLabel,
                            subtitle = userSettings.language,
                            onClick = { showLanguageDialog = true },
                            tag = "settings_language"
                        )
                    }
                }
            }

            item(key = "settings_brand_group") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        SettingsRowItem(
                            icon = Icons.Filled.Palette,
                            iconBg = Color(0xFF16A765),
                            title = "MakeChat Brand Identity",
                            subtitle = "Logo variations, app icon, colors & মেকচ্যাট guide",
                            onClick = onOpenBrandIdentity,
                            tag = "settings_brand_identity"
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = verveColors.subtleDivider)
                        SettingsRowItem(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            iconBg = Color(0xFF64748B),
                            title = strings.helpSupportLabel,
                            subtitle = "Terms of Service, Privacy Policy, version info",
                            onClick = { onOpenSection(SettingsSection.HELP) },
                            tag = "settings_help"
                        )
                    }
                }
            }
        }
    }

    if (showBackButton) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                        }
                        Text("Profile & ${strings.tabSettings}", style = MaterialTheme.typography.titleLarge)
                    }
                }
            },
            content = content
        )
    } else {
        content(PaddingValues(0.dp))
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            userSettings = userSettings,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, username, about ->
                onUpdateSettings {
                    it.copy(
                        displayName = name.trim().ifEmpty { it.displayName },
                        username = username.trim().ifEmpty { it.username },
                        about = about.trim().ifEmpty { it.about }
                    )
                }
                showEditProfileDialog = false
            }
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Choose theme") },
            text = {
                Column {
                    listOf(
                        ThemePreference.SYSTEM to "System default",
                        ThemePreference.LIGHT to "Light mode",
                        ThemePreference.DARK to "Dark mode"
                    ).forEach { (pref, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUpdateSettings { it.copy(themePreference = pref) }
                                    showThemeDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = userSettings.themePreference == pref,
                                onClick = {
                                    onUpdateSettings { it.copy(themePreference = pref) }
                                    showThemeDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showThemeDialog = false }) { Text("Close") } }
        )
    }

    if (showLanguageDialog) {
        val languages = listOf("English", "বাংলা (Bengali)", "Español", "Français", "Deutsch", "日本語", "العربية")
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("App language") },
            text = {
                Column {
                    languages.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUpdateSettings { it.copy(language = lang) }
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = userSettings.language == lang,
                                onClick = {
                                    onUpdateSettings { it.copy(language = lang) }
                                    showLanguageDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(lang, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLanguageDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EditProfileDialog(
    userSettings: UserSettings,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(userSettings.displayName) }
    var username by remember { mutableStateOf(userSettings.username) }
    var about by remember { mutableStateOf(userSettings.about) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = about,
                    onValueChange = { about = it },
                    label = { Text("About & status") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Available", "At work", "In a meeting").forEach { preset ->
                        FilterChip(
                            selected = about == preset,
                            onClick = { about = preset },
                            label = { Text(preset, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onSave(name, username, about) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
