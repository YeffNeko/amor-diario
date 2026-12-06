package com.example.amordiario.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.amordiario.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "Auth"

sealed interface AuthSessionState {
    data object Loading : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data class Authenticated(val user: FirebaseUser) : AuthSessionState
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun FirebaseAuth.authSessionFlow(): Flow<AuthSessionState> = callbackFlow {
    trySend(AuthSessionState.Loading)
    val listener = FirebaseAuth.AuthStateListener { auth ->
        val user = auth.currentUser
        if (user != null && user.uid.isNotBlank()) {
            trySend(AuthSessionState.Authenticated(user))
        } else {
            trySend(AuthSessionState.Unauthenticated)
        }
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
): Job {
    val existingUser = Firebase.auth.currentUser
    if (existingUser != null && existingUser.uid.isNotBlank()) {
        onAuthSuccess()
        return Job().apply { complete() }
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return Job().apply { complete() }
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    val credContext = context.findActivity() ?: context
    return scope.launch {
        try {
            val cred = credentialManager.getCredential(credContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(TAG, "Silent auto sign-in skipped: ${e.message}")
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
    onAuthCancelled: (String) -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Falta configuración de Google Sign-In en el proyecto (default_web_client_id).")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    val credContext = context.findActivity() ?: context
    scope.launch {
        try {
            val cred = credentialManager.getCredential(credContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("La credencial recibida no corresponde a una cuenta de Google válida.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In cancelled or dismissed: ${e.message}", e)
            onAuthCancelled("Cancelaste el inicio de sesión. Toca \"Iniciar sesión con Google\" cuando quieras continuar.")
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google credential available: ${e.message}", e)
            onAuthError("No se encontró ninguna cuenta de Google activa en este dispositivo. Añade una cuenta de Google en Ajustes e inténtalo de nuevo.")
        } catch (e: GetCredentialException) {
            val rawMsg = e.message.orEmpty()
            if (rawMsg.contains("cancel", ignoreCase = true) || rawMsg.contains("dismiss", ignoreCase = true)) {
                Log.w(TAG, "Google Sign-In request cancelled by OS/user: $rawMsg", e)
                onAuthCancelled("Se cerró o canceló la solicitud de inicio de sesión. Toca el botón de Google para intentarlo otra vez.")
            } else {
                Log.e(TAG, "Credential Manager error (${e.type}): $rawMsg", e)
                onAuthError(
                    "No se pudo abrir o validar Google Sign-In. Verifica tu conexión a internet, que Google Play Services esté actualizado y que la huella SHA-1 de la app esté registrada en Firebase."
                )
            }
        } catch (e: FirebaseAuthException) {
            Log.e(TAG, "FirebaseAuth error (${e.errorCode}): ${e.message}", e)
            val msg = when (e.errorCode) {
                "ERROR_NETWORK_REQUEST_FAILED" -> "Sin conexión a internet para completar el inicio de sesión."
                "ERROR_OPERATION_NOT_ALLOWED" -> "El proveedor de Google Sign-In no está habilitado en Firebase Authentication."
                "ERROR_USER_DISABLED" -> "Esta cuenta fue deshabilitada en Firebase Authentication."
                "ERROR_INVALID_CREDENTIAL" -> "La credencial de Google expiró o no es válida. Intenta de nuevo."
                else -> "No se pudo autenticar con Firebase (${e.errorCode}). Intenta nuevamente."
            }
            onAuthError(msg)
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            onAuthError("Ocurrió un error al iniciar sesión con Google. Intenta nuevamente.")
        }
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
