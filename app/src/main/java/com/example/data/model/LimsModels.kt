package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class StudyType(val code: String, val labelZh: String) {
    TOX("TOX", "毒理学 (TOX)"),
    PK("PK", "药代动力学 (PK)"),
    SAFETY_PHARM("SAFETY_PHARM", "安全药理"),
    REPRO("REPRO", "生殖毒性");

    companion object {
        fun fromRaw(raw: String): StudyType = entries.firstOrNull { it.code == raw } ?: TOX
    }
}

enum class GlpStatus(val code: String, val labelZh: String) {
    GLP("GLP", "GLP合规"),
    NON_GLP("NON_GLP", "非GLP探索");

    companion object {
        fun fromRaw(raw: String): GlpStatus = entries.firstOrNull { it.code == raw } ?: GLP
    }
}

enum class StudyStatus(val code: String, val labelZh: String) {
    PROTOCOL("PROTOCOL", "方案阶段"),
    IN_LIFE("IN_LIFE", "在体实验"),
    REPORTING("REPORTING", "总结报告"),
    LOCKED("LOCKED", "已锁定归档");

    companion object {
        fun fromRaw(raw: String): StudyStatus = entries.firstOrNull { it.code == raw } ?: PROTOCOL
    }
}

enum class AnimalSex(val code: String, val labelZh: String) {
    M("M", "雄性 (♂)"),
    F("F", "雌性 (♀)");

    companion object {
        fun fromRaw(raw: String): AnimalSex = entries.firstOrNull { it.code == raw } ?: M
    }
}

enum class AnimalStatus(val code: String, val labelZh: String) {
    QUARANTINE("QUARANTINE", "检疫隔离"),
    ACTIVE("ACTIVE", "在组给药"),
    RECOVERY("RECOVERY", "恢复期"),
    MORIBUND("MORIBUND", "濒死安乐死"),
    SACRIFICED("SACRIFICED", "计划剖检"),
    FOUND_DEAD("FOUND_DEAD", "意外死亡");

    companion object {
        fun fromRaw(raw: String): AnimalStatus = entries.firstOrNull { it.code == raw } ?: ACTIVE
    }
}

enum class AnimalHealthStatus(val code: String, val labelZh: String) {
    HEALTHY("HEALTHY", "健康良好"),
    OBSERVATION("OBSERVATION", "检疫待观"),
    MILD_SYMPTOM("MILD_SYMPTOM", "轻微体征"),
    RECOVERING("RECOVERING", "恢复观察"),
    CRITICAL("CRITICAL", "异常警戒");

    companion object {
        fun fromRaw(raw: String): AnimalHealthStatus = entries.firstOrNull { it.code == raw } ?: HEALTHY
    }
}

enum class InLifeRecordType(val code: String, val labelZh: String) {
    BODY_WEIGHT("BODY_WEIGHT", "体重与摄食"),
    CLINICAL_OBS("CLINICAL_OBS", "临床症状观察"),
    DOSING("DOSING", "给药核对"),
    FEEDING("FEEDING", "喂食与饮水"),
    TEMPERATURE("TEMPERATURE", "体温测量"),
    QUARANTINE("QUARANTINE", "检疫观察");

    companion object {
        fun fromRaw(raw: String): InLifeRecordType = entries.firstOrNull { it.code == raw } ?: BODY_WEIGHT
    }
}

enum class ObsSeverity(val code: String, val labelZh: String) {
    NONE("NONE", "无异常"),
    MILD("MILD", "轻度 (1级)"),
    MODERATE("MODERATE", "中度 (2级)"),
    SEVERE("SEVERE", "重度 (3级)");

    companion object {
        fun fromRaw(raw: String): ObsSeverity = entries.firstOrNull { it.code == raw } ?: NONE
    }
}

enum class ClinPathPanel(val code: String, val labelZh: String) {
    HEMATOLOGY("HEMATOLOGY", "血常规 (HEM)"),
    BIOCHEMISTRY("BIOCHEMISTRY", "血生化 (CHEM)"),
    COAGULATION("COAGULATION", "凝血功能"),
    URINALYSIS("URINALYSIS", "尿液分析");

