package com.carlyonapps.lendrecord.domain.repository

import android.app.Activity
import com.carlyonapps.lendrecord.domain.model.BillingConnectionState
import com.carlyonapps.lendrecord.domain.model.EntitlementProduct
import com.carlyonapps.lendrecord.domain.model.ProductOffer
import kotlinx.coroutines.flow.StateFlow

/**
 * Google Play Billing (Part 20.4) for LendRecord's two one-time purchases:
 * Remove Ads and LendRecord Plus (unlocks the 10-active-record free limit
 * and CSV export — see LoanRepository.isPlusOwned's call sites). Prices
 * themselves live in Play Console, not here; [availableProducts] only
 * reflects whatever Play Billing reports back once connected.
 *
 * NEEDS YOUR INPUT: core/billing's BillingProducts object has two placeholder
 * product IDs ("remove_ads", "lendrecord_plus"). Create matching one-time
 * in-app products with those exact IDs in Play Console before a real
 * purchase can succeed — see IMPLEMENTATION_STATUS.md.
 *
 * [purchase] takes a plain Activity rather than something more abstracted:
 * the Play Billing Library's launchBillingFlow itself requires one, and for
 * a single call site wrapping that dependency away isn't worth the extra
 * layer — core/security's BiometricAuthenticator takes the same trade-off
 * for the same reason.
 */
interface BillingRepository {
    val connectionState: StateFlow<BillingConnectionState>
    val entitlements: StateFlow<Set<EntitlementProduct>>
    val availableProducts: StateFlow<List<ProductOffer>>

    /** Launches Play's purchase UI for [product]. The result isn't returned
     *  from this call — [entitlements] updates once Play reports back (or
     *  doesn't update at all, if the user cancels). Does nothing if
     *  [availableProducts] doesn't yet have pricing for [product]. */
    fun purchase(activity: Activity, product: EntitlementProduct)

    /** Re-queries Play for everything this Google account already owns and
     *  re-syncs the local cache — for a Settings "Restore purchases" button
     *  (e.g. after a reinstall, where the local cache starts empty) and the
     *  normal connect-on-launch refresh. */
    suspend fun restorePurchases()
}
