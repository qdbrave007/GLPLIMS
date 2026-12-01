package com.example.data.audit

import com.example.data.model.AuditAction
import com.example.data.model.AuditCategory
import com.example.data.model.AuditLog
import com.example.data.model.ESignSubmissionMetadata
import com.example.data.repository.OperationType
import com.example.data.repository.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.WriteBatch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/**
 * Structured payload describing any Firestore data modification for GLP 21 CFR Part 11 audit trail logging.
 */
data class AuditModificationEntry(
    val category: AuditCategory,
    val action: AuditAction,
    val entityType: String,
    val entityId: String,
    val entityLabel: String,
    val summary: String,
    val reason: String,
    val operatorName: String,
    val beforeData: String = "",
    val afterData: String = "",
    val signatureMeaning: String = "",
    val signedByUsername: String = "",
) {
    companion object {
        fun forMutation(
            category: AuditCategory,
            action: AuditAction,
            entityType: String,
            entityId: String,
            entityLabel: String,
            summary: String,
            reason: String,
            operatorName: String,
            beforeData: String = "",
            afterData: String = "",
            eSign: ESignSubmissionMetadata? = null,
            signatureMeaning: String = eSign?.signatureMeaning.orEmpty(),
            signedByUsername: String = eSign?.signedByUsername.orEmpty(),
        ): AuditModificationEntry = AuditModificationEntry(
            category = category,
            action = action,
            entityType = entityType,
            entityId = entityId,
            entityLabel = entityLabel,
            summary = summary,
            reason = eSign?.reason?.trim()?.takeIf { it.isNotBlank() } ?: reason,
            operatorName = operatorName,
            beforeData = beforeData,
            afterData = afterData,
            signatureMeaning = signatureMeaning,
            signedByUsername = signedByUsername,
        )
    }
}

/**
 * Centralized GLP Audit Trail Manager.
 *
 * Enforces 21 CFR Part 11 / GLP audit requirements across all Firestore mutations:
 * - Resolves and verifies the authenticated Firebase user ID (`operatorUid` & `operatorId`).
 * - Applies server-generated `FieldValue.serverTimestamp()` on `createdAt` and `signedAt`.
 * - Validates & clamps all audit fields to match immutable `firestore.rules` `isValidAuditLog` constraints.
 * - Supports atomic `WriteBatch` commits (`commitAuditedBatch`) so business data writes and
 *   immutable `users/{uid}/auditLogs` records succeed or fail together.
 */
