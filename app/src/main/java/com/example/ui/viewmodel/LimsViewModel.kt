package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AnimalGroupAssignment
import com.example.data.model.AnimalHealthStatus
import com.example.data.model.AnimalSex
import com.example.data.model.AnimalStatus
import com.example.data.model.AnimalSubject
import com.example.data.model.AuditLog
import com.example.data.model.ClinPathPanel
import com.example.data.model.ClinPathRefRanges
import com.example.data.model.ClinPathSample
import com.example.data.model.ClinPathStatus
import com.example.data.model.CoaStatus
import com.example.data.model.CohortGroupHelper
import com.example.data.model.ESignErrorCode
import com.example.data.model.ESignSubmissionMetadata
import com.example.data.model.ESignVerifyResult
import com.example.data.model.GlpESignCredentialHelper
import com.example.data.model.GlpStatus
import com.example.data.model.InLifeRecord
import com.example.data.model.InLifeRecordType
import com.example.data.model.LabProfile
import com.example.data.model.ObsSeverity
import com.example.data.model.OrgMember
import com.example.data.model.OrgMemberStatus
import com.example.data.model.OrgMembershipSummary
import com.example.data.model.OrgPermission
import com.example.data.model.OrgPlanTier
import com.example.data.model.OrgRole
import com.example.data.model.Organization
import com.example.data.model.Study
import com.example.data.model.StudyOverviewHelper
import com.example.data.model.StudyOverviewSummary
import com.example.data.model.StudyStatus
import com.example.data.model.StudyType
import com.example.data.model.TestArticle
import com.example.data.repository.LimsDataSource
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class LimsDashboardMetrics(
    val activeStudies: Int = 0,
    val totalStudies: Int = 0,
    val activeAnimals: Int = 0,
    val totalAnimals: Int = 0,
    val pendingSignOffs: Int = 0,
    val alertCount: Int = 0,
    val lowStockArticles: Int = 0,
)

