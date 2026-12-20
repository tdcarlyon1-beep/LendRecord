package com.carlyonapps.lendrecord.data.backup

import com.carlyonapps.lendrecord.core.database.entity.AccessoryEntity
import com.carlyonapps.lendrecord.core.database.entity.CategoryEntity
import com.carlyonapps.lendrecord.core.database.entity.ItemCondition
import com.carlyonapps.lendrecord.core.database.entity.ItemEntity
import com.carlyonapps.lendrecord.core.database.entity.LoanDirection
import com.carlyonapps.lendrecord.core.database.entity.LoanLifecycleState
import com.carlyonapps.lendrecord.core.database.entity.LoanRecordEntity
import com.carlyonapps.lendrecord.core.database.entity.PersonEntity
import com.carlyonapps.lendrecord.core.database.entity.PhotoEntity
import com.carlyonapps.lendrecord.core.database.entity.PhotoPurpose
import com.carlyonapps.lendrecord.core.database.entity.ReminderEntity
import org.json.JSONArray
import org.json.JSONObject

/**
 * Part 19.6 — plain `org.json` (already part of the Android SDK) rather than
 * kotlinx.serialization: the project doesn't register the Kotlin
 * serialization compiler plugin anywhere, and wiring that up for the first
 * time is unverifiable build-config risk with no compiler in this sandbox.
 * org.json is more to write by hand but every line of it is ordinary,
 * uncontroversial, already-available API.
 */

internal const val BACKUP_SCHEMA_VERSION = 1

internal data class BackupPayload(
    val categories: List<CategoryEntity>,
    val people: List<PersonEntity>,
    val items: List<ItemEntity>,
    val loanRecords: List<LoanRecordEntity>,
    val accessories: List<AccessoryEntity>,
    val photos: List<PhotoEntity>,
    val reminders: List<ReminderEntity>,
)

private fun JSONObject.putOrNull(key: String, value: Any?) {
    if (value != null) put(key, value)
}

private fun JSONObject.optStringOrNull(key: String): String? = if (has(key) && !isNull(key)) getString(key) else null
private fun JSONObject.optLongOrNull(key: String): Long? = if (has(key) && !isNull(key)) getLong(key) else null
private fun JSONObject.optDoubleOrNull(key: String): Double? = if (has(key) && !isNull(key)) getDouble(key) else null
private fun JSONObject.optBooleanOrNull(key: String): Boolean? = if (has(key) && !isNull(key)) getBoolean(key) else null

private fun <T> JSONArray.map(transform: (JSONObject) -> T): List<T> = buildList {
    for (i in 0 until this@map.length()) add(transform(this@map.getJSONObject(i)))
}

private fun CategoryEntity.toJson() = JSONObject().apply {
    put("id", id); put("name", name); put("isUserDefined", isUserDefined); put("sortOrder", sortOrder)
}
private fun JSONObject.toCategoryEntity() = CategoryEntity(
    id = getString("id"), name = getString("name"),
    isUserDefined = getBoolean("isUserDefined"), sortOrder = getInt("sortOrder"),
)

private fun PersonEntity.toJson() = JSONObject().apply {
    put("id", id); put("name", name)
    putOrNull("phone", phone); putOrNull("email", email); putOrNull("address", address)
    putOrNull("photoPath", photoPath); putOrNull("notes", notes)
    put("isFavourite", isFavourite); put("isArchived", isArchived); put("createdAt", createdAt)
}
private fun JSONObject.toPersonEntity() = PersonEntity(
    id = getString("id"), name = getString("name"),
    phone = optStringOrNull("phone"), email = optStringOrNull("email"), address = optStringOrNull("address"),
    photoPath = optStringOrNull("photoPath"), notes = optStringOrNull("notes"),
    isFavourite = getBoolean("isFavourite"), isArchived = getBoolean("isArchived"), createdAt = getLong("createdAt"),
)

private fun ItemEntity.toJson() = JSONObject().apply {
    put("id", id); put("name", name)
    putOrNull("categoryId", categoryId); putOrNull("description", description)
    putOrNull("brand", brand); putOrNull("model", model); putOrNull("serialNumber", serialNumber)
    putOrNull("estimatedValue", estimatedValue); putOrNull("notes", notes); put("createdAt", createdAt)
}
private fun JSONObject.toItemEntity() = ItemEntity(
    id = getString("id"), name = getString("name"), categoryId = optStringOrNull("categoryId"),
    description = optStringOrNull("description"), brand = optStringOrNull("brand"), model = optStringOrNull("model"),
    serialNumber = optStringOrNull("serialNumber"), estimatedValue = optDoubleOrNull("estimatedValue"),
    notes = optStringOrNull("notes"), createdAt = getLong("createdAt"),
)

