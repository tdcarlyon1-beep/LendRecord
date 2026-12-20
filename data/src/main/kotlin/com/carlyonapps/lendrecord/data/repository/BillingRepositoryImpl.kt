package com.carlyonapps.lendrecord.data.repository

import android.app.Activity
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.carlyonapps.lendrecord.core.billing.BillingProducts
import com.carlyonapps.lendrecord.core.billing.LendRecordBillingClient
import com.carlyonapps.lendrecord.core.database.dao.PurchaseEntitlementDao
import com.carlyonapps.lendrecord.core.database.entity.PurchaseEntitlementEntity
import com.carlyonapps.lendrecord.domain.model.BillingConnectionState
import com.carlyonapps.lendrecord.domain.model.EntitlementProduct
import com.carlyonapps.lendrecord.domain.model.ProductOffer
import com.carlyonapps.lendrecord.domain.repository.BillingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** [BillingProducts.REMOVE_ADS]/[BillingProducts.PLUS] (the Play product ID
 *  strings) keyed to the domain enum that represents the same entitlement —
 *  the one place that mapping lives, since both core/billing (which only
 *  knows string IDs) and the domain layer (which never sees a Play Billing
 *  type) need to agree on it. */
private val PRODUCT_ID_TO_ENTITLEMENT = mapOf(
    BillingProducts.REMOVE_ADS to EntitlementProduct.REMOVE_ADS,
    BillingProducts.PLUS to EntitlementProduct.PLUS,
)
private fun EntitlementProduct.toProductId() = when (this) {
    EntitlementProduct.REMOVE_ADS -> BillingProducts.REMOVE_ADS
    EntitlementProduct.PLUS -> BillingProducts.PLUS
}

/**
 * Implements [BillingRepository] on top of [LendRecordBillingClient]. Owns
 * the one piece of business logic Play Billing itself doesn't do for you:
 * deciding when a purchase is "safe" (acknowledged) and recording it in the
 * local [PurchaseEntitlementDao] cache that the rest of the app (e.g.
 * LoanRepositoryImpl.isPlusOwned) actually reads from.
 *
 * [externalScope] is the same application-lifetime scope AppContainer passes
 * everywhere else (e.g. WorkManagerReminderScheduler) — billing's connection
 * and purchase-event collection need to outlive any single screen.
 */
class BillingRepositoryImpl(
    private val billingClient: LendRecordBillingClient,
    private val entitlementDao: PurchaseEntitlementDao,
    private val externalScope: CoroutineScope,
) : BillingRepository {

    private val _connectionState = MutableStateFlow(BillingConnectionState.CONNECTING)
    override val connectionState: StateFlow<BillingConnectionState> = _connectionState.asStateFlow()

    private val _productDetails = MutableStateFlow<Map<String, ProductDetails>>(emptyMap())
    override val availableProducts: StateFlow<List<ProductOffer>> = _productDetails
        .map { details ->
            details.mapNotNull { (productId, productDetails) ->
                val entitlement = PRODUCT_ID_TO_ENTITLEMENT[productId] ?: return@mapNotNull null
                val offer = productDetails.oneTimePurchaseOfferDetails ?: return@mapNotNull null
                ProductOffer(product = entitlement, formattedPrice = offer.formattedPrice, title = productDetails.title)
            }
        }
        .stateIn(externalScope, SharingStarted.Eagerly, emptyList())

    override val entitlements: StateFlow<Set<EntitlementProduct>> = entitlementDao.observeAll()
        .map { rows -> rows.filter { it.isOwned }.map { it.product.toDomain() }.toSet() }
        .stateIn(externalScope, SharingStarted.Eagerly, emptySet())

    init {
        externalScope.launch(Dispatchers.IO) {
            connectAndSync()
            billingClient.purchaseEvents.collect { purchases -> handlePurchases(purchases) }
        }
    }

    private suspend fun connectAndSync() {
        val connected = billingClient.connect()
        _connectionState.value = if (connected) BillingConnectionState.CONNECTED else BillingConnectionState.UNAVAILABLE
        if (!connected) return
        _productDetails.value = billingClient.queryOneTimeProducts(BillingProducts.ALL)
        handlePurchases(billingClient.queryOwnedPurchases())
    }

    override suspend fun restorePurchases() {
        _connectionState.value = BillingConnectionState.CONNECTING
        connectAndSync()
    }

    override fun purchase(activity: Activity, product: EntitlementProduct) {
        val details = _productDetails.value[product.toProductId()] ?: return
        billingClient.launchPurchaseFlow(activity, details)
    }

    /** Acknowledges anything not already acknowledged (Play auto-refunds an
     *  unacknowledged purchase after a few days, so this must happen on
     *  every sighting of a PURCHASED purchase, not just the first) and
     *  records ownership locally. Deliberately does NOT write isOwned=false
     *  for a product that's simply absent from [purchases] — Play's
     *  queryPurchasesAsync only returns currently-owned purchases, so an
     *  absence here could just mean "hasn't been queried yet", not "refunded
     *  or revoked"; this project has no server-side receipt validation to
     *  safely distinguish the two, so it only ever moves an entitlement to
     *  owned, never back. */
    private suspend fun handlePurchases(purchases: List<Purchase>) {
        for (purchase in purchases) {
            if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) continue
            if (!purchase.isAcknowledged) {
                billingClient.acknowledgePurchase(purchase.purchaseToken)
            }
            for (productId in purchase.products) {
                val entitlement = PRODUCT_ID_TO_ENTITLEMENT[productId] ?: continue
                entitlementDao.upsert(
                    PurchaseEntitlementEntity(
                        product = entitlement.toDb(),
                        isOwned = true,
                        purchaseToken = purchase.purchaseToken,
                        lastVerifiedAt = System.currentTimeMillis(),
                    ),
                )
            }
        }
    }
}
