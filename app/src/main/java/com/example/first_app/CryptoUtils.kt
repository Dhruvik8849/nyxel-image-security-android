package com.example.first_app

import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import java.security.SecureRandom

object CryptoUtils {

    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val AES_ALGORITHM = "AES"
    private const val CIPHER_TRANSFORMATION = "AES/GCM/NoPadding"
    private const val SALT_LENGTH = 16
    private const val IV_LENGTH = 12
    private const val KEY_LENGTH = 256
    private const val ITERATIONS = 150_000
    private const val GCM_TAG_LENGTH = 128

    private fun deriveKey(password: String, salt: ByteArray): SecretKey {
        val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        val tmp = factory.generateSecret(spec)
        spec.clearPassword()
        return SecretKeySpec(tmp.encoded, AES_ALGORITHM)
    }

    fun encrypt(imageBytes: ByteArray, password: String): ByteArray {
        val rng = SecureRandom()
        val salt = ByteArray(SALT_LENGTH).also { rng.nextBytes(it) }
        val iv = ByteArray(IV_LENGTH).also { rng.nextBytes(it) }
        val key = deriveKey(password, salt)
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))
        val ciphertext = cipher.doFinal(imageBytes)
        return salt + iv + ciphertext
    }

    @Throws(AEADBadTagException::class, IllegalArgumentException::class)
    fun decrypt(encryptedBytes: ByteArray, password: String): ByteArray {
        if (encryptedBytes.size < SALT_LENGTH + IV_LENGTH + 1) {
            throw IllegalArgumentException("File is too small or corrupted.")
        }
        val salt = encryptedBytes.copyOfRange(0, SALT_LENGTH)
        val iv = encryptedBytes.copyOfRange(SALT_LENGTH, SALT_LENGTH + IV_LENGTH)
        val ciphertext = encryptedBytes.copyOfRange(SALT_LENGTH + IV_LENGTH, encryptedBytes.size)
        val key = deriveKey(password, salt)
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))
        return cipher.doFinal(ciphertext)
    }
}
