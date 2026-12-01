package com.example.data.model

import android.net.Uri
import org.json.JSONObject

data class ParsedAnimalQr(
    val rawPayload: String,
    val animalId: String? = null,
    val animalCode: String? = null,
    val studyCode: String? = null,
    val rfidTag: String? = null,
    val cageId: String? = null,
    val fallbackToken: String? = null,
) {
    val primaryToken: String
        get() = animalCode
            ?: rfidTag
            ?: cageId
            ?: animalId
            ?: fallbackToken
            ?: rawPayload
}

data class AnimalHistorySummary(
    val animal: AnimalSubject,
    val study: Study?,
    val inLifeRecords: List<InLifeRecord>,
    val clinPathSamples: List<ClinPathSample>,
    val auditLogs: List<AuditLog>,
    val latestWeightRecord: InLifeRecord?,
    val latestFeedingRecord: InLifeRecord?,
    val latestDosingRecord: InLifeRecord?,
    val abnormalClinPathCount: Int,
    val pendingESignCount: Int,
) {
    val totalHistoryCount: Int
        get() = inLifeRecords.size + clinPathSamples.size + auditLogs.size
}

sealed interface AnimalQrMatchResult {
    data class Found(
        val history: AnimalHistorySummary,
        val matchedBy: String,
    ) : AnimalQrMatchResult

    data class AmbiguousCage(
        val cageId: String,
        val candidates: List<AnimalSubject>,
    ) : AnimalQrMatchResult

    data class NotFound(
        val rawPayload: String,
        val parsedToken: String,
    ) : AnimalQrMatchResult
}

sealed interface AnimalScanMatchResult {
    data class Matched(
        val animal: AnimalSubject,
        val study: Study?,
        val matchedBy: String,
        val rawPayload: String,
    ) : AnimalScanMatchResult

    data class AmbiguousCage(
        val cageId: String,
        val candidates: List<AnimalSubject>,
        val rawPayload: String,
    ) : AnimalScanMatchResult

    data class NotFound(
        val rawPayload: String,
        val parsedToken: String,
    ) : AnimalScanMatchResult
}

object AnimalQrHelper {

    fun encodeCageQrPayload(animal: AnimalSubject): String {
        val code = animal.animalCode.trim()
        val study = animal.studyCode.trim()
        val id = animal.id.trim()
        return buildString {
            append("PRECLIN-LIMS:ANIMAL:").append(code)
            if (study.isNotBlank()) append("|STUDY:").append(study)
            if (id.isNotBlank()) append("|ID:").append(id)
        }
    }

