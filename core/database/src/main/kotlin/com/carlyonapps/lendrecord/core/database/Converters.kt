package com.carlyonapps.lendrecord.core.database

import androidx.room.TypeConverter
import com.carlyonapps.lendrecord.core.database.entity.ActivityType
import com.carlyonapps.lendrecord.core.database.entity.EntitlementProduct
import com.carlyonapps.lendrecord.core.database.entity.ItemCondition
import com.carlyonapps.lendrecord.core.database.entity.LoanDirection
import com.carlyonapps.lendrecord.core.database.entity.LoanLifecycleState
import com.carlyonapps.lendrecord.core.database.entity.PhotoPurpose

class Converters {
    @TypeConverter fun fromLoanDirection(v: LoanDirection) = v.name
    @TypeConverter fun toLoanDirection(v: String) = LoanDirection.valueOf(v)

    @TypeConverter fun fromItemCondition(v: ItemCondition?) = v?.name
    @TypeConverter fun toItemCondition(v: String?) = v?.let { ItemCondition.valueOf(it) }

    @TypeConverter fun fromLoanLifecycleState(v: LoanLifecycleState) = v.name
    @TypeConverter fun toLoanLifecycleState(v: String) = LoanLifecycleState.valueOf(v)

    @TypeConverter fun fromPhotoPurpose(v: PhotoPurpose) = v.name
    @TypeConverter fun toPhotoPurpose(v: String) = PhotoPurpose.valueOf(v)

    @TypeConverter fun fromActivityType(v: ActivityType) = v.name
    @TypeConverter fun toActivityType(v: String) = ActivityType.valueOf(v)

    @TypeConverter fun fromEntitlementProduct(v: EntitlementProduct) = v.name
    @TypeConverter fun toEntitlementProduct(v: String) = EntitlementProduct.valueOf(v)
}
