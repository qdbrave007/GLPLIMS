package com.example.data.repository

import com.example.data.model.AnimalGroupAssignment
import com.example.data.model.AnimalHealthStatus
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
import com.example.data.model.GlpESignCredentialHelper
import com.example.data.model.GlpStatus
import com.example.data.model.InLifeRecord
import com.example.data.model.InLifeRecordType
import com.example.data.model.LabProfile
import com.example.data.model.ObsSeverity
import com.example.data.model.Study
import com.example.data.model.StudyStatus
import com.example.data.model.StudyType
import com.example.data.model.TestArticle
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class DemoLimsRepository : LimsDataSource {

    private val initialDemoSalt = GlpESignCredentialHelper.generateSaltHex()
    private val initialDemoHash = GlpESignCredentialHelper.hashPassword("demo", initialDemoSalt)

    private val profileFlow = MutableStateFlow<LabProfile?>(
        LabProfile(
            id = "demo_local_user",
            userId = "demo_local_user",
            displayName = "Demo 研究员 (demo)",
            email = "demo@preclin-lims.local",
            roleTitle = "专题负责人 (Study Director · Demo)",
            department = "非临床毒理与安全评价实验室",
            eSignSalt = initialDemoSalt,
            eSignPasswordHash = initialDemoHash,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now(),
        )
    )

    private val studiesFlow = MutableStateFlow<List<Study>>(emptyList())
    private val animalsFlow = MutableStateFlow<List<AnimalSubject>>(emptyList())
    private val inLifeFlow = MutableStateFlow<List<InLifeRecord>>(emptyList())
    private val clinPathFlow = MutableStateFlow<List<ClinPathSample>>(emptyList())
    private val testArticlesFlow = MutableStateFlow<List<TestArticle>>(emptyList())
    private val auditLogsFlow = MutableStateFlow<List<AuditLog>>(emptyList())

    init {
        populateInitialDemoData("Demo 研究员 (demo)")
    }

    private fun nextId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(10)}"

    private fun appendAudit(
        category: AuditCategory,
        action: AuditAction,
        entityType: String,
        entityId: String,
        entityLabel: String,
        summary: String,
        reason: String,
        operatorName: String,
        operatorId: String = "demo_local_user",
        signatureMeaning: String = "",
        signedByUsername: String = "",
        beforeData: String = "",
        afterData: String = "",
    ) {
        val resolvedOpId = operatorId.ifBlank { "demo_local_user" }
        val now = Timestamp.now()
        val hasSignature = signedByUsername.isNotBlank() || action == AuditAction.E_SIGN || signatureMeaning.isNotBlank()
        val log = AuditLog(
            id = nextId("log"),
            category = category.code,
            action = action.code,
            entityType = entityType,
            entityId = entityId,
            entityLabel = entityLabel,
            summary = summary,
            reason = reason,
            operatorName = operatorName,
            operatorUid = resolvedOpId,
            operatorId = resolvedOpId,
            signatureMeaning = signatureMeaning,
            signedByUsername = signedByUsername.trim().take(120),
            beforeData = beforeData.take(600),
            afterData = afterData.take(600),
            signedAt = if (hasSignature) now else null,
            createdAt = now,
        )
        auditLogsFlow.update { listOf(log) + it }
    }

    private fun populateInitialDemoData(operatorName: String) {
        val now = Timestamp.now()
        val toxStudyId = "demo_study_tox_001"
        val pkStudyId = "demo_study_pk_008"
        val toxCode = "GLP-TOX-2026-001"

        studiesFlow.value = listOf(
            Study(
                id = toxStudyId,
                studyCode = toxCode,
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
                createdAt = now,
                updatedAt = now,
            ),
            Study(
                id = pkStudyId,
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
                createdAt = now,
                updatedAt = now,
            ),
        )

        val seededAnimals = listOf(
            AnimalSubject("demo_an_1", toxStudyId, toxCode, "1001M", "SD大鼠", "SPF级 Sprague-Dawley", AnimalSex.M.code, "2026-08-22", "G1", "G1: 溶媒对照组 (0 mg/kg)", 0.0, "RACK-A-01", "RFID-2026-101", 214.0, 268.5, AnimalStatus.ACTIVE.code, now, now, "维通利华 Charles River", AnimalHealthStatus.HEALTHY.code),
            AnimalSubject("demo_an_2", toxStudyId, toxCode, "1501F", "SD大鼠", "SPF级 Sprague-Dawley", AnimalSex.F.code, "2026-08-23", "G1", "G1: 溶媒对照组 (0 mg/kg)", 0.0, "RACK-A-02", "RFID-2026-102", 188.0, 224.2, AnimalStatus.ACTIVE.code, now, now, "维通利华 Charles River", AnimalHealthStatus.HEALTHY.code),
            AnimalSubject("demo_an_3", toxStudyId, toxCode, "2001M", "SD大鼠", "SPF级 Sprague-Dawley", AnimalSex.M.code, "2026-08-24", "G2", "G2: 低剂量组 (15 mg/kg)", 15.0, "RACK-B-01", "RFID-2026-103", 218.5, 262.0, AnimalStatus.ACTIVE.code, now, now, "斯贝福 SPF Biotech", AnimalHealthStatus.HEALTHY.code),
            AnimalSubject("demo_an_4", toxStudyId, toxCode, "2501F", "SD大鼠", "SPF级 Sprague-Dawley", AnimalSex.F.code, "2026-08-24", "G2", "G2: 低剂量组 (15 mg/kg)", 15.0, "RACK-B-02", "RFID-2026-104", 190.2, 220.6, AnimalStatus.ACTIVE.code, now, now, "斯贝福 SPF Biotech", AnimalHealthStatus.HEALTHY.code),
            AnimalSubject("demo_an_5", toxStudyId, toxCode, "3001M", "SD大鼠", "SPF级 Sprague-Dawley", AnimalSex.M.code, "2026-08-25", "G3", "G3: 中剂量组 (45 mg/kg)", 45.0, "RACK-C-01", "RFID-2026-105", 216.0, 241.8, AnimalStatus.ACTIVE.code, now, now, "维通利华 Charles River", AnimalHealthStatus.HEALTHY.code),
            AnimalSubject("demo_an_6", toxStudyId, toxCode, "3501F", "SD大鼠", "SPF级 Sprague-Dawley", AnimalSex.F.code, "2026-08-25", "G3", "G3: 中剂量组 (45 mg/kg)", 45.0, "RACK-C-02", "RFID-2026-106", 189.4, 206.5, AnimalStatus.ACTIVE.code, now, now, "维通利华 Charles River", AnimalHealthStatus.HEALTHY.code),
            AnimalSubject("demo_an_7", toxStudyId, toxCode, "4001M", "SD大鼠", "SPF级 Sprague-Dawley", AnimalSex.M.code, "2026-08-26", "G4", "G4: 高剂量组 (150 mg/kg)", 150.0, "RACK-D-01", "RFID-2026-107", 220.0, 194.2, AnimalStatus.ACTIVE.code, now, now, "维通利华 Charles River", AnimalHealthStatus.MILD_SYMPTOM.code),
            AnimalSubject("demo_an_8", toxStudyId, toxCode, "4501F", "SD大鼠", "SPF级 Sprague-Dawley", AnimalSex.F.code, "2026-08-26", "G4", "G4: 高剂量组 (150 mg/kg)", 150.0, "RACK-D-02", "RFID-2026-108", 192.0, 181.4, AnimalStatus.ACTIVE.code, now, now, "维通利华 Charles River", AnimalHealthStatus.MILD_SYMPTOM.code),
            AnimalSubject("demo_an_q1", pkStudyId, "PK-DOG-2026-008", "Q001M", "SD大鼠", "SPF级 Sprague-Dawley", AnimalSex.M.code, "2026-09-12", "G1", "G1: 静注组 (5 mg/kg IV)", 0.0, "QUAR-01", "RFID-2026-201", 198.0, 198.0, AnimalStatus.QUARANTINE.code, now, now, "集萃药康 GemPharmatech", AnimalHealthStatus.OBSERVATION.code),
        )
        animalsFlow.value = seededAnimals

        val records = mutableListOf<InLifeRecord>()
        val dayFactors = listOf(1L to 0.0, 7L to 0.35, 14L to 0.68, 21L to 1.0)
        for (an in seededAnimals.filter { it.studyId == toxStudyId }) {
            for ((day, ratio) in dayFactors) {
                val w = ((an.baselineWeightG + (an.latestWeightG - an.baselineWeightG) * ratio) * 10.0).toLong() / 10.0
                val givenG = 45.0
                val baseRemG = when (an.groupCode) {
                    "G1" -> if (an.parsedSex == AnimalSex.M) 20.0 - ratio * 2.5 else 22.0 - ratio * 2.0
                    "G2" -> if (an.parsedSex == AnimalSex.M) 20.5 - ratio * 1.8 else 22.8 - ratio * 1.5
                    "G3" -> if (an.parsedSex == AnimalSex.M) 22.0 + ratio * 2.5 else 24.0 + ratio * 2.2
                    else -> if (an.parsedSex == AnimalSex.M) 25.5 + ratio * 7.0 else 26.8 + ratio * 6.5
                }
                val remG = (baseRemG * 10.0).toLong() / 10.0
                records.add(
                    InLifeRecord(
                        id = nextId("bw"),
                        studyId = toxStudyId,
                        studyCode = toxCode,
                        animalId = an.id,
                        animalCode = an.animalCode,
                        groupCode = an.groupCode,
                        recordType = InLifeRecordType.BODY_WEIGHT.code,
                        studyDay = day,
                        bodyWeightG = w,
                        foodGivenG = givenG,
                        foodRemainingG = remG,
                        notes = if (an.groupCode == "G4" && day == 21L) "高剂量组体重增重减缓（>10%差异）" else "Day $day 称重采集完成",
                        operatorName = operatorName,
                        qaSigned = day <= 7L,
                        createdAt = now,
                        updatedAt = now,
                    )
                )
                records.add(
                    InLifeRecord(
                        id = nextId("feed"),
                        studyId = toxStudyId,
                        studyCode = toxCode,
                        animalId = an.id,
                        animalCode = an.animalCode,
                        groupCode = an.groupCode,
                        recordType = InLifeRecordType.FEEDING.code,
                        studyDay = day,
                        foodGivenG = givenG,
                        foodRemainingG = remG,
                        notes = "Day $day 笼位投喂 ${givenG}g，剩料 ${remG}g",
                        operatorName = operatorName,
                        qaSigned = day <= 7L,
                        createdAt = now,
                        updatedAt = now,
                    )
                )
            }
        }
        records.add(
            0,
            InLifeRecord(
                id = nextId("obs"),
                studyId = toxStudyId,
                studyCode = toxCode,
                animalId = "demo_an_7",
                animalCode = "4001M",
                groupCode = "G4",
                recordType = InLifeRecordType.CLINICAL_OBS.code,
                studyDay = 21L,
                obsCategory = "皮肤被毛",
                obsFinding = "竖毛 (Piloerection)",
                obsSeverity = ObsSeverity.MODERATE.code,
                notes = "给药后 2h 笼旁详细临床观察记录",
                operatorName = operatorName,
                qaSigned = false,
                createdAt = now,
                updatedAt = now,
            )
        )
        records.add(
            1,
            InLifeRecord(
                id = nextId("dose"),
                studyId = toxStudyId,
                studyCode = toxCode,
                animalId = "demo_an_7",
                animalCode = "4001M",
                groupCode = "G4",
                recordType = InLifeRecordType.DOSING.code,
                studyDay = 21L,
                doseTargetMgKg = 150.0,
                doseVolumeMl = 1.94,
                doseRoute = "PO 经口灌胃",
                testArticleLot = "LOT-20261015",
                notes = "按今日体重 194.2g、15 mg/mL 配制浓度核对给药",
                operatorName = operatorName,
                qaSigned = true,
                createdAt = now,
                updatedAt = now,
            )
        )
        records.add(
            2,
            InLifeRecord(
                id = nextId("feed"),
                studyId = toxStudyId,
                studyCode = toxCode,
                animalId = "demo_an_1",
                animalCode = "1001M",
                groupCode = "G1",
                recordType = InLifeRecordType.FEEDING.code,
                studyDay = 21L,
                foodGivenG = 45.0,
                foodRemainingG = 19.5,
                notes = "更换高压灭菌颗粒饲料 45g，饮水瓶水位正常",
                operatorName = operatorName,
                qaSigned = false,
                createdAt = now,
                updatedAt = now,
            )
        )
        records.add(
            3,
            InLifeRecord(
                id = nextId("temp"),
                studyId = toxStudyId,
                studyCode = toxCode,
                animalId = "demo_an_1",
                animalCode = "1001M",
                groupCode = "G1",
                recordType = InLifeRecordType.TEMPERATURE.code,
                studyDay = 21L,
                bodyTempC = 37.6,
                notes = "非接触红外耳温监测正常 (36.5-38.5°C)",
                operatorName = operatorName,
                qaSigned = false,
                createdAt = now,
                updatedAt = now,
            )
        )
        inLifeFlow.value = records

        val seedClinPathSpecs = listOf(
            Triple(seededAnimals[0], 1L, doubleArrayOf(7.8, 7.6, 148.0, 910.0, 34.0, 86.0, 5.4, 38.0)),
            Triple(seededAnimals[0], 7L, doubleArrayOf(8.1, 7.7, 150.0, 915.0, 36.0, 89.0, 5.7, 40.0)),
            Triple(seededAnimals[0], 14L, doubleArrayOf(8.4, 7.9, 152.0, 920.0, 38.0, 92.0, 6.1, 42.0)),
            Triple(seededAnimals[0], 28L, doubleArrayOf(8.0, 7.8, 151.0, 905.0, 35.0, 88.0, 5.9, 41.0)),
            Triple(seededAnimals[2], 14L, doubleArrayOf(8.9, 7.7, 149.0, 895.0, 44.0, 102.0, 6.3, 44.0)),
            Triple(seededAnimals[4], 14L, doubleArrayOf(11.4, 7.4, 141.0, 840.0, 68.0, 138.0, 7.2, 51.0)),
            Triple(seededAnimals[6], 1L, doubleArrayOf(8.2, 7.5, 146.0, 880.0, 36.0, 88.0, 5.8, 40.0)),
            Triple(seededAnimals[6], 7L, doubleArrayOf(12.6, 7.2, 138.0, 840.0, 84.0, 174.0, 7.1, 49.0)),
            Triple(seededAnimals[6], 14L, doubleArrayOf(16.8, 6.9, 129.0, 790.0, 138.5, 246.0, 8.4, 58.0)),
            Triple(seededAnimals[6], 28L, doubleArrayOf(18.6, 6.5, 116.0, 745.0, 162.0, 286.0, 10.6, 68.0)),
            Triple(seededAnimals[7], 28L, doubleArrayOf(17.4, 6.6, 118.0, 760.0, 156.0, 278.0, 10.2, 66.0)),
        )
        clinPathFlow.value = seedClinPathSpecs.mapIndexed { i, (animal, day, v) ->
            val flags = ClinPathRefRanges.computeAbnormalFlags(
                wbc = v[0], rbc = v[1], hgb = v[2], plt = v[3],
                alt = v[4], ast = v[5], bun = v[6], crea = v[7],
            )
            val signed = i < 4
            ClinPathSample(
                id = nextId("cp"),
                studyId = toxStudyId,
                studyCode = toxCode,
                animalId = animal.id,
                animalCode = animal.animalCode,
                sampleCode = "CP-2026-${animal.animalCode}-D$day",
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
                notes = if (flags.isNotBlank()) "高剂量组提示性异常：$flags" else "血液学与生化指标在历史对照范围内",
                qaSigned = signed,
                createdAt = now,
                updatedAt = now,
            )
        }

        testArticlesFlow.value = listOf(
            TestArticle(
                id = nextId("ta"),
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
                createdAt = now,
                updatedAt = now,
            ),
            TestArticle(
                id = nextId("ta"),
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
                createdAt = now,
                updatedAt = now,
            ),
        )

        auditLogsFlow.value = listOf(
            AuditLog(
                id = nextId("log"),
                category = AuditCategory.STUDY.code,
                action = AuditAction.CREATE.code,
                entityType = "Study",
                entityId = toxStudyId,
                entityLabel = toxCode,
                summary = "加载 Demo 标准 GLP 毒理示范专题 ($toxCode) 及 8 只受试动物数据集",
                reason = "Demo 演示模式初始化",
                operatorName = operatorName,
                operatorUid = "demo_local_user",
                operatorId = "demo_local_user",
                signatureMeaning = "",
                beforeData = "(空工作区)",
                afterData = "$toxCode | 9 Animals | 11 ClinPath Samples",
                createdAt = now,
            )
        )
    }

    override fun observeProfile(userId: String): Flow<LabProfile?> = profileFlow
    override fun observeStudies(userId: String): Flow<List<Study>> = studiesFlow
    override fun observeAnimals(userId: String): Flow<List<AnimalSubject>> = animalsFlow
    override fun observeInLifeRecords(userId: String): Flow<List<InLifeRecord>> = inLifeFlow
    override fun observeClinPathSamples(userId: String): Flow<List<ClinPathSample>> = clinPathFlow
    override fun observeTestArticles(userId: String): Flow<List<TestArticle>> = testArticlesFlow
    override fun observeAuditLogs(userId: String): Flow<List<AuditLog>> = auditLogsFlow

    override suspend fun ensureUserProfile(userId: String, displayName: String, email: String): Result<Unit> {
        if (userId != "demo_local_user" && profileFlow.value?.userId != userId) {
            profileFlow.value = LabProfile(
                id = userId,
                userId = userId,
                displayName = displayName.trim().take(60).ifBlank { "GLP Researcher" },
                email = email.trim().take(120),
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now(),
            )
        }
        return Result.success(Unit)
    }

    override suspend fun updateProfileRole(
        userId: String,
        displayName: String,
        roleTitle: String,
        department: String,
    ): Result<Unit> {
        profileFlow.update { current ->
            current?.copy(
                displayName = displayName.trim().take(60),
                roleTitle = roleTitle.trim().take(60),
                department = department.trim().take(60),
                updatedAt = Timestamp.now(),
            )
        }
        return Result.success(Unit)
    }

    override suspend fun configureESignCredential(
        userId: String,
        saltHex: String,
        passwordHashHex: String,
    ): Result<Unit> {
        val cleanSalt = saltHex.trim().take(64)
        val cleanHash = passwordHashHex.trim().take(128)
        if (cleanSalt.isEmpty() || cleanHash.isEmpty()) {
            return Result.failure(IllegalArgumentException("电子签名凭证无效"))
        }
        profileFlow.update { current ->
            current?.copy(
                eSignSalt = cleanSalt,
                eSignPasswordHash = cleanHash,
                updatedAt = Timestamp.now(),
            )
        }
        return Result.success(Unit)
    }

    override suspend fun createStudy(userId: String, study: Study, operatorName: String): Result<String> {
        val id = nextId("study")
        val now = Timestamp.now()
        val created = study.copy(id = id, createdAt = now, updatedAt = now)
        studiesFlow.update { listOf(created) + it }
        appendAudit(
            category = AuditCategory.STUDY,
            action = AuditAction.CREATE,
            entityType = "Study",
            entityId = id,
            entityLabel = study.studyCode,
            summary = "创建${study.parsedGlp.labelZh}专题《${study.title}》(${study.species})",
            reason = "新专题立项与方案初始化",
            operatorName = operatorName,
            operatorId = userId,
            beforeData = "(无)",
            afterData = "${study.studyCode} | ${study.parsedGlp.code} | ${study.parsedStatus.code} | ${study.species}",
        )
        return Result.success(id)
    }

    override suspend fun updateStudyStatus(
        userId: String,
        study: Study,
        newStatus: StudyStatus,
        reason: String,
        operatorName: String,
    ): Result<Unit> {
        studiesFlow.update { list ->
            list.map { if (it.id == study.id) it.copy(status = newStatus.code, updatedAt = Timestamp.now()) else it }
        }
        appendAudit(
            category = AuditCategory.STUDY,
            action = AuditAction.STATUS_CHANGE,
            entityType = "Study",
            entityId = study.id,
            entityLabel = study.studyCode,
            summary = "专题状态由 ${study.parsedStatus.labelZh} 变更为 ${newStatus.labelZh}",
            reason = reason,
            operatorName = operatorName,
            operatorId = userId,
            beforeData = "status=${study.status} (${study.parsedStatus.labelZh})",
            afterData = "status=${newStatus.code} (${newStatus.labelZh})",
        )
        return Result.success(Unit)
    }

    override suspend fun addStudyDoseGroup(
        userId: String,
        study: Study,
        newGroupLabel: String,
        reason: String,
        operatorName: String,
    ): Result<Unit> {
        if (study.parsedStatus == StudyStatus.LOCKED) {
            return Result.failure(IllegalStateException("已锁定归档专题不可新增分组"))
        }
        if (study.doseGroupLabels.size >= 8) {
            return Result.failure(IllegalArgumentException("单个专题最多支持 8 个实验组"))
        }
        val cleanLabel = newGroupLabel.trim().take(60)
        if (cleanLabel.isBlank()) {
            return Result.failure(IllegalArgumentException("实验组名称不可为空"))
        }
        val updatedGroups = study.doseGroupLabels + cleanLabel
        studiesFlow.update { list ->
            list.map {
                if (it.id == study.id) it.copy(doseGroupLabels = updatedGroups, updatedAt = Timestamp.now()) else it
            }
        }
        appendAudit(
            category = AuditCategory.STUDY,
            action = AuditAction.UPDATE,
            entityType = "Study",
            entityId = study.id,
            entityLabel = study.studyCode,
            summary = "新增实验组「$cleanLabel」（当前共 ${updatedGroups.size} 组）",
            reason = reason,
            operatorName = operatorName,
            operatorId = userId,
            beforeData = "groups=${study.doseGroupLabels.size} (${study.doseGroupLabels.joinToString("; ").take(240)})",
            afterData = "groups=${updatedGroups.size} (+$cleanLabel)",
        )
        return Result.success(Unit)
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
        if (study.parsedStatus == StudyStatus.LOCKED) {
            return Result.failure(IllegalStateException("已锁定归档专题不可修改分组"))
        }
        val cleanCode = groupCode.trim().uppercase()
        val cleanLabel = newGroupLabel.trim().take(60)
        val cleanDose = newDoseMgKg.coerceIn(0.0, 50000.0)
        if (cleanCode.isBlank() || cleanLabel.isBlank() || reason.isBlank()) {
            return Result.failure(IllegalArgumentException("实验组名称及变更原因不可为空"))
        }
        val targetIdx = study.doseGroupLabels.indexOfFirst { label ->
            val idx = study.doseGroupLabels.indexOf(label)
            com.example.data.model.CohortGroupHelper.extractGroupCode(label, idx).equals(cleanCode, ignoreCase = true)
        }
        if (targetIdx < 0) {
            return Result.failure(IllegalArgumentException("未找到待修改的实验组 ($cleanCode)"))
        }
        val oldLabel = study.doseGroupLabels[targetIdx]
        val updatedGroups = study.doseGroupLabels.toMutableList().apply {
            this[targetIdx] = cleanLabel
        }
        val now = Timestamp.now()
        studiesFlow.update { list ->
            list.map { if (it.id == study.id) it.copy(doseGroupLabels = updatedGroups, updatedAt = now) else it }
        }
        var syncedCount = 0
        animalsFlow.update { list ->
            list.map { animal ->
                if (animal.studyId == study.id && animal.groupCode.equals(cleanCode, ignoreCase = true)) {
                    syncedCount += 1
                    animal.copy(groupLabel = cleanLabel, doseLevelMgKg = cleanDose, updatedAt = now)
                } else {
                    animal
                }
            }
        }
        appendAudit(
            category = AuditCategory.STUDY,
            action = AuditAction.UPDATE,
            entityType = "StudyCohort",
            entityId = study.id,
            entityLabel = "${study.studyCode} / $cleanCode",
            summary = "修改实验组 $cleanCode：「$cleanLabel」（同步 $syncedCount 只动物）",
            reason = reason.trim().take(200),
            operatorName = operatorName,
            operatorId = userId,
            beforeData = "label=$oldLabel",
            afterData = "label=$cleanLabel, dose=${cleanDose}mg/kg, syncedAnimals=$syncedCount",
        )
        return Result.success(Unit)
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
        if (study.parsedStatus == StudyStatus.LOCKED) {
            return Result.failure(IllegalStateException("已锁定归档专题不可删除分组"))
        }
        if (study.doseGroupLabels.size <= 1) {
            return Result.failure(IllegalArgumentException("至少需保留 1 个实验组"))
        }
        if (reason.isBlank()) {
            return Result.failure(IllegalArgumentException("移除实验组需填写 GLP 原因"))
        }
        val cleanCode = groupCodeToRemove.trim().uppercase()
        val targetIdx = study.doseGroupLabels.indexOfFirst { label ->
            val idx = study.doseGroupLabels.indexOf(label)
            com.example.data.model.CohortGroupHelper.extractGroupCode(label, idx).equals(cleanCode, ignoreCase = true)
        }
        if (targetIdx < 0) {
            return Result.failure(IllegalArgumentException("未找到待移除的实验组 ($cleanCode)"))
        }
        val removedLabel = study.doseGroupLabels[targetIdx]
        val updatedGroups = study.doseGroupLabels.toMutableList().apply { removeAt(targetIdx) }
        val currentAnimalsInGroup = animalsFlow.value.filter {
            it.studyId == study.id && it.groupCode.equals(cleanCode, ignoreCase = true)
        }
        if (currentAnimalsInGroup.isNotEmpty()) {
            if (reassignTargetCode.isNullOrBlank() || reassignTargetLabel.isNullOrBlank() ||
                reassignTargetCode.equals(cleanCode, ignoreCase = true)
            ) {
                return Result.failure(IllegalArgumentException("该组尚有 ${currentAnimalsInGroup.size} 只动物，请指定有效的接收组别"))
            }
        }
        val targetCode = reassignTargetCode?.trim()?.take(20).orEmpty()
        val targetLabel = reassignTargetLabel?.trim()?.take(60).orEmpty()
        val targetDose = (reassignTargetDoseMgKg ?: 0.0).coerceIn(0.0, 50000.0)
        val now = Timestamp.now()

        studiesFlow.update { list ->
            list.map { if (it.id == study.id) it.copy(doseGroupLabels = updatedGroups, updatedAt = now) else it }
        }
        if (currentAnimalsInGroup.isNotEmpty()) {
            animalsFlow.update { list ->
                list.map { animal ->
                    if (animal.studyId == study.id && animal.groupCode.equals(cleanCode, ignoreCase = true)) {
                        animal.copy(
                            groupCode = targetCode,
                            groupLabel = targetLabel,
                            doseLevelMgKg = targetDose,
                            updatedAt = now,
                        )
                    } else {
                        animal
                    }
                }.sortedWith(compareBy<AnimalSubject> { a -> a.groupCode }.thenBy { a -> a.animalCode })
            }
        }
        appendAudit(
            category = AuditCategory.STUDY,
            action = AuditAction.DELETE,
            entityType = "StudyCohort",
            entityId = study.id,
            entityLabel = "${study.studyCode} / $cleanCode",
            summary = if (currentAnimalsInGroup.isNotEmpty()) {
                "移除实验组「$removedLabel」并将 ${currentAnimalsInGroup.size} 只动物转入 $targetCode"
            } else {
                "移除空实验组「$removedLabel」（剩余 ${updatedGroups.size} 组）"
            },
            reason = reason.trim().take(200),
            operatorName = operatorName,
            operatorId = userId,
            beforeData = "groups=${study.doseGroupLabels.size}, removed=$removedLabel",
            afterData = if (currentAnimalsInGroup.isNotEmpty()) {
                "groups=${updatedGroups.size}, reassigned=${currentAnimalsInGroup.size} -> $targetCode"
            } else {
                "groups=${updatedGroups.size} (-$cleanCode)"
            },
        )
        return Result.success(Unit)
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
        val targetStatus = if (lockStudy) StudyStatus.LOCKED.code else study.status
        val now = Timestamp.now()
        val cleanSigner = signedByUsername.trim().take(120).ifBlank { operatorName.take(120) }
        studiesFlow.update { list ->
            list.map {
                if (it.id == study.id) {
                    it.copy(
                        qaSigned = true,
                        status = targetStatus,
                        signedByUsername = cleanSigner,
                        signatureMeaning = signatureMeaning.trim().take(80),
                        signedAt = now,
                        updatedAt = now,
                    )
                } else it
            }
        }
        appendAudit(
            category = AuditCategory.E_SIGN,
            action = AuditAction.E_SIGN,
            entityType = "Study",
            entityId = study.id,
            entityLabel = study.studyCode,
            summary = if (lockStudy) "电子签名批准并锁定归档专题 ${study.studyCode}" else "电子签名复核专题 ${study.studyCode}",
            reason = reason,
            operatorName = operatorName,
            operatorId = userId,
            signatureMeaning = signatureMeaning,
            signedByUsername = cleanSigner,
            beforeData = "qaSigned=${study.qaSigned}, status=${study.status}",
            afterData = "qaSigned=true, status=$targetStatus, signer=$cleanSigner",
        )
        return Result.success(Unit)
    }

    override suspend fun enrollAnimal(userId: String, animal: AnimalSubject, operatorName: String): Result<String> {
        if (animal.studyId.isBlank()) {
            return Result.failure(IllegalArgumentException("必须先关联实验专题"))
        }
        if (animal.animalCode.trim().length !in 1..30) {
            return Result.failure(IllegalArgumentException("动物编号需为 1-30 个字符"))
        }
        if (animal.species.trim().length !in 1..50) {
            return Result.failure(IllegalArgumentException("物种需为 1-50 个字符"))
        }
        if (animal.strain.trim().length !in 1..50) {
            return Result.failure(IllegalArgumentException("品系需为 1-50 个字符"))
        }
        if (animal.birthDate.trim().length !in 4..30) {
            return Result.failure(IllegalArgumentException("出生日期格式无效"))
        }
        if (animal.baselineWeightG <= 0.0) {
            return Result.failure(IllegalArgumentException("基线体重必须大于 0 g"))
        }
        val resolvedSource = animal.source.trim().ifBlank { "维通利华 Charles River" }
        if (resolvedSource.length !in 1..80) {
            return Result.failure(IllegalArgumentException("动物来源需为 1-80 个字符"))
        }
        val id = nextId("an")
        val now = Timestamp.now()
        val created = animal.copy(
            id = id,
            source = resolvedSource,
            healthStatus = animal.parsedHealthStatus.code,
            createdAt = now,
            updatedAt = now,
        )
        animalsFlow.update { (it + created).sortedWith(compareBy<AnimalSubject> { a -> a.groupCode }.thenBy { a -> a.animalCode }) }
        appendAudit(
            category = AuditCategory.ANIMAL,
            action = AuditAction.CREATE,
            entityType = "AnimalSubject",
            entityId = id,
            entityLabel = "${created.studyCode} / ${created.animalCode}",
            summary = "录入受试动物 ${created.animalCode} (${created.species} · ${created.strain}, 来源 $resolvedSource, ${created.parsedSex.labelZh}, 健康 ${created.parsedHealthStatus.labelZh}, ${created.groupCode}, 基线 ${created.baselineWeightG}g)",
            reason = "受试动物信息登记与专题入组分配",
            operatorName = operatorName,
            operatorId = userId,
            beforeData = "(未建档)",
            afterData = "ID=${created.animalCode}, Source=$resolvedSource, Sex=${created.parsedSex.code}, Weight=${created.baselineWeightG}g, Health=${created.parsedHealthStatus.code}, Study=${created.studyCode}, Group=${created.groupCode}, Cage=${created.cageId}",
        )
        return Result.success(id)
    }

    override suspend fun updateAnimalStatus(
        userId: String,
        animal: AnimalSubject,
        newStatus: AnimalStatus,
        newCageId: String,
        reason: String,
        operatorName: String,
    ): Result<Unit> {
        animalsFlow.update { list ->
            list.map {
                if (it.id == animal.id) it.copy(status = newStatus.code, cageId = newCageId.trim(), updatedAt = Timestamp.now()) else it
            }
        }
        appendAudit(
            category = AuditCategory.ANIMAL,
            action = AuditAction.STATUS_CHANGE,
            entityType = "AnimalSubject",
            entityId = animal.id,
            entityLabel = "${animal.studyCode} / ${animal.animalCode}",
            summary = "动物状态更新为 ${newStatus.labelZh}，笼位 $newCageId",
            reason = reason,
            operatorName = operatorName,
            operatorId = userId,
            beforeData = "status=${animal.status}, cageId=${animal.cageId}",
            afterData = "status=${newStatus.code}, cageId=${newCageId.trim()}",
        )
        return Result.success(Unit)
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
        val gCode = targetGroupCode.trim().take(20)
        val gLabel = targetGroupLabel.trim().take(60)
        val dose = targetDoseMgKg.coerceIn(0.0, 50000.0)
        val cage = newCageId.trim().take(30).ifBlank { animal.cageId }
        if (gCode.isBlank() || gLabel.isBlank()) {
            return Result.failure(IllegalArgumentException("目标实验组不可为空"))
        }
        val now = Timestamp.now()
        animalsFlow.update { list ->
            list.map {
                if (it.id == animal.id) {
                    it.copy(
                        groupCode = gCode,
                        groupLabel = gLabel,
                        doseLevelMgKg = dose,
                        cageId = cage,
                        updatedAt = now,
                    )
                } else it
            }.sortedWith(compareBy<AnimalSubject> { a -> a.groupCode }.thenBy { a -> a.animalCode })
        }
        appendAudit(
            category = AuditCategory.ANIMAL,
            action = AuditAction.UPDATE,
            entityType = "AnimalSubject",
            entityId = animal.id,
            entityLabel = "${animal.studyCode} / ${animal.animalCode}",
            summary = "动物分组调整：${animal.groupCode} -> $gCode ($gLabel, $dose mg/kg)",
            reason = reason,
            operatorName = operatorName,
            operatorId = userId,
            beforeData = "group=${animal.groupCode} (${animal.doseLevelMgKg}mg/kg), cage=${animal.cageId}",
            afterData = "group=$gCode (${dose}mg/kg), cage=$cage",
        )
        return Result.success(Unit)
    }

    override suspend fun batchAssignAnimalGroups(
        userId: String,
        assignments: List<AnimalGroupAssignment>,
        reason: String,
        operatorName: String,
    ): Result<Unit> {
        if (assignments.isEmpty()) {
            return Result.failure(IllegalArgumentException("至少需要选择 1 只受试动物"))
        }
        val byId = assignments.associateBy { it.animal.id }
        val now = Timestamp.now()
        animalsFlow.update { list ->
            list.map { animal ->
                val item = byId[animal.id]
                if (item != null) {
                    animal.copy(
                        groupCode = item.targetGroupCode.trim().take(20),
                        groupLabel = item.targetGroupLabel.trim().take(60),
                        doseLevelMgKg = item.targetDoseMgKg.coerceIn(0.0, 50000.0),
                        cageId = item.targetCageId.trim().take(30).ifBlank { animal.cageId },
                        updatedAt = now,
                    )
                } else animal
            }.sortedWith(compareBy<AnimalSubject> { a -> a.groupCode }.thenBy { a -> a.animalCode })
        }
        val first = assignments.first()
        val groupCounts = assignments.groupingBy { it.targetGroupCode }.eachCount()
            .entries.sortedBy { it.key }.joinToString(", ") { "${it.key}:${it.value}" }
        val beforeSummary = assignments.take(6).joinToString(", ") { "${it.animal.animalCode}:${it.animal.groupCode}" }
        appendAudit(
            category = AuditCategory.ANIMAL,
            action = AuditAction.UPDATE,
            entityType = "AnimalCohort",
            entityId = first.animal.studyId,
            entityLabel = first.animal.studyCode,
            summary = "批量分配 ${assignments.size} 只受试动物至实验组 ($groupCounts)",
            reason = reason,
            operatorName = operatorName,
            operatorId = userId,
            beforeData = "count=${assignments.size} [$beforeSummary]",
            afterData = "groups=($groupCounts)",
        )
        return Result.success(Unit)
    }

    override suspend fun recordInLifeData(
        userId: String,
        record: InLifeRecord,
        operatorName: String,
        eSign: ESignSubmissionMetadata?,
    ): Result<String> {
        val id = nextId("il")
        val now = Timestamp.now()
        val hasSignature = eSign != null && eSign.isSigned
        val priorAnimal = animalsFlow.value.firstOrNull { it.id == record.animalId }
        val created = record.copy(
            id = id,
            signedByUsername = eSign?.signedByUsername?.trim()?.take(120).orEmpty(),
            signatureMeaning = eSign?.signatureMeaning?.trim()?.take(80).orEmpty(),
            signedAt = if (hasSignature) now else null,
            createdAt = now,
            updatedAt = now,
        )
        inLifeFlow.update { listOf(created) + it }
        if (record.parsedType == InLifeRecordType.BODY_WEIGHT && record.bodyWeightG > 0.0) {
            animalsFlow.update { list ->
                list.map {
                    if (it.id == record.animalId) it.copy(latestWeightG = record.bodyWeightG, updatedAt = now) else it
                }
            }
        }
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
        val beforeContext = when (record.parsedType) {
            InLifeRecordType.BODY_WEIGHT -> "priorLatestWt=${priorAnimal?.latestWeightG ?: 0.0}g (新增体重记录)"
            InLifeRecordType.DOSING -> "targetProtocolDose=${priorAnimal?.doseLevelMgKg ?: record.doseTargetMgKg}mg/kg (新增给药记录)"
            else -> "(新增在体采集 ${record.parsedType.code})"
        }
        appendAudit(
            category = AuditCategory.IN_LIFE,
            action = AuditAction.CREATE,
            entityType = "InLifeRecord",
            entityId = id,
            entityLabel = "${record.studyCode} / ${record.animalCode} (${record.parsedType.code})",
            summary = summaryText,
            reason = eSign?.reason?.trim()?.takeIf { it.isNotBlank() }?.take(200) ?: "在体实验笼旁采集录入",
            operatorName = operatorName,
            operatorId = userId,
            signatureMeaning = eSign?.signatureMeaning.orEmpty(),
            signedByUsername = eSign?.signedByUsername.orEmpty(),
            beforeData = beforeContext,
            afterData = created.clinicalSnapshot(),
        )
        return Result.success(id)
    }

    override suspend fun updateInLifeRecord(
        userId: String,
        existingRecord: InLifeRecord,
        updatedRecord: InLifeRecord,
        reason: String,
        operatorName: String,
        eSign: ESignSubmissionMetadata?,
    ): Result<Unit> {
        if (existingRecord.id.isBlank()) {
            return Result.failure(IllegalArgumentException("记录 ID 不能为空"))
        }
        if (existingRecord.qaSigned) {
            return Result.failure(IllegalStateException("该在体记录已完成 QA 电子签名锁定，禁止修订"))
        }
        val cleanReason = eSign?.reason?.trim()?.takeIf { it.isNotBlank() } ?: reason.trim()
        if (cleanReason.isBlank()) {
            return Result.failure(IllegalArgumentException("修改临床数据必须填写 GLP 变更原因"))
        }
        val now = Timestamp.now()
        val hasSignature = eSign != null && eSign.isSigned
        val merged = existingRecord.copy(
            studyDay = updatedRecord.studyDay.coerceIn(-30L, 1095L),
            bodyWeightG = updatedRecord.bodyWeightG.coerceIn(0.0, 100000.0),
            bodyTempC = updatedRecord.bodyTempC.coerceIn(0.0, 50.0),
            foodGivenG = updatedRecord.foodGivenG.coerceIn(0.0, 50000.0),
            foodRemainingG = updatedRecord.foodRemainingG.coerceIn(0.0, 50000.0),
            obsCategory = updatedRecord.obsCategory.take(60),
            obsFinding = updatedRecord.obsFinding.take(120),
            obsSeverity = updatedRecord.parsedSeverity.code,
            doseTargetMgKg = updatedRecord.doseTargetMgKg.coerceIn(0.0, 50000.0),
            doseVolumeMl = updatedRecord.doseVolumeMl.coerceIn(0.0, 5000.0),
            doseRoute = updatedRecord.doseRoute.take(30),
            testArticleLot = updatedRecord.testArticleLot.take(50),
            notes = updatedRecord.notes.take(300),
            signedByUsername = if (hasSignature) eSign!!.signedByUsername.trim().take(120) else existingRecord.signedByUsername,
            signatureMeaning = if (hasSignature) eSign!!.signatureMeaning.trim().take(80) else existingRecord.signatureMeaning,
            signedAt = if (hasSignature) now else existingRecord.signedAt,
            updatedAt = now,
        )
        inLifeFlow.update { list ->
            list.map { if (it.id == existingRecord.id) merged else it }
        }
        if (merged.parsedType == InLifeRecordType.BODY_WEIGHT && merged.bodyWeightG > 0.0) {
            animalsFlow.update { list ->
                list.map {
                    if (it.id == merged.animalId) it.copy(latestWeightG = merged.bodyWeightG, updatedAt = now) else it
                }
            }
        }
        val summaryText = when (merged.parsedType) {
            InLifeRecordType.BODY_WEIGHT -> "修订体重数据：${existingRecord.bodyWeightG}g -> ${merged.bodyWeightG}g (Day ${merged.studyDay})"
            InLifeRecordType.FEEDING -> "修订摄食量：投喂 ${merged.foodGivenG}g / 剩料 ${merged.foodRemainingG}g / 净摄食 ${String.format(java.util.Locale.US, "%.1f", merged.computedFoodConsumedG)}g"
            InLifeRecordType.DOSING -> "修订给药数据：${merged.doseTargetMgKg}mg/kg · ${merged.doseVolumeMl}mL (${merged.doseRoute})"
            InLifeRecordType.TEMPERATURE -> "修订体温：${existingRecord.bodyTempC}°C -> ${merged.bodyTempC}°C"
            else -> "修订在体记录 (${merged.parsedType.labelZh} Day ${merged.studyDay})"
        }
        appendAudit(
            category = AuditCategory.IN_LIFE,
            action = AuditAction.UPDATE,
            entityType = "InLifeRecord",
            entityId = existingRecord.id,
            entityLabel = "${existingRecord.studyCode} / ${existingRecord.animalCode} (${existingRecord.parsedType.code})",
            summary = summaryText,
            reason = cleanReason.take(200),
            operatorName = operatorName,
            operatorId = userId,
            signatureMeaning = eSign?.signatureMeaning.orEmpty(),
            signedByUsername = eSign?.signedByUsername.orEmpty(),
            beforeData = existingRecord.clinicalSnapshot(),
            afterData = merged.clinicalSnapshot(),
        )
        return Result.success(Unit)
    }

    override suspend fun signOffInLifeRecord(
        userId: String,
        record: InLifeRecord,
        signatureMeaning: String,
        reason: String,
        operatorName: String,
        signedByUsername: String,
    ): Result<Unit> {
        val now = Timestamp.now()
        val cleanSigner = signedByUsername.trim().take(120).ifBlank { operatorName.take(120) }
        inLifeFlow.update { list ->
            list.map {
                if (it.id == record.id) {
                    it.copy(
                        qaSigned = true,
                        signedByUsername = cleanSigner,
                        signatureMeaning = signatureMeaning.trim().take(80),
                        signedAt = now,
                        updatedAt = now,
                    )
                } else it
            }
        }
        appendAudit(
            category = AuditCategory.E_SIGN,
            action = AuditAction.E_SIGN,
            entityType = "InLifeRecord",
            entityId = record.id,
            entityLabel = "${record.studyCode} / ${record.animalCode} (Day ${record.studyDay})",
            summary = "电子签名核准在体记录 (${record.parsedType.labelZh})",
            reason = reason,
            operatorName = operatorName,
            operatorId = userId,
            signatureMeaning = signatureMeaning,
            signedByUsername = cleanSigner,
            beforeData = "qaSigned=false, ${record.parsedType.code} D${record.studyDay}",
            afterData = "qaSigned=true, signer=$cleanSigner",
        )
        return Result.success(Unit)
    }

    override suspend fun createClinPathSample(
        userId: String,
        sample: ClinPathSample,
        operatorName: String,
        eSign: ESignSubmissionMetadata?,
    ): Result<String> {
        if (sample.studyId.isBlank()) {
            return Result.failure(IllegalArgumentException("临检数据必须关联有效实验专题 (studyId)"))
        }
        if (sample.animalId.isBlank() || sample.animalCode.isBlank()) {
            return Result.failure(IllegalArgumentException("临检数据必须关联特定受试动物 ID (animalId)"))
        }
        if (sample.sampleCode.trim().length !in 2..40) {
            return Result.failure(IllegalArgumentException("样本编号需为 2-40 个字符"))
        }
        if (sample.studyDay !in -30L..1095L) {
            return Result.failure(IllegalArgumentException("实验天数需在 -30 至 1095 天之间"))
        }
        if (sample.wbc !in 0.0..500.0 || sample.rbc !in 0.0..50.0 || sample.hgb !in 0.0..400.0 || sample.plt !in 0.0..5000.0 ||
            sample.alt !in 0.0..10000.0 || sample.ast !in 0.0..10000.0 || sample.bun !in 0.0..500.0 || sample.crea !in 0.0..5000.0
        ) {
            return Result.failure(IllegalArgumentException("血液学或生化指标数值超出合规校验范围"))
        }
        val id = nextId("cp")
        val now = Timestamp.now()
        val hasSignature = eSign != null && eSign.isSigned
        val created = sample.copy(
            id = id,
            signedByUsername = eSign?.signedByUsername?.trim()?.take(120).orEmpty(),
            signatureMeaning = eSign?.signatureMeaning?.trim()?.take(80).orEmpty(),
            signedAt = if (hasSignature) now else null,
            createdAt = now,
            updatedAt = now,
        )
        clinPathFlow.update { listOf(created) + it }
        appendAudit(
            category = AuditCategory.CLINPATH,
            action = AuditAction.CREATE,
            entityType = "ClinPathSample",
            entityId = id,
            entityLabel = "${sample.sampleCode} (${sample.animalCode})",
            summary = "登记${sample.parsedPanel.labelZh}样本 (${sample.matrix}, Day ${sample.studyDay}, 动物ID ${sample.animalCode})",
            reason = eSign?.reason?.trim()?.takeIf { it.isNotBlank() }?.take(200) ?: "临床病理样本接收与检测",
            operatorName = operatorName,
            operatorId = userId,
            signatureMeaning = eSign?.signatureMeaning.orEmpty(),
            signedByUsername = eSign?.signedByUsername.orEmpty(),
            beforeData = "(新样本录入)",
            afterData = "AnimalID=${sample.animalId} (${sample.animalCode}) | ${created.metricsSnapshot()}".take(600),
        )
        return Result.success(id)
    }

    override suspend fun updateClinPathSample(
        userId: String,
        existingSample: ClinPathSample,
        updatedSample: ClinPathSample,
        reason: String,
        operatorName: String,
        eSign: ESignSubmissionMetadata?,
    ): Result<Unit> {
        if (existingSample.qaSigned) {
            return Result.failure(IllegalStateException("该临检报告已完成电子签名锁定，不可修改"))
        }
        if (reason.trim().isBlank()) {
            return Result.failure(IllegalArgumentException("修改临床病理数据必须填写 GLP 变更原因"))
        }
        val now = Timestamp.now()
        val hasSignature = eSign != null && eSign.isSigned
        val merged = existingSample.copy(
            matrix = updatedSample.matrix.trim().take(40),
            panel = updatedSample.parsedPanel.code,
            studyDay = updatedSample.studyDay.coerceIn(-30L, 1095L),
            status = updatedSample.parsedStatus.code,
            wbc = updatedSample.wbc.coerceIn(0.0, 500.0),
            rbc = updatedSample.rbc.coerceIn(0.0, 50.0),
            hgb = updatedSample.hgb.coerceIn(0.0, 400.0),
            plt = updatedSample.plt.coerceIn(0.0, 5000.0),
            alt = updatedSample.alt.coerceIn(0.0, 10000.0),
            ast = updatedSample.ast.coerceIn(0.0, 10000.0),
            bun = updatedSample.bun.coerceIn(0.0, 500.0),
            crea = updatedSample.crea.coerceIn(0.0, 5000.0),
            abnormalFlags = updatedSample.abnormalFlags.take(120),
            notes = updatedSample.notes.take(300),
            signedByUsername = if (hasSignature) eSign?.signedByUsername?.trim()?.take(120).orEmpty() else existingSample.signedByUsername,
            signatureMeaning = if (hasSignature) eSign?.signatureMeaning?.trim()?.take(80).orEmpty() else existingSample.signatureMeaning,
            signedAt = if (hasSignature) now else existingSample.signedAt,
            updatedAt = now,
        )
        clinPathFlow.update { list ->
            list.map { if (it.id == existingSample.id) merged else it }
        }
        appendAudit(
            category = AuditCategory.CLINPATH,
            action = AuditAction.UPDATE,
            entityType = "ClinPathSample",
            entityId = existingSample.id,
            entityLabel = "${existingSample.sampleCode} (${existingSample.animalCode})",
            summary = "修改临检样本 ${existingSample.sampleCode} (${merged.parsedPanel.labelZh}, Day ${merged.studyDay})",
            reason = reason.trim().take(200),
            operatorName = operatorName,
            operatorId = userId,
            signatureMeaning = eSign?.signatureMeaning.orEmpty(),
            signedByUsername = eSign?.signedByUsername.orEmpty(),
            beforeData = existingSample.metricsSnapshot(),
            afterData = merged.metricsSnapshot(),
        )
        return Result.success(Unit)
    }

    override suspend fun signOffClinPathSample(
        userId: String,
        sample: ClinPathSample,
        signatureMeaning: String,
        reason: String,
        operatorName: String,
        signedByUsername: String,
    ): Result<Unit> {
        val now = Timestamp.now()
        val cleanSigner = signedByUsername.trim().take(120).ifBlank { operatorName.take(120) }
        clinPathFlow.update { list ->
            list.map {
                if (it.id == sample.id) {
                    it.copy(
                        qaSigned = true,
                        status = ClinPathStatus.VERIFIED.code,
                        signedByUsername = cleanSigner,
                        signatureMeaning = signatureMeaning.trim().take(80),
                        signedAt = now,
                        updatedAt = now,
                    )
                } else it
            }
        }
        appendAudit(
            category = AuditCategory.E_SIGN,
            action = AuditAction.E_SIGN,
            entityType = "ClinPathSample",
            entityId = sample.id,
            entityLabel = sample.sampleCode,
            summary = "电子签名复核临床病理报告 ${sample.sampleCode} (${sample.parsedPanel.labelZh})",
            reason = reason,
            operatorName = operatorName,
            operatorId = userId,
            signatureMeaning = signatureMeaning,
            signedByUsername = cleanSigner,
            beforeData = "qaSigned=false, ${sample.metricsSnapshot().take(250)}",
            afterData = "qaSigned=true, status=VERIFIED, signer=$cleanSigner",
        )
        return Result.success(Unit)
    }

    override suspend fun createTestArticle(
        userId: String,
        article: TestArticle,
        operatorName: String,
    ): Result<String> {
        val id = nextId("ta")
        val now = Timestamp.now()
        val created = article.copy(id = id, createdAt = now, updatedAt = now)
        testArticlesFlow.update { (it + created).sortedBy { a -> a.compoundCode } }
        appendAudit(
            category = AuditCategory.TEST_ARTICLE,
            action = AuditAction.CREATE,
            entityType = "TestArticle",
            entityId = id,
            entityLabel = "${article.compoundCode} / ${article.lotNumber}",
            summary = "供试品入库 ${article.name} (${article.balanceQty}${article.unit}, 纯度 ${article.purityPct}%)",
            reason = "供试品库房验收入库",
            operatorName = operatorName,
            operatorId = userId,
            beforeData = "(新批号入库)",
            afterData = "${article.compoundCode} | ${article.lotNumber} | ${article.balanceQty}${article.unit} | COA=${article.parsedCoaStatus.code}",
        )
        return Result.success(id)
    }

    override suspend fun dispenseTestArticle(
        userId: String,
        article: TestArticle,
        dispenseQty: Double,
        reason: String,
        operatorName: String,
        eSign: ESignSubmissionMetadata?,
    ): Result<Unit> {
        if (dispenseQty <= 0.0 || dispenseQty > article.balanceQty) {
            return Result.failure(IllegalArgumentException("领用数量必须大于 0 且不超过当前余量 (${article.balanceQty} ${article.unit})"))
        }
        val cleanReason = eSign?.reason?.trim()?.takeIf { it.isNotBlank() } ?: reason.trim()
        val newBalance = ((article.balanceQty - dispenseQty) * 100.0).toLong() / 100.0
        val updatedNotes = "最近领用 ${dispenseQty}${article.unit}: $cleanReason".take(300)
        testArticlesFlow.update { list ->
            list.map {
                if (it.id == article.id) it.copy(balanceQty = newBalance, notes = updatedNotes, updatedAt = Timestamp.now()) else it
            }
        }
        appendAudit(
            category = AuditCategory.TEST_ARTICLE,
            action = AuditAction.DISPENSE,
            entityType = "TestArticle",
            entityId = article.id,
            entityLabel = "${article.compoundCode} / ${article.lotNumber}",
            summary = "领用供试品 ${dispenseQty}${article.unit}，剩余 ${newBalance}${article.unit}",
            reason = cleanReason,
            operatorName = operatorName,
            operatorId = userId,
            signatureMeaning = eSign?.signatureMeaning.orEmpty(),
            signedByUsername = eSign?.signedByUsername.orEmpty(),
            beforeData = "balance=${article.balanceQty}${article.unit}",
            afterData = "balance=${newBalance}${article.unit} (-$dispenseQty${article.unit})",
        )
        return Result.success(Unit)
    }

    override suspend fun seedStandardGlpDemoStudy(userId: String, operatorName: String): Result<Unit> {
        populateInitialDemoData(operatorName)
        return Result.success(Unit)
    }
}
