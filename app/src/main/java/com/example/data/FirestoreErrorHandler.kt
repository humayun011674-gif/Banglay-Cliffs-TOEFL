package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

/**
 * Logs structured JSON diagnostics for Firestore permission or operational failures
 * and returns a clean RuntimeException carrying the serialized diagnostic context.
 */
fun handleFirestoreError(
    exception: Exception,
    operationType: OperationType,
    path: String?
): RuntimeException {
    val user = Firebase.auth.currentUser
    val providerArray = JSONArray()
    user?.providerData?.forEach { info ->
        providerArray.put(
            JSONObject().apply {
                put("providerId", info.providerId)
                put("displayName", info.displayName)
                put("email", info.email)
                put("photoUrl", info.photoUrl?.toString())
            }
        )
    }

    val authInfo = JSONObject().apply {
        put("userId", user?.uid)
        put("email", user?.email)
        put("emailVerified", user?.isEmailVerified)
        put("isAnonymous", user?.isAnonymous)
        put("tenantId", user?.tenantId)
        put("providerInfo", providerArray)
    }

    val errInfo = JSONObject().apply {
        put("error", exception.message ?: exception.toString())
        put("authInfo", authInfo)
        put("operationType", operationType.name.lowercase())
        put("path", path)
    }

    val serialized = errInfo.toString()
    Log.e("FirestoreError", serialized, exception)
    return RuntimeException(serialized, exception)
}
