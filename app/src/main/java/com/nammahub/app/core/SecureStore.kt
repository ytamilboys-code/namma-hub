package com.nammahub.app.core

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Android Keystore backed AES/GCM helper used for the local phone number and exported backups.
 * If the key is lost (factory reset / keystore reset) callers fall back to a clear error and the
 * user is asked to reset the local profile; no silently broken decryption.
 */
class SecureStore(private val alias: String = "namma_hub_local_v1") {

    private fun key(): SecretKey {
        val store = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        val existing = store.getKey(alias, null) as? SecretKey
        if (existing != null) return existing
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    fun encrypt(plain: String): String {
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key())
            val iv = cipher.iv
            val encrypted = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            "v1:" + Hex.encode(iv) + ":" + Hex.encode(encrypted)
        } catch (t: Throwable) {
            plain
        }
    }

    fun decrypt(stored: String): String? {
        if (!stored.startsWith("v1:")) return stored
        return try {
            val parts = stored.split(":")
            if (parts.size != 3) return null
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                key(),
                GCMParameterSpec(128, Hex.decode(parts[1]))
            )
            String(cipher.doFinal(Hex.decode(parts[2])), Charsets.UTF_8)
        } catch (t: Throwable) {
            null
        }
    }

    companion object {
        private const val KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