class LimsViewModel(
    private val repository: LimsDataSource,
    val currentUserId: String,
    private val authDisplayName: String,
    private val authEmail: String,
    val isDemoMode: Boolean = (currentUserId == "demo_local_user"),
) : ViewModel() {

    private companion object {
        const val TAG = "LimsVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    private val _selectedStudyId = MutableStateFlow<String?>(null)
    val selectedStudyId: StateFlow<String?> = _selectedStudyId.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                userId = currentUserId,
                displayName = authDisplayName,
                email = authEmail,
            )
        }
    }

    private fun <T> Flow<T>.toUiState(errorLabel: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "$errorLabel failed", rootError)
                emit(UiState.Error(rootError.message ?: errorLabel))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading,
            )

    val profileState: StateFlow<UiState<LabProfile?>> =
        repository.observeProfile(currentUserId).toUiState("加载实验员档案失败")

    val studiesState: StateFlow<UiState<List<Study>>> =
        repository.observeStudies(currentUserId).toUiState("加载专题列表失败")

    val animalsState: StateFlow<UiState<List<AnimalSubject>>> =
        repository.observeAnimals(currentUserId).toUiState("加载受试动物失败")

    val inLifeState: StateFlow<UiState<List<InLifeRecord>>> =
        repository.observeInLifeRecords(currentUserId).toUiState("加载在体记录失败")

    val clinPathState: StateFlow<UiState<List<ClinPathSample>>> =
        repository.observeClinPathSamples(currentUserId).toUiState("加载临检样本失败")

    val testArticlesState: StateFlow<UiState<List<TestArticle>>> =
        repository.observeTestArticles(currentUserId).toUiState("加载供试品库房失败")

    val auditLogsState: StateFlow<UiState<List<AuditLog>>> =
        repository.observeAuditLogs(currentUserId).toUiState("加载审计追踪失败")

    val orgMembershipsState: StateFlow<UiState<List<OrgMembershipSummary>>> =
        repository.observeUserOrgMemberships(currentUserId).toUiState("加载所属组织列表失败")

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeOrganizationState: StateFlow<UiState<Organization?>> =
        profileState
            .map { (it as? UiState.Success)?.data?.activeOrgId.orEmpty() }
            .distinctUntilChanged()
            .flatMapLatest { orgId ->
                if (orgId.isBlank()) flowOf(null) else repository.observeOrganization(orgId)
            }
            .toUiState("加载当前组织详情失败")

    @OptIn(ExperimentalCoroutinesApi::class)
    val orgMembersState: StateFlow<UiState<List<OrgMember>>> =
        profileState
            .map { (it as? UiState.Success)?.data?.activeOrgId.orEmpty() }
            .distinctUntilChanged()
            .flatMapLatest { orgId ->
                if (orgId.isBlank()) flowOf(emptyList()) else repository.observeOrgMembers(orgId)
            }
            .toUiState("加载组织成员与角色列表失败")

    val activeOrgRole: StateFlow<OrgRole> =
        combine(profileState, orgMembersState) { profileUi, membersUi ->
            val profile = (profileUi as? UiState.Success)?.data
            val members = (membersUi as? UiState.Success)?.data.orEmpty()
            val memberEntry = members.firstOrNull { it.userId == currentUserId || it.id == currentUserId }
            memberEntry?.parsedRole ?: profile?.parsedOrgRole ?: OrgRole.ORG_OWNER
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = OrgRole.ORG_OWNER,
        )

    fun hasPermission(permission: OrgPermission): Boolean =
        activeOrgRole.value.hasPermission(permission)

    val metrics: StateFlow<LimsDashboardMetrics> = combine(
        studiesState,
        animalsState,
        inLifeState,
        clinPathState,
        testArticlesState,
    ) { studiesUi, animalsUi, inLifeUi, clinPathUi, taUi ->
        val studies = (studiesUi as? UiState.Success)?.data.orEmpty()
        val animals = (animalsUi as? UiState.Success)?.data.orEmpty()
        val inLife = (inLifeUi as? UiState.Success)?.data.orEmpty()
        val clinPath = (clinPathUi as? UiState.Success)?.data.orEmpty()
        val tas = (taUi as? UiState.Success)?.data.orEmpty()

        val activeStudies = studies.count { it.parsedStatus == StudyStatus.IN_LIFE || it.parsedStatus == StudyStatus.PROTOCOL }
        val activeAnimals = animals.count { it.parsedStatus == AnimalStatus.ACTIVE || it.parsedStatus == AnimalStatus.RECOVERY }
        val pendingSignOffs = studies.count { !it.qaSigned && it.parsedStatus != StudyStatus.LOCKED } +
            inLife.count { !it.qaSigned } +
            clinPath.count { !it.qaSigned }

        val weightLossAlerts = animals.count { it.weightChangePct <= -8.0 }
        val severeObsAlerts = inLife.count { it.parsedSeverity == ObsSeverity.MODERATE || it.parsedSeverity == ObsSeverity.SEVERE }
        val abnormalLabAlerts = clinPath.count { it.abnormalFlags.isNotBlank() }

        LimsDashboardMetrics(
            activeStudies = activeStudies,
            totalStudies = studies.size,
            activeAnimals = activeAnimals,
            totalAnimals = animals.size,
            pendingSignOffs = pendingSignOffs,
            alertCount = weightLossAlerts + severeObsAlerts + abnormalLabAlerts,
            lowStockArticles = tas.count { it.balanceQty < 50.0 || it.parsedCoaStatus != CoaStatus.APPROVED },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = LimsDashboardMetrics(),
    )

    val hasConfiguredESignPassword: StateFlow<Boolean> = profileState
        .map { (it as? UiState.Success)?.data?.hasESignCredential == true }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = isDemoMode,
        )

    val studyOverviewState: StateFlow<UiState<StudyOverviewSummary>> = combine(
        studiesState,
        animalsState,
        inLifeState,
        clinPathState,
    ) { studiesUi, animalsUi, inLifeUi, clinPathUi ->
        when {
            studiesUi is UiState.Error -> UiState.Error(studiesUi.message)
            animalsUi is UiState.Error -> UiState.Error(animalsUi.message)
            studiesUi is UiState.Loading || animalsUi is UiState.Loading -> UiState.Loading
            else -> {
                val studies = (studiesUi as? UiState.Success)?.data.orEmpty()
                val animals = (animalsUi as? UiState.Success)?.data.orEmpty()
                val inLife = (inLifeUi as? UiState.Success)?.data.orEmpty()
                val clinPath = (clinPathUi as? UiState.Success)?.data.orEmpty()
                UiState.Success(
                    StudyOverviewHelper.compute(
                        studies = studies,
                        animals = animals,
                        inLifeRecords = inLife,
                        clinPathSamples = clinPath,
                    )
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = UiState.Loading,
    )

    private fun currentOperatorName(): String {
        val profile = (profileState.value as? UiState.Success)?.data
        return profile?.displayName?.takeIf { it.isNotBlank() }
            ?: authDisplayName.ifBlank { authEmail.ifBlank { "GLP Researcher" } }
    }

    fun expectedESignUsernameHint(): String {
        val profile = (profileState.value as? UiState.Success)?.data
        return GlpESignCredentialHelper.primaryUsernameHint(
            profile = profile,
            authDisplayName = authDisplayName,
            authEmail = authEmail,
            currentUserId = currentUserId,
            isDemoMode = isDemoMode,
        )
    }

    suspend fun authenticateESignCredential(
        username: String,
        password: String,
        confirmPassword: String,
    ): ESignVerifyResult {
        val cleanUser = username.trim()
        if (cleanUser.isEmpty()) {
            return ESignVerifyResult.Failed(ESignErrorCode.EMPTY_USERNAME)
        }
        val profile = (profileState.value as? UiState.Success)?.data
            ?: repository.observeProfile(currentUserId).firstOrNull()
        if (!GlpESignCredentialHelper.matchesOperatorUsername(
                inputUsername = cleanUser,
                profile = profile,
                authDisplayName = authDisplayName,
                authEmail = authEmail,
                currentUserId = currentUserId,
                isDemoMode = isDemoMode,
            )
        ) {
            return ESignVerifyResult.Failed(ESignErrorCode.USERNAME_MISMATCH)
        }
        if (password.isEmpty()) {
            return ESignVerifyResult.Failed(ESignErrorCode.EMPTY_PASSWORD)
        }
        if (profile != null && profile.hasESignCredential) {
            val matched = GlpESignCredentialHelper.verifyPassword(
                password = password,
                saltHex = profile.eSignSalt,
                expectedHashHex = profile.eSignPasswordHash,
            )
            return if (matched) {
                ESignVerifyResult.Verified(cleanUser)
            } else {
                ESignVerifyResult.Failed(ESignErrorCode.WRONG_PASSWORD)
            }
        }
        if (isDemoMode) {
            return if (password == "demo") {
                ESignVerifyResult.Verified(cleanUser)
            } else {
                ESignVerifyResult.Failed(ESignErrorCode.WRONG_PASSWORD)
            }
        }
        if (password.length < 4) {
            return ESignVerifyResult.Failed(ESignErrorCode.PASSWORD_TOO_SHORT)
        }
        if (confirmPassword != password) {
            return ESignVerifyResult.Failed(ESignErrorCode.CONFIRM_PASSWORD_MISMATCH)
        }
        val salt = GlpESignCredentialHelper.generateSaltHex()
        val hash = GlpESignCredentialHelper.hashPassword(password, salt)
        val saveResult = repository.configureESignCredential(
            userId = currentUserId,
            saltHex = salt,
            passwordHashHex = hash,
        )
        return if (saveResult.isSuccess) {
            ESignVerifyResult.Verified(cleanUser)
        } else {
            ESignVerifyResult.Failed(ESignErrorCode.ENROLL_FAILED)
        }
    }

    fun selectStudy(studyId: String?) {
        _selectedStudyId.value = studyId
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    private fun runMutation(successMsg: String, block: suspend () -> Result<*>) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = block()
            _isMutating.value = false
            result.onSuccess {
                _feedbackMessage.value = successMsg
            }.onFailure { err ->
                _feedbackMessage.value = "操作失败：${err.localizedMessage ?: "请检查网络或输入规范"}"
            }
        }
    }

    fun loadStandardGlpDemoStudy() {
        runMutation("已导入标准 GLP 毒理示范专题 (GLP-TOX-2026-001)") {
            repository.seedStandardGlpDemoStudy(currentUserId, currentOperatorName())
        }
    }

    fun createStudy(
        studyCode: String,
        title: String,
        studyType: StudyType,
        species: String,
        strain: String,
        glpStatus: GlpStatus,
        durationDays: Long,
        startDate: String,
        doseGroupLabels: List<String>,
    ) {
        val study = Study(
            studyCode = studyCode,
            title = title,
            studyType = studyType.code,
            species = species,
            strain = strain,
            glpStatus = glpStatus.code,
            studyDirector = currentOperatorName(),
            status = StudyStatus.PROTOCOL.code,
            startDate = startDate,
            durationDays = durationDays,
            doseGroupLabels = doseGroupLabels,
            qaSigned = false,
        )
        runMutation("专题 $studyCode 已创建并记入审计追踪") {
            repository.createStudy(currentUserId, study, currentOperatorName())
        }
    }

    fun transitionStudyStatus(study: Study, newStatus: StudyStatus, reason: String) {
        runMutation("专题状态已更新为 ${newStatus.labelZh}") {
            repository.updateStudyStatus(currentUserId, study, newStatus, reason, currentOperatorName())
        }
    }

    fun signOffStudy(
        study: Study,
        lockStudy: Boolean,
        signatureMeaning: String,
        reason: String,
        signedByUsername: String = "",
    ) {
        runMutation(if (lockStudy) "专题 ${study.studyCode} 已电子签名并锁定归档" else "专题电子签名复核完成") {
            repository.signOffStudy(
                userId = currentUserId,
                study = study,
                lockStudy = lockStudy,
                signatureMeaning = signatureMeaning,
                reason = reason,
                operatorName = currentOperatorName(),
                signedByUsername = signedByUsername,
            )
        }
    }

    fun enrollAnimal(
        study: Study,
        animalCode: String,
        species: String,
        strain: String,
        sex: AnimalSex,
        birthDate: String,
        groupCode: String,
        groupLabel: String,
        doseLevelMgKg: Double,
        cageId: String,
        rfidTag: String,
        baselineWeightG: Double,
        initialStatus: AnimalStatus = AnimalStatus.ACTIVE,
        source: String = "维通利华 Charles River",
        healthStatus: AnimalHealthStatus = AnimalHealthStatus.HEALTHY,
    ) {
        val cleanSource = source.trim().ifBlank { "维通利华 Charles River" }
        val animal = AnimalSubject(
            studyId = study.id,
            studyCode = study.studyCode,
            animalCode = animalCode.trim(),
            species = species.trim(),
            strain = strain.trim(),
            sex = sex.code,
            birthDate = birthDate.trim(),
            groupCode = groupCode.trim(),
            groupLabel = groupLabel.trim(),
            doseLevelMgKg = doseLevelMgKg,
            cageId = cageId.trim(),
            rfidTag = rfidTag.trim(),
            baselineWeightG = baselineWeightG,
            latestWeightG = baselineWeightG,
            status = initialStatus.code,
            source = cleanSource,
            healthStatus = healthStatus.code,
        )
        runMutation("动物 $animalCode 已登记至 ${study.studyCode} 并实时同步") {
            repository.enrollAnimal(currentUserId, animal, currentOperatorName())
        }
    }

    fun updateAnimalStatus(animal: AnimalSubject, newStatus: AnimalStatus, newCageId: String, reason: String) {
        runMutation("动物 ${animal.animalCode} 状态已更新") {
            repository.updateAnimalStatus(currentUserId, animal, newStatus, newCageId, reason, currentOperatorName())
        }
    }

    fun assignAnimalGroup(
        animal: AnimalSubject,
        targetGroupCode: String,
        targetGroupLabel: String,
        targetDoseMgKg: Double,
        newCageId: String,
        reason: String,
    ) {
        runMutation("已将 ${animal.animalCode} 分配至 $targetGroupCode") {
            repository.assignAnimalGroup(
                userId = currentUserId,
                animal = animal,
                targetGroupCode = targetGroupCode,
                targetGroupLabel = targetGroupLabel,
                targetDoseMgKg = targetDoseMgKg,
                newCageId = newCageId,
                reason = reason,
                operatorName = currentOperatorName(),
            )
        }
    }

    fun batchAssignAnimalGroups(
        assignments: List<AnimalGroupAssignment>,
        reason: String,
    ) {
        if (assignments.isEmpty()) return
        val targetCode = assignments.first().targetGroupCode
        runMutation("已批量将 ${assignments.size} 只动物分配至 $targetCode") {
            repository.batchAssignAnimalGroups(
                userId = currentUserId,
                assignments = assignments,
                reason = reason,
                operatorName = currentOperatorName(),
            )
        }
    }

    fun autoBalanceStudyGroups(
        study: Study,
        studyAnimals: List<AnimalSubject>,
        reason: String,
    ) {
        val groups = study.doseGroupLabels
        val scopedAnimals = studyAnimals.filter { it.studyId == study.id }
        if (groups.isEmpty() || scopedAnimals.isEmpty()) return
        val groupSpecs = groups.mapIndexed { idx, label ->
            Triple(
                CohortGroupHelper.extractGroupCode(label, idx),
                label,
                CohortGroupHelper.extractDoseMgKg(label),
            )
        }
        // Stratified serpentine allocation by Sex and Weight so groups remain weight/sex balanced
        val sortedBySexWeight = scopedAnimals
            .groupBy { it.parsedSex }
            .values
            .flatMap { list -> list.sortedByDescending { it.latestWeightG } }

        val n = groupSpecs.size
        val assignments = sortedBySexWeight.mapIndexed { index, animal ->
            val cycle = index / n
            val pos = index % n
            val groupIdx = if (cycle % 2 == 0) pos else (n - 1 - pos)
            val (gCode, gLabel, gDose) = groupSpecs[groupIdx]
            AnimalGroupAssignment(
                animal = animal,
                targetGroupCode = gCode,
                targetGroupLabel = gLabel,
                targetDoseMgKg = gDose,
                targetCageId = animal.cageId,
            )
        }
        runMutation("已完成 ${study.studyCode} 动物分层均衡分组 (${assignments.size} 只)") {
            repository.batchAssignAnimalGroups(
                userId = currentUserId,
                assignments = assignments,
                reason = reason,
                operatorName = currentOperatorName(),
            )
        }
    }

    fun addStudyDoseGroup(
        study: Study,
        newGroupLabel: String,
        reason: String,
    ) {
        runMutation("已为 ${study.studyCode} 新增实验组") {
            repository.addStudyDoseGroup(
                userId = currentUserId,
                study = study,
                newGroupLabel = newGroupLabel,
                reason = reason,
                operatorName = currentOperatorName(),
            )
        }
    }

    fun updateStudyDoseGroup(
        study: Study,
        groupCode: String,
        newGroupLabel: String,
        newDoseMgKg: Double,
        studyAnimals: List<AnimalSubject>,
        reason: String,
    ) {
        runMutation("已更新 ${study.studyCode} 实验组 $groupCode") {
            repository.updateStudyDoseGroup(
                userId = currentUserId,
                study = study,
                groupCode = groupCode,
                newGroupLabel = newGroupLabel,
                newDoseMgKg = newDoseMgKg,
                studyAnimals = studyAnimals,
                reason = reason,
                operatorName = currentOperatorName(),
            )
        }
    }

    fun removeStudyDoseGroup(
        study: Study,
        groupCodeToRemove: String,
        reassignTargetCode: String?,
        reassignTargetLabel: String?,
        reassignTargetDoseMgKg: Double?,
        affectedAnimals: List<AnimalSubject>,
        reason: String,
    ) {
        runMutation("已移除 ${study.studyCode} 实验组 $groupCodeToRemove") {
            repository.removeStudyDoseGroup(
                userId = currentUserId,
                study = study,
                groupCodeToRemove = groupCodeToRemove,
                reassignTargetCode = reassignTargetCode,
                reassignTargetLabel = reassignTargetLabel,
                reassignTargetDoseMgKg = reassignTargetDoseMgKg,
                affectedAnimals = affectedAnimals,
                reason = reason,
                operatorName = currentOperatorName(),
            )
        }
    }

    fun captureBodyWeight(
        study: Study,
        animal: AnimalSubject,
        studyDay: Long,
        weightG: Double,
        foodRemainingG: Double,
        notes: String,
        eSign: ESignSubmissionMetadata? = null,
    ) {
        val record = InLifeRecord(
            studyId = study.id,
            studyCode = study.studyCode,
            animalId = animal.id,
            animalCode = animal.animalCode,
            groupCode = animal.groupCode,
            recordType = InLifeRecordType.BODY_WEIGHT.code,
            studyDay = studyDay,
            bodyWeightG = weightG,
            foodRemainingG = foodRemainingG,
            notes = notes,
            operatorName = currentOperatorName(),
        )
        runMutation("已采集 ${animal.animalCode} Day $studyDay 体重 ${weightG}g") {
            repository.recordInLifeData(currentUserId, record, currentOperatorName(), eSign)
        }
    }

    fun captureDailyVitals(
        study: Study,
        animal: AnimalSubject,
        studyDay: Long,
        weightG: Double,
        foodGivenG: Double,
        foodRemainingG: Double,
        bodyTempC: Double = 0.0,
        obsCategory: String = "",
        obsFinding: String = "",
        obsSeverity: ObsSeverity = ObsSeverity.NONE,
        notes: String = "",
        eSign: ESignSubmissionMetadata? = null,
    ) {
        val cleanCategory = obsCategory.trim().take(60)
        val cleanFinding = obsFinding.trim().take(120)
        val record = InLifeRecord(
            studyId = study.id,
            studyCode = study.studyCode,
            animalId = animal.id,
            animalCode = animal.animalCode,
            groupCode = animal.groupCode,
            recordType = InLifeRecordType.BODY_WEIGHT.code,
            studyDay = studyDay,
            bodyWeightG = weightG,
            foodGivenG = foodGivenG,
            foodRemainingG = foodRemainingG,
            bodyTempC = bodyTempC,
            obsCategory = cleanCategory,
            obsFinding = cleanFinding,
            obsSeverity = obsSeverity.code,
            notes = notes,
            operatorName = currentOperatorName(),
        )
        val consumed = if (foodGivenG > 0.0) (foodGivenG - foodRemainingG).coerceAtLeast(0.0) else 0.0
        val symptomSuffix = if (cleanFinding.isNotBlank() || obsSeverity != ObsSeverity.NONE) {
            " · 症状 ${cleanFinding.ifBlank { obsSeverity.labelZh }} (${obsSeverity.labelZh})"
        } else ""
        runMutation("已保存 ${animal.animalCode} Day $studyDay 体征 (体重 ${weightG}g · 净摄食 ${String.format(java.util.Locale.US, "%.1f", consumed)}g$symptomSuffix)") {
            repository.recordInLifeData(currentUserId, record, currentOperatorName(), eSign)
        }
    }

    fun captureClinicalObservation(
        study: Study,
        animal: AnimalSubject,
        studyDay: Long,
        category: String,
        finding: String,
        severity: ObsSeverity,
        notes: String,
        eSign: ESignSubmissionMetadata? = null,
    ) {
        val record = InLifeRecord(
            studyId = study.id,
            studyCode = study.studyCode,
            animalId = animal.id,
            animalCode = animal.animalCode,
            groupCode = animal.groupCode,
            recordType = InLifeRecordType.CLINICAL_OBS.code,
            studyDay = studyDay,
            obsCategory = category,
            obsFinding = finding,
            obsSeverity = severity.code,
            notes = notes,
            operatorName = currentOperatorName(),
        )
        runMutation("已记录 ${animal.animalCode} 临床观察：$finding") {
            repository.recordInLifeData(currentUserId, record, currentOperatorName(), eSign)
        }
    }

    fun captureDosingExecution(
        study: Study,
        animal: AnimalSubject,
        studyDay: Long,
        doseTargetMgKg: Double,
        doseVolumeMl: Double,
        doseRoute: String,
        testArticleLot: String,
        notes: String,
        eSign: ESignSubmissionMetadata? = null,
    ) {
        val record = InLifeRecord(
            studyId = study.id,
            studyCode = study.studyCode,
            animalId = animal.id,
            animalCode = animal.animalCode,
            groupCode = animal.groupCode,
            recordType = InLifeRecordType.DOSING.code,
            studyDay = studyDay,
            doseTargetMgKg = doseTargetMgKg,
            doseVolumeMl = doseVolumeMl,
            doseRoute = doseRoute,
            testArticleLot = testArticleLot,
            notes = notes,
            operatorName = currentOperatorName(),
        )
        runMutation("已完成 ${animal.animalCode} 给药核对 (${doseVolumeMl} mL)") {
            repository.recordInLifeData(currentUserId, record, currentOperatorName(), eSign)
        }
    }

    fun captureFeeding(
        study: Study,
        animal: AnimalSubject,
        studyDay: Long,
        foodGivenG: Double,
        foodRemainingG: Double,
        notes: String,
        eSign: ESignSubmissionMetadata? = null,
    ) {
        val record = InLifeRecord(
            studyId = study.id,
            studyCode = study.studyCode,
            animalId = animal.id,
            animalCode = animal.animalCode,
            groupCode = animal.groupCode,
            recordType = InLifeRecordType.FEEDING.code,
            studyDay = studyDay,
            foodGivenG = foodGivenG,
            foodRemainingG = foodRemainingG,
            notes = notes,
            operatorName = currentOperatorName(),
        )
        runMutation("已完成 ${animal.animalCode} 喂食记录 (投喂 ${foodGivenG}g)") {
            repository.recordInLifeData(currentUserId, record, currentOperatorName(), eSign)
        }
    }

    fun updateInLifeRecord(
        existingRecord: InLifeRecord,
        updatedRecord: InLifeRecord,
        reason: String,
        eSign: ESignSubmissionMetadata? = null,
    ) {
        runMutation("已修订 ${existingRecord.animalCode} 在体临床数据并写入 GLP 审计追踪") {
            repository.updateInLifeRecord(
                userId = currentUserId,
                existingRecord = existingRecord,
                updatedRecord = updatedRecord,
                reason = reason,
                operatorName = currentOperatorName(),
                eSign = eSign,
            )
        }
    }

    fun captureTemperature(
        study: Study,
        animal: AnimalSubject,
        studyDay: Long,
        bodyTempC: Double,
        notes: String,
        eSign: ESignSubmissionMetadata? = null,
    ) {
        val record = InLifeRecord(
            studyId = study.id,
            studyCode = study.studyCode,
            animalId = animal.id,
            animalCode = animal.animalCode,
            groupCode = animal.groupCode,
            recordType = InLifeRecordType.TEMPERATURE.code,
            studyDay = studyDay,
            bodyTempC = bodyTempC,
            notes = notes,
            operatorName = currentOperatorName(),
        )
        runMutation("已采集 ${animal.animalCode} 体温 ${bodyTempC}°C") {
            repository.recordInLifeData(currentUserId, record, currentOperatorName(), eSign)
        }
    }

    fun captureQuarantineOperation(
        study: Study,
        animal: AnimalSubject,
        studyDay: Long,
        targetStatus: AnimalStatus,
        targetCageId: String,
        finding: String,
        notes: String,
        eSign: ESignSubmissionMetadata? = null,
    ) {
        val opName = currentOperatorName()
        val cleanCage = targetCageId.trim().ifBlank { animal.cageId }
        val cleanReason = eSign?.reason?.trim()?.takeIf { it.isNotBlank() }
            ?: notes.trim().ifBlank { finding.trim().ifBlank { "笼位检疫状态检查与核定" } }
        val record = InLifeRecord(
            studyId = study.id,
            studyCode = study.studyCode,
            animalId = animal.id,
            animalCode = animal.animalCode,
            groupCode = animal.groupCode,
            recordType = InLifeRecordType.QUARANTINE.code,
            studyDay = studyDay,
            obsCategory = "检疫隔离管理",
            obsFinding = finding.trim().ifBlank { targetStatus.labelZh },
            obsSeverity = ObsSeverity.NONE.code,
            notes = cleanReason,
            operatorName = opName,
        )
        runMutation("已更新 ${animal.animalCode} 检疫状态：${targetStatus.labelZh} ($cleanCage)") {
            val statusRes = repository.updateAnimalStatus(
                userId = currentUserId,
                animal = animal,
                newStatus = targetStatus,
                newCageId = cleanCage,
                reason = cleanReason,
                operatorName = opName,
            )
            if (statusRes.isFailure) return@runMutation statusRes
            repository.recordInLifeData(currentUserId, record, opName, eSign)
        }
    }

    fun signOffInLifeRecord(
        record: InLifeRecord,
        signatureMeaning: String,
        reason: String,
        signedByUsername: String = "",
    ) {
        runMutation("在体记录已完成电子签名锁定") {
            repository.signOffInLifeRecord(
                userId = currentUserId,
                record = record,
                signatureMeaning = signatureMeaning,
                reason = reason,
                operatorName = currentOperatorName(),
                signedByUsername = signedByUsername,
            )
        }
    }

    fun createClinPathSample(
        study: Study,
        animal: AnimalSubject,
        sampleCode: String,
        matrix: String,
        panel: ClinPathPanel,
        studyDay: Long,
        wbc: Double,
        rbc: Double,
        hgb: Double,
        plt: Double,
        alt: Double,
        ast: Double,
        bun: Double,
        crea: Double,
        notes: String,
        status: ClinPathStatus = ClinPathStatus.IN_ANALYSIS,
        eSign: ESignSubmissionMetadata? = null,
    ) {
        val flags = ClinPathRefRanges.computeAbnormalFlags(
            wbc = wbc,
            rbc = rbc,
            hgb = hgb,
            plt = plt,
            alt = alt,
            ast = ast,
            bun = bun,
            crea = crea,
        )

        val sample = ClinPathSample(
            studyId = study.id,
            studyCode = study.studyCode,
            animalId = animal.id,
            animalCode = animal.animalCode,
            sampleCode = sampleCode.trim(),
            matrix = matrix.trim(),
            panel = panel.code,
            studyDay = studyDay,
            status = status.code,
            wbc = wbc,
            rbc = rbc,
            hgb = hgb,
            plt = plt,
            alt = alt,
            ast = ast,
            bun = bun,
            crea = crea,
            abnormalFlags = flags,
            notes = notes.trim(),
            qaSigned = false,
        )
        runMutation("临检样本 ${sample.sampleCode} 已保存至 Firestore 并关联动物 ${animal.animalCode}") {
            repository.createClinPathSample(currentUserId, sample, currentOperatorName(), eSign)
        }
    }

    fun updateClinPathSample(
        existingSample: ClinPathSample,
        matrix: String,
        panel: ClinPathPanel,
        studyDay: Long,
        wbc: Double,
        rbc: Double,
        hgb: Double,
        plt: Double,
        alt: Double,
        ast: Double,
        bun: Double,
        crea: Double,
        notes: String,
        reason: String,
        eSign: ESignSubmissionMetadata? = null,
    ) {
        val flags = ClinPathRefRanges.computeAbnormalFlags(
            wbc = wbc,
            rbc = rbc,
            hgb = hgb,
            plt = plt,
            alt = alt,
            ast = ast,
            bun = bun,
            crea = crea,
        )
        val updated = existingSample.copy(
            matrix = matrix,
            panel = panel.code,
            studyDay = studyDay,
            wbc = wbc,
            rbc = rbc,
            hgb = hgb,
            plt = plt,
            alt = alt,
            ast = ast,
            bun = bun,
            crea = crea,
            abnormalFlags = flags,
            notes = notes,
        )
        runMutation("临检样本 ${existingSample.sampleCode} 数据已更新并记入审计追踪") {
            repository.updateClinPathSample(
                userId = currentUserId,
                existingSample = existingSample,
                updatedSample = updated,
                reason = reason,
                operatorName = currentOperatorName(),
                eSign = eSign,
            )
        }
    }

    fun signOffClinPathSample(
        sample: ClinPathSample,
        signatureMeaning: String,
        reason: String,
        signedByUsername: String = "",
    ) {
        runMutation("临检报告 ${sample.sampleCode} 已电子签名复核") {
            repository.signOffClinPathSample(
                userId = currentUserId,
                sample = sample,
                signatureMeaning = signatureMeaning,
                reason = reason,
                operatorName = currentOperatorName(),
                signedByUsername = signedByUsername,
            )
        }
    }

    fun createTestArticle(
        compoundCode: String,
        name: String,
        lotNumber: String,
        purityPct: Double,
        storageCondition: String,
        balanceQty: Double,
        unit: String,
        expiryDate: String,
        coaStatus: CoaStatus,
        notes: String,
    ) {
        val article = TestArticle(
            compoundCode = compoundCode,
            name = name,
            lotNumber = lotNumber,
            purityPct = purityPct,
            storageCondition = storageCondition,
            balanceQty = balanceQty,
            unit = unit,
            expiryDate = expiryDate,
            coaStatus = coaStatus.code,
            notes = notes,
        )
        runMutation("供试品 $compoundCode ($lotNumber) 已入库") {
            repository.createTestArticle(currentUserId, article, currentOperatorName())
        }
    }

    fun dispenseTestArticle(
        article: TestArticle,
        dispenseQty: Double,
        reason: String,
        eSign: ESignSubmissionMetadata? = null,
    ) {
        runMutation("已领用 $dispenseQty ${article.unit} (${article.compoundCode})") {
            repository.dispenseTestArticle(currentUserId, article, dispenseQty, reason, currentOperatorName(), eSign)
        }
    }

    fun updateProfileRole(displayName: String, roleTitle: String, department: String) {
        runMutation("实验员档案已更新") {
            repository.updateProfileRole(currentUserId, displayName, roleTitle, department)
        }
    }

    fun createOrganization(
        orgName: String,
        orgCode: String,
        planTier: OrgPlanTier,
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        val opName = currentOperatorName()
        runMutation("已创建组织《$orgName》并自动配置为组织管理员 (Owner)") {
            repository.createOrganization(
                userId = currentUserId,
                displayName = profile?.displayName ?: opName,
                email = profile?.email ?: authEmail,
                department = profile?.department ?: "非临床安全评价中心",
                orgName = orgName,
                orgCode = orgCode,
                planTier = planTier,
                operatorName = opName,
            )
        }
    }

    fun joinOrganizationByInvite(inviteCode: String) {
        val profile = (profileState.value as? UiState.Success)?.data
        val opName = currentOperatorName()
        runMutation("已通过邀请码加入组织工作区") {
            repository.joinOrganizationByInvite(
                userId = currentUserId,
                displayName = profile?.displayName ?: opName,
                email = profile?.email ?: authEmail,
                department = profile?.department ?: "非临床安全评价中心",
                inviteCode = inviteCode,
                operatorName = opName,
            )
        }
    }

    fun switchActiveOrganization(orgId: String) {
        runMutation("已切换当前所属组织机构") {
            repository.switchActiveOrganization(
                userId = currentUserId,
                orgId = orgId,
                operatorName = currentOperatorName(),
            )
        }
    }

    fun addOrInviteOrgMember(
        orgId: String,
        memberUserId: String,
        displayName: String,
        email: String,
        role: OrgRole,
        department: String,
    ) {
        runMutation("已添加成员 $displayName (${role.labelZh})") {
            repository.addOrInviteOrgMember(
                userId = currentUserId,
                orgId = orgId,
                memberUserId = memberUserId,
                displayName = displayName,
                email = email,
                role = role,
                department = department,
                operatorName = currentOperatorName(),
            )
        }
    }

    fun updateOrgMemberRoleAndStatus(
        orgId: String,
        memberId: String,
        newRole: OrgRole,
        newStatus: OrgMemberStatus,
        newDepartment: String,
    ) {
        runMutation("成员角色与状态已更新 (${newRole.labelZh})") {
            repository.updateOrgMemberRoleAndStatus(
                userId = currentUserId,
                orgId = orgId,
                memberId = memberId,
                newRole = newRole,
                newStatus = newStatus,
                newDepartment = newDepartment,
                operatorName = currentOperatorName(),
            )
        }
    }

    fun removeOrgMember(orgId: String, memberId: String) {
        runMutation("已将该成员移出当前组织") {
            repository.removeOrgMember(
                userId = currentUserId,
                orgId = orgId,
                memberId = memberId,
                operatorName = currentOperatorName(),
            )
        }
    }

    fun rotateOrgInviteCode(orgId: String, defaultRole: OrgRole) {
        runMutation("组织团队邀请码已轮换更新") {
            repository.rotateOrgInviteCode(
                userId = currentUserId,
                orgId = orgId,
                defaultRole = defaultRole,
                operatorName = currentOperatorName(),
            )
        }
    }
}