    companion object {
        fun fromRaw(raw: String): ClinPathPanel = entries.firstOrNull { it.code == raw } ?: HEMATOLOGY
    }
}

enum class ClinPathStatus(val code: String, val labelZh: String) {
    COLLECTED("COLLECTED", "已采样"),
    IN_ANALYSIS("IN_ANALYSIS", "检测中"),
    VERIFIED("VERIFIED", "已复核");

    companion object {
        fun fromRaw(raw: String): ClinPathStatus = entries.firstOrNull { it.code == raw } ?: COLLECTED
    }
}

enum class CoaStatus(val code: String, val labelZh: String) {
    APPROVED("APPROVED", "COA已放行"),
    QUARANTINE("QUARANTINE", "待检隔离"),
    EXPIRED("EXPIRED", "已过期");

    companion object {
        fun fromRaw(raw: String): CoaStatus = entries.firstOrNull { it.code == raw } ?: APPROVED
    }
}

enum class AuditCategory(val code: String, val labelZh: String) {
    STUDY("STUDY", "专题管理"),
    ANIMAL("ANIMAL", "动物队列"),
    IN_LIFE("IN_LIFE", "在体采集"),
    CLINPATH("CLINPATH", "临床病理"),
    TEST_ARTICLE("TEST_ARTICLE", "供试品"),
    E_SIGN("E_SIGN", "电子签名"),
    ORGANIZATION("ORGANIZATION", "组织架构");

    companion object {
        fun fromRaw(raw: String): AuditCategory = entries.firstOrNull { it.code == raw } ?: STUDY
    }
}

enum class AuditAction(val code: String, val labelZh: String) {
    CREATE("CREATE", "新建"),
    UPDATE("UPDATE", "修改"),
    STATUS_CHANGE("STATUS_CHANGE", "状态变更"),
    DISPENSE("DISPENSE", "领用出库"),
    E_SIGN("E_SIGN", "电子签名"),
    DELETE("DELETE", "删除");

    companion object {
        fun fromRaw(raw: String): AuditAction = entries.firstOrNull { it.code == raw } ?: CREATE
    }
}

