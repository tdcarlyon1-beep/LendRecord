package com.carlyonapps.lendrecord.data.backup

import com.carlyonapps.lendrecord.core.security.BackupCrypto
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException

/**
 * Part 19.6 — the outer container a .lrbk backup file is written as, around
 * the AES-GCM ciphertext from [BackupCrypto]. Plain [DataOutputStream]/
 * [DataInputStream] (always big-endian, so there's no platform-endianness
 * ambiguity reading this back) rather than any serialization library.
 *
 * Layout:
 *   [4 bytes]  magic "LRBK" (ASCII)
 *   [1 byte]   container format version
 *   [4 bytes]  salt length, [salt]
 *   [4 bytes]  iv length, [iv]
 *   [4 bytes]  ciphertext length, [ciphertext]
 */
internal object BackupContainer {
    private val MAGIC = byteArrayOf('L'.code.toByte(), 'R'.code.toByte(), 'B'.code.toByte(), 'K'.code.toByte())
    const val CONTAINER_VERSION = 1

    class NotALendRecordBackupException : IOException("Not a recognised LendRecord backup file")
    class UnsupportedContainerVersionException(val foundVersion: Int) : IOException("Unsupported backup container version $foundVersion")

    fun write(encrypted: BackupCrypto.Encrypted): ByteArray {
        val out = ByteArrayOutputStream()
        DataOutputStream(out).use { data ->
            data.write(MAGIC)
            data.writeByte(CONTAINER_VERSION)
            data.writeInt(encrypted.salt.size); data.write(encrypted.salt)
            data.writeInt(encrypted.iv.size); data.write(encrypted.iv)
            data.writeInt(encrypted.ciphertext.size); data.write(encrypted.ciphertext)
        }
        return out.toByteArray()
    }

    /** @throws NotALendRecordBackupException if [bytes] isn't one of our containers.
     *  @throws UnsupportedContainerVersionException if it's a newer container format than this app understands. */
    fun read(bytes: ByteArray): BackupCrypto.Encrypted {
        try {
            DataInputStream(ByteArrayInputStream(bytes)).use { data ->
                val magic = ByteArray(4).also { data.readFully(it) }
                if (!magic.contentEquals(MAGIC)) throw NotALendRecordBackupException()
                val version = data.readUnsignedByte()
                if (version > CONTAINER_VERSION) throw UnsupportedContainerVersionException(version)
                val salt = ByteArray(data.readInt()).also { data.readFully(it) }
                val iv = ByteArray(data.readInt()).also { data.readFully(it) }
                val ciphertext = ByteArray(data.readInt()).also { data.readFully(it) }
                return BackupCrypto.Encrypted(salt, iv, ciphertext)
            }
        } catch (e: NotALendRecordBackupException) {
            throw e
        } catch (e: UnsupportedContainerVersionException) {
            throw e
        } catch (e: IOException) {
            // Truncated/corrupted input ran off the end of one of the length-prefixed
            // fields above — same user-facing meaning as a bad magic number.
            throw NotALendRecordBackupException()
        }
    }
}
