package com.carlyonapps.lendrecord.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.carlyonapps.lendrecord.core.database.LendRecordDatabase
import com.carlyonapps.lendrecord.core.database.entity.LoanLifecycleState
import com.carlyonapps.lendrecord.core.database.entity.PhotoEntity
import com.carlyonapps.lendrecord.core.security.BackupCrypto
import com.carlyonapps.lendrecord.data.backup.BACKUP_SCHEMA_VERSION
import com.carlyonapps.lendrecord.data.backup.BackupContainer
import com.carlyonapps.lendrecord.data.backup.BackupPayload
import com.carlyonapps.lendrecord.data.backup.ParsedPhotoEntry
import com.carlyonapps.lendrecord.data.backup.buildBackupJson
import com.carlyonapps.lendrecord.data.backup.parseBackupJson
import com.carlyonapps.lendrecord.domain.repository.BackupRepository
import com.carlyonapps.lendrecord.domain.repository.ReminderScheduler
import com.carlyonapps.lendrecord.domain.repository.RestoreResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.GeneralSecurityException
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import com.carlyonapps.lendrecord.core.database.entity.LoanDirection as DbDirection
import com.carlyonapps.lendrecord.domain.model.LoanDirection as DomainLoanDirection

private const val ZIP_DATA_JSON_ENTRY = "data.json"

/**
 * Part 19.6. Lives in `data` (not `core:security`) because it needs both the
 * DAOs and the app's photo-file directory, neither of which the pure-crypto
 * `core:security` module has access to. The actual crypto and container
 * framing are delegated to [BackupCrypto]/[BackupContainer]; this class is
 * just the "what gets encrypted" and "where do the bytes come from/go" glue.
 */
