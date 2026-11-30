package com.example.ui.auth

import android.content.Context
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

object AuthHelper {
    private const val TAG = "MoneyTrackAuth"

    suspend fun attemptAutoSignIn(context: Context, auth: FirebaseAuth): Result<Unit> {
        if (auth.currentUser != null) return Result.success(Unit)
        return try {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(context.getString(R.string.default_web_client_id))
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(context, request)
            handleGoogleCredential(result.credential, auth)
        } catch (e: NoCredentialException) {
            Result.failure(e)
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Auto sign-in cancelled", e)
            Result.failure(e)
        } catch (e: GetCredentialException) {
            Log.w(TAG, "Auto sign-in unavailable: ${e.message}")
            Result.failure(e)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.e(TAG, "Auto sign-in error", e)
            Result.failure(e)
        }
    }

    suspend fun signInWithGoogle(context: Context, auth: FirebaseAuth): Result<Unit> {
        return try {
            val credentialManager = CredentialManager.create(context)
            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(
                serverClientId = context.getString(R.string.default_web_client_id)
            ).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()
            val result = credentialManager.getCredential(context, request)
            handleGoogleCredential(result.credential, auth)
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google sign-in cancelled by user", e)
            Result.failure(Exception("Sign-in cancelled."))
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google accounts available on device", e)
            Result.failure(Exception("No Google account found on this device. Add a Google account in device Settings."))
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Credential Manager error", e)
            Result.failure(Exception(e.message ?: "Google Sign-In failed. Please try again."))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.e(TAG, "Sign-in unexpected error", e)
            Result.failure(e)
        }
    }

    private suspend fun handleGoogleCredential(
        credential: androidx.credentials.Credential,
        auth: FirebaseAuth
    ): Result<Unit> {
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            auth.signInWithCredential(firebaseCred).await()
            return Result.success(Unit)
        }
        return Result.failure(Exception("Unsupported credential type returned."))
    }

    suspend fun signOut(context: Context, auth: FirebaseAuth) {
        withContext(NonCancellable) {
            auth.signOut()
            runCatching {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            }
        }
    }
}
