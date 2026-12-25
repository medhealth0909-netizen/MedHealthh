package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = try {
        Firebase.auth.currentUser
    } catch (_: Exception) {
        null
    }

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

fun friendlyFirestoreMessage(exception: Throwable, isHindi: Boolean): String {
    val rootError = generateSequence(exception) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    val code = rootError?.code
    return when (code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            if (isHindi) "इस कार्रवाई के लिए अनुमति नहीं है।" else "You do not have permission for this action."
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            if (isHindi) "नेटवर्क उपलब्ध नहीं है। कृपया पुनः प्रयास करें।" else "Network unavailable. Please try again."
        FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED ->
            if (isHindi) "आज की डेटाबेस सीमा पूरी हो गई है। कृपया कल पुनः प्रयास करें।" else "Daily database quota reached. Please try again tomorrow."
        else ->
            exception.localizedMessage ?: if (isHindi) "कुछ गलत हो गया।" else "Something went wrong. Please try again."
    }
}