    fun parseQrPayload(raw: String): ParsedAnimalQr? {
        val sanitized = raw
            .replace(Regex("[\\p{Cntrl}&&[^\n\t]]"), "")
            .trim()
            .take(512)
        if (sanitized.isBlank()) return null

        // 1. JSON payload format
        if (sanitized.startsWith("{") && sanitized.endsWith("}")) {
            val jsonParsed = runCatching {
                val obj = JSONObject(sanitized)
                val id = obj.optString("animalId").ifBlank { obj.optString("id") }.trim().ifBlank { null }
                val code = obj.optString("animalCode").ifBlank { obj.optString("code") }.trim().ifBlank { null }
                val study = obj.optString("studyCode").ifBlank { obj.optString("study") }.trim().ifBlank { null }
                val rfid = obj.optString("rfidTag").ifBlank { obj.optString("rfid") }.trim().ifBlank { null }
                val cage = obj.optString("cageId").ifBlank { obj.optString("cage") }.trim().ifBlank { null }
                if (id != null || code != null || rfid != null || cage != null) {
                    ParsedAnimalQr(
                        rawPayload = sanitized,
                        animalId = id,
                        animalCode = code,
                        studyCode = study,
                        rfidTag = rfid,
                        cageId = cage,
                    )
                } else null
            }.getOrNull()
            if (jsonParsed != null) return jsonParsed
        }

        // 2. Pipe-delimited PRECLIN-LIMS format: PRECLIN-LIMS:ANIMAL:1001M|STUDY:GLP-TOX-2026-001|ID:...
        if (sanitized.startsWith("PRECLIN-LIMS:", ignoreCase = true) || sanitized.contains("|")) {
            val body = sanitized.removePrefix("PRECLIN-LIMS:")
                .removePrefix("preclin-lims:")
            var id: String? = null
            var code: String? = null
            var study: String? = null
            var rfid: String? = null
            var cage: String? = null
            body.split("|").forEach { segment ->
                val idx = segment.indexOf(':')
                if (idx > 0) {
                    val key = segment.substring(0, idx).trim().uppercase()
                    val value = segment.substring(idx + 1).trim()
                    if (value.isNotBlank()) {
                        when (key) {
                            "ANIMAL", "CODE", "ANIMAL_CODE" -> code = value
                            "STUDY", "STUDY_CODE" -> study = value
                            "ID", "ANIMAL_ID" -> id = value
                            "RFID", "RFID_TAG" -> rfid = value
                            "CAGE", "CAGE_ID" -> cage = value
                        }
                    }
                }
            }
            if (id != null || code != null || rfid != null || cage != null) {
                return ParsedAnimalQr(
                    rawPayload = sanitized,
                    animalId = id,
                    animalCode = code,
                    studyCode = study,
                    rfidTag = rfid,
                    cageId = cage,
                )
            }
        }

        // 3. URI format: preclin://animal/1001M?study=GLP-TOX-2026-001
        if (sanitized.contains("://")) {
            val uriParsed = runCatching {
                val uri = Uri.parse(sanitized)
                val segments = uri.pathSegments.orEmpty().filter { it.isNotBlank() }
                val last = segments.lastOrNull()
                val studyParam = uri.getQueryParameter("study")?.trim()?.ifBlank { null }
                val idParam = uri.getQueryParameter("id")?.trim()?.ifBlank { null }
                val codeParam = uri.getQueryParameter("code")?.trim()?.ifBlank { null }
                val rfidParam = uri.getQueryParameter("rfid")?.trim()?.ifBlank { null }
                val resolvedCode = codeParam ?: if (uri.host.equals("animal", ignoreCase = true) || segments.contains("animal")) last else null
                if (resolvedCode != null || idParam != null || rfidParam != null) {
                    ParsedAnimalQr(
                        rawPayload = sanitized,
                        animalId = idParam,
                        animalCode = resolvedCode,
                        studyCode = studyParam,
                        rfidTag = rfidParam,
                    )
                } else null
            }.getOrNull()
            if (uriParsed != null) return uriParsed
        }

        // 4. Key-prefixed single token: ANIMAL:1001M / BARCODE:1001M / RFID:RFID-9001001 / CAGE:RACK-A-01 / ID:abc
        val colonIdx = sanitized.indexOf(':')
        if (colonIdx > 0) {
            val prefix = sanitized.substring(0, colonIdx).trim().uppercase()
            val value = sanitized.substring(colonIdx + 1).trim()
            if (value.isNotBlank()) {
                when (prefix) {
                    "ANIMAL", "CODE", "ANIMAL_CODE", "BARCODE", "SUBJECT", "SUBJECT_ID" ->
                        return ParsedAnimalQr(rawPayload = sanitized, animalCode = value)
                    "RFID", "RFID_TAG" -> return ParsedAnimalQr(rawPayload = sanitized, rfidTag = value)
                    "CAGE", "CAGE_ID" -> return ParsedAnimalQr(rawPayload = sanitized, cageId = value)
                    "ID", "ANIMAL_ID" -> return ParsedAnimalQr(rawPayload = sanitized, animalId = value)
                }
            }
        }

        // 5. Compact 1D barcode format: STUDY_CODE/ANIMAL_CODE (only when single slash and not a cage path)
        if (!sanitized.contains("://") && sanitized.count { it == '/' } == 1) {
            val parts = sanitized.split('/')
            val left = parts.getOrNull(0)?.trim().orEmpty()
            val right = parts.getOrNull(1)?.trim().orEmpty()
            if (left.isNotBlank() && right.isNotBlank()) {
                return ParsedAnimalQr(
                    rawPayload = sanitized,
                    studyCode = left,
                    animalCode = right,
                    fallbackToken = sanitized,
                )
            }
        }

        // 6. Plain token (animalCode, RFID tag, cageId, or document ID)
        return ParsedAnimalQr(
            rawPayload = sanitized,
            fallbackToken = sanitized,
        )
    }

