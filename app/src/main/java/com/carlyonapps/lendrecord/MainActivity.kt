package com.carlyonapps.lendrecord

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.carlyonapps.lendrecord.core.designsystem.LendRecordTheme
import com.carlyonapps.lendrecord.navigation.LendRecordNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        val container = (application as LendRecordApplication).container
        setContent {
            LendRecordApp(container)
        }
    }
}

@Composable
private fun LendRecordApp(container: com.carlyonapps.lendrecord.data.di.AppContainer) {
    LendRecordTheme(useDarkTheme = isSystemInDarkTheme()) {
        val navController = rememberNavController()
        LendRecordNavHost(navController = navController, container = container)
    }
}
