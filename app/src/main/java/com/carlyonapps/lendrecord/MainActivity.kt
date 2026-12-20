package com.carlyonapps.lendrecord

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.carlyonapps.lendrecord.core.designsystem.LendRecordTheme
import com.carlyonapps.lendrecord.data.reminders.REMINDER_DEEP_LINK_EXTRA
import com.carlyonapps.lendrecord.domain.model.DarkModePreference
import com.carlyonapps.lendrecord.domain.model.ThemeVariant
import com.carlyonapps.lendrecord.navigation.LendRecordNavHost

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* nothing to do either way */ }

    // Backs the deep-link target across both a cold start (onCreate) and the
    // app already being open when a reminder is tapped or a QR is scanned
    // (onNewIntent) — android:launchMode="singleTop" on this activity is what
    // routes the second case to onNewIntent instead of a fresh instance.
    private var deepLinkRecordId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()

        deepLinkRecordId = recordIdFrom(intent)
        val container = (application as LendRecordApplication).container
        setContent {
            LendRecordApp(container, deepLinkRecordId)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        recordIdFrom(intent)?.let { deepLinkRecordId = it }
    }

    /** A reminder notification carries the id as an extra; a scanned
     *  lendrecord://record/<id> QR code carries it as the intent's data URI. */
    private fun recordIdFrom(intent: Intent?): String? =
        intent?.getStringExtra(REMINDER_DEEP_LINK_EXTRA) ?: intent?.data?.lastPathSegment

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}

@Composable
private fun LendRecordApp(container: com.carlyonapps.lendrecord.data.di.AppContainer, deepLinkRecordId: String?) {
    val themeVariant by container.themePreferencesRepository.themeVariant.collectAsState(initial = ThemeVariant.NAVY)
    val darkMode by container.themePreferencesRepository.darkModePreference.collectAsState(initial = DarkModePreference.SYSTEM)
    LendRecordTheme(themeVariant = themeVariant, darkMode = darkMode) {
        val navController = rememberNavController()
        LendRecordNavHost(navController = navController, container = container, deepLinkRecordId = deepLinkRecordId)
    }
}
