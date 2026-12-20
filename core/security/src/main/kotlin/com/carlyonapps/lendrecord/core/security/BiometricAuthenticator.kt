package com.carlyonapps.lendrecord.core.security

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Part 19.4 — App Lock. A thin, coroutine-friendly wrapper around
 * [BiometricPrompt] so a single `suspend` call can gate access behind the
 * device's own fingerprint/face unlock, instead of each call site juggling a
 * callback. Deliberately scoped to class-2 biometrics only (no PIN/pattern
 * device-credential fallback yet — see IMPLEMENTATION_STATUS.md): combining
 * `setDeviceCredentialAllowed`/`setAllowedAuthenticators` correctly varies by
 * API level in ways that are real risk to get right unverified, with no
 * compiler or device in this sandbox to check against.
 */
object BiometricAuthenticator {

    sealed class Result {
        data object Success : Result()
        data object Cancelled : Result()
        data class Unavailable(val message: String) : Result()
        data class Failed(val message: String) : Result()
    }

    private const val AUTHENTICATOR = BiometricManager.Authenticators.BIOMETRIC_WEAK

    /** Cheap, synchronous capability check — e.g. for Settings to warn before
     *  the user turns App Lock on. */
    fun canAuthenticate(activity: FragmentActivity): Boolean =
        BiometricManager.from(activity).canAuthenticate(AUTHENTICATOR) == BiometricManager.BIOMETRIC_SUCCESS

    suspend fun authenticate(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
    ): Result {
        val availability = BiometricManager.from(activity).canAuthenticate(AUTHENTICATOR)
        if (availability != BiometricManager.BIOMETRIC_SUCCESS) {
            return Result.Unavailable(messageFor(availability))
        }

        return suspendCancellableCoroutine { continuation ->
            val executor = ContextCompat.getMainExecutor(activity)
            val callback = object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    if (continuation.isActive) continuation.resumeWith(kotlin.Result.success(Result.Success))
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (!continuation.isActive) return
                    val outcome = when (errorCode) {
                        BiometricPrompt.ERROR_USER_CANCELED,
                        BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                        BiometricPrompt.ERROR_CANCELED,
                        -> Result.Cancelled
                        else -> Result.Failed(errString.toString())
                    }
                    continuation.resumeWith(kotlin.Result.success(outcome))
                }

                override fun onAuthenticationFailed() {
                    // One wrong fingerprint/face match — the system prompt
                    // stays open for another attempt, so the coroutine must
                    // not resume here.
                }
            }
            val prompt = BiometricPrompt(activity, executor, callback)
            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle(title)
                .setSubtitle(subtitle)
                .setNegativeButtonText("Cancel")
                .build()
            prompt.authenticate(promptInfo)
        }
    }

    private fun messageFor(availability: Int): String = when (availability) {
        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
            "No fingerprint or face unlock is set up on this device. Add one in your device's security settings to use App Lock."
        BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
        BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE,
        -> "This device doesn't support biometric unlock."
        else -> "Biometric unlock isn't available right now."
    }
}
