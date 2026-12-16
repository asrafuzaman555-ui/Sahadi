package com.example.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.nio.charset.StandardCharsets
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.spec.ECGenParameterSpec
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class DeviceCryptoStatus(
    val keyAlias: String,
    val algorithm: String,
    val safetyNumber: String,
    val hardwareBacked: Boolean,
    val lastVerificationPassed: Boolean
)

/**
 * Standard JCA / AndroidKeyStore cryptographic helper using reviewed primitives:
 * - EC (secp256r1 / P-256) identity keypair
 * - SHA-256 safety number fingerprint
 * - AES/GCM/NoPadding authenticated payload verification
 *
 * Note: Multi-device Signal/X3DH prekey server distribution requires Firebase backend provisioning.
 */
object CryptoManager {

    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val IDENTITY_KEY_ALIAS = "makechat_ec_identity_v1"
    private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128
    private const val GCM_IV_BYTES = 12

    fun getOrCreateDeviceIdentity(context: Context): DeviceCryptoStatus {
        val prefs = context.applicationContext.getSharedPreferences("makechat_crypto_meta", Context.MODE_PRIVATE)
        val cachedSafety = prefs.getString("safety_number", null)
        if (!cachedSafety.isNullOrBlank()) {
            val verified = runAesGcmRoundTripTest()
            return DeviceCryptoStatus(
                keyAlias = IDENTITY_KEY_ALIAS,
                algorithm = "EC P-256 (secp256r1) + AES-256-GCM",
                safetyNumber = cachedSafety,
                hardwareBacked = prefs.getBoolean("hardware_backed", false),
                lastVerificationPassed = verified
            )
        }

        val (encodedPublic, hwBacked) = generateIdentityPublicBytes()
        val safety = formatSafetyNumber(encodedPublic)
        prefs.edit()
            .putString("safety_number", safety)
            .putBoolean("hardware_backed", hwBacked)
            .apply()

        val verified = runAesGcmRoundTripTest()
        return DeviceCryptoStatus(
            keyAlias = IDENTITY_KEY_ALIAS,
            algorithm = "EC P-256 (secp256r1) + AES-256-GCM",
            safetyNumber = safety,
            hardwareBacked = hwBacked,
            lastVerificationPassed = verified
        )
    }

    fun regenerateIdentityKey(context: Context): DeviceCryptoStatus {
        runCatching {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (ks.containsAlias(IDENTITY_KEY_ALIAS)) {
                ks.deleteEntry(IDENTITY_KEY_ALIAS)
            }
        }
        context.applicationContext
            .getSharedPreferences("makechat_crypto_meta", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
        return getOrCreateDeviceIdentity(context)
    }

    fun wipeKeys(context: Context) {
        runCatching {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (ks.containsAlias(IDENTITY_KEY_ALIAS)) {
                ks.deleteEntry(IDENTITY_KEY_ALIAS)
            }
        }
        context.applicationContext
            .getSharedPreferences("makechat_crypto_meta", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }

    fun runAesGcmRoundTripTest(samplePlaintext: String = "MakeChat-E2EE-Verify"): Boolean {
        return try {
            val keyGen = KeyGenerator.getInstance("AES")
            keyGen.init(256)
            val secretKey: SecretKey = keyGen.generateKey()

            val iv = ByteArray(GCM_IV_BYTES).also { SecureRandom().nextBytes(it) }
            val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
            val ciphertext = cipher.doFinal(samplePlaintext.toByteArray(StandardCharsets.UTF_8))

            val decryptCipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
            decryptCipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
            val decrypted = String(decryptCipher.doFinal(ciphertext), StandardCharsets.UTF_8)
            decrypted == samplePlaintext
        } catch (_: Exception) {
            false
        }
    }

    private fun generateIdentityPublicBytes(): Pair<ByteArray, Boolean> {
        try {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (ks.containsAlias(IDENTITY_KEY_ALIAS)) {
                val cert = ks.getCertificate(IDENTITY_KEY_ALIAS)
                if (cert != null) return cert.publicKey.encoded to true
            }
            val kpg = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, ANDROID_KEYSTORE)
            val spec = KeyGenParameterSpec.Builder(
                IDENTITY_KEY_ALIAS,
                KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
            )
                .setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1"))
                .setDigests(KeyProperties.DIGEST_SHA256)
                .build()
            kpg.initialize(spec)
            val pair = kpg.generateKeyPair()
            return pair.public.encoded to true
        } catch (_: Exception) {
            // Fallback for Robolectric/JVM environments without AndroidKeyStore provider
            val kpg = KeyPairGenerator.getInstance("EC")
            kpg.initialize(ECGenParameterSpec("secp256r1"))
            val pair = kpg.generateKeyPair()
            return pair.public.encoded to false
        }
    }

    fun formatSafetyNumber(publicKeyBytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(publicKeyBytes)
        val digits = StringBuilder()
        var idx = 0
        while (digits.length < 30) {
            val b1 = digest[idx % digest.size].toInt() and 0xFF
            val b2 = digest[(idx + 1) % digest.size].toInt() and 0xFF
            val block = ((b1 shl 8) or b2) % 100000
            digits.append(block.toString().padStart(5, '0'))
            idx += 2
        }
        return digits.toString().chunked(5).joinToString(" ")
    }
}
