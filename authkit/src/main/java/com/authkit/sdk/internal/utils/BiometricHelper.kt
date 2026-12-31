package com.authkit.sdk.internal.utils

import android.app.KeyguardManager
import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat

internal object BiometricHelper {

    fun isDeviceSecure(context: Context): Boolean {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        return km?.isDeviceSecure == true
    }

    fun canUseBiometrics(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.USE_BIOMETRIC
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        return hasPerm && isDeviceSecure(context)
    }

    fun authenticate(
        context: Context,
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            onSuccess()
            return
        }
        if (!isDeviceSecure(context)) {
            onError("No screen lock or biometric enrolled on this device.")
            return
        }

        val executor = ContextCompat.getMainExecutor(context)
        val cancellationSignal = CancellationSignal()

        val builder = BiometricPrompt.Builder(context)
            .setTitle(title)
            .setSubtitle(subtitle)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
        } else if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
            @Suppress("DEPRECATION")
            builder.setDeviceCredentialAllowed(true)
        } else {
            builder.setNegativeButton("Cancel", executor) { _, _ ->
                onError("Authentication cancelled")
            }
        }

        val prompt = builder.build()
        try {
            prompt.authenticate(
                cancellationSignal,
                executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                        onSuccess()
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                        onError(errString?.toString().orEmpty().ifBlank { "Authentication cancelled" })
                    }

                    override fun onAuthenticationFailed() {
                        // System prompt stays open and lets the user retry
                    }
                }
            )
        } catch (se: SecurityException) {
            onError(se.message ?: "Biometric permission not granted.")
        }
    }
}
