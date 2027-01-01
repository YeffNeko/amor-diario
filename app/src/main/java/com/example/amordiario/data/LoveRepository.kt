package com.example.amordiario.data

import android.content.Context
import android.util.Log
import com.example.amordiario.BuildConfig
import com.example.amordiario.R
import com.example.amordiario.call.CallIceCandidateDoc
import com.example.amordiario.call.CallStatus
import com.example.amordiario.call.CallType
import com.example.amordiario.call.CoupleCallDoc
import com.example.amordiario.wear.PhoneWearSyncManager
import com.example.amordiario.wear.WearSummaryPayload
import com.example.amordiario.widget.AmorWidgetProvider
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Date
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

class LoveRepository(
    private val dbProvider: () -> FirebaseFirestore,
    private val authProvider: () -> FirebaseAuth = { Firebase.auth },
    val databaseId: String = "",
    private val playServicesChecker: () -> Boolean = { true }
) {
    constructor(
        db: FirebaseFirestore,
        auth: FirebaseAuth = Firebase.auth,
        databaseId: String = ""
    ) : this(
        dbProvider = { db },
        authProvider = { auth },
        databaseId = databaseId,
        playServicesChecker = { true }
    )

    constructor(context: Context) : this(
        dbProvider = { resolveNamedFirestore(context.applicationContext) },
        authProvider = { Firebase.auth },
        databaseId = context.applicationContext.getString(R.string.firestore_database_id),
        playServicesChecker = {
            runCatching {
                com.google.android.gms.common.GoogleApiAvailability.getInstance()
                    .isGooglePlayServicesAvailable(context.applicationContext) ==
                    com.google.android.gms.common.ConnectionResult.SUCCESS
            }.getOrDefault(false)
        }
    )

    fun isPlayServicesAvailable(): Boolean = playServicesChecker()

    private val db: FirebaseFirestore by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { dbProvider() }
    private val auth: FirebaseAuth by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { authProvider() }

    companion object {
        private const val TAG = "LoveRepository"
        const val MAX_AVATAR_BASE64_CHARS = 120_000
        private val DIRECT_UID_REGEX = Regex("^[A-Za-z0-9_-]{20,128}$")

        fun isValidDirectUidInput(raw: String): Boolean {
            val trimmed = raw.trim()
            return trimmed.isNotEmpty() &&
                !trimmed.startsWith("@") &&
                !trimmed.contains(".") &&
                DIRECT_UID_REGEX.matches(trimmed)
        }

        fun isTransientFirestoreError(error: Throwable?): Boolean {
            if (error == null) return false
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            return when (fsErr?.code) {
                FirebaseFirestoreException.Code.UNAVAILABLE,
                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
                FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED,
                FirebaseFirestoreException.Code.ABORTED,
                FirebaseFirestoreException.Code.UNKNOWN -> true
                else -> false
            }
        }

        private fun resolveNamedFirestore(appContext: Context): FirebaseFirestore {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                FirebaseApp.initializeApp(appContext)
            }
            val dbId = appContext.getString(R.string.firestore_database_id).trim()
            require(dbId.isNotBlank() && dbId != "(default)") {
                "firestore_database_id inválido: '$dbId'"
            }
            Log.d(TAG, "Using Firestore databaseId=$dbId")
            return FirebaseFirestore.getInstance(FirebaseApp.getInstance(), dbId)
        }
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Debes iniciar sesión con Google primero.")
    }

    private fun isSessionActiveFor(uid: String): Boolean {
        val current = auth.currentUser
        return current != null && current.uid.isNotBlank() && current.uid == uid
    }

    private fun generateInternalRoomId(uid: String, randomSuffix: String = ""): String {
        val clean = uid.uppercase().filter { it.isLetterOrDigit() }.take(6).padEnd(6, '7')
        return if (randomSuffix.isBlank()) "AMOR-$clean" else "AMOR-${clean.take(4)}$randomSuffix"
    }

    suspend fun ensureUserInitialized(forceRefreshToken: Boolean = false): Result<UserProfileDoc> = withContext(Dispatchers.IO) {
        var path = "users"
        var currentOp = OperationType.WRITE
        try {
            val user = auth.currentUser
                ?: throw IllegalStateException("Debes iniciar sesión con Google para acceder a tu sala de pareja.")
            val uid = user.uid
            require(uid.isNotBlank()) { "Sesión inválida. Inicia sesión con Google nuevamente." }

            try {
                withTimeoutOrNull(4_000L) {
                    if (forceRefreshToken || user.displayName.isNullOrBlank()) {
                        user.reload().await()
                    }
                    user.getIdToken(forceRefreshToken).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Auth metadata/token sync warning: ${e.message}")
            }

            val refreshedUser = auth.currentUser ?: user
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            currentOp = OperationType.GET
            val snap = userRef.get().await()
            val emailPrefix = refreshedUser.email?.substringBefore('@')?.trim()?.take(40)
            val displayName = refreshedUser.displayName?.trim()?.take(40)
                ?.ifBlank { emailPrefix ?: "Tú" }
                ?: emailPrefix?.ifBlank { "Tú" }
                ?: "Tú"

            if (snap.exists()) {
                val existing = try {
                    snap.toObject(
                        UserProfileDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } catch (_: Exception) {
                    null
                }

                val authPhotoUrl = refreshedUser.photoUrl?.toString()?.trim()
                    ?.takeIf { it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true) }
                    ?.take(500)
                // Ensure user has a unique @username (usernames/{username}), legacy userHandles/{handleKey}, and permanent 9-digit numericUid mapping
                val resolvedIdentity = ensureUserIdentityRegistered(
                    uid = uid,
                    preferredUsername = existing?.username?.takeIf { it.isNotBlank() }
                        ?: existing?.usernameLower?.takeIf { it.isNotBlank() }
                        ?: existing?.handle,
                    preferredHandle = existing?.handle,
                    displayName = existing?.boyfriendName?.takeIf { it.isNotBlank() && it != "Tú" } ?: displayName
                )
                val resolvedUsername = resolvedIdentity.username
                val handleStored = resolvedIdentity.handleStored
                val handleKey = resolvedIdentity.handleKey

                var activeProfile = existing
                val needsNameSync = activeProfile != null &&
                    (activeProfile.boyfriendName.isBlank() || activeProfile.boyfriendName == "Tú") &&
                    displayName != "Tú"
                val needsPhotoSync = activeProfile != null &&
                    activeProfile.photoUrl.isNullOrBlank() &&
                    !authPhotoUrl.isNullOrBlank()
                if (activeProfile != null && (
                        activeProfile.username != resolvedUsername ||
                        activeProfile.usernameLower != resolvedUsername ||
                        activeProfile.handle != handleStored ||
                        activeProfile.handleKey != handleKey ||
                        needsNameSync ||
                        needsPhotoSync
                    )
                ) {
                    val resolvedBoyfriendName = if (needsNameSync) displayName else activeProfile.boyfriendName
                    val handleUpdates = mutableMapOf<String, Any>(
                        "username" to resolvedUsername,
                        "usernameLower" to resolvedUsername,
                        "handle" to handleStored,
                        "handleKey" to handleKey,
                        "boyfriendName" to resolvedBoyfriendName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (needsPhotoSync && authPhotoUrl != null) {
                        handleUpdates["photoUrl"] = authPhotoUrl
                    }
                    try {
                        userRef.update(handleUpdates).await()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.w(TAG, "userRef.update(handle) failed, trying merge: ${e.message}")
                        try {
                            userRef.set(handleUpdates, SetOptions.merge()).await()
                        } catch (e2: CancellationException) {
                            throw e2
                        } catch (e2: Exception) {
                            Log.w(TAG, "userRef.set(merge, handle) failed: ${e2.message}")
                        }
                    }
                    activeProfile = activeProfile.copy(
                        username = resolvedUsername,
                        usernameLower = resolvedUsername,
                        handle = handleStored,
                        handleKey = handleKey,
                        boyfriendName = resolvedBoyfriendName,
                        photoUrl = if (needsPhotoSync) authPhotoUrl else activeProfile.photoUrl
                    )
                }

                // Check if any outgoing request was accepted while offline
                val acceptedReq = findFirstAcceptedOutgoingRequest(uid)
                if (acceptedReq != null && acceptedReq.coupleId.isNotBlank()) {
                    completeAcceptedFriendshipRequest(acceptedReq)
                    val refreshedSnap = userRef.get().await().toObject(
                        UserProfileDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    if (refreshedSnap != null) {
                        return@withContext Result.success(
                            refreshedSnap.copy(
                                username = refreshedSnap.username.ifBlank { resolvedUsername },
                                usernameLower = refreshedSnap.usernameLower.ifBlank { resolvedUsername },
                                handle = refreshedSnap.handle.ifBlank { handleStored },
                                handleKey = refreshedSnap.handleKey.ifBlank { handleKey }
                            )
                        )
                    }
                }

                val verifiedCouple = verifyActiveCoupleLink(
                    uid = uid,
                    preferredCoupleId = activeProfile?.coupleId.orEmpty(),
                    displayName = activeProfile?.boyfriendName?.ifBlank { displayName } ?: displayName
                )
                if (activeProfile != null && verifiedCouple.isNotBlank()) {
                    val syncedPartnerUid = if (verifiedCouple == activeProfile.coupleId) activeProfile.partnerUid else ""
                    if (activeProfile.coupleId != verifiedCouple) {
                        runCatching {
                            userRef.set(
                                mapOf(
                                    "userId" to uid,
                                    "coupleId" to verifiedCouple,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                ),
                                SetOptions.merge()
                            ).await()
                        }
                    }
                    return@withContext Result.success(
                        activeProfile.copy(
                            coupleId = verifiedCouple,
                            partnerUid = syncedPartnerUid,
                            username = activeProfile.username.ifBlank { resolvedUsername },
                            usernameLower = activeProfile.usernameLower.ifBlank { resolvedUsername },
                            handle = activeProfile.handle.ifBlank { handleStored },
                            handleKey = activeProfile.handleKey.ifBlank { handleKey }
                        )
                    )
                }
                if (activeProfile != null && activeProfile.coupleId.isNotBlank()) {
                    Log.w(TAG, "coupleId=${activeProfile.coupleId} confirmed inaccessible on server for uid=$uid; clearing stale link fields.")
                    path = userRef.path
                    currentOp = OperationType.UPDATE
                    runCatching {
                        userRef.update(
                            mapOf(
                                "coupleId" to FieldValue.delete(),
                                "partnerLoveId" to FieldValue.delete(),
                                "partnerUid" to FieldValue.delete(),
                                "partnerHandle" to FieldValue.delete(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }

                // Keep existing users unlinked without auto-provisioning/restoring a previous room ID.
                if (activeProfile != null) {
                    val safeLoveId = activeProfile.myLoveId.ifBlank { generateInternalRoomId(uid) }
                    if (activeProfile.myLoveId.isBlank()) {
                        runCatching {
                            userRef.update(
                                mapOf(
                                    "myLoveId" to safeLoveId,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            ).await()
                        }
                    }
                    return@withContext Result.success(
                        activeProfile.copy(
                            myLoveId = safeLoveId,
                            coupleId = "",
                            partnerLoveId = "",
                            partnerUid = "",
                            partnerHandle = "",
                            username = activeProfile.username.ifBlank { resolvedUsername },
                            usernameLower = activeProfile.usernameLower.ifBlank { resolvedUsername },
                            handle = activeProfile.handle.ifBlank { handleStored },
                            handleKey = activeProfile.handleKey.ifBlank { handleKey }
                        )
                    )
                }

                val (validRoomId, newPath, newOp) = provisionFreePersonalRoom(
                    uid = uid,
                    preferredCode = generateInternalRoomId(uid),
                    displayName = displayName
                )
                path = newPath
                currentOp = newOp

                path = userRef.path
                currentOp = OperationType.UPDATE
                try {
                    userRef.update(
                        mapOf(
                            "myLoveId" to validRoomId,
                            "username" to resolvedUsername,
                            "usernameLower" to resolvedUsername,
                            "handle" to handleStored,
                            "handleKey" to handleKey,
                            "coupleId" to validRoomId,
                            "partnerLoveId" to "",
                            "partnerUid" to "",
                            "partnerHandle" to "",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } catch (e: CancellationException) {
                    throw e
                } catch (updateErr: FirebaseFirestoreException) {
                    if (updateErr.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                        currentOp = OperationType.DELETE
                        userRef.delete().await()
                        currentOp = OperationType.CREATE
                        val nowMs = System.currentTimeMillis()
                        userRef.set(buildFreshUserPayload(uid, validRoomId, resolvedUsername, handleStored, handleKey, displayName, nowMs)).await()
                    } else {
                        throw updateErr
                    }
                }

                currentOp = OperationType.GET
                val refreshed = userRef.get().await().toObject(
                    UserProfileDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )?.let {
                    it.copy(
                        username = it.username.ifBlank { resolvedUsername },
                        usernameLower = it.usernameLower.ifBlank { resolvedUsername },
                        handle = it.handle.ifBlank { handleStored },
                        handleKey = it.handleKey.ifBlank { handleKey }
                    )
                } ?: UserProfileDoc(
                    id = uid,
                    userId = uid,
                    myLoveId = validRoomId,
                    username = resolvedUsername,
                    usernameLower = resolvedUsername,
                    handle = handleStored,
                    handleKey = handleKey,
                    coupleId = validRoomId,
                    boyfriendName = activeProfile?.boyfriendName?.ifBlank { displayName } ?: displayName
                )
                return@withContext Result.success(refreshed)
            }

            // Brand-new user registration: atomically claim unique @username + 9-digit numericUid, provision personal room, then save users/{uid}
            val authPhotoUrl = refreshedUser.photoUrl?.toString()?.trim()
                ?.takeIf { it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true) }
                ?.take(500)
            val registeredIdentity = ensureUserIdentityRegistered(
                uid = uid,
                preferredUsername = null,
                preferredHandle = null,
                displayName = displayName
            )
            val resolvedUsername = registeredIdentity.username
            val handleStored = registeredIdentity.handleStored
            val handleKey = registeredIdentity.handleKey

            val (validRoomId, _, _) = provisionFreePersonalRoom(
                uid = uid,
                preferredCode = generateInternalRoomId(uid),
                displayName = displayName
            )

            path = userRef.path
            currentOp = OperationType.CREATE
            val nowMs = System.currentTimeMillis()
            userRef.set(
                buildFreshUserPayload(
                    uid = uid,
                    roomId = validRoomId,
                    username = resolvedUsername,
                    handleStored = handleStored,
                    handleKey = handleKey,
                    displayName = displayName,
                    nowMs = nowMs,
                    photoUrl = authPhotoUrl
                )
            ).await()

            currentOp = OperationType.GET
            val fresh = userRef.get().await().toObject(
                UserProfileDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )?.let {
                it.copy(
                    username = it.username.ifBlank { resolvedUsername },
                    usernameLower = it.usernameLower.ifBlank { resolvedUsername },
                    handle = it.handle.ifBlank { handleStored },
                    handleKey = it.handleKey.ifBlank { handleKey }
                )
            } ?: UserProfileDoc(
                id = uid,
                userId = uid,
                myLoveId = validRoomId,
                username = resolvedUsername,
                usernameLower = resolvedUsername,
                handle = handleStored,
                handleKey = handleKey,
                coupleId = validRoomId,
                boyfriendName = displayName
            )

            Result.success(fresh)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, currentOp, path)
            Result.failure(FirestoreOperationException(currentOp, path, e))
        }
    }

    private data class RegisteredUserIdentity(
        val username: String,
        val handleStored: String,
        val handleKey: String
    )

    private fun buildFreshUserPayload(
        uid: String,
        roomId: String,
        username: String,
        handleStored: String,
        handleKey: String,
        displayName: String,
        nowMs: Long,
        photoUrl: String? = null
    ): Map<String, Any> = buildMap {
        put("userId", uid)
        put("myLoveId", roomId)
        put("username", username)
        put("usernameLower", username)
        put("handle", handleStored)
        put("handleKey", handleKey)
        put("coupleId", roomId)
        put("boyfriendName", displayName)
        put("girlfriendName", "Mi Amor")
        put("girlfriendNickname", "Mi Vida")
        put("anniversaryMillis", nowMs - 86_400_000L * 180L)
        put("reunionMillis", nowMs + 86_400_000L * 14L)
        if (!photoUrl.isNullOrBlank()) put("photoUrl", photoUrl)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    private suspend fun ensureUserIdentityRegistered(
        uid: String,
        preferredUsername: String?,
        preferredHandle: String?,
        displayName: String
    ): RegisteredUserIdentity {
        val cleanDisplayName = displayName.ifBlank { "Tú" }.take(60)
        val normalizedPreferred = preferredUsername?.let { UsernameHelper.sanitizeFallback(it) }
            ?.takeIf { UsernameHelper.isValidFormat(it) }

        val usernameCandidates = buildList {
            if (normalizedPreferred != null) add(normalizedPreferred)
            add(UsernameHelper.sanitizeFallback(HandleHelper.buildDefaultHandleCandidate(displayName, uid, 0)))
            add(UsernameHelper.sanitizeFallback(HandleHelper.buildDefaultHandleCandidate(displayName, uid, 1)))
            add(UsernameHelper.sanitizeFallback(HandleHelper.buildDefaultHandleCandidate(displayName, uid, 2)))
            val fallbackSuffix = UUID.randomUUID().toString().replace("-", "").take(6).lowercase()
            add("amor$fallbackSuffix")
        }.filter { UsernameHelper.isValidFormat(it) }.distinct()

        var claimedUsername = normalizedPreferred
            ?: usernameCandidates.firstOrNull()
            ?: "amor${uid.take(6).lowercase()}"

        for (candidate in usernameCandidates) {
            val unameRef = db.collection("usernames").document(candidate)
            val snap = try {
                unameRef.get().await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (normalizedPreferred != null && candidate == normalizedPreferred) {
                    claimedUsername = candidate
                    break
                }
                continue
            }
            if (snap.exists()) {
                val ownerUid = snap.getString("uid")
                if (ownerUid == uid) {
                    claimedUsername = candidate
                    break
                }
            } else {
                try {
                    unameRef.set(
                        mapOf(
                            "uid" to uid,
                            "username" to candidate,
                            "displayName" to cleanDisplayName,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    claimedUsername = candidate
                    break
                } catch (e: CancellationException) {
                    throw e
                } catch (e: FirebaseFirestoreException) {
                    if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) continue
                    throw e
                }
            }
        }

        val handleStored = claimedUsername
        val legacyKeyCandidate = HandleHelper.normalizeHandleKey(claimedUsername).takeIf { it.length >= 3 }
        if (legacyKeyCandidate != null) {
            runCatching {
                val legacyRef = db.collection("userHandles").document(legacyKeyCandidate)
                val legacySnap = legacyRef.get().await()
                if (!legacySnap.exists()) {
                    legacyRef.set(
                        mapOf(
                            "ownerUid" to uid,
                            "handle" to handleStored,
                            "handleKey" to legacyKeyCandidate,
                            "displayName" to cleanDisplayName,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
        }
        val effectiveLegacyKey = legacyKeyCandidate
            ?: HandleHelper.normalizeHandleKey(preferredHandle ?: "amor${uid.take(6).lowercase()}")

        // Atomically reserve permanent 9-digit numericUid in usernames/{numId} and userHandles/{numId}
        ensureNumericUidRegistered(uid = uid, displayName = cleanDisplayName)

        return RegisteredUserIdentity(
            username = claimedUsername,
            handleStored = handleStored,
            handleKey = effectiveLegacyKey
        )
    }

    private suspend fun ensureNumericUidRegistered(
        uid: String,
        displayName: String
    ): String? {
        val cleanDisplayName = displayName.trim().ifBlank { "Tú" }.take(60)
        val candidates = NumericUidHelper.candidateNumericUids(uid)
        for (numId in candidates) {
            val unameRef = db.collection("usernames").document(numId)
            val handleRef = db.collection("userHandles").document(numId)
            val reserved = try {
                db.runTransaction { tx ->
                    val unameSnap = tx.get(unameRef)
                    val handleSnap = tx.get(handleRef)
                    val unameOwner = unameSnap.getString("uid")
                    val handleOwner = handleSnap.getString("ownerUid")
                    if ((unameSnap.exists() && unameOwner != uid) ||
                        (handleSnap.exists() && handleOwner != uid)
                    ) {
                        return@runTransaction false
                    }
                    if (!unameSnap.exists() || unameSnap.getString("displayName") != cleanDisplayName) {
                        tx.set(
                            unameRef,
                            mapOf(
                                "uid" to uid,
                                "username" to numId,
                                "displayName" to cleanDisplayName,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    if (!handleSnap.exists()) {
                        tx.set(
                            handleRef,
                            mapOf(
                                "ownerUid" to uid,
                                "handle" to numId,
                                "handleKey" to numId,
                                "displayName" to cleanDisplayName,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    } else if (handleSnap.getString("displayName") != cleanDisplayName) {
                        tx.update(
                            handleRef,
                            mapOf(
                                "handle" to numId,
                                "displayName" to cleanDisplayName,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    true
                }.await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
            if (reserved) return numId
        }
        return null
    }

    private suspend fun findFirstAcceptedOutgoingRequest(uid: String): FriendshipRequestDoc? {
        return try {
            val snap = db.collection("friendshipRequests")
                .whereEqualTo("fromUid", uid)
                .get()
                .await()
            snap.toObjects(FriendshipRequestDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .firstOrNull { it.status == "accepted" && it.coupleId.isNotBlank() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun verifyRoomAccessAndSyncMember(
        coupleId: String,
        uid: String,
        displayName: String
    ): Boolean {
        return try {
            val coupleRef = db.collection("couples").document(coupleId)
            val coupleSnap = coupleRef.get(com.google.firebase.firestore.Source.SERVER).await()
            if (!coupleSnap.exists()) {
                false
            } else {
                val members = (coupleSnap.get("memberUids") as? List<*>).orEmpty().filterIsInstance<String>()
                if (!members.contains(uid)) {
                    false
                } else {
                    ensureMemberDocExists(coupleId, uid, displayName)
                    true
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                e.code == FirebaseFirestoreException.Code.NOT_FOUND
            ) {
                Log.w(TAG, "verifyRoomAccessAndSyncMember server denied for couples/$coupleId: ${e.code}")
                false
            } else {
                // Transient offline/timeout error: do NOT destroy active coupleId!
                throw e
            }
        }
    }

    private suspend fun provisionFreePersonalRoom(
        uid: String,
        preferredCode: String,
        displayName: String
    ): Triple<String, String, OperationType> {
        val candidates = listOf(
            preferredCode,
            generateInternalRoomId(uid, UUID.randomUUID().toString().replace("-", "").take(4).uppercase()),
            generateInternalRoomId(uid, UUID.randomUUID().toString().replace("-", "").take(6).uppercase())
        ).distinct()

        var lastError: Exception? = null
        var lastPath = "couples"
        var lastOp = OperationType.WRITE

        for (code in candidates) {
            try {
                val coupleRef = db.collection("couples").document(code)
                lastPath = coupleRef.path
                lastOp = OperationType.GET
                val coupleSnap = try {
                    coupleRef.get().await()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: FirebaseFirestoreException) {
                    if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                        lastError = e
                        continue
                    }
                    throw e
                }

                if (coupleSnap.exists()) {
                    val members = (coupleSnap.get("memberUids") as? List<*>).orEmpty().filterIsInstance<String>()
                    if (!members.contains(uid)) {
                        continue
                    }
                } else {
                    lastOp = OperationType.CREATE
                    val nowMs = System.currentTimeMillis()
                    coupleRef.set(
                        mapOf(
                            "ownerUid" to uid,
                            "memberUids" to listOf(uid),
                            "relationshipMode" to "distance",
                            "petSpecies" to "chick",
                            "petName" to "Pío",
                            "petOutfit" to "crown",
                            "petHappiness" to 85L,
                            "petEnergy" to 85L,
                            "petHunger" to 80L,
                            "petLastFedAtMillis" to nowMs,
                            "petLastCaredAtMillis" to nowMs,
                            "petStageBonusXp" to 0L,
                            "petStatus" to "active",
                            "petCoins" to 120L,
                            "petUnlockedOutfits" to "crown,bow",
                            "reunionMillis" to (nowMs + 86_400_000L * 14L),
                            "coupleTastes" to "",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }

                lastPath = "couples/$code/members/$uid"
                lastOp = OperationType.WRITE
                ensureMemberDocExists(code, uid, displayName)

                return Triple(code, lastPath, lastOp)
            } catch (e: CancellationException) {
                throw e
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    lastError = e
                    continue
                }
                throw e
            }
        }

        throw lastError ?: IllegalStateException("No se pudo crear una sala de pareja válida.")
    }

    private suspend fun ensureMemberDocExists(coupleId: String, uid: String, displayName: String) {
        val coupleSnap = db.collection("couples").document(coupleId).get().await()
        val roomMembers = (coupleSnap.get("memberUids") as? List<*>)
            ?.filterIsInstance<String>()
            ?.ifEmpty { listOf(uid) }
            ?: listOf(uid)

        val memberRef = db.collection("couples").document(coupleId)
            .collection("members").document(uid)
        val memberSnap = memberRef.get().await()
        val authPhotoUrl = auth.currentUser?.photoUrl?.toString()?.take(500)?.ifBlank { null }
        val userAvatarSnap = runCatching { db.collection("users").document(uid).get().await() }.getOrNull()
        val userSavedB64 = userAvatarSnap?.getString("avatarBase64")?.trim()?.takeIf { it.isNotBlank() && it.length <= MAX_AVATAR_BASE64_CHARS }
        val userSavedPhotoUrl = userAvatarSnap?.getString("photoUrl")?.trim()?.take(500)?.ifBlank { null } ?: authPhotoUrl
        if (!memberSnap.exists()) {
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "memberUids" to roomMembers,
                "displayName" to displayName.ifBlank { "Tú" }.take(60),
                "moodEmoji" to "🥰",
                "moodLabel" to "Feliz contigo",
                "locationShared" to false,
                "avatarBase64" to userSavedB64,
                "photoUrl" to userSavedPhotoUrl,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            memberRef.set(payload).await()
        } else {
            val updates = mutableMapOf<String, Any>()
            val currentList = (memberSnap.get("memberUids") as? List<*>).orEmpty().filterIsInstance<String>()
            if (currentList != roomMembers && roomMembers.contains(uid)) {
                updates["memberUids"] = roomMembers
            }
            val currentB64 = memberSnap.getString("avatarBase64")
            if (currentB64.isNullOrBlank() && !userSavedB64.isNullOrBlank()) {
                updates["avatarBase64"] = userSavedB64
            }
            val currentPhoto = memberSnap.getString("photoUrl")
            if (currentPhoto.isNullOrBlank() && !userSavedPhotoUrl.isNullOrBlank()) {
                updates["photoUrl"] = userSavedPhotoUrl
            }
            if (updates.isNotEmpty()) {
                updates["updatedAt"] = FieldValue.serverTimestamp()
                memberRef.update(updates).await()
            }
        }
    }

    suspend fun checkUsernameAvailability(rawInput: String): Result<UsernameAvailabilityState> =
        withContext(Dispatchers.IO) {
            val validationError = UsernameHelper.validationError(rawInput)
            if (validationError != null) {
                return@withContext Result.success(UsernameAvailabilityState.Invalid(validationError))
            }
            val normalized = UsernameHelper.normalize(rawInput)
            val path = "usernames/$normalized"
            return@withContext try {
                val uid = requireUserId()
                val snap = db.collection("usernames").document(normalized).get().await()
                val state = when {
                    !snap.exists() -> UsernameAvailabilityState.Available(normalized)
                    snap.getString("uid") == uid -> UsernameAvailabilityState.SameAsCurrent(normalized)
                    else -> UsernameAvailabilityState.Taken(normalized)
                }
                Result.success(state)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.GET, path)
                Result.success(
                    UsernameAvailabilityState.Error(
                        formatFirestoreErrorForUser(e, "Sin conexión para comprobar disponibilidad.")
                    )
                )
            }
        }

    suspend fun changeUsernameAtomically(
        rawInput: String,
        fallbackDisplayName: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val validationError = UsernameHelper.validationError(rawInput)
        if (validationError != null) {
            return@withContext Result.failure(IllegalArgumentException(validationError))
        }
        val newUsername = UsernameHelper.normalize(rawInput)
        val newHandleStored = newUsername
        val newLegacyKey = HandleHelper.normalizeHandleKey(newUsername).takeIf { it.length >= 3 }
        var path = "usernames/$newUsername"
        var currentOp = OperationType.WRITE

        return@withContext try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val newUsernameRef = db.collection("usernames").document(newUsername)

            var oldLegacyKeyToRemove: String? = null
            var resolvedDisplayName = fallbackDisplayName.trim().take(60).ifBlank { "Tú" }

            db.runTransaction { transaction ->
                // 1. All reads MUST occur before any writes in a Firestore transaction
                val userSnap = transaction.get(userRef)
                if (!userSnap.exists()) {
                    throw IllegalStateException("Tu perfil aún no está listo. Intenta en unos segundos.")
                }
                val protectedNumericUids = NumericUidHelper.candidateNumericUids(uid).toSet()
                val oldUsernameCandidates = listOf(
                    UsernameHelper.normalize(userSnap.getString("username").orEmpty()),
                    UsernameHelper.normalize(userSnap.getString("usernameLower").orEmpty()),
                    UsernameHelper.normalize(userSnap.getString("handle").orEmpty()),
                    UsernameHelper.normalize(userSnap.getString("handleKey").orEmpty())
                )
                    .filter { UsernameHelper.isValidFormat(it) && it != newUsername && it !in protectedNumericUids }
                    .distinct()

                val oldHandleKey = userSnap.getString("handleKey").orEmpty()
                if (oldHandleKey.isNotBlank() && oldHandleKey != newLegacyKey && oldHandleKey !in protectedNumericUids) {
                    oldLegacyKeyToRemove = oldHandleKey
                }
                val snapBoyfriendName = userSnap.getString("boyfriendName").orEmpty().trim()
                if (snapBoyfriendName.isNotBlank()) {
                    resolvedDisplayName = snapBoyfriendName.take(60)
                }

                val targetSnap = transaction.get(newUsernameRef)
                val oldUsernameSnaps = oldUsernameCandidates.map { oldCandidate ->
                    val oldRef = db.collection("usernames").document(oldCandidate)
                    oldRef to transaction.get(oldRef)
                }

                // 2. Verify uniqueness
                if (targetSnap.exists()) {
                    val ownerUid = targetSnap.getString("uid").orEmpty()
                    if (ownerUid != uid) {
                        throw IllegalStateException("El usuario @$newUsername ya está ocupado.")
                    }
                }

                // 3. Atomic writes: claim new index, update user profile, delete all previous indexes owned by uid
                transaction.set(
                    newUsernameRef,
                    mapOf(
                        "uid" to uid,
                        "username" to newUsername,
                        "displayName" to resolvedDisplayName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val userUpdates = mutableMapOf<String, Any>(
                    "username" to newUsername,
                    "usernameLower" to newUsername,
                    "handle" to newHandleStored,
                    "handleKey" to (newLegacyKey ?: ""),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                transaction.update(userRef, userUpdates)

                for ((oldRef, oldSnap) in oldUsernameSnaps) {
                    if (oldSnap.exists() && oldSnap.getString("uid") == uid) {
                        transaction.delete(oldRef)
                    }
                }
                null
            }.await()

            // Best-effort sync of legacy userHandles lookup without risking transaction failure
            if (!oldLegacyKeyToRemove.isNullOrBlank()) {
                runCatching {
                    val oldRef = db.collection("userHandles").document(oldLegacyKeyToRemove!!)
                    val oldSnap = oldRef.get().await()
                    if (oldSnap.exists() && oldSnap.getString("ownerUid") == uid) {
                        oldRef.delete().await()
                    }
                }
            }
            if (!newLegacyKey.isNullOrBlank()) {
                runCatching {
                    val legacyRef = db.collection("userHandles").document(newLegacyKey)
                    val legacySnap = legacyRef.get().await()
                    if (!legacySnap.exists() || legacySnap.getString("ownerUid") == uid) {
                        legacyRef.set(
                            mapOf(
                                "ownerUid" to uid,
                                "handle" to newHandleStored,
                                "handleKey" to newLegacyKey,
                                "displayName" to resolvedDisplayName,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }

            Result.success(newUsername)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, currentOp, path)
            Result.failure(
                if (e is IllegalStateException || e is IllegalArgumentException) e
                else FirestoreOperationException(currentOp, path, e)
            )
        }
    }

    data class ResolvedTarget(
        val doc: UserHandleDoc,
        val targetUid: String = doc.ownerUid,
        val resolvedVia: String,
        val usedFallback: Boolean = false,
        val isDirectUid: Boolean = false
    )

    private fun splitTargetQueryAndFallback(rawInput: String, explicitFallback: String = ""): Pair<String, String> {
        val trimmed = rawInput.trim()
        val extFb = explicitFallback.trim()
        if (trimmed.isEmpty()) return "" to extFb

        val atMatch = Regex("(@[a-zA-Z0-9._]+)").find(trimmed)
        if (atMatch != null) {
            val extractedHandle = atMatch.value
            val withoutHandle = trimmed
                .replace(extractedHandle, "")
                .replace(Regex("[()\\[\\],/|;]+"), " ")
                .trim()
            if (NumericUidHelper.normalizeNumericUid(withoutHandle) != null) {
                return withoutHandle to extFb.ifBlank { extractedHandle }
            }
        }
        return trimmed to extFb
    }

    private suspend fun lookupTargetByNumericUid(numericUid: String): UserHandleDoc? {
        val unameSnap = db.collection("usernames").document(numericUid).get().await()
        if (unameSnap.exists()) {
            val ownerUid = unameSnap.getString("uid").orEmpty()
            if (ownerUid.isNotBlank()) {
                val dName = unameSnap.getString("displayName")?.ifBlank { "Usuario ($numericUid)" }
                    ?: "Usuario ($numericUid)"
                return UserHandleDoc(
                    id = numericUid,
                    ownerUid = ownerUid,
                    handle = "uid:$numericUid",
                    handleKey = numericUid,
                    displayName = dName
                )
            }
        }
        val handleSnap = db.collection("userHandles").document(numericUid).get().await()
        if (handleSnap.exists()) {
            val ownerUid = handleSnap.getString("ownerUid").orEmpty()
            if (ownerUid.isNotBlank()) {
                val dName = handleSnap.getString("displayName")?.ifBlank { "Usuario ($numericUid)" }
                    ?: "Usuario ($numericUid)"
                return UserHandleDoc(
                    id = numericUid,
                    ownerUid = ownerUid,
                    handle = "uid:$numericUid",
                    handleKey = numericUid,
                    displayName = dName
                )
            }
        }
        return null
    }

    private suspend fun lookupTargetByUsername(rawHandle: String): UserHandleDoc? {
        val cleanUsername = UsernameHelper.normalize(rawHandle)
        val legacyKey = HandleHelper.normalizeHandleKey(rawHandle)
        if (!UsernameHelper.isValidFormat(cleanUsername) && legacyKey.length < 3) {
            return null
        }
        if (UsernameHelper.isValidFormat(cleanUsername)) {
            val unameSnap = db.collection("usernames").document(cleanUsername).get().await()
            if (unameSnap.exists()) {
                val ownerUid = unameSnap.getString("uid").orEmpty()
                if (ownerUid.isNotBlank()) {
                    val rawUname = unameSnap.getString("username")?.ifBlank { cleanUsername } ?: cleanUsername
                    val uname = UsernameHelper.normalize(rawUname).ifBlank { cleanUsername }
                    val dName = unameSnap.getString("displayName")?.ifBlank { "@$uname" } ?: "@$uname"
                    return UserHandleDoc(
                        id = unameSnap.id,
                        ownerUid = ownerUid,
                        handle = "@$uname",
                        handleKey = uname,
                        displayName = dName
                    )
                }
            }
        }
        if (legacyKey.length >= 3) {
            val snap = db.collection("userHandles").document(legacyKey).get().await()
            if (snap.exists()) {
                val doc = snap.toObject(UserHandleDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (doc != null && doc.ownerUid.isNotBlank()) {
                    val displayHandle = HandleHelper.formatHandleDisplay(doc.handle.ifBlank { doc.handleKey })
                    return doc.copy(
                        handle = displayHandle.ifBlank { "@$legacyKey" },
                        handleKey = HandleHelper.normalizeHandleKey(doc.handleKey.ifBlank { legacyKey })
                    )
                }
            }
        }
        return null
    }

    /**
     * Symmetric target resolver for @usuario, 9-digit numericUid, and direct Firebase UID.
     * Uses firestore.rules-compatible indexes (usernames/{key}, userHandles/{key}) and falls back cleanly
     * from numericUid -> @usuario through the exact same validation gate.
     */
    suspend fun resolveTarget(rawQuery: String, fallbackHandle: String = ""): Result<ResolvedTarget?> {
        val (primary, fallback) = splitTargetQueryAndFallback(rawQuery, fallbackHandle)
        if (primary.isBlank() && fallback.isBlank()) {
            return Result.failure(
                IllegalArgumentException("Escribe un @usuario válido (3-20 caracteres) o el UID numérico de 9 dígitos.")
            )
        }
        val numericUid = NumericUidHelper.normalizeNumericUid(primary)
        val isDirectUid = isValidDirectUidInput(primary)
        val cleanUsername = UsernameHelper.normalize(primary)
        val legacyKey = HandleHelper.normalizeHandleKey(primary)
        if (numericUid == null && !isDirectUid && !UsernameHelper.isValidFormat(cleanUsername) && legacyKey.length < 3) {
            return Result.failure(
                IllegalArgumentException("Escribe un @usuario válido (3-20 caracteres) o el UID numérico de 9 dígitos.")
            )
        }
        val errorPath = when {
            numericUid != null -> "usernames/$numericUid"
            UsernameHelper.isValidFormat(cleanUsername) -> "usernames/$cleanUsername"
            else -> "userHandles/$legacyKey"
        }

        return try {
            val selfUid = requireUserId()
            val resolved: ResolvedTarget? = when {
                numericUid != null -> {
                    var numericErr: Exception? = null
                    val fromNum = try {
                        lookupTargetByNumericUid(numericUid)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        numericErr = e
                        null
                    }
                    if (fromNum != null) {
                        ResolvedTarget(
                            doc = fromNum,
                            targetUid = fromNum.ownerUid,
                            resolvedVia = "numeric_uid",
                            usedFallback = false,
                            isDirectUid = true
                        )
                    } else {
                        val fbCandidate = fallback.ifBlank {
                            if (cleanUsername != numericUid) primary else ""
                        }
                        val fromFb = if (fbCandidate.isNotBlank()) lookupTargetByUsername(fbCandidate) else null
                        if (fromFb != null) {
                            ResolvedTarget(
                                doc = fromFb,
                                targetUid = fromFb.ownerUid,
                                resolvedVia = "username_fallback",
                                usedFallback = true,
                                isDirectUid = false
                            )
                        } else if (numericErr != null) {
                            throw numericErr
                        } else {
                            null
                        }
                    }
                }
                isDirectUid -> {
                    val shortUid = primary.take(8)
                    val directDoc = UserHandleDoc(
                        id = primary,
                        ownerUid = primary,
                        handle = "uid:$shortUid",
                        handleKey = primary,
                        displayName = "Usuario ($shortUid)"
                    )
                    ResolvedTarget(
                        doc = directDoc,
                        targetUid = primary,
                        resolvedVia = "direct_uid",
                        usedFallback = false,
                        isDirectUid = true
                    )
                }
                else -> {
                    val fromUser = lookupTargetByUsername(primary)
                    fromUser?.let {
                        ResolvedTarget(
                            doc = it,
                            targetUid = it.ownerUid,
                            resolvedVia = "username",
                            usedFallback = false,
                            isDirectUid = false
                        )
                    }
                }
            }

            // Shared validation gate: block self-linking identically across all paths
            if (resolved != null && resolved.targetUid == selfUid) {
                val msg = if (resolved.isDirectUid && !resolved.usedFallback) {
                    "Ese es tu propio UID. Pega el UID o @usuario de tu pareja."
                } else {
                    "Ese es tu propio usuario (${resolved.doc.handle}). Busca el de tu pareja."
                }
                return Result.failure(IllegalArgumentException(msg))
            }

            Result.success(resolved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, errorPath)
            Result.failure(FirestoreOperationException(OperationType.GET, errorPath, e))
        }
    }

    suspend fun searchUserByHandle(rawHandle: String, fallbackHandle: String = ""): Result<UserHandleDoc?> =
        resolveTarget(rawHandle, fallbackHandle).map { it?.doc }

    suspend fun sendFriendshipRequest(
        targetHandleDoc: UserHandleDoc,
        senderHandle: String,
        senderName: String,
        relationshipMode: String
    ): Result<String> {
        val reqId = UUID.randomUUID().toString().replace("-", "").take(24)
        val path = "friendshipRequests/$reqId"
        return try {
            val uid = requireUserId()
            if (targetHandleDoc.ownerUid == uid) {
                return Result.failure(IllegalArgumentException("No puedes enviarte una solicitud a ti mismo."))
            }
            val safeMode = if (relationshipMode == "nearby") "nearby" else "distance"

            // Prevent active duplicates (pending, accepted, or linked) in either direction to avoid half-linked pairs
            val activeStatuses = setOf("pending", "accepted", "linked")
            val existingActive = db.collection("friendshipRequests")
                .whereEqualTo("fromUid", uid)
                .get()
                .await()
                .toObjects(FriendshipRequestDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .firstOrNull { it.toUid == targetHandleDoc.ownerUid && it.status.lowercase() in activeStatuses }
            if (existingActive != null) {
                val msg = if (existingActive.status.equals("pending", ignoreCase = true)) {
                    "Ya enviaste una solicitud pendiente a ${targetHandleDoc.handle}."
                } else {
                    "Ya existe un vínculo o solicitud activa con ${targetHandleDoc.handle}. Desvincula primero si deseas reconectar."
                }
                return Result.failure(IllegalStateException(msg))
            }
            val incomingActive = db.collection("friendshipRequests")
                .whereEqualTo("toUid", uid)
                .get()
                .await()
                .toObjects(FriendshipRequestDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .firstOrNull { it.fromUid == targetHandleDoc.ownerUid && it.status.lowercase() in activeStatuses }
            if (incomingActive != null) {
                val msg = if (incomingActive.status.equals("pending", ignoreCase = true)) {
                    "${incomingActive.fromName} ya te envió una solicitud pendiente. Acéptala en 'Solicitudes recibidas'."
                } else {
                    "Ya existe un vínculo o solicitud activa con ${targetHandleDoc.handle}. Desvincula primero si deseas reconectar."
                }
                return Result.failure(IllegalStateException(msg))
            }

            val cleanSenderHandle = UsernameHelper.normalize(senderHandle)
                .takeIf { UsernameHelper.isValidFormat(it) }
                ?: HandleHelper.normalizeHandleKey(senderHandle).takeIf { it.length >= 3 }
                ?: "uid:${uid.take(8)}"
            val cleanTargetHandle = if (targetHandleDoc.handle.startsWith("uid:", ignoreCase = true)) {
                targetHandleDoc.handle.trim().take(40)
            } else {
                UsernameHelper.normalize(targetHandleDoc.handle)
                    .takeIf { UsernameHelper.isValidFormat(it) }
                    ?: HandleHelper.normalizeHandleKey(targetHandleDoc.handleKey).takeIf { it.length >= 3 }
                    ?: "uid:${targetHandleDoc.ownerUid.take(8)}"
            }

            val payload = mapOf(
                "fromUid" to uid,
                "fromHandle" to cleanSenderHandle,
                "fromName" to senderName.trim().take(60).ifBlank { "Tu Amor" },
                "toUid" to targetHandleDoc.ownerUid,
                "toHandle" to cleanTargetHandle,
                "toName" to targetHandleDoc.displayName.trim().take(60).ifBlank { "Mi Amor" },
                "relationshipMode" to safeMode,
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("friendshipRequests").document(reqId).set(payload).await()
            Result.success(reqId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(FirestoreOperationException(OperationType.CREATE, path, e))
        }
    }

    fun observeIncomingRequests(uid: String): Flow<List<FriendshipRequestDoc>> = flow {
        if (!isSessionActiveFor(uid)) {
            emit(emptyList())
            return@flow
        }
        val path = "friendshipRequests"
        emitAll(
            db.collection("friendshipRequests")
                .whereEqualTo("toUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FriendshipRequestDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status == "pending" }
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) emit(emptyList())
                    else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.LIST, path)
                        throw FirestoreOperationException(OperationType.LIST, path, root)
                    }
                }
        )
    }

    fun observeOutgoingRequests(uid: String): Flow<List<FriendshipRequestDoc>> = flow {
        if (!isSessionActiveFor(uid)) {
            emit(emptyList())
            return@flow
        }
        val path = "friendshipRequests"
        emitAll(
            db.collection("friendshipRequests")
                .whereEqualTo("fromUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FriendshipRequestDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) emit(emptyList())
                    else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.LIST, path)
                        throw FirestoreOperationException(OperationType.LIST, path, root)
                    }
                }
        )
    }

    suspend fun respondToFriendshipRequest(
        request: FriendshipRequestDoc,
        accept: Boolean,
        selectedMode: String,
        myDisplayName: String
    ): Result<String> {
        var path = "friendshipRequests/${request.id}"
        var currentOp = OperationType.UPDATE
        var createdCoupleRef: com.google.firebase.firestore.DocumentReference? = null
        var createdMemberRef: com.google.firebase.firestore.DocumentReference? = null
        return try {
            val uid = requireUserId()
            require(request.toUid == uid) { "Esta solicitud no te pertenece." }
            val reqRef = db.collection("friendshipRequests").document(request.id)

            // Re-read request to prevent double-accept creating duplicate rooms
            val latestSnap = reqRef.get().await()
            if (!latestSnap.exists()) {
                return Result.failure(IllegalStateException("Esta solicitud ya no existe o fue eliminada."))
            }
            val latestStatus = latestSnap.getString("status").orEmpty()
            if (latestStatus != "pending") {
                return Result.failure(IllegalStateException("Esta solicitud ya fue procesada."))
            }

            if (!accept) {
                reqRef.update(
                    mapOf(
                        "status" to "rejected",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                return Result.success("rejected")
            }

            val safeMode = if (selectedMode == "nearby") "nearby" else "distance"
            val newCoupleId = "PAREJA-${UUID.randomUUID().toString().replace("-", "").take(10).uppercase()}"
            val members = listOf(uid, request.fromUid)
            val nowMs = System.currentTimeMillis()

            // 1. Create shared CoupleRoom with BOTH UIDs
            val coupleRef = db.collection("couples").document(newCoupleId)
            path = coupleRef.path
            currentOp = OperationType.CREATE
            coupleRef.set(
                mapOf(
                    "ownerUid" to uid,
                    "memberUids" to members,
                    "relationshipMode" to safeMode,
                    "petSpecies" to "chick",
                    "petName" to "Pío",
                    "petOutfit" to "crown",
                    "petHappiness" to 92L,
                    "petEnergy" to 92L,
                    "petHunger" to 90L,
                    "petLastFedAtMillis" to nowMs,
                    "petLastCaredAtMillis" to nowMs,
                    "petStageBonusXp" to 10L,
                    "petStatus" to "active",
                    "petCoins" to 120L,
                    "petUnlockedOutfits" to "crown,bow",
                    "reunionMillis" to (nowMs + 86_400_000L * 14L),
                    "coupleTastes" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            createdCoupleRef = coupleRef

            // 2. Create recipient's member doc inside the new shared room (mirroring real saved avatar)
            val selfUserSnap = runCatching { db.collection("users").document(uid).get().await() }.getOrNull()
            val selfAvatarB64 = selfUserSnap?.getString("avatarBase64")?.trim()?.takeIf { it.isNotBlank() && it.length <= MAX_AVATAR_BASE64_CHARS }
            val selfPhotoUrl = selfUserSnap?.getString("photoUrl")?.trim()?.take(500)?.takeIf { it.isNotBlank() }
                ?: auth.currentUser?.photoUrl?.toString()?.trim()?.take(500)?.takeIf { it.isNotBlank() }
            val memberRef = coupleRef.collection("members").document(uid)
            path = memberRef.path
            currentOp = OperationType.CREATE
            val memberPayload = mutableMapOf<String, Any>(
                "userId" to uid,
                "memberUids" to members,
                "displayName" to myDisplayName.trim().take(60).ifBlank { "Tú" },
                "moodEmoji" to "💞",
                "moodLabel" to "Esperando confirmación",
                "locationShared" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (selfAvatarB64 != null) memberPayload["avatarBase64"] = selfAvatarB64
            if (selfPhotoUrl != null) memberPayload["photoUrl"] = selfPhotoUrl
            memberRef.set(memberPayload).await()
            createdMemberRef = memberRef

            // 3. Mark friendshipRequest as accepted (sender completes 'linked' once synced)
            path = reqRef.path
            currentOp = OperationType.UPDATE
            reqRef.update(
                mapOf(
                    "status" to "accepted",
                    "coupleId" to newCoupleId,
                    "relationshipMode" to safeMode,
                    "toName" to myDisplayName.trim().take(60).ifBlank { request.toName },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // 4. Update recipient's private user profile to point to newCoupleId without inverting roles
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            currentOp = OperationType.WRITE
            val selfClean = myDisplayName.trim().take(60)
            val partnerClean = request.fromName.trim().take(60).takeIf { it.isNotBlank() && it != selfClean }
            val cleanPartnerHandle = if (request.fromHandle.startsWith("uid:", ignoreCase = true)) {
                request.fromHandle.trim().take(40)
            } else {
                UsernameHelper.sanitizeFallback(request.fromHandle)
                    .ifBlank { HandleHelper.normalizeHandleKey(request.fromHandle) }
                    .ifBlank { request.fromHandle.trim().take(40) }
            }
            val userPayload = mutableMapOf<String, Any>(
                "userId" to uid,
                "coupleId" to newCoupleId,
                "partnerUid" to request.fromUid,
                "partnerHandle" to cleanPartnerHandle,
                "partnerLoveId" to cleanPartnerHandle,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (selfClean.isNotBlank()) userPayload["boyfriendName"] = selfClean
            if (!partnerClean.isNullOrBlank()) userPayload["girlfriendName"] = partnerClean
            userRef.set(userPayload, SetOptions.merge()).await()

            Result.success(newCoupleId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Roll back orphan member/room if accept failed midway
            createdMemberRef?.let { runCatching { it.delete().await() } }
            createdCoupleRef?.let { runCatching { it.delete().await() } }
            handleFirestoreError(e, currentOp, path)
            Result.failure(FirestoreOperationException(currentOp, path, e))
        }
    }

    /**
     * Single source-of-truth verification for the active couple link.
     * Checks `users/{uid}.coupleId` (preferredCoupleId) and `couples/{id}.memberUids`,
     * never forcing or protecting any hardcoded prior room ID,
     * and preserves the active link during transient network/cache errors.
     */
    suspend fun verifyActiveCoupleLink(
        uid: String,
        preferredCoupleId: String,
        displayName: String = "Tú"
    ): String {
        val cleanPreferred = preferredCoupleId.trim()
        if (cleanPreferred.isBlank()) return ""
        return try {
            val accessible = verifyRoomAccessAndSyncMember(cleanPreferred, uid, displayName)
            if (accessible) cleanPreferred else ""
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (isTransientFirestoreError(e)) {
                Log.w(TAG, "verifyActiveCoupleLink transient error for couples/$cleanPreferred: ${e.message}")
                cleanPreferred
            } else {
                Log.w(TAG, "verifyActiveCoupleLink non-transient error for couples/$cleanPreferred: ${e.message}")
                ""
            }
        }
    }

    suspend fun cancelOutgoingRequest(requestId: String): Result<Unit> {
        val path = "friendshipRequests/$requestId"
        return try {
            requireUserId()
            db.collection("friendshipRequests").document(requestId).update(
                mapOf(
                    "status" to "cancelled",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun completeAcceptedFriendshipRequest(request: FriendshipRequestDoc): Result<String> {
        var path = "friendshipRequests/${request.id}"
        var currentOp = OperationType.UPDATE
        return try {
            val uid = requireUserId()
            if (request.fromUid != uid || request.coupleId.isBlank()) {
                return Result.success("")
            }
            val sharedCoupleId = request.coupleId
            val members = listOf(request.toUid, uid)

            // 1. Ensure sender's member doc exists in the new shared room (mirroring real saved avatar)
            val selfUserSnap = runCatching { db.collection("users").document(uid).get().await() }.getOrNull()
            val selfAvatarB64 = selfUserSnap?.getString("avatarBase64")?.trim()?.takeIf { it.isNotBlank() && it.length <= MAX_AVATAR_BASE64_CHARS }
            val selfPhotoUrl = selfUserSnap?.getString("photoUrl")?.trim()?.take(500)?.takeIf { it.isNotBlank() }
                ?: auth.currentUser?.photoUrl?.toString()?.trim()?.take(500)?.takeIf { it.isNotBlank() }
            val coupleRef = db.collection("couples").document(sharedCoupleId)
            val coupleSnap = coupleRef.get().await()
            if (!coupleSnap.exists()) {
                runCatching { db.collection("friendshipRequests").document(request.id).delete().await() }
                return Result.success("")
            }
            val roomMembers = (coupleSnap.get("memberUids") as? List<*>)?.mapNotNull { it as? String }.orEmpty()
            if (uid !in roomMembers) {
                return Result.success("")
            }
            val memberRef = coupleRef.collection("members").document(uid)
            path = memberRef.path
            currentOp = OperationType.WRITE
            val memberSnap = memberRef.get().await()
            if (!memberSnap.exists()) {
                val memberPayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "memberUids" to members,
                    "displayName" to request.fromName.trim().take(60).ifBlank { "Tú" },
                    "moodEmoji" to "💞",
                    "moodLabel" to "¡Recién vinculados!",
                    "locationShared" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (selfAvatarB64 != null) memberPayload["avatarBase64"] = selfAvatarB64
                if (selfPhotoUrl != null) memberPayload["photoUrl"] = selfPhotoUrl
                memberRef.set(memberPayload).await()
            } else if ((memberSnap.getString("avatarBase64").isNullOrBlank() && selfAvatarB64 != null) ||
                (memberSnap.getString("photoUrl").isNullOrBlank() && selfPhotoUrl != null)
            ) {
                val patch = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (memberSnap.getString("avatarBase64").isNullOrBlank() && selfAvatarB64 != null) {
                    patch["avatarBase64"] = selfAvatarB64
                }
                if (memberSnap.getString("photoUrl").isNullOrBlank() && selfPhotoUrl != null) {
                    patch["photoUrl"] = selfPhotoUrl
                }
                memberRef.set(patch, SetOptions.merge()).await()
            }

            // 2. Point sender's private user profile to sharedCoupleId with merge and non-inverted roles
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            currentOp = OperationType.WRITE
            val selfClean = request.fromName.trim().take(60)
            val partnerClean = request.toName.trim().take(60).takeIf { it.isNotBlank() && it != selfClean }
            val cleanPartnerHandle = if (request.toHandle.startsWith("uid:", ignoreCase = true)) {
                request.toHandle.trim().take(40)
            } else {
                UsernameHelper.sanitizeFallback(request.toHandle)
                    .ifBlank { HandleHelper.normalizeHandleKey(request.toHandle) }
                    .ifBlank { request.toHandle.trim().take(40) }
            }
            val userPayload = mutableMapOf<String, Any>(
                "userId" to uid,
                "coupleId" to sharedCoupleId,
                "partnerUid" to request.toUid,
                "partnerHandle" to cleanPartnerHandle,
                "partnerLoveId" to cleanPartnerHandle,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (selfClean.isNotBlank()) userPayload["boyfriendName"] = selfClean
            if (!partnerClean.isNullOrBlank()) userPayload["girlfriendName"] = partnerClean
            userRef.set(userPayload, SetOptions.merge()).await()

            // 3. Mark request as linked so it won't re-trigger
            val reqRef = db.collection("friendshipRequests").document(request.id)
            path = reqRef.path
            reqRef.update(
                mapOf(
                    "status" to "linked",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(sharedCoupleId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, currentOp, path)
            Result.failure(FirestoreOperationException(currentOp, path, e))
        }
    }

    /**
     * Safely unlinks the current user from their paired partner while complying strictly with firestore.rules.
     * Clears coupleId/partnerUid/partnerHandle/partnerLoveId on users/{uid}, deletes own members/{uid} doc,
     * and deletes any friendshipRequests linked to this coupleId where the current user is a participant.
     */
    suspend fun unlinkPartner(
        coupleId: String,
        myLoveId: String = "",
        clearAllRequests: Boolean = false,
        partnerUid: String = ""
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return@withContext Result.failure(IllegalStateException("Inicia sesión para desvincular."))
        val userRef = db.collection("users").document(uid)
        val cleanCoupleId = coupleId.trim()
        val cleanLoveId = myLoveId.trim()
        val cleanPartnerUid = partnerUid.trim()
        return@withContext try {
            // 1. Delete matching (or all, during full reset) friendshipRequests owned/received by current user
            val fromQ = db.collection("friendshipRequests")
                .whereEqualTo("fromUid", uid)
                .get()
                .await()
            val toQ = db.collection("friendshipRequests")
                .whereEqualTo("toUid", uid)
                .get()
                .await()
            val allDocs = (fromQ.documents + toQ.documents).distinctBy { it.id }
            val toDelete = if (clearAllRequests) {
                allDocs
            } else {
                allDocs.filter { doc ->
                    val docCouple = doc.getString("coupleId").orEmpty()
                    val docFrom = doc.getString("fromUid").orEmpty()
                    val docTo = doc.getString("toUid").orEmpty()
                    val status = doc.getString("status").orEmpty().lowercase()
                    (cleanCoupleId.isNotBlank() && docCouple == cleanCoupleId) ||
                        (cleanPartnerUid.isNotBlank() && (docFrom == cleanPartnerUid || docTo == cleanPartnerUid)) ||
                        status in listOf("accepted", "linked")
                }
            }
            for (reqDoc in toDelete) {
                try {
                    reqDoc.reference.delete().await()
                } catch (e: FirebaseFirestoreException) {
                    if (e.code != FirebaseFirestoreException.Code.NOT_FOUND) throw e
                }
            }

            // 2. Remove own member presence document in the shared room (leaves couples/* base structure intact)
            if (cleanCoupleId.isNotBlank()) {
                try {
                    db.collection("couples")
                        .document(cleanCoupleId)
                        .collection("members")
                        .document(uid)
                        .delete()
                        .await()
                } catch (e: FirebaseFirestoreException) {
                    if (e.code != FirebaseFirestoreException.Code.NOT_FOUND) throw e
                }
            }

            // 3. On full reset, delete own legacy loveCodes/{code} mapping if owned by current user
            if (clearAllRequests && cleanLoveId.isNotBlank() && Regex("^[a-zA-Z0-9_\\-]+$").matches(cleanLoveId)) {
                runCatching {
                    val codeRef = db.collection("loveCodes").document(cleanLoveId)
                    val codeSnap = codeRef.get().await()
                    if (codeSnap.exists() && codeSnap.getString("ownerUid") == uid) {
                        codeRef.delete().await()
                    }
                }
            }

            // 4. Clear partner link fields on users/{uid} (strictly owner-only update)
            userRef.update(
                mapOf(
                    "coupleId" to FieldValue.delete(),
                    "partnerUid" to FieldValue.delete(),
                    "partnerHandle" to FieldValue.delete(),
                    "partnerLoveId" to FieldValue.delete(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, userRef.path, e))
        }
    }

    suspend fun syncMyFcmToken(token: String): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: return@withContext Result.success(Unit)
        val cleanToken = token.trim().take(512)
        if (cleanToken.isBlank()) return@withContext Result.success(Unit)
        val path = "users/$uid"
        val userRef = db.collection("users").document(uid)
        return@withContext try {
            val snap = userRef.get().await()
            if (!snap.exists()) {
                return@withContext Result.success(Unit)
            }
            if (snap.getString("fcmToken") == cleanToken) {
                return@withContext Result.success(Unit)
            }
            userRef.update(
                mapOf(
                    "fcmToken" to cleanToken,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(TAG, "FCM token sync skipped safely ($path): ${e.message}")
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfileDoc?> = flow {
        if (!isSessionActiveFor(uid)) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) {
                        emit(null)
                    } else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.GET, path)
                        throw FirestoreOperationException(OperationType.GET, path, root)
                    }
                }
        )
    }

    fun observeUserPreferences(uid: String): Flow<UserPreferencesDoc?> = flow {
        if (!isSessionActiveFor(uid)) {
            emit(null)
            return@flow
        }
        val path = "users/$uid/preferences/app"
        emitAll(
            db.collection("users").document(uid)
                .collection("preferences").document("app")
                .snapshots()
                .map { it.toObject(UserPreferencesDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) {
                        emit(null)
                    } else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.GET, path)
                        emit(null)
                    }
                }
        )
    }

    suspend fun saveUserPreferences(
        uid: String,
        themePreset: String,
        colorAccent: String,
        fontPreset: String,
        appLanguage: String,
        quietMode: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanUid = uid.trim()
        val activeUid = auth.currentUser?.uid
        if (cleanUid.isBlank() || activeUid != cleanUid) {
            return@withContext Result.failure(IllegalStateException("Sin sesión activa para guardar preferencias"))
        }
        val path = "users/$cleanUid/preferences/app"
        val docRef = db.collection("users").document(cleanUid)
            .collection("preferences").document("app")
        return@withContext try {
            val snap = docRef.get().await()
            val safeTheme = themePreset.trim().take(48)
            val safeAccent = colorAccent.trim().take(48)
            val safeFont = fontPreset.trim().take(48)
            val safeLang = appLanguage.trim().take(16)
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "themePreset" to safeTheme,
                        "colorAccent" to safeAccent,
                        "fontPreset" to safeFont,
                        "appLanguage" to safeLang,
                        "quietMode" to quietMode,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to cleanUid,
                        "themePreset" to safeTheme,
                        "colorAccent" to safeAccent,
                        "fontPreset" to safeFont,
                        "appLanguage" to safeLang,
                        "quietMode" to quietMode,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(FirestoreOperationException(OperationType.WRITE, path, e))
        }
    }

    fun observeCoupleRoom(coupleId: String, uid: String): Flow<CoupleRoomDoc?> = flow {
        if (coupleId.isBlank() || !isSessionActiveFor(uid)) {
            emit(null)
            return@flow
        }
        val path = "couples/$coupleId"
        emitAll(
            db.collection("couples").document(coupleId)
                .snapshots()
                .map { it.toObject(CoupleRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) {
                        emit(null)
                    } else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.GET, path)
                        throw FirestoreOperationException(OperationType.GET, path, root)
                    }
                }
        )
    }

    fun observeCoupleMembers(coupleId: String, uid: String): Flow<List<CoupleMemberStatusDoc>> = flow {
        if (coupleId.isBlank() || !isSessionActiveFor(uid)) {
            emit(emptyList())
            return@flow
        }
        val path = "couples/$coupleId/members"
        emitAll(
            db.collection("couples").document(coupleId).collection("members")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap -> snap.toObjects(CoupleMemberStatusDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) {
                        emit(emptyList())
                    } else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.LIST, path)
                        throw FirestoreOperationException(OperationType.LIST, path, root)
                    }
                }
        )
    }

    fun observeChatMessages(coupleId: String, uid: String): Flow<List<CoupleChatMessageDoc>> = flow {
        if (coupleId.isBlank() || !isSessionActiveFor(uid)) {
            emit(emptyList())
            return@flow
        }
        val path = "couples/$coupleId/messages"
        emitAll(
            db.collection("couples").document(coupleId).collection("messages")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CoupleChatMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) {
                        emit(emptyList())
                    } else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.LIST, path)
                        throw FirestoreOperationException(OperationType.LIST, path, root)
                    }
                }
        )
    }

    fun observeMemories(coupleId: String, uid: String): Flow<List<CoupleMemoryDoc>> = flow {
        if (coupleId.isBlank() || !isSessionActiveFor(uid)) {
            emit(emptyList())
            return@flow
        }
        val path = "couples/$coupleId/memories"
        emitAll(
            db.collection("couples").document(coupleId).collection("memories")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CoupleMemoryDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) {
                        emit(emptyList())
                    } else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.LIST, path)
                        throw FirestoreOperationException(OperationType.LIST, path, root)
                    }
                }
        )
    }

    fun observeRecipes(coupleId: String, uid: String): Flow<List<CoupleRecipeDoc>> = flow {
        if (coupleId.isBlank() || !isSessionActiveFor(uid)) {
            emit(emptyList())
            return@flow
        }
        val path = "couples/$coupleId/recipes"
        emitAll(
            db.collection("couples").document(coupleId).collection("recipes")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CoupleRecipeDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) emit(emptyList())
                    else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.LIST, path)
                        throw FirestoreOperationException(OperationType.LIST, path, root)
                    }
                }
        )
    }

    fun observeWishlist(coupleId: String, uid: String): Flow<List<CoupleWishlistItemDoc>> = flow {
        if (coupleId.isBlank() || !isSessionActiveFor(uid)) {
            emit(emptyList())
            return@flow
        }
        val path = "couples/$coupleId/wishlist"
        emitAll(
            db.collection("couples").document(coupleId).collection("wishlist")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CoupleWishlistItemDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) emit(emptyList())
                    else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.LIST, path)
                        throw FirestoreOperationException(OperationType.LIST, path, root)
                    }
                }
        )
    }

    fun observeBlindQuestionAnswers(coupleId: String, uid: String): Flow<List<BlindQuestionAnswerDoc>> = flow {
        if (coupleId.isBlank() || !isSessionActiveFor(uid)) {
            emit(emptyList())
            return@flow
        }
        val path = "couples/$coupleId/blindQuestions"
        emitAll(
            db.collection("couples").document(coupleId).collection("blindQuestions")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(BlindQuestionAnswerDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) emit(emptyList())
                    else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.LIST, path)
                        throw FirestoreOperationException(OperationType.LIST, path, root)
                    }
                }
        )
    }

    suspend fun syncMemberListOnSelfStatus(coupleId: String, memberUids: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val docRef = db.collection("couples").document(coupleId).collection("members").document(uid)
        return try {
            docRef.update(
                mapOf(
                    "memberUids" to memberUids.distinct().take(2),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, docRef.path, e))
        }
    }

    suspend fun updateRelationshipMode(coupleId: String, mode: String): Result<Unit> {
        val path = "couples/$coupleId"
        return try {
            requireUserId()
            val safeMode = if (mode == "nearby") "nearby" else "distance"
            db.collection("couples").document(coupleId).update(
                mapOf(
                    "relationshipMode" to safeMode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun updateMyBattery(coupleId: String, batteryPercent: Int, charging: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val path = "couples/$coupleId/members/$uid"
        return try {
            db.collection("couples").document(coupleId)
                .collection("members").document(uid)
                .update(
                    mapOf(
                        "batteryPercent" to batteryPercent.coerceIn(0, 100),
                        "charging" to charging,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun updateProfile(
        myName: String,
        partnerName: String,
        partnerNickname: String,
        anniversaryMillis: Long,
        reunionMillis: Long,
        coupleId: String
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cleanMyName = myName.trim().take(60).ifBlank { "Tú" }
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.update(
                mapOf(
                    "boyfriendName" to cleanMyName,
                    "girlfriendName" to partnerName.trim().take(60).ifBlank { "Mi Amor" },
                    "girlfriendNickname" to partnerNickname.trim().take(60).ifBlank { "Mi Vida" },
                    "anniversaryMillis" to anniversaryMillis,
                    "reunionMillis" to reunionMillis,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (coupleId.isNotBlank()) {
                val coupleRef = db.collection("couples").document(coupleId)
                path = coupleRef.path
                coupleRef.update(
                    mapOf(
                        "reunionMillis" to reunionMillis,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun updatePet(
        coupleId: String,
        species: String,
        petName: String,
        outfit: String,
        happiness: Long,
        energy: Long = 85L,
        hunger: Long = 80L,
        lastFedAtMillis: Long? = null,
        lastCaredAtMillis: Long? = null,
        stageBonusXp: Long? = null,
        petStatus: String? = null
    ): Result<Unit> {
        val path = "couples/$coupleId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("couples").document(coupleId)
            val snap = ref.get().await()
            val cleanSpecies = species.trim().take(32).ifBlank { "chick" }
            val cleanName = petName.trim().take(40).ifBlank { "Pío" }
            val cleanOutfit = outfit.trim().take(32).ifBlank { "crown" }
            val safeHappiness = happiness.coerceIn(0L, 100L)
            val safeEnergy = energy.coerceIn(0L, 100L)
            val safeHunger = hunger.coerceIn(0L, 100L)
            val safeStatus = petStatus?.takeIf { it in listOf("active", "hungry", "runaway", "deceased") }
            val nowMs = System.currentTimeMillis()

            if (!snap.exists()) {
                val createPayload = mutableMapOf<String, Any>(
                    "ownerUid" to uid,
                    "memberUids" to listOf(uid),
                    "relationshipMode" to "distance",
                    "petSpecies" to cleanSpecies,
                    "petName" to cleanName,
                    "petOutfit" to cleanOutfit,
                    "petHappiness" to safeHappiness,
                    "petEnergy" to safeEnergy,
                    "petHunger" to safeHunger,
                    "petLastFedAtMillis" to (lastFedAtMillis ?: nowMs),
                    "petLastCaredAtMillis" to (lastCaredAtMillis ?: nowMs),
                    "petStageBonusXp" to (stageBonusXp ?: 0L).coerceIn(0L, 100000L),
                    "petStatus" to (safeStatus ?: "active"),
                    "petCoins" to 120L,
                    "petUnlockedOutfits" to "crown,bow",
                    "coupleTastes" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(createPayload).await()
            } else {
                val updatePayload = mutableMapOf<String, Any>(
                    "petSpecies" to cleanSpecies,
                    "petName" to cleanName,
                    "petOutfit" to cleanOutfit,
                    "petHappiness" to safeHappiness,
                    "petEnergy" to safeEnergy,
                    "petHunger" to safeHunger,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (lastFedAtMillis != null) updatePayload["petLastFedAtMillis"] = lastFedAtMillis
                if (lastCaredAtMillis != null) updatePayload["petLastCaredAtMillis"] = lastCaredAtMillis
                if (stageBonusXp != null) updatePayload["petStageBonusXp"] = stageBonusXp.coerceIn(0L, 100000L)
                if (safeStatus != null) updatePayload["petStatus"] = safeStatus
                ref.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun updateCoupleTastes(coupleId: String, tastesCsv: String): Result<Unit> {
        val path = "couples/$coupleId"
        return try {
            requireUserId()
            db.collection("couples").document(coupleId).update(
                mapOf(
                    "coupleTastes" to tastesCsv.trim().take(1200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun updateMyMoodAndLocation(
        coupleId: String,
        memberUids: List<String>,
        displayName: String,
        moodEmoji: String,
        moodLabel: String,
        moodNote: String?,
        latitude: Double?,
        longitude: Double?,
        cityLabel: String?,
        locationShared: Boolean,
        locationUpdatedAtMillis: Long? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val path = "couples/$coupleId/members/$uid"
        return try {
            val payload = mutableMapOf<String, Any?>(
                "memberUids" to memberUids.ifEmpty { listOf(uid) }.take(2),
                "displayName" to displayName.trim().take(60).ifBlank { "Tú" },
                "moodEmoji" to moodEmoji.take(16),
                "moodLabel" to moodLabel.take(40),
                "moodNote" to moodNote?.trim()?.take(160)?.ifBlank { null },
                "latitude" to latitude?.coerceIn(-90.0, 90.0),
                "longitude" to longitude?.coerceIn(-180.0, 180.0),
                "cityLabel" to cityLabel?.trim()?.take(80)?.ifBlank { null },
                "locationShared" to locationShared,
                "locationUpdatedAtMillis" to locationUpdatedAtMillis?.coerceAtLeast(0L),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            db.collection("couples").document(coupleId)
                .collection("members").document(uid)
                .update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun updateMyPresence(
        coupleId: String,
        onlineNow: Boolean? = null,
        lastActiveAtMillis: Long? = null,
        typingUntilMillis: Long? = null,
        lastReadChatMillis: Long? = null,
        readReceiptsEnabled: Boolean? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val path = "couples/$coupleId/members/$uid"
        return try {
            val payload = mutableMapOf<String, Any?>()
            if (onlineNow != null) payload["onlineNow"] = onlineNow
            if (lastActiveAtMillis != null) payload["lastActiveAtMillis"] = lastActiveAtMillis.coerceAtLeast(0L)
            if (typingUntilMillis != null) payload["typingUntilMillis"] = typingUntilMillis.coerceAtLeast(0L)
            if (lastReadChatMillis != null) payload["lastReadChatMillis"] = lastReadChatMillis.coerceAtLeast(0L)
            if (readReceiptsEnabled != null) payload["readReceiptsEnabled"] = readReceiptsEnabled
            if (payload.isEmpty()) return Result.success(Unit)
            payload["updatedAt"] = FieldValue.serverTimestamp()

            @Suppress("UNCHECKED_CAST")
            db.collection("couples").document(coupleId)
                .collection("members").document(uid)
                .update(payload as Map<String, Any>).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(TAG, "updateMyPresence skipped: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun sendVirtualHug(coupleId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val path = "couples/$coupleId/members/$uid"
        return try {
            db.collection("couples").document(coupleId)
                .collection("members").document(uid)
                .update(
                    mapOf(
                        "lastHugAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun sendChatMessage(
        coupleId: String,
        memberUids: List<String>,
        senderName: String,
        messageText: String,
        stickerEmoji: String? = null,
        msgType: String = "text",
        audioBase64: String? = null,
        audioDurationSec: Long? = null,
        imageBase64: String? = null,
        mediaUrl: String? = null,
        replyToId: String? = null,
        replyToSenderName: String? = null,
        replyToPreview: String? = null,
        messageId: String? = null
    ): Result<Unit> {
        val msgId = messageId?.trim()?.takeIf { it.isNotBlank() }?.take(64)
            ?: UUID.randomUUID().toString().replace("-", "").take(24)
        val path = "couples/$coupleId/messages/$msgId"
        return try {
            val uid = requireUserId()
            val cleanText = messageText.trim().take(4000)
            require(
                cleanText.isNotBlank() ||
                    !stickerEmoji.isNullOrBlank() ||
                    !audioBase64.isNullOrBlank() ||
                    !imageBase64.isNullOrBlank()
            ) {
                "El mensaje no puede estar vacío."
            }
            val payload = mutableMapOf<String, Any?>(
                "coupleId" to coupleId,
                "senderUid" to uid,
                "senderName" to senderName.trim().take(60).ifBlank { "Tú" },
                "memberUids" to memberUids.ifEmpty { listOf(uid) }.take(2),
                "messageText" to cleanText.ifBlank { "🎨 Dibujo NoteIt" },
                "stickerEmoji" to stickerEmoji?.take(32),
                "msgType" to msgType,
                "audioBase64" to audioBase64?.take(350000),
                "audioDurationSec" to audioDurationSec?.coerceIn(0L, 120L),
                "imageBase64" to imageBase64?.take(280000),
                "mediaUrl" to mediaUrl?.trim()?.take(500)?.ifBlank { null },
                "replyToId" to replyToId?.trim()?.take(128)?.ifBlank { null },
                "replyToSenderName" to replyToSenderName?.trim()?.take(60)?.ifBlank { null },
                "replyToPreview" to replyToPreview?.trim()?.take(160)?.ifBlank { null },
                "heartReaction" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            db.collection("couples").document(coupleId)
                .collection("messages").document(msgId)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(FirestoreOperationException(OperationType.CREATE, path, e))
        }
    }

    suspend fun updateMyAvatar(
        coupleId: String?,
        avatarBase64: String?,
        photoUrl: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val cleanB64 = avatarBase64?.trim()?.ifBlank { null }
        if (cleanB64 != null && cleanB64.length > MAX_AVATAR_BASE64_CHARS) {
            return Result.failure(IllegalArgumentException("La imagen es demasiado grande (${cleanB64.length} chars > $MAX_AVATAR_BASE64_CHARS). Elige otra o redúcela."))
        }
        val cleanUrl = photoUrl?.trim()?.take(500)?.ifBlank { null }
        val cleanCoupleId = coupleId?.trim()?.takeIf { it.isNotBlank() }
        val path = if (cleanCoupleId != null) "couples/$cleanCoupleId/members/$uid" else "users/$uid"
        return try {
            val userPayload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "avatarBase64" to cleanB64,
                "photoUrl" to cleanUrl,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            // Always update users/{uid} so Ajustes, Tu UID directo, and future links share one source
            db.collection("users").document(uid)
                .set(userPayload, SetOptions.merge()).await()
            if (cleanCoupleId != null) {
                val memberPayload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "avatarBase64" to cleanB64,
                    "photoUrl" to cleanUrl,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection("couples").document(cleanCoupleId)
                    .collection("members").document(uid)
                    .set(memberPayload, SetOptions.merge()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(FirestoreOperationException(OperationType.WRITE, path, e))
        }
    }

    suspend fun toggleMessageHeart(coupleId: String, messageId: String, currentHeart: Boolean): Result<Unit> {
        val nextHeart = !currentHeart
        return reactToChatMessage(coupleId, messageId, if (nextHeart) "❤️" else null)
    }

    suspend fun reactToChatMessage(
        coupleId: String,
        messageId: String,
        reactionEmoji: String?
    ): Result<Unit> {
        val path = "couples/$coupleId/messages/$messageId"
        return try {
            requireUserId()
            val cleanEmoji = reactionEmoji?.trim()?.take(16)?.ifBlank { null }
            val payload = mutableMapOf<String, Any?>(
                "heartReaction" to (cleanEmoji != null),
                "reactionEmoji" to cleanEmoji,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("couples").document(coupleId)
                .collection("messages").document(messageId)
                .update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun editChatMessage(
        coupleId: String,
        memberUids: List<String>,
        messageId: String,
        newText: String,
        editedAtMillis: Long,
        knownExists: Boolean? = null
    ): Result<Unit> {
        val editDocId = "cedit_${messageId.trim().take(110)}"
        val path = "couples/$coupleId/memories/$editDocId"
        return try {
            val uid = requireUserId()
            val cleanText = newText.trim().take(4000)
            require(cleanText.isNotBlank()) { "El mensaje no puede estar vacío." }
            val ref = db.collection("couples").document(coupleId)
                .collection("memories").document(editDocId)
            val cleanMembers = memberUids.ifEmpty { listOf(uid) }.let { list ->
                if (uid in list) list else listOf(uid) + list
            }.distinct().take(2)
            val updatePayload = mapOf(
                "title" to messageId.trim().take(160),
                "body" to cleanText,
                "category" to "chat_edit",
                "eventTimestamp" to editedAtMillis.coerceAtLeast(0L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val createPayload = mapOf(
                "coupleId" to coupleId,
                "authorUid" to uid,
                "memberUids" to cleanMembers,
                "memoryType" to "tastes",
                "title" to messageId.trim().take(160),
                "body" to cleanText,
                "category" to "chat_edit",
                "eventTimestamp" to editedAtMillis.coerceAtLeast(0L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            upsertMemoryNoGet(ref, knownExists == true, createPayload, updatePayload)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun voteChatPoll(
        coupleId: String,
        memberUids: List<String>,
        pollId: String,
        optionIndex: Int,
        knownExists: Boolean? = null
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val safePoll = pollId.replace(Regex("[^a-zA-Z0-9_-]"), "").take(48)
        val safeUid = uid.replace(Regex("[^a-zA-Z0-9_-]"), "").take(48)
        val docId = "pollvote_${safePoll}_$safeUid"
        val path = "couples/$coupleId/memories/$docId"
        return try {
            val ref = db.collection("couples").document(coupleId)
                .collection("memories").document(docId)
            val cleanMembers = memberUids.ifEmpty { listOf(uid) }.let { list ->
                if (uid in list) list else listOf(uid) + list
            }.distinct().take(2)
            val updatePayload = mapOf(
                "title" to "Voto encuesta",
                "body" to optionIndex.coerceIn(0, 9).toString(),
                "category" to "chat_poll_vote",
                "emoji" to pollId.trim().take(16),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val createPayload = mapOf(
                "coupleId" to coupleId,
                "authorUid" to uid,
                "memberUids" to cleanMembers,
                "memoryType" to "quiz",
                "title" to "Voto encuesta",
                "body" to optionIndex.coerceIn(0, 9).toString(),
                "category" to "chat_poll_vote",
                "emoji" to pollId.trim().take(16),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            upsertMemoryNoGet(ref, knownExists == true, createPayload, updatePayload)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun saveChatBgConfig(
        coupleId: String,
        memberUids: List<String>,
        preset: String,
        imageBase64: String?,
        updatedAtMillis: Long,
        authorName: String,
        knownExists: Boolean? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid.orEmpty()
        val safeUid = uid.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(80).ifBlank { "user" }
        val docId = "chatbg_$safeUid"
        val path = "couples/$coupleId/memories/$docId"
        return try {
            val userId = requireUserId()
            val cleanPreset = when (preset.trim().lowercase()) {
                "night", "sunset", "mesh", "custom" -> preset.trim().lowercase()
                else -> "default"
            }
            val cleanB64 = if (cleanPreset == "custom") {
                imageBase64?.replace(Regex("\\s+"), "")?.takeIf { it.isNotBlank() && it.length <= 240_000 }
            } else {
                null
            }
            val safeAuthor = authorName.trim().take(60)
            val escapedAuthor = safeAuthor
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", " ")
                .replace("\r", " ")
            val bodyJson = """{"preset":"$cleanPreset","updatedAtMs":${updatedAtMillis.coerceAtLeast(0L)},"authorName":"$escapedAuthor"}""".take(4000)
            val cleanMembers = memberUids.ifEmpty { listOf(userId) }.let { list ->
                if (userId in list) list else listOf(userId) + list
            }.distinct().take(2)
            val ref = db.collection("couples").document(coupleId)
                .collection("memories").document(docId)
            val updatePayload = mutableMapOf<String, Any>(
                "title" to cleanPreset,
                "body" to bodyJson,
                "category" to "chat_bg_config",
                "emoji" to "🖼️",
                "eventTimestamp" to updatedAtMillis.coerceAtLeast(0L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val createPayload = mutableMapOf<String, Any>(
                "coupleId" to coupleId,
                "authorUid" to userId,
                "memberUids" to cleanMembers,
                "memoryType" to "tastes",
                "title" to cleanPreset,
                "body" to bodyJson,
                "category" to "chat_bg_config",
                "emoji" to "🖼️",
                "eventTimestamp" to updatedAtMillis.coerceAtLeast(0L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanB64 != null) {
                createPayload["imageBase64"] = cleanB64
                updatePayload["imageBase64"] = cleanB64
            } else if (knownExists == true) {
                updatePayload["imageBase64"] = FieldValue.delete()
            }
            upsertMemoryNoGet(ref, knownExists == true, createPayload, updatePayload)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    private suspend fun upsertMemoryNoGet(
        ref: com.google.firebase.firestore.DocumentReference,
        preferUpdate: Boolean,
        createPayload: Map<String, Any>,
        updatePayload: Map<String, Any>
    ) {
        if (preferUpdate) {
            try {
                ref.update(updatePayload).await()
                return
            } catch (e: CancellationException) {
                throw e
            } catch (e: FirebaseFirestoreException) {
                if (e.code != FirebaseFirestoreException.Code.NOT_FOUND &&
                    e.code != FirebaseFirestoreException.Code.PERMISSION_DENIED
                ) throw e
            }
            ref.set(createPayload).await()
        } else {
            try {
                ref.set(createPayload).await()
                return
            } catch (e: CancellationException) {
                throw e
            } catch (e: FirebaseFirestoreException) {
                if (e.code != FirebaseFirestoreException.Code.PERMISSION_DENIED &&
                    e.code != FirebaseFirestoreException.Code.ALREADY_EXISTS
                ) throw e
            }
            ref.update(updatePayload).await()
        }
    }

    suspend fun deleteChatMessage(
        coupleId: String,
        messageId: String
    ): Result<Unit> {
        val path = "couples/$coupleId/messages/$messageId"
        return try {
            requireUserId()
            db.collection("couples").document(coupleId)
                .collection("messages").document(messageId)
                .delete().await()
            runCatching {
                val editDocId = "cedit_${messageId.trim().take(110)}"
                db.collection("couples").document(coupleId)
                    .collection("memories").document(editDocId)
                    .delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(FirestoreOperationException(OperationType.DELETE, path, e))
        }
    }

    suspend fun awardPetCoins(coupleId: String, delta: Long): Result<Unit> {
        if (delta <= 0L) return Result.success(Unit)
        val path = "couples/$coupleId"
        return try {
            requireUserId()
            val ref = db.collection("couples").document(coupleId)
            val snap = ref.get().await()
            if (snap.exists()) {
                val current = snap.getLong("petCoins") ?: 120L
                val next = (current + delta).coerceIn(0L, 1_000_000L)
                ref.update(
                    mapOf(
                        "petCoins" to next,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun purchaseOrEquipOutfit(
        coupleId: String,
        outfitKey: String,
        priceCoins: Long
    ): Result<Boolean> {
        val path = "couples/$coupleId"
        return try {
            requireUserId()
            val ref = db.collection("couples").document(coupleId)
            val snap = ref.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalStateException("La sala aún no existe."))
            }
            val currentCoins = snap.getLong("petCoins") ?: 120L
            val unlocked = PetLifecycleHelper.parseUnlockedOutfits(snap.getString("petUnlockedOutfits")).toMutableSet()
            val alreadyOwned = outfitKey in unlocked || priceCoins <= 0L
            val nextCoins = if (alreadyOwned) {
                currentCoins
            } else {
                if (currentCoins < priceCoins) {
                    return Result.failure(IllegalStateException("Necesitas $priceCoins monedas 🪙 (tienes $currentCoins)."))
                }
                (currentCoins - priceCoins).coerceAtLeast(0L)
            }
            unlocked.add(outfitKey)
            val unlockedCsv = unlocked.joinToString(",").take(1200)
            ref.update(
                mapOf(
                    "petOutfit" to outfitKey.take(32),
                    "petCoins" to nextCoins,
                    "petUnlockedOutfits" to unlockedCsv,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(!alreadyOwned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun unlockOrSwitchPet(
        coupleId: String,
        memberUids: List<String>,
        speciesKey: String,
        petName: String,
        outfitKey: String,
        opId: String
    ): Result<PetTxResult> {
        val path = "couples/$coupleId"
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("couples").document(coupleId)
            val pet91Ref = roomRef.collection("memories").document(Pet91Engine.DOC_ID)

            val roomSnap = roomRef.get().await()
            if (!roomSnap.exists()) {
                return Result.failure(IllegalStateException("La sala aún no existe."))
            }
            val pet91Snap = runCatching { pet91Ref.get().await() }.getOrNull()
            val currentCoins = (roomSnap.getLong("petCoins") ?: PetEconomyHelper.DEFAULT_STARTING_COINS.toLong())
                .toInt().coerceAtLeast(0)
            val currentSpecies = roomSnap.getString("petSpecies").orEmpty().ifBlank { "chick" }
            val currentUnlockedOutfits = PetLifecycleHelper.parseUnlockedOutfits(roomSnap.getString("petUnlockedOutfits"))
            val safeOutfit = outfitKey.trim().lowercase()
                .takeIf { it in currentUnlockedOutfits && PetOutfit.entries.any { o -> o.key == it } }
                ?: roomSnap.getString("petOutfit")?.takeIf { it.isNotBlank() }
                ?: "crown"

            val existingBody = pet91Snap?.takeIf { it.exists() }?.getString("body")
            val currentPet91 = Pet91Engine.fromJson(existingBody, null)
            val snapshot = PetEconomySnapshot(
                coins = currentCoins,
                unlockedPets = PetEconomyHelper.effectiveUnlockedPets(currentPet91.unlockedPets, currentSpecies),
                activePetId = currentSpecies,
                processedOpIds = currentPet91.processedOpIds
            )
            val tx = PetEconomyHelper.applyUnlockOrSwitch(snapshot, speciesKey, opId)
            when (tx) {
                is PetTxResult.InvalidSpecies,
                is PetTxResult.InsufficientCoins -> return Result.success(tx)
                is PetTxResult.Success -> {
                    if (tx.alreadyProcessed) {
                        return Result.success(tx)
                    }
                    val sp = PetSpecies.entries.firstOrNull { it.key == tx.snapshot.activePetId } ?: PetSpecies.CHICK
                    val cleanName = petName.trim().take(40).ifBlank { sp.displayName }
                    val nowMs = System.currentTimeMillis()
                    val roomUpdates = mutableMapOf<String, Any>(
                        "petSpecies" to sp.key,
                        "petName" to cleanName,
                        "petOutfit" to safeOutfit,
                        "petLastCaredAtMillis" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (tx.newlyUnlocked && tx.chargedCoins > 0) {
                        roomUpdates["petCoins"] = tx.snapshot.coins.toLong().coerceIn(0L, 1_000_000L)
                    }
                    roomRef.update(roomUpdates).await()

                    val nextPet91 = currentPet91.copy(
                        unlockedPets = tx.snapshot.unlockedPets,
                        activePetId = sp.key,
                        processedOpIds = tx.snapshot.processedOpIds,
                        updatedAtMs = nowMs
                    )
                    val cleanMembers = memberUids.ifEmpty { listOf(uid) }.let { list ->
                        if (uid in list) list else listOf(uid) + list
                    }.distinct().take(2)
                    val createPayload = mapOf(
                        "coupleId" to coupleId,
                        "authorUid" to uid,
                        "memberUids" to cleanMembers,
                        "memoryType" to "quiz",
                        "title" to "Estado Mascota 9.1",
                        "body" to nextPet91.toJson().take(3900),
                        "category" to TurnGameSync.categoryFor(Pet91Engine.GAME_KEY),
                        "emoji" to "🐾",
                        "eventTimestamp" to nowMs,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    val updatePayload = mapOf(
                        "title" to "Estado Mascota 9.1",
                        "body" to nextPet91.toJson().take(3900),
                        "category" to TurnGameSync.categoryFor(Pet91Engine.GAME_KEY),
                        "emoji" to "🐾",
                        "eventTimestamp" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    try {
                        upsertMemoryNoGet(
                            pet91Ref,
                            preferUpdate = pet91Snap?.exists() == true,
                            createPayload = createPayload,
                            updatePayload = updatePayload
                        )
                    } catch (e: Exception) {
                        // Roll back room fields if persisting unlockedPets/opId fails
                        runCatching {
                            val rollback = mutableMapOf<String, Any>(
                                "petSpecies" to currentSpecies,
                                "petCoins" to currentCoins.toLong(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                            roomRef.update(rollback).await()
                        }
                        throw e
                    }
                    Result.success(tx)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun saveMemory(
        coupleId: String,
        memberUids: List<String>,
        memoryType: String,
        title: String,
        body: String,
        category: String? = null,
        emoji: String? = "💌",
        eventTimestamp: Long? = null,
        imageBase64: String? = null,
        mediaUrl: String? = null,
        audioBase64: String? = null,
        audioDurationSec: Long? = null,
        openedByUid: String? = null,
        openedAtMillis: Long? = null
    ): Result<Unit> {
        val memoryId = UUID.randomUUID().toString().replace("-", "").take(24)
        val path = "couples/$coupleId/memories/$memoryId"
        return try {
            val uid = requireUserId()
            val payload = mutableMapOf<String, Any?>(
                "coupleId" to coupleId,
                "authorUid" to uid,
                "memberUids" to memberUids.ifEmpty { listOf(uid) }.take(2),
                "memoryType" to memoryType,
                "title" to title.trim().take(160).ifBlank { "Recuerdo de Amor" },
                "body" to body.trim().take(4000),
                "category" to category?.trim()?.take(60),
                "emoji" to emoji?.take(16),
                "imageBase64" to imageBase64?.take(280000),
                "mediaUrl" to mediaUrl?.trim()?.take(500)?.ifBlank { null },
                "audioBase64" to audioBase64?.take(350000),
                "audioDurationSec" to audioDurationSec?.coerceIn(0L, 15L),
                "openedByUid" to openedByUid?.take(128),
                "openedAtMillis" to openedAtMillis,
                "eventTimestamp" to eventTimestamp,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            db.collection("couples").document(coupleId)
                .collection("memories").document(memoryId)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(FirestoreOperationException(OperationType.CREATE, path, e))
        }
    }

    suspend fun saveWeekly3DGameScore(
        coupleId: String,
        memberUids: List<String>,
        weekKey: String,
        authorName: String,
        newTotalScore: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return@withContext Result.failure(IllegalStateException("Sin sesión"))
        if (coupleId.isBlank()) return@withContext Result.success(Unit)
        val docId = WeeklyGameLogic.memoryDocId(weekKey, uid)
        val path = "couples/$coupleId/memories/$docId"
        return@withContext try {
            val docRef = db.collection("couples").document(coupleId)
                .collection("memories").document(docId)
            val cleanMembers = memberUids.ifEmpty { listOf(uid) }.let { list ->
                if (uid in list) list else listOf(uid) + list
            }.distinct().take(2)
            val safeScore = newTotalScore.coerceAtLeast(0)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val existingScore = existing.getString("title")?.trim()?.toIntOrNull() ?: 0
                val bestScore = maxOf(existingScore, safeScore)
                docRef.update(
                    mapOf(
                        "title" to bestScore.toString(),
                        "body" to authorName.trim().take(60).ifBlank { "Tú" },
                        "eventTimestamp" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "coupleId" to coupleId,
                    "authorUid" to uid,
                    "memberUids" to cleanMembers,
                    "memoryType" to "quiz",
                    "title" to safeScore.toString(),
                    "body" to authorName.trim().take(60).ifBlank { "Tú" },
                    "category" to WeeklyGameLogic.categoryForWeek(weekKey),
                    "emoji" to "💎",
                    "eventTimestamp" to System.currentTimeMillis(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(FirestoreOperationException(OperationType.WRITE, path, e))
        }
    }

    suspend fun saveTurnGameState(
        coupleId: String,
        memberUids: List<String>,
        gameKey: String,
        title: String,
        jsonBody: String,
        emoji: String,
        knownExists: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return@withContext Result.failure(IllegalStateException("Sin sesión"))
        if (coupleId.isBlank()) return@withContext Result.success(Unit)
        val docId = TurnGameSync.docIdFor(gameKey)
        val path = "couples/$coupleId/memories/$docId"
        return@withContext try {
            val ref = db.collection("couples").document(coupleId)
                .collection("memories").document(docId)
            val cleanMembers = memberUids.ifEmpty { listOf(uid) }.let { list ->
                if (uid in list) list else listOf(uid) + list
            }.distinct().take(2)
            val now = System.currentTimeMillis()
            val safeTitle = title.trim().take(160).ifBlank { "Juego" }
            val safeBody = jsonBody.take(3900)
            val createPayload = mapOf(
                "coupleId" to coupleId,
                "authorUid" to uid,
                "memberUids" to cleanMembers,
                "memoryType" to "quiz",
                "title" to safeTitle,
                "body" to safeBody,
                "category" to TurnGameSync.categoryFor(gameKey),
                "emoji" to emoji.take(12),
                "eventTimestamp" to now,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val updatePayload = mapOf(
                "title" to safeTitle,
                "body" to safeBody,
                "category" to TurnGameSync.categoryFor(gameKey),
                "emoji" to emoji.take(12),
                "eventTimestamp" to now,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            upsertMemoryNoGet(ref, knownExists, createPayload, updatePayload)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(FirestoreOperationException(OperationType.WRITE, path, e))
        }
    }

    suspend fun markCapsuleOpened(coupleId: String, memoryId: String): Result<Unit> {
        val path = "couples/$coupleId/memories/$memoryId"
        return try {
            val uid = requireUserId()
            db.collection("couples").document(coupleId)
                .collection("memories").document(memoryId)
                .update(
                    mapOf(
                        "openedByUid" to uid,
                        "openedAtMillis" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun saveChristmasTreeConfig(
        coupleId: String,
        memberUids: List<String>,
        config: ChristmasTreeConfig
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val docId = ChristmasLogic.TREE_CONFIG_DOC_ID
        val path = "couples/$coupleId/memories/$docId"
        return@withContext try {
            val uid = requireUserId()
            val cleanMembers = memberUids.ifEmpty { listOf(uid) }.let { list ->
                if (uid in list) list else listOf(uid) + list
            }.distinct().take(2)
            val docRef = db.collection("couples").document(coupleId)
                .collection("memories").document(docId)
            val existing = runCatching { docRef.get().await() }.getOrNull()
            val nowMs = System.currentTimeMillis()
            val encoded = config.copy(updatedAtMillis = nowMs).encode()
            if (existing?.exists() == true) {
                docRef.update(
                    mapOf(
                        "title" to "Árbol de Navidad",
                        "body" to encoded,
                        "category" to ChristmasLogic.TREE_CONFIG_CATEGORY,
                        "emoji" to "🎄",
                        "eventTimestamp" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "coupleId" to coupleId,
                    "authorUid" to uid,
                    "memberUids" to cleanMembers,
                    "memoryType" to ChristmasLogic.TREE_CONFIG_MEMORY_TYPE,
                    "title" to "Árbol de Navidad",
                    "body" to encoded,
                    "category" to ChristmasLogic.TREE_CONFIG_CATEGORY,
                    "emoji" to "🎄",
                    "eventTimestamp" to nowMs,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(FirestoreOperationException(OperationType.WRITE, path, e))
        }
    }

    suspend fun saveUserThemeConfig(
        coupleId: String,
        memberUids: List<String>,
        themePresetKey: String,
        colorAccentKey: String,
        quietModeEnabled: Boolean,
        fontPresetKey: String,
        updatedAtMillis: Long = System.currentTimeMillis()
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = auth.currentUser?.uid ?: return@withContext Result.failure(IllegalStateException("Sin sesión"))
        val safeUid = uid.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(80).ifBlank { "user" }
        val docId = "theme_cfg_$safeUid"
        val path = "couples/$coupleId/memories/$docId"
        return@withContext try {
            val cleanMembers = memberUids.ifEmpty { listOf(uid) }.let { list ->
                if (uid in list) list else listOf(uid) + list
            }.distinct().take(2)
            val bodyJson = org.json.JSONObject()
                .put("themePreset", themePresetKey)
                .put("colorAccentPreset", colorAccentKey)
                .put("quietModeEnabled", quietModeEnabled)
                .put("fontPreset", fontPresetKey)
                .put("updatedAtMs", updatedAtMillis)
                .toString()
            val docRef = db.collection("couples").document(coupleId)
                .collection("memories").document(docId)
            val existing = runCatching { docRef.get().await() }.getOrNull()
            if (existing?.exists() == true) {
                docRef.update(
                    mapOf(
                        "title" to "Tema visual",
                        "body" to bodyJson,
                        "category" to "user_theme_config",
                        "emoji" to "🎨",
                        "eventTimestamp" to updatedAtMillis,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "coupleId" to coupleId,
                    "authorUid" to uid,
                    "memberUids" to cleanMembers,
                    "memoryType" to "tastes",
                    "title" to "Tema visual",
                    "body" to bodyJson,
                    "category" to "user_theme_config",
                    "emoji" to "🎨",
                    "eventTimestamp" to updatedAtMillis,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(FirestoreOperationException(OperationType.WRITE, path, e))
        }
    }

    suspend fun saveChristmasGift(
        coupleId: String,
        memberUids: List<String>,
        titleHint: String,
        letterBody: String,
        wrapColor: GiftWrapColor,
        ribbonColor: GiftRibbonColor,
        unlockAtMillis: Long
    ): Result<String> = withContext(Dispatchers.IO) {
        val memoryId = "xmas_${UUID.randomUUID().toString().replace("-", "").take(18)}"
        val path = "couples/$coupleId/memories/$memoryId"
        return@withContext try {
            val uid = requireUserId()
            val cleanMembers = memberUids.ifEmpty { listOf(uid) }.let { list ->
                if (uid in list) list else listOf(uid) + list
            }.distinct().take(2)
            val payload = mapOf(
                "coupleId" to coupleId,
                "authorUid" to uid,
                "memberUids" to cleanMembers,
                "memoryType" to ChristmasLogic.GIFT_MEMORY_TYPE,
                "title" to titleHint.trim().take(160).ifBlank { "Regalo especial" },
                "body" to letterBody.trim().take(4000),
                "category" to ChristmasLogic.packGiftCategory(wrapColor, ribbonColor),
                "emoji" to "🎁",
                "eventTimestamp" to unlockAtMillis,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("couples").document(coupleId)
                .collection("memories").document(memoryId)
                .set(payload).await()
            Result.success(memoryId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(FirestoreOperationException(OperationType.CREATE, path, e))
        }
    }

    suspend fun submitBlindQuestionAnswer(
        coupleId: String,
        memberUids: List<String>,
        authorName: String,
        dayKey: String,
        questionId: String,
        questionText: String,
        answerText: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val cleanDay = dayKey.trim().take(20)
        val cleanQId = questionId.trim().take(40)
        val docId = "${cleanDay}_${cleanQId}_$uid"
        val path = "couples/$coupleId/blindQuestions/$docId"
        return try {
            val cleanAnswer = answerText.trim().take(1000)
            require(cleanAnswer.isNotBlank()) { "Escribe tu respuesta antes de guardarla." }
            val ref = db.collection("couples").document(coupleId)
                .collection("blindQuestions").document(docId)
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "answerText" to cleanAnswer,
                        "authorName" to authorName.trim().take(60).ifBlank { "Tú" },
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "coupleId" to coupleId,
                        "authorUid" to uid,
                        "authorName" to authorName.trim().take(60).ifBlank { "Tú" },
                        "memberUids" to memberUids.ifEmpty { listOf(uid) }.take(2),
                        "dayKey" to cleanDay,
                        "questionId" to cleanQId,
                        "questionText" to questionText.trim().take(300),
                        "answerText" to cleanAnswer,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(FirestoreOperationException(OperationType.WRITE, path, e))
        }
    }

    suspend fun deleteMemory(coupleId: String, memoryId: String): Result<Unit> {
        val path = "couples/$coupleId/memories/$memoryId"
        return try {
            requireUserId()
            db.collection("couples").document(coupleId)
                .collection("memories").document(memoryId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(FirestoreOperationException(OperationType.DELETE, path, e))
        }
    }

    suspend fun saveRecipe(
        coupleId: String,
        memberUids: List<String>,
        title: String,
        ingredients: String,
        notes: String? = null,
        emoji: String = "🍝"
    ): Result<Unit> {
        val recipeId = UUID.randomUUID().toString().replace("-", "").take(24)
        val path = "couples/$coupleId/recipes/$recipeId"
        return try {
            val uid = requireUserId()
            val payload = mutableMapOf<String, Any?>(
                "coupleId" to coupleId,
                "authorUid" to uid,
                "memberUids" to memberUids.ifEmpty { listOf(uid) }.take(2),
                "title" to title.trim().take(160).ifBlank { "Receta Especial" },
                "ingredients" to ingredients.trim().take(2000).ifBlank { "Ingredientes por definir" },
                "notes" to notes?.trim()?.take(2000)?.ifBlank { null },
                "emoji" to emoji.take(16),
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            db.collection("couples").document(coupleId)
                .collection("recipes").document(recipeId)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(FirestoreOperationException(OperationType.CREATE, path, e))
        }
    }

    suspend fun toggleRecipeStatus(coupleId: String, recipeId: String, currentStatus: String): Result<Unit> {
        val path = "couples/$coupleId/recipes/$recipeId"
        return try {
            val uid = requireUserId()
            val nextStatus = if (currentStatus == "completed") "pending" else "completed"
            val updates = mutableMapOf<String, Any?>(
                "status" to nextStatus,
                "completedByUid" to if (nextStatus == "completed") uid else null,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("couples").document(coupleId)
                .collection("recipes").document(recipeId)
                .update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun deleteRecipe(coupleId: String, recipeId: String): Result<Unit> {
        val path = "couples/$coupleId/recipes/$recipeId"
        return try {
            requireUserId()
            db.collection("couples").document(coupleId)
                .collection("recipes").document(recipeId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(FirestoreOperationException(OperationType.DELETE, path, e))
        }
    }

    suspend fun saveWishlistItem(
        coupleId: String,
        memberUids: List<String>,
        title: String,
        details: String? = null,
        category: String? = "Sueños",
        emoji: String = "🌟"
    ): Result<Unit> {
        val itemId = UUID.randomUUID().toString().replace("-", "").take(24)
        val path = "couples/$coupleId/wishlist/$itemId"
        return try {
            val uid = requireUserId()
            val payload = mutableMapOf<String, Any?>(
                "coupleId" to coupleId,
                "authorUid" to uid,
                "memberUids" to memberUids.ifEmpty { listOf(uid) }.take(2),
                "title" to title.trim().take(160).ifBlank { "Meta en Pareja" },
                "details" to details?.trim()?.take(1500)?.ifBlank { null },
                "category" to category?.trim()?.take(60)?.ifBlank { null },
                "emoji" to emoji.take(16),
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            db.collection("couples").document(coupleId)
                .collection("wishlist").document(itemId)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(FirestoreOperationException(OperationType.CREATE, path, e))
        }
    }

    suspend fun toggleWishlistStatus(coupleId: String, itemId: String, currentStatus: String): Result<Unit> {
        val path = "couples/$coupleId/wishlist/$itemId"
        return try {
            val uid = requireUserId()
            val nextStatus = if (currentStatus == "completed") "pending" else "completed"
            val updates = mutableMapOf<String, Any?>(
                "status" to nextStatus,
                "completedByUid" to if (nextStatus == "completed") uid else null,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("couples").document(coupleId)
                .collection("wishlist").document(itemId)
                .update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun deleteWishlistItem(coupleId: String, itemId: String): Result<Unit> {
        val path = "couples/$coupleId/wishlist/$itemId"
        return try {
            requireUserId()
            db.collection("couples").document(coupleId)
                .collection("wishlist").document(itemId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(FirestoreOperationException(OperationType.DELETE, path, e))
        }
    }

    suspend fun publishThinkingStatus(
        coupleId: String,
        memberUids: List<String>,
        emoji: String,
        message: String,
        durationHours: Long = ThinkingStatusLogic.DEFAULT_DURATION_HOURS,
        knownExists: Boolean? = null
    ): Result<Long> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val cleanMsg = message.trim().take(160)
        if (cleanMsg.isBlank()) {
            return Result.failure(IllegalArgumentException("Escribe un mensaje corto."))
        }
        val cleanEmoji = emoji.trim().take(16).ifBlank { "💭" }
        val expiresAtMillis = ThinkingStatusLogic.computeExpiresAtMillis(durationHours)
        val docId = ThinkingStatusLogic.thinkingDocId(uid)
        val path = "couples/$coupleId/memories/$docId"
        return try {
            val ref = db.collection("couples").document(coupleId)
                .collection("memories").document(docId)
            val cleanMembers = memberUids.ifEmpty { listOf(uid) }.let { list ->
                if (uid in list) list else listOf(uid) + list
            }.distinct().take(2)
            val updatePayload = mapOf(
                "title" to cleanMsg,
                "body" to "${durationHours.coerceIn(1L, 12L)}h",
                "category" to ThinkingStatusLogic.CATEGORY_THINKING_NOW,
                "emoji" to cleanEmoji,
                "eventTimestamp" to expiresAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val createPayload = mapOf(
                "coupleId" to coupleId,
                "authorUid" to uid,
                "memberUids" to cleanMembers,
                "memoryType" to ThinkingStatusLogic.MEMORY_TYPE_EPHEMERAL,
                "title" to cleanMsg,
                "body" to "${durationHours.coerceIn(1L, 12L)}h",
                "category" to ThinkingStatusLogic.CATEGORY_THINKING_NOW,
                "emoji" to cleanEmoji,
                "eventTimestamp" to expiresAtMillis,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            upsertMemoryNoGet(ref, knownExists == true, createPayload, updatePayload)
            Result.success(expiresAtMillis)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(FirestoreOperationException(OperationType.WRITE, path, e))
        }
    }

    suspend fun clearThinkingStatus(
        coupleId: String,
        knownExists: Boolean? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val docId = ThinkingStatusLogic.thinkingDocId(uid)
        val path = "couples/$coupleId/memories/$docId"
        if (knownExists == false) return Result.success(Unit)
        return try {
            val ref = db.collection("couples").document(coupleId)
                .collection("memories").document(docId)
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.NOT_FOUND ||
                (knownExists == null && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED)
            ) {
                Result.success(Unit)
            } else {
                handleFirestoreError(e, OperationType.DELETE, path)
                Result.failure(FirestoreOperationException(OperationType.DELETE, path, e))
            }
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(FirestoreOperationException(OperationType.DELETE, path, e))
        }
    }

    suspend fun saveBlindQuestionReaction(
        coupleId: String,
        memberUids: List<String>,
        dayKey: String,
        questionId: String,
        questionPreview: String,
        emoji: String,
        label: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val cleanDay = dayKey.trim().take(20)
        val cleanQId = questionId.trim().take(40)
        val cleanEmoji = emoji.trim().take(16).ifBlank { "💖" }
        val cleanLabel = label.trim().take(160).ifBlank { "Me encantó" }
        val docId = ThinkingStatusLogic.blindReactionDocId(cleanDay, cleanQId, uid)
        val category = ThinkingStatusLogic.blindReactionCategory(cleanDay, cleanQId)
        val path = "couples/$coupleId/memories/$docId"
        return try {
            val ref = db.collection("couples").document(coupleId)
                .collection("memories").document(docId)
            val cleanMembers = memberUids.ifEmpty { listOf(uid) }.let { list ->
                if (uid in list) list else listOf(uid) + list
            }.distinct().take(2)
            val now = System.currentTimeMillis()
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "title" to cleanLabel,
                        "body" to questionPreview.trim().take(400),
                        "category" to category,
                        "emoji" to cleanEmoji,
                        "eventTimestamp" to now,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "coupleId" to coupleId,
                        "authorUid" to uid,
                        "memberUids" to cleanMembers,
                        "memoryType" to ThinkingStatusLogic.MEMORY_TYPE_EPHEMERAL,
                        "title" to cleanLabel,
                        "body" to questionPreview.trim().take(400),
                        "category" to category,
                        "emoji" to cleanEmoji,
                        "eventTimestamp" to now,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(FirestoreOperationException(OperationType.WRITE, path, e))
        }
    }

    suspend fun handleWearQuickActionInBackground(
        type: String,
        emojiOrValue: String,
        label: String,
        context: Context? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Sin sesión"))
        return try {
            val userSnap = db.collection("users").document(uid).get().await()
            val displayName = userSnap.getString("boyfriendName")
                ?.trim()?.take(60)?.ifBlank { null }
                ?: auth.currentUser?.displayName?.trim()?.take(60)?.ifBlank { null }
                ?: "Tú"

            val rawCoupleId = userSnap.getString("coupleId").orEmpty().trim()
            if (type == "reset_pairing") {
                val myLoveId = userSnap.getString("myLoveId").orEmpty().trim()
                val unlinkRes = unlinkPartner(
                    coupleId = rawCoupleId,
                    myLoveId = myLoveId,
                    clearAllRequests = true
                )
                context?.applicationContext?.let { appCtx ->
                    runCatching { LovePreferences(appCtx).resetAllLocalStateForNewPairing() }
                    runCatching { java.io.File(appCtx.filesDir, "chat_bg.jpg").delete() }
                    runCatching { java.io.File(appCtx.filesDir, "chat_bg.tmp").delete() }
                    runCatching { com.example.amordiario.notifications.LoveNotificationManager(appCtx).cancelAllNotifications() }
                    runCatching { AmorWidgetProvider.clearSessionData(appCtx) }
                    runCatching { PhoneWearSyncManager.sendWatchReset(appCtx) }
                }
                return unlinkRes
            }
            val coupleId = rawCoupleId.ifBlank {
                verifyActiveCoupleLink(uid = uid, preferredCoupleId = "", displayName = displayName)
            }
            if (coupleId.isBlank()) {
                return Result.failure(IllegalStateException("Sin sala vinculada"))
            }
            val roomSnap = db.collection("couples").document(coupleId).get().await()
            if (!roomSnap.exists()) {
                return Result.failure(IllegalStateException("Sala no encontrada"))
            }
            val memberUids = (roomSnap.get("memberUids") as? List<*>)
                ?.mapNotNull { it as? String }
                ?.take(2)
                .orEmpty()
                .ifEmpty { listOf(uid) }

            when (type) {
                "sync_now" -> {
                    val ctx = context?.applicationContext ?: return Result.success(Unit)
                    pushWearSummaryFromFirestore(ctx, uid, coupleId, userSnap, roomSnap)
                    Result.success(Unit)
                }
                "thinking" -> {
                    val msg = label.ifBlank { "Pensando en ti" }
                    val res = publishThinkingStatus(
                        coupleId = coupleId,
                        memberUids = memberUids,
                        emoji = emojiOrValue.ifBlank { "💭" },
                        message = msg,
                        durationHours = ThinkingStatusLogic.DEFAULT_DURATION_HOURS
                    )
                    if (res.isSuccess && context != null) {
                        pushWearSummaryFromFirestore(context.applicationContext, uid, coupleId, userSnap, roomSnap)
                    }
                    if (res.isSuccess) Result.success(Unit) else Result.failure(res.exceptionOrNull() ?: IllegalStateException("Error"))
                }
                "mood" -> {
                    val memberRef = db.collection("couples").document(coupleId)
                        .collection("members").document(uid)
                    if (memberRef.get().await().exists()) {
                        memberRef.update(
                            mapOf(
                                "moodEmoji" to emojiOrValue.take(16),
                                "moodLabel" to label.take(40),
                                "moodNote" to "Enviado desde mi reloj ⌚",
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    Result.success(Unit)
                }
                "hug", "heartbeat", "affection" -> {
                    sendVirtualHug(coupleId)
                    val isAffection = type == "affection"
                    val isHeartbeat = type == "heartbeat"
                    sendChatMessage(
                        coupleId = coupleId,
                        memberUids = memberUids,
                        senderName = displayName,
                        messageText = when {
                            isAffection -> "⌚ 💖 ${label.ifBlank { "Toque de cariño desde el reloj" }}"
                            isHeartbeat -> "💓 ¡Latido enviado desde mi reloj: ${label.ifBlank { "Te siento cerca" }}!"
                            else -> "¡Te mandé un abrazo gigante desde mi reloj! 🫂✨"
                        },
                        stickerEmoji = when {
                            isAffection -> emojiOrValue.ifBlank { "💖" }.take(32)
                            isHeartbeat -> emojiOrValue.ifBlank { "💓" }.take(32)
                            else -> "🫂"
                        },
                        msgType = "hug"
                    )
                }
                "note", "reply" -> {
                    sendChatMessage(
                        coupleId = coupleId,
                        memberUids = memberUids,
                        senderName = displayName,
                        messageText = if (type == "reply") "⌚ $label" else "⌚ Notita desde el reloj: $label",
                        stickerEmoji = emojiOrValue.take(32),
                        msgType = "text"
                    )
                }
                else -> Result.success(Unit)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Wear background sync failed: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Reads latest user + couple member statuses from Firestore and updates the shared widget cache
     * so home-screen Glance widgets stay current even when the app is closed.
     */
    suspend fun refreshPartnerMoodAndAnniversaryCacheInBackground(
        context: Context
    ): Result<Boolean> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.success(false)
        val appCtx = context.applicationContext
        return try {
            val userSnap = db.collection("users").document(uid).get().await()
            val coupleId = userSnap.getString("coupleId").orEmpty().trim()
            val myName = userSnap.getString("boyfriendName")
                ?.trim()?.take(60)?.ifBlank { null }
                ?: auth.currentUser?.displayName?.trim()?.take(60)?.ifBlank { null }
                ?: "Tú"
            val fallbackPartnerName = userSnap.getString("girlfriendNickname").orEmpty()
                .ifBlank { userSnap.getString("girlfriendName").orEmpty() }
                .ifBlank { "Mi Amor" }
            val annivMillis = userSnap.getLong("anniversaryMillis") ?: 0L
            val prefs = appCtx.getSharedPreferences(AmorWidgetProvider.PREFS_NAME, Context.MODE_PRIVATE)

            if (coupleId.isBlank()) {
                prefs.edit()
                    .putBoolean(AmorWidgetProvider.KEY_IS_LOGGED_IN, true)
                    .putBoolean(AmorWidgetProvider.KEY_HAS_COUPLE, false)
                    .putString(AmorWidgetProvider.KEY_SELF_NAME, myName)
                    .putLong(AmorWidgetProvider.KEY_ANNIVERSARY_MILLIS, annivMillis)
                    .commit()
                return Result.success(true)
            }

            val roomSnap = db.collection("couples").document(coupleId).get().await()
            if (!roomSnap.exists()) {
                return Result.success(false)
            }
            val reunionMillis = roomSnap.getLong("reunionMillis") ?: userSnap.getLong("reunionMillis") ?: 0L
            val members = db.collection("couples").document(coupleId)
                .collection("members")
                .whereArrayContains("memberUids", uid)
                .get().await()
                .toObjects(CoupleMemberStatusDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)

            val selfStatus = members.firstOrNull { it.userId == uid }
            val partnerStatus = members.firstOrNull { it.userId != uid }
            val partnerName = partnerStatus?.displayName?.trim()?.take(40)?.ifBlank { null }
                ?: fallbackPartnerName
            val editor = prefs.edit()
                .putBoolean(AmorWidgetProvider.KEY_IS_LOGGED_IN, true)
                .putBoolean(AmorWidgetProvider.KEY_HAS_COUPLE, true)
                .putString(AmorWidgetProvider.KEY_SELF_NAME, myName)
                .putString(AmorWidgetProvider.KEY_PARTNER_NAME, partnerName)
                .putLong(AmorWidgetProvider.KEY_ANNIVERSARY_MILLIS, annivMillis)
                .putLong(AmorWidgetProvider.KEY_REUNION_MILLIS, reunionMillis)

            if (selfStatus != null) {
                editor
                    .putString(AmorWidgetProvider.KEY_SELF_MOOD_EMOJI, selfStatus.moodEmoji.ifBlank { "🥰" })
                    .putString(AmorWidgetProvider.KEY_SELF_MOOD_LABEL, selfStatus.moodLabel.ifBlank { "Feliz" })
                    .putString(AmorWidgetProvider.KEY_SELF_MOOD_NOTE, selfStatus.moodNote.orEmpty())
                    .putLong(AmorWidgetProvider.KEY_SELF_MOOD_AT, selfStatus.updatedAt?.toDate()?.time ?: 0L)
            }
            if (partnerStatus != null) {
                val pEmoji = partnerStatus.moodEmoji.ifBlank { "💌" }
                val pLabel = partnerStatus.moodLabel.ifBlank { "Pensando en ti" }
                editor
                    .putString(AmorWidgetProvider.KEY_PARTNER_MOOD_EMOJI, pEmoji)
                    .putString(AmorWidgetProvider.KEY_PARTNER_MOOD_LABEL, pLabel)
                    .putString(AmorWidgetProvider.KEY_PARTNER_MOOD_NOTE, partnerStatus.moodNote.orEmpty())
                    .putLong(AmorWidgetProvider.KEY_PARTNER_MOOD_AT, partnerStatus.updatedAt?.toDate()?.time ?: 0L)
                    .putString(AmorWidgetProvider.KEY_MOOD, "$pEmoji $pLabel")
                if (!partnerStatus.avatarBase64.isNullOrBlank()) {
                    editor.putString(AmorWidgetProvider.KEY_PARTNER_AVATAR_B64, partnerStatus.avatarBase64)
                }
            }
            editor.commit()
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Widget mood/anniversary background refresh failed: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Sends a quick hug/affection reaction directly from a home-screen widget.
     */
    suspend fun sendWidgetQuickReactionInBackground(
        emoji: String = "🫂",
        messageText: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Sin sesión"))
        return try {
            val userSnap = db.collection("users").document(uid).get().await()
            val displayName = userSnap.getString("boyfriendName")
                ?.trim()?.take(60)?.ifBlank { null }
                ?: auth.currentUser?.displayName?.trim()?.take(60)?.ifBlank { null }
                ?: "Tú"
            val coupleId = userSnap.getString("coupleId").orEmpty().trim()
            if (coupleId.isBlank()) {
                return Result.failure(IllegalStateException("Sin sala vinculada"))
            }
            val roomSnap = db.collection("couples").document(coupleId).get().await()
            if (!roomSnap.exists()) {
                return Result.failure(IllegalStateException("Sala no encontrada"))
            }
            val memberUids = (roomSnap.get("memberUids") as? List<*>)
                ?.mapNotNull { it as? String }
                ?.take(2)
                .orEmpty()
                .ifEmpty { listOf(uid) }

            sendVirtualHug(coupleId)
            sendChatMessage(
                coupleId = coupleId,
                memberUids = memberUids,
                senderName = displayName,
                messageText = messageText.take(240),
                stickerEmoji = emoji.ifBlank { "🫂" }.take(32),
                msgType = "hug"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Widget quick reaction failed: ${e.message}")
            Result.failure(e)
        }
    }

    private suspend fun pushWearSummaryFromFirestore(
        context: Context,
        uid: String,
        coupleId: String,
        userSnap: DocumentSnapshot,
        roomSnap: DocumentSnapshot
    ) {
        val coupleRef = db.collection("couples").document(coupleId)
        val members = runCatching {
            coupleRef.collection("members")
                .whereArrayContains("memberUids", uid)
                .get().await()
                .toObjects(CoupleMemberStatusDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }.getOrDefault(emptyList())
        val selfStatus = members.firstOrNull { it.userId == uid }
        val partnerStatus = members.firstOrNull { it.userId != uid }

        val blindAnswers = runCatching {
            coupleRef.collection("blindQuestions")
                .whereArrayContains("memberUids", uid)
                .limit(30)
                .get().await()
                .toObjects(BlindQuestionAnswerDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
        }.getOrDefault(emptyList())

        val recentMessages = runCatching {
            coupleRef.collection("messages")
                .whereArrayContains("memberUids", uid)
                .limit(25)
                .get().await()
                .toObjects(CoupleChatMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                .takeLast(20)
        }.getOrDefault(emptyList())

        val memories = runCatching {
            coupleRef.collection("memories")
                .whereArrayContains("memberUids", uid)
                .limit(30)
                .get().await()
                .toObjects(CoupleMemoryDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.updatedAt?.toDate()?.time ?: it.createdAt?.toDate()?.time ?: 0L }
        }.getOrDefault(emptyList())

        val sleepLogs = runCatching {
            coupleRef.collection("sleepLogs")
                .whereArrayContains("memberUids", uid)
                .limit(14)
                .get().await()
                .toObjects(SleepRecordDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.loggedAtMillis }
        }.getOrDefault(emptyList())

        val myName = userSnap.getString("boyfriendName").orEmpty().ifBlank { "Tú" }
        val partnerName = userSnap.getString("girlfriendNickname").orEmpty()
            .ifBlank { userSnap.getString("girlfriendName").orEmpty() }
            .ifBlank { "Mi Amor" }
        val annivMillis = userSnap.getLong("anniversaryMillis") ?: System.currentTimeMillis()
        val reunionMillis = roomSnap.getLong("reunionMillis") ?: userSnap.getLong("reunionMillis") ?: 0L
        val daysTogether = CalendarDateHelper.daysTogether(annivMillis)
        val daysToReunion = CalendarDateHelper.daysUntilReunion(reunionMillis.takeIf { it > 0L })

        val dayKey = CoupleContentRepository.currentDayKey()
        val dailyQ = CoupleContentRepository.getDailyBlindQuestion(dayKey)
        val todayAnswers = blindAnswers.filter { it.dayKey == dayKey && it.questionId == dailyQ.id }
        val todayWildcardCount = blindAnswers.count {
            it.dayKey == dayKey && ThinkingStatusLogic.isWildcardQuestionId(it.questionId)
        }

        val nowMs = System.currentTimeMillis()
        val partnerThinking = ThinkingStatusLogic.resolveActiveThinkingStatus(
            memories = memories,
            excludeAuthorUid = uid,
            nowMillis = nowMs
        )
        val myThinking = ThinkingStatusLogic.resolveActiveThinkingStatus(
            memories = memories,
            targetAuthorUid = uid,
            nowMillis = nowMs
        )

        val selfLat = selfStatus?.latitude
        val selfLon = selfStatus?.longitude
        val partnerLat = partnerStatus?.latitude
        val partnerLon = partnerStatus?.longitude
        val distKm = if (selfLat != null && selfLon != null && partnerLat != null && partnerLon != null) {
            haversineKm(selfLat, selfLon, partnerLat, partnerLon)
        } else -1.0

        val sharedStreak = SharedStreakLogic.computeSharedStreak(
            myUid = uid,
            partnerUid = partnerStatus?.userId.orEmpty(),
            blindAnswers = blindAnswers,
            messages = recentMessages,
            memories = memories,
            sleeps = sleepLogs
        )

        val compactMsgs = recentMessages.takeLast(4).joinToString("\n") { msg ->
            val who = if (msg.senderUid == uid) "Tú" else msg.senderName.ifBlank { "Amor" }.substringBefore(" ")
            val body = msg.messageText.ifBlank { msg.stickerEmoji.orEmpty() }.replace("\n", " ").trim().take(52)
            "$who: $body"
        }

        val payload = WearSummaryPayload(
            coupleTitle = "$myName & $partnerName",
            daysTogether = daysTogether,
            daysToReunion = daysToReunion,
            partnerMood = partnerStatus?.let { "${it.moodEmoji} ${it.moodLabel}" } ?: "💌 Conectados",
            myMood = selfStatus?.let { "${it.moodEmoji} ${it.moodLabel}" } ?: "🥰 Feliz",
            quickNote = partnerStatus?.moodNote?.takeIf { it.isNotBlank() } ?: "Te pienso mucho hoy 💖",
            petSummary = "🐾 Mascota compartida",
            themeKey = userSnap.getString("themeKey").orEmpty().ifBlank { "rose_classic" },
            distanceKm = distKm,
            selfCity = selfStatus?.cityLabel.orEmpty(),
            partnerCity = partnerStatus?.cityLabel.orEmpty(),
            locationUpdatedAtMillis = maxOf(
                partnerStatus?.locationUpdatedAtMillis ?: 0L,
                selfStatus?.locationUpdatedAtMillis ?: 0L
            ),
            selfLocationUpdatedAtMillis = selfStatus?.locationUpdatedAtMillis ?: 0L,
            partnerLocationUpdatedAtMillis = partnerStatus?.locationUpdatedAtMillis ?: 0L,
            partnerStatusUpdatedAtMillis = partnerStatus?.lastActiveAtMillis
                ?: partnerStatus?.updatedAt?.toDate()?.time
                ?: 0L,
            partnerPresenceLabel = partnerStatus?.let { "Activo" } ?: "Conectados",
            dailyQuestionText = "✨ ${dailyQ.question}",
            myQuestionAnswered = todayAnswers.any { it.authorUid == uid },
            partnerQuestionAnswered = todayAnswers.any { it.authorUid != uid },
            recentMessagesCompact = compactMsgs,
            appVersion = BuildConfig.VERSION_NAME,
            bondMode = userSnap.getString("bondMode").orEmpty().ifBlank { "couple" },
            sharedStreak = sharedStreak.sharedDaysStreak,
            thinkingText = partnerThinking?.let { "${it.emoji} ${it.message}" }.orEmpty(),
            thinkingExpiresAtMillis = partnerThinking?.expiresAtMillis ?: 0L,
            myThinkingText = myThinking?.let { "${it.emoji} ${it.message}" }.orEmpty(),
            myThinkingExpiresAtMillis = myThinking?.expiresAtMillis ?: 0L,
            wildcardAnsweredCount = todayWildcardCount,
            coupleId = coupleId
        )
        PhoneWearSyncManager.pushSummaryToWatch(context, payload)
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }

    fun observeCoupleCalls(coupleId: String, uid: String): Flow<List<CoupleCallDoc>> = flow {
        if (coupleId.isBlank() || !isSessionActiveFor(uid)) {
            emit(emptyList())
            return@flow
        }
        val path = "couples/$coupleId/calls"
        emitAll(
            db.collection("couples").document(coupleId).collection("calls")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CoupleCallDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMillis }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) {
                        emit(emptyList())
                    } else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.LIST, path)
                        emit(emptyList())
                    }
                }
        )
    }

    fun observeCallDocument(coupleId: String, callId: String, uid: String): Flow<CoupleCallDoc?> = flow {
        if (coupleId.isBlank() || callId.isBlank() || !isSessionActiveFor(uid)) {
            emit(null)
            return@flow
        }
        val path = "couples/$coupleId/calls/$callId"
        emitAll(
            db.collection("couples").document(coupleId).collection("calls").document(callId)
                .snapshots()
                .map { it.toObject(CoupleCallDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) {
                        emit(null)
                    } else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.GET, path)
                        emit(null)
                    }
                }
        )
    }

    fun observeCallIceCandidates(coupleId: String, callId: String, uid: String): Flow<List<CallIceCandidateDoc>> = flow {
        if (coupleId.isBlank() || callId.isBlank() || !isSessionActiveFor(uid)) {
            emit(emptyList())
            return@flow
        }
        val path = "couples/$coupleId/calls/$callId/iceCandidates"
        emitAll(
            db.collection("couples").document(coupleId)
                .collection("calls").document(callId)
                .collection("iceCandidates")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CallIceCandidateDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) {
                        emit(emptyList())
                    } else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.LIST, path)
                        emit(emptyList())
                    }
                }
        )
    }

    suspend fun createOutgoingCall(
        coupleId: String,
        callerName: String,
        calleeId: String,
        calleeName: String,
        memberUids: List<String>,
        callType: CallType,
        offerSdp: String? = null
    ): Result<CoupleCallDoc> = withContext(Dispatchers.IO) {
        val callId = "call_" + UUID.randomUUID().toString().replace("-", "").take(20)
        val path = "couples/$coupleId/calls/$callId"
        return@withContext try {
            val uid = requireUserId()
            require(coupleId.isNotBlank()) { "Sala no vinculada" }
            require(calleeId.isNotBlank() && calleeId != uid) { "Falta vincular a tu pareja o amigo para llamar" }

            val cleanMembers = listOf(uid, calleeId).distinct().take(2)
            val safeCallerName = callerName.trim().take(60).ifBlank { "Tú" }
            val safeCalleeName = calleeName.trim().take(60).ifBlank { "Tu Vínculo" }
            val createdAtMillis = System.currentTimeMillis()
            val cleanOffer = offerSdp?.trim()?.take(24_000)?.ifBlank { null }

            val payload = mutableMapOf<String, Any?>(
                "coupleId" to coupleId,
                "callerId" to uid,
                "callerName" to safeCallerName,
                "calleeId" to calleeId,
                "calleeName" to safeCalleeName,
                "memberUids" to cleanMembers,
                "callType" to callType.key,
                "status" to CallStatus.RINGING.key,
                "offerSdp" to cleanOffer,
                "createdAtMillis" to createdAtMillis,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            db.collection("couples").document(coupleId)
                .collection("calls").document(callId)
                .set(payload).await()

            Result.success(
                CoupleCallDoc(
                    id = callId,
                    coupleId = coupleId,
                    callerId = uid,
                    callerName = safeCallerName,
                    calleeId = calleeId,
                    calleeName = safeCalleeName,
                    memberUids = cleanMembers,
                    callType = callType.key,
                    status = CallStatus.RINGING.key,
                    offerSdp = cleanOffer,
                    createdAtMillis = createdAtMillis
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(FirestoreOperationException(OperationType.CREATE, path, e))
        }
    }

    suspend fun updateCallOfferSdp(coupleId: String, callId: String, offerSdp: String): Result<Unit> = withContext(Dispatchers.IO) {
        val path = "couples/$coupleId/calls/$callId"
        return@withContext try {
            requireUserId()
            val cleanOffer = offerSdp.trim().take(24_000)
            require(cleanOffer.isNotBlank()) { "Offer SDP vacío" }
            db.collection("couples").document(coupleId)
                .collection("calls").document(callId)
                .update(
                    mapOf(
                        "offerSdp" to cleanOffer,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun acceptIncomingCall(coupleId: String, callId: String, answerSdp: String? = null): Result<Unit> = withContext(Dispatchers.IO) {
        val path = "couples/$coupleId/calls/$callId"
        return@withContext try {
            requireUserId()
            val updates = mutableMapOf<String, Any?>(
                "status" to CallStatus.CONNECTING.key,
                "answerSdp" to answerSdp?.trim()?.take(24_000)?.ifBlank { null },
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            db.collection("couples").document(coupleId)
                .collection("calls").document(callId)
                .update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun updateCallAnswerAndConnecting(coupleId: String, callId: String, answerSdp: String): Result<Unit> = withContext(Dispatchers.IO) {
        val path = "couples/$coupleId/calls/$callId"
        return@withContext try {
            requireUserId()
            val cleanAnswer = answerSdp.trim().take(24_000)
            require(cleanAnswer.isNotBlank()) { "Answer SDP vacío" }
            db.collection("couples").document(coupleId)
                .collection("calls").document(callId)
                .update(
                    mapOf(
                        "status" to CallStatus.CONNECTING.key,
                        "answerSdp" to cleanAnswer,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun markCallConnected(coupleId: String, callId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val path = "couples/$coupleId/calls/$callId"
        return@withContext try {
            requireUserId()
            val callRef = db.collection("couples").document(coupleId)
                .collection("calls").document(callId)
            val snap = callRef.get().await()
            val currentStatus = CallStatus.fromKey(snap.getString("status"))
            if (!snap.exists() || currentStatus.isTerminal) {
                return@withContext Result.success(Unit)
            }
            if (currentStatus == CallStatus.CONNECTED) {
                return@withContext Result.success(Unit)
            }
            callRef.update(
                mapOf(
                    "status" to CallStatus.CONNECTED.key,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(FirestoreOperationException(OperationType.UPDATE, path, e))
        }
    }

    suspend fun terminateCall(
        coupleId: String,
        callId: String,
        targetStatus: CallStatus,
        endedReason: String? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (coupleId.isBlank() || callId.isBlank()) return@withContext Result.success(Unit)
        val path = "couples/$coupleId/calls/$callId"
        return@withContext try {
            val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: return@withContext Result.success(Unit)
            val safeStatus = if (targetStatus.isTerminal) targetStatus else CallStatus.ENDED
            val callRef = db.collection("couples").document(coupleId)
                .collection("calls").document(callId)
            val snap = callRef.get().await()
            if (!snap.exists()) return@withContext Result.success(Unit)
            val existingStatus = CallStatus.fromKey(snap.getString("status"))
            if (existingStatus.isTerminal) return@withContext Result.success(Unit)

            val updates = mutableMapOf<String, Any?>(
                "status" to safeStatus.key,
                "endedByUid" to uid,
                "endedReason" to endedReason?.trim()?.take(80)?.ifBlank { null },
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            callRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(TAG, "Call termination already settled or skipped ($path): ${e.message}")
            Result.success(Unit)
        }
    }

    suspend fun sendCallIceCandidate(
        coupleId: String,
        callId: String,
        memberUids: List<String>,
        sdpMid: String,
        sdpMLineIndex: Int,
        sdpCandidate: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val candidateId = "ice_" + UUID.randomUUID().toString().replace("-", "").take(20)
        val path = "couples/$coupleId/calls/$callId/iceCandidates/$candidateId"
        return@withContext try {
            val uid = requireUserId()
            val cleanSdp = sdpCandidate.trim().take(2000)
            require(cleanSdp.isNotBlank()) { "ICE candidate vacío" }
            val payload = mapOf(
                "coupleId" to coupleId,
                "callId" to callId,
                "senderUid" to uid,
                "memberUids" to memberUids.ifEmpty { listOf(uid) }.distinct().take(2),
                "sdpMid" to sdpMid.take(64),
                "sdpMLineIndex" to sdpMLineIndex.coerceIn(0, 32),
                "sdpCandidate" to cleanSdp,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("couples").document(coupleId)
                .collection("calls").document(callId)
                .collection("iceCandidates").document(candidateId)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(TAG, "ICE candidate send skipped ($path): ${e.message}")
            Result.failure(FirestoreOperationException(OperationType.CREATE, path, e))
        }
    }

    suspend fun cleanupCallIceCandidates(coupleId: String, callId: String) = withContext(Dispatchers.IO) {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: return@withContext
        if (coupleId.isBlank() || callId.isBlank()) return@withContext
        runCatching {
            val snap = db.collection("couples").document(coupleId)
                .collection("calls").document(callId)
                .collection("iceCandidates")
                .whereArrayContains("memberUids", uid)
                .get()
                .await()
            if (!snap.isEmpty) {
                val batch = db.batch()
                snap.documents.forEach { doc -> batch.delete(doc.reference) }
                batch.commit().await()
            }
        }
    }

    // =========================================================================
    // Sleep Tracker (/couples/{coupleId}/sleepLogs)
    // =========================================================================

    fun observeSleepLogs(coupleId: String, uid: String): Flow<List<SleepRecordDoc>> = flow {
        if (coupleId.isBlank() || !isSessionActiveFor(uid)) {
            emit(emptyList())
            return@flow
        }
        val path = "couples/$coupleId/sleepLogs"
        emitAll(
            db.collection("couples").document(coupleId).collection("sleepLogs")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SleepRecordDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.loggedAtMillis }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) {
                        emit(emptyList())
                    } else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.LIST, path)
                        emit(emptyList())
                    }
                }
        )
    }

    suspend fun saveSleepRecord(
        coupleId: String,
        memberUids: List<String>,
        authorName: String,
        dayKey: String,
        bedTimeMinutes: Int,
        wakeTimeMinutes: Int,
        note: String?,
        skipIfManualExists: Boolean = false
    ): Result<SleepRecordDoc> = withContext(Dispatchers.IO) {
        val cleanDayKey = dayKey.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32).ifBlank {
            CoupleContentRepository.currentDayKey()
        }
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return@withContext Result.failure(IllegalStateException("Debes iniciar sesión con Google primero."))
        val logId = "${cleanDayKey}_${uid.take(60)}"
        val path = "couples/$coupleId/sleepLogs/$logId"
        return@withContext try {
            require(coupleId.isNotBlank()) { "Sala no vinculada" }
            val safeBed = bedTimeMinutes.coerceIn(0, 1439)
            val safeWake = wakeTimeMinutes.coerceIn(0, 1439)
            val durationMinutes = SleepHelper.computeDurationMinutes(safeBed, safeWake)
            val quality = SleepHelper.evaluateQuality(durationMinutes)
            val cleanName = authorName.trim().take(60).ifBlank { "Tú" }
            val cleanMembers = memberUids.ifEmpty { listOf(uid) }.let { list ->
                if (uid in list) list else listOf(uid) + list
            }.distinct().take(2)
            val cleanNote = note?.trim()?.take(240)?.ifBlank { null }
            val nowMs = System.currentTimeMillis()

            val docRef = db.collection("couples").document(coupleId)
                .collection("sleepLogs").document(logId)
            val existing = docRef.get().await()

            if (existing.exists()) {
                if (skipIfManualExists) {
                    val existingNote = existing.getString("note")
                    if (existingNote?.startsWith(SleepHelper.AUTO_NOTE_PREFIX) != true) {
                        val existingDoc = runCatching {
                            existing.toObject(
                                SleepRecordDoc::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        }.getOrNull() ?: SleepRecordDoc(
                            id = logId,
                            coupleId = coupleId,
                            userId = uid,
                            authorName = cleanName,
                            memberUids = cleanMembers,
                            dayKey = cleanDayKey,
                            bedTimeMinutes = safeBed,
                            wakeTimeMinutes = safeWake,
                            durationMinutes = durationMinutes,
                            qualityKey = quality.key,
                            note = existingNote,
                            loggedAtMillis = nowMs
                        )
                        return@withContext Result.success(existingDoc)
                    }
                }
                val updates = mutableMapOf<String, Any?>(
                    "authorName" to cleanName,
                    "dayKey" to cleanDayKey,
                    "bedTimeMinutes" to safeBed,
                    "wakeTimeMinutes" to safeWake,
                    "durationMinutes" to durationMinutes,
                    "qualityKey" to quality.key,
                    "note" to cleanNote,
                    "loggedAtMillis" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "coupleId" to coupleId,
                    "userId" to uid,
                    "authorName" to cleanName,
                    "memberUids" to cleanMembers,
                    "dayKey" to cleanDayKey,
                    "bedTimeMinutes" to safeBed,
                    "wakeTimeMinutes" to safeWake,
                    "durationMinutes" to durationMinutes,
                    "qualityKey" to quality.key,
                    "note" to cleanNote,
                    "loggedAtMillis" to nowMs,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            }

            Result.success(
                SleepRecordDoc(
                    id = logId,
                    coupleId = coupleId,
                    userId = uid,
                    authorName = cleanName,
                    memberUids = cleanMembers,
                    dayKey = cleanDayKey,
                    bedTimeMinutes = safeBed,
                    wakeTimeMinutes = safeWake,
                    durationMinutes = durationMinutes,
                    qualityKey = quality.key,
                    note = cleanNote,
                    loggedAtMillis = nowMs
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(FirestoreOperationException(OperationType.WRITE, path, e))
        }
    }

    suspend fun syncPendingAutoSleep(preferences: LovePreferences): Result<SleepRecordDoc?> = withContext(Dispatchers.IO) {
        val currentUser = auth.currentUser
        val uid = currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return@withContext Result.success(null)
        val state = preferences.readAutoSleepState()
        if (!state.enabled || !state.hasPendingSync) {
            return@withContext Result.success(null)
        }
        val dayKey = state.pendingSyncDayKey
        val bedMin = state.pendingSyncBedMinutes
        val wakeMin = state.pendingSyncWakeMinutes
        val summary = "${SleepHelper.formatClockMinutes(bedMin)} → ${SleepHelper.formatClockMinutes(wakeMin)} (${SleepHelper.formatDuration(SleepHelper.computeDurationMinutes(bedMin, wakeMin))})"

        if (state.manualDayKey == dayKey) {
            preferences.markAutoSleepSynced(dayKey, state.lastDetectedSummary)
            return@withContext Result.success(null)
        }

        return@withContext try {
            val userSnap = db.collection("users").document(uid).get().await()
            val coupleId = userSnap.getString("coupleId")?.trim().orEmpty()
            if (coupleId.isBlank()) {
                return@withContext Result.success(null)
            }
            val authorName = userSnap.getString("boyfriendName")
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: currentUser.displayName?.trim()?.takeIf { it.isNotBlank() }
                ?: "Tú"
            val roomSnap = db.collection("couples").document(coupleId).get().await()
            val rawMembers = (roomSnap.get("memberUids") as? List<*>)
                ?.mapNotNull { it as? String }
                ?.filter { it.isNotBlank() }
                .orEmpty()
            val members = if (uid in rawMembers) rawMembers else (listOf(uid) + rawMembers).distinct().take(2)

            val resolvedNote = state.pendingSyncNote.trim().ifBlank { SleepHelper.AUTO_NOTE_DEFAULT }
            val saveRes = saveSleepRecord(
                coupleId = coupleId,
                memberUids = members,
                authorName = authorName,
                dayKey = dayKey,
                bedTimeMinutes = bedMin,
                wakeTimeMinutes = wakeMin,
                note = resolvedNote,
                skipIfManualExists = true
            )
            if (saveRes.isSuccess) {
                preferences.markAutoSleepSynced(dayKey, summary)
                Result.success(saveRes.getOrNull())
            } else {
                Result.failure(saveRes.exceptionOrNull() ?: IllegalStateException("Sync failed"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Deferred auto-sleep sync: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun deleteSleepRecord(coupleId: String, logId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val path = "couples/$coupleId/sleepLogs/$logId"
        return@withContext try {
            requireUserId()
            db.collection("couples").document(coupleId)
                .collection("sleepLogs").document(logId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(FirestoreOperationException(OperationType.DELETE, path, e))
        }
    }

    // =========================================================================
    // Lightweight Friends Space (/friendConnections & /notes)
    // =========================================================================

    fun observeFriendConnections(uid: String): Flow<List<FriendConnectionDoc>> = flow {
        if (!isSessionActiveFor(uid)) {
            emit(emptyList())
            return@flow
        }
        val path = "friendConnections"
        emitAll(
            db.collection("friendConnections")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FriendConnectionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.lastInteractionMillis }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) {
                        emit(emptyList())
                    } else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.LIST, path)
                        emit(emptyList())
                    }
                }
        )
    }

    suspend fun addFriendConnection(
        friendName: String,
        emoji: String,
        handleOrEmpty: String? = null
    ): Result<FriendConnectionDoc> = withContext(Dispatchers.IO) {
        val connId = "fr_" + UUID.randomUUID().toString().replace("-", "").take(20)
        val path = "friendConnections/$connId"
        return@withContext try {
            val uid = requireUserId()
            val cleanHandleRaw = handleOrEmpty?.trim().orEmpty()
            var resolvedFriendUid: String? = null
            var resolvedHandle: String? = null
            var resolvedName = friendName.trim().take(60)

            if (cleanHandleRaw.isNotBlank()) {
                val searchRes = searchUserByHandle(cleanHandleRaw)
                if (searchRes.isFailure) {
                    return@withContext Result.failure(
                        searchRes.exceptionOrNull()
                            ?: IllegalArgumentException("Escribe un @usuario válido (3 a 20 caracteres).")
                    )
                }
                val found = searchRes.getOrNull()
                if (found == null || found.ownerUid.isBlank()) {
                    return@withContext Result.failure(
                        IllegalArgumentException("No encontramos el usuario ${UsernameHelper.formatWithAt(cleanHandleRaw)}. También puedes agregarlo solo con su nombre.")
                    )
                }
                if (found.ownerUid == uid) {
                    return@withContext Result.failure(IllegalArgumentException("Ese es tu propio @usuario."))
                }
                resolvedFriendUid = found.ownerUid
                resolvedHandle = found.handle
                if (resolvedName.isBlank()) {
                    resolvedName = found.displayName.take(60)
                }
            }

            require(resolvedName.isNotBlank()) { "Escribe el nombre de tu amistad." }
            val safeEmoji = emoji.trim().take(16).ifBlank { "🤝" }
            val members = if (resolvedFriendUid != null) listOf(uid, resolvedFriendUid).distinct() else listOf(uid)
            val nowMs = System.currentTimeMillis()

            val payload = mutableMapOf<String, Any?>(
                "ownerUid" to uid,
                "memberUids" to members,
                "friendUid" to resolvedFriendUid,
                "friendHandle" to resolvedHandle,
                "friendName" to resolvedName,
                "emoji" to safeEmoji,
                "lastInteractionMillis" to nowMs,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            db.collection("friendConnections").document(connId).set(payload).await()
            Result.success(
                FriendConnectionDoc(
                    id = connId,
                    ownerUid = uid,
                    memberUids = members,
                    friendUid = resolvedFriendUid,
                    friendHandle = resolvedHandle,
                    friendName = resolvedName,
                    emoji = safeEmoji,
                    lastInteractionMillis = nowMs
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(FirestoreOperationException(OperationType.CREATE, path, e))
        }
    }

    suspend fun removeFriendConnection(connectionId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val path = "friendConnections/$connectionId"
        return@withContext try {
            requireUserId()
            db.collection("friendConnections").document(connectionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(FirestoreOperationException(OperationType.DELETE, path, e))
        }
    }

    fun observeFriendNotes(connectionId: String, uid: String): Flow<List<FriendNoteDoc>> = flow {
        if (connectionId.isBlank() || !isSessionActiveFor(uid)) {
            emit(emptyList())
            return@flow
        }
        val path = "friendConnections/$connectionId/notes"
        emitAll(
            db.collection("friendConnections").document(connectionId).collection("notes")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FriendNoteDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMillis }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (!isSessionActiveFor(uid)) {
                        emit(emptyList())
                    } else {
                        val root = fsErr ?: error
                        handleFirestoreError(root, OperationType.LIST, path)
                        emit(emptyList())
                    }
                }
        )
    }

    suspend fun sendFriendNoteOrReaction(
        connection: FriendConnectionDoc,
        senderName: String,
        noteType: String,
        emoji: String,
        text: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val noteId = "fn_" + UUID.randomUUID().toString().replace("-", "").take(20)
        val path = "friendConnections/${connection.id}/notes/$noteId"
        return@withContext try {
            val uid = requireUserId()
            val members = connection.memberUids.ifEmpty { listOf(uid) }.distinct().take(2)
            val safeType = if (noteType in listOf("note", "greeting", "reaction")) noteType else "note"
            val safeEmoji = if (safeType == "note") {
                emoji.trim().take(16)
            } else {
                emoji.trim().take(16).ifBlank { "👋" }
            }
            val safeText = text.trim().take(280).ifBlank { safeEmoji }
            val cleanSender = senderName.trim().take(60).ifBlank { "Tú" }
            val nowMs = System.currentTimeMillis()

            val notePayload = mapOf(
                "connectionId" to connection.id,
                "senderUid" to uid,
                "senderName" to cleanSender,
                "memberUids" to members,
                "noteType" to safeType,
                "emoji" to safeEmoji,
                "text" to safeText,
                "createdAtMillis" to nowMs,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val connRef = db.collection("friendConnections").document(connection.id)
            connRef.collection("notes").document(noteId).set(notePayload).await()
            connRef.update(
                mapOf(
                    "lastNoteText" to safeText.take(240),
                    "lastReactionEmoji" to safeEmoji,
                    "lastInteractionMillis" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(FirestoreOperationException(OperationType.CREATE, path, e))
        }
    }
}
