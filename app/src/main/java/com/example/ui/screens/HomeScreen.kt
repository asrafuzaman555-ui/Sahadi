package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.VerveSampleData
import com.example.i18n.LocalMakeChatStrings
import com.example.model.AvatarPalette
import com.example.model.ChatFilter
import com.example.model.Contact
import com.example.model.HomeTab
import com.example.model.UserSettings
import com.example.ui.components.ContactAvatar
import com.example.ui.components.MakeChatLogoMark
import com.example.ui.theme.LocalVerveColors
import com.example.ui.theme.MakeChatPrimaryGreen
import com.example.viewmodel.VerveUiState

@Composable
fun HomeScreen(
    uiState: VerveUiState,
    onSelectTab: (HomeTab) -> Unit,
    onToggleSearch: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (ChatFilter) -> Unit,
    onOpenChat: (String) -> Unit,
    onStartChatWithContact: (Contact) -> Unit,
    onCreateGroup: (name: String, members: List<Contact>, description: String, adminOnly: Boolean) -> Unit,
    onPinChat: (String) -> Unit,
    onArchiveChat: (String) -> Unit,
    onMuteChat: (String) -> Unit,
    onClearChat: (String) -> Unit,
    onOpenStatus: (String) -> Unit,
    onAddStatus: (String, Long, Long, String?, String) -> Unit,
    onDeleteMyStatus: (String) -> Unit,
    onToggleFollowChannel: (String) -> Unit,
    onCreateCommunity: (String, String) -> Unit,
    onOpenCommunityDetail: (String) -> Unit,
    onStartCall: (String, String, String, AvatarPalette, Boolean) -> Unit,
    onOpenContactsDiscovery: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSettingsSection: (SettingsSection) -> Unit,
    onOpenBrandIdentity: () -> Unit,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onShowSnackbar: (String) -> Unit,
    onClearSnackbar: () -> Unit,
    onQuickMediaPicked: (String) -> Unit
) {
    val strings = LocalMakeChatStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showNewChatSheet by remember { mutableStateOf(false) }
    var showNewGroupDialog by remember { mutableStateOf(false) }
    var showCreateCommunityDialog by remember { mutableStateOf(false) }
    var showAddStatusSheet by remember { mutableStateOf(false) }
    var showStarredDialog by remember { mutableStateOf(false) }
    var showLinkedDevicesDialog by remember { mutableStateOf(false) }
    var showQuickCallSheet by remember { mutableStateOf(false) }

    val quickMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onQuickMediaPicked(uri.toString())
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            onClearSnackbar()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                HomeTopBar(
                    uiState = uiState,
                    showOverflowMenu = showOverflowMenu,
                    onToggleOverflow = { showOverflowMenu = it },
                    onAvatarClick = onOpenSettings,
                    onSearchClick = { onToggleSearch(!uiState.isSearchActive) },
                    onSearchQueryChange = onSearchQueryChange,
                    onCameraClick = {
                        quickMediaPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                        )
                    },
                    onNotificationsClick = {
                        showOverflowMenu = false
                        onOpenNotifications()
                    },
                    onFindContactsClick = {
                        showOverflowMenu = false
                        onOpenContactsDiscovery()
                    },
                    onNewGroupClick = {
                        showOverflowMenu = false
                        showNewGroupDialog = true
                    },
                    onNewCommunityClick = {
                        showOverflowMenu = false
                        showCreateCommunityDialog = true
                    },
                    onStarredMessagesClick = {
                        showOverflowMenu = false
                        showStarredDialog = true
                    },
                    onLinkedDevicesClick = {
                        showOverflowMenu = false
                        showLinkedDevicesDialog = true
                    },
                    onSettingsClick = {
                        showOverflowMenu = false
                        onOpenSettings()
                    },
                    onBrandIdentityClick = {
                        showOverflowMenu = false
                        onOpenBrandIdentity()
                    }
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    VerveBottomNavigationBar(
                        currentTab = uiState.currentTab,
                        unreadChats = uiState.totalUnreadChats,
                        unviewedStatuses = uiState.unviewedStatusCount,
                        missedCalls = uiState.missedCallsCount,
                        onSelectTab = onSelectTab
                    )
                }
            },
            floatingActionButton = {
                if (uiState.currentTab != HomeTab.SETTINGS) {
                    FloatingActionButton(
                        onClick = {
                            when (uiState.currentTab) {
                                HomeTab.CHATS -> showNewChatSheet = true
                                HomeTab.UPDATES -> showAddStatusSheet = true
                                HomeTab.COMMUNITIES -> showCreateCommunityDialog = true
                                HomeTab.CALLS -> showQuickCallSheet = true
                                HomeTab.SETTINGS -> Unit
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.testTag("home_fab")
                    ) {
                        val (icon, desc) = when (uiState.currentTab) {
                            HomeTab.CHATS -> Icons.Filled.AddComment to strings.newChat
                            HomeTab.UPDATES -> Icons.Filled.PhotoCamera to strings.myStatus
                            HomeTab.COMMUNITIES -> Icons.Filled.Groups to strings.createCommunity
                            HomeTab.CALLS -> Icons.Filled.Call to "New call"
                            HomeTab.SETTINGS -> Icons.Filled.Settings to strings.tabSettings
                        }
                        Icon(imageVector = icon, contentDescription = desc)
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    VerveNavigationRail(
                        currentTab = uiState.currentTab,
                        unreadChats = uiState.totalUnreadChats,
                        unviewedStatuses = uiState.unviewedStatusCount,
                        missedCalls = uiState.missedCallsCount,
                        onSelectTab = onSelectTab
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (uiState.currentTab) {
                        HomeTab.CHATS -> ChatsTabContent(
                            chats = uiState.chats,
                            activeFilter = uiState.activeFilter,
                            searchQuery = uiState.searchQuery,
                            onSelectFilter = onSelectFilter,
                            onChatClick = onOpenChat,
                            onPinChat = onPinChat,
                            onArchiveChat = onArchiveChat,
                            onMuteChat = onMuteChat,
                            onClearChat = onClearChat,
                            onNewChatClick = { showNewChatSheet = true }
                        )
                        HomeTab.UPDATES -> UpdatesTabContent(
                            userSettings = uiState.userSettings,
                            myStatuses = uiState.myStatuses,
                            statuses = uiState.statuses,
                            channels = uiState.channels,
                            searchQuery = uiState.searchQuery,
                            onAddStatusClick = { showAddStatusSheet = true },
                            onOpenStatus = onOpenStatus,
                            onDeleteMyStatus = onDeleteMyStatus,
                            onToggleFollowChannel = onToggleFollowChannel
                        )
                        HomeTab.COMMUNITIES -> CommunitiesTabContent(
                            communities = uiState.communities,
                            searchQuery = uiState.searchQuery,
                            onCreateCommunityClick = { showCreateCommunityDialog = true },
                            onOpenCommunityDetail = onOpenCommunityDetail,
                            onOpenGroupChat = onOpenChat
                        )
                        HomeTab.CALLS -> CallsTabContent(
                            contacts = uiState.contacts,
                            callHistory = uiState.callHistory,
                            searchQuery = uiState.searchQuery,
                            onCreateCallLink = {
                                onShowSnackbar("Call link preview copied (WebRTC server NOT CONFIGURED)")
                            },
                            onStartCall = onStartCall
                        )
                        HomeTab.SETTINGS -> SettingsScreen(
                            userSettings = uiState.userSettings,
                            showBackButton = false,
                            onBack = { onSelectTab(HomeTab.CHATS) },
                            onOpenSection = onOpenSettingsSection,
                            onOpenBrandIdentity = onOpenBrandIdentity,
                            onUpdateSettings = onUpdateSettings
                        )
                    }
                }
            }
        }
    }

    if (showNewChatSheet) {
        NewChatModalSheet(
            contacts = uiState.contacts,
            onDismiss = { showNewChatSheet = false },
            onNewGroupClick = {
                showNewChatSheet = false
                showNewGroupDialog = true
            },
            onOpenContactsDiscovery = {
                showNewChatSheet = false
                onOpenContactsDiscovery()
            },
            onSelectContact = { contact ->
                showNewChatSheet = false
                onStartChatWithContact(contact)
            }
        )
    }

    if (showQuickCallSheet) {
        QuickCallModalSheet(
            contacts = uiState.contacts,
            onDismiss = { showQuickCallSheet = false },
            onStartCall = onStartCall
        )
    }

    if (showNewGroupDialog) {
        NewGroupDialog(
            contacts = uiState.contacts,
            onDismiss = { showNewGroupDialog = false },
            onCreate = { name, selected, desc, adminOnly ->
                showNewGroupDialog = false
                onCreateGroup(name, selected, desc, adminOnly)
            }
        )
    }

    if (showCreateCommunityDialog) {
        CreateCommunityDialog(
            onDismiss = { showCreateCommunityDialog = false },
            onCreate = { name, desc ->
                showCreateCommunityDialog = false
                onCreateCommunity(name, desc)
            }
        )
    }

    if (showAddStatusSheet) {
        AddStatusBottomSheet(
            defaultVisibility = uiState.userSettings.statusVisibility,
            onDismiss = { showAddStatusSheet = false },
            onPublish = { caption, bgStart, bgEnd, uri, visibility ->
                showAddStatusSheet = false
                onAddStatus(caption, bgStart, bgEnd, uri, visibility)
            }
        )
    }

    if (showStarredDialog) {
        StarredMessagesDialog(
            starred = uiState.messagesByChat.values.flatten().filter { it.isStarred },
            onDismiss = { showStarredDialog = false }
        )
    }

    if (showLinkedDevicesDialog) {
        LinkedDevicesDialog(onDismiss = { showLinkedDevicesDialog = false })
    }
}

@Composable
private fun HomeTopBar(
    uiState: VerveUiState,
    showOverflowMenu: Boolean,
    onToggleOverflow: (Boolean) -> Unit,
    onAvatarClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCameraClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onFindContactsClick: () -> Unit,
    onNewGroupClick: () -> Unit,
    onNewCommunityClick: () -> Unit,
    onStarredMessagesClick: () -> Unit,
    onLinkedDevicesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onBrandIdentityClick: () -> Unit
) {
    val strings = LocalMakeChatStrings.current
    val unreadNotifs = uiState.notifications.count { !it.isRead }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onBrandIdentityClick)
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MakeChatLogoMark(size = 34.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    if (strings.isBengali) {
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MakeChatPrimaryGreen
                        )
                    } else {
                        Text(
                            text = "Make",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Chat",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MakeChatPrimaryGreen
                        )
                    }
                }

                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier.testTag("top_notifications_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotifs > 0) {
                                Badge { Text(unreadNotifs.toString()) }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = strings.notificationsLabel,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                IconButton(
                    onClick = onCameraClick,
                    modifier = Modifier.testTag("top_camera_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = stringResource(R.string.cd_camera),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onSearchClick,
                    modifier = Modifier.testTag("top_search_button")
                ) {
                    Icon(
                        imageVector = if (uiState.isSearchActive) Icons.Filled.Close else Icons.Filled.Search,
                        contentDescription = stringResource(R.string.cd_search),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onAvatarClick)
                        .testTag("top_profile_avatar")
                ) {
                    ContactAvatar(
                        initials = uiState.userSettings.displayName.take(2).uppercase(),
                        palette = VerveSampleData.paletteEmerald,
                        size = 34.dp,
                        photoUri = uiState.userSettings.profilePhotoUri
                    )
                }

                Box {
                    IconButton(
                        onClick = { onToggleOverflow(true) },
                        modifier = Modifier.testTag("top_more_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = stringResource(R.string.cd_more_options),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { onToggleOverflow(false) }
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.discoverContacts) },
                            leadingIcon = { Icon(Icons.Filled.Contacts, contentDescription = null) },
                            onClick = onFindContactsClick
                        )
                        DropdownMenuItem(
                            text = { Text(strings.newGroup) },
                            leadingIcon = { Icon(Icons.Filled.GroupAdd, contentDescription = null) },
                            onClick = onNewGroupClick
                        )
                        DropdownMenuItem(
                            text = { Text(strings.createCommunity) },
                            leadingIcon = { Icon(Icons.Filled.Groups, contentDescription = null) },
                            onClick = onNewCommunityClick
                        )
                        DropdownMenuItem(
                            text = { Text("Starred messages") },
                            leadingIcon = { Icon(Icons.Filled.Star, contentDescription = null) },
                            onClick = onStarredMessagesClick
                        )
                        DropdownMenuItem(
                            text = { Text("Linked devices") },
                            leadingIcon = { Icon(Icons.Filled.Devices, contentDescription = null) },
                            onClick = onLinkedDevicesClick
                        )
                        DropdownMenuItem(
                            text = { Text("Brand identity") },
                            leadingIcon = { Icon(Icons.Filled.Palette, contentDescription = null) },
                            onClick = onBrandIdentityClick
                        )
                        DropdownMenuItem(
                            text = { Text(strings.tabSettings) },
                            leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                            onClick = onSettingsClick
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = uiState.isSearchActive,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(strings.searchHint) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("home_search_input")
                )
            }
        }
    }
}