    fun resolveAnimalForDataEntry(
        rawPayload: String,
        animals: List<AnimalSubject>,
        studies: List<Study>,
        preferredStudyId: String? = null,
    ): AnimalScanMatchResult {
        val parsed = parseQrPayload(rawPayload)
            ?: return AnimalScanMatchResult.NotFound(rawPayload = rawPayload, parsedToken = "")

        val preferredAnimals = if (!preferredStudyId.isNullOrBlank()) {
            animals.filter { it.studyId == preferredStudyId }
        } else {
            emptyList()
        }
        val orderedAnimals = if (preferredAnimals.isNotEmpty()) {
            preferredAnimals + animals.filter { it.studyId != preferredStudyId }
        } else {
            animals
        }

        fun studyFor(animal: AnimalSubject): Study? =
            studies.firstOrNull { it.id == animal.studyId }
                ?: studies.firstOrNull { it.studyCode.equals(animal.studyCode, ignoreCase = true) }

        // Priority 1: Exact document ID match
        parsed.animalId?.let { targetId ->
            orderedAnimals.firstOrNull { it.id == targetId }?.let { matched ->
                return AnimalScanMatchResult.Matched(matched, studyFor(matched), "ID", parsed.rawPayload)
            }
        }

        // Priority 2: animalCode + studyCode exact match
        if (!parsed.animalCode.isNullOrBlank() && !parsed.studyCode.isNullOrBlank()) {
            animals.firstOrNull {
                it.animalCode.equals(parsed.animalCode, ignoreCase = true) &&
                    it.studyCode.equals(parsed.studyCode, ignoreCase = true)
            }?.let { matched ->
                return AnimalScanMatchResult.Matched(matched, studyFor(matched), "ANIMAL_CODE", parsed.rawPayload)
            }
        }

        // Priority 3: animalCode exact match (preferring active study)
        parsed.animalCode?.let { targetCode ->
            orderedAnimals.firstOrNull { it.animalCode.equals(targetCode, ignoreCase = true) }?.let { matched ->
                return AnimalScanMatchResult.Matched(matched, studyFor(matched), "ANIMAL_CODE", parsed.rawPayload)
            }
        }

        // Priority 4: rfidTag exact match
        parsed.rfidTag?.let { targetRfid ->
            orderedAnimals.firstOrNull {
                it.rfidTag.isNotBlank() && it.rfidTag.equals(targetRfid, ignoreCase = true)
            }?.let { matched ->
                return AnimalScanMatchResult.Matched(matched, studyFor(matched), "RFID", parsed.rawPayload)
            }
        }

        // Priority 5: cageId exact match
        parsed.cageId?.let { targetCage ->
            val preferredCageMatches = preferredAnimals.filter { it.cageId.equals(targetCage, ignoreCase = true) }
            val cageMatches = preferredCageMatches.ifEmpty {
                animals.filter { it.cageId.equals(targetCage, ignoreCase = true) }
            }
            when {
                cageMatches.size == 1 -> return AnimalScanMatchResult.Matched(
                    cageMatches.first(),
                    studyFor(cageMatches.first()),
                    "CAGE",
                    parsed.rawPayload,
                )
                cageMatches.size > 1 -> return AnimalScanMatchResult.AmbiguousCage(
                    cageId = targetCage,
                    candidates = cageMatches,
                    rawPayload = parsed.rawPayload,
                )
            }
        }

        // Priority 6: Fallback untyped token (id -> animalCode -> rfidTag -> cageId)
        parsed.fallbackToken?.let { token ->
            orderedAnimals.firstOrNull { it.id == token }?.let { matched ->
                return AnimalScanMatchResult.Matched(matched, studyFor(matched), "ID", parsed.rawPayload)
            }
            orderedAnimals.firstOrNull { it.animalCode.equals(token, ignoreCase = true) }?.let { matched ->
                return AnimalScanMatchResult.Matched(matched, studyFor(matched), "ANIMAL_CODE", parsed.rawPayload)
            }
            orderedAnimals.firstOrNull {
                it.rfidTag.isNotBlank() && it.rfidTag.equals(token, ignoreCase = true)
            }?.let { matched ->
                return AnimalScanMatchResult.Matched(matched, studyFor(matched), "RFID", parsed.rawPayload)
            }
            val preferredCageMatches = preferredAnimals.filter { it.cageId.equals(token, ignoreCase = true) }
            val cageMatches = preferredCageMatches.ifEmpty {
                animals.filter { it.cageId.equals(token, ignoreCase = true) }
            }
            when {
                cageMatches.size == 1 -> return AnimalScanMatchResult.Matched(
                    cageMatches.first(),
                    studyFor(cageMatches.first()),
                    "CAGE",
                    parsed.rawPayload,
                )
                cageMatches.size > 1 -> return AnimalScanMatchResult.AmbiguousCage(
                    cageId = cageMatches.first().cageId,
                    candidates = cageMatches,
                    rawPayload = parsed.rawPayload,
                )
            }
        }

        return AnimalScanMatchResult.NotFound(
            rawPayload = parsed.rawPayload,
            parsedToken = parsed.primaryToken,
        )
    }

