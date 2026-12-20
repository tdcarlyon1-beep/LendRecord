package com.carlyonapps.lendrecord.core.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Thin wrapper around the Play Billing Library (Part 20.4) for LendRecord's
 * two one-time (non-consumable) products — Remove Ads and LendRecord Plus.
 * Deliberately a thin pass-through rather than owning any entitlement state
 * itself: data/repository/BillingRepositoryImpl is what decides what's
 * "owned" and writes that to the local PurchaseEntitlementEntity cache. This
 * class only talks to Play.
 *
 * Both products are "non-consumable" in the everyday sense (once bought,
 * owned forever) but Play Billing has no separate "non-consumable" product
 * type — that's just a one-time product (BillingClient.ProductType.INAPP)
 * that the app acknowledges and never consumes. Consuming it (consumePurchase)
 * would let Play sell it again, which is wrong for a permanent unlock —
 * acknowledgePurchase is the correct call here, used throughout this file.
 */
class LendRecordBillingClient(context: Context) : PurchasesUpdatedListener {

    private val _purchaseEvents = MutableSharedFlow<List<Purchase>>(extraBufferCapacity = 1)

    /** Emits whenever Play reports a purchase result for a flow launched via
     *  [launchPurchaseFlow] — success and failure both filtered out already
     *  (only OK results with a non-empty purchase list are emitted); a
     *  cancelled or failed attempt simply emits nothing. */
    val purchaseEvents: SharedFlow<List<Purchase>> = _purchaseEvents.asSharedFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        // Required as of Billing Library 6+: pending purchases (e.g. a delayed
        // payment method) must be explicitly opted into per product type, or
        // building the client throws. LendRecord only sells one-time products.
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            _purchaseEvents.tryEmit(purchases)
        }
        // USER_CANCELED / ITEM_ALREADY_OWNED / any other non-OK result: there's
        // nothing new to record, so deliberately nothing happens here. The
        // caller's UI state (e.g. a "Purchase cancelled" message) isn't this
        // class's job — it only reports what Play Billing actually granted.
    }

    /** Connects if not already connected. Safe to call repeatedly — a
     *  connection is reused, never duplicated. Returns whether the client is
     *  usable afterwards; false usually means no Play Store on the device or
     *  no network, which BillingRepositoryImpl surfaces as UNAVAILABLE. */
    suspend fun connect(): Boolean {
        if (billingClient.isReady) return true
        return suspendCancellableCoroutine { cont ->
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (cont.isActive) cont.resume(billingResult.responseCode == BillingClient.BillingResponseCode.OK)
                }
                override fun onBillingServiceDisconnected() {
                    // Only matters if it fires before onBillingSetupFinished;
                    // afterwards the coroutine is already resumed and this is
                    // a no-op (isActive guards both listener methods).
                    if (cont.isActive) cont.resume(false)
                }
            })
        }
    }

    /** Looks up price/title for the given product IDs. Returns an empty map
     *  (not an exception) if the connection isn't ready or Play has nothing
     *  for those IDs yet — e.g. before the matching Play Console products
     *  exist, or while they're still propagating after creation. */
    suspend fun queryOneTimeProducts(productIds: List<String>): Map<String, ProductDetails> {
        if (!billingClient.isReady || productIds.isEmpty()) return emptyMap()
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                productIds.map { id ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(id)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                },
            )
            .build()
        val result = billingClient.queryProductDetails(params)
        if (result.billingResult.responseCode != BillingClient.BillingResponseCode.OK) return emptyMap()
        return result.productDetailsList.orEmpty().associateBy { it.productId }
    }

    /** Everything this Google account currently owns among LendRecord's
     *  one-time products — used both for the initial-launch restore and for
     *  a user-triggered "Restore purchases" (e.g. after reinstalling). */
    suspend fun queryOwnedPurchases(): List<Purchase> {
        if (!billingClient.isReady) return emptyList()
        val params = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        val result = billingClient.queryPurchasesAsync(params)
        if (result.billingResult.responseCode != BillingClient.BillingResponseCode.OK) return emptyList()
        return result.purchasesList
    }

    /** Launches Play's own purchase UI. The result doesn't come back from
     *  this call — it arrives later via [purchaseEvents] (or not at all, if
     *  the user cancels). [details] must be one already returned by
     *  [queryOneTimeProducts] for the product being bought. */
    fun launchPurchaseFlow(activity: Activity, details: ProductDetails): BillingResult {
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(details).build()),
            )
            .build()
        return billingClient.launchBillingFlow(activity, flowParams)
    }

    /** Must be called for every purchase before it counts as "safe" (Play
     *  auto-refunds anything left unacknowledged for too long) — but never
     *  for an already-acknowledged purchase, since re-acknowledging a token
     *  Play no longer recognises as pending returns an error. Callers check
     *  [Purchase.isAcknowledged] first. */
    suspend fun acknowledgePurchase(purchaseToken: String): BillingResult {
        val params = AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchaseToken).build()
        return billingClient.acknowledgePurchase(params)
    }
}
