package com.example.first_app.crypto

import com.lambdapioneer.argon2kt.Argon2Kt
import com.lambdapioneer.argon2kt.Argon2Mode
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import java.nio.ByteBuffer

object KeyDerivation {
    private val argon2 = Argon2Kt()

    /**
     * Derives a 32-byte hash using Argon2id.
     * Parameters: 64MB Memory, 3 Iterations, 1 Parallelism.
     */
    fun deriveArgon2Hash(password: String, salt: ByteArray): ByteArray {
        val result = argon2.hash(
            mode = Argon2Mode.ARGON2_ID,
            password = password.toByteArray(),
            salt = salt,
            tCostInIterations = 3,
            mCostInKibibyte = 65536, // 64 MB
            parallelism = 1,
            hashLengthInBytes = 32
        )
        
        // Convert ByteBuffer to ByteArray
        val buffer = result.rawHash
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        return bytes
    }

    /**
     * Combines two hashes securely using HMAC-SHA256.
     * finalKeyMaterial = HMAC_SHA256(key=hash1, data=hash2)
     */
    fun combineHashes(hash1: ByteArray, hash2: ByteArray): ByteArray {
        val hmac = Mac.getInstance("HmacSHA256")
        val secretKey = SecretKeySpec(hash1, "HmacSHA256")
        hmac.init(secretKey)
        return hmac.doFinal(hash2)
    }
}
