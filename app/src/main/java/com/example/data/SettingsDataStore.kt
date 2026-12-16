package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.FontSizeOption
import com.example.model.UserSettings
import com.example.model.WallpaperTint
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.verveDataStore: DataStore<Preferences> by preferencesDataStore(name = "verve_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val WORKSPACE_UNLOCKED = booleanPreferencesKey("workspace_unlocked")
        val PROFILE_COMPLETED = booleanPreferencesKey("profile_completed")
        val LOCAL_USER_ID = stringPreferencesKey("local_user_id")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val USERNAME = stringPreferencesKey("username")
        val ABOUT = stringPreferencesKey("about")
        val PHONE = stringPreferencesKey("phone")
        val COUNTRY_ISO = stringPreferencesKey("country_iso")
        val ACCOUNT_CREATED_AT = stringPreferencesKey("account_created_at")
        val PROFILE_PHOTO_URI = stringPreferencesKey("profile_photo_uri")
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
        val LANGUAGE = stringPreferencesKey("language")
        val FONT_SIZE = stringPreferencesKey("font_size")
        val WALLPAPER_TINT = stringPreferencesKey("wallpaper_tint")
        val LAST_SEEN_VISIBILITY = stringPreferencesKey("last_seen_visibility")
        val ONLINE_STATUS_VISIBILITY = stringPreferencesKey("online_status_visibility")
        val PROFILE_PHOTO_VISIBILITY = stringPreferencesKey("profile_photo_visibility")
        val ABOUT_VISIBILITY = stringPreferencesKey("about_visibility")
        val STATUS_VISIBILITY = stringPreferencesKey("status_visibility")
        val CONTACT_DISCOVERY = booleanPreferencesKey("contact_discovery")
        val UNKNOWN_REQUESTS = booleanPreferencesKey("unknown_requests")
        val READ_RECEIPTS = booleanPreferencesKey("read_receipts")
        val DISAPPEARING_TIMER = stringPreferencesKey("disappearing_timer")
        val APP_LOCK = booleanPreferencesKey("app_lock")
        val SECURITY_NOTIFS = booleanPreferencesKey("security_notifs")
        val TWO_STEP = booleanPreferencesKey("two_step")
        val PASSKEY = booleanPreferencesKey("passkey")
        val CONVERSATION_TONES = booleanPreferencesKey("conversation_tones")
        val HIGH_PRIORITY_NOTIFS = booleanPreferencesKey("high_priority_notifs")
        val VIBRATE = booleanPreferencesKey("vibrate")
        val CALL_RINGTONE = stringPreferencesKey("call_ringtone")
        val ENTER_IS_SEND = booleanPreferencesKey("enter_is_send")
        val MEDIA_VISIBILITY = booleanPreferencesKey("media_visibility")
        val AUTO_DOWNLOAD_WIFI = booleanPreferencesKey("auto_download_wifi")
        val AUTO_DOWNLOAD_MOBILE = booleanPreferencesKey("auto_download_mobile")
        val LOW_DATA_CALLS = booleanPreferencesKey("low_data_calls")
    }

    val settingsFlow: Flow<UserSettings> = context.verveDataStore.data.map { prefs ->
        UserSettings(
            isWorkspaceUnlocked = prefs[Keys.WORKSPACE_UNLOCKED] ?: false,
            isProfileCompleted = prefs[Keys.PROFILE_COMPLETED] ?: false,
            localUserId = prefs[Keys.LOCAL_USER_ID] ?: "local_user_1",
            displayName = prefs[Keys.DISPLAY_NAME] ?: "MakeChat User",
            username = prefs[Keys.USERNAME] ?: "@makechat",
            about = prefs[Keys.ABOUT] ?: "Connect Simply. Chat Freely.",
            phone = prefs[Keys.PHONE] ?: "+8801712345678",
            countryIso = prefs[Keys.COUNTRY_ISO] ?: "BD",
            accountCreatedAt = prefs[Keys.ACCOUNT_CREATED_AT] ?: "Dec 16, 2026",
            profilePhotoUri = prefs[Keys.PROFILE_PHOTO_URI]?.takeIf { it.isNotBlank() },
            themePreference = prefs[Keys.THEME_PREFERENCE]?.let {
                runCatching { ThemePreference.valueOf(it) }.getOrNull()
            } ?: ThemePreference.SYSTEM,
            language = prefs[Keys.LANGUAGE] ?: "English",
            fontSizeOption = prefs[Keys.FONT_SIZE]?.let {
                runCatching { FontSizeOption.valueOf(it) }.getOrNull()
            } ?: FontSizeOption.MEDIUM,
            wallpaperTint = prefs[Keys.WALLPAPER_TINT]?.let {
                runCatching { WallpaperTint.valueOf(it) }.getOrNull()
            } ?: WallpaperTint.CLASSIC,
            lastSeenVisibility = prefs[Keys.LAST_SEEN_VISIBILITY] ?: "My contacts",
            onlineStatusVisibility = prefs[Keys.ONLINE_STATUS_VISIBILITY] ?: "Everyone",
            profilePhotoVisibility = prefs[Keys.PROFILE_PHOTO_VISIBILITY] ?: "Everyone",
            aboutVisibility = prefs[Keys.ABOUT_VISIBILITY] ?: "My contacts",
            statusVisibility = prefs[Keys.STATUS_VISIBILITY] ?: "My contacts",
            contactDiscoveryEnabled = prefs[Keys.CONTACT_DISCOVERY] ?: true,
            unknownMessageRequests = prefs[Keys.UNKNOWN_REQUESTS] ?: true,
            readReceiptsEnabled = prefs[Keys.READ_RECEIPTS] ?: true,
            disappearingTimer = prefs[Keys.DISAPPEARING_TIMER] ?: "Off",
            appLockEnabled = prefs[Keys.APP_LOCK] ?: false,
            securityNotificationsEnabled = prefs[Keys.SECURITY_NOTIFS] ?: true,
            twoStepEnabled = prefs[Keys.TWO_STEP] ?: false,
            passkeyEnabled = prefs[Keys.PASSKEY] ?: false,
            conversationTones = prefs[Keys.CONVERSATION_TONES] ?: true,
            highPriorityNotifications = prefs[Keys.HIGH_PRIORITY_NOTIFS] ?: true,
            vibrateEnabled = prefs[Keys.VIBRATE] ?: true,
            callRingtone = prefs[Keys.CALL_RINGTONE] ?: "Emerald Chime",
            enterIsSend = prefs[Keys.ENTER_IS_SEND] ?: false,
            mediaVisibility = prefs[Keys.MEDIA_VISIBILITY] ?: true,
            autoDownloadWifi = prefs[Keys.AUTO_DOWNLOAD_WIFI] ?: true,
            autoDownloadMobile = prefs[Keys.AUTO_DOWNLOAD_MOBILE] ?: false,
            lowDataCalls = prefs[Keys.LOW_DATA_CALLS] ?: false
        )
    }

    suspend fun saveSettings(settings: UserSettings) {
        context.verveDataStore.edit { prefs ->
            prefs[Keys.WORKSPACE_UNLOCKED] = settings.isWorkspaceUnlocked
            prefs[Keys.PROFILE_COMPLETED] = settings.isProfileCompleted
            prefs[Keys.LOCAL_USER_ID] = settings.localUserId
            prefs[Keys.DISPLAY_NAME] = settings.displayName
            prefs[Keys.USERNAME] = settings.username
            prefs[Keys.ABOUT] = settings.about
            prefs[Keys.PHONE] = settings.phone
            prefs[Keys.COUNTRY_ISO] = settings.countryIso
            prefs[Keys.ACCOUNT_CREATED_AT] = settings.accountCreatedAt
            prefs[Keys.PROFILE_PHOTO_URI] = settings.profilePhotoUri ?: ""
            prefs[Keys.THEME_PREFERENCE] = settings.themePreference.name
            prefs[Keys.LANGUAGE] = settings.language
            prefs[Keys.FONT_SIZE] = settings.fontSizeOption.name
            prefs[Keys.WALLPAPER_TINT] = settings.wallpaperTint.name
            prefs[Keys.LAST_SEEN_VISIBILITY] = settings.lastSeenVisibility
            prefs[Keys.ONLINE_STATUS_VISIBILITY] = settings.onlineStatusVisibility
            prefs[Keys.PROFILE_PHOTO_VISIBILITY] = settings.profilePhotoVisibility
            prefs[Keys.ABOUT_VISIBILITY] = settings.aboutVisibility
            prefs[Keys.STATUS_VISIBILITY] = settings.statusVisibility
            prefs[Keys.CONTACT_DISCOVERY] = settings.contactDiscoveryEnabled
            prefs[Keys.UNKNOWN_REQUESTS] = settings.unknownMessageRequests
            prefs[Keys.READ_RECEIPTS] = settings.readReceiptsEnabled
            prefs[Keys.DISAPPEARING_TIMER] = settings.disappearingTimer
            prefs[Keys.APP_LOCK] = settings.appLockEnabled
            prefs[Keys.SECURITY_NOTIFS] = settings.securityNotificationsEnabled
            prefs[Keys.TWO_STEP] = settings.twoStepEnabled
            prefs[Keys.PASSKEY] = settings.passkeyEnabled
            prefs[Keys.CONVERSATION_TONES] = settings.conversationTones
            prefs[Keys.HIGH_PRIORITY_NOTIFS] = settings.highPriorityNotifications
            prefs[Keys.VIBRATE] = settings.vibrateEnabled
            prefs[Keys.CALL_RINGTONE] = settings.callRingtone
            prefs[Keys.ENTER_IS_SEND] = settings.enterIsSend
            prefs[Keys.MEDIA_VISIBILITY] = settings.mediaVisibility
            prefs[Keys.AUTO_DOWNLOAD_WIFI] = settings.autoDownloadWifi
            prefs[Keys.AUTO_DOWNLOAD_MOBILE] = settings.autoDownloadMobile
            prefs[Keys.LOW_DATA_CALLS] = settings.lowDataCalls
        }
    }

    suspend fun clearAll() {
        context.verveDataStore.edit { it.clear() }
    }
}
