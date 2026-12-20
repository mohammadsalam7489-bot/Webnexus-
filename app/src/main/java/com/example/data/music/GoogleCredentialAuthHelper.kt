package com.example.data.music

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.util.Log
import java.security.MessageDigest
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.example.R
import com.example.analytics.AnalyticsTracker
import com.example.security.ensureFirebaseInitialized
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull

private const val AUTH_TAG = "Auth"
private const val SILENT_SIGN_IN_TIMEOUT_MS = 2_500L
private const val INTERACTIVE_CREDENTIAL_TIMEOUT_MS = 12_000L
private const val SECONDARY_CREDENTIAL_TIMEOUT_MS = 8_000L
private const val FAST_ABORT_THRESHOLD_MS = 850L

fun getDefaultWebClientId(context: Context): String? {
    return try {
        context.getString(R.string.default_web_client_id).trim().takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun ensureAuthReady(context: Context): Boolean {
    return ensureFirebaseInitialized(context.applicationContext) &&
        FirebaseApp.getApps(context.applicationContext).isNotEmpty()
}

private suspend fun checkExistingOrPendingGoogleUser(context: Context): FirebaseUser? {
    if (!ensureAuthReady(context)) return null
    val auth = Firebase.auth
    auth.currentUser?.let { return it }
    return try {
        auth.pendingAuthResult?.await()?.user ?: auth.currentUser
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(AUTH_TAG, "No pending browser OAuth result: ${e.message}")
        auth.currentUser
    }
}

private suspend fun signInWithGoogleIdToken(
    context: Context,
    idToken: String,
    viaInteractiveSignIn: Boolean
): FirebaseUser? {
    ensureAuthReady(context)
    val result = Firebase.auth
        .signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
        .await()
    val user = result.user ?: Firebase.auth.currentUser
    if (user != null) {
        AnalyticsTracker.onUserAuthenticated(
            context = context.applicationContext,
            user = user,
            viaInteractiveSignIn = viaInteractiveSignIn
        )
    }
    return user
}

private suspend fun launchGoogleBrowserSignIn(
    activity: Activity,
    context: Context
): FirebaseUser? {
    ensureAuthReady(context)
    val auth = Firebase.auth
    checkExistingOrPendingGoogleUser(context)?.let { existing ->
        AnalyticsTracker.onUserAuthenticated(context.applicationContext, existing, viaInteractiveSignIn = true)
        return existing
    }

    val provider = OAuthProvider.newBuilder("google.com")
        .addCustomParameter("prompt", "select_account")
        .build()
    val result = auth.startActivityForSignInWithProvider(activity, provider).await()
    val user = result.user ?: auth.currentUser
    if (user != null) {
        AnalyticsTracker.onUserAuthenticated(
            context = context.applicationContext,
            user = user,
            viaInteractiveSignIn = true
        )
    }
    return user
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    scope.launch {
        try {
            val existingUser = checkExistingOrPendingGoogleUser(context)
            if (existingUser != null) {
                AnalyticsTracker.onUserAuthenticated(context.applicationContext, existingUser, viaInteractiveSignIn = false)
                onAuthSuccess()
                return@launch
            }
            val activity = context.findActivity() ?: run {
                onUnauthenticated()
                return@launch
            }
            val clientId = getDefaultWebClientId(context) ?: run {
                onUnauthenticated()
                return@launch
            }
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = withTimeoutOrNull(SILENT_SIGN_IN_TIMEOUT_MS) {
                credentialManager.getCredential(activity, request)
            }
            val cred = response?.credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val user = signInWithGoogleIdToken(context, token, viaInteractiveSignIn = false)
                if (user != null) {
                    onAuthSuccess()
                } else {
                    onUnauthenticated()
                }
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(AUTH_TAG, "Silent Google Sign-In skipped: ${e.message}")
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError(context.getString(R.string.auth_error_no_activity))
        return
    }
    scope.launch {
        try {
            val existingUser = checkExistingOrPendingGoogleUser(context)
            if (existingUser != null) {
                AnalyticsTracker.onUserAuthenticated(context.applicationContext, existingUser, viaInteractiveSignIn = false)
                onAuthSuccess()
                return@launch
            }

            val clientId = getDefaultWebClientId(context)
            if (clientId == null) {
                Log.w(AUTH_TAG, "default_web_client_id unavailable; falling back to Google Browser OAuth.")
                val browserUser = launchGoogleBrowserSignIn(activity, context)
                if (browserUser != null) onAuthSuccess() else onAuthError(context.getString(R.string.auth_error_generic))
                return@launch
            }

            // Tier 1: Jetpack Credential Manager Sign in with Google
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
            val primaryRequest = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()

            val primaryStartedMs = SystemClock.elapsedRealtime()
            var fallbackReason: String? = null
            var userExplicitlyCancelled = false

            try {
                val cred = withTimeout(INTERACTIVE_CREDENTIAL_TIMEOUT_MS) {
                    credentialManager.getCredential(activity, primaryRequest).credential
                }
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    val user = signInWithGoogleIdToken(context, token, viaInteractiveSignIn = true)
                    if (user != null) {
                        onAuthSuccess()
                        return@launch
                    }
                    fallbackReason = "Firebase sign-in returned null user"
                } else {
                    fallbackReason = "Unexpected credential type: ${cred.type}"
                }
            } catch (e: GetCredentialCancellationException) {
                val elapsedMs = SystemClock.elapsedRealtime() - primaryStartedMs
                Log.w(AUTH_TAG, "Google Sign-In flow cancelled or dismissed in ${elapsedMs}ms: ${e.message}", e)
                if (elapsedMs <= FAST_ABORT_THRESHOLD_MS) {
                    // OEM / Play Services aborted the sheet before user interaction (e.g. ColorOS / SHA-1 / provider error)
                    fallbackReason = "Fast CredentialManager abort (${elapsedMs}ms)"
                } else {
                    userExplicitlyCancelled = true
                }
            } catch (e: TimeoutCancellationException) {
                Log.w(AUTH_TAG, "Primary CredentialManager sign-in timed out", e)
                fallbackReason = "CredentialManager timeout"
            } catch (e: GetCredentialException) {
                Log.w(AUTH_TAG, "Primary CredentialManager error (${e.type}): ${e.message}", e)
                fallbackReason = e.localizedMessage ?: e.type
            }

            if (userExplicitlyCancelled) {
                onAuthCancelled()
                return@launch
            }

            // Tier 2: One-Tap / GoogleIdOption (filterByAuthorizedAccounts = false, 1 option per request)
            if (fallbackReason != null) {
                try {
                    val secondaryOption = GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(clientId)
                        .setAutoSelectEnabled(false)
                        .build()
                    val secondaryRequest = GetCredentialRequest.Builder()
                        .addCredentialOption(secondaryOption)
                        .build()
                    val secondaryStartedMs = SystemClock.elapsedRealtime()
                    val cred = withTimeout(SECONDARY_CREDENTIAL_TIMEOUT_MS) {
                        credentialManager.getCredential(activity, secondaryRequest).credential
                    }
                    if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                        val user = signInWithGoogleIdToken(context, token, viaInteractiveSignIn = true)
                        if (user != null) {
                            onAuthSuccess()
                            return@launch
                        }
                    }
                } catch (e: GetCredentialCancellationException) {
                    val elapsedMs = SystemClock.elapsedRealtime() - primaryStartedMs
                    Log.w(AUTH_TAG, "Secondary CredentialManager dismissed: ${e.message}", e)
                    if (elapsedMs > FAST_ABORT_THRESHOLD_MS + 1_200L) {
                        onAuthCancelled()
                        return@launch
                    }
                } catch (e: TimeoutCancellationException) {
                    Log.w(AUTH_TAG, "Secondary CredentialManager timed out", e)
                } catch (e: GetCredentialException) {
                    Log.w(AUTH_TAG, "Secondary CredentialManager unavailable (${e.type}): ${e.message}")
                }
            }

            // Tier 3: Universal Firebase Google Web OAuth (Chrome Custom Tab)
            Log.i(AUTH_TAG, "Falling back to Firebase Google Browser OAuth ($fallbackReason)")
            val browserUser = launchGoogleBrowserSignIn(activity, context)
            if (browserUser != null) {
                onAuthSuccess()
            } else {
                onAuthError(context.getString(R.string.auth_error_generic))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            onAuthError(formatReadableAuthError(context, e))
        }
    }
}

fun onGoogleBrowserSignInClicked(
    context: Context,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError(context.getString(R.string.auth_error_no_activity))
        return
    }
    scope.launch {
        try {
            val user = launchGoogleBrowserSignIn(activity, context)
            if (user != null) {
                onAuthSuccess()
            } else {
                onAuthCancelled()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.message.orEmpty()
            if (msg.contains("canceled", ignoreCase = true) || msg.contains("cancelled", ignoreCase = true)) {
                Log.w(AUTH_TAG, "Google Browser OAuth cancelled: $msg")
                onAuthCancelled()
            } else {
                Log.e(AUTH_TAG, "Google Browser OAuth failed", e)
                onAuthError(formatReadableAuthError(context, e))
            }
        }
    }
}

fun getInstalledApkDigest(context: Context, algorithm: String): String? {
    return try {
        val pm = context.packageManager
        val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            val signingInfo = info.signingInfo ?: return null
            val sigs = if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo.signingCertificateHistory
            }
            sigs?.firstOrNull()?.toByteArray()
        } else {
            @Suppress("DEPRECATION")
            val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
            @Suppress("DEPRECATION")
            info.signatures?.firstOrNull()?.toByteArray()
        } ?: return null
        MessageDigest.getInstance(algorithm).digest(certBytes).joinToString(":") { "%02X".format(it) }
    } catch (_: Exception) {
        null
    }
}