class AuditLogManager(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    fun requireAuthenticatedUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("必须先使用 Google 账号登录后才能记录 GLP 审计追踪。")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "Signed-in user mismatch: audit operator UID does not match target user" }
        }
        return uid
    }

    fun auditLogsCollection(uid: String) =
        db.collection(COLLECTION_USERS).document(uid).collection(COLLECTION_AUDIT_LOGS)

    fun newAuditLogReference(uid: String): DocumentReference =
        auditLogsCollection(uid).document()

    /**
     * Appends an immutable GLP audit log entry to an existing [WriteBatch] with server timestamp and user ID.
     * Returns the generated `auditLogs` document ID.
     */
    fun appendToBatch(
        batch: WriteBatch,
        uid: String,
        entry: AuditModificationEntry,
    ): String {
        val ref = newAuditLogReference(uid)
        batch.set(ref, buildAuditPayload(uid, entry))
        return ref.id
    }

    /**
     * Atomically executes a Firestore [WriteBatch] mutation together with an automatic GLP audit log
     * carrying server timestamp (`FieldValue.serverTimestamp()`) and verified user ID.
     */
    suspend fun <T> commitAuditedBatch(
        expectedUserId: String,
        operationType: OperationType,
        resourcePath: String,
        entryBuilder: (uid: String) -> AuditModificationEntry,
        writeBuilder: (uid: String, batch: WriteBatch) -> T,
    ): Result<T> {
        return try {
            val uid = requireAuthenticatedUserId(expectedUserId)
            val batch = db.batch()
            val output = writeBuilder(uid, batch)
            val entry = entryBuilder(uid)
            appendToBatch(batch, uid, entry)
            batch.commit().await()
            Result.success(output)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, operationType, resourcePath)
            Result.failure(e)
        }
    }

    /**
     * Records a standalone immutable audit log entry in `users/{uid}/auditLogs` with server timestamp and user ID.
     * Useful when an operation spans multiple batches or parent-child `exists()` rule dependencies.
     */
    suspend fun recordModification(
        expectedUserId: String,
        entry: AuditModificationEntry,
    ): Result<String> {
        var logPath = "users/$expectedUserId/$COLLECTION_AUDIT_LOGS"
        return try {
            val uid = requireAuthenticatedUserId(expectedUserId)
            val ref = newAuditLogReference(uid)
            logPath = ref.path
            ref.set(buildAuditPayload(uid, entry)).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, logPath)
            Result.failure(e)
        }
    }

    suspend fun recordCreate(
        expectedUserId: String,
        category: AuditCategory,
        entityType: String,
        entityId: String,
        entityLabel: String,
        summary: String,
        reason: String,
        operatorName: String,
        afterData: String,
        beforeData: String = "(新建记录)",
        eSign: ESignSubmissionMetadata? = null,
    ): Result<String> = recordModification(
        expectedUserId = expectedUserId,
        entry = AuditModificationEntry.forMutation(
            category = category,
            action = AuditAction.CREATE,
            entityType = entityType,
            entityId = entityId,
            entityLabel = entityLabel,
            summary = summary,
            reason = reason,
            operatorName = operatorName,
            beforeData = beforeData,
            afterData = afterData,
            eSign = eSign,
        ),
    )

    suspend fun recordUpdate(
        expectedUserId: String,
        category: AuditCategory,
        entityType: String,
        entityId: String,
        entityLabel: String,
        summary: String,
        reason: String,
        operatorName: String,
        beforeData: String,
        afterData: String,
        eSign: ESignSubmissionMetadata? = null,
    ): Result<String> = recordModification(
        expectedUserId = expectedUserId,
        entry = AuditModificationEntry.forMutation(
            category = category,
            action = AuditAction.UPDATE,
            entityType = entityType,
            entityId = entityId,
            entityLabel = entityLabel,
            summary = summary,
            reason = reason,
            operatorName = operatorName,
            beforeData = beforeData,
            afterData = afterData,
            eSign = eSign,
        ),
    )

    suspend fun recordESign(
        expectedUserId: String,
        entityType: String,
        entityId: String,
        entityLabel: String,
        summary: String,
        reason: String,
        operatorName: String,
        signatureMeaning: String,
        signedByUsername: String,
        beforeData: String,
        afterData: String,
    ): Result<String> = recordModification(
        expectedUserId = expectedUserId,
        entry = AuditModificationEntry(
            category = AuditCategory.E_SIGN,
            action = AuditAction.E_SIGN,
            entityType = entityType,
            entityId = entityId,
            entityLabel = entityLabel,
            summary = summary,
            reason = reason,
            operatorName = operatorName,
            beforeData = beforeData,
            afterData = afterData,
            signatureMeaning = signatureMeaning,
            signedByUsername = signedByUsername,
        ),
    )

    companion object {
        const val COLLECTION_USERS = "users"
        const val COLLECTION_AUDIT_LOGS = "auditLogs"

        /**
         * Builds a strongly-typed [AuditLog] instance validated against GLP / `firestore.rules` bounds.
         */
        fun buildAuditLog(uid: String, entry: AuditModificationEntry): AuditLog {
            val cleanUid = uid.trim()
            require(cleanUid.isNotEmpty() && cleanUid.length <= 128) { "AuditLog operatorUid must be 1-128 chars" }
            val cleanEntityType = entry.entityType.trim().take(40).ifBlank { "Record" }
            val cleanEntityId = entry.entityId.trim().take(128).ifBlank { "unknown" }
            val cleanEntityLabel = entry.entityLabel.trim().take(100).ifBlank { cleanEntityId.take(100) }
            val cleanSummary = entry.summary.trim().take(300).ifBlank { "Firestore data modified" }
            val cleanReason = sanitizeReason(entry.reason)
            val cleanOperatorName = entry.operatorName.trim().take(60).ifBlank { "Operator" }
            val cleanSignatureMeaning = entry.signatureMeaning.trim().take(80)
            val cleanSignedByUsername = entry.signedByUsername.trim().take(120)

            return AuditLog(
                category = entry.category.code,
                action = entry.action.code,
                entityType = cleanEntityType,
                entityId = cleanEntityId,
                entityLabel = cleanEntityLabel,
                summary = cleanSummary,
                reason = cleanReason,
                operatorName = cleanOperatorName,
                operatorUid = cleanUid,
                operatorId = cleanUid,
                signatureMeaning = cleanSignatureMeaning,
                signedByUsername = cleanSignedByUsername,
                beforeData = entry.beforeData.trim().take(600),
                afterData = entry.afterData.trim().take(600),
            )
        }

        /**
         * Produces the Firestore document map for `users/{uid}/auditLogs/{logId}` with
         * server-enforced `createdAt` (and `signedAt` for signed events) plus verified `operatorUid`/`operatorId`.
         */
        fun buildAuditPayload(uid: String, entry: AuditModificationEntry): Map<String, Any> {
            val model = buildAuditLog(uid, entry)
            return buildMap {
                put("category", model.parsedCategory.code)
                put("action", model.parsedAction.code)
                put("entityType", model.entityType)
                put("entityId", model.entityId)
                put("entityLabel", model.entityLabel)
                put("summary", model.summary)
                put("reason", model.reason)
                put("operatorName", model.operatorName)
                put("operatorUid", model.operatorUid)
                put("operatorId", model.operatorId)
                put("signatureMeaning", model.signatureMeaning)
                if (model.signedByUsername.isNotBlank()) {
                    put("signedByUsername", model.signedByUsername)
                }
                put("beforeData", model.beforeData)
                put("afterData", model.afterData)
                if (
                    model.signedByUsername.isNotBlank() ||
                    model.action == AuditAction.E_SIGN.code ||
                    model.signatureMeaning.isNotBlank()
                ) {
                    put("signedAt", FieldValue.serverTimestamp())
                }
                put("createdAt", FieldValue.serverTimestamp())
            }
        }

        /**
         * Computes concise, deterministic before/after diff strings for changed fields in a Firestore update.
         */
        fun computeFieldDiff(
            before: Map<String, Any?>,
            after: Map<String, Any?>,
        ): Pair<String, String> {
            val allKeys = (before.keys + after.keys).toSortedSet()
            val beforeParts = mutableListOf<String>()
            val afterParts = mutableListOf<String>()
            for (key in allKeys) {
                val oldVal = before[key]
                val newVal = after[key]
                if (oldVal != newVal) {
                    beforeParts.add("$key=${oldVal ?: "(null)"}")
                    afterParts.add("$key=${newVal ?: "(null)"}")
                }
            }
            val beforeStr = if (beforeParts.isEmpty()) "(无字段变化)" else beforeParts.joinToString(", ").take(600)
            val afterStr = if (afterParts.isEmpty()) "(无字段变化)" else afterParts.joinToString(", ").take(600)
            return beforeStr to afterStr
        }

        fun sanitizeReason(reason: String, fallback: String = "常规 GLP 实验操作"): String {
            return reason.trim().take(200).ifBlank { fallback.take(200) }
        }
    }
}
