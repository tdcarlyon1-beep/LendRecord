package com.carlyonapps.lendrecord.data.repository

import android.content.Context
import android.net.Uri
import com.carlyonapps.lendrecord.core.database.dao.PhotoDao
import com.carlyonapps.lendrecord.core.database.entity.PhotoEntity
import com.carlyonapps.lendrecord.domain.model.Photo
import com.carlyonapps.lendrecord.domain.model.PhotoPurpose
import com.carlyonapps.lendrecord.domain.repository.PhotoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Part 15 — copies the picked/captured image into this app's private "photos"
 * directory (never kept by reference to the source content:// URI, which the
 * camera app or gallery can revoke or delete at any time) and stores only the
 * resulting on-disk path. Offline-first, no network involved.
 */
class PhotoRepositoryImpl(
    private val appContext: Context,
    private val photoDao: PhotoDao,
) : PhotoRepository {

    private val photosDir: File by lazy {
        File(appContext.filesDir, "photos").apply { if (!exists()) mkdirs() }
    }

    override fun observeForLoan(loanRecordId: String): Flow<List<Photo>> =
        photoDao.observeForLoan(loanRecordId).map { list -> list.map { it.toDomain() } }

    override suspend fun addPhoto(loanRecordId: String, purpose: PhotoPurpose, sourceUri: String): Photo =
        withContext(Dispatchers.IO) {
            val destFile = File(photosDir, "${UUID.randomUUID()}.jpg")
            appContext.contentResolver.openInputStream(Uri.parse(sourceUri))?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Could not read the selected photo — it may have been removed.")

            val entity = PhotoEntity(
                id = UUID.randomUUID().toString(),
                loanRecordId = loanRecordId,
                personId = null,
                purpose = purpose.toDb(),
                filePath = destFile.absolutePath,
                createdAt = System.currentTimeMillis(),
            )
            photoDao.insert(entity)
            entity.toDomain()
        }

    override suspend fun deletePhoto(photoId: String) = withContext(Dispatchers.IO) {
        photoDao.getById(photoId)?.let { File(it.filePath).delete() }
        photoDao.deleteById(photoId)
        Unit
    }

    override suspend fun deletePhotosForLoan(loanRecordId: String) = withContext(Dispatchers.IO) {
        photoDao.filePathsForLoan(loanRecordId).forEach { path -> File(path).delete() }
        photoDao.deleteForLoan(loanRecordId)
        Unit
    }
}