    fun resolveAnimalHistory(
        rawPayload: String,
        animals: List<AnimalSubject>,
        studies: List<Study>,
        inLifeRecords: List<InLifeRecord>,
        clinPathSamples: List<ClinPathSample>,
        auditLogs: List<AuditLog>,
    ): AnimalQrMatchResult {
        val parsed = parseQrPayload(rawPayload)
            ?: return AnimalQrMatchResult.NotFound(rawPayload = rawPayload, parsedToken = "")

        // Priority 1: Exact document ID match
        parsed.animalId?.let { targetId ->
            animals.firstOrNull { it.id.equals(targetId, ignoreCase = false) }?.let { matched ->
                return AnimalQrMatchResult.Found(
                    history = buildHistory(matched, studies, inLifeRecords, clinPathSamples, auditLogs),
                    matchedBy = "ID",
                )
            }
        }

        // Priority 2: animalCode + studyCode exact match
        if (!parsed.animalCode.isNullOrBlank() && !parsed.studyCode.isNullOrBlank()) {
            animals.firstOrNull {
                it.animalCode.equals(parsed.animalCode, ignoreCase = true) &&
                    it.studyCode.equals(parsed.studyCode, ignoreCase = true)
            }?.let { matched ->
                return AnimalQrMatchResult.Found(
                    history = buildHistory(matched, studies, inLifeRecords, clinPathSamples, auditLogs),
                    matchedBy = "ANIMAL_CODE",
                )
            }
        }

        // Priority 3: animalCode exact match
        parsed.animalCode?.let { targetCode ->
            animals.firstOrNull { it.animalCode.equals(targetCode, ignoreCase = true) }?.let { matched ->
                return AnimalQrMatchResult.Found(
                    history = buildHistory(matched, studies, inLifeRecords, clinPathSamples, auditLogs),
                    matchedBy = "ANIMAL_CODE",
                )
            }
        }

        // Priority 4: rfidTag exact match
        parsed.rfidTag?.let { targetRfid ->
            animals.firstOrNull { it.rfidTag.isNotBlank() && it.rfidTag.equals(targetRfid, ignoreCase = true) }?.let { matched ->
                return AnimalQrMatchResult.Found(
                    history = buildHistory(matched, studies, inLifeRecords, clinPathSamples, auditLogs),
                    matchedBy = "RFID",
                )
            }
        }

        // Priority 5: cageId exact match
        parsed.cageId?.let { targetCage ->
            val cageAnimals = animals.filter { it.cageId.equals(targetCage, ignoreCase = true) }
            when {
                cageAnimals.size == 1 -> return AnimalQrMatchResult.Found(
                    history = buildHistory(cageAnimals.first(), studies, inLifeRecords, clinPathSamples, auditLogs),
                    matchedBy = "CAGE",
                )
                cageAnimals.size > 1 -> return AnimalQrMatchResult.AmbiguousCage(
                    cageId = targetCage,
                    candidates = cageAnimals,
                )
            }
        }

        // Priority 6: Fallback untyped token checked against id -> animalCode -> rfidTag -> cageId
        parsed.fallbackToken?.let { token ->
            animals.firstOrNull { it.id == token }?.let { matched ->
                return AnimalQrMatchResult.Found(
                    history = buildHistory(matched, studies, inLifeRecords, clinPathSamples, auditLogs),
                    matchedBy = "ID",
                )
            }
            animals.firstOrNull { it.animalCode.equals(token, ignoreCase = true) }?.let { matched ->
                return AnimalQrMatchResult.Found(
                    history = buildHistory(matched, studies, inLifeRecords, clinPathSamples, auditLogs),
                    matchedBy = "ANIMAL_CODE",
                )
            }
            animals.firstOrNull { it.rfidTag.isNotBlank() && it.rfidTag.equals(token, ignoreCase = true) }?.let { matched ->
                return AnimalQrMatchResult.Found(
                    history = buildHistory(matched, studies, inLifeRecords, clinPathSamples, auditLogs),
                    matchedBy = "RFID",
                )
            }
            val cageMatches = animals.filter { it.cageId.equals(token, ignoreCase = true) }
            when {
                cageMatches.size == 1 -> return AnimalQrMatchResult.Found(
                    history = buildHistory(cageMatches.first(), studies, inLifeRecords, clinPathSamples, auditLogs),
                    matchedBy = "CAGE",
                )
                cageMatches.size > 1 -> return AnimalQrMatchResult.AmbiguousCage(
                    cageId = cageMatches.first().cageId,
                    candidates = cageMatches,
                )
            }
        }

        return AnimalQrMatchResult.NotFound(
            rawPayload = rawPayload,
            parsedToken = parsed.primaryToken,
        )
    }

