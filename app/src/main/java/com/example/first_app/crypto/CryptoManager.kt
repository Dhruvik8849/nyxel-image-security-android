package com.example.first_app.crypto

import java.nio.ByteBuffer
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

object CryptoManager {
    private const val ALGORITHM = "AES/GCM/NoPadding"
    private const val TAG_LENGTH = 128
    private const val IV_LENGTH = 12
    private const val SALT_LENGTH = 16
    private val MAGIC_BYTES = "NYX1".toByteArray()
    private const val VERSION: Byte = 1

    fun encrypt(data: ByteArray, password1: String, password2: String): ByteArray {
        val salt = ByteArray(SALT_LENGTH).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(IV_LENGTH).also { SecureRandom().nextBytes(it) }

        // Derivation
        val hash1 = KeyDerivation.deriveArgon2Hash(password1, salt)
        val hash2 = KeyDerivation.deriveArgon2Hash(password2, salt)
        val finalKey = KeyDerivation.combineHashes(hash1, hash2)

        val cipher = Cipher.getInstance(ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(finalKey, "AES"), GCMParameterSpec(TAG_LENGTH, iv))
        val ciphertext = cipher.doFinal(data)

        // Package: MAGIC (4) + VERSION (1) + SALT (16) + IV (12) + CIPHERTEXT
        return ByteBuffer.allocate(MAGIC_BYTES.size + 1 + SALT_LENGTH + IV_LENGTH + ciphertext.size)
            .put(MAGIC_BYTES)
            .put(VERSION)
            .put(salt)
            .put(iv)
            .put(ciphertext)
            .array()
    }

    fun decrypt(encryptedData: ByteArray, password1: String, password2: String): ByteArray {
        val buffer = ByteBuffer.wrap(encryptedData)
        
        // Verify Magic Bytes
        val magic = ByteArray(MAGIC_BYTES.size)
        buffer.get(magic)
        if (!magic.contentEquals(MAGIC_BYTES)) {
            throw IllegalArgumentException("Invalid file format: Magic bytes mismatch")
        }

        // Verify Version
        val version = buffer.get()
        if (version != VERSION) {
            throw IllegalArgumentException("Unsupported file version: $version")
        }

        val salt = ByteArray(SALT_LENGTH)
        buffer.get(salt)

        val iv = ByteArray(IV_LENGTH)
        buffer.get(iv)

        val ciphertext = ByteArray(buffer.remaining())
        buffer.get(ciphertext)

        // Derivation
        val hash1 = KeyDerivation.deriveArgon2Hash(password1, salt)
        val hash2 = KeyDerivation.deriveArgon2Hash(password2, salt)
        val finalKey = KeyDerivation.combineHashes(hash1, hash2)

        val cipher = Cipher.getInstance(ALGORITHM)
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(finalKey, "AES"), GCMParameterSpec(TAG_LENGTH, iv))
        return cipher.doFinal(ciphertext)
    }
}