@Composable
private fun VerveBottomNavigationBar(
    currentTab: HomeTab,
    unreadChats: Int,
    unviewedStatuses: Int,
    missedCalls: Int,
    onSelectTab: (HomeTab) -> Unit
) {
    val verveColors = LocalVerveColors.current
    val strings = LocalMakeChatStrings.current
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        HomeTab.entries.forEach { tab ->
            val selected = currentTab == tab
            val (label, selectedIcon, unselectedIcon, badgeCount) = when (tab) {
                HomeTab.CHATS -> Quad(strings.tabChats, Icons.AutoMirrored.Filled.Chat, Icons.AutoMirrored.Outlined.Chat, unreadChats)
                HomeTab.UPDATES -> Quad(strings.tabUpdates, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, unviewedStatuses)
                HomeTab.COMMUNITIES -> Quad(strings.tabCommunities, Icons.Filled.Groups, Icons.Outlined.Groups, 0)
                HomeTab.CALLS -> Quad(strings.tabCalls, Icons.Filled.Call, Icons.Outlined.Call, missedCalls)
                HomeTab.SETTINGS -> Quad(strings.tabSettings, Icons.Filled.Settings, Icons.Outlined.Settings, 0)
            }

            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    BadgedBox(
                        badge = {
                            if (badgeCount > 0) {
                                Badge(
                                    containerColor = verveColors.unreadBadge,
                                    contentColor = Color.White
                                ) {
                                    Text(badgeCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (selected) selectedIcon else unselectedIcon,
                            contentDescription = label
                        )
                    }
                },
                label = { Text(label, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun VerveNavigationRail(
    currentTab: HomeTab,
    unreadChats: Int,
    unviewedStatuses: Int,
    missedCalls: Int,
    onSelectTab: (HomeTab) -> Unit
) {
    val strings = LocalMakeChatStrings.current
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        HomeTab.entries.forEach { tab ->
            val selected = currentTab == tab
            val (label, selectedIcon, unselectedIcon, badgeCount) = when (tab) {
                HomeTab.CHATS -> Quad(strings.tabChats, Icons.AutoMirrored.Filled.Chat, Icons.AutoMirrored.Outlined.Chat, unreadChats)
                HomeTab.UPDATES -> Quad(strings.tabUpdates, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, unviewedStatuses)
                HomeTab.COMMUNITIES -> Quad(strings.tabCommunities, Icons.Filled.Groups, Icons.Outlined.Groups, 0)
                HomeTab.CALLS -> Quad(strings.tabCalls, Icons.Filled.Call, Icons.Outlined.Call, missedCalls)
                HomeTab.SETTINGS -> Quad(strings.tabSettings, Icons.Filled.Settings, Icons.Outlined.Settings, 0)
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    BadgedBox(badge = {
                        if (badgeCount > 0) Badge { Text(badgeCount.toString()) }
                    }) {
                        Icon(if (selected) selectedIcon else unselectedIcon, contentDescription = label)
                    }
                },
                label = { Text(label) }
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