class BackupRepositoryImpl(
    private val appContext: Context,
    private val database: LendRecordDatabase,
    private val reminderScheduler: ReminderScheduler,
) : BackupRepository {

    private val photosDir: File by lazy {
        File(appContext.filesDir, "photos").apply { if (!exists()) mkdirs() }
    }

    override suspend fun createBackup(password: String): ByteArray = withContext(Dispatchers.IO) {
        val payload = database.withTransaction {
            BackupPayload(
                categories = database.categoryDao().getAllForBackup(),
                people = database.personDao().getAllForBackup(),
                items = database.itemDao().getAllForBackup(),
                loanRecords = database.loanRecordDao().getAllForBackup(),
                accessories = database.accessoryDao().getAllForBackup(),
                photos = database.photoDao().getAllForBackup(),
                reminders = database.reminderDao().getAllForBackup(),
            )
        }

        // One zip entry per photo file, named by the photo's own row id so a
        // restore can match bytes back to the right PhotoEntity without
        // trusting any absolute path captured on (possibly) a different device.
        val photoZipEntryNames = payload.photos.associate { photo ->
            val extension = File(photo.filePath).extension.ifEmpty { "jpg" }
            photo.id to "photos/${photo.id}.$extension"
        }

        val json = buildBackupJson(payload, photoZipEntryNames)

        val zipBytes = ByteArrayOutputStream().also { buffer ->
            ZipOutputStream(buffer).use { zip ->
                zip.putNextEntry(ZipEntry(ZIP_DATA_JSON_ENTRY))
                zip.write(json.toString().toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                for (photo in payload.photos) {
                    val file = File(photo.filePath)
                    if (!file.exists()) continue // a photo row whose file went missing — skip rather than fail the whole backup
                    zip.putNextEntry(ZipEntry(photoZipEntryNames.getValue(photo.id)))
                    file.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }.toByteArray()

        val encrypted = BackupCrypto.encrypt(zipBytes, password)
        BackupContainer.write(encrypted)
    }

    override suspend fun restoreBackup(password: String, backupData: ByteArray): RestoreResult = withContext(Dispatchers.IO) {
        val encrypted = try {
            BackupContainer.read(backupData)
        } catch (e: BackupContainer.UnsupportedContainerVersionException) {
            return@withContext RestoreResult.UnsupportedVersion(e.foundVersion)
        } catch (e: BackupContainer.NotALendRecordBackupException) {
            return@withContext RestoreResult.WrongPasswordOrCorrupted
        }

        val zipBytes = try {
            BackupCrypto.decrypt(encrypted.ciphertext, password, encrypted.salt, encrypted.iv)
        } catch (e: GeneralSecurityException) {
            return@withContext RestoreResult.WrongPasswordOrCorrupted
        }

        val zipEntries = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                zipEntries[entry.name] = zip.readBytes()
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        val dataJsonBytes = zipEntries[ZIP_DATA_JSON_ENTRY]
            ?: return@withContext RestoreResult.WrongPasswordOrCorrupted // decrypted fine but isn't a backup zip we recognise

        val parsed = try {
            parseBackupJson(JSONObject(String(dataJsonBytes, Charsets.UTF_8)))
        } catch (e: JSONException) {
            return@withContext RestoreResult.WrongPasswordOrCorrupted
        }

        if (parsed.schemaVersion > BACKUP_SCHEMA_VERSION) {
            return@withContext RestoreResult.UnsupportedVersion(parsed.schemaVersion)
        }

        // Replace every photo file on disk before touching the database, so a
        // failure partway through never leaves the DB and the files disagreeing.
        photosDir.listFiles()?.forEach { it.delete() }
        val restoredPhotos = parsed.photoEntries.mapNotNull { entry -> restorePhotoFile(entry, zipEntries) }

        database.withTransaction {
            // Deleting loan_records cascades to accessories/photos/reminders
            // (their FKs declare onDelete = CASCADE); people can't be deleted
            // while loan_records still reference them (onDelete = RESTRICT),
            // so loan_records must go first and people last.
            database.loanRecordDao().deleteAllForRestore()
            database.itemDao().deleteAllForRestore()
            database.personDao().deleteAllForRestore()
            database.categoryDao().deleteAllForRestore()

            database.categoryDao().insertAllForRestore(parsed.payload.categories)
            database.personDao().insertAllForRestore(parsed.payload.people)
            database.itemDao().insertAllForRestore(parsed.payload.items)
            database.loanRecordDao().insertAllForRestore(parsed.payload.loanRecords)
            database.accessoryDao().insertAllForRestore(parsed.payload.accessories)
            database.photoDao().insertAllForRestore(restoredPhotos)
            // Restored as already-cancelled: the WorkManager job each row's
            // workRequestId pointed at no longer exists after a restore.
            // Active loans get a fresh reminder scheduled below instead,
            // the same way LoanRepositoryImpl.createLoan() already does.
            database.reminderDao().insertAllForRestore(parsed.payload.reminders.map { it.copy(isCancelled = true) })
        }

        for (loan in parsed.payload.loanRecords) {
            if (loan.state != LoanLifecycleState.ACTIVE) continue
            val itemName = parsed.payload.items.find { it.id == loan.itemId }?.name ?: continue
            reminderScheduler.scheduleForLoan(
                loanRecordId = loan.id,
                itemName = itemName,
                direction = loan.direction.toDomainForBackup(),
                expectedReturnDate = loan.expectedReturnDate,
            )
        }

        RestoreResult.Success
    }

    private fun restorePhotoFile(entry: ParsedPhotoEntry, zipEntries: Map<String, ByteArray>): PhotoEntity? {
        val bytes = zipEntries[entry.zipEntryName] ?: return null // the backup's JSON mentions a photo whose bytes never made it into the zip — skip it
        val fileName = entry.zipEntryName.substringAfterLast('/')
        val destFile = File(photosDir, fileName)
        destFile.writeBytes(bytes)
        return PhotoEntity(
            id = entry.id,
            loanRecordId = entry.loanRecordId,
            personId = entry.personId,
            purpose = entry.purpose,
            filePath = destFile.absolutePath,
            createdAt = entry.createdAt,
        )
    }

    // Local alias to the same mapping LoanRepositoryImpl/Mappers.kt use, kept
    // private here to avoid pulling the whole Mappers.kt surface into this file.
    private fun DbDirection.toDomainForBackup() =
        if (this == DbDirection.LENT) DomainLoanDirection.LENT else DomainLoanDirection.BORROWED
}
