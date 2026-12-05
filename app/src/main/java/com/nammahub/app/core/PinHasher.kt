package com.nammahub.app.core

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Salted PBKDF2-HMAC-SHA256 PIN / security-answer hashing. The PIN itself is never stored.
 * Pure JVM code so the security rules are covered by unit tests.
 */
object PinHasher {
    const val ITERATIONS = 120_000
    const val KEY_BITS = 256

    fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Hex.encode(bytes)
    }

    fun hash(secret: String, saltHex: String): String {
        require(secret.isNotEmpty()) { "Secret must not be empty" }
        val salt = Hex.decode(saltHex)
        val spec = PBEKeySpec(secret.toCharArray(), salt, ITERATIONS, KEY_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return try {
            Hex.encode(factory.generateSecret(spec).encoded)
        } finally {
            spec.clearPassword()
        }
    }

    fun verify(secret: String, saltHex: String, expectedHashHex: String): Boolean {
        val actual = hash(secret, saltHex)
        return MessageDigest.isEqual(
            Hex.decode(actual),
            Hex.decode(expectedHashHex)
        )
    }
}

object Hex {
    private val digits = "0123456789abcdef".toCharArray()

    fun encode(bytes: ByteArray): String {
        val out = CharArray(bytes.size * 2)
        for (i in bytes.indices) {
            val v = bytes[i].toInt() and 0xFF
            out[i * 2] = digits[v ushr 4]
            out[i * 2 + 1] = digits[v and 0x0F]
        }
        return String(out)
    }

    fun decode(hex: String): ByteArray {
        require(hex.length % 2 == 0) { "Invalid hex" }
        val out = ByteArray(hex.length / 2)
        for (i in out.indices) {
            val hi = Character.digit(hex[i * 2], 16)
            val lo = Character.digit(hex[i * 2 + 1], 16)
            require(hi >= 0 && lo >= 0) { "Invalid hex" }
            out[i] = ((hi shl 4) or lo).toByte()
        }
        return out
    }
}
