package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.auth.CountryCatalog
import com.example.auth.ServiceConfigState
import com.example.model.Contact
import com.example.model.FontSizeOption
import com.example.model.UserSettings
import com.example.model.WallpaperTint
import com.example.security.DeviceCryptoStatus
import com.example.ui.components.ServiceConfigBadge
import com.example.ui.theme.VerveDangerRed

enum class SettingsSection(val title: String) {
    ACCOUNT("Account"),
    PRIVACY("Privacy"),
    SECURITY("Security"),
    NOTIFICATIONS("Notifications"),
    CHATS("Chats"),
    STORAGE("Storage & data"),
    HELP("Help & legal")
}

@Composable
fun SettingsDetailScreen(
    section: SettingsSection,
    userSettings: UserSettings,
    cryptoStatus: DeviceCryptoStatus?,
    localStorageBytes: Long,
    blockedContacts: List<Contact>,
    onBack: () -> Unit,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onRegenerateKeys: () -> Unit,
    onToggleBlockContact: (String) -> Unit,
    onClearCache: () -> Unit,
    onTriggerTestNotification: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_detail_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                    Text(section.title, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (section) {
                SettingsSection.ACCOUNT -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Account Summary", style = MaterialTheme.typography.titleMedium)
                                Text("Phone: ${userSettings.phone}", style = MaterialTheme.typography.bodyMedium)
                                Text("Username: ${userSettings.username}", style = MaterialTheme.typography.bodyMedium)
                                Text("Member since: ${userSettings.accountCreatedAt}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    item {
                        Text("Backend & Feature Readiness Audit", style = MaterialTheme.typography.titleSmall)
                    }
                    items(CountryCatalog.buildIntegrationAudit(), key = { it.title }) { audit ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(audit.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    ServiceConfigBadge(isConfigured = audit.state == ServiceConfigState.LOCAL_ACTIVE)
                                }
                                Text(audit.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showLogoutConfirm = true },
                                modifier = Modifier.weight(1f).testTag("logout_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Log out")
                            }
                            Button(
                                onClick = { showDeleteConfirm = true },
                                colors = ButtonDefaults.buttonColors(containerColor = VerveDangerRed),
                                modifier = Modifier.weight(1f).testTag("delete_account_button")
                            ) {
                                Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Delete account")
                            }
                        }
                    }
                }

                SettingsSection.PRIVACY -> {
                    item {
                        SettingsCycleCard(
                            title = "Profile photo visibility",
                            value = userSettings.profilePhotoVisibility,
                            options = listOf("Everyone", "My contacts", "Nobody"),
                            onSelect = { opt -> onUpdateSettings { it.copy(profilePhotoVisibility = opt) } }
                        )
                    }
                    item {
                        SettingsCycleCard(
                            title = "About visibility",
                            value = userSettings.aboutVisibility,
                            options = listOf("Everyone", "My contacts", "Nobody"),
                            onSelect = { opt -> onUpdateSettings { it.copy(aboutVisibility = opt) } }
                        )
                    }
                    item {
                        SettingsCycleCard(
                            title = "Last seen and online",
                            value = userSettings.lastSeenVisibility,
                            options = listOf("Everyone", "My contacts", "Nobody"),
                            onSelect = { opt -> onUpdateSettings { it.copy(lastSeenVisibility = opt) } }
                        )
                    }
                    item {
                        SettingsCycleCard(
                            title = "Status visibility",
                            value = userSettings.statusVisibility,
                            options = listOf("Everyone", "My contacts", "Only share with"),
                            onSelect = { opt -> onUpdateSettings { it.copy(statusVisibility = opt) } }
                        )
                    }
                    item {
                        SettingsToggleCard(
                            title = "Read receipts",
                            subtitle = "If turned off, read receipts are disabled.",
                            checked = userSettings.readReceiptsEnabled,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(readReceiptsEnabled = checked) } }
                        )
                    }
                    item {
                        SettingsToggleCard(
                            title = "Contact discovery",
                            subtitle = "Allow people with your number to find you once cloud sync is configured.",
                            checked = userSettings.contactDiscoveryEnabled,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(contactDiscoveryEnabled = checked) } }
                        )
                    }
                    item {
                        SettingsToggleCard(
                            title = "Unknown message requests",
                            subtitle = "Separate messages from numbers not saved in your contacts.",
                            checked = userSettings.unknownMessageRequests,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(unknownMessageRequests = checked) } }
                        )
                    }
                    item {
                        SettingsCycleCard(
                            title = "Default message timer",
                            value = userSettings.disappearingTimer,
                            options = listOf("Off", "24 hours", "7 days", "90 days"),
                            onSelect = { opt -> onUpdateSettings { it.copy(disappearingTimer = opt) } }
                        )
                    }
                    item {
                        SettingsToggleCard(
                            title = "App lock",
                            subtitle = "Require device biometric or PIN to open MakeChat.",
                            checked = userSettings.appLockEnabled,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(appLockEnabled = checked) } }
                        )
                    }
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("Blocked users (${blockedContacts.size})", style = MaterialTheme.typography.titleMedium)
                                if (blockedContacts.isEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "No blocked contacts.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    blockedContacts.forEach { contact ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("${contact.name} (${contact.phone})", style = MaterialTheme.typography.bodyMedium)
                                            TextButton(onClick = { onToggleBlockContact(contact.id) }) {
                                                Text("Unblock")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSection.SECURITY -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Device Identity Keypair", style = MaterialTheme.typography.titleMedium)
                                    }
                                    ServiceConfigBadge(isConfigured = cryptoStatus != null)
                                }
                                val storeBackend = when (cryptoStatus?.hardwareBacked) {
                                    true -> "Hardware KeyStore"
                                    false -> "Software KeyStore / JCA"
                                    null -> "KeyStore"
                                }
                                Text(
                                    "Algorithm: ${cryptoStatus?.algorithm ?: "EC secp256r1"} ($storeBackend)\n" +
                                        "AES-256-GCM Self-Test: ${if (cryptoStatus?.lastVerificationPassed == true) "PASSED" else "Pending"}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("60-Digit Device Safety Number", style = MaterialTheme.typography.labelMedium)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = cryptoStatus?.safetyNumber ?: "Initializing...",
                                            fontFamily = FontFamily.Monospace,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                                Text(
                                    "Server prekey bundle exchange for cross-device E2EE is NOT CONFIGURED.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FilledTonalButton(onClick = onRegenerateKeys) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Rotate device identity key")
                                }
                            }
                        }
                    }
                    item {
                        SettingsToggleCard(
                            title = "Show security notifications",
                            subtitle = "Alert when local or contact identity keys rotate.",
                            checked = userSettings.securityNotificationsEnabled,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(securityNotificationsEnabled = checked) } }
                        )
                    }
                    item {
                        SettingsToggleCard(
                            title = "Two-step verification",
                            subtitle = "Require an additional PIN when phone registration is enabled.",
                            checked = userSettings.twoStepEnabled,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(twoStepEnabled = checked) } }
                        )
                    }
                    item {
                        SettingsToggleCard(
                            title = "Passkey sign-in",
                            subtitle = "Use device biometric or screen lock passkeys where supported.",
                            checked = userSettings.passkeyEnabled,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(passkeyEnabled = checked) } }
                        )
                    }
                }

                SettingsSection.NOTIFICATIONS -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Android Notification Channels", style = MaterialTheme.typography.titleMedium)
                                    ServiceConfigBadge(isConfigured = true, configuredLabel = "Active")
                                }
                                Text(
                                    "Channels registered: Messages, Calls, Communities. Remote FCM push requires Firebase setup.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FilledTonalButton(onClick = onTriggerTestNotification) {
                                    Icon(Icons.Filled.NotificationsActive, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Test local notification")
                                }
                            }
                        }
                    }
                    item {
                        SettingsToggleCard(
                            title = "Conversation tones",
                            subtitle = "Play subtle sounds for incoming and outgoing messages.",
                            checked = userSettings.conversationTones,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(conversationTones = checked) } }
                        )
                    }
                    item {
                        SettingsToggleCard(
                            title = "High priority notifications",
                            subtitle = "Show heads-up previews on supported notifications.",
                            checked = userSettings.highPriorityNotifications,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(highPriorityNotifications = checked) } }
                        )
                    }
                    item {
                        SettingsToggleCard(
                            title = "Vibrate",
                            subtitle = "Haptic feedback for new messages and alerts.",
                            checked = userSettings.vibrateEnabled,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(vibrateEnabled = checked) } }
                        )
                    }
                    item {
                        SettingsCycleCard(
                            title = "Call ringtone",
                            value = userSettings.callRingtone,
                            options = listOf("Emerald Chime", "Horizon Pulse", "Soft Marimba", "Silent"),
                            onSelect = { opt -> onUpdateSettings { it.copy(callRingtone = opt) } }
                        )
                    }
                }

                SettingsSection.CHATS -> {
                    item {
                        SettingsToggleCard(
                            title = "Enter is send",
                            subtitle = "Pressing Enter immediately sends your message.",
                            checked = userSettings.enterIsSend,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(enterIsSend = checked) } }
                        )
                    }
                    item {
                        SettingsToggleCard(
                            title = "Media visibility",
                            subtitle = "Show downloaded photos and videos in device gallery.",
                            checked = userSettings.mediaVisibility,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(mediaVisibility = checked) } }
                        )
                    }
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("Font size", style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FontSizeOption.entries.forEach { option ->
                                        FilterChip(
                                            selected = userSettings.fontSizeOption == option,
                                            onClick = { onUpdateSettings { it.copy(fontSizeOption = option) } },
                                            label = { Text(option.label) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("Chat wallpaper tint", style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(8.dp))
                                WallpaperTint.entries.forEach { tint ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onUpdateSettings { it.copy(wallpaperTint = tint) } }
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = userSettings.wallpaperTint == tint,
                                            onClick = { onUpdateSettings { it.copy(wallpaperTint = tint) } }
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(tint.label, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSection.STORAGE -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("On-Device Storage", style = MaterialTheme.typography.titleMedium)
                                }
                                val kb = (localStorageBytes / 1024L).coerceAtLeast(1L)
                                Text(
                                    text = "Room SQLite & local voice recordings: $kb KB",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                FilledTonalButton(onClick = onClearCache) {
                                    Text("Clear recorded audio cache")
                                }
                            }
                        }
                    }
                    item {
                        SettingsToggleCard(
                            title = "Auto-download on Wi-Fi",
                            subtitle = "Automatically cache media attachments when connected to Wi-Fi.",
                            checked = userSettings.autoDownloadWifi,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(autoDownloadWifi = checked) } }
                        )
                    }
                    item {
                        SettingsToggleCard(
                            title = "Auto-download on mobile data",
                            subtitle = "Download photos over cellular networks.",
                            checked = userSettings.autoDownloadMobile,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(autoDownloadMobile = checked) } }
                        )
                    }
                    item {
                        SettingsToggleCard(
                            title = "Use less data for calls",
                            subtitle = "Optimize voice & video bitrate on slow connections.",
                            checked = userSettings.lowDataCalls,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(lowDataCalls = checked) } }
                        )
                    }
                }

                SettingsSection.HELP -> {
                    item {
                        InfoSectionCard(
                            title = "About MakeChat (মেকচ্যাট)",
                            body = "Version 1.0.0 • Connect Simply. Chat Freely.\nBuilt natively with Kotlin, Jetpack Compose, Material 3, Room SQLite, and Android KeyStore."
                        )
                    }
                    item {
                        InfoSectionCard(
                            title = "Terms of Service",
                            body = "MakeChat is provided for lawful personal and community communication. Users are responsible for content they transmit and must not send spam, harassment, or illegal media. Cloud services remain disabled until configured by the app deployer."
                        )
                    }
                    item {
                        InfoSectionCard(
                            title = "Privacy Policy",
                            body = "In Local Offline Workspace, messages, contacts, voice notes, statuses, and EC identity keys remain strictly on your device in Room SQLite and Android KeyStore. No data is transmitted to external servers while Firebase & WebRTC are NOT CONFIGURED."
                        )
                    }
                }
            }
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Log out of MakeChat?") },
            text = { Text("You will return to the Welcome screen. Your local messages remain saved on this device.") },
            confirmButton = {
                Button(onClick = {
                    showLogoutConfirm = false
                    onLogout()
                }) { Text("Log out") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete account & wipe local data?") },
            text = { Text("This permanently erases your local profile, messages, contacts, statuses, voice notes, and KeyStore identity keys from this device.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VerveDangerRed)
                ) { Text("Delete everything") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun InfoSectionCard(title: String, body: String) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsCycleCard(
    title: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { opt ->
                    FilterChip(
                        selected = value == opt,
                        onClick = { onSelect(opt) },
                        label = { Text(opt) }
                    )
                }
            }
        }
    }
}
