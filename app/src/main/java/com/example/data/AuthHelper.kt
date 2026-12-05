package com.example.data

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
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "TesterAuthHelper"
const val RELEASE_ADMIN_EMAIL = "xavierhatesgmail@gmail.com"

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun isReleaseAdmin(user: FirebaseUser?): Boolean {
    return user != null && user.email == RELEASE_ADMIN_EMAIL && user.isEmailVerified
}

sealed interface GoogleSignInOutcome {
    data class Success(val user: FirebaseUser) : GoogleSignInOutcome
    data object Cancelled : GoogleSignInOutcome
    data class Error(val message: String) : GoogleSignInOutcome
}

suspend fun attemptAutoSignIn(
    activity: Activity,
    auth: FirebaseAuth = Firebase.auth
): Boolean {
    if (auth.currentUser != null) return true
    return try {
        val webClientId = activity.getString(R.string.default_web_client_id)
        val credentialManager = CredentialManager.create(activity)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setAutoSelectEnabled(true)
            .setServerClientId(webClientId)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            auth.signInWithCredential(firebaseCredential).await()
            true
        } else {
            false
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: NoCredentialException) {
        false
    } catch (_: GetCredentialCancellationException) {
        false
    } catch (e: Exception) {
        Log.d(TAG, "Silent auto-sign-in skipped: ${e.message}")
        false
    }
}

suspend fun signInWithGoogleInteractive(
    activity: Activity,
    auth: FirebaseAuth = Firebase.auth
): GoogleSignInOutcome {
    return try {
        val webClientId = activity.getString(R.string.default_web_client_id)
        val credentialManager = CredentialManager.create(activity)
        val signInOption = GetSignInWithGoogleOption.Builder(webClientId)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCredential).await()
            val signedInUser = authResult.user
            if (signedInUser != null) {
                GoogleSignInOutcome.Success(signedInUser)
            } else {
                GoogleSignInOutcome.Error("Sign-in succeeded but no tester profile was returned.")
            }
        } else {
            GoogleSignInOutcome.Error("Unsupported credential type returned.")
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: GetCredentialCancellationException) {
        GoogleSignInOutcome.Cancelled
    } catch (e: NoCredentialException) {
        Log.w(TAG, "No Google account available for sign-in", e)
        GoogleSignInOutcome.Error("No Google account found on this device. Add a Google account in device settings.")
    } catch (e: GetCredentialException) {
        Log.e(TAG, "Credential Manager error", e)
        GoogleSignInOutcome.Error(e.localizedMessage ?: "Google Sign-In failed. Please try again.")
    } catch (e: Exception) {
        Log.e(TAG, "Firebase Google sign-in error", e)
        GoogleSignInOutcome.Error(e.localizedMessage ?: "Unable to authenticate with Firebase.")
    }
}

suspend fun signOutTester(
    context: Context,
    auth: FirebaseAuth = Firebase.auth
) {
    withContext(NonCancellable) {
        runCatching {
            val credentialManager = CredentialManager.create(context.applicationContext)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        }.onFailure {
            Log.w(TAG, "Failed to clear Credential Manager state", it)
        }
        auth.signOut()
    }
}
