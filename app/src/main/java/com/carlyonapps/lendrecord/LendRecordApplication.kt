package com.carlyonapps.lendrecord

import android.app.Application
import com.carlyonapps.lendrecord.data.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class LendRecordApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob())
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this, applicationScope)
    }
}
