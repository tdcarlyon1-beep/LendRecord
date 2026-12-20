package com.carlyonapps.lendrecord.domain.repository

import com.carlyonapps.lendrecord.domain.model.Photo
import com.carlyonapps.lendrecord.domain.model.PhotoPurpose
import kotlinx.coroutines.flow.Flow

/**
 * Part 15 — photos are copied into app-private storage immediately on capture
 * or selection, never referenced by their original content:// / file:// URI,
 * so they survive the source being deleted and work offline (Part 19.5).
 */
interface PhotoRepository {
    fun observeForLoan(loanRecordId: String): Flow<List<Photo>>

    /** [sourceUri] is whatever the camera/gallery picker returned (a content:// URI
     *  as a string). The bytes are copied into app-private storage before the
     *  Photo row is written — [sourceUri] itself is never persisted. */
    suspend fun addPhoto(loanRecordId: String, purpose: PhotoPurpose, sourceUri: String): Photo

    suspend fun deletePhoto(photoId: String)
    suspend fun deletePhotosForLoan(loanRecordId: String)
}
