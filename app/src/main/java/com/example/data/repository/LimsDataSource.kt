package com.example.data.repository

import com.example.data.model.AnimalGroupAssignment
import com.example.data.model.AnimalStatus
import com.example.data.model.AnimalSubject
import com.example.data.model.AuditLog
import com.example.data.model.ClinPathSample
import com.example.data.model.ESignSubmissionMetadata
import com.example.data.model.InLifeRecord
import com.example.data.model.LabProfile
import com.example.data.model.Study
import com.example.data.model.StudyStatus
import com.example.data.model.TestArticle
import kotlinx.coroutines.flow.Flow

interface LimsDataSource {
    fun observeProfile(userId: String): Flow<LabProfile?>
    fun observeStudies(userId: String): Flow<List<Study>>
    fun observeAnimals(userId: String): Flow<List<AnimalSubject>>
    fun observeInLifeRecords(userId: String): Flow<List<InLifeRecord>>
    fun observeClinPathSamples(userId: String): Flow<List<ClinPathSample>>
    fun observeTestArticles(userId: String): Flow<List<TestArticle>>
    fun observeAuditLogs(userId: String): Flow<List<AuditLog>>

    suspend fun ensureUserProfile(userId: String, displayName: String, email: String): Result<Unit>
    suspend fun updateProfileRole(userId: String, displayName: String, roleTitle: String, department: String): Result<Unit>
    suspend fun configureESignCredential(userId: String, saltHex: String, passwordHashHex: String): Result<Unit>

    suspend fun createStudy(userId: String, study: Study, operatorName: String): Result<String>
    suspend fun updateStudyStatus(userId: String, study: Study, newStatus: StudyStatus, reason: String, operatorName: String): Result<Unit>
    suspend fun addStudyDoseGroup(userId: String, study: Study, newGroupLabel: String, reason: String, operatorName: String): Result<Unit>
    suspend fun updateStudyDoseGroup(
        userId: String,
        study: Study,
        groupCode: String,
        newGroupLabel: String,
        newDoseMgKg: Double,
        studyAnimals: List<AnimalSubject>,
        reason: String,
        operatorName: String,
    ): Result<Unit>
    suspend fun removeStudyDoseGroup(
        userId: String,
        study: Study,
        groupCodeToRemove: String,
        reassignTargetCode: String?,
        reassignTargetLabel: String?,
        reassignTargetDoseMgKg: Double?,
        affectedAnimals: List<AnimalSubject>,
        reason: String,
        operatorName: String,
    ): Result<Unit>
    suspend fun signOffStudy(
        userId: String,
        study: Study,
        lockStudy: Boolean,
        signatureMeaning: String,
        reason: String,
        operatorName: String,
        signedByUsername: String = "",
    ): Result<Unit>

    suspend fun enrollAnimal(userId: String, animal: AnimalSubject, operatorName: String): Result<String>
    suspend fun updateAnimalStatus(userId: String, animal: AnimalSubject, newStatus: AnimalStatus, newCageId: String, reason: String, operatorName: String): Result<Unit>
    suspend fun assignAnimalGroup(
        userId: String,
        animal: AnimalSubject,
        targetGroupCode: String,
        targetGroupLabel: String,
        targetDoseMgKg: Double,
        newCageId: String,
        reason: String,
        operatorName: String,
    ): Result<Unit>
    suspend fun batchAssignAnimalGroups(
        userId: String,
        assignments: List<AnimalGroupAssignment>,
        reason: String,
        operatorName: String,
    ): Result<Unit>

    suspend fun recordInLifeData(
        userId: String,
        record: InLifeRecord,
        operatorName: String,
        eSign: ESignSubmissionMetadata? = null,
    ): Result<String>
    suspend fun updateInLifeRecord(
        userId: String,
        existingRecord: InLifeRecord,
        updatedRecord: InLifeRecord,
        reason: String,
        operatorName: String,
        eSign: ESignSubmissionMetadata? = null,
    ): Result<Unit>
    suspend fun signOffInLifeRecord(
        userId: String,
        record: InLifeRecord,
        signatureMeaning: String,
        reason: String,
        operatorName: String,
        signedByUsername: String = "",
    ): Result<Unit>

    suspend fun createClinPathSample(
        userId: String,
        sample: ClinPathSample,
        operatorName: String,
        eSign: ESignSubmissionMetadata? = null,
    ): Result<String>
    suspend fun updateClinPathSample(
        userId: String,
        existingSample: ClinPathSample,
        updatedSample: ClinPathSample,
        reason: String,
        operatorName: String,
        eSign: ESignSubmissionMetadata? = null,
    ): Result<Unit>
    suspend fun signOffClinPathSample(
        userId: String,
        sample: ClinPathSample,
        signatureMeaning: String,
        reason: String,
        operatorName: String,
        signedByUsername: String = "",
    ): Result<Unit>

    suspend fun createTestArticle(userId: String, article: TestArticle, operatorName: String): Result<String>
    suspend fun dispenseTestArticle(
        userId: String,
        article: TestArticle,
        dispenseQty: Double,
        reason: String,
        operatorName: String,
        eSign: ESignSubmissionMetadata? = null,
    ): Result<Unit>

    suspend fun seedStandardGlpDemoStudy(userId: String, operatorName: String): Result<Unit>
}
