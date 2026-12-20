package com.carlyonapps.lendrecord.domain.repository

/** Part 19.6 — encrypted manual backup & restore. */
sealed class RestoreResult {
    data object Success : RestoreResult()

    /** Covers both a genuinely wrong password and a corrupted/tampered file —
     *  AES-GCM can't tell these apart, and neither can the caller, so the UI
     *  shows one generic message for both rather than guessing which it was. */
    data object WrongPasswordOrCorrupted : RestoreResult()

    /** The file is a real LendRecord backup, but from a newer app version
     *  than this one understands. */
    data class UnsupportedVersion(val foundVersion: Int) : RestoreResult()
}

interface BackupRepository {
    /** Encrypts and packages all of the user's data, including photo files,
     *  into one opaque container the caller can write anywhere (share sheet,
     *  SAF file picker, etc). */
    suspend fun createBackup(password: String): ByteArray

    /** Decrypts [backupData] and replaces ALL current data with what's
     *  inside. This cannot be undone — callers must get explicit
     *  confirmation from the user before calling this. */
    suspend fun restoreBackup(password: String, backupData: ByteArray): RestoreResult
}
