package com.carlyonapps.lendrecord

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.carlyonapps.lendrecord.core.designsystem.LendRecordTheme
import com.carlyonapps.lendrecord.data.reminders.REMINDER_DEEP_LINK_EXTRA
import com.carlyonapps.lendrecord.navigation.LendRecordNavHost

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* nothing to do either way */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()

        val container = (application as LendRecordApplication).container
        val deepLinkRecordId = intent?.getStringExtra(REMINDER_DEEP_LINK_EXTRA)
        setContent {
            LendRecordApp(container, deepLinkRecordId)
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}

@Composable
private fun LendRecordApp(container: com.carlyonapps.lendrecord.data.di.AppContainer, deepLinkRecordId: String?) {
    LendRecordTheme(useDarkTheme = isSystemInDarkTheme()) {
        val navController = rememberNavController()
        LendRecordNavHost(navController = navController, container = container, deepLinkRecordId = deepLinkRecordId)
    }
}
