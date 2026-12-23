package com.example.amordiario.data

import android.content.Context
import android.util.Log
import com.example.amordiario.R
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

class FirestoreOperationException(
    val operationType: OperationType,
    val path: String,
    val rootCause: Throwable
) : Exception("Firestore ${operationType.value} failed at $path: ${rootCause.message}", rootCause)

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = Firebase.auth.currentUser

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

fun formatFirestoreErrorForUser(
    exception: Throwable,
    defaultMessage: String,
    sourceLabel: String? = null,
    context: Context? = null,
    isLinkedPair: Boolean = false
): String {
    val causes = generateSequence(exception) { it.cause }.toList()
    val opException = causes.filterIsInstance<FirestoreOperationException>().firstOrNull()
    val firestoreError = causes.filterIsInstance<FirebaseFirestoreException>().firstOrNull()

    fun s(resId: Int, fallback: String, vararg args: Any): String {
        return context?.let {
            if (args.isEmpty()) it.getString(resId) else it.getString(resId, *args)
        } ?: fallback
    }

    if (Firebase.auth.currentUser == null) {
        return s(
            R.string.fs_err_session_inactive,
            "Tu sesión no está activa. Inicia sesión con Google para cargar tu sala de pareja."
        )
    }

    val resolvedLabel = sourceLabel ?: opException?.path?.let { path ->
        when {
            path.contains("/messages") -> "messages"
            path.contains("/members") -> "members"
            path.contains("/memories") -> "memories"
            path.startsWith("couples/") -> "couples"
            path.startsWith("loveCodes/") -> "loveCodes"
            path.startsWith("usernames/") -> "usernames"
            path.startsWith("userHandles/") -> "userHandles"
            path.startsWith("friendshipRequests/") -> "friendshipRequests"
            path.startsWith("friendConnections/") -> "friendConnections"
            path.startsWith("users/") -> "users"
            else -> path
        }
    }

    return when (firestoreError?.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> {
            val opPath = opException?.path.orEmpty()
            if (opPath.startsWith("usernames/") || opPath.startsWith("userHandles/")) {
                s(
                    R.string.fs_err_username_perm,
                    "No pudimos reservar ese @usuario. Puede que ya esté ocupado o falten permisos en tu cuenta."
                )
            } else {
                val rawDetail = if (!resolvedLabel.isNullOrBlank()) {
                    s(R.string.fs_err_perm_detail_fmt, " a $resolvedLabel", resolvedLabel)
                } else ""
                val detail = when {
                    rawDetail.isBlank() -> ""
                    rawDetail.first().isWhitespace() -> rawDetail
                    else -> " $rawDetail"
                }
                if (isLinkedPair) {
                    "No tienes permisos para acceder$detail en este momento. Tu pareja sigue vinculada 2/2; intenta de nuevo en unos segundos."
                } else {
                    s(
                        R.string.fs_err_perm_denied_fmt,
                        "No tienes permisos para acceder$detail. Verifica que hayas iniciado sesión con tu cuenta correcta o vuelve a vincular tu código.",
                        detail
                    )
                }
            }
        }
        FirebaseFirestoreException.Code.ALREADY_EXISTS ->
            s(
                R.string.fs_err_already_exists,
                "Ese @usuario o registro ya está ocupado. Elige uno diferente."
            )
        FirebaseFirestoreException.Code.ABORTED ->
            s(
                R.string.fs_err_aborted,
                "Hubo un cambio simultáneo en el servidor. Intenta de nuevo en un momento."
            )
        FirebaseFirestoreException.Code.UNAUTHENTICATED ->
            s(
                R.string.fs_err_unauthenticated,
                "Falta iniciar sesión o tu sesión expiró. Vuelve a iniciar sesión con Google."
            )
        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
            s(
                R.string.fs_err_unavailable,
                "Sin conexión con el servidor en este momento. Revisa tu internet e intenta nuevamente."
            )
        FirebaseFirestoreException.Code.NOT_FOUND ->
            s(
                R.string.fs_err_not_found,
                "No se encontró la sala de pareja. Toca Reintentar para crear o restaurar tu sala."
            )
        else -> {
            val raw = causes.firstOrNull { it !is CancellationException }?.localizedMessage.orEmpty()
            if (raw.contains("iniciar sesión", ignoreCase = true) ||
                raw.contains("autenticado", ignoreCase = true) ||
                raw.contains("código", ignoreCase = true) ||
                raw.contains("ocupado", ignoreCase = true)
            ) {
                raw
            } else {
                defaultMessage
            }
        }
    }
}
