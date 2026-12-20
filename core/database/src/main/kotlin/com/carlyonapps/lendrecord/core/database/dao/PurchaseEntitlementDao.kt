package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.*
import com.carlyonapps.lendrecord.core.database.entity.EntitlementProduct
import com.carlyonapps.lendrecord.core.database.entity.PurchaseEntitlementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PurchaseEntitlementDao {
    @Query("SELECT * FROM purchase_entitlements")
    fun observeAll(): Flow<List<PurchaseEntitlementEntity>>

    @Query("SELECT isOwned FROM purchase_entitlements WHERE product = :product")
    suspend fun isOwned(product: EntitlementProduct): Boolean?

    @Upsert
    suspend fun upsert(entitlement: PurchaseEntitlementEntity)
}