    fun buildHistory(
        animal: AnimalSubject,
        studies: List<Study>,
        inLifeRecords: List<InLifeRecord>,
        clinPathSamples: List<ClinPathSample>,
        auditLogs: List<AuditLog>,
    ): AnimalHistorySummary {
        val study = studies.firstOrNull { it.id == animal.studyId }
            ?: studies.firstOrNull { it.studyCode.equals(animal.studyCode, ignoreCase = true) }

        val animalInLife = inLifeRecords
            .filter {
                it.animalId == animal.id ||
                    (it.animalCode.equals(animal.animalCode, ignoreCase = true) && it.studyId == animal.studyId)
            }
            .sortedWith(
                compareByDescending<InLifeRecord> { it.studyDay }
                    .thenByDescending { it.createdAt?.seconds ?: 0L }
                    .thenByDescending { it.id }
            )

        val animalClinPath = clinPathSamples
            .filter {
                it.animalId == animal.id ||
                    (it.animalCode.equals(animal.animalCode, ignoreCase = true) && it.studyId == animal.studyId)
            }
            .sortedWith(
                compareByDescending<ClinPathSample> { it.studyDay }
                    .thenByDescending { it.createdAt?.seconds ?: 0L }
                    .thenByDescending { it.id }
            )

        val inLifeIds = animalInLife.mapTo(HashSet()) { it.id }
        val clinPathIds = animalClinPath.mapTo(HashSet()) { it.id }
        val animalCodeToken = animal.animalCode.trim()

        val animalAuditLogs = auditLogs
            .filter { log ->
                log.entityId == animal.id ||
                    log.entityId in inLifeIds ||
                    log.entityId in clinPathIds ||
                    (animalCodeToken.isNotBlank() && log.entityLabel.contains(animalCodeToken, ignoreCase = true))
            }
            .sortedWith(
                compareByDescending<AuditLog> { it.createdAt?.seconds ?: 0L }
                    .thenByDescending { it.id }
            )

        val latestWeight = animalInLife.firstOrNull {
            it.parsedType == InLifeRecordType.BODY_WEIGHT && it.bodyWeightG > 0.0
        }
        val latestFeeding = animalInLife.firstOrNull {
            it.parsedType == InLifeRecordType.FEEDING ||
                (it.parsedType == InLifeRecordType.BODY_WEIGHT && it.foodGivenG > 0.0)
        }
        val latestDosing = animalInLife.firstOrNull { it.parsedType == InLifeRecordType.DOSING }
        val abnormalClinPath = animalClinPath.count { it.abnormalFlags.isNotBlank() }
        val pendingESign = animalInLife.count { !it.qaSigned } + animalClinPath.count { !it.qaSigned }

        return AnimalHistorySummary(
            animal = animal,
            study = study,
            inLifeRecords = animalInLife,
            clinPathSamples = animalClinPath,
            auditLogs = animalAuditLogs,
            latestWeightRecord = latestWeight,
            latestFeedingRecord = latestFeeding,
            latestDosingRecord = latestDosing,
            abnormalClinPathCount = abnormalClinPath,
            pendingESignCount = pendingESign,
        )
    }
}
