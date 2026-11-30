package com.example.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class OperationType(val label: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

@Serializable
private data class FirestoreErrorPayload(
    val error: String,
    val operationType: String,
    val path: String?,
    val userId: String?,
    val isAnonymous: Boolean
)

fun logFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String?,
    auth: FirebaseAuth
): String {
    val user = auth.currentUser
    val payload = FirestoreErrorPayload(
        error = error.message ?: error.toString(),
        operationType = operationType.label,
        path = path,
        userId = user?.uid,
        isAnonymous = user?.isAnonymous ?: false
    )
    Log.e("FirestoreError", Json.encodeToString(payload), error)
    return error.message ?: "Firestore operation failed"
}
