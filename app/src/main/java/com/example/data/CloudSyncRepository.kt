package com.example.data

import com.example.model.BudgetMap
import com.example.model.CloudUserProfile
import com.example.model.CustomCategory
import com.example.model.SavingsGoal
import com.example.model.SharedLedger
import com.example.model.Transaction
import com.example.util.MONTH_KEY_REGEX
import com.example.util.getMonthKey
import com.example.util.getTodayIso
import com.example.util.isValidAvatarValue
import com.example.util.isValidTransactionImageValue
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlin.math.max
import kotlin.random.Random

private const val INVITE_CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
private val INVITE_CODE_REGEX = Regex("^[A-Z0-9]{6,16}$")
private val KEY_SANITIZE_REGEX = Regex("[^a-zA-Z0-9_\\-]")

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    companion object {
        fun generateInviteCode(length: Int = 8): String = buildString {
            append("MT")
            for (i in 2 until length) {
                append(INVITE_CODE_CHARS[Random.nextInt(INVITE_CODE_CHARS.length)])
            }
        }

        fun normalizeInviteCode(raw: String): String =
            raw.uppercase().replace(Regex("[^A-Z0-9]"), "").take(16)
    }

    private fun sanitizeDisplayName(user: FirebaseUser): String {
        val raw = (user.displayName ?: user.email?.substringBefore('@') ?: "Family Member").trim()
        return raw.take(80).ifEmpty { "Family Member" }
    }

    private fun sanitizeKey(raw: String, fallbackPrefix: String): String =
        raw.replace(KEY_SANITIZE_REGEX, "").take(64)
            .ifEmpty { "$fallbackPrefix-${System.currentTimeMillis()}" }

    private fun transactionToMap(tx: Transaction, user: FirebaseUser): Map<String, Any> {
        val cleanId = sanitizeKey(tx.id, "tx")
        val cleanType = if (tx.type == "income") "income" else "expense"
        val cleanAmount = max(1L, tx.amount)
        val cleanCategory = tx.category.trim().take(24).ifEmpty { "Other" }
        val cleanDesc = tx.description.trim().take(80).ifEmpty { "Transaction" }
        val cleanDate = if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(tx.date)) {
            tx.date
        } else {
            getTodayIso()
        }
        val cleanCreated = if (tx.createdAt > 0L) tx.createdAt else System.currentTimeMillis()
        val map = mutableMapOf<String, Any>(
            "id" to cleanId,
            "type" to cleanType,
            "amount" to cleanAmount,
            "category" to cleanCategory,
            "description" to cleanDesc,
            "date" to cleanDate,
            "createdAt" to cleanCreated,
            "updatedByUid" to user.uid
        )
        val cleanImage = tx.imageData?.takeIf { isValidTransactionImageValue(it) }
        if (cleanImage != null) {
            map["imageData"] = cleanImage
        }
        return map
    }

    private fun customCategoryToMap(cat: CustomCategory): Map<String, Any> {
        val cleanId = sanitizeKey(cat.id, "cat")
        val cleanName = cat.name.trim().take(24).ifEmpty { "Custom" }
        val cleanType = if (cat.type == "income") "income" else "expense"
        val cleanCreated = if (cat.createdAt > 0L) cat.createdAt else System.currentTimeMillis()
        return mapOf(
            "id" to cleanId,
            "name" to cleanName,
            "type" to cleanType,
            "icon" to cat.icon,
            "color" to cat.color,
            "createdAt" to cleanCreated
        )
    }

    private fun savingsGoalToMap(goal: SavingsGoal): Map<String, Any> {
        val cleanId = sanitizeKey(goal.id, "goal")
        val cleanName = goal.name.trim().take(40).ifEmpty { "Savings Goal" }
        val cleanTarget = max(1L, goal.targetAmount)
        val cleanSaved = max(0L, goal.savedAmount)
        val cleanCreated = if (goal.createdAt > 0L) goal.createdAt else System.currentTimeMillis()
        val map = mutableMapOf<String, Any>(
            "id" to cleanId,
            "name" to cleanName,
            "targetAmount" to cleanTarget,
            "savedAmount" to cleanSaved,
            "icon" to goal.icon,
            "color" to goal.color,
            "createdAt" to cleanCreated
        )
        val td = goal.targetDate?.trim()
        if (!td.isNullOrEmpty() && Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(td)) {
            map["targetDate"] = td
        }
        return map
    }

    suspend fun bootstrapUserAndLedger(
        user: FirebaseUser,
        seedPersonalAvatar: String,
        seedFamilyAvatar: String
    ): Result<CloudUserProfile> = runCatching {
        val userPath = "users/${user.uid}"
        val userRef = db.collection("users").document(user.uid)

        val existingSnap = try {
            userRef.get().await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.GET, userPath, auth)
            throw e
        }

        if (existingSnap.exists()) {
            return@runCatching parseUserProfile(existingSnap)
        }

        val displayName = sanitizeDisplayName(user)
        val email = (user.email ?: "${user.uid}@user.local").take(160)
        val personalLedgerId = "ledger_${user.uid.take(24)}_${System.currentTimeMillis().toString(36)}"
        val inviteCode = generateInviteCode(8)

        val monthBuckets = linkedMapOf<String, MutableMap<String, Map<String, Any>>>()
        for (tx in SEED_TRANSACTIONS) {
            val mKey = getMonthKey(tx.date)
            if (!MONTH_KEY_REGEX.matches(mKey)) continue
            val clean = transactionToMap(tx, user)
            val cleanId = clean["id"] as String
            val bucket = monthBuckets.getOrPut(mKey) { linkedMapOf() }
            if (bucket.size < 500) {
                bucket[cleanId] = clean
            }
        }

        val activeMonths = monthBuckets.keys.sorted().take(120)
        val budgetsToSeed: Map<String, Map<String, Long>> = mapOf(
            "2026-11" to DEFAULT_BUDGETS
        )

        val savingsGoalsMap = linkedMapOf<String, Map<String, Any>>()
        for (goal in SEED_SAVINGS_GOALS.take(20)) {
            val clean = savingsGoalToMap(goal)
            savingsGoalsMap[clean["id"] as String] = clean
        }

        val validPersonalAvatar = seedPersonalAvatar.takeIf { isValidAvatarValue(it) }
        val validFamilyAvatar = seedFamilyAvatar.takeIf { isValidAvatarValue(it) }

        val ledgerDoc = mutableMapOf<String, Any>(
            "id" to personalLedgerId,
            "name" to "Family Wallet",
            "ownerId" to user.uid,
            "inviteCode" to inviteCode,
            "memberUids" to listOf(user.uid),
            "memberProfiles" to mapOf(user.uid to displayName),
            "activeMonths" to activeMonths,
            "budgetsByMonth" to budgetsToSeed,
            "customCategories" to emptyMap<String, Any>(),
            "savingsGoals" to savingsGoalsMap,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (validPersonalAvatar != null) {
            ledgerDoc["memberAvatars"] = mapOf(user.uid to validPersonalAvatar)
        }
        if (validFamilyAvatar != null) {
            ledgerDoc["familyAvatar"] = validFamilyAvatar
        }

        val ledgerPath = "ledgers/$personalLedgerId"
        try {
            db.collection("ledgers").document(personalLedgerId).set(ledgerDoc).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.CREATE, ledgerPath, auth)
            throw e
        }

        try {
            val batch = db.batch()
            val userDoc = mutableMapOf<String, Any>(
                "uid" to user.uid,
                "displayName" to displayName,
                "email" to email,
                "activeLedgerId" to personalLedgerId,
                "personalLedgerId" to personalLedgerId,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (validPersonalAvatar != null) {
                userDoc["photoData"] = validPersonalAvatar
            }
            batch.set(userRef, userDoc)

            batch.set(
                db.collection("invites").document(inviteCode),
                mapOf(
                    "code" to inviteCode,
                    "ledgerId" to personalLedgerId,
                    "ledgerName" to "Family Wallet",
                    "ownerId" to user.uid,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            for ((mKey, txMap) in monthBuckets) {
                val mRef = db.collection("ledgers")
                    .document(personalLedgerId)
                    .collection("months")
                    .document(mKey)
                batch.set(
                    mRef,
                    mapOf(
                        "monthKey" to mKey,
                        "ledgerId" to personalLedgerId,
                        "transactions" to txMap,
                        "updatedByUid" to user.uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.WRITE, userPath, auth)
            throw e
        }

        CloudUserProfile(
            uid = user.uid,
            displayName = displayName,
            email = email,
            activeLedgerId = personalLedgerId,
            personalLedgerId = personalLedgerId,
            photoData = validPersonalAvatar
        )
    }

    fun observeUserProfile(uid: String): Flow<CloudUserProfile?> = callbackFlow {
        val path = "users/$uid"
        val reg = db.collection("users").document(uid)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    logFirestoreError(error, OperationType.GET, path, auth)
                    close(error)
                    return@addSnapshotListener
                }
                if (snap == null || !snap.exists()) {
                    trySend(null)
                } else {
                    trySend(parseUserProfile(snap))
                }
            }
        awaitClose { reg.remove() }
    }

    fun observeSharedLedgerAndMonths(
        ledgerId: String
    ): Flow<Pair<SharedLedger?, List<Transaction>>> = callbackFlow {
        val ledgerPath = "ledgers/$ledgerId"
        val monthRegs = linkedMapOf<String, ListenerRegistration>()
        val monthData = linkedMapOf<String, List<Transaction>>()
        var latestLedger: SharedLedger? = null

        fun emitCombined() {
            val combined = monthData.values
                .flatten()
                .sortedWith(compareByDescending<Transaction> { it.date }.thenByDescending { it.createdAt })
            trySend(latestLedger to combined)
        }

        fun syncMonthSubscriptions(activeMonths: List<String>) {
            val target = activeMonths.toSet()
            val toRemove = monthRegs.keys.filter { !target.contains(it) }
            for (mKey in toRemove) {
                monthRegs.remove(mKey)?.remove()
                monthData.remove(mKey)
            }

            for (mKey in activeMonths) {
                if (monthRegs.containsKey(mKey) || !MONTH_KEY_REGEX.matches(mKey)) continue
                val monthPath = "ledgers/$ledgerId/months/$mKey"
                val reg = db.collection("ledgers")
                    .document(ledgerId)
                    .collection("months")
                    .document(mKey)
                    .addSnapshotListener { snap, error ->
                        if (error != null) {
                            logFirestoreError(error, OperationType.GET, monthPath, auth)
                            return@addSnapshotListener
                        }
                        if (snap == null || !snap.exists()) {
                            monthData[mKey] = emptyList()
                        } else {
                            monthData[mKey] = parseMonthTransactions(snap)
                        }
                        emitCombined()
                    }
                monthRegs[mKey] = reg
            }

            if (activeMonths.isEmpty()) {
                emitCombined()
            }
        }

        val ledgerReg = db.collection("ledgers").document(ledgerId)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    logFirestoreError(error, OperationType.GET, ledgerPath, auth)
                    close(error)
                    return@addSnapshotListener
                }
                if (snap == null || !snap.exists()) {
                    latestLedger = null
                    syncMonthSubscriptions(emptyList())
                    emitCombined()
                } else {
                    val parsed = parseSharedLedger(snap)
                    latestLedger = parsed
                    syncMonthSubscriptions(parsed.activeMonths)
                    emitCombined()
                }
            }

        awaitClose {
            ledgerReg.remove()
            monthRegs.values.forEach { it.remove() }
            monthRegs.clear()
        }
    }

    suspend fun saveTransaction(
        ledgerId: String,
        user: FirebaseUser,
        tx: Transaction,
        ledgerActiveMonths: List<String>
    ): Result<Unit> = runCatching {
        val cleanMap = transactionToMap(tx, user)
        val cleanId = cleanMap["id"] as String
        val cleanDate = cleanMap["date"] as String
        val monthKey = getMonthKey(cleanDate)
        val monthPath = "ledgers/$ledgerId/months/$monthKey"
        val monthRef = db.collection("ledgers").document(ledgerId)
            .collection("months").document(monthKey)

        try {
            val snap = monthRef.get().await()
            if (snap.exists()) {
                monthRef.update(
                    mapOf(
                        "transactions.$cleanId" to cleanMap,
                        "updatedByUid" to user.uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                monthRef.set(
                    mapOf(
                        "monthKey" to monthKey,
                        "ledgerId" to ledgerId,
                        "transactions" to mapOf(cleanId to cleanMap),
                        "updatedByUid" to user.uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (!ledgerActiveMonths.contains(monthKey)) {
                db.collection("ledgers").document(ledgerId).update(
                    mapOf(
                        "activeMonths" to FieldValue.arrayUnion(monthKey),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.WRITE, monthPath, auth)
            throw e
        }
    }

    suspend fun deleteTransaction(
        ledgerId: String,
        user: FirebaseUser,
        tx: Transaction
    ): Result<Unit> = runCatching {
        val monthKey = getMonthKey(tx.date)
        val monthPath = "ledgers/$ledgerId/months/$monthKey"
        val monthRef = db.collection("ledgers").document(ledgerId)
            .collection("months").document(monthKey)
        try {
            monthRef.update(
                mapOf(
                    "transactions.${tx.id}" to FieldValue.delete(),
                    "updatedByUid" to user.uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.DELETE, monthPath, auth)
            throw e
        }
    }

    suspend fun updateBudgets(
        ledgerId: String,
        budgetsByMonth: Map<String, BudgetMap>
    ): Result<Unit> = runCatching {
        val ledgerPath = "ledgers/$ledgerId"
        try {
            db.collection("ledgers").document(ledgerId).update(
                mapOf(
                    "budgetsByMonth" to budgetsByMonth,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.UPDATE, ledgerPath, auth)
            throw e
        }
    }

    suspend fun saveCustomCategory(
        ledgerId: String,
        cat: CustomCategory
    ): Result<Unit> = runCatching {
        val clean = customCategoryToMap(cat)
        val cleanId = clean["id"] as String
        val ledgerPath = "ledgers/$ledgerId"
        try {
            db.collection("ledgers").document(ledgerId).update(
                mapOf(
                    "customCategories.$cleanId" to clean,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.UPDATE, ledgerPath, auth)
            throw e
        }
    }

    suspend fun deleteCustomCategory(
        ledgerId: String,
        categoryId: String
    ): Result<Unit> = runCatching {
        val safeId = sanitizeKey(categoryId, "cat")
        val ledgerPath = "ledgers/$ledgerId"
        try {
            db.collection("ledgers").document(ledgerId).update(
                mapOf(
                    "customCategories.$safeId" to FieldValue.delete(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.UPDATE, ledgerPath, auth)
            throw e
        }
    }

    suspend fun saveSavingsGoal(
        ledgerId: String,
        goal: SavingsGoal
    ): Result<Unit> = runCatching {
        val clean = savingsGoalToMap(goal)
        val cleanId = clean["id"] as String
        val ledgerPath = "ledgers/$ledgerId"
        try {
            db.collection("ledgers").document(ledgerId).update(
                mapOf(
                    "savingsGoals.$cleanId" to clean,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.UPDATE, ledgerPath, auth)
            throw e
        }
    }

    suspend fun deleteSavingsGoal(
        ledgerId: String,
        goalId: String
    ): Result<Unit> = runCatching {
        val safeId = sanitizeKey(goalId, "goal")
        val ledgerPath = "ledgers/$ledgerId"
        try {
            db.collection("ledgers").document(ledgerId).update(
                mapOf(
                    "savingsGoals.$safeId" to FieldValue.delete(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.UPDATE, ledgerPath, auth)
            throw e
        }
    }

    suspend fun updatePersonalAvatar(
        userId: String,
        ledgerId: String?,
        avatarValue: String?
    ): Result<Unit> = runCatching {
        require(avatarValue == null || isValidAvatarValue(avatarValue)) {
            "Avatar image format or size is invalid."
        }
        val userPath = "users/$userId"
        try {
            db.collection("users").document(userId).update(
                mapOf(
                    "photoData" to (avatarValue ?: FieldValue.delete()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.UPDATE, userPath, auth)
            throw e
        }

        if (ledgerId != null) {
            val ledgerPath = "ledgers/$ledgerId"
            try {
                db.collection("ledgers").document(ledgerId).update(
                    mapOf(
                        "memberAvatars.$userId" to (avatarValue ?: FieldValue.delete()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                logFirestoreError(e, OperationType.UPDATE, ledgerPath, auth)
                throw e
            }
        }
    }

    suspend fun updateFamilyAvatar(
        ledgerId: String,
        avatarValue: String?
    ): Result<Unit> = runCatching {
        require(avatarValue == null || isValidAvatarValue(avatarValue)) {
            "Family avatar format or size is invalid."
        }
        val ledgerPath = "ledgers/$ledgerId"
        try {
            db.collection("ledgers").document(ledgerId).update(
                mapOf(
                    "familyAvatar" to (avatarValue ?: FieldValue.delete()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.UPDATE, ledgerPath, auth)
            throw e
        }
    }

    suspend fun updateLedgerName(ledgerId: String, rawName: String): Result<Unit> = runCatching {
        val name = rawName.trim().take(60)
        require(name.isNotEmpty()) { "Wallet name cannot be empty." }
        val ledgerPath = "ledgers/$ledgerId"
        try {
            db.collection("ledgers").document(ledgerId).update(
                mapOf(
                    "name" to name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.UPDATE, ledgerPath, auth)
            throw e
        }
    }

    suspend fun joinSharedLedgerByCode(
        user: FirebaseUser,
        rawCode: String
    ): Result<Pair<String, String>> = runCatching {
        val code = normalizeInviteCode(rawCode)
        require(INVITE_CODE_REGEX.matches(code)) { "Enter a valid 6-16 character invite code." }

        val invitePath = "invites/$code"
        val inviteSnap = try {
            db.collection("invites").document(code).get().await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.GET, invitePath, auth)
            throw e
        }

        if (!inviteSnap.exists()) {
            error("Invite code not found. Double-check the code with your family member.")
        }

        val targetLedgerId = inviteSnap.getString("ledgerId").orEmpty()
        val targetLedgerName = inviteSnap.getString("ledgerName") ?: "Shared Wallet"
        val isActive = inviteSnap.getBoolean("active") ?: false
        if (!isActive || targetLedgerId.isEmpty()) {
            error("This invite code has been replaced or deactivated.")
        }

        val ledgerPath = "ledgers/$targetLedgerId"
        val displayName = sanitizeDisplayName(user)
        try {
            db.collection("ledgers").document(targetLedgerId).update(
                mapOf(
                    "memberUids" to FieldValue.arrayUnion(user.uid),
                    "memberProfiles.${user.uid}" to displayName,
                    "lastJoinCode" to code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            val checkSnap = try {
                db.collection("ledgers").document(targetLedgerId).get().await()
            } catch (_: Exception) {
                null
            }
            val uids = (checkSnap?.get("memberUids") as? List<*>)?.mapNotNull { it as? String }
            if (checkSnap == null || !checkSnap.exists() || uids?.contains(user.uid) != true) {
                logFirestoreError(e, OperationType.UPDATE, ledgerPath, auth)
                throw e
            }
        }

        try {
            db.collection("users").document(user.uid).update(
                mapOf(
                    "activeLedgerId" to targetLedgerId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.UPDATE, "users/${user.uid}", auth)
            throw e
        }

        targetLedgerId to targetLedgerName
    }

    suspend fun switchActiveLedger(userId: String, targetLedgerId: String): Result<Unit> = runCatching {
        val userPath = "users/$userId"
        try {
            db.collection("users").document(userId).update(
                mapOf(
                    "activeLedgerId" to targetLedgerId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.UPDATE, userPath, auth)
            throw e
        }
    }

    suspend fun rotateInviteCode(ledger: SharedLedger, ownerUid: String): Result<String> = runCatching {
        val newCode = generateInviteCode(8)
        val batch = db.batch()
        val safeName = ledger.name.take(60).ifEmpty { "Family Wallet" }

        batch.set(
            db.collection("invites").document(newCode),
            mapOf(
                "code" to newCode,
                "ledgerId" to ledger.id,
                "ledgerName" to safeName,
                "ownerId" to ownerUid,
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp()
            )
        )

        if (ledger.inviteCode.isNotEmpty()) {
            val oldSnap = runCatching {
                db.collection("invites").document(ledger.inviteCode).get().await()
            }.getOrNull()
            if (oldSnap?.exists() == true) {
                batch.update(
                    db.collection("invites").document(ledger.inviteCode),
                    mapOf(
                        "active" to false,
                        "ledgerName" to safeName
                    )
                )
            }
        }

        batch.update(
            db.collection("ledgers").document(ledger.id),
            mapOf(
                "inviteCode" to newCode,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        try {
            batch.commit().await()
            newCode
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.WRITE, "ledgers/${ledger.id}", auth)
            throw e
        }
    }

    suspend fun leaveSharedLedger(
        user: FirebaseUser,
        ledgerId: String,
        personalLedgerId: String
    ): Result<Unit> = runCatching {
        try {
            db.collection("users").document(user.uid).update(
                mapOf(
                    "activeLedgerId" to personalLedgerId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("ledgers").document(ledgerId).update(
                mapOf(
                    "memberUids" to FieldValue.arrayRemove(user.uid),
                    "memberProfiles.${user.uid}" to FieldValue.delete(),
                    "memberAvatars.${user.uid}" to FieldValue.delete(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.UPDATE, "ledgers/$ledgerId", auth)
            throw e
        }
    }

    suspend fun replaceCloudTransactionsAndBudgets(
        ledgerId: String,
        user: FirebaseUser,
        nextTransactions: List<Transaction>,
        nextBudgetsByMonth: Map<String, BudgetMap>,
        existingActiveMonths: List<String>,
        nextCustomCategories: List<CustomCategory>? = null,
        nextSavingsGoals: List<SavingsGoal>? = null
    ): Result<Unit> = runCatching {
        val monthBuckets = linkedMapOf<String, MutableMap<String, Map<String, Any>>>()
        for (mKey in existingActiveMonths) {
            monthBuckets[mKey] = linkedMapOf()
        }
        for (tx in nextTransactions) {
            val mKey = getMonthKey(tx.date)
            if (!MONTH_KEY_REGEX.matches(mKey)) continue
            val clean = transactionToMap(tx, user)
            val cleanId = clean["id"] as String
            val bucket = monthBuckets.getOrPut(mKey) { linkedMapOf() }
            if (bucket.size < 500) {
                bucket[cleanId] = clean
            }
        }

        val nextActiveMonths = monthBuckets.entries
            .filter { it.value.isNotEmpty() }
            .map { it.key }
            .sorted()
            .take(120)

        val ledgerPatch = mutableMapOf<String, Any>(
            "activeMonths" to nextActiveMonths,
            "budgetsByMonth" to nextBudgetsByMonth,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (nextCustomCategories != null) {
            val customMap = linkedMapOf<String, Map<String, Any>>()
            for (cat in nextCustomCategories.take(24)) {
                val clean = customCategoryToMap(cat)
                customMap[clean["id"] as String] = clean
            }
            ledgerPatch["customCategories"] = customMap
        }
        if (nextSavingsGoals != null) {
            val goalMap = linkedMapOf<String, Map<String, Any>>()
            for (goal in nextSavingsGoals.take(20)) {
                val clean = savingsGoalToMap(goal)
                goalMap[clean["id"] as String] = clean
            }
            ledgerPatch["savingsGoals"] = goalMap
        }

        try {
            val batch = db.batch()
            batch.update(db.collection("ledgers").document(ledgerId), ledgerPatch)
            for ((mKey, txMap) in monthBuckets) {
                val ref = db.collection("ledgers").document(ledgerId)
                    .collection("months").document(mKey)
                if (txMap.isEmpty() && existingActiveMonths.contains(mKey)) {
                    batch.delete(ref)
                } else if (txMap.isNotEmpty()) {
                    batch.set(
                        ref,
                        mapOf(
                            "monthKey" to mKey,
                            "ledgerId" to ledgerId,
                            "transactions" to txMap,
                            "updatedByUid" to user.uid,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.WRITE, "ledgers/$ledgerId", auth)
            throw e
        }
    }

    private fun parseUserProfile(snap: DocumentSnapshot): CloudUserProfile {
        val rawPhoto = snap.getString("photoData")
        return CloudUserProfile(
            uid = snap.getString("uid") ?: snap.id,
            displayName = snap.getString("displayName") ?: "User",
            email = snap.getString("email") ?: "",
            activeLedgerId = snap.getString("activeLedgerId") ?: "",
            personalLedgerId = snap.getString("personalLedgerId") ?: "",
            photoData = if (isValidAvatarValue(rawPhoto)) rawPhoto else null
        )
    }

    private fun parseSharedLedger(snap: DocumentSnapshot): SharedLedger {
        val rawMemberUids = (snap.get("memberUids") as? List<*>)
            ?.mapNotNull { it as? String }
            ?: emptyList()

        val rawMemberProfiles = (snap.get("memberProfiles") as? Map<*, *>)
            ?.entries
            ?.mapNotNull { (k, v) ->
                val ks = k as? String ?: return@mapNotNull null
                val vs = v as? String ?: return@mapNotNull null
                ks to vs
            }
            ?.toMap()
            ?: emptyMap()

        val rawMemberAvatars = (snap.get("memberAvatars") as? Map<*, *>)
            ?.entries
            ?.mapNotNull { (k, v) ->
                val ks = k as? String ?: return@mapNotNull null
                val vs = v as? String ?: return@mapNotNull null
                if (isValidAvatarValue(vs)) ks to vs else null
            }
            ?.toMap()
            ?: emptyMap()

        val rawFamilyAvatar = snap.getString("familyAvatar")
        val rawActiveMonths = (snap.get("activeMonths") as? List<*>)
            ?.mapNotNull { it as? String }
            ?: emptyList()

        val rawBudgetsByMonth = linkedMapOf<String, BudgetMap>()
        val outerBudgets = snap.get("budgetsByMonth") as? Map<*, *>
        outerBudgets?.forEach { (monthKeyAny, innerAny) ->
            val mKey = monthKeyAny as? String ?: return@forEach
            val innerMap = innerAny as? Map<*, *> ?: return@forEach
            val parsedInner = linkedMapOf<String, Long>()
            innerMap.forEach { (catAny, limitAny) ->
                val cat = catAny as? String ?: return@forEach
                val limit = (limitAny as? Number)?.toLong() ?: return@forEach
                parsedInner[cat] = limit
            }
            rawBudgetsByMonth[mKey] = parsedInner
        }

        val customCategories = linkedMapOf<String, CustomCategory>()
        val rawCustom = snap.get("customCategories") as? Map<*, *>
        rawCustom?.forEach { (keyAny, valAny) ->
            val k = keyAny as? String ?: return@forEach
            val m = valAny as? Map<*, *> ?: return@forEach
            customCategories[k] = CustomCategory(
                id = (m["id"] as? String) ?: k,
                name = (m["name"] as? String) ?: k,
                type = (m["type"] as? String) ?: "expense",
                icon = (m["icon"] as? String) ?: "coffee",
                color = (m["color"] as? String) ?: "emerald",
                createdAt = (m["createdAt"] as? Number)?.toLong() ?: 0L
            )
        }

        val savingsGoals = linkedMapOf<String, SavingsGoal>()
        val rawGoals = snap.get("savingsGoals") as? Map<*, *>
        rawGoals?.forEach { (keyAny, valAny) ->
            val k = keyAny as? String ?: return@forEach
            val m = valAny as? Map<*, *> ?: return@forEach
            savingsGoals[k] = SavingsGoal(
                id = (m["id"] as? String) ?: k,
                name = (m["name"] as? String) ?: "Goal",
                targetAmount = (m["targetAmount"] as? Number)?.toLong() ?: 1L,
                savedAmount = (m["savedAmount"] as? Number)?.toLong() ?: 0L,
                targetDate = m["targetDate"] as? String,
                icon = (m["icon"] as? String) ?: "piggy",
                color = (m["color"] as? String) ?: "emerald",
                createdAt = (m["createdAt"] as? Number)?.toLong() ?: 0L
            )
        }

        return SharedLedger(
            id = snap.getString("id") ?: snap.id,
            name = snap.getString("name") ?: "Family Wallet",
            ownerId = snap.getString("ownerId") ?: "",
            inviteCode = snap.getString("inviteCode") ?: "",
            memberUids = rawMemberUids,
            memberProfiles = rawMemberProfiles,
            memberAvatars = rawMemberAvatars,
            familyAvatar = if (isValidAvatarValue(rawFamilyAvatar)) rawFamilyAvatar else null,
            activeMonths = rawActiveMonths,
            budgetsByMonth = rawBudgetsByMonth,
            customCategories = customCategories,
            savingsGoals = savingsGoals
        )
    }

    private fun parseMonthTransactions(snap: DocumentSnapshot): List<Transaction> {
        val rawMap = snap.get("transactions") as? Map<*, *> ?: return emptyList()
        return rawMap.entries.mapNotNull { (idAny, valAny) ->
            val idKey = idAny as? String ?: return@mapNotNull null
            val m = valAny as? Map<*, *> ?: return@mapNotNull null
            Transaction(
                id = (m["id"] as? String) ?: idKey,
                type = (m["type"] as? String) ?: "expense",
                amount = (m["amount"] as? Number)?.toLong() ?: 0L,
                category = (m["category"] as? String) ?: "Other",
                description = (m["description"] as? String) ?: "",
                date = (m["date"] as? String) ?: "",
                createdAt = (m["createdAt"] as? Number)?.toLong() ?: 0L,
                updatedByUid = m["updatedByUid"] as? String,
                imageData = (m["imageData"] as? String)?.takeIf { isValidTransactionImageValue(it) }
            )
        }
    }
}
