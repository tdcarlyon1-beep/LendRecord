package com.carlyonapps.lendrecord.core.security

import java.security.GeneralSecurityException
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Part 19.6 — encrypted manual backup. Password-based AES-256-GCM, with the
 * key derived from the user's password via PBKDF2-HMAC-SHA256. Pure
 * javax.crypto/java.security (part of the JDK/Android SDK already) rather
 * than a new dependency — this is the long-stable, textbook-standard JCA
 * combination for password-based encryption, not anything exotic that would
 * be a risk to get right unverified with no compiler or device in reach.
 *
 * GCM gives authenticated encryption: a wrong password or any tampering with
 * the ciphertext makes [decrypt] throw rather than silently handing back
 * garbage, so BackupRepositoryImpl can tell "wrong password" apart from a
 * genuine I/O error.
 */
object BackupCrypto {
    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val AES_TRANSFORMATION = "AES/GCM/NoPadding"
    private const val KEY_LENGTH_BITS = 256
    private const val GCM_TAG_LENGTH_BITS = 128
    private const val PBKDF2_ITERATIONS = 150_000

    const val SALT_LENGTH_BYTES = 16
    const val IV_LENGTH_BYTES = 12

    data class Encrypted(val salt: ByteArray, val iv: ByteArray, val ciphertext: ByteArray)

    fun encrypt(plaintext: ByteArray, password: String): Encrypted {
        val random = SecureRandom()
        val salt = ByteArray(SALT_LENGTH_BYTES).also { random.nextBytes(it) }
        val iv = ByteArray(IV_LENGTH_BYTES).also { random.nextBytes(it) }
        val key = deriveKey(password, salt)
        val cipher = Cipher.getInstance(AES_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
        return Encrypted(salt, iv, cipher.doFinal(plaintext))
    }

    /**
     * @throws GeneralSecurityException (specifically [javax.crypto.AEADBadTagException])
     * on a wrong password or corrupted/tampered ciphertext — GCM's authentication
     * tag check fails before any plaintext is ever produced.
     */
    @Throws(GeneralSecurityException::class)
    fun decrypt(ciphertext: ByteArray, password: String, salt: ByteArray, iv: ByteArray): ByteArray {
        val key = deriveKey(password, salt)
        val cipher = Cipher.getInstance(AES_TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
        return cipher.doFinal(ciphertext)
    }

    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        return SecretKeySpec(factory.generateSecret(spec).encoded, "AES")
    }
}
