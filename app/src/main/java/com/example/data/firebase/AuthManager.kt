package com.example.data.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

sealed interface AuthResult {
    data class Success(val user: FirebaseUser) : AuthResult
    data object Cancelled : AuthResult
    data object NoAuthorizedCredential : AuthResult
    data class Failure(val message: String) : AuthResult
}

class AuthManager(private val appContext: Context) {

    private val credentialManager: CredentialManager = CredentialManager.create(appContext)

    private fun webClientId(): String {
        val resId = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        if (resId == 0) {
            throw IllegalStateException("Google Sign-In is not configured (missing default_web_client_id).")
        }
        return appContext.getString(resId)
    }

    suspend fun attemptAutoSignIn(activity: Activity): AuthResult {
        if (Firebase.auth.currentUser != null) {
            return AuthResult.Success(Firebase.auth.currentUser!!)
        }
        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setServerClientId(webClientId())
                .setFilterByAuthorizedAccounts(true)
                .setAutoSelectEnabled(true)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = credentialManager.getCredential(
                context = activity,
                request = request,
            )
            exchangeGoogleCredential(response.credential)
        } catch (e: CancellationException) {
            throw e
        } catch (_: GetCredentialCancellationException) {
            AuthResult.Cancelled
        } catch (_: NoCredentialException) {
            AuthResult.NoAuthorizedCredential
        } catch (e: Exception) {
            AuthResult.Failure(e.message ?: "Automatic sign-in failed")
        }
    }

    suspend fun signInWithGoogle(activity: Activity): AuthResult {
        return try {
            val signInOption = GetSignInWithGoogleOption.Builder(webClientId())
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()

            val response = credentialManager.getCredential(
                context = activity,
                request = request,
            )
            exchangeGoogleCredential(response.credential)
        } catch (e: CancellationException) {
            throw e
        } catch (_: GetCredentialCancellationException) {
            AuthResult.Cancelled
        } catch (_: NoCredentialException) {
            AuthResult.NoAuthorizedCredential
        } catch (e: Exception) {
            AuthResult.Failure(e.message ?: "Unable to complete Google Sign-In")
        }
    }

    private suspend fun exchangeGoogleCredential(credential: androidx.credentials.Credential): AuthResult {
        return try {
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken.idToken, null)
                val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
                val user = authResult.user
                    ?: return AuthResult.Failure("Firebase returned no signed-in user")
                AuthResult.Success(user)
            } else {
                AuthResult.Failure("Unsupported credential type returned")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AuthResult.Failure(e.message ?: "Authentication exchange failed")
        }
    }

    suspend fun signOut() {
        withContext(NonCancellable) {
            Firebase.auth.signOut()
            runCatching {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            }
        }
    }
}