private fun formatReadableAuthError(context: Context, error: Throwable): String {
    val raw = error.localizedMessage?.takeIf { it.isNotBlank() } ?: error.message.orEmpty()
    val sha1 = getInstalledApkDigest(context, "SHA-1")
    val sha256 = getInstalledApkDigest(context, "SHA-256")
    val projectId = try {
        com.google.firebase.FirebaseApp.getInstance().options.projectId
    } catch (_: Exception) {
        null
    }
    return when {
        raw.contains("certificate hash", ignoreCase = true) || raw.contains("CERT_HASH", ignoreCase = true) -> {
            val parts = buildList {
                add("Firebase does not recognize this APK's signing certificate.")
                if (!projectId.isNullOrBlank()) add("Project: $projectId")
                add("Package: ${context.packageName}")
                if (!sha1.isNullOrBlank()) add("SHA-1: $sha1")
                if (!sha256.isNullOrBlank()) add("SHA-256: $sha256")
                add("Add BOTH SHA-1 and SHA-256 in Firebase Console -> Project Settings -> Your apps.")
            }
            parts.joinToString("\n")
        }
        raw.contains("network", ignoreCase = true) ->
            "Network error while connecting to Google. Check internet and try again."
        raw.contains("operation-not-allowed", ignoreCase = true) ->
            "Google Sign-In provider is disabled in Firebase Console for this project."
        raw.contains("unauthorized", ignoreCase = true) ->
            "Domain/app not authorized in Firebase Authentication settings."
        raw.isNotBlank() -> raw
        else -> context.getString(R.string.auth_error_generic)
    }
}

fun signOutFromMusicCloud(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                try {
                    Firebase.auth.signOut()
                } catch (_: Exception) {}
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun GoogleSignInMusicCard(
    title: String,
    subtitle: String,
    onAuthSuccess: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MidnightSurfaceElevated,
        border = BorderStroke(1.dp, MidnightBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = VerifiedGreenBg
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudSync,
                        contentDescription = null,
                        tint = VerifiedGreen,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    isLoading = true
                    errorMessage = null
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                            errorMessage = context.getString(R.string.auth_cancelled_hint)
                        }
                    )
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerifiedGreen,
                    contentColor = TextOnAccent
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("music_google_signin_btn")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = TextOnAccent,
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Signing in...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign in with Google", fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = {
                    isLoading = true
                    errorMessage = null
                    onGoogleBrowserSignInClicked(
                        context = context,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        }
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Text(
                    text = context.getString(R.string.auth_browser_google),
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
