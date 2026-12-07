package com.example.amordiario.data

import android.content.Context
import android.util.Log
import com.example.amordiario.R
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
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
import java.util.UUID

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

                // Ensure user has a unique @Handle registered in userHandles/{handleKey}
                val (handleDisplay, handleKey) = ensureUserHandleRegistered(
                    uid = uid,
                    preferredHandle = existing?.handle,
                    displayName = existing?.boyfriendName?.takeIf { it.isNotBlank() && it != "Tú" } ?: displayName
                )

                var activeProfile = existing
                val needsNameSync = activeProfile != null &&
                    (activeProfile.boyfriendName.isBlank() || activeProfile.boyfriendName == "Tú") &&
                    displayName != "Tú"
                if (activeProfile != null && (activeProfile.handle != handleDisplay || activeProfile.handleKey != handleKey || needsNameSync)) {
                    val resolvedBoyfriendName = if (needsNameSync) displayName else activeProfile.boyfriendName
                    val handleUpdates = mapOf(
                        "handle" to handleDisplay,
                        "handleKey" to handleKey,
                        "boyfriendName" to resolvedBoyfriendName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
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
                        handle = handleDisplay,
                        handleKey = handleKey,
                        boyfriendName = resolvedBoyfriendName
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
                                handle = refreshedSnap.handle.ifBlank { handleDisplay },
                                handleKey = refreshedSnap.handleKey.ifBlank { handleKey }
                            )
                        )
                    }
                }

                if (activeProfile != null && activeProfile.coupleId.isNotBlank()) {
                    val roomAccessible = verifyRoomAccessAndSyncMember(
                        coupleId = activeProfile.coupleId,
                        uid = uid,
                        displayName = activeProfile.boyfriendName.ifBlank { displayName }
                    )
                    if (roomAccessible) {
                        return@withContext Result.success(
                            activeProfile.copy(
                                handle = activeProfile.handle.ifBlank { handleDisplay },
                                handleKey = activeProfile.handleKey.ifBlank { handleKey }
                            )
                        )
                    }
                    Log.w(TAG, "coupleId=${activeProfile.coupleId} inaccessible for uid=$uid; repairing with fresh personal room.")
                }

                val (validRoomId, newPath, newOp) = provisionFreePersonalRoom(
                    uid = uid,
                    preferredCode = activeProfile?.myLoveId?.takeIf { it.isNotBlank() } ?: generateInternalRoomId(uid),
                    displayName = activeProfile?.boyfriendName?.ifBlank { displayName } ?: displayName
                )
                path = newPath
                currentOp = newOp

                path = userRef.path
                currentOp = OperationType.UPDATE
                try {
                    userRef.update(
                        mapOf(
                            "myLoveId" to validRoomId,
                            "handle" to handleDisplay,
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
                        userRef.set(buildFreshUserPayload(uid, validRoomId, handleDisplay, handleKey, displayName, nowMs)).await()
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
                        handle = it.handle.ifBlank { handleDisplay },
                        handleKey = it.handleKey.ifBlank { handleKey }
                    )
                } ?: UserProfileDoc(
                    id = uid,
                    userId = uid,
                    myLoveId = validRoomId,
                    handle = handleDisplay,
                    handleKey = handleKey,
                    coupleId = validRoomId,
                    boyfriendName = activeProfile?.boyfriendName?.ifBlank { displayName } ?: displayName
                )
                return@withContext Result.success(refreshed)
            }

            // Brand-new user registration: claim unique @Handle, provision personal room, then save users/{uid}
            val (handleDisplay, handleKey) = ensureUserHandleRegistered(
                uid = uid,
                preferredHandle = null,
                displayName = displayName
            )

            val (validRoomId, _, _) = provisionFreePersonalRoom(
                uid = uid,
                preferredCode = generateInternalRoomId(uid),
                displayName = displayName
            )

            path = userRef.path
            currentOp = OperationType.CREATE
            val nowMs = System.currentTimeMillis()
            userRef.set(buildFreshUserPayload(uid, validRoomId, handleDisplay, handleKey, displayName, nowMs)).await()

            currentOp = OperationType.GET
            val fresh = userRef.get().await().toObject(
                UserProfileDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )?.let {
                it.copy(
                    handle = it.handle.ifBlank { handleDisplay },
                    handleKey = it.handleKey.ifBlank { handleKey }
                )
            } ?: UserProfileDoc(
                id = uid,
                userId = uid,
                myLoveId = validRoomId,
                handle = handleDisplay,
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

    private fun buildFreshUserPayload(
        uid: String,
        roomId: String,
        handleDisplay: String,
        handleKey: String,
        displayName: String,
        nowMs: Long
    ): Map<String, Any> = mapOf(
        "userId" to uid,
        "myLoveId" to roomId,
        "handle" to handleDisplay,
        "handleKey" to handleKey,
        "coupleId" to roomId,
        "boyfriendName" to displayName,
        "girlfriendName" to "Mi Amor",
        "girlfriendNickname" to "Mi Vida",
        "anniversaryMillis" to (nowMs - 86_400_000L * 180L),
        "reunionMillis" to (nowMs + 86_400_000L * 14L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private suspend fun ensureUserHandleRegistered(
        uid: String,
        preferredHandle: String?,
        displayName: String
    ): Pair<String, String> {
        val formattedPreferred = preferredHandle?.takeIf { it.isNotBlank() }?.let { HandleHelper.formatHandleDisplay(it) }
        val preferredKey = formattedPreferred?.let { HandleHelper.normalizeHandleKey(it) }?.takeIf { it.length >= 3 }
        val candidates = buildList {
            if (formattedPreferred != null) add(formattedPreferred)
            add(HandleHelper.buildDefaultHandleCandidate(displayName, uid, 0))
            add(HandleHelper.buildDefaultHandleCandidate(displayName, uid, 1))
            add(HandleHelper.buildDefaultHandleCandidate(displayName, uid, 2))
            val fallbackSuffix = UUID.randomUUID().toString().replace("-", "").take(4)
            add("@Amor$fallbackSuffix")
        }.distinct()

        for (candidate in candidates) {
            val key = HandleHelper.normalizeHandleKey(candidate)
            if (key.length < 3) continue
            val ref = db.collection("userHandles").document(key)
            val snap = try {
                ref.get().await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (formattedPreferred != null && preferredKey != null && key == preferredKey) {
                    return formattedPreferred to preferredKey
                }
                continue
            }
            if (snap.exists()) {
                val ownerUid = snap.getString("ownerUid")
                if (ownerUid == uid) {
                    val existingDisplay = snap.getString("handle")?.ifBlank { candidate } ?: candidate
                    return existingDisplay to key
                }
            } else {
                try {
                    ref.set(
                        mapOf(
                            "ownerUid" to uid,
                            "handle" to candidate,
                            "handleKey" to key,
                            "displayName" to displayName.ifBlank { "Tú" }.take(60),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    return candidate to key
                } catch (e: CancellationException) {
                    throw e
                } catch (e: FirebaseFirestoreException) {
                    if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) continue
                    throw e
                }
            }
        }
        if (formattedPreferred != null && preferredKey != null) {
            return formattedPreferred to preferredKey
        }
        val fallbackHandle = HandleHelper.buildDefaultHandleCandidate(displayName, uid, 0)
        return fallbackHandle to HandleHelper.normalizeHandleKey(fallbackHandle)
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
            val coupleSnap = coupleRef.get().await()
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
                Log.w(TAG, "verifyRoomAccessAndSyncMember failed for couples/$coupleId: ${e.code}")
                false
            } else {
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
        if (!memberSnap.exists()) {
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "memberUids" to roomMembers,
                "displayName" to displayName.ifBlank { "Tú" }.take(60),
                "moodEmoji" to "🥰",
                "moodLabel" to "Feliz contigo",
                "locationShared" to false,
                "photoUrl" to authPhotoUrl,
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
            val currentPhoto = memberSnap.getString("photoUrl")
            if (currentPhoto.isNullOrBlank() && !authPhotoUrl.isNullOrBlank()) {
                updates["photoUrl"] = authPhotoUrl
            }
            if (updates.isNotEmpty()) {
                updates["updatedAt"] = FieldValue.serverTimestamp()
                memberRef.update(updates).await()
            }
        }
    }

    suspend fun searchUserByHandle(rawHandle: String): Result<UserHandleDoc?> {
        val key = HandleHelper.normalizeHandleKey(rawHandle)
        if (key.length < 3) {
            return Result.failure(IllegalArgumentException("Escribe al menos 3 caracteres del ID (ej. @Jefferson26)."))
        }
        val path = "userHandles/$key"
        return try {
            requireUserId()
            val snap = db.collection("userHandles").document(key).get().await()
            val doc = if (snap.exists()) {
                snap.toObject(UserHandleDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                null
            }
            Result.success(doc)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(FirestoreOperationException(OperationType.GET, path, e))
        }
    }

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

            // Prevent duplicate pending requests to same recipient
            val existingPending = db.collection("friendshipRequests")
                .whereEqualTo("fromUid", uid)
                .get()
                .await()
                .toObjects(FriendshipRequestDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .firstOrNull { it.toUid == targetHandleDoc.ownerUid && it.status == "pending" }
            if (existingPending != null) {
                return Result.failure(IllegalStateException("Ya enviaste una solicitud pendiente a ${targetHandleDoc.handle}."))
            }

            val payload = mapOf(
                "fromUid" to uid,
                "fromHandle" to HandleHelper.formatHandleDisplay(senderHandle),
                "fromName" to senderName.trim().take(60).ifBlank { "Tu Amor" },
                "toUid" to targetHandleDoc.ownerUid,
                "toHandle" to targetHandleDoc.handle,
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
        return try {
            val uid = requireUserId()
            require(request.toUid == uid) { "Esta solicitud no te pertenece." }
            val reqRef = db.collection("friendshipRequests").document(request.id)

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

            // 2. Create recipient's member doc inside the new shared room
            val memberRef = coupleRef.collection("members").document(uid)
            path = memberRef.path
            currentOp = OperationType.CREATE
            memberRef.set(
                mapOf(
                    "userId" to uid,
                    "memberUids" to members,
                    "displayName" to myDisplayName.trim().take(60).ifBlank { "Tú" },
                    "moodEmoji" to "💞",
                    "moodLabel" to "¡Recién vinculados!",
                    "locationShared" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // 3. Mark friendshipRequest as accepted with new coupleId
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

            // 4. Update recipient's private user profile to point to newCoupleId
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            currentOp = OperationType.UPDATE
            userRef.update(
                mapOf(
                    "coupleId" to newCoupleId,
                    "partnerUid" to request.fromUid,
                    "partnerHandle" to request.fromHandle,
                    "partnerLoveId" to request.fromHandle,
                    "girlfriendName" to request.fromName.take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(newCoupleId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, currentOp, path)
            Result.failure(FirestoreOperationException(currentOp, path, e))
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

            // 1. Ensure sender's member doc exists in the new shared room
            val coupleRef = db.collection("couples").document(sharedCoupleId)
            val memberRef = coupleRef.collection("members").document(uid)
            path = memberRef.path
            currentOp = OperationType.WRITE
            val memberSnap = memberRef.get().await()
            if (!memberSnap.exists()) {
                memberRef.set(
                    mapOf(
                        "userId" to uid,
                        "memberUids" to members,
                        "displayName" to request.fromName.trim().take(60).ifBlank { "Tú" },
                        "moodEmoji" to "💞",
                        "moodLabel" to "¡Recién vinculados!",
                        "locationShared" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // 2. Point sender's private user profile to sharedCoupleId
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            currentOp = OperationType.UPDATE
            userRef.update(
                mapOf(
                    "coupleId" to sharedCoupleId,
                    "partnerUid" to request.toUid,
                    "partnerHandle" to request.toHandle,
                    "partnerLoveId" to request.toHandle,
                    "girlfriendName" to request.toName.take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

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

    suspend fun syncMyFcmToken(token: String): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: return@withContext Result.success(Unit)
        if (token.isBlank()) return@withContext Result.success(Unit)
        val path = "users/$uid"
        val userRef = db.collection("users").document(uid)
        return@withContext try {
            val snap = userRef.get().await()
            if (!snap.exists()) {
                return@withContext Result.success(Unit)
            }
            userRef.update(
                mapOf(
                    "fcmToken" to token.take(512),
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
        replyToPreview: String? = null
    ): Result<Unit> {
        val msgId = UUID.randomUUID().toString().replace("-", "").take(24)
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
        coupleId: String,
        avatarBase64: String?,
        photoUrl: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val path = "couples/$coupleId/members/$uid"
        return try {
            val payload = mutableMapOf<String, Any?>(
                "avatarBase64" to avatarBase64?.take(120000),
                "photoUrl" to photoUrl?.take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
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

    suspend fun handleWearQuickActionInBackground(
        type: String,
        emojiOrValue: String,
        label: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Sin sesión"))
        return try {
            val userSnap = db.collection("users").document(uid).get().await()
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
            val displayName = userSnap.getString("boyfriendName")
                ?.trim()?.take(60)?.ifBlank { null }
                ?: auth.currentUser?.displayName?.trim()?.take(60)?.ifBlank { null }
                ?: "Tú"

            when (type) {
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
                "hug", "heartbeat" -> {
                    sendVirtualHug(coupleId)
                    val isHeartbeat = type == "heartbeat"
                    sendChatMessage(
                        coupleId = coupleId,
                        memberUids = memberUids,
                        senderName = displayName,
                        messageText = if (isHeartbeat) {
                            "💓 ¡Latido enviado desde mi reloj: ${label.ifBlank { "Te siento cerca" }}!"
                        } else {
                            "¡Te mandé un abrazo gigante desde mi reloj! 🫂✨"
                        },
                        stickerEmoji = if (isHeartbeat) emojiOrValue.ifBlank { "💓" }.take(32) else "🫂",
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
}
