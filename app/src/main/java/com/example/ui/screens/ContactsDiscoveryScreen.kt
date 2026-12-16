package com.example.ui.screens

import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.auth.CountryCatalog
import com.example.model.AvatarPalette
import com.example.model.Contact
import com.example.ui.components.ContactAvatar
import com.example.ui.components.ServiceConfigBadge

@Composable
fun ContactsDiscoveryScreen(
    contacts: List<Contact>,
    onBack: () -> Unit,
    onSyncDeviceContacts: () -> Unit,
    onAddManualContact: (name: String, e164Phone: String, about: String) -> Unit,
    onStartChat: (Contact) -> Unit,
    onStartCall: (String, String, String, AvatarPalette, Boolean) -> Unit,
    onToggleBlock: (String) -> Unit,
    onReportContact: (Contact, String) -> Unit
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var reportTarget by remember { mutableStateOf<Contact?>(null) }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSyncDeviceContacts()
        }
    }

    val filtered = remember(contacts, search) {
        val q = search.trim()
        if (q.isEmpty()) contacts
        else contacts.filter {
            it.name.contains(q, ignoreCase = true) || it.phone.contains(q, ignoreCase = true)
        }
    }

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("contacts_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                    Text("Contacts & Discovery", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    IconButton(onClick = { showAddDialog = true }, modifier = Modifier.testTag("add_contact_button")) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = "Add contact")
                    }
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
            item(key = "sync_banner") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Device Contacts & Cloud Lookup", style = MaterialTheme.typography.titleSmall)
                            ServiceConfigBadge(isConfigured = false, notConfiguredLabel = "Cloud Lookup NOT CONFIGURED")
                        }
                        Text(
                            "Sync contacts from your phonebook locally, add international E.164 numbers, or invite friends to MakeChat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilledTonalButton(
                                onClick = { contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS) },
                                modifier = Modifier.testTag("sync_contacts_button")
                            ) {
                                Icon(Icons.Filled.Contacts, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sync phonebook")
                            }
                            FilledTonalButton(
                                onClick = {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Join me on MakeChat (মেকচ্যাট) — Connect Simply. Chat Freely."
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Invite to MakeChat"))
                                }
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Invite")
                            }
                        }
                    }
                }
            }

            item(key = "contact_search") {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search name or E.164 phone (+880...)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(filtered, key = { it.id }) { contact ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !contact.isBlocked) { onStartChat(contact) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ContactAvatar(
                            initials = contact.initials,
                            palette = contact.palette,
                            size = 48.dp,
                            isOnline = contact.isOnline && !contact.isBlocked
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (contact.isBlocked) "${contact.name} (Blocked)" else contact.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = contact.phone,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = contact.about,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            onStartCall(contact.id, contact.name, contact.initials, contact.palette, false)
                        }) {
                            Icon(Icons.Filled.Call, contentDescription = "Voice call", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = {
                            onStartCall(contact.id, contact.name, contact.initials, contact.palette, true)
                        }) {
                            Icon(Icons.Filled.Videocam, contentDescription = "Video call", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onToggleBlock(contact.id) }) {
                            Icon(
                                Icons.Filled.Block,
                                contentDescription = if (contact.isBlocked) "Unblock" else "Block",
                                tint = if (contact.isBlocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { reportTarget = contact }) {
                            Icon(Icons.Filled.Flag, contentDescription = "Report user", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var selectedCountry by remember { mutableStateOf(CountryCatalog.bangladesh) }
        var showCountrySheet by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add contact") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(onClick = { showCountrySheet = true }) {
                        Text("${selectedCountry.flagEmoji} ${selectedCountry.name} (${selectedCountry.dialCode})")
                    }
                    OutlinedTextField(
                        value = phone,
                        onValueChange = {
                            phone = it
                            error = null
                        },
                        label = { Text("Phone number") },
                        placeholder = { Text(selectedCountry.exampleLocal) },
                        isError = error != null,
                        supportingText = error?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val res = CountryCatalog.validatePhone(selectedCountry, phone)
                    if (!res.isValid) {
                        error = res.errorMessage
                    } else if (name.isBlank()) {
                        error = "Enter a contact name"
                    } else {
                        onAddManualContact(name, res.e164, "Added manually")
                        showAddDialog = false
                    }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )

        if (showCountrySheet) {
            CountrySelectorSheet(
                selected = selectedCountry,
                onSelect = {
                    selectedCountry = it
                    showCountrySheet = false
                },
                onDismiss = { showCountrySheet = false }
            )
        }
    }

    reportTarget?.let { target ->
        var reason by remember { mutableStateOf("Spam or unwanted messages") }
        AlertDialog(
            onDismissRequest = { reportTarget = null },
            title = { Text("Report ${target.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Reports are stored locally for audit. Server moderation queue is NOT CONFIGURED.",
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
                    onReportContact(target, reason)
                    reportTarget = null
                }) {
                    Text("Submit report")
                }
            },
            dismissButton = {
                TextButton(onClick = { reportTarget = null }) { Text("Cancel") }
            }
        )
    }
}
