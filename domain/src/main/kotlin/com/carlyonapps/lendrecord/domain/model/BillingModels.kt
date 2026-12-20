package com.carlyonapps.lendrecord.domain.model

/** The two one-time (non-consumable) Google Play products LendRecord sells
 *  (Part 20.4). Mirrors core/database's PurchaseEntitlementEntity.product —
 *  kept as a separate domain-level enum rather than reusing the Room entity
 *  enum, for the same reason as every other domain model in this project:
 *  the domain layer doesn't depend on core/database. Mapped 1:1 by name in
 *  data/repository/Mappers.kt (toDomain()/toDb()). */
enum class EntitlementProduct { REMOVE_ADS, PLUS }

/** A product as Play Billing described it back to us. Price and title come
 *  from Play Console (set there, never hardcoded here), so [availableProducts]
 *  on BillingRepository is empty until the billing connection has actually
 *  queried Play at least once — Settings should treat an empty list as "still
 *  loading" or "not available", not as "free". */
data class ProductOffer(
    val product: EntitlementProduct,
    val formattedPrice: String,
    val title: String,
)

enum class BillingConnectionState { CONNECTING, CONNECTED, UNAVAILABLE, ERROR }
