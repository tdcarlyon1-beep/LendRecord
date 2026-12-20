package com.carlyonapps.lendrecord

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.compose.rememberNavController
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing
import com.carlyonapps.lendrecord.core.designsystem.LendRecordTheme
import com.carlyonapps.lendrecord.core.security.BiometricAuthenticator
import com.carlyonapps.lendrecord.data.reminders.REMINDER_DEEP_LINK_EXTRA
import com.carlyonapps.lendrecord.domain.model.DarkModePreference
import com.carlyonapps.lendrecord.domain.model.ThemeVariant
import com.carlyonapps.lendrecord.navigation.LendRecordNavHost
import kotlinx.coroutines.launch

// FragmentActivity (not ComponentActivity) is required by BiometricPrompt
// (Part 19.4) — it still supports Compose's setContent exactly the same way.
class MainActivity : FragmentActivity() {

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
            LendRecordApp(container, deepLinkRecordId, activity = this)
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
private fun LendRecordApp(
    container: com.carlyonapps.lendrecord.data.di.AppContainer,
    deepLinkRecordId: String?,
    activity: FragmentActivity,
) {
    val themeVariant by container.themePreferencesRepository.themeVariant.collectAsState(initial = ThemeVariant.NAVY)
    val darkMode by container.themePreferencesRepository.darkModePreference.collectAsState(initial = DarkModePreference.SYSTEM)
    val appLockEnabled by container.appLockPreferencesRepository.enabled.collectAsState(initial = false)

    // Starts locked (fail closed) whenever App Lock is on — including right
    // after process death/recreation, not just a fresh install. Re-locks
    // whenever the app leaves the foreground, so backgrounding and returning
    // always re-prompts rather than trusting that nothing happened meanwhile.
    var unlocked by remember { mutableStateOf(false) }

    DisposableEffect(activity, appLockEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && appLockEnabled) {
                unlocked = false
            }
        }
        activity.lifecycle.addObserver(observer)
        onDispose { activity.lifecycle.removeObserver(observer) }
    }

    LendRecordTheme(themeVariant = themeVariant, darkMode = darkMode) {
        if (appLockEnabled && !unlocked) {
            AppLockScreen(activity = activity, onUnlocked = { unlocked = true })
        } else {
            val navController = rememberNavController()
            LendRecordNavHost(navController = navController, container = container, deepLinkRecordId = deepLinkRecordId)
        }
    }
}

@Composable
private fun AppLockScreen(activity: FragmentActivity, onUnlocked: () -> Unit) {
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun promptForUnlock() {
        scope.launch {
            when (val result = BiometricAuthenticator.authenticate(activity, title = "Unlock LendRecord", subtitle = "Use your fingerprint or face to continue")) {
                BiometricAuthenticator.Result.Success -> onUnlocked()
                BiometricAuthenticator.Result.Cancelled -> message = null
                is BiometricAuthenticator.Result.Unavailable -> message = result.message
                is BiometricAuthenticator.Result.Failed -> message = result.message
            }
        }
    }

    // Prompt immediately on first showing this screen, rather than making
    // the user tap "Unlock" first every single time.
    LaunchedEffect(Unit) { promptForUnlock() }

    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(LendRecordSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(LendRecordSpacing.md))
            Text("LendRecord is locked", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(LendRecordSpacing.sm))
            message?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(LendRecordSpacing.md))
            }
            Button(onClick = { promptForUnlock() }) { Text("Unlock") }
        }
    }
}
