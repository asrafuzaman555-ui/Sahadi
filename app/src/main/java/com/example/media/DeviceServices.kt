package com.example.media

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.provider.ContactsContract
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.auth.CountryCatalog
import java.io.File

data class DevicePhoneContact(
    val id: String,
    val displayName: String,
    val normalizedPhone: String
)

class VoiceAudioManager(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var activeFile: File? = null

    fun hasMicPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun startRecording(): Result<File> {
        return try {
            stopRecording(discard = true)
            val dir = File(context.filesDir, "voice_notes").apply { mkdirs() }
            val outFile = File(dir, "vn_${System.currentTimeMillis()}.m4a")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64000)
                setAudioSamplingRate(32000)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            recorder = mr
            activeFile = outFile
            Result.success(outFile)
        } catch (e: Exception) {
            stopRecording(discard = true)
            Result.failure(e)
        }
    }

    fun stopRecording(discard: Boolean = false): String? {
        val file = activeFile
        try {
            recorder?.apply {
                stop()
                reset()
                release()
            }
        } catch (_: Exception) {
            runCatching { recorder?.release() }
        } finally {
            recorder = null
            activeFile = null
        }
        return if (discard) {
            runCatching { file?.delete() }
            null
        } else {
            file?.takeIf { it.exists() && it.length() > 0 }?.absolutePath
        }
    }

    fun playFile(path: String, onCompleted: () -> Unit): Boolean {
        stopPlayback()
        val file = File(path)
        if (!file.exists()) return false
        return try {
            player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                setOnCompletionListener { onCompleted() }
                start()
            }
            true
        } catch (_: Exception) {
            stopPlayback()
            false
        }
    }

    fun currentPlaybackProgress(): Float {
        val p = player ?: return 0f
        return try {
            if (p.duration > 0) (p.currentPosition.toFloat() / p.duration.toFloat()).coerceIn(0f, 1f) else 0f
        } catch (_: Exception) {
            0f
        }
    }

    fun stopPlayback() {
        runCatching {
            player?.apply {
                if (isPlaying) stop()
                reset()
                release()
            }
        }
        player = null
    }

    fun totalVoiceNotesBytes(): Long {
        val dir = File(context.filesDir, "voice_notes")
        return dir.listFiles()?.sumOf { it.length() } ?: 0L
    }

    fun clearVoiceNotesCache() {
        stopPlayback()
        File(context.filesDir, "voice_notes").deleteRecursively()
    }
}

object ContactsSyncManager {
    fun hasContactsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun loadDeviceContacts(context: Context, limit: Int = 50): List<DevicePhoneContact> {
        if (!hasContactsPermission(context)) return emptyList()
        val results = mutableListOf<DevicePhoneContact>()
        val seenPhones = mutableSetOf<String>()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        runCatching {
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val nameCol = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numCol = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                while (cursor.moveToNext() && results.size < limit) {
                    val id = cursor.getString(idCol) ?: continue
                    val name = cursor.getString(nameCol)?.trim().orEmpty()
                    val rawNumber = cursor.getString(numCol)?.trim().orEmpty()
                    if (name.isBlank() || rawNumber.isBlank()) continue
                    val normalized = CountryCatalog.formatToE164(CountryCatalog.bangladesh, rawNumber)
                    if (seenPhones.add(normalized)) {
                        results.add(DevicePhoneContact(id = id, displayName = name, normalizedPhone = normalized))
                    }
                }
            }
        }
        return results
    }
}

object NotificationHelper {
    const val CHANNEL_MESSAGES = "makechat_messages"
    const val CHANNEL_CALLS = "makechat_calls"
    const val CHANNEL_COMMUNITIES = "makechat_communities"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_MESSAGES,
                    "Personal & Group Messages",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Incoming MakeChat message alerts" },
                NotificationChannel(
                    CHANNEL_CALLS,
                    "Voice & Video Calls",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Incoming and missed MakeChat calls" },
                NotificationChannel(
                    CHANNEL_COMMUNITIES,
                    "Communities & Updates",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Community announcements and status replies" }
            )
            channels.forEach { manager.createNotificationChannel(it) }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showLocalTestNotification(context: Context, title: String, body: String): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannels(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false
        val notification = NotificationCompat.Builder(context, CHANNEL_MESSAGES)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        manager.notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
        return true
    }
}
