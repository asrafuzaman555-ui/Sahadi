package com.example.viewmodel

import android.app.Application
import androidx.annotation.DrawableRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.AuthStep
import com.example.auth.CountryCatalog
import com.example.auth.CountryCode
import com.example.data.SettingsDataStore
import com.example.data.VerveSampleData
import com.example.data.local.MakeChatDatabase
import com.example.data.local.MakeChatRepository
import com.example.data.local.ModerationReportEntity
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.media.ContactsSyncManager
import com.example.media.NotificationHelper
import com.example.media.VoiceAudioManager
import com.example.model.ActiveCallState
import com.example.model.AppNotificationItem
import com.example.model.AvatarPalette
import com.example.model.CallDirection
import com.example.model.CallRecord
import com.example.model.ChannelItem
import com.example.model.ChatFilter
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.Community
import com.example.model.CommunityGroup
import com.example.model.Contact
import com.example.model.GroupMember
import com.example.model.HomeTab
import com.example.model.MessageType
import com.example.model.ModerationReport
import com.example.model.ReceiptStatus
import com.example.model.StatusItem
import com.example.model.UserSettings
import com.example.security.CryptoManager
import com.example.security.DeviceCryptoStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class VerveUiState(
    val authStep: AuthStep = AuthStep.SPLASH,
    val selectedCountry: CountryCode = CountryCatalog.bangladesh,
    val phoneInput: String = "",
    val formattedE164: String = "",
    val otpCode: String = "",
    val resendSecondsRemaining: Int = 0,
    val isAuthLoading: Boolean = false,
    val authErrorMessage: String? = null,
    val authNoticeMessage: String? = null,
    val currentTab: HomeTab = HomeTab.CHATS,
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val activeFilter: ChatFilter = ChatFilter.ALL,
    val chats: List<ChatThread> = emptyList(),
    val messagesByChat: Map<String, List<ChatMessage>> = emptyMap(),
    val contacts: List<Contact> = emptyList(),
    val statuses: List<StatusItem> = emptyList(),
    val myStatuses: List<StatusItem> = emptyList(),
    val channels: List<ChannelItem> = VerveSampleData.initialChannels,
    val communities: List<Community> = VerveSampleData.initialCommunities,
    val callHistory: List<CallRecord> = emptyList(),
    val reports: List<ModerationReport> = emptyList(),
    val notifications: List<AppNotificationItem> = defaultNotifications(),
    val activeCall: ActiveCallState? = null,
    val replyingToMessage: ChatMessage? = null,
    val editingMessage: ChatMessage? = null,
    val playingVoiceMessageId: String? = null,
    val voicePlaybackProgress: Float = 0f,
    val isRecordingVoice: Boolean = false,
    val recordingSeconds: Int = 0,
    val cryptoStatus: DeviceCryptoStatus? = null,
    val localStorageBytes: Long = 0L,
    val userSettings: UserSettings = UserSettings(),
    val snackbarMessage: String? = null
) {
    val totalUnreadChats: Int
        get() = chats.count { !it.isArchived && it.unreadCount > 0 }

    val missedCallsCount: Int
        get() = callHistory.count { it.direction == CallDirection.MISSED }

    val unviewedStatusCount: Int
        get() = statuses.count { !it.isViewed }

    val blockedContacts: List<Contact>
        get() = contacts.filter { it.isBlocked }
}

private fun defaultNotifications(): List<AppNotificationItem> = listOf(
    AppNotificationItem(
        id = "notif_1",
        title = "MakeChat Local Workspace",
        body = "Room SQLite storage and Android KeyStore EC keys are active. Cloud sync & FCM push are NOT CONFIGURED.",
        category = "System",
        timeLabel = "Just now",
        isRead = false
    ),
    AppNotificationItem(
        id = "notif_2",
        title = "24-Hour Status Expiry",
        body = "Statuses posted in Local Workspace expire automatically after 24 hours.",
        category = "Updates",
        timeLabel = "Today",
        isRead = true
    )
)

class VerveViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val dataStore = SettingsDataStore(appContext)
    private val db = MakeChatDatabase.getInstance(appContext)
    private val repository = MakeChatRepository(db)
    private val voiceManager = VoiceAudioManager(appContext)

    private val _uiState = MutableStateFlow(VerveUiState())
    val uiState: StateFlow<VerveUiState> = _uiState.asStateFlow()

    private val seedChatLookup = VerveSampleData.initialChats.associateBy { it.id }
    private var recordingJob: Job? = null
    private var voicePlaybackJob: Job? = null
    private var activeCallJob: Job? = null
    private var otpCountdownJob: Job? = null

    init {
        NotificationHelper.ensureChannels(appContext)
        viewModelScope.launch {
            delay(850)
            _uiState.update { state ->
                if (state.authStep == AuthStep.SPLASH) {
                    val next = if (state.userSettings.isWorkspaceUnlocked) {
                        if (state.userSettings.isProfileCompleted) AuthStep.AUTHENTICATED_LOCAL else AuthStep.PROFILE_SETUP
                    } else {
                        AuthStep.WELCOME
                    }
                    state.copy(authStep = next)
                } else state
            }
        }
        viewModelScope.launch {
            dataStore.settingsFlow.collect { saved ->
                _uiState.update { state ->
                    val country = CountryCatalog.allCountries.find { it.iso == saved.countryIso } ?: state.selectedCountry
                    val resolvedStep = when {
                        state.authStep == AuthStep.SPLASH -> AuthStep.SPLASH
                        saved.isWorkspaceUnlocked && saved.isProfileCompleted -> AuthStep.AUTHENTICATED_LOCAL
                        saved.isWorkspaceUnlocked && !saved.isProfileCompleted -> AuthStep.PROFILE_SETUP
                        state.authStep == AuthStep.AUTHENTICATED_LOCAL -> AuthStep.WELCOME
                        else -> state.authStep
                    }
                    state.copy(
                        userSettings = saved,
                        selectedCountry = country,
                        authStep = resolvedStep
                    )
                }
            }
        }
        viewModelScope.launch {
            repository.dao.observeChats().collect { entities ->
                val existingMembers = _uiState.value.chats.associateBy { it.id }
                _uiState.update { state ->
                    state.copy(
                        chats = entities.map { entity ->
                            val domain = entity.toDomain(seedChatLookup)
                            val mems = existingMembers[entity.id]?.members?.ifEmpty { domain.members } ?: domain.members
                            domain.copy(members = mems)
                        }
                    )
                }
            }
        }
        viewModelScope.launch {
            repository.dao.observeAllMessages().collect { entities ->
                val grouped = entities.map { it.toDomain() }.groupBy { it.chatId }
                _uiState.update { it.copy(messagesByChat = grouped) }
            }
        }
        viewModelScope.launch {
            repository.dao.observeContacts().collect { entities ->
                _uiState.update { it.copy(contacts = entities.map { c -> c.toDomain() }) }
            }
        }
        viewModelScope.launch {
            repository.dao.observeActiveStatuses(System.currentTimeMillis()).collect { entities ->
                val all = entities.map { it.toDomain() }
                _uiState.update {
                    it.copy(
                        myStatuses = all.filter { s -> s.isMyStatus },
                        statuses = all.filter { s -> !s.isMyStatus }
                    )
                }
            }
        }
        viewModelScope.launch {
            repository.dao.observeCalls().collect { entities ->
                _uiState.update { it.copy(callHistory = entities.map { c -> c.toDomain() }) }
            }
        }
        viewModelScope.launch {
            repository.dao.observeReports().collect { entities ->
                _uiState.update { it.copy(reports = entities.map { r -> r.toDomain() }) }
            }
        }
        refreshSecurityAndStorage()
    }

    fun refreshSecurityAndStorage() {
        viewModelScope.launch(Dispatchers.IO) {
            val crypto = CryptoManager.getOrCreateDeviceIdentity(appContext)
            val dbBytes = appContext.getDatabasePath("makechat_local.db").let { if (it.exists()) it.length() else 0L }
            val voiceBytes = voiceManager.totalVoiceNotesBytes()
            _uiState.update {
                it.copy(
                    cryptoStatus = crypto,
                    localStorageBytes = dbBytes + voiceBytes
                )
            }
        }
    }

    fun regenerateEncryptionKeys() {
        viewModelScope.launch(Dispatchers.IO) {
            val crypto = CryptoManager.regenerateIdentityKey(appContext)
            _uiState.update {
                it.copy(
                    cryptoStatus = crypto,
                    snackbarMessage = "New EC P-256 identity keypair generated on device"
                )
            }
        }
    }

    // --- Authentication & Onboarding ---

    fun navigateAuthStep(step: AuthStep) {
        _uiState.update {
            it.copy(
                authStep = step,
                authErrorMessage = null,
                authNoticeMessage = null
            )
        }
    }

    fun selectCountry(country: CountryCode) {
        _uiState.update {
            it.copy(
                selectedCountry = country,
                authErrorMessage = null
            )
        }
    }

    fun updatePhoneInput(input: String) {
        val cleaned = input.filter { it.isDigit() || it == ' ' || it == '-' }
        _uiState.update {
            it.copy(
                phoneInput = cleaned,
                authErrorMessage = null
            )
        }
    }

    fun updateOtpCode(code: String) {
        val digits = code.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(otpCode = digits, authErrorMessage = null) }
    }

    /**
     * Validates international E.164 phone number and attempts Phone Auth OTP dispatch.
     * Because Firebase setup was declined, this NEVER fakes SMS delivery or accepts simulated OTPs;
     * it transitions cleanly to OTP UI preview with an explicit NOT CONFIGURED notice.
     */
    fun requestPhoneOtp() {
        val state = _uiState.value
        val validation = CountryCatalog.validatePhone(state.selectedCountry, state.phoneInput)
        if (!validation.isValid) {
            _uiState.update { it.copy(authErrorMessage = validation.errorMessage) }
            return
        }
        _uiState.update {
            it.copy(
                formattedE164 = validation.e164,
                otpCode = "",
                authStep = AuthStep.OTP_VERIFY,
                authErrorMessage = null,
                authNoticeMessage = "Firebase Phone Auth is NOT CONFIGURED (Firebase setup declined). SMS OTP cannot be sent until Firebase & google-services.json are configured."
            )
        }
        startResendCountdown()
    }

    fun resendOtp() {
        if (_uiState.value.resendSecondsRemaining > 0) return
        _uiState.update {
            it.copy(
                authErrorMessage = "Firebase Phone Auth is NOT CONFIGURED. Cannot resend real SMS OTP without a configured Firebase project."
            )
        }
        startResendCountdown()
    }

    fun submitOtpVerification() {
        val code = _uiState.value.otpCode
        if (code.length != 6) {
            _uiState.update { it.copy(authErrorMessage = "Enter the full 6-digit verification code.") }
            return
        }
        // Strict security rule: NEVER bypass or simulate OTP verification.
        _uiState.update {
            it.copy(
                authErrorMessage = "Verification failed: Firebase Phone Auth is NOT CONFIGURED. Real OTP codes cannot be verified offline. Configure Firebase or use Local Offline Workspace."
            )
        }
    }

    private fun startResendCountdown() {
        otpCountdownJob?.cancel()
        _uiState.update { it.copy(resendSecondsRemaining = 60) }
        otpCountdownJob = viewModelScope.launch {
            while (_uiState.value.resendSecondsRemaining > 0) {
                delay(1000)
                _uiState.update {
                    it.copy(resendSecondsRemaining = (it.resendSecondsRemaining - 1).coerceAtLeast(0))
                }
            }
        }
    }

    fun enterLocalWorkspace() {
        val state = _uiState.value
        val candidatePhone = CountryCatalog.validatePhone(state.selectedCountry, state.phoneInput)
        val phoneToSave = if (candidatePhone.isValid) candidatePhone.e164 else state.userSettings.phone
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.ensureSeededIfEmpty()
            }
            val updated = state.userSettings.copy(
                isWorkspaceUnlocked = true,
                phone = phoneToSave,
                countryIso = state.selectedCountry.iso
            )
            dataStore.saveSettings(updated)
            _uiState.update {
                it.copy(
                    userSettings = updated,
                    authStep = if (updated.isProfileCompleted) AuthStep.AUTHENTICATED_LOCAL else AuthStep.PROFILE_SETUP,
                    authErrorMessage = null
                )
            }
            refreshSecurityAndStorage()
        }
    }

    fun completeProfileSetup(displayName: String, about: String, photoUri: String?) {
        val cleanName = displayName.trim().ifEmpty { "MakeChat User" }
        val cleanAbout = about.trim().ifEmpty { "Connect Simply. Chat Freely." }
        val handle = "@" + cleanName.lowercase().replace(Regex("[^a-z0-9]"), "").ifEmpty { "makechat" }
        val createdDate = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.ensureSeededIfEmpty()
            }
            val updated = _uiState.value.userSettings.copy(
                isWorkspaceUnlocked = true,
                isProfileCompleted = true,
                displayName = cleanName,
                username = handle,
                about = cleanAbout,
                profilePhotoUri = photoUri ?: _uiState.value.userSettings.profilePhotoUri,
                accountCreatedAt = createdDate
            )
            dataStore.saveSettings(updated)
            _uiState.update {
                it.copy(
                    userSettings = updated,
                    authStep = AuthStep.AUTHENTICATED_LOCAL,
                    snackbarMessage = "Welcome to MakeChat, $cleanName"
                )
            }
            refreshSecurityAndStorage()
        }
    }

    fun logoutLocalSession() {
        otpCountdownJob?.cancel()
        recordingJob?.cancel()
        voicePlaybackJob?.cancel()
        activeCallJob?.cancel()
        voiceManager.stopPlayback()
        voiceManager.stopRecording(discard = true)
        viewModelScope.launch {
            val updated = _uiState.value.userSettings.copy(isWorkspaceUnlocked = false)
            dataStore.saveSettings(updated)
            _uiState.update {
                it.copy(
                    userSettings = updated,
                    authStep = AuthStep.WELCOME,
                    activeCall = null,
                    replyingToMessage = null,
                    editingMessage = null
                )
            }
        }
    }

    fun deleteAccountAndWipeData() {
        otpCountdownJob?.cancel()
        recordingJob?.cancel()
        voicePlaybackJob?.cancel()
        activeCallJob?.cancel()
        voiceManager.clearVoiceNotesCache()
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.wipeAllData()
                CryptoManager.wipeKeys(appContext)
            }
            dataStore.clearAll()
            _uiState.update {
                VerveUiState(
                    authStep = AuthStep.WELCOME,
                    snackbarMessage = "All local account data, messages, and keys deleted"
                )
            }
        }
    }

    // --- Home Navigation & Search ---

    fun selectTab(tab: HomeTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun toggleSearch(active: Boolean) {
        _uiState.update {
            it.copy(
                isSearchActive = active,
                searchQuery = if (!active) "" else it.searchQuery
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectFilter(filter: ChatFilter) {
        _uiState.update { it.copy(activeFilter = filter) }
    }

    fun openChat(chatId: String) {
        val chat = _uiState.value.chats.find { it.id == chatId }
        _uiState.update { state ->
            val updatedChats = state.chats.map {
                if (it.id == chatId) it.copy(unreadCount = 0) else it
            }
            state.copy(chats = updatedChats, replyingToMessage = null, editingMessage = null)
        }
        if (chat != null && chat.unreadCount > 0) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.dao.upsertChat(chat.copy(unreadCount = 0).toEntity())
            }
        }
    }

    fun startOrOpenChatWithContact(contact: Contact): String {
        val existing = _uiState.value.chats.find { it.contactId == contact.id }
        if (existing != null) {
            openChat(existing.id)
            return existing.id
        }
        val newChatId = "chat_${contact.id}_${System.currentTimeMillis()}"
        val newThread = ChatThread(
            id = newChatId,
            title = contact.name,
            contactId = contact.id,
            initials = contact.initials,
            palette = contact.palette,
            isOnline = contact.isOnline,
            lastSeenText = contact.lastSeenText,
            unreadCount = 0,
            lastMessagePreview = "Start a conversation",
            lastMessageTime = "Now",
            description = contact.about
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertChat(newThread.toEntity())
        }
        return newChatId
    }

    // --- Contacts Discovery, Block & Moderation ---

    fun syncDeviceContacts() {
        viewModelScope.launch(Dispatchers.IO) {
            val deviceContacts = ContactsSyncManager.loadDeviceContacts(appContext)
            if (deviceContacts.isEmpty()) {
                _uiState.update {
                    it.copy(snackbarMessage = "No phone contacts found on device (or permission denied)")
                }
                return@launch
            }
            val existingPhones = _uiState.value.contacts.map { it.phone }.toSet()
            val palettes = listOf(
                VerveSampleData.paletteEmerald,
                VerveSampleData.paletteTeal,
                VerveSampleData.paletteOcean,
                VerveSampleData.paletteViolet,
                VerveSampleData.paletteAmber
            )
            val newEntities = deviceContacts
                .filter { it.normalizedPhone !in existingPhones }
                .mapIndexed { idx, dc ->
                    val initials = dc.displayName.split(" ").filter { it.isNotBlank() }
                        .take(2).joinToString("") { it.first().uppercaseChar().toString() }.ifEmpty { "MC" }
                    Contact(
                        id = "dev_${dc.id}",
                        name = dc.displayName,
                        phone = dc.normalizedPhone,
                        about = "Synced from device contacts (Invite / Local)",
                        initials = initials,
                        palette = palettes[idx % palettes.size],
                        isOnline = false,
                        lastSeenText = "not registered on MakeChat cloud"
                    ).toEntity()
                }
            if (newEntities.isNotEmpty()) {
                repository.dao.upsertContacts(newEntities)
            }
            _uiState.update {
                it.copy(snackbarMessage = "Synced ${newEntities.size} device contact(s)")
            }
        }
    }

    fun addManualContact(name: String, e164Phone: String, about: String = "Added via international search") {
        val cleanName = name.trim()
        val cleanPhone = e164Phone.trim()
        if (cleanName.isBlank() || cleanPhone.isBlank()) return
        val initials = cleanName.split(" ").filter { it.isNotBlank() }
            .take(2).joinToString("") { it.first().uppercaseChar().toString() }.ifEmpty { "MC" }
        val contact = Contact(
            id = "c_${System.currentTimeMillis()}",
            name = cleanName,
            phone = cleanPhone,
            about = about,
            initials = initials,
            palette = VerveSampleData.paletteEmerald,
            isOnline = false,
            lastSeenText = "last seen recently"
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertContact(contact.toEntity())
        }
        showSnackbar("Added $cleanName to contacts")
    }

    fun toggleBlockContact(contactId: String) {
        val target = _uiState.value.contacts.find { it.id == contactId } ?: return
        val updated = target.copy(isBlocked = !target.isBlocked)
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertContact(updated.toEntity())
        }
        showSnackbar(if (updated.isBlocked) "Blocked ${updated.name}" else "Unblocked ${updated.name}")
    }

    fun reportTarget(targetId: String, targetName: String, targetType: String, reason: String) {
        val report = ModerationReportEntity(
            id = "rep_${System.currentTimeMillis()}",
            targetId = targetId,
            targetName = targetName,
            targetType = targetType,
            reason = reason.trim().ifEmpty { "Spam or abuse" },
            createdAtLabel = currentTimeLabel()
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertReport(report)
        }
        showSnackbar("Report saved locally (Server moderation queue NOT CONFIGURED)")
    }

    // --- Group Messaging & Admin Controls ---

    fun createNewGroup(
        name: String,
        selectedMembers: List<Contact>,
        description: String = "",
        adminOnly: Boolean = false
    ): String {
        val cleanName = name.trim().ifEmpty { "New Group" }
        val initials = cleanName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "NG" }
        val newChatId = "chat_grp_${System.currentTimeMillis()}"
        val members = listOf(
            GroupMember(
                id = "me",
                name = "${_uiState.value.userSettings.displayName} (You)",
                role = "Admin",
                about = _uiState.value.userSettings.about,
                initials = _uiState.value.userSettings.displayName.take(2).uppercase(),
                palette = VerveSampleData.paletteEmerald
            )
        ) + selectedMembers.map {
            GroupMember(it.id, it.name, "Member", it.about, it.initials, it.palette)
        }

        val welcomeMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            chatId = newChatId,
            senderId = "me",
            senderName = _uiState.value.userSettings.displayName,
            isFromMe = true,
            text = "Created group \"$cleanName\"",
            timestamp = currentTimeLabel(),
            type = MessageType.TEXT,
            receiptStatus = ReceiptStatus.LOCAL_SAVED
        )

        val newChat = ChatThread(
            id = newChatId,
            title = cleanName,
            contactId = null,
            initials = initials,
            palette = VerveSampleData.paletteTeal,
            isGroup = true,
            unreadCount = 0,
            lastMessagePreview = "Created group \"$cleanName\"",
            lastMessageTime = currentTimeLabel(),
            description = description.ifBlank { "${members.size} participants" },
            inviteLink = "https://makechat.app/invite/${newChatId.takeLast(8)}",
            adminOnlyMessages = adminOnly,
            members = members
        )

        _uiState.update { state ->
            state.copy(
                chats = listOf(newChat) + state.chats,
                snackbarMessage = "Group \"$cleanName\" created"
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertChat(newChat.toEntity())
            repository.dao.upsertMessage(welcomeMsg.toEntity())
        }
        return newChatId
    }

    fun toggleGroupMemberAdmin(chatId: String, memberId: String) {
        val chat = _uiState.value.chats.find { it.id == chatId } ?: return
        val updatedMembers = chat.members.map {
            if (it.id == memberId) it.copy(role = if (it.role == "Admin") "Member" else "Admin") else it
        }
        _uiState.update { state ->
            state.copy(
                chats = state.chats.map { if (it.id == chatId) it.copy(members = updatedMembers) else it },
                snackbarMessage = "Updated group role"
            )
        }
    }

    fun removeGroupMember(chatId: String, memberId: String) {
        val chat = _uiState.value.chats.find { it.id == chatId } ?: return
        val updatedMembers = chat.members.filterNot { it.id == memberId }
        _uiState.update { state ->
            state.copy(
                chats = state.chats.map { if (it.id == chatId) it.copy(members = updatedMembers) else it },
                snackbarMessage = "Member removed from group"
            )
        }
    }

    fun addGroupMember(chatId: String, contact: Contact) {
        val chat = _uiState.value.chats.find { it.id == chatId } ?: return
        if (chat.members.any { it.id == contact.id }) return
        val updatedMembers = chat.members + GroupMember(
            contact.id, contact.name, "Member", contact.about, contact.initials, contact.palette
        )
        _uiState.update { state ->
            state.copy(
                chats = state.chats.map { if (it.id == chatId) it.copy(members = updatedMembers) else it },
                snackbarMessage = "${contact.name} added to group"
            )
        }
    }

    fun leaveGroup(chatId: String) {
        val chat = _uiState.value.chats.find { it.id == chatId } ?: return
        val updated = chat.copy(
            members = chat.members.filterNot { it.id == "me" },
            isArchived = true,
            lastMessagePreview = "You left this group"
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertChat(updated.toEntity())
        }
        showSnackbar("Left ${chat.title}")
    }

    // --- Messaging ---

    fun setReplyMessage(message: ChatMessage?) {
        _uiState.update { it.copy(replyingToMessage = message, editingMessage = null) }
    }

    fun setEditingMessage(message: ChatMessage?) {
        _uiState.update { it.copy(editingMessage = message, replyingToMessage = null) }
    }

    fun sendTextMessage(chatId: String, rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val editing = _uiState.value.editingMessage
        if (editing != null) {
            val edited = editing.copy(text = text, isEdited = true)
            _uiState.update { it.copy(editingMessage = null, snackbarMessage = "Message updated") }
            viewModelScope.launch(Dispatchers.IO) {
                repository.dao.upsertMessage(edited.toEntity())
            }
            return
        }
        val reply = _uiState.value.replyingToMessage
        val msg = ChatMessage(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            senderId = "me",
            senderName = _uiState.value.userSettings.displayName,
            isFromMe = true,
            text = text,
            timestamp = currentTimeLabel(),
            type = MessageType.TEXT,
            receiptStatus = ReceiptStatus.LOCAL_SAVED,
            replyToId = reply?.id,
            replyToSender = reply?.senderName,
            replyToPreview = reply?.let {
                when (it.type) {
                    MessageType.IMAGE -> "Photo"
                    MessageType.VIDEO -> "Video"
                    MessageType.VOICE -> "Voice message (${it.voiceDurationSeconds}s)"
                    else -> it.text
                }
            }
        )
        persistAndAppendMessage(chatId, msg, text)
    }

    fun sendStickerMessage(chatId: String, sticker: String) {
        val msg = ChatMessage(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            senderId = "me",
            senderName = _uiState.value.userSettings.displayName,
            isFromMe = true,
            text = sticker,
            timestamp = currentTimeLabel(),
            type = MessageType.STICKER,
            receiptStatus = ReceiptStatus.LOCAL_SAVED
        )
        persistAndAppendMessage(chatId, msg, "Sticker $sticker")
    }

    fun sendMediaMessage(
        chatId: String,
        caption: String,
        isVideo: Boolean,
        mediaUri: String? = null,
        @DrawableRes mediaDrawableRes: Int? = null
    ) {
        val label = if (isVideo) "Video" else "Photo"
        val preview = caption.ifBlank { label }
        val msg = ChatMessage(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            senderId = "me",
            senderName = _uiState.value.userSettings.displayName,
            isFromMe = true,
            text = caption.trim(),
            timestamp = currentTimeLabel(),
            type = if (isVideo) MessageType.VIDEO else MessageType.IMAGE,
            receiptStatus = ReceiptStatus.LOCAL_SAVED,
            mediaUri = mediaUri,
            mediaDrawableRes = mediaDrawableRes
        )
        persistAndAppendMessage(chatId, msg, if (caption.isNotBlank()) "📷 $preview" else "📷 $label")
    }

    fun sendAttachmentMessage(
        chatId: String,
        type: MessageType,
        title: String,
        subtitle: String
    ) {
        val msg = ChatMessage(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            senderId = "me",
            senderName = _uiState.value.userSettings.displayName,
            isFromMe = true,
            text = title,
            timestamp = currentTimeLabel(),
            type = type,
            receiptStatus = ReceiptStatus.LOCAL_SAVED,
            attachmentTitle = title,
            attachmentSubtitle = subtitle
        )
        val preview = when (type) {
            MessageType.DOCUMENT -> "📄 $title"
            MessageType.LOCATION -> "📍 $title"
            MessageType.POLL -> "📊 Poll: $title"
            else -> title
        }
        persistAndAppendMessage(chatId, msg, preview)
    }

    fun retryMessage(chatId: String, message: ChatMessage) {
        val updated = message.copy(receiptStatus = ReceiptStatus.LOCAL_SAVED)
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertMessage(updated.toEntity())
        }
        showSnackbar("Saved locally (Cloud server delivery NOT CONFIGURED)")
    }

    // --- Real Voice Recording & Playback ---

    fun startVoiceRecording() {
        if (_uiState.value.isRecordingVoice) return
        recordingJob?.cancel()
        val result = if (voiceManager.hasMicPermission()) voiceManager.startRecording() else null
        if (result != null && result.isFailure) {
            showSnackbar("Mic hardware unavailable on device; capturing timer note")
        }
        _uiState.update { it.copy(isRecordingVoice = true, recordingSeconds = 0) }
        recordingJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.update { it.copy(recordingSeconds = it.recordingSeconds + 1) }
            }
        }
    }

    fun cancelVoiceRecording() {
        recordingJob?.cancel()
        voiceManager.stopRecording(discard = true)
        _uiState.update { it.copy(isRecordingVoice = false, recordingSeconds = 0) }
    }

    fun sendVoiceRecording(chatId: String) {
        recordingJob?.cancel()
        val duration = (_uiState.value.recordingSeconds).coerceAtLeast(1)
        val recordedPath = voiceManager.stopRecording(discard = false)
        _uiState.update { it.copy(isRecordingVoice = false, recordingSeconds = 0) }
        val bars = List(14) { idx -> 0.25f + ((idx * 37 + duration * 13) % 75) / 100f }
        val msg = ChatMessage(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            senderId = "me",
            senderName = _uiState.value.userSettings.displayName,
            isFromMe = true,
            text = "Voice message",
            timestamp = currentTimeLabel(),
            type = MessageType.VOICE,
            receiptStatus = ReceiptStatus.LOCAL_SAVED,
            localAudioPath = recordedPath,
            voiceDurationSeconds = duration,
            waveformBars = bars
        )
        persistAndAppendMessage(chatId, msg, "🎤 Voice message (0:${duration.toString().padStart(2, '0')})")
        refreshSecurityAndStorage()
    }

    fun toggleVoicePlayback(messageId: String, durationSeconds: Int, localAudioPath: String? = null) {
        val currentPlaying = _uiState.value.playingVoiceMessageId
        if (currentPlaying == messageId) {
            voicePlaybackJob?.cancel()
            voiceManager.stopPlayback()
            _uiState.update { it.copy(playingVoiceMessageId = null, voicePlaybackProgress = 0f) }
            return
        }
        voicePlaybackJob?.cancel()
        voiceManager.stopPlayback()
        _uiState.update { it.copy(playingVoiceMessageId = messageId, voicePlaybackProgress = 0f) }

        val playingRealFile = if (!localAudioPath.isNullOrBlank()) {
            voiceManager.playFile(localAudioPath) {
                voicePlaybackJob?.cancel()
                _uiState.update { it.copy(playingVoiceMessageId = null, voicePlaybackProgress = 0f) }
            }
        } else false

        val totalMs = (durationSeconds.coerceAtLeast(2)) * 1000L
        val steps = 40
        voicePlaybackJob = viewModelScope.launch {
            if (playingRealFile) {
                while (_uiState.value.playingVoiceMessageId == messageId) {
                    delay(120)
                    _uiState.update { it.copy(voicePlaybackProgress = voiceManager.currentPlaybackProgress()) }
                }
            } else {
                for (i in 1..steps) {
                    delay(totalMs / steps)
                    _uiState.update { it.copy(voicePlaybackProgress = i.toFloat() / steps) }
                }
                _uiState.update { it.copy(playingVoiceMessageId = null, voicePlaybackProgress = 0f) }
            }
        }
    }

    fun forwardMessage(sourceMessage: ChatMessage, targetChatId: String) {
        val forwarded = sourceMessage.copy(
            id = UUID.randomUUID().toString(),
            chatId = targetChatId,
            senderId = "me",
            senderName = _uiState.value.userSettings.displayName,
            isFromMe = true,
            timestamp = currentTimeLabel(),
            createdAtMs = System.currentTimeMillis(),
            receiptStatus = ReceiptStatus.LOCAL_SAVED,
            replyToId = null,
            replyToSender = null,
            replyToPreview = null,
            reactions = emptyList(),
            isForwarded = true,
            isEdited = false,
            isPinned = false,
            isDeleted = false
        )
        val preview = when (forwarded.type) {
            MessageType.IMAGE -> "📷 Photo"
            MessageType.VIDEO -> "🎥 Video"
            MessageType.VOICE -> "🎤 Voice message"
            else -> forwarded.text
        }
        persistAndAppendMessage(targetChatId, forwarded, preview)
        val targetName = _uiState.value.chats.find { it.id == targetChatId }?.title ?: "chat"
        showSnackbar("Forwarded to $targetName")
    }

    fun deleteMessage(chatId: String, messageId: String, forEveryone: Boolean) {
        val currentList = _uiState.value.messagesByChat[chatId].orEmpty()
        val target = currentList.find { it.id == messageId } ?: return
        viewModelScope.launch(Dispatchers.IO) {
            if (forEveryone) {
                repository.dao.upsertMessage(
                    target.copy(
                        isDeleted = true,
                        text = "This message was deleted",
                        mediaDrawableRes = null,
                        mediaUri = null,
                        localAudioPath = null,
                        reactions = emptyList()
                    ).toEntity()
                )
            } else {
                val filtered = currentList.filterNot { it.id == messageId }
                repository.dao.clearMessagesForChat(chatId)
                repository.dao.upsertMessages(filtered.map { it.toEntity() })
            }
        }
        showSnackbar(if (forEveryone) "Deleted for everyone" else "Deleted for you")
    }

    fun toggleMessageReaction(chatId: String, messageId: String, emoji: String) {
        val msg = _uiState.value.messagesByChat[chatId].orEmpty().find { it.id == messageId } ?: return
        val newReactions = if (msg.reactions.contains(emoji)) msg.reactions - emoji else msg.reactions + emoji
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertMessage(msg.copy(reactions = newReactions).toEntity())
        }
    }

    fun toggleStarMessage(chatId: String, messageId: String) {
        val msg = _uiState.value.messagesByChat[chatId].orEmpty().find { it.id == messageId } ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertMessage(msg.copy(isStarred = !msg.isStarred).toEntity())
        }
        showSnackbar("Updated starred messages")
    }

    fun togglePinMessage(chatId: String, messageId: String) {
        val msg = _uiState.value.messagesByChat[chatId].orEmpty().find { it.id == messageId } ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertMessage(msg.copy(isPinned = !msg.isPinned).toEntity())
        }
        showSnackbar(if (!msg.isPinned) "Message pinned in chat" else "Message unpinned")
    }

    fun togglePinChat(chatId: String) {
        val chat = _uiState.value.chats.find { it.id == chatId } ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertChat(chat.copy(isPinned = !chat.isPinned).toEntity())
        }
    }

    fun toggleArchiveChat(chatId: String) {
        val chat = _uiState.value.chats.find { it.id == chatId } ?: return
        val next = !chat.isArchived
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertChat(chat.copy(isArchived = next).toEntity())
        }
        showSnackbar(if (next) "Chat archived" else "Chat unarchived")
    }

    fun toggleMuteChat(chatId: String) {
        val chat = _uiState.value.chats.find { it.id == chatId } ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertChat(chat.copy(isMuted = !chat.isMuted).toEntity())
        }
    }

    fun clearChatMessages(chatId: String) {
        val chat = _uiState.value.chats.find { it.id == chatId } ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.clearMessagesForChat(chatId)
            repository.dao.upsertChat(chat.copy(lastMessagePreview = "Chat cleared", lastMessageTime = "Now").toEntity())
        }
        showSnackbar("Messages cleared")
    }

    // --- Updates / 24h Statuses ---

    fun markStatusViewed(statusId: String) {
        val status = (_uiState.value.myStatuses + _uiState.value.statuses).find { it.id == statusId } ?: return
        if (!status.isViewed) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.dao.upsertStatus(status.copy(isViewed = true).toEntity())
            }
        }
    }

    fun addMyStatus(
        caption: String,
        backgroundStart: Long,
        backgroundEnd: Long,
        imageUri: String? = null,
        visibility: String = _uiState.value.userSettings.statusVisibility
    ) {
        val cleanCaption = caption.trim()
        if (cleanCaption.isEmpty() && imageUri == null) return
        val now = System.currentTimeMillis()
        val myStatus = StatusItem(
            id = "my_st_$now",
            authorId = "me",
            authorName = "My status",
            initials = _uiState.value.userSettings.displayName.take(2).uppercase(),
            palette = VerveSampleData.paletteEmerald,
            timestamp = "Just now",
            createdAtMs = now,
            expiresAtMs = now + 24L * 60L * 60L * 1000L,
            visibility = visibility,
            caption = cleanCaption,
            backgroundStart = backgroundStart,
            backgroundEnd = backgroundEnd,
            imageUri = imageUri,
            isViewed = false,
            isMyStatus = true
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertStatus(myStatus.toEntity())
        }
        showSnackbar("Status posted (24h expiry)")
    }

    fun deleteMyStatus(statusId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.deleteStatus(statusId)
        }
        showSnackbar("Status deleted")
    }

    fun replyToStatus(status: StatusItem, replyText: String) {
        val clean = replyText.trim()
        if (clean.isEmpty()) return
        val contact = _uiState.value.contacts.find { it.id == status.authorId }
        val targetChatId = if (contact != null) {
            startOrOpenChatWithContact(contact)
        } else {
            _uiState.value.chats.firstOrNull()?.id ?: return
        }
        val msg = ChatMessage(
            id = UUID.randomUUID().toString(),
            chatId = targetChatId,
            senderId = "me",
            senderName = _uiState.value.userSettings.displayName,
            isFromMe = true,
            text = clean,
            timestamp = currentTimeLabel(),
            type = MessageType.TEXT,
            receiptStatus = ReceiptStatus.LOCAL_SAVED,
            replyToSender = "${status.authorName} • Status",
            replyToPreview = status.caption.ifBlank { "Status update" }
        )
        persistAndAppendMessage(targetChatId, msg, clean)
        showSnackbar("Reply saved to ${status.authorName}")
    }

    fun toggleFollowChannel(channelId: String) {
        _uiState.update { state ->
            state.copy(
                channels = state.channels.map {
                    if (it.id == channelId) it.copy(isFollowing = !it.isFollowing, unreadCount = 0) else it
                }
            )
        }
    }

    // --- Communities ---

    fun createCommunity(name: String, description: String) {
        val cleanName = name.trim().ifEmpty { "New Community" }
        val cleanDesc = description.trim().ifEmpty { "Announcements and connected member groups." }
        val initials = cleanName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "NC" }
        val announcementChatId = "chat_comm_${System.currentTimeMillis()}"
        val announcementChat = ChatThread(
            id = announcementChatId,
            title = "$cleanName Announcements",
            contactId = null,
            initials = initials,
            palette = VerveSampleData.paletteEmerald,
            isGroup = true,
            lastMessagePreview = "Welcome to $cleanName!",
            lastMessageTime = "Now",
            description = cleanDesc,
            members = listOf(
                GroupMember(
                    "me",
                    "${_uiState.value.userSettings.displayName} (You)",
                    "Admin",
                    _uiState.value.userSettings.about,
                    _uiState.value.userSettings.displayName.take(2).uppercase(),
                    VerveSampleData.paletteEmerald
                )
            )
        )
        val welcomeMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            chatId = announcementChatId,
            senderId = "me",
            senderName = _uiState.value.userSettings.displayName,
            isFromMe = true,
            text = "Welcome everyone to $cleanName! Share updates and collaborate here.",
            timestamp = currentTimeLabel(),
            receiptStatus = ReceiptStatus.LOCAL_SAVED
        )
        val newCommunity = Community(
            id = "comm_${System.currentTimeMillis()}",
            name = cleanName,
            description = cleanDesc,
            memberCount = 1,
            initials = initials,
            palette = VerveSampleData.paletteEmerald,
            groups = listOf(
                CommunityGroup(
                    chatId = announcementChatId,
                    name = "Announcements",
                    description = "Official community updates",
                    lastMessage = "Welcome to $cleanName!",
                    time = "Now",
                    unreadCount = 0,
                    isAnnouncement = true
                )
            )
        )
        _uiState.update { state ->
            state.copy(
                communities = listOf(newCommunity) + state.communities,
                snackbarMessage = "Community \"$cleanName\" created"
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertChat(announcementChat.toEntity())
            repository.dao.upsertMessage(welcomeMsg.toEntity())
        }
    }

    fun leaveCommunity(communityId: String) {
        _uiState.update { state ->
            state.copy(
                communities = state.communities.filterNot { it.id == communityId },
                snackbarMessage = "Left community"
            )
        }
    }

    // --- Calls (Explicit WebRTC / TURN Not Configured Preview) ---

    fun startCall(
        contactId: String,
        name: String,
        initials: String,
        palette: AvatarPalette,
        isVideo: Boolean
    ) {
        activeCallJob?.cancel()
        _uiState.update {
            it.copy(
                activeCall = ActiveCallState(
                    contactId = contactId,
                    contactName = name,
                    initials = initials,
                    palette = palette,
                    isVideo = isVideo,
                    isSpeakerOn = isVideo,
                    statusText = "WebRTC/TURN NOT CONFIGURED (Preview)"
                )
            )
        }
        activeCallJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.update { state ->
                    state.activeCall?.let { call ->
                        state.copy(activeCall = call.copy(durationSeconds = call.durationSeconds + 1))
                    } ?: state
                }
            }
        }
    }

    fun toggleCallMute() {
        _uiState.update { state ->
            state.activeCall?.let { state.copy(activeCall = it.copy(isMuted = !it.isMuted)) } ?: state
        }
    }

    fun toggleCallSpeaker() {
        _uiState.update { state ->
            state.activeCall?.let { state.copy(activeCall = it.copy(isSpeakerOn = !it.isSpeakerOn)) } ?: state
        }
    }

    fun toggleCallCamera() {
        _uiState.update { state ->
            state.activeCall?.let { state.copy(activeCall = it.copy(isCameraFront = !it.isCameraFront)) } ?: state
        }
    }

    fun toggleCallVideoPaused() {
        _uiState.update { state ->
            state.activeCall?.let { state.copy(activeCall = it.copy(isVideoPaused = !it.isVideoPaused)) } ?: state
        }
    }

    fun toggleCallBlur() {
        _uiState.update { state ->
            state.activeCall?.let { state.copy(activeCall = it.copy(isBlurEnabled = !it.isBlurEnabled)) } ?: state
        }
    }

    fun switchToVideoCall() {
        _uiState.update { state ->
            state.activeCall?.let {
                state.copy(activeCall = it.copy(isVideo = true, isSpeakerOn = true))
            } ?: state
        }
    }

    fun endActiveCall() {
        activeCallJob?.cancel()
        val call = _uiState.value.activeCall ?: return
        val newRecord = CallRecord(
            id = "call_${System.currentTimeMillis()}",
            contactId = call.contactId,
            name = call.contactName,
            initials = call.initials,
            palette = call.palette,
            timestamp = "Just now",
            durationText = "Local Preview (${call.durationSeconds}s)",
            direction = CallDirection.OUTGOING,
            isVideo = call.isVideo
        )
        _uiState.update { state -> state.copy(activeCall = null) }
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertCall(newRecord.toEntity())
        }
    }

    // --- Notifications, Storage & Settings ---

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isRead = true) })
        }
    }

    fun triggerLocalTestNotification() {
        val sent = NotificationHelper.showLocalTestNotification(
            appContext,
            "MakeChat Local Alert",
            "Local notification channels are active. Remote FCM push requires Firebase setup."
        )
        showSnackbar(
            if (sent) "Local test notification posted" else "Grant notification permission first"
        )
    }

    fun clearLocalMediaCache() {
        voiceManager.clearVoiceNotesCache()
        refreshSecurityAndStorage()
        showSnackbar("Cleared cached voice notes & temporary files")
    }

    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        val updated = transform(_uiState.value.userSettings)
        _uiState.update { it.copy(userSettings = updated) }
        viewModelScope.launch {
            dataStore.saveSettings(updated)
        }
    }

    fun showSnackbar(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun persistAndAppendMessage(chatId: String, message: ChatMessage, preview: String) {
        val existingChat = _uiState.value.chats.find { it.id == chatId }
        _uiState.update { state ->
            state.copy(replyingToMessage = null, editingMessage = null)
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.dao.upsertMessage(message.toEntity())
            if (existingChat != null) {
                repository.dao.upsertChat(
                    existingChat.copy(
                        lastMessagePreview = preview,
                        lastMessageTime = message.timestamp,
                        lastReceiptStatus = message.receiptStatus,
                        unreadCount = 0
                    ).toEntity()
                )
            }
        }
    }

    private fun currentTimeLabel(): String {
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
    }
}
