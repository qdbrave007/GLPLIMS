package com.example.data.model

data class StudyPhaseCounts(
    val protocolCount: Int = 0,
    val inLifeCount: Int = 0,
    val reportingCount: Int = 0,
    val lockedCount: Int = 0,
) {
    val activeCount: Int get() = protocolCount + inLifeCount + reportingCount
    val totalCount: Int get() = activeCount + lockedCount
}

data class ActiveStudyOverviewItem(
    val study: Study,
    val currentPhase: StudyStatus,
    val animalCount: Int,
    val activeAnimalCount: Int,
    val quarantineAnimalCount: Int,
    val maleCount: Int,
    val femaleCount: Int,
    val cohortCount: Int,
    val currentStudyDay: Long,
    val durationDays: Long,
    val progressFraction: Float,
    val inLifeRecordCount: Int,
    val clinPathSampleCount: Int,
    val alertCount: Int,
)

data class StudyOverviewSummary(
    val activeStudies: List<ActiveStudyOverviewItem> = emptyList(),
    val phaseCounts: StudyPhaseCounts = StudyPhaseCounts(),
    val totalActiveAnimals: Int = 0,
    val totalEnrolledAnimals: Int = 0,
)

object StudyOverviewHelper {

    private fun phaseSortPriority(status: StudyStatus): Int = when (status) {
        StudyStatus.IN_LIFE -> 0
        StudyStatus.PROTOCOL -> 1
        StudyStatus.REPORTING -> 2
        StudyStatus.LOCKED -> 3
    }

    fun compute(
        studies: List<Study>,
        animals: List<AnimalSubject>,
        inLifeRecords: List<InLifeRecord>,
        clinPathSamples: List<ClinPathSample>,
    ): StudyOverviewSummary {
        val phaseCounts = StudyPhaseCounts(
            protocolCount = studies.count { it.parsedStatus == StudyStatus.PROTOCOL },
            inLifeCount = studies.count { it.parsedStatus == StudyStatus.IN_LIFE },
            reportingCount = studies.count { it.parsedStatus == StudyStatus.REPORTING },
            lockedCount = studies.count { it.parsedStatus == StudyStatus.LOCKED },
        )

        val animalsByStudy = animals.groupBy { it.studyId }
        val inLifeByStudy = inLifeRecords.groupBy { it.studyId }
        val samplesByStudy = clinPathSamples.groupBy { it.studyId }

        val activeItems = studies
            .filter { it.parsedStatus != StudyStatus.LOCKED }
            .sortedWith(
                compareBy<Study> { phaseSortPriority(it.parsedStatus) }
                    .thenByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                    .thenBy { it.studyCode }
            )
            .map { study ->
                val studyAnimals = animalsByStudy[study.id].orEmpty()
                val studyInLife = inLifeByStudy[study.id].orEmpty()
                val studySamples = samplesByStudy[study.id].orEmpty()

                val maxInLifeDay = studyInLife.maxOfOrNull { it.studyDay } ?: 0L
                val maxSampleDay = studySamples.maxOfOrNull { it.studyDay } ?: 0L
                val currentDay = maxOf(maxInLifeDay, maxSampleDay).coerceAtLeast(0L)
                val duration = study.durationDays.coerceAtLeast(1L)
                val progress = (currentDay.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

                val weightAlerts = studyAnimals.count { it.weightChangePct <= -8.0 }
                val obsAlerts = studyInLife.count {
                    it.parsedSeverity == ObsSeverity.MODERATE || it.parsedSeverity == ObsSeverity.SEVERE
                }
                val labAlerts = studySamples.count { it.abnormalFlags.isNotBlank() }

                val cohortCount = maxOf(
                    study.doseGroupLabels.size,
                    studyAnimals.map { it.groupCode }.filter { it.isNotBlank() }.distinct().size,
                )

                ActiveStudyOverviewItem(
                    study = study,
                    currentPhase = study.parsedStatus,
                    animalCount = studyAnimals.size,
                    activeAnimalCount = studyAnimals.count {
                        it.parsedStatus == AnimalStatus.ACTIVE || it.parsedStatus == AnimalStatus.RECOVERY
                    },
                    quarantineAnimalCount = studyAnimals.count { it.parsedStatus == AnimalStatus.QUARANTINE },
                    maleCount = studyAnimals.count { it.parsedSex == AnimalSex.M },
                    femaleCount = studyAnimals.count { it.parsedSex == AnimalSex.F },
                    cohortCount = cohortCount,
                    currentStudyDay = currentDay,
                    durationDays = duration,
                    progressFraction = progress,
                    inLifeRecordCount = studyInLife.size,
                    clinPathSampleCount = studySamples.size,
                    alertCount = weightAlerts + obsAlerts + labAlerts,
                )
            }

        return StudyOverviewSummary(
            activeStudies = activeItems,
            phaseCounts = phaseCounts,
            totalActiveAnimals = activeItems.sumOf { it.animalCount },
            totalEnrolledAnimals = animals.size,
        )
    }
}