private fun LoanRecordEntity.toJson() = JSONObject().apply {
    put("id", id); put("itemId", itemId); put("personId", personId); put("direction", direction.name)
    put("startDate", startDate); putOrNull("expectedReturnDate", expectedReturnDate)
    putOrNull("expectedReturnTime", expectedReturnTime); put("conditionAtHandover", conditionAtHandover.name)
    putOrNull("handoverNotes", handoverNotes); put("state", state.name)
    putOrNull("returnedDate", returnedDate); putOrNull("conditionOnReturn", conditionOnReturn?.name)
    putOrNull("allAccessoriesReturned", allAccessoriesReturned); putOrNull("returnNotes", returnNotes)
    put("createdAt", createdAt); put("updatedAt", updatedAt)
}
private fun JSONObject.toLoanRecordEntity() = LoanRecordEntity(
    id = getString("id"), itemId = getString("itemId"), personId = getString("personId"),
    direction = LoanDirection.valueOf(getString("direction")), startDate = getLong("startDate"),
    expectedReturnDate = optLongOrNull("expectedReturnDate"), expectedReturnTime = optStringOrNull("expectedReturnTime"),
    conditionAtHandover = ItemCondition.valueOf(getString("conditionAtHandover")),
    handoverNotes = optStringOrNull("handoverNotes"), state = LoanLifecycleState.valueOf(getString("state")),
    returnedDate = optLongOrNull("returnedDate"),
    conditionOnReturn = optStringOrNull("conditionOnReturn")?.let { ItemCondition.valueOf(it) },
    allAccessoriesReturned = optBooleanOrNull("allAccessoriesReturned"), returnNotes = optStringOrNull("returnNotes"),
    createdAt = getLong("createdAt"), updatedAt = getLong("updatedAt"),
)

private fun AccessoryEntity.toJson() = JSONObject().apply {
    put("id", id); put("loanRecordId", loanRecordId); put("name", name); put("isReturned", isReturned)
}
private fun JSONObject.toAccessoryEntity() = AccessoryEntity(
    id = getString("id"), loanRecordId = getString("loanRecordId"), name = getString("name"),
    isReturned = getBoolean("isReturned"),
)

// filePath is deliberately NOT round-tripped here — restore rewrites it to
// wherever this device's own photos directory actually is (see
// BackupRepositoryImpl), rather than trusting an absolute path captured on
// a possibly different device.
private fun PhotoEntity.toJson(zipEntryName: String) = JSONObject().apply {
    put("id", id); putOrNull("loanRecordId", loanRecordId); putOrNull("personId", personId)
    put("purpose", purpose.name); put("zipEntryName", zipEntryName); put("createdAt", createdAt)
}

private fun ReminderEntity.toJson() = JSONObject().apply {
    put("id", id); put("loanRecordId", loanRecordId); put("triggerAtMillis", triggerAtMillis)
    putOrNull("workRequestId", workRequestId); put("isCancelled", isCancelled)
}
private fun JSONObject.toReminderEntity() = ReminderEntity(
    id = getString("id"), loanRecordId = getString("loanRecordId"), triggerAtMillis = getLong("triggerAtMillis"),
    workRequestId = optStringOrNull("workRequestId"), isCancelled = getBoolean("isCancelled"),
)

/** [photoZipEntryNames] maps each [PhotoEntity.id] to the file name its bytes
 *  were stored under inside the backup zip (see BackupRepositoryImpl). */
internal fun buildBackupJson(payload: BackupPayload, photoZipEntryNames: Map<String, String>): JSONObject = JSONObject().apply {
    put("schemaVersion", BACKUP_SCHEMA_VERSION)
    put("exportedAt", System.currentTimeMillis())
    put("categories", JSONArray(payload.categories.map { it.toJson() }))
    put("people", JSONArray(payload.people.map { it.toJson() }))
    put("items", JSONArray(payload.items.map { it.toJson() }))
    put("loanRecords", JSONArray(payload.loanRecords.map { it.toJson() }))
    put("accessories", JSONArray(payload.accessories.map { it.toJson() }))
    put("photos", JSONArray(payload.photos.map { it.toJson(photoZipEntryNames.getValue(it.id)) }))
    put("reminders", JSONArray(payload.reminders.map { it.toJson() }))
}

internal data class ParsedPhotoEntry(val id: String, val loanRecordId: String?, val personId: String?, val purpose: PhotoPurpose, val zipEntryName: String, val createdAt: Long)

internal data class ParsedBackup(val schemaVersion: Int, val payload: BackupPayload, val photoEntries: List<ParsedPhotoEntry>)

internal fun parseBackupJson(root: JSONObject): ParsedBackup {
    val schemaVersion = root.getInt("schemaVersion")
    val photoEntries = root.getJSONArray("photos").map {
        ParsedPhotoEntry(
            id = it.getString("id"), loanRecordId = it.optStringOrNull("loanRecordId"),
            personId = it.optStringOrNull("personId"), purpose = PhotoPurpose.valueOf(it.getString("purpose")),
            zipEntryName = it.getString("zipEntryName"), createdAt = it.getLong("createdAt"),
        )
    }
    val payload = BackupPayload(
        categories = root.getJSONArray("categories").map { it.toCategoryEntity() },
        people = root.getJSONArray("people").map { it.toPersonEntity() },
        items = root.getJSONArray("items").map { it.toItemEntity() },
        loanRecords = root.getJSONArray("loanRecords").map { it.toLoanRecordEntity() },
        accessories = root.getJSONArray("accessories").map { it.toAccessoryEntity() },
        // filePath is a placeholder here — BackupRepositoryImpl replaces it
        // with the real restored path once the photo bytes are written back
        // to disk, using photoEntries (above) to match zip entry to row id.
        photos = emptyList(),
        reminders = root.getJSONArray("reminders").map { it.toReminderEntity() },
    )
    return ParsedBackup(schemaVersion, payload, photoEntries)
}
