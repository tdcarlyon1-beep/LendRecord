package com.carlyonapps.lendrecord.core.billing

/**
 * The exact Google Play product IDs for LendRecord's two one-time
 * (non-consumable) in-app products (Part 20.4).
 *
 * NEEDS YOUR INPUT: these are placeholder IDs. Before any purchase can go
 * through, create two in-app products in Play Console with these exact IDs:
 *   Monetize > Products > In-app products > Create product
 *     - product ID: "remove_ads"        price: £2.99
 *     - product ID: "lendrecord_plus"   price: £7.99
 * The price itself is set in Play Console, not in this app — Play Billing
 * reports whatever price you set back to the app via ProductDetails, which
 * is what the Settings screen displays. If you'd rather use different IDs
 * (e.g. to match a naming convention from another app), change the two
 * constants below to match exactly what you create in Play Console — they
 * must be identical strings or the product simply won't be found.
 */
object BillingProducts {
    const val REMOVE_ADS = "remove_ads"
    const val PLUS = "lendrecord_plus"

    /** Both are one-time purchases (not subscriptions), so a single list
     *  covers everything the app needs to query from Play Billing. */
    val ALL = listOf(REMOVE_ADS, PLUS)
}
