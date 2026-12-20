package com.carlyonapps.lendrecord.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EntitlementProduct { REMOVE_ADS, PLUS }

/**
 * Local cache of what Play Billing has told us the user owns (Part 20.4).
 * This table is never the source of truth by itself — see core/billing
 * (Phase 6) for restore/verification against the Play Billing library.
 */
@Entity(tableName = "purchase_entitlements")
data class PurchaseEntitlementEntity(
    @PrimaryKey val product: EntitlementProduct,
    val isOwned: Boolean,
    val purchaseToken: String? = null,
    val lastVerifiedAt: Long,
)
