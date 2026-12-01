package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.audit.AuditLogManager
import com.example.data.audit.AuditModificationEntry
import com.example.data.model.AnimalGroupAssignment
import com.example.data.model.AnimalSex
import com.example.data.model.AnimalStatus
import com.example.data.model.AnimalSubject
import com.example.data.model.AuditAction
import com.example.data.model.AuditCategory
import com.example.data.model.AuditLog
import com.example.data.model.ClinPathPanel
import com.example.data.model.ClinPathRefRanges
import com.example.data.model.ClinPathSample
import com.example.data.model.ClinPathStatus
import com.example.data.model.CoaStatus
import com.example.data.model.ESignSubmissionMetadata
import com.example.data.model.GlpStatus
import com.example.data.model.InLifeRecord
import com.example.data.model.InLifeRecordType
import com.example.data.model.LabProfile
import com.example.data.model.ObsSeverity
import com.example.data.model.Study
import com.example.data.model.StudyStatus
import com.example.data.model.StudyType
import com.example.data.model.TestArticle
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LimsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
    private val auditLogManager: AuditLogManager = AuditLogManager(db, auth),
) : LimsDataSource {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("必须先使用 Google 账号登录后才能访问 GLP 实验室数据。")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private inline fun <reified T> observeUserCollection(
        userId: String,
        collectionName: String,
        crossinline sortOrder: (List<T>) -> List<T>,
    ): Flow<List<T>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/$collectionName"
        emitAll(
            userDoc(userId).collection(collectionName)
                .snapshots()
                .map { snapshot ->
                    val items = snapshot.toObjects(
                        T::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                    sortOrder(items)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeProfile(userId: String): Flow<LabProfile?> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId"
        emitAll(
            userDoc(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            LabProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    override fun observeStudies(userId: String): Flow<List<Study>> =
        observeUserCollection(userId, "studies") { list ->
            list.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
        }

    override fun observeAnimals(userId: String): Flow<List<AnimalSubject>> =
        observeUserCollection(userId, "animals") { list ->
            list.sortedWith(compareBy<AnimalSubject> { it.groupCode }.thenBy { it.animalCode })
        }

    override fun observeInLifeRecords(userId: String): Flow<List<InLifeRecord>> =
        observeUserCollection(userId, "inLifeRecords") { list ->
            list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }

    override fun observeClinPathSamples(userId: String): Flow<List<ClinPathSample>> =
        observeUserCollection(userId, "clinPathSamples") { list ->
            list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }

    override fun observeTestArticles(userId: String): Flow<List<TestArticle>> =
        observeUserCollection(userId, "testArticles") { list ->
            list.sortedBy { it.compoundCode }
        }

    override fun observeAuditLogs(userId: String): Flow<List<AuditLog>> =
        observeUserCollection(userId, "auditLogs") { list ->
            list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }

    override suspend fun ensureUserProfile(
        userId: String,
        displayName: String,
        email: String,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val ref = userDoc(uid)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val profile = LabProfile(
                    userId = uid,
                    displayName = displayName.ifBlank { "GLP Researcher" },
                    email = email,
                    roleTitle = "专题负责人 (Study Director)",
                    department = "非临床毒理与安全评价实验室",
                )
                return auditLogManager.commitAuditedBatch(
                    expectedUserId = uid,
                    operationType = OperationType.WRITE,
                    resourcePath = path,
                    entryBuilder = {
                        AuditModificationEntry.forMutation(
                            category = AuditCategory.E_SIGN,
                            action = AuditAction.CREATE,
                            entityType = "LabProfile",
                            entityId = uid,
                            entityLabel = profile.displayName,
                            summary = "初始化 GLP 研究员工作区档案 (${profile.roleTitle})",
                            reason = "首次 Google 登录初始化 GLP 个人档案",
                            operatorName = profile.displayName,
                            beforeData = "(未建档)",
                            afterData = "displayName=${profile.displayName}, role=${profile.roleTitle}, dept=${profile.department}",
                        )
                    },
                    writeBuilder = { _, batch ->
                        batch.set(ref, profile.toCreateMap())
                        Unit
                    },
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateProfileRole(
        userId: String,
        displayName: String,
        roleTitle: String,
        department: String,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val cleanName = displayName.trim()
            val cleanRole = roleTitle.trim()
            val cleanDept = department.trim()
            require(cleanName.length in 1..60) { "姓名长度需在 1-60 字符之间" }
            require(cleanRole.length in 1..60) { "角色职称长度需在 1-60 字符之间" }
            require(cleanDept.length in 1..60) { "部门长度需在 1-60 字符之间" }
            auditLogManager.commitAuditedBatch(
                expectedUserId = userId,
                operationType = OperationType.UPDATE,
                resourcePath = path,
                entryBuilder = { uid ->
                    AuditModificationEntry.forMutation(
                        category = AuditCategory.E_SIGN,
                        action = AuditAction.UPDATE,
                        entityType = "LabProfile",
                        entityId = uid,
                        entityLabel = cleanName,
                        summary = "更新研究人员档案与角色：$cleanName ($cleanRole)",
                        reason = "人员角色与部门信息维护",
                        operatorName = cleanName,
                        beforeData = "(档案更新)",
                        afterData = "displayName=$cleanName, roleTitle=$cleanRole, department=$cleanDept",
                    )
                },
                writeBuilder = { uid, batch ->
                    batch.update(
                        userDoc(uid),
                        mapOf(
                            "displayName" to cleanName,
                            "roleTitle" to cleanRole,
                            "department" to cleanDept,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    Unit
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun configureESignCredential(
        userId: String,
        saltHex: String,
        passwordHashHex: String,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val cleanSalt = saltHex.trim().take(64)
            val cleanHash = passwordHashHex.trim().take(128)
            require(cleanSalt.isNotEmpty() && cleanHash.isNotEmpty()) { "电子签名凭证无效" }
            val operatorLabel = auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Operator"
            auditLogManager.commitAuditedBatch(
                expectedUserId = userId,
                operationType = OperationType.UPDATE,
                resourcePath = path,
                entryBuilder = { uid ->
                    AuditModificationEntry.forMutation(
                        category = AuditCategory.E_SIGN,
                        action = AuditAction.UPDATE,
                        entityType = "ESignCredential",
                        entityId = uid,
                        entityLabel = "21 CFR Part 11 Credential",
                        summary = "配置或更新 GLP 电子签名口令凭证",
                        reason = "21 CFR Part 11 电子签名身份凭证初始化/变更",
                        operatorName = operatorLabel,
                        beforeData = "(凭证状态变更)",
                        afterData = "eSignConfigured=true",
                    )
                },
                writeBuilder = { uid, batch ->
                    batch.update(
                        userDoc(uid),
                        mapOf(
                            "eSignSalt" to cleanSalt,
                            "eSignPasswordHash" to cleanHash,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    Unit
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun createStudy(
        userId: String,
        study: Study,
        operatorName: String,
    ): Result<String> {
        var docPath = "users/$userId/studies"
        return try {
            require(study.studyCode.trim().length in 2..40) { "专题编号需为 2-40 个字符" }
            require(study.title.trim().length in 2..120) { "专题名称需为 2-120 个字符" }
            val uid = requireUserId()
            check(uid == userId)
            val ref = userDoc(uid).collection("studies").document()
            docPath = ref.path
            auditLogManager.commitAuditedBatch(
                expectedUserId = uid,
                operationType = OperationType.CREATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry.forMutation(
                        category = AuditCategory.STUDY,
                        action = AuditAction.CREATE,
                        entityType = "Study",
                        entityId = ref.id,
                        entityLabel = study.studyCode,
                        summary = "创建${study.parsedGlp.labelZh}专题《${study.title}》(${study.species})",
                        reason = "新专题立项与方案初始化",
                        operatorName = operatorName,
                        beforeData = "(无)",
                        afterData = "${study.studyCode} | ${study.parsedGlp.code} | ${study.parsedStatus.code} | ${study.species}",
                    )
                },
                writeBuilder = { _, batch ->
                    batch.set(ref, study.toCreateMap())
                    ref.id
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateStudyStatus(
        userId: String,
        study: Study,
        newStatus: StudyStatus,
        reason: String,
        operatorName: String,
    ): Result<Unit> {
        val docPath = "users/$userId/studies/${study.id}"
        return try {
            require(study.id.isNotBlank())
            require(study.parsedStatus != StudyStatus.LOCKED) { "已锁定归档专题不可修改" }
            require(reason.isNotBlank()) { "GLP 状态变更必须填写变更原因" }
            auditLogManager.commitAuditedBatch(
                expectedUserId = userId,
                operationType = OperationType.UPDATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry.forMutation(
                        category = AuditCategory.STUDY,
                        action = AuditAction.STATUS_CHANGE,
                        entityType = "Study",
                        entityId = study.id,
                        entityLabel = study.studyCode,
                        summary = "专题状态由 ${study.parsedStatus.labelZh} 变更为 ${newStatus.labelZh}",
                        reason = reason.trim().take(200),
                        operatorName = operatorName,
                        beforeData = "status=${study.status} (${study.parsedStatus.labelZh})",
                        afterData = "status=${newStatus.code} (${newStatus.labelZh})",
                    )
                },
                writeBuilder = { uid, batch ->
                    batch.update(
                        userDoc(uid).collection("studies").document(study.id),
                        mapOf(
                            "status" to newStatus.code,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    Unit
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun addStudyDoseGroup(
        userId: String,
        study: Study,
        newGroupLabel: String,
        reason: String,
        operatorName: String,
    ): Result<Unit> {
        val docPath = "users/$userId/studies/${study.id}"
        return try {
            require(study.id.isNotBlank())
            require(study.parsedStatus != StudyStatus.LOCKED) { "已锁定归档专题不可新增分组" }
            require(study.doseGroupLabels.size < 8) { "单个专题最多支持 8 个实验组" }
            val cleanLabel = newGroupLabel.trim().take(60)
            require(cleanLabel.isNotBlank()) { "实验组名称不可为空" }
            require(reason.isNotBlank()) { "新增实验组需填写原因" }
            val updatedGroups = study.doseGroupLabels + cleanLabel
            auditLogManager.commitAuditedBatch(
                expectedUserId = userId,
                operationType = OperationType.UPDATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry.forMutation(
                        category = AuditCategory.STUDY,
                        action = AuditAction.UPDATE,
                        entityType = "Study",
                        entityId = study.id,
                        entityLabel = study.studyCode,
                        summary = "新增实验组「$cleanLabel」（当前共 ${updatedGroups.size} 组）",
                        reason = reason.trim().take(200),
                        operatorName = operatorName,
                        beforeData = "groups=${study.doseGroupLabels.size} (${study.doseGroupLabels.joinToString("; ").take(240)})",
                        afterData = "groups=${updatedGroups.size} (+$cleanLabel)",
                    )
                },
                writeBuilder = { uid, batch ->
                    batch.update(
                        userDoc(uid).collection("studies").document(study.id),
                        mapOf(
                            "doseGroupLabels" to updatedGroups,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    Unit
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateStudyDoseGroup(
        userId: String,
        study: Study,
        groupCode: String,
        newGroupLabel: String,
        newDoseMgKg: Double,
        studyAnimals: List<AnimalSubject>,
        reason: String,
        operatorName: String,
    ): Result<Unit> {
        val docPath = "users/$userId/studies/${study.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(study.id.isNotBlank())
            require(study.parsedStatus != StudyStatus.LOCKED) { "已锁定归档专题不可修改分组" }
            val cleanCode = groupCode.trim().uppercase()
            val cleanLabel = newGroupLabel.trim().take(60)
            val cleanDose = newDoseMgKg.coerceIn(0.0, 50000.0)
            require(cleanCode.isNotBlank() && cleanLabel.isNotBlank()) { "实验组名称不可为空" }
            require(reason.isNotBlank()) { "修改实验组需填写 GLP 原因" }

            val targetIndex = study.doseGroupLabels.indexOfFirst { label ->
                val idx = study.doseGroupLabels.indexOf(label)
                com.example.data.model.CohortGroupHelper.extractGroupCode(label, idx)
                    .equals(cleanCode, ignoreCase = true)
            }
            require(targetIndex >= 0) { "未找到待修改的实验组 ($cleanCode)" }
            val oldLabel = study.doseGroupLabels[targetIndex]
            val updatedGroups = study.doseGroupLabels.toMutableList().apply {
                this[targetIndex] = cleanLabel
            }

            val affected = studyAnimals.filter {
                it.studyId == study.id && it.groupCode.equals(cleanCode, ignoreCase = true)
            }
            val auditEntry = AuditModificationEntry.forMutation(
                category = AuditCategory.STUDY,
                action = AuditAction.UPDATE,
                entityType = "StudyCohort",
                entityId = study.id,
                entityLabel = "${study.studyCode} / $cleanCode",
                summary = "修改实验组 $cleanCode：「$cleanLabel」（同步 ${affected.size} 只动物）",
                reason = reason.trim().take(200),
                operatorName = operatorName,
                beforeData = "label=$oldLabel",
                afterData = "label=$cleanLabel, dose=${cleanDose}mg/kg, syncedAnimals=${affected.size}",
            )

            val studyRef = userDoc(uid).collection("studies").document(study.id)
            if (affected.size <= 398) {
                return auditLogManager.commitAuditedBatch(
                    expectedUserId = uid,
                    operationType = OperationType.UPDATE,
                    resourcePath = docPath,
                    entryBuilder = { auditEntry },
                    writeBuilder = { _, batch ->
                        batch.update(
                            studyRef,
                            mapOf(
                                "doseGroupLabels" to updatedGroups,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                        affected.forEach { animal ->
                            val aRef = userDoc(uid).collection("animals").document(animal.id)
                            batch.update(
                                aRef,
                                mapOf(
                                    "groupLabel" to cleanLabel,
                                    "doseLevelMgKg" to cleanDose,
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                )
                            )
                        }
                        Unit
                    },
                )
            }

            val batch = db.batch()
            batch.update(
                studyRef,
                mapOf(
                    "doseGroupLabels" to updatedGroups,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            affected.take(399).forEach { animal ->
                val aRef = userDoc(uid).collection("animals").document(animal.id)
                batch.update(
                    aRef,
                    mapOf(
                        "groupLabel" to cleanLabel,
                        "doseLevelMgKg" to cleanDose,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()

            affected.drop(399).chunked(400).forEach { chunk ->
                val extraBatch = db.batch()
                chunk.forEach { animal ->
                    val aRef = userDoc(uid).collection("animals").document(animal.id)
                    extraBatch.update(
                        aRef,
                        mapOf(
                            "groupLabel" to cleanLabel,
                            "doseLevelMgKg" to cleanDose,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
                extraBatch.commit().await()
            }

            auditLogManager.recordModification(uid, auditEntry).map { }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun removeStudyDoseGroup(
        userId: String,
        study: Study,
        groupCodeToRemove: String,
        reassignTargetCode: String?,
        reassignTargetLabel: String?,
        reassignTargetDoseMgKg: Double?,
        affectedAnimals: List<AnimalSubject>,
        reason: String,
        operatorName: String,
    ): Result<Unit> {
        val docPath = "users/$userId/studies/${study.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(study.id.isNotBlank())
            require(study.parsedStatus != StudyStatus.LOCKED) { "已锁定归档专题不可删除分组" }
            require(study.doseGroupLabels.size > 1) { "至少需保留 1 个实验组" }
            require(reason.isNotBlank()) { "移除实验组需填写 GLP 原因" }

            val cleanCode = groupCodeToRemove.trim().uppercase()
            val targetIndex = study.doseGroupLabels.indexOfFirst { label ->
                val idx = study.doseGroupLabels.indexOf(label)
                com.example.data.model.CohortGroupHelper.extractGroupCode(label, idx)
                    .equals(cleanCode, ignoreCase = true)
            }
            require(targetIndex >= 0) { "未找到待移除的实验组 ($cleanCode)" }
            val removedLabel = study.doseGroupLabels[targetIndex]
            val updatedGroups = study.doseGroupLabels.toMutableList().apply {
                removeAt(targetIndex)
            }

            val scopedAffected = affectedAnimals.filter {
                it.studyId == study.id && it.groupCode.equals(cleanCode, ignoreCase = true)
            }
            if (scopedAffected.isNotEmpty()) {
                require(!reassignTargetCode.isNullOrBlank() && !reassignTargetLabel.isNullOrBlank()) {
                    "该组尚有 ${scopedAffected.size} 只动物，请先指定接收组别"
                }
                require(!reassignTargetCode.equals(cleanCode, ignoreCase = true)) {
                    "接收组别不能与待移除组别相同"
                }
            }

            val targetCode = reassignTargetCode?.trim()?.take(20).orEmpty()
            val targetLabel = reassignTargetLabel?.trim()?.take(60).orEmpty()
            val targetDose = (reassignTargetDoseMgKg ?: 0.0).coerceIn(0.0, 50000.0)

            val afterText = if (scopedAffected.isNotEmpty()) {
                "groups=${updatedGroups.size}, reassigned=${scopedAffected.size} -> $targetCode"
            } else {
                "groups=${updatedGroups.size} (-$cleanCode)"
            }
            val auditEntry = AuditModificationEntry.forMutation(
                category = AuditCategory.STUDY,
                action = AuditAction.DELETE,
                entityType = "StudyCohort",
                entityId = study.id,
                entityLabel = "${study.studyCode} / $cleanCode",
                summary = if (scopedAffected.isNotEmpty()) {
                    "移除实验组「$removedLabel」并将 ${scopedAffected.size} 只动物转入 $targetCode"
                } else {
                    "移除空实验组「$removedLabel」（剩余 ${updatedGroups.size} 组）"
                },
                reason = reason.trim().take(200),
                operatorName = operatorName,
                beforeData = "groups=${study.doseGroupLabels.size}, removed=$removedLabel",
                afterData = afterText,
            )

            val studyRef = userDoc(uid).collection("studies").document(study.id)
            if (scopedAffected.size <= 398) {
                return auditLogManager.commitAuditedBatch(
                    expectedUserId = uid,
                    operationType = OperationType.UPDATE,
                    resourcePath = docPath,
                    entryBuilder = { auditEntry },
                    writeBuilder = { _, batch ->
                        batch.update(
                            studyRef,
                            mapOf(
                                "doseGroupLabels" to updatedGroups,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                        scopedAffected.forEach { animal ->
                            val aRef = userDoc(uid).collection("animals").document(animal.id)
                            batch.update(
                                aRef,
                                mapOf(
                                    "groupCode" to targetCode,
                                    "groupLabel" to targetLabel,
                                    "doseLevelMgKg" to targetDose,
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                )
                            )
                        }
                        Unit
                    },
                )
            }

            val batch = db.batch()
            batch.update(
                studyRef,
                mapOf(
                    "doseGroupLabels" to updatedGroups,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            scopedAffected.take(399).forEach { animal ->
                val aRef = userDoc(uid).collection("animals").document(animal.id)
                batch.update(
                    aRef,
                    mapOf(
                        "groupCode" to targetCode,
                        "groupLabel" to targetLabel,
                        "doseLevelMgKg" to targetDose,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()

            scopedAffected.drop(399).chunked(400).forEach { chunk ->
                val extraBatch = db.batch()
                chunk.forEach { animal ->
                    val aRef = userDoc(uid).collection("animals").document(animal.id)
                    extraBatch.update(
                        aRef,
                        mapOf(
                            "groupCode" to targetCode,
                            "groupLabel" to targetLabel,
                            "doseLevelMgKg" to targetDose,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
                extraBatch.commit().await()
            }

            auditLogManager.recordModification(uid, auditEntry).map { }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun signOffStudy(
        userId: String,
        study: Study,
        lockStudy: Boolean,
        signatureMeaning: String,
        reason: String,
        operatorName: String,
        signedByUsername: String,
    ): Result<Unit> {
        val docPath = "users/$userId/studies/${study.id}"
        return try {
            require(study.id.isNotBlank())
            require(study.parsedStatus != StudyStatus.LOCKED) { "专题已归档锁定" }
            val targetStatus = if (lockStudy) StudyStatus.LOCKED.code else study.status
            val cleanSigner = signedByUsername.trim().take(120).ifBlank { operatorName.take(120) }
            auditLogManager.commitAuditedBatch(
                expectedUserId = userId,
                operationType = OperationType.UPDATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry(
                        category = AuditCategory.E_SIGN,
                        action = AuditAction.E_SIGN,
                        entityType = "Study",
                        entityId = study.id,
                        entityLabel = study.studyCode,
                        summary = if (lockStudy) "电子签名批准并锁定归档专题 ${study.studyCode}" else "电子签名复核专题 ${study.studyCode}",
                        reason = reason.trim().take(200),
                        operatorName = operatorName,
                        signatureMeaning = signatureMeaning,
                        signedByUsername = cleanSigner,
                        beforeData = "qaSigned=${study.qaSigned}, status=${study.status}",
                        afterData = "qaSigned=true, status=$targetStatus, signer=$cleanSigner",
                    )
                },
                writeBuilder = { uid, batch ->
                    batch.update(
                        userDoc(uid).collection("studies").document(study.id),
                        mapOf(
                            "qaSigned" to true,
                            "status" to targetStatus,
                            "signedByUsername" to cleanSigner,
                            "signatureMeaning" to signatureMeaning.trim().take(80),
                            "signedAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    Unit
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun enrollAnimal(
        userId: String,
        animal: AnimalSubject,
        operatorName: String,
    ): Result<String> {
        var docPath = "users/$userId/animals"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(animal.studyId.isNotBlank()) { "必须先关联实验专题" }
            require(animal.animalCode.trim().length in 1..30) { "动物编号需为 1-30 个字符" }
            require(animal.species.trim().length in 1..50) { "物种需为 1-50 个字符" }
            require(animal.strain.trim().length in 1..50) { "品系需为 1-50 个字符" }
            require(animal.birthDate.trim().length in 4..30) { "出生日期格式无效" }
            require(animal.baselineWeightG > 0.0) { "基线体重必须大于 0 g" }
            val resolvedSource = animal.source.trim().ifBlank { "维通利华 Charles River" }
            require(resolvedSource.length in 1..80) { "动物来源需为 1-80 个字符" }
            val preparedAnimal = animal.copy(source = resolvedSource)
            val ref = userDoc(uid).collection("animals").document()
            docPath = ref.path
            auditLogManager.commitAuditedBatch(
                expectedUserId = uid,
                operationType = OperationType.CREATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry.forMutation(
                        category = AuditCategory.ANIMAL,
                        action = AuditAction.CREATE,
                        entityType = "AnimalSubject",
                        entityId = ref.id,
                        entityLabel = "${preparedAnimal.studyCode} / ${preparedAnimal.animalCode}",
                        summary = "录入受试动物 ${preparedAnimal.animalCode} (${preparedAnimal.species} · ${preparedAnimal.strain}, 来源 $resolvedSource, ${preparedAnimal.parsedSex.labelZh}, 健康 ${preparedAnimal.parsedHealthStatus.labelZh}, ${preparedAnimal.groupCode}, 基线 ${preparedAnimal.baselineWeightG}g)",
                        reason = "受试动物信息登记与专题入组分配",
                        operatorName = operatorName,
                        beforeData = "(未建档)",
                        afterData = "ID=${preparedAnimal.animalCode}, Source=$resolvedSource, Sex=${preparedAnimal.parsedSex.code}, Weight=${preparedAnimal.baselineWeightG}g, Health=${preparedAnimal.parsedHealthStatus.code}, Study=${preparedAnimal.studyCode}, Group=${preparedAnimal.groupCode}, Cage=${preparedAnimal.cageId}",
                    )
                },
                writeBuilder = { _, batch ->
                    batch.set(ref, preparedAnimal.toCreateMap())
                    ref.id
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateAnimalStatus(
        userId: String,
        animal: AnimalSubject,
        newStatus: AnimalStatus,
        newCageId: String,
        reason: String,
        operatorName: String,
    ): Result<Unit> {
        val docPath = "users/$userId/animals/${animal.id}"
        return try {
            require(animal.id.isNotBlank())
            require(reason.isNotBlank()) { "变更动物状态需填写 GLP 原因" }
            val cleanCage = newCageId.trim().take(30)
            auditLogManager.commitAuditedBatch(
                expectedUserId = userId,
                operationType = OperationType.UPDATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry.forMutation(
                        category = AuditCategory.ANIMAL,
                        action = AuditAction.STATUS_CHANGE,
                        entityType = "AnimalSubject",
                        entityId = animal.id,
                        entityLabel = "${animal.studyCode} / ${animal.animalCode}",
                        summary = "动物状态更新为 ${newStatus.labelZh}，笼位 $cleanCage",
                        reason = reason.trim().take(200),
                        operatorName = operatorName,
                        beforeData = "status=${animal.status}, cageId=${animal.cageId}",
                        afterData = "status=${newStatus.code}, cageId=$cleanCage",
                    )
                },
                writeBuilder = { uid, batch ->
                    batch.update(
                        userDoc(uid).collection("animals").document(animal.id),
                        mapOf(
                            "status" to newStatus.code,
                            "cageId" to cleanCage,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    Unit
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun assignAnimalGroup(
        userId: String,
        animal: AnimalSubject,
        targetGroupCode: String,
        targetGroupLabel: String,
        targetDoseMgKg: Double,
        newCageId: String,
        reason: String,
        operatorName: String,
    ): Result<Unit> {
        val docPath = "users/$userId/animals/${animal.id}"
        return try {
            require(animal.id.isNotBlank())
            val gCode = targetGroupCode.trim().take(20)
            val gLabel = targetGroupLabel.trim().take(60)
            val cage = newCageId.trim().take(30).ifBlank { animal.cageId.take(30).ifBlank { "RACK-A-01" } }
            val dose = targetDoseMgKg.coerceIn(0.0, 50000.0)
            require(gCode.isNotBlank() && gLabel.isNotBlank()) { "目标实验组不可为空" }
            require(reason.isNotBlank()) { "动物调组分配必须填写 GLP 原因" }

            auditLogManager.commitAuditedBatch(
                expectedUserId = userId,
                operationType = OperationType.UPDATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry.forMutation(
                        category = AuditCategory.ANIMAL,
                        action = AuditAction.UPDATE,
                        entityType = "AnimalSubject",
                        entityId = animal.id,
                        entityLabel = "${animal.studyCode} / ${animal.animalCode}",
                        summary = "动物分组调整：${animal.groupCode} -> $gCode ($gLabel, $dose mg/kg)",
                        reason = reason.trim().take(200),
                        operatorName = operatorName,
                        beforeData = "group=${animal.groupCode} (${animal.doseLevelMgKg}mg/kg), cage=${animal.cageId}",
                        afterData = "group=$gCode (${dose}mg/kg), cage=$cage",
                    )
                },
                writeBuilder = { uid, batch ->
                    batch.update(
                        userDoc(uid).collection("animals").document(animal.id),
                        mapOf(
                            "groupCode" to gCode,
                            "groupLabel" to gLabel,
                            "doseLevelMgKg" to dose,
                            "cageId" to cage,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    Unit
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun batchAssignAnimalGroups(
        userId: String,
        assignments: List<AnimalGroupAssignment>,
        reason: String,
        operatorName: String,
    ): Result<Unit> {
        val basePath = "users/$userId/animals"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(assignments.isNotEmpty()) { "至少需要选择 1 只受试动物" }
            require(reason.isNotBlank()) { "批量分组必须填写 GLP 原因" }

            val first = assignments.first()
            val groupCounts = assignments.groupingBy { it.targetGroupCode }.eachCount()
                .entries.sortedBy { it.key }.joinToString(", ") { "${it.key}:${it.value}" }
            val beforeSummary = assignments.take(6).joinToString(", ") { "${it.animal.animalCode}:${it.animal.groupCode}" }
            val auditEntry = AuditModificationEntry.forMutation(
                category = AuditCategory.ANIMAL,
                action = AuditAction.UPDATE,
                entityType = "AnimalCohort",
                entityId = first.animal.studyId,
                entityLabel = first.animal.studyCode,
                summary = "批量分配 ${assignments.size} 只受试动物至实验组 ($groupCounts)",
                reason = reason.trim().take(200),
                operatorName = operatorName,
                beforeData = "count=${assignments.size} [$beforeSummary]",
                afterData = "groups=($groupCounts)",
            )

            if (assignments.size <= 450) {
                return auditLogManager.commitAuditedBatch(
                    expectedUserId = uid,
                    operationType = OperationType.UPDATE,
                    resourcePath = basePath,
                    entryBuilder = { auditEntry },
                    writeBuilder = { _, batch ->
                        assignments.forEach { item ->
                            val gCode = item.targetGroupCode.trim().take(20)
                            val gLabel = item.targetGroupLabel.trim().take(60)
                            val dose = item.targetDoseMgKg.coerceIn(0.0, 50000.0)
                            val cage = item.targetCageId.trim().take(30).ifBlank { item.animal.cageId.take(30).ifBlank { "RACK-A-01" } }
                            val ref = userDoc(uid).collection("animals").document(item.animal.id)
                            batch.update(
                                ref,
                                mapOf(
                                    "groupCode" to gCode,
                                    "groupLabel" to gLabel,
                                    "doseLevelMgKg" to dose,
                                    "cageId" to cage,
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                )
                            )
                        }
                        Unit
                    },
                )
            }

            assignments.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { item ->
                    val gCode = item.targetGroupCode.trim().take(20)
                    val gLabel = item.targetGroupLabel.trim().take(60)
                    val dose = item.targetDoseMgKg.coerceIn(0.0, 50000.0)
                    val cage = item.targetCageId.trim().take(30).ifBlank { item.animal.cageId.take(30).ifBlank { "RACK-A-01" } }
                    val ref = userDoc(uid).collection("animals").document(item.animal.id)
                    batch.update(
                        ref,
                        mapOf(
                            "groupCode" to gCode,
                            "groupLabel" to gLabel,
                            "doseLevelMgKg" to dose,
                            "cageId" to cage,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
                batch.commit().await()
            }

            auditLogManager.recordModification(uid, auditEntry).map { }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, basePath)
            Result.failure(e)
        }
    }

    override suspend fun recordInLifeData(
        userId: String,
        record: InLifeRecord,
        operatorName: String,
        eSign: ESignSubmissionMetadata?,
    ): Result<String> {
        var docPath = "users/$userId/inLifeRecords"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(record.studyId.isNotBlank() && record.animalId.isNotBlank())
            val signedRecord = if (eSign != null && eSign.isSigned) {
                record.copy(
                    signedByUsername = eSign.signedByUsername.trim().take(120),
                    signatureMeaning = eSign.signatureMeaning.trim().take(80),
                )
            } else {
                record
            }
            val ref = userDoc(uid).collection("inLifeRecords").document()
            docPath = ref.path
            val summaryText = when (record.parsedType) {
                InLifeRecordType.BODY_WEIGHT -> buildString {
                    append("Day ${record.studyDay} 体征采集：体重 ${record.bodyWeightG}g")
                    if (record.foodGivenG > 0.0) {
                        append("，投喂 ${record.foodGivenG}g / 剩料 ${record.foodRemainingG}g / 净摄食 ${String.format(java.util.Locale.US, "%.1f", record.computedFoodConsumedG)}g")
                    } else {
                        append("，剩料 ${record.foodRemainingG}g")
                    }
                    if (record.bodyTempC > 0.0) append("，体温 ${record.bodyTempC}°C")
                }
                InLifeRecordType.CLINICAL_OBS -> "Day ${record.studyDay} 临床观察 [${record.obsCategory}] ${record.obsFinding} (${record.parsedSeverity.labelZh})"
                InLifeRecordType.DOSING -> "Day ${record.studyDay} 给药核对 ${record.doseTargetMgKg}mg/kg (${record.doseVolumeMl}mL ${record.doseRoute})"
                InLifeRecordType.FEEDING -> "Day ${record.studyDay} 笼位喂食：投喂 ${record.foodGivenG}g，剩余 ${record.foodRemainingG}g，净摄食 ${String.format(java.util.Locale.US, "%.1f", record.computedFoodConsumedG)}g"
                InLifeRecordType.TEMPERATURE -> "Day ${record.studyDay} 体温测量：${record.bodyTempC} °C"
                InLifeRecordType.QUARANTINE -> "Day ${record.studyDay} 检疫观察：${record.obsFinding.ifBlank { record.notes }}"
            }

            auditLogManager.commitAuditedBatch(
                expectedUserId = uid,
                operationType = OperationType.CREATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry.forMutation(
                        category = AuditCategory.IN_LIFE,
                        action = AuditAction.CREATE,
                        entityType = "InLifeRecord",
                        entityId = ref.id,
                        entityLabel = "${record.studyCode} / ${record.animalCode} (${record.parsedType.code})",
                        summary = summaryText,
                        reason = "在体实验笼旁采集录入",
                        operatorName = operatorName,
                        beforeData = "(新增在体采集 ${record.parsedType.code})",
                        afterData = signedRecord.clinicalSnapshot(),
                        eSign = eSign,
                    )
                },
                writeBuilder = { _, batch ->
                    batch.set(ref, signedRecord.toCreateMap())
                    if (record.parsedType == InLifeRecordType.BODY_WEIGHT && record.bodyWeightG > 0.0) {
                        batch.update(
                            userDoc(uid).collection("animals").document(record.animalId),
                            mapOf(
                                "latestWeightG" to record.bodyWeightG,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                    ref.id
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateInLifeRecord(
        userId: String,
        existingRecord: InLifeRecord,
        updatedRecord: InLifeRecord,
        reason: String,
        operatorName: String,
        eSign: ESignSubmissionMetadata?,
    ): Result<Unit> {
        val docPath = "users/$userId/inLifeRecords/${existingRecord.id}"
        return try {
            require(existingRecord.id.isNotBlank())
            require(!existingRecord.qaSigned) { "该在体记录已完成电子签名锁定，不可修订" }
            val cleanReason = eSign?.reason?.trim()?.takeIf { it.isNotBlank() } ?: reason.trim()
            require(cleanReason.isNotBlank()) { "修改临床数据必须填写 GLP 变更原因" }

            val safeDay = updatedRecord.studyDay.coerceIn(-30L, 1095L)
            val safeWeight = updatedRecord.bodyWeightG.coerceIn(0.0, 100000.0)
            val safeTemp = updatedRecord.bodyTempC.coerceIn(0.0, 50.0)
            val safeGiven = updatedRecord.foodGivenG.coerceIn(0.0, 50000.0)
            val safeRem = updatedRecord.foodRemainingG.coerceIn(0.0, 50000.0)
            val safeTargetDose = updatedRecord.doseTargetMgKg.coerceIn(0.0, 50000.0)
            val safeVol = updatedRecord.doseVolumeMl.coerceIn(0.0, 5000.0)

            val updates = buildMap<String, Any> {
                put("studyDay", safeDay)
                put("bodyWeightG", safeWeight)
                put("bodyTempC", safeTemp)
                put("foodGivenG", safeGiven)
                put("foodRemainingG", safeRem)
                put("obsCategory", updatedRecord.obsCategory.take(60))
                put("obsFinding", updatedRecord.obsFinding.take(120))
                put("obsSeverity", updatedRecord.parsedSeverity.code)
                put("doseTargetMgKg", safeTargetDose)
                put("doseVolumeMl", safeVol)
                put("doseRoute", updatedRecord.doseRoute.take(30))
                put("testArticleLot", updatedRecord.testArticleLot.take(50))
                put("notes", updatedRecord.notes.take(300))
                if (eSign != null && eSign.isSigned) {
                    put("signedByUsername", eSign.signedByUsername.trim().take(120))
                    put("signatureMeaning", eSign.signatureMeaning.trim().take(80))
                    put("signedAt", FieldValue.serverTimestamp())
                }
                put("updatedAt", FieldValue.serverTimestamp())
            }

            val normalizedAfter = existingRecord.copy(
                studyDay = safeDay,
                bodyWeightG = safeWeight,
                bodyTempC = safeTemp,
                foodGivenG = safeGiven,
                foodRemainingG = safeRem,
                obsCategory = updatedRecord.obsCategory.take(60),
                obsFinding = updatedRecord.obsFinding.take(120),
                obsSeverity = updatedRecord.parsedSeverity.code,
                doseTargetMgKg = safeTargetDose,
                doseVolumeMl = safeVol,
                doseRoute = updatedRecord.doseRoute.take(30),
                testArticleLot = updatedRecord.testArticleLot.take(50),
                notes = updatedRecord.notes.take(300),
            )
            val summaryText = when (existingRecord.parsedType) {
                InLifeRecordType.BODY_WEIGHT -> "修订体重数据：${existingRecord.bodyWeightG}g -> ${safeWeight}g (Day $safeDay)"
                InLifeRecordType.FEEDING -> "修订摄食量：投喂 ${safeGiven}g / 剩料 ${safeRem}g / 净摄食 ${String.format(java.util.Locale.US, "%.1f", normalizedAfter.computedFoodConsumedG)}g"
                InLifeRecordType.DOSING -> "修订给药数据：${safeTargetDose}mg/kg · ${safeVol}mL (${normalizedAfter.doseRoute})"
                InLifeRecordType.TEMPERATURE -> "修订体温：${existingRecord.bodyTempC}°C -> ${safeTemp}°C"
                else -> "修订在体记录 (${existingRecord.parsedType.labelZh} Day $safeDay)"
            }

            auditLogManager.commitAuditedBatch(
                expectedUserId = userId,
                operationType = OperationType.UPDATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry.forMutation(
                        category = AuditCategory.IN_LIFE,
                        action = AuditAction.UPDATE,
                        entityType = "InLifeRecord",
                        entityId = existingRecord.id,
                        entityLabel = "${existingRecord.studyCode} / ${existingRecord.animalCode} (${existingRecord.parsedType.code})",
                        summary = summaryText,
                        reason = cleanReason.take(200),
                        operatorName = operatorName,
                        beforeData = existingRecord.clinicalSnapshot(),
                        afterData = normalizedAfter.clinicalSnapshot(),
                        eSign = eSign,
                    )
                },
                writeBuilder = { uid, batch ->
                    batch.update(
                        userDoc(uid).collection("inLifeRecords").document(existingRecord.id),
                        updates,
                    )
                    if (existingRecord.parsedType == InLifeRecordType.BODY_WEIGHT && safeWeight > 0.0) {
                        batch.update(
                            userDoc(uid).collection("animals").document(existingRecord.animalId),
                            mapOf(
                                "latestWeightG" to safeWeight,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                    Unit
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun signOffInLifeRecord(
        userId: String,
        record: InLifeRecord,
        signatureMeaning: String,
        reason: String,
        operatorName: String,
        signedByUsername: String,
    ): Result<Unit> {
        val docPath = "users/$userId/inLifeRecords/${record.id}"
        return try {
            require(!record.qaSigned) { "该在体记录已完成电子签名锁定" }
            val cleanSigner = signedByUsername.trim().take(120).ifBlank { operatorName.take(120) }
            auditLogManager.commitAuditedBatch(
                expectedUserId = userId,
                operationType = OperationType.UPDATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry(
                        category = AuditCategory.E_SIGN,
                        action = AuditAction.E_SIGN,
                        entityType = "InLifeRecord",
                        entityId = record.id,
                        entityLabel = "${record.studyCode} / ${record.animalCode} (Day ${record.studyDay})",
                        summary = "电子签名核准在体记录 (${record.parsedType.labelZh})",
                        reason = reason.trim().take(200),
                        operatorName = operatorName,
                        signatureMeaning = signatureMeaning,
                        signedByUsername = cleanSigner,
                        beforeData = "qaSigned=false, ${record.parsedType.code} D${record.studyDay}",
                        afterData = "qaSigned=true, signer=$cleanSigner",
                    )
                },
                writeBuilder = { uid, batch ->
                    batch.update(
                        userDoc(uid).collection("inLifeRecords").document(record.id),
                        mapOf(
                            "qaSigned" to true,
                            "signedByUsername" to cleanSigner,
                            "signatureMeaning" to signatureMeaning.trim().take(80),
                            "signedAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    Unit
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun createClinPathSample(
        userId: String,
        sample: ClinPathSample,
        operatorName: String,
        eSign: ESignSubmissionMetadata?,
    ): Result<String> {
        var docPath = "users/$userId/clinPathSamples"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(sample.studyId.isNotBlank()) { "临检数据必须关联有效实验专题 (studyId)" }
            require(sample.animalId.isNotBlank() && sample.animalCode.isNotBlank()) { "临检数据必须关联特定受试动物 ID (animalId)" }
            require(sample.sampleCode.trim().length in 2..40) { "样本编号需为 2-40 个字符" }
            require(sample.matrix.trim().length in 1..40) { "样本基质需为 1-40 个字符" }
            require(sample.studyDay in -30L..1095L) { "实验天数需在 -30 至 1095 天之间" }
            require(sample.wbc in 0.0..500.0 && sample.rbc in 0.0..50.0 && sample.hgb in 0.0..400.0 && sample.plt in 0.0..5000.0) {
                "血液学指标数值超出合规校验范围"
            }
            require(sample.alt in 0.0..10000.0 && sample.ast in 0.0..10000.0 && sample.bun in 0.0..500.0 && sample.crea in 0.0..5000.0) {
                "血液生化指标数值超出合规校验范围"
            }
            val signedSample = if (eSign != null && eSign.isSigned) {
                sample.copy(
                    signedByUsername = eSign.signedByUsername.trim().take(120),
                    signatureMeaning = eSign.signatureMeaning.trim().take(80),
                )
            } else {
                sample
            }
            val ref = userDoc(uid).collection("clinPathSamples").document()
            docPath = ref.path
            auditLogManager.commitAuditedBatch(
                expectedUserId = uid,
                operationType = OperationType.CREATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry.forMutation(
                        category = AuditCategory.CLINPATH,
                        action = AuditAction.CREATE,
                        entityType = "ClinPathSample",
                        entityId = ref.id,
                        entityLabel = "${sample.sampleCode} (${sample.animalCode})",
                        summary = "登记${sample.parsedPanel.labelZh}样本 (${sample.matrix}, Day ${sample.studyDay}, 动物ID ${sample.animalCode})",
                        reason = "临床病理样本接收与检测",
                        operatorName = operatorName,
                        beforeData = "(新样本录入)",
                        afterData = "AnimalID=${sample.animalId} (${sample.animalCode}) | ${sample.metricsSnapshot()}".take(600),
                        eSign = eSign,
                    )
                },
                writeBuilder = { _, batch ->
                    batch.set(ref, signedSample.toCreateMap())
                    ref.id
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateClinPathSample(
        userId: String,
        existingSample: ClinPathSample,
        updatedSample: ClinPathSample,
        reason: String,
        operatorName: String,
        eSign: ESignSubmissionMetadata?,
    ): Result<Unit> {
        val docPath = "users/$userId/clinPathSamples/${existingSample.id}"
        return try {
            require(existingSample.id.isNotBlank())
            require(!existingSample.qaSigned) { "该临检报告已完成电子签名锁定，不可修改" }
            require(reason.trim().isNotBlank()) { "修改临床病理数据必须填写 GLP 变更原因" }

            val updates = buildMap<String, Any> {
                put("matrix", updatedSample.matrix.trim().take(40))
                put("panel", updatedSample.parsedPanel.code)
                put("studyDay", updatedSample.studyDay.coerceIn(-30L, 1095L))
                put("status", updatedSample.parsedStatus.code)
                put("wbc", updatedSample.wbc.coerceIn(0.0, 500.0))
                put("rbc", updatedSample.rbc.coerceIn(0.0, 50.0))
                put("hgb", updatedSample.hgb.coerceIn(0.0, 400.0))
                put("plt", updatedSample.plt.coerceIn(0.0, 5000.0))
                put("alt", updatedSample.alt.coerceIn(0.0, 10000.0))
                put("ast", updatedSample.ast.coerceIn(0.0, 10000.0))
                put("bun", updatedSample.bun.coerceIn(0.0, 500.0))
                put("crea", updatedSample.crea.coerceIn(0.0, 5000.0))
                put("abnormalFlags", updatedSample.abnormalFlags.take(120))
                put("notes", updatedSample.notes.take(300))
                if (eSign != null && eSign.isSigned) {
                    put("signedByUsername", eSign.signedByUsername.trim().take(120))
                    put("signatureMeaning", eSign.signatureMeaning.trim().take(80))
                    put("signedAt", FieldValue.serverTimestamp())
                }
                put("updatedAt", FieldValue.serverTimestamp())
            }

            auditLogManager.commitAuditedBatch(
                expectedUserId = userId,
                operationType = OperationType.UPDATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry.forMutation(
                        category = AuditCategory.CLINPATH,
                        action = AuditAction.UPDATE,
                        entityType = "ClinPathSample",
                        entityId = existingSample.id,
                        entityLabel = "${existingSample.sampleCode} (${existingSample.animalCode})",
                        summary = "修改临检样本 ${existingSample.sampleCode} (${updatedSample.parsedPanel.labelZh}, Day ${updatedSample.studyDay})",
                        reason = reason.trim().take(200),
                        operatorName = operatorName,
                        beforeData = existingSample.metricsSnapshot(),
                        afterData = updatedSample.metricsSnapshot(),
                        eSign = eSign,
                    )
                },
                writeBuilder = { uid, batch ->
                    batch.update(
                        userDoc(uid).collection("clinPathSamples").document(existingSample.id),
                        updates,
                    )
                    Unit
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun signOffClinPathSample(
        userId: String,
        sample: ClinPathSample,
        signatureMeaning: String,
        reason: String,
        operatorName: String,
        signedByUsername: String,
    ): Result<Unit> {
        val docPath = "users/$userId/clinPathSamples/${sample.id}"
        return try {
            require(!sample.qaSigned) { "该临检样本已复核签名" }
            val cleanSigner = signedByUsername.trim().take(120).ifBlank { operatorName.take(120) }
            auditLogManager.commitAuditedBatch(
                expectedUserId = userId,
                operationType = OperationType.UPDATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry(
                        category = AuditCategory.E_SIGN,
                        action = AuditAction.E_SIGN,
                        entityType = "ClinPathSample",
                        entityId = sample.id,
                        entityLabel = sample.sampleCode,
                        summary = "电子签名复核临床病理报告 ${sample.sampleCode} (${sample.parsedPanel.labelZh})",
                        reason = reason.trim().take(200),
                        operatorName = operatorName,
                        signatureMeaning = signatureMeaning,
                        signedByUsername = cleanSigner,
                        beforeData = "qaSigned=false, ${sample.metricsSnapshot().take(250)}",
                        afterData = "qaSigned=true, status=VERIFIED, signer=$cleanSigner",
                    )
                },
                writeBuilder = { uid, batch ->
                    batch.update(
                        userDoc(uid).collection("clinPathSamples").document(sample.id),
                        mapOf(
                            "qaSigned" to true,
                            "status" to ClinPathStatus.VERIFIED.code,
                            "signedByUsername" to cleanSigner,
                            "signatureMeaning" to signatureMeaning.trim().take(80),
                            "signedAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    Unit
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun createTestArticle(
        userId: String,
        article: TestArticle,
        operatorName: String,
    ): Result<String> {
        var docPath = "users/$userId/testArticles"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(article.compoundCode.trim().length >= 2) { "化合物编号不可为空" }
            require(article.lotNumber.trim().length >= 2) { "批号不可为空" }
            val ref = userDoc(uid).collection("testArticles").document()
            docPath = ref.path
            auditLogManager.commitAuditedBatch(
                expectedUserId = uid,
                operationType = OperationType.CREATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry.forMutation(
                        category = AuditCategory.TEST_ARTICLE,
                        action = AuditAction.CREATE,
                        entityType = "TestArticle",
                        entityId = ref.id,
                        entityLabel = "${article.compoundCode} / ${article.lotNumber}",
                        summary = "供试品入库 ${article.name} (${article.balanceQty}${article.unit}, 纯度 ${article.purityPct}%)",
                        reason = "供试品库房验收入库",
                        operatorName = operatorName,
                        beforeData = "(新批号入库)",
                        afterData = "${article.compoundCode} | ${article.lotNumber} | ${article.balanceQty}${article.unit} | COA=${article.parsedCoaStatus.code}",
                    )
                },
                writeBuilder = { _, batch ->
                    batch.set(ref, article.toCreateMap())
                    ref.id
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun dispenseTestArticle(
        userId: String,
        article: TestArticle,
        dispenseQty: Double,
        reason: String,
        operatorName: String,
        eSign: ESignSubmissionMetadata?,
    ): Result<Unit> {
        val docPath = "users/$userId/testArticles/${article.id}"
        return try {
            require(dispenseQty > 0.0 && dispenseQty <= article.balanceQty) { "领用数量必须大于 0 且不超过当前余量 (${article.balanceQty} ${article.unit})" }
            val cleanReason = eSign?.reason?.trim()?.takeIf { it.isNotBlank() } ?: reason.trim()
            require(cleanReason.isNotBlank()) { "供试品领用必须填写用途或关联专题" }
            val newBalance = ((article.balanceQty - dispenseQty) * 100.0).toLong() / 100.0
            val updatedNotes = "最近领用 ${dispenseQty}${article.unit}: $cleanReason".take(300)
            auditLogManager.commitAuditedBatch(
                expectedUserId = userId,
                operationType = OperationType.UPDATE,
                resourcePath = docPath,
                entryBuilder = {
                    AuditModificationEntry.forMutation(
                        category = AuditCategory.TEST_ARTICLE,
                        action = AuditAction.DISPENSE,
                        entityType = "TestArticle",
                        entityId = article.id,
                        entityLabel = "${article.compoundCode} / ${article.lotNumber}",
                        summary = "领用供试品 ${dispenseQty}${article.unit}，剩余 ${newBalance}${article.unit}",
                        reason = cleanReason.take(200),
                        operatorName = operatorName,
                        beforeData = "balance=${article.balanceQty}${article.unit}",
                        afterData = "balance=${newBalance}${article.unit} (-$dispenseQty${article.unit})",
                        eSign = eSign,
                    )
                },
                writeBuilder = { uid, batch ->
                    batch.update(
                        userDoc(uid).collection("testArticles").document(article.id),
                        mapOf(
                            "balanceQty" to newBalance,
                            "notes" to updatedNotes,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    Unit
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun seedStandardGlpDemoStudy(
        userId: String,
        operatorName: String,
    ): Result<Unit> {
        val basePath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)

            // 1. Create Primary GLP Toxicology Study first (required by exists() rules on children)
            val studyRef = userDoc(uid).collection("studies").document()
            val studyCode = "GLP-TOX-2026-001"
            val study = Study(
                studyCode = studyCode,
                title = "PC-2026-A SD大鼠28天重复灌胃给药毒性及4周恢复期试验",
                studyType = StudyType.TOX.code,
                species = "SD大鼠",
                strain = "SPF级 Sprague-Dawley",
                glpStatus = GlpStatus.GLP.code,
                studyDirector = operatorName,
                status = StudyStatus.IN_LIFE.code,
                startDate = "2026-10-20",
                durationDays = 28L,
                doseGroupLabels = listOf(
                    "G1: 溶媒对照组 (0 mg/kg)",
                    "G2: 低剂量组 (15 mg/kg)",
                    "G3: 中剂量组 (45 mg/kg)",
                    "G4: 高剂量组 (150 mg/kg)",
                ),
                qaSigned = false,
            )
            studyRef.set(study.toCreateMap()).await()

            // Create secondary PK study
            val pkStudyRef = userDoc(uid).collection("studies").document()
            val pkStudy = Study(
                studyCode = "PK-DOG-2026-008",
                title = "PC-2026-A 比格犬单次静脉与口服生物利用度(TK/PK)研究",
                studyType = StudyType.PK.code,
                species = "比格犬",
                strain = "常规级 Beagle",
                glpStatus = GlpStatus.NON_GLP.code,
                studyDirector = operatorName,
                status = StudyStatus.PROTOCOL.code,
                startDate = "2026-11-20",
                durationDays = 14L,
                doseGroupLabels = listOf(
                    "G1: 静注组 (5 mg/kg IV)",
                    "G2: 灌胃组 (20 mg/kg PO)",
                ),
                qaSigned = false,
            )
            pkStudyRef.set(pkStudy.toCreateMap()).await()

            // 2. Enroll 8 Animals across 4 Dose Groups in studyRef
            data class SeedAnimalSpec(
                val code: String,
                val sex: AnimalSex,
                val groupCode: String,
                val groupLabel: String,
                val dose: Double,
                val cage: String,
                val baseW: Double,
                val latestW: Double,
            )

            val specs = listOf(
                SeedAnimalSpec("1001M", AnimalSex.M, "G1", "G1: 溶媒对照组 (0 mg/kg)", 0.0, "RACK-A-01", 214.0, 268.5),
                SeedAnimalSpec("1501F", AnimalSex.F, "G1", "G1: 溶媒对照组 (0 mg/kg)", 0.0, "RACK-A-02", 188.0, 224.2),
                SeedAnimalSpec("2001M", AnimalSex.M, "G2", "G2: 低剂量组 (15 mg/kg)", 15.0, "RACK-B-01", 218.5, 262.0),
                SeedAnimalSpec("2501F", AnimalSex.F, "G2", "G2: 低剂量组 (15 mg/kg)", 15.0, "RACK-B-02", 190.2, 220.6),
                SeedAnimalSpec("3001M", AnimalSex.M, "G3", "G3: 中剂量组 (45 mg/kg)", 45.0, "RACK-C-01", 216.0, 241.8),
                SeedAnimalSpec("3501F", AnimalSex.F, "G3", "G3: 中剂量组 (45 mg/kg)", 45.0, "RACK-C-02", 189.4, 206.5),
                SeedAnimalSpec("4001M", AnimalSex.M, "G4", "G4: 高剂量组 (150 mg/kg)", 150.0, "RACK-D-01", 220.0, 194.2),
                SeedAnimalSpec("4501F", AnimalSex.F, "G4", "G4: 高剂量组 (150 mg/kg)", 150.0, "RACK-D-02", 192.0, 181.4),
            )

            val createdAnimals = mutableListOf<Pair<String, SeedAnimalSpec>>()
            for ((idx, s) in specs.withIndex()) {
                val aRef = userDoc(uid).collection("animals").document()
                val birthDayOffset = 22 + (idx % 5)
                val animal = AnimalSubject(
                    studyId = studyRef.id,
                    studyCode = studyCode,
                    animalCode = s.code,
                    species = "SD大鼠",
                    strain = "SPF级 Sprague-Dawley",
                    sex = s.sex.code,
                    birthDate = "2026-08-$birthDayOffset",
                    groupCode = s.groupCode,
                    groupLabel = s.groupLabel,
                    doseLevelMgKg = s.dose,
                    cageId = s.cage,
                    rfidTag = "RFID-2026-${101 + idx}",
                    baselineWeightG = s.baseW,
                    latestWeightG = s.latestW,
                    status = AnimalStatus.ACTIVE.code,
                )
                aRef.set(animal.toCreateMap()).await()
                createdAnimals.add(aRef.id to s)
            }

            // 3. Longitudinal Body Weights & Food Consumption (Day 1, Day 7, Day 14, Day 21) across G1..G4
            val dayFactors = listOf(1L to 0.0, 7L to 0.35, 14L to 0.68, 21L to 1.0)
            val seedBatch = db.batch()
            for ((animalId, s) in createdAnimals) {
                for ((day, ratio) in dayFactors) {
                    val w = ((s.baseW + (s.latestW - s.baseW) * ratio) * 10.0).toLong() / 10.0
                    val givenG = 45.0
                    val baseRemG = when (s.groupCode) {
                        "G1" -> if (s.sex == AnimalSex.M) 20.0 - ratio * 2.5 else 22.0 - ratio * 2.0
                        "G2" -> if (s.sex == AnimalSex.M) 20.5 - ratio * 1.8 else 22.8 - ratio * 1.5
                        "G3" -> if (s.sex == AnimalSex.M) 22.0 + ratio * 2.5 else 24.0 + ratio * 2.2
                        else -> if (s.sex == AnimalSex.M) 25.5 + ratio * 7.0 else 26.8 + ratio * 6.5
                    }
                    val remG = (baseRemG * 10.0).toLong() / 10.0
                    val bwRef = userDoc(uid).collection("inLifeRecords").document()
                    seedBatch.set(
                        bwRef,
                        InLifeRecord(
                            studyId = studyRef.id,
                            studyCode = studyCode,
                            animalId = animalId,
                            animalCode = s.code,
                            groupCode = s.groupCode,
                            recordType = InLifeRecordType.BODY_WEIGHT.code,
                            studyDay = day,
                            bodyWeightG = w,
                            foodGivenG = givenG,
                            foodRemainingG = remG,
                            notes = if (s.groupCode == "G4" && day == 21L) "高剂量组体重增重减缓（>10%差异）" else "Day $day 称重采集完成",
                            operatorName = operatorName,
                            qaSigned = day <= 7L,
                        ).toCreateMap()
                    )
                    val feedRef = userDoc(uid).collection("inLifeRecords").document()
                    seedBatch.set(
                        feedRef,
                        InLifeRecord(
                            studyId = studyRef.id,
                            studyCode = studyCode,
                            animalId = animalId,
                            animalCode = s.code,
                            groupCode = s.groupCode,
                            recordType = InLifeRecordType.FEEDING.code,
                            studyDay = day,
                            foodGivenG = givenG,
                            foodRemainingG = remG,
                            notes = "Day $day 笼位投喂 ${givenG}g，剩料 ${remG}g",
                            operatorName = operatorName,
                            qaSigned = day <= 7L,
                        ).toCreateMap()
                    )
                }
            }
            seedBatch.commit().await()

            // Clinical Observation & Dosing records
            val highMale = createdAnimals[6]
            userDoc(uid).collection("inLifeRecords").document().set(
                InLifeRecord(
                    studyId = studyRef.id,
                    studyCode = studyCode,
                    animalId = highMale.first,
                    animalCode = highMale.second.code,
                    groupCode = "G4",
                    recordType = InLifeRecordType.CLINICAL_OBS.code,
                    studyDay = 21L,
                    obsCategory = "皮肤被毛与精神状态",
                    obsFinding = "轻微竖毛、活动度略降",
                    obsSeverity = ObsSeverity.MODERATE.code,
                    notes = "给药后 2h 笼旁详细临床观察记录",
                    operatorName = operatorName,
                    qaSigned = false,
                ).toCreateMap()
            ).await()

            userDoc(uid).collection("inLifeRecords").document().set(
                InLifeRecord(
                    studyId = studyRef.id,
                    studyCode = studyCode,
                    animalId = highMale.first,
                    animalCode = highMale.second.code,
                    groupCode = "G4",
                    recordType = InLifeRecordType.DOSING.code,
                    studyDay = 21L,
                    doseTargetMgKg = 150.0,
                    doseVolumeMl = 1.94,
                    doseRoute = "PO 经口灌胃",
                    testArticleLot = "LOT-20261015",
                    notes = "按今日体重 194.2g、10 mL/kg 配制浓度给药",
                    operatorName = operatorName,
                    qaSigned = true,
                ).toCreateMap()
            ).await()

            // 4. ClinPath Samples (Multi-day Hematology & Biochemistry across G1..G4 for Analytics & Export)
            val seedClinPathSpecs = listOf(
                Triple(createdAnimals[0], 1L, doubleArrayOf(7.8, 7.6, 148.0, 910.0, 34.0, 86.0, 5.4, 38.0)),
                Triple(createdAnimals[0], 7L, doubleArrayOf(8.1, 7.7, 150.0, 915.0, 36.0, 89.0, 5.7, 40.0)),
                Triple(createdAnimals[0], 14L, doubleArrayOf(8.4, 7.9, 152.0, 920.0, 38.0, 92.0, 6.1, 42.0)),
                Triple(createdAnimals[0], 28L, doubleArrayOf(8.0, 7.8, 151.0, 905.0, 35.0, 88.0, 5.9, 41.0)),
                Triple(createdAnimals[2], 14L, doubleArrayOf(8.9, 7.7, 149.0, 895.0, 44.0, 102.0, 6.3, 44.0)),
                Triple(createdAnimals[4], 14L, doubleArrayOf(11.4, 7.4, 141.0, 840.0, 68.0, 138.0, 7.2, 51.0)),
                Triple(createdAnimals[6], 1L, doubleArrayOf(8.2, 7.5, 146.0, 880.0, 36.0, 88.0, 5.8, 40.0)),
                Triple(createdAnimals[6], 7L, doubleArrayOf(12.6, 7.2, 138.0, 840.0, 84.0, 174.0, 7.1, 49.0)),
                Triple(createdAnimals[6], 14L, doubleArrayOf(16.8, 6.9, 129.0, 790.0, 138.5, 246.0, 8.4, 58.0)),
                Triple(createdAnimals[6], 28L, doubleArrayOf(18.6, 6.5, 116.0, 745.0, 162.0, 286.0, 10.6, 68.0)),
                Triple(createdAnimals[7], 28L, doubleArrayOf(17.4, 6.6, 118.0, 760.0, 156.0, 278.0, 10.2, 66.0)),
            )
            seedClinPathSpecs.forEachIndexed { i, (anPair, day, v) ->
                val flags = ClinPathRefRanges.computeAbnormalFlags(
                    wbc = v[0], rbc = v[1], hgb = v[2], plt = v[3],
                    alt = v[4], ast = v[5], bun = v[6], crea = v[7],
                )
                val signed = i < 4
                userDoc(uid).collection("clinPathSamples").document().set(
                    ClinPathSample(
                        studyId = studyRef.id,
                        studyCode = studyCode,
                        animalId = anPair.first,
                        animalCode = anPair.second.code,
                        sampleCode = "CP-2026-${anPair.second.code}-D$day",
                        matrix = "Whole Blood / Serum",
                        panel = if (i % 2 == 0) ClinPathPanel.HEMATOLOGY.code else ClinPathPanel.BIOCHEMISTRY.code,
                        studyDay = day,
                        status = if (signed) ClinPathStatus.VERIFIED.code else ClinPathStatus.IN_ANALYSIS.code,
                        wbc = v[0],
                        rbc = v[1],
                        hgb = v[2],
                        plt = v[3],
                        alt = v[4],
                        ast = v[5],
                        bun = v[6],
                        crea = v[7],
                        abnormalFlags = flags,
                        notes = if (flags.isNotBlank()) "高剂量组提示性异常：$flags" else "血液学与生化检测在历史对照范围内",
                        qaSigned = signed,
                    ).toCreateMap()
                ).await()
            }

            // 5. Test Articles
            userDoc(uid).collection("testArticles").document().set(
                TestArticle(
                    compoundCode = "PC-2026-A",
                    name = "候选创新小分子原料药 PC-2026-A",
                    lotNumber = "LOT-20261015",
                    purityPct = 99.4,
                    storageCondition = "2-8°C 避光干燥",
                    balanceQty = 412.5,
                    unit = "g",
                    expiryDate = "2028-10-14",
                    coaStatus = CoaStatus.APPROVED.code,
                    notes = "支持 GLP 28天大鼠毒理专题给药配制",
                ).toCreateMap()
            ).await()

            userDoc(uid).collection("testArticles").document().set(
                TestArticle(
                    compoundCode = "VEH-CMC05",
                    name = "0.5% 羧甲基纤维素钠 (CMC-Na) 溶媒",
                    lotNumber = "VEH-20261001",
                    purityPct = 100.0,
                    storageCondition = "15-25°C 室温",
                    balanceQty = 2500.0,
                    unit = "mL",
                    expiryDate = "2027-04-01",
                    coaStatus = CoaStatus.APPROVED.code,
                    notes = "对照组与供试品混悬液配制溶媒",
                ).toCreateMap()
            ).await()

            // 6. Audit Log entry via AuditLogManager
            auditLogManager.recordCreate(
                expectedUserId = uid,
                category = AuditCategory.STUDY,
                entityType = "Study",
                entityId = studyRef.id,
                entityLabel = studyCode,
                summary = "初始化标准 GLP 毒理示范专题 ($studyCode) 及 8 只受试动物全流程数据集",
                reason = "GLP 示范专题数据建库初始化",
                operatorName = operatorName,
                beforeData = "(空工作区)",
                afterData = "$studyCode | 8 Animals (G1-G4) | 7 ClinPath Samples",
            ).getOrThrow()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, basePath)
            Result.failure(e)
        }
    }
}
