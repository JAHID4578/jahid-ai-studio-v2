package com.example.data.firebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE,
}

data class AuthErrorPayload(
    val userId: String?,
    val email: String?,
    val emailVerified: Boolean,
    val isAnonymous: Boolean,
)

data class FirestoreErrorInfo(
    val error: String,
    val operationType: OperationType,
    val path: String?,
    val authInfo: AuthErrorPayload,
)

fun handleFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String?,
): Nothing {
    if (error is CancellationException) throw error
    val user = runCatching { Firebase.auth.currentUser }.getOrNull()
    val info = FirestoreErrorInfo(
        error = error.message ?: error::class.simpleName.orEmpty(),
        operationType = operationType,
        path = path,
        authInfo = AuthErrorPayload(
            userId = user?.uid,
            email = user?.email,
            emailVerified = user?.isEmailVerified == true,
            isAnonymous = user?.isAnonymous == true,
        ),
    )
    val json = JSONObject()
        .put("error", info.error)
        .put("operationType", info.operationType.name)
        .put("path", info.path ?: "")
        .put(
            "authInfo",
            JSONObject()
                .put("userId", info.authInfo.userId ?: "")
                .put("email", info.authInfo.email ?: "")
                .put("emailVerified", info.authInfo.emailVerified)
                .put("isAnonymous", info.authInfo.isAnonymous),
        )
        .toString()
    Log.e("FirestoreError", json, error)
    throw RuntimeException(json, error)
}

fun logFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String?,
) {
    if (error is CancellationException) throw error
    val user = runCatching { Firebase.auth.currentUser }.getOrNull()
    val json = JSONObject()
        .put("error", error.message ?: error::class.simpleName.orEmpty())
        .put("operationType", operationType.name)
        .put("path", path ?: "")
        .put(
            "authInfo",
            JSONObject()
                .put("userId", user?.uid ?: "")
                .put("email", user?.email ?: "")
                .put("emailVerified", user?.isEmailVerified == true)
                .put("isAnonymous", user?.isAnonymous == true),
        )
        .toString()
    Log.e("FirestoreError", json, error)
}