@Keep
@IgnoreExtraProperties
data class LabProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val roleTitle: String = "专题负责人 (Study Director)",
    val department: String = "非临床安全评价中心",
    val eSignSalt: String = "",
    val eSignPasswordHash: String = "",
    val activeOrgId: String = "",
    val activeOrgName: String = "",
    val activeOrgRole: String = OrgRole.ORG_OWNER.code,
    val accountTier: String = "COMMERCIAL",
    @get:Exclude val localUsername: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val hasESignCredential: Boolean
        get() = eSignSalt.isNotBlank() && eSignPasswordHash.isNotBlank()

    val parsedOrgRole: OrgRole
        get() = OrgRole.fromRaw(activeOrgRole)

    fun hasOrgPermission(permission: OrgPermission): Boolean =
        parsedOrgRole.hasPermission(permission)

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("userId", userId)
        put("displayName", displayName.take(60).ifBlank { "Lab Researcher" })
        put("email", email.take(120))
        put("roleTitle", roleTitle.take(60).ifBlank { "Study Director" })
        put("department", department.take(60).ifBlank { "Preclinical Lab" })
        if (eSignSalt.isNotBlank()) put("eSignSalt", eSignSalt.take(64))
        if (eSignPasswordHash.isNotBlank()) put("eSignPasswordHash", eSignPasswordHash.take(128))
        if (activeOrgId.isNotBlank()) put("activeOrgId", activeOrgId.take(128))
        if (activeOrgName.isNotBlank()) put("activeOrgName", activeOrgName.take(80))
        put("activeOrgRole", parsedOrgRole.code)
        put("accountTier", accountTier.take(24).ifBlank { "COMMERCIAL" })
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class Study(
    @DocumentId val id: String = "",
    val studyCode: String = "",
    val title: String = "",
    val studyType: String = StudyType.TOX.code,
    val species: String = "SD大鼠",
    val strain: String = "SPF级 Sprague-Dawley",
    val glpStatus: String = GlpStatus.GLP.code,
    val studyDirector: String = "",
    val status: String = StudyStatus.PROTOCOL.code,
    val startDate: String = "",
    val durationDays: Long = 28L,
    val doseGroupLabels: List<String> = emptyList(),
    val qaSigned: Boolean = false,
    val signedByUsername: String = "",
    val signatureMeaning: String = "",
    @ServerTimestamp val signedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedType: StudyType get() = StudyType.fromRaw(studyType)
    val parsedGlp: GlpStatus get() = GlpStatus.fromRaw(glpStatus)
    val parsedStatus: StudyStatus get() = StudyStatus.fromRaw(status)

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("studyCode", studyCode.trim().take(40))
        put("title", title.trim().take(120))
        put("studyType", parsedType.code)
        put("species", species.trim().take(50))
        put("strain", strain.trim().take(50))
        put("glpStatus", parsedGlp.code)
        put("studyDirector", studyDirector.trim().take(60))
        put("status", parsedStatus.code)
        put("startDate", startDate.trim().take(30))
        put("durationDays", durationDays.coerceIn(1L, 1095L))
        put("doseGroupLabels", doseGroupLabels.take(8))
        put("qaSigned", qaSigned)
        if (signedByUsername.isNotBlank()) put("signedByUsername", signedByUsername.trim().take(120))
        if (signatureMeaning.isNotBlank()) put("signatureMeaning", signatureMeaning.trim().take(80))
        if (qaSigned || signedByUsername.isNotBlank()) put("signedAt", FieldValue.serverTimestamp())
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class AnimalSubject(
    @DocumentId val id: String = "",
    val studyId: String = "",
    val studyCode: String = "",
    val animalCode: String = "",
    val species: String = "",
    val strain: String = "",
    val sex: String = AnimalSex.M.code,
    val birthDate: String = "",
    val groupCode: String = "G1",
    val groupLabel: String = "G1: 溶媒对照组 (0 mg/kg)",
    val doseLevelMgKg: Double = 0.0,
    val cageId: String = "RACK-A-01",
    val rfidTag: String = "",
    val baselineWeightG: Double = 200.0,
    val latestWeightG: Double = 200.0,
    val status: String = AnimalStatus.ACTIVE.code,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val source: String = "维通利华 Charles River",
    val healthStatus: String = AnimalHealthStatus.HEALTHY.code,
) {
    val parsedSex: AnimalSex get() = AnimalSex.fromRaw(sex)
    val parsedStatus: AnimalStatus get() = AnimalStatus.fromRaw(status)
    val parsedHealthStatus: AnimalHealthStatus get() = AnimalHealthStatus.fromRaw(healthStatus)
    val weightChangePct: Double
        get() = if (baselineWeightG > 0.0) ((latestWeightG - baselineWeightG) / baselineWeightG) * 100.0 else 0.0

    fun toCreateMap(): Map<String, Any> = mapOf(
        "studyId" to studyId,
        "studyCode" to studyCode.take(40),
        "animalCode" to animalCode.trim().take(30),
        "species" to species.trim().take(50),
        "strain" to strain.trim().take(50),
        "sex" to parsedSex.code,
        "birthDate" to birthDate.trim().take(30),
        "groupCode" to groupCode.trim().take(20),
        "groupLabel" to groupLabel.trim().take(60),
        "doseLevelMgKg" to doseLevelMgKg.coerceIn(0.0, 50000.0),
        "cageId" to cageId.trim().take(30),
        "rfidTag" to rfidTag.trim().take(40),
        "baselineWeightG" to baselineWeightG.coerceIn(1.0, 100000.0),
        "latestWeightG" to latestWeightG.coerceIn(1.0, 100000.0),
        "status" to parsedStatus.code,
        "source" to source.trim().take(80).ifBlank { "维通利华 Charles River" },
        "healthStatus" to parsedHealthStatus.code,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

object AnimalDobHelper {
    private const val DATE_PATTERN = "yyyy-MM-dd"
    private val isoDateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun formatUtcMillis(utcMillis: Long): String {
        val sdf = java.text.SimpleDateFormat(DATE_PATTERN, java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }
        return sdf.format(java.util.Date(utcMillis))
    }

    fun parseToUtcMillis(birthDate: String): Long? {
        val clean = birthDate.trim()
        if (!isoDateRegex.matches(clean)) return null
        val sdf = java.text.SimpleDateFormat(DATE_PATTERN, java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
            isLenient = false
        }
        return runCatching { sdf.parse(clean)?.time }.getOrNull()
    }

    fun dateWeeksAgo(weeks: Int, nowMillis: Long = System.currentTimeMillis()): String {
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = nowMillis
            add(java.util.Calendar.DAY_OF_YEAR, -weeks * 7)
        }
        return formatUtcMillis(cal.timeInMillis)
    }

    fun ageWeeksOrNull(birthDate: String, nowMillis: Long = System.currentTimeMillis()): Int? {
        val dobMillis = parseToUtcMillis(birthDate) ?: return null
        val diffDays = ((nowMillis - dobMillis) / (1000L * 60L * 60L * 24L)).toInt()
        if (diffDays < 0) return null
        return diffDays / 7
    }
}

data class AnimalGroupAssignment(
    val animal: AnimalSubject,
    val targetGroupCode: String,
    val targetGroupLabel: String,
    val targetDoseMgKg: Double,
    val targetCageId: String = animal.cageId,
)

object CohortGroupHelper {
    private val doseRegex = Regex("(\\d+(?:\\.\\d+)?)\\s*mg/kg", RegexOption.IGNORE_CASE)
    private val trailingParenRegex = Regex("\\s*\\([^)]*\\)\\s*$")

    fun extractGroupCode(label: String, fallbackIndex: Int): String {
        val prefix = label.substringBefore(":").trim()
        return if (prefix.matches(Regex("^G\\d+$", RegexOption.IGNORE_CASE))) {
            prefix.uppercase()
        } else {
            "G${fallbackIndex + 1}"
        }
    }

    fun nextGroupCode(existingLabels: List<String>): String {
        val usedNumbers = existingLabels.mapIndexedNotNull { idx, label ->
            extractGroupCode(label, idx).removePrefix("G").toIntOrNull()
        }
        val nextNum = (usedNumbers.maxOrNull() ?: 0) + 1
        return "G$nextNum"
    }

    fun extractGroupName(label: String): String {
        val withoutCode = if (label.contains(":")) {
            label.substringAfter(":").trim()
        } else {
            label.trim()
        }
        return withoutCode.replace(trailingParenRegex, "").trim().ifBlank { withoutCode }
    }

    fun formatGroupLabel(groupCode: String, groupName: String, doseMgKg: Double): String {
        val cleanCode = groupCode.trim().uppercase().ifBlank { "G1" }
        val cleanName = groupName.trim().take(32).ifBlank { cleanCode }
        val doseDisplay = if (doseMgKg % 1.0 == 0.0) {
            doseMgKg.toInt().toString()
        } else {
            doseMgKg.toString()
        }
        return "$cleanCode: $cleanName ($doseDisplay mg/kg)".take(60)
    }

    fun extractDoseMgKg(label: String): Double {
        return doseRegex.find(label)?.groupValues?.getOrNull(1)?.toDoubleOrNull() ?: 0.0
    }

    fun isControlGroup(label: String, doseMgKg: Double): Boolean {
        val lower = label.lowercase()
        return doseMgKg <= 0.0 ||
            lower.contains("对照") ||
            lower.contains("溶媒") ||
            lower.contains("vehicle") ||
            lower.contains("control")
    }
}

@Keep
@IgnoreExtraProperties
data class InLifeRecord(
    @DocumentId val id: String = "",
    val studyId: String = "",
    val studyCode: String = "",
    val animalId: String = "",
    val animalCode: String = "",
    val groupCode: String = "G1",
    val recordType: String = InLifeRecordType.BODY_WEIGHT.code,
    val studyDay: Long = 1L,
    val bodyWeightG: Double = 0.0,
    val bodyTempC: Double = 0.0,
    val foodGivenG: Double = 0.0,
    val foodRemainingG: Double = 0.0,
    val obsCategory: String = "",
    val obsFinding: String = "",
    val obsSeverity: String = ObsSeverity.NONE.code,
    val doseTargetMgKg: Double = 0.0,
    val doseVolumeMl: Double = 0.0,
    val doseRoute: String = "",
    val testArticleLot: String = "",
    val notes: String = "",
    val operatorName: String = "",
    val qaSigned: Boolean = false,
    val signedByUsername: String = "",
    val signatureMeaning: String = "",
    @ServerTimestamp val signedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedType: InLifeRecordType get() = InLifeRecordType.fromRaw(recordType)
    val parsedSeverity: ObsSeverity get() = ObsSeverity.fromRaw(obsSeverity)
    val computedFoodConsumedG: Double
        get() = if (foodGivenG > 0.0) (foodGivenG - foodRemainingG).coerceAtLeast(0.0) else 0.0

    fun clinicalSnapshot(): String = buildString {
        append("Day=").append(studyDay)
        when (parsedType) {
            InLifeRecordType.BODY_WEIGHT -> {
                append(", BodyWeight=").append(bodyWeightG).append("g")
                if (foodGivenG > 0.0) {
                    append(", FoodGiven=").append(foodGivenG).append("g")
                    append(", FoodRem=").append(foodRemainingG).append("g")
                    append(", FoodConsumed=").append(String.format(java.util.Locale.US, "%.1f", computedFoodConsumedG)).append("g")
                } else {
                    append(", FoodRem=").append(foodRemainingG).append("g")
                }
                if (bodyTempC > 0.0) {
                    append(", BodyTemp=").append(bodyTempC).append("°C")
                }
                if (obsFinding.isNotBlank() || parsedSeverity != ObsSeverity.NONE) {
                    if (obsCategory.isNotBlank()) append(", Category=").append(obsCategory)
                    if (obsFinding.isNotBlank()) append(", Symptom=").append(obsFinding)
                    append(", Severity=").append(parsedSeverity.code)
                }
            }
            InLifeRecordType.FEEDING -> {
                append(", FoodGiven=").append(foodGivenG).append("g")
                append(", FoodRem=").append(foodRemainingG).append("g")
                append(", FoodConsumed=").append(String.format(java.util.Locale.US, "%.1f", computedFoodConsumedG)).append("g")
            }
            InLifeRecordType.DOSING -> {
                append(", TargetDose=").append(doseTargetMgKg).append("mg/kg")
                append(", Volume=").append(doseVolumeMl).append("mL")
                if (doseRoute.isNotBlank()) append(", Route=").append(doseRoute)
                if (testArticleLot.isNotBlank()) append(", Lot=").append(testArticleLot)
            }
            InLifeRecordType.TEMPERATURE -> {
                append(", BodyTemp=").append(bodyTempC).append("°C")
            }
            InLifeRecordType.CLINICAL_OBS,
            InLifeRecordType.QUARANTINE -> {
                if (obsCategory.isNotBlank()) append(", Category=").append(obsCategory)
                if (obsFinding.isNotBlank()) append(", Finding=").append(obsFinding)
                append(", Severity=").append(parsedSeverity.code)
            }
        }
        if (notes.isNotBlank()) append(", Notes=").append(notes.take(120))
    }.take(550)

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("studyId", studyId)
        put("studyCode", studyCode.take(40))
        put("animalId", animalId)
        put("animalCode", animalCode.take(30))
        put("groupCode", groupCode.take(20))
        put("recordType", parsedType.code)
        put("studyDay", studyDay.coerceIn(-30L, 1095L))
        put("bodyWeightG", bodyWeightG.coerceIn(0.0, 100000.0))
        put("bodyTempC", bodyTempC.coerceIn(0.0, 50.0))
        put("foodGivenG", foodGivenG.coerceIn(0.0, 50000.0))
        put("foodRemainingG", foodRemainingG.coerceIn(0.0, 50000.0))
        put("obsCategory", obsCategory.take(60))
        put("obsFinding", obsFinding.take(120))
        put("obsSeverity", parsedSeverity.code)
        put("doseTargetMgKg", doseTargetMgKg.coerceIn(0.0, 50000.0))
        put("doseVolumeMl", doseVolumeMl.coerceIn(0.0, 5000.0))
        put("doseRoute", doseRoute.take(30))
        put("testArticleLot", testArticleLot.take(50))
        put("notes", notes.take(300))
        put("operatorName", operatorName.take(60).ifBlank { "Operator" })
        put("qaSigned", qaSigned)
        if (signedByUsername.isNotBlank()) put("signedByUsername", signedByUsername.trim().take(120))
        if (signatureMeaning.isNotBlank()) put("signatureMeaning", signatureMeaning.trim().take(80))
        if (qaSigned || signedByUsername.isNotBlank()) put("signedAt", FieldValue.serverTimestamp())
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class ClinPathSample(
    @DocumentId val id: String = "",
    val studyId: String = "",
    val studyCode: String = "",
    val animalId: String = "",
    val animalCode: String = "",
    val sampleCode: String = "",
    val matrix: String = "Whole Blood EDTA",
    val panel: String = ClinPathPanel.HEMATOLOGY.code,
    val studyDay: Long = 1L,
    val status: String = ClinPathStatus.COLLECTED.code,
    val wbc: Double = 0.0,
    val rbc: Double = 0.0,
    val hgb: Double = 0.0,
    val plt: Double = 0.0,
    val alt: Double = 0.0,
    val ast: Double = 0.0,
    val bun: Double = 0.0,
    val crea: Double = 0.0,
    val abnormalFlags: String = "",
    val notes: String = "",
    val qaSigned: Boolean = false,
    val signedByUsername: String = "",
    val signatureMeaning: String = "",
    @ServerTimestamp val signedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedPanel: ClinPathPanel get() = ClinPathPanel.fromRaw(panel)
    val parsedStatus: ClinPathStatus get() = ClinPathStatus.fromRaw(status)

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("studyId", studyId)
        put("studyCode", studyCode.take(40))
        put("animalId", animalId)
        put("animalCode", animalCode.take(30))
        put("sampleCode", sampleCode.trim().take(40))
        put("matrix", matrix.trim().take(40))
        put("panel", parsedPanel.code)
        put("studyDay", studyDay.coerceIn(-30L, 1095L))
        put("status", parsedStatus.code)
        put("wbc", wbc.coerceIn(0.0, 500.0))
        put("rbc", rbc.coerceIn(0.0, 50.0))
        put("hgb", hgb.coerceIn(0.0, 400.0))
        put("plt", plt.coerceIn(0.0, 5000.0))
        put("alt", alt.coerceIn(0.0, 10000.0))
        put("ast", ast.coerceIn(0.0, 10000.0))
        put("bun", bun.coerceIn(0.0, 500.0))
        put("crea", crea.coerceIn(0.0, 5000.0))
        put("abnormalFlags", abnormalFlags.take(120))
        put("notes", notes.take(300))
        put("qaSigned", qaSigned)
        if (signedByUsername.isNotBlank()) put("signedByUsername", signedByUsername.trim().take(120))
        if (signatureMeaning.isNotBlank()) put("signatureMeaning", signatureMeaning.trim().take(80))
        if (qaSigned || signedByUsername.isNotBlank()) put("signedAt", FieldValue.serverTimestamp())
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun metricsSnapshot(): String = buildString {
        append("Panel=$panel, Day=$studyDay, Status=$status")
        if (wbc > 0 || rbc > 0 || hgb > 0 || plt > 0) {
            append(" | WBC=$wbc, RBC=$rbc, HGB=$hgb, PLT=$plt")
        }
        if (alt > 0 || ast > 0 || bun > 0 || crea > 0) {
            append(" | ALT=$alt, AST=$ast, BUN=$bun, CREA=$crea")
        }
        if (abnormalFlags.isNotBlank()) append(" | Flags=$abnormalFlags")
    }.take(550)
}

enum class BiomarkerRangeStatus {
    NOT_ENTERED,
    LOW,
    NORMAL,
    HIGH,
    OUT_OF_BOUNDS,
}

enum class ClinPathBiomarker(
    val code: String,
    val label: String,
    val unit: String,
    val normalMin: Double,
    val normalMax: Double,
    val isHematology: Boolean,
    val validMin: Double = 0.0,
    val validMax: Double = 10000.0,
) {
    WBC("WBC", "WBC 白细胞", "10⁹/L", 2.5, 15.0, true, 0.0, 500.0),
    RBC("RBC", "RBC 红细胞", "10¹²/L", 5.5, 9.8, true, 0.0, 50.0),
    HGB("HGB", "HGB 血红蛋白", "g/L", 110.0, 180.0, true, 0.0, 400.0),
    PLT("PLT", "PLT 血小板", "10⁹/L", 450.0, 1400.0, true, 0.0, 5000.0),
    ALT("ALT", "ALT 谷丙转氨酶", "U/L", 10.0, 75.0, false, 0.0, 10000.0),
    AST("AST", "AST 谷草转氨酶", "U/L", 25.0, 160.0, false, 0.0, 10000.0),
    BUN("BUN", "BUN 尿素氮", "mmol/L", 2.5, 9.5, false, 0.0, 500.0),
    CREA("CREA", "CREA 肌酐", "μmol/L", 15.0, 85.0, false, 0.0, 5000.0);

    fun extractFrom(sample: ClinPathSample): Double = when (this) {
        WBC -> sample.wbc
        RBC -> sample.rbc
        HGB -> sample.hgb
        PLT -> sample.plt
        ALT -> sample.alt
        AST -> sample.ast
        BUN -> sample.bun
        CREA -> sample.crea
    }

    fun evaluate(value: Double): BiomarkerRangeStatus = when {
        value < validMin || value > validMax -> BiomarkerRangeStatus.OUT_OF_BOUNDS
        value <= 0.0 -> BiomarkerRangeStatus.NOT_ENTERED
        value < normalMin -> BiomarkerRangeStatus.LOW
        value > normalMax -> BiomarkerRangeStatus.HIGH
        else -> BiomarkerRangeStatus.NORMAL
    }
}

object ClinPathRefRanges {
    fun computeAbnormalFlags(
        wbc: Double,
        rbc: Double,
        hgb: Double,
        plt: Double,
        alt: Double,
        ast: Double,
        bun: Double,
        crea: Double,
    ): String = buildList {
        if (wbc > ClinPathBiomarker.WBC.normalMax) add("WBC ↑ (H)") else if (wbc in 0.01..ClinPathBiomarker.WBC.normalMin) add("WBC ↓ (L)")
        if (rbc > ClinPathBiomarker.RBC.normalMax) add("RBC ↑ (H)") else if (rbc in 0.01..ClinPathBiomarker.RBC.normalMin) add("RBC ↓ (L)")
        if (hgb > ClinPathBiomarker.HGB.normalMax) add("HGB ↑ (H)") else if (hgb in 0.01..ClinPathBiomarker.HGB.normalMin) add("HGB ↓ (L)")
        if (plt > ClinPathBiomarker.PLT.normalMax) add("PLT ↑ (H)") else if (plt in 0.01..ClinPathBiomarker.PLT.normalMin) add("PLT ↓ (L)")
        if (alt > ClinPathBiomarker.ALT.normalMax) add("ALT ↑ (H)")
        if (ast > ClinPathBiomarker.AST.normalMax) add("AST ↑ (H)")
        if (bun > ClinPathBiomarker.BUN.normalMax) add("BUN ↑ (H)")
        if (crea > ClinPathBiomarker.CREA.normalMax) add("CREA ↑ (H)")
    }.joinToString(", ").take(120)

    fun suggestNextSampleCode(
        existingSamples: List<ClinPathSample>,
        animalCode: String,
        studyDay: Long,
    ): String {
        val cleanAnimal = animalCode.trim().uppercase().replace(Regex("[^A-Z0-9-]"), "").take(10).ifBlank { "SUBJ" }
        val dayPrefix = if (studyDay >= 0) "D$studyDay" else "DM${kotlin.math.abs(studyDay)}"
        val used = existingSamples.map { it.sampleCode.trim().uppercase() }.toSet()
        var seq = 1
        while (seq < 999) {
            val candidate = "CP-$dayPrefix-$cleanAnimal-${seq.toString().padStart(2, '0')}".take(40)
            if (candidate !in used) return candidate
            seq++
        }
        return "CP-$dayPrefix-${existingSamples.size + 1}".take(40)
    }
}

@Keep
@IgnoreExtraProperties
data class TestArticle(
    @DocumentId val id: String = "",
    val compoundCode: String = "",
    val name: String = "",
    val lotNumber: String = "",
    val purityPct: Double = 99.0,
    val storageCondition: String = "2-8°C",
    val balanceQty: Double = 0.0,
    val unit: String = "g",
    val expiryDate: String = "",
    val coaStatus: String = CoaStatus.APPROVED.code,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedCoaStatus: CoaStatus get() = CoaStatus.fromRaw(coaStatus)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "compoundCode" to compoundCode.trim().take(40),
        "name" to name.trim().take(100),
        "lotNumber" to lotNumber.trim().take(50),
        "purityPct" to purityPct.coerceIn(0.0, 100.0),
        "storageCondition" to storageCondition.trim().take(40),
        "balanceQty" to balanceQty.coerceIn(0.0, 1000000.0),
        "unit" to unit.trim().take(20),
        "expiryDate" to expiryDate.trim().take(30),
        "coaStatus" to parsedCoaStatus.code,
        "notes" to notes.take(300),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val category: String = AuditCategory.STUDY.code,
    val action: String = AuditAction.CREATE.code,
    val entityType: String = "",
    val entityId: String = "",
    val entityLabel: String = "",
    val summary: String = "",
    val reason: String = "",
    val operatorName: String = "",
    val operatorUid: String = "",
    val operatorId: String = "",
    val signatureMeaning: String = "",
    val signedByUsername: String = "",
    val beforeData: String = "",
    val afterData: String = "",
    @ServerTimestamp val signedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    val parsedCategory: AuditCategory get() = AuditCategory.fromRaw(category)
    val parsedAction: AuditAction get() = AuditAction.fromRaw(action)
    val resolvedOperatorId: String get() = operatorId.ifBlank { operatorUid }

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("category", parsedCategory.code)
        put("action", parsedAction.code)
        put("entityType", entityType.take(40).ifBlank { "Record" })
        put("entityId", entityId.take(128).ifBlank { "unknown" })
        put("entityLabel", entityLabel.take(100).ifBlank { "Record" })
        put("summary", summary.take(300).ifBlank { "Operation recorded" })
        put("reason", reason.take(200).ifBlank { "常规 GLP 实验操作" })
        put("operatorName", operatorName.take(60).ifBlank { "Operator" })
        put("operatorUid", operatorUid)
        put("operatorId", resolvedOperatorId.take(128))
        put("signatureMeaning", signatureMeaning.take(80))
        if (signedByUsername.isNotBlank()) put("signedByUsername", signedByUsername.trim().take(120))
        put("beforeData", beforeData.take(600))
        put("afterData", afterData.take(600))
        if (signedByUsername.isNotBlank() || action == AuditAction.E_SIGN.code || signatureMeaning.isNotBlank()) {
            put("signedAt", FieldValue.serverTimestamp())
        }
        put("createdAt", FieldValue.serverTimestamp())
    }
}
