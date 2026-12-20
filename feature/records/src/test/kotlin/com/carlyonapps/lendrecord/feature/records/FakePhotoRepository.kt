package com.carlyonapps.lendrecord.feature.records

import com.carlyonapps.lendrecord.domain.model.Photo
import com.carlyonapps.lendrecord.domain.model.PhotoPurpose
import com.carlyonapps.lendrecord.domain.repository.PhotoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** Hand-written fake: [addPhoto] is the only member AddRecordViewModel calls. */
class FakePhotoRepository : PhotoRepository {
    /** Source URIs that should fail (simulating a bad/corrupt photo), matching
     *  AddRecordViewModel's documented "one bad photo shouldn't lose the saved
     *  record" behaviour. */
    var failUris: Set<String> = emptySet()

    val addedPhotos = mutableListOf<Pair<String, String>>() // loanRecordId to sourceUri

    override fun observeForLoan(loanRecordId: String): Flow<List<Photo>> = emptyFlow()

    override suspend fun addPhoto(loanRecordId: String, purpose: PhotoPurpose, sourceUri: String): Photo {
        if (sourceUri in failUris) throw RuntimeException("fake photo failure: $sourceUri")
        addedPhotos += loanRecordId to sourceUri
        return Photo(id = "photo-$sourceUri", filePath = "/fake/$sourceUri", purpose = purpose, createdAt = 0L)
    }

    override suspend fun deletePhoto(photoId: String): Unit = TODO("not used by AddRecordViewModelTest")
    override suspend fun deletePhotosForLoan(loanRecordId: String): Unit = TODO("not used by AddRecordViewModelTest")
}
