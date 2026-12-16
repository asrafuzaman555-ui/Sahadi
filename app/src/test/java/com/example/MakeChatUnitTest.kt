package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.auth.CountryCatalog
import com.example.auth.ServiceConfigState
import com.example.data.local.ChatMessageEntity
import com.example.data.local.MakeChatDatabase
import com.example.data.local.MakeChatRepository
import com.example.data.local.StatusEntity
import com.example.security.CryptoManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MakeChatUnitTest {

    private lateinit var context: Context
    private lateinit var db: MakeChatDatabase
    private lateinit var repository: MakeChatRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, MakeChatDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = MakeChatRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `country catalog defaults to Bangladesh and formats E164 accurately`() {
        val bd = CountryCatalog.bangladesh
        assertEquals("+880", bd.dialCode)
        assertEquals("BD", bd.iso)

        // Leading trunk zero normalization for Bangladesh (+880 01712345678 -> +8801712345678)
        val bdResult = CountryCatalog.validatePhone(bd, "01712345678")
        assertTrue(bdResult.isValid)
        assertEquals("+8801712345678", bdResult.e164)

        val bdWithoutZero = CountryCatalog.validatePhone(bd, "1712 345 678")
        assertTrue(bdWithoutZero.isValid)
        assertEquals("+8801712345678", bdWithoutZero.e164)

        // US & GB validation
        val us = CountryCatalog.allCountries.first { it.iso == "US" }
        val usResult = CountryCatalog.validatePhone(us, "(415) 555-0199")
        assertTrue(usResult.isValid)
        assertEquals("+14155550199", usResult.e164)

        val gb = CountryCatalog.allCountries.first { it.iso == "GB" }
        val gbResult = CountryCatalog.validatePhone(gb, "07700 900123")
        assertTrue(gbResult.isValid)
        assertEquals("+447700900123", gbResult.e164)

        // Invalid short / long numbers rejected
        val shortBd = CountryCatalog.validatePhone(bd, "17123")
        assertFalse(shortBd.isValid)
        assertNotNull(shortBd.errorMessage)

        val longBd = CountryCatalog.validatePhone(bd, "1712345678999")
        assertFalse(longBd.isValid)
        assertNotNull(longBd.errorMessage)

        // Masking
        assertEquals("+880 •••• 678", CountryCatalog.maskE164("+8801712345678"))
    }

    @Test
    fun `integration audit honestly reports unconfigured cloud services`() {
        val audit = CountryCatalog.buildIntegrationAudit()
        assertTrue(audit.isNotEmpty())
        val phoneAuth = audit.first { it.title.contains("Firebase Phone Authentication") }
        val firestore = audit.first { it.title.contains("Cloud Firestore") }
        val fcm = audit.first { it.title.contains("Firebase Cloud Messaging") }
        val webrtc = audit.first { it.title.contains("WebRTC") }
        val localCrypto = audit.first { it.title.contains("Local Device Keypair") }

        assertEquals(ServiceConfigState.NOT_CONFIGURED, phoneAuth.state)
        assertEquals(ServiceConfigState.NOT_CONFIGURED, firestore.state)
        assertEquals(ServiceConfigState.NOT_CONFIGURED, fcm.state)
        assertEquals(ServiceConfigState.NOT_CONFIGURED, webrtc.state)
        assertEquals(ServiceConfigState.LOCAL_ACTIVE, localCrypto.state)
    }

    @Test
    fun `crypto manager generates 60-digit safety number and passes AES-GCM self test`() {
        val status = CryptoManager.getOrCreateDeviceIdentity(context)
        assertEquals("EC P-256 (secp256r1) + AES-256-GCM", status.algorithm)
        assertTrue(status.lastVerificationPassed)
        val blocks = status.safetyNumber.split(" ")
        assertEquals(6, blocks.size)
        assertTrue(blocks.all { it.length == 5 && it.all(Char::isDigit) })

        val rotated = CryptoManager.regenerateIdentityKey(context)
        assertTrue(rotated.lastVerificationPassed)
        assertEquals(6, rotated.safetyNumber.split(" ").size)
        assertTrue(CryptoManager.runAesGcmRoundTripTest("MakeChat verification payload"))
    }

    @Test
    fun `room repository seeds data, stores messages, prunes expired statuses, and wipes cleanly`() = runBlocking {
        repository.ensureSeededIfEmpty()
        val seededChats = repository.dao.observeChats().first()
        assertTrue(seededChats.isNotEmpty())
        val firstChatId = seededChats.first().id

        // Insert and page-query a new message
        val now = System.currentTimeMillis()
        val msg = ChatMessageEntity(
            id = "test_msg_1",
            chatId = firstChatId,
            senderId = "me",
            senderName = "Me",
            isFromMe = true,
            text = "Hello MakeChat Room!",
            timestamp = "10:00 AM",
            createdAtMs = now + 10_000L,
            type = "TEXT",
            receiptStatus = "LOCAL_SAVED",
            replyToId = null,
            replyToSender = null,
            replyToPreview = null,
            mediaDrawableRes = null,
            mediaUri = null,
            localAudioPath = null,
            voiceDurationSeconds = 0,
            waveformCsv = "",
            attachmentTitle = null,
            attachmentSubtitle = null,
            reactionsCsv = "",
            isStarred = false,
            isForwarded = false,
            isEdited = false,
            isPinned = false,
            isDeleted = false
        )
        repository.dao.upsertMessage(msg)
        val page = repository.dao.getMessagesPage(firstChatId, limit = 10, offset = 0)
        assertEquals("test_msg_1", page.first().id)

        // Status 24h expiry pruning
        val expiredStatus = StatusEntity(
            id = "expired_status",
            authorId = "me",
            authorName = "Me",
            initials = "ME",
            startColor = 0xFF16A765,
            endColor = 0xFF087F50,
            timestamp = "Yesterday",
            createdAtMs = now - 90_000_000L,
            expiresAtMs = now - 1_000L,
            visibility = "My contacts",
            caption = "Expired",
            backgroundStart = 0xFF16A765,
            backgroundEnd = 0xFF087F50,
            imageRes = null,
            imageUri = null,
            isViewed = false,
            isMyStatus = true,
            reactionsCsv = ""
        )
        val freshStatus = expiredStatus.copy(
            id = "fresh_status",
            createdAtMs = now,
            expiresAtMs = now + 86_400_000L,
            caption = "Fresh"
        )
        repository.dao.upsertStatus(expiredStatus)
        repository.dao.upsertStatus(freshStatus)
        repository.dao.pruneExpiredStatuses(now)

        val activeStatuses = repository.dao.observeActiveStatuses(now).first()
        assertFalse(activeStatuses.any { it.id == "expired_status" })
        assertTrue(activeStatuses.any { it.id == "fresh_status" })

        // Wipe all data
        repository.wipeAllData()
        assertEquals(0, repository.dao.countChats())
        assertTrue(repository.dao.observeAllMessages().first().isEmpty())
        assertTrue(repository.dao.observeActiveStatuses(now).first().isEmpty())
    }
}
