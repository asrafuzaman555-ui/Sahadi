# MakeChat (মেকচ্যাট) — Android Messaging Platform

> **Connect Simply. Chat Freely.**

MakeChat is a native Kotlin + Jetpack Compose (Material Design 3) international messaging application built with MVVM, `StateFlow`, Room SQLite, DataStore Preferences, Android KeyStore cryptography, and real device media/contacts/notification integrations.

---

## Current Integration & Capability Matrix

Because **Firebase provisioning was declined** during project setup, all cloud-dependent infrastructure is explicitly marked **`NOT CONFIGURED`** in both the app UI and this documentation—never simulated or faked:

| Feature / Subsystem | Current Status | Notes |
|---|---|---|
| Local Messages, Groups, Contacts, Calls, 24h Statuses | **Active on Device** | Persisted in Room SQLite (`makechat_local.db`) |
| Theme, Bilingual English / বাংলা (`Bengali`), RTL (`العربية`), Privacy Settings | **Active on Device** | Persisted in Jetpack DataStore Preferences |
| International Country Selector (`+880` Bangladesh default) & E.164 Validation | **Active on Device** | 30+ countries, leading trunk `0` normalization |
| Device Identity Keypair (`EC secp256r1`) & `AES-256-GCM` Self-Test | **Active on Device** | `AndroidKeyStore` (with JCA fallback on JVM) |
| Voice Note Recording & Playback | **Active on Device** | `MediaRecorder` (`.m4a` AAC) + `MediaPlayer` + `RECORD_AUDIO` runtime permission |
| Photo/Video & Document Pickers | **Active on Device** | `PickVisualMedia` (zero storage permission) + `OpenDocument` |
| Phonebook Contact Sync | **Active on Device** | `ContactsContract` + `READ_CONTACTS` runtime permission |
| Android Notification Channels | **Active on Device** | `NotificationManager` channels + `POST_NOTIFICATIONS` runtime permission |
| Firebase Phone Auth (SMS OTP) | **NOT CONFIGURED** | OTP screen validates input and blocks fake verification until Firebase is configured |
| Cloud Firestore Real-Time Multi-User Sync | **NOT CONFIGURED** | Reference schema & rules provided in `/backend/` |
| Firebase Storage Private Media Hosting | **NOT CONFIGURED** | Reference rules provided in `/backend/storage.rules` |
| Firebase Cloud Messaging (Remote Push) | **NOT CONFIGURED** | Reference trigger provided in `/backend/functions/index.js` |
| WebRTC / TURN Live Audio & Video Calling | **NOT CONFIGURED** | Call UI + local preview + local call log active; remote media signaling not configured |
| Cross-Device E2EE Prekey Exchange (Signal Protocol) | **NOT CONFIGURED** | Local EC keys active; server prekey bundle distribution requires backend + `libsignal` |

---

## Project Architecture

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Edge-to-edge host, Localization, RTL, Auth gate, NavHost
├── auth/CountryCatalog.kt           # 30+ country dial codes (+880 default), E.164 normalization & audit
├── i18n/MakeChatStrings.kt          # English & Bengali (মেকচ্যাট) localized string table
├── media/DeviceServices.kt          # VoiceAudioManager, ContactsSyncManager, NotificationHelper
├── security/CryptoManager.kt        # AndroidKeyStore EC P-256 keys, SHA-256 safety numbers, AES-GCM
├── model/MessagingModels.kt         # Domain models, HomeTab, ChatFilter, UserSettings
├── data/
│   ├── SettingsDataStore.kt         # Persistent user preferences
│   ├── VerveSampleData.kt           # Initial workspace seed catalog
│   └── local/                       # Room Entities, DAOs, MakeChatDatabase, MakeChatRepository
├── viewmodel/VerveViewModel.kt      # Unidirectional StateFlow state & Room/device coordination
└── ui/
    ├── theme/                       # MakeChat green palette (#16A765, #087F50, #DDF8E9), Type, Theme
    ├── components/                  # Original geometric MakeChat symbol, lockups, avatars, badges
    └── screens/                     # AuthScreens, HomeScreen, ChatScreen, Updates, Communities, Calls, Contacts, Notifications, Settings, BrandIdentity

backend/                             # Unprovisioned reference templates (NOT deployed)
├── firebase-blueprint.json          # 19 Firestore collection schemas
├── firestore.rules                  # Zero-trust participant-scoped security rules
├── storage.rules                    # Authenticated media upload rules
└── functions/index.js               # FCM push, 24h status purge, moderation & deletion triggers
```

---

## Enabling Firebase & Live Cloud Infrastructure (Developer Setup)

1. **Create a Firebase Project & Register Android App**:
   - Package / `applicationId`: `com.aistudio.vervemessaging.qmxrzt`
   - Download `google-services.json` into `app/google-services.json`.
   - Uncomment the Firebase dependencies in `app/build.gradle.kts` (`firebase-auth`, `firebase-firestore`, `firebase-storage`, `firebase-messaging`).
2. **Phone Authentication & Billing**:
   - Enable **Phone** sign-in provider in Firebase Console -> Authentication.
   - Add **SHA-1** and **SHA-256** fingerprints from your debug and release keystores.
   - Enable **Play Integrity API** in Google Cloud Console.
   - Note: Live international SMS OTP delivery requires Firebase **Blaze** billing above free daily SMS quotas.
3. **Deploy Reference Rules & Functions**:
   - Review `/backend/firestore.rules`, `/backend/storage.rules`, and `/backend/functions/index.js`.
   - Deploy with Firebase CLI (`firebase deploy --only firestore:rules,storage,functions`).
4. **WebRTC & TURN Server**:
   - Configure a `coturn` STUN/TURN cluster (e.g., UDP/TCP/TLS on ports `3478` / `5349`) and plug ICE server credentials into a WebRTC client SDK (`io.getstream:stream-webrtc-android`).
5. **Cross-Device End-to-End Encryption**:
   - Integrate `org.signal:libsignal-android` with the `encryption_public_keys` collection for X3DH + Double Ratchet session setup before claiming cross-device E2EE.

---

## Building & Testing

Run local JVM + Robolectric unit tests:
```bash
./gradlew :app:testDebugUnitTest
```

Build a debug APK:
```bash
./gradlew :app:assembleDebug
```
