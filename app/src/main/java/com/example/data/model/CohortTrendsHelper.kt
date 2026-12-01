package com.example.data.model

data class CohortTrendsOption(
    val groupCode: String,
    val groupLabel: String,
    val animalCount: Int,
)

data class CohortTrendDayPoint(
    val studyDay: Long,
    val meanBodyWeightG: Double? = null,
    val minBodyWeightG: Double? = null,
    val maxBodyWeightG: Double? = null,
    val weightSampleCount: Int = 0,
    val meanFoodConsumedG: Double? = null,
    val minFoodConsumedG: Double? = null,
    val maxFoodConsumedG: Double? = null,
    val foodSampleCount: Int = 0,
)

data class AnimalCohortTrajectory(
    val animal: AnimalSubject,
    val weightPoints: List<Pair<Long, Double>>,
    val foodPoints: List<Pair<Long, Double>>,
    val latestWeightG: Double?,
    val weightDeltaPct: Double?,
    val meanFoodConsumedG: Double?,
)

data class CohortTrendsSummary(
    val study: Study,
    val groupCode: String,
    val groupLabel: String,
    val animalCount: Int,
    val dayPoints: List<CohortTrendDayPoint>,
    val animalTrajectories: List<AnimalCohortTrajectory>,
    val meanLatestWeightG: Double?,
    val meanWeightChangePct: Double?,
    val meanDailyFoodG: Double?,
)

object CohortTrendsHelper {

    fun availableCohorts(
        study: Study?,
        animals: List<AnimalSubject>,
    ): List<CohortTrendsOption> {
        if (study == null) return emptyList()
        val scopedAnimals = animals.filter { it.studyId == study.id }
        val declaredOrder = linkedMapOf<String, String>()
        study.doseGroupLabels.forEachIndexed { idx, label ->
            val code = CohortGroupHelper.extractGroupCode(label, idx)
            declaredOrder[code] = label
        }
        val allCodes = linkedSetOf<String>().apply {
            addAll(declaredOrder.keys)
            addAll(scopedAnimals.map { it.groupCode.ifBlank { "G1" } }.sorted())
        }
        return allCodes.map { code ->
            val count = scopedAnimals.count { it.groupCode.ifBlank { "G1" } == code }
            CohortTrendsOption(
                groupCode = code,
                groupLabel = declaredOrder[code] ?: code,
                animalCount = count,
            )
        }
    }

    fun extractFoodConsumedG(record: InLifeRecord): Double? {
        return when (record.parsedType) {
            InLifeRecordType.FEEDING -> {
                if (record.foodGivenG > 0.0) {
                    (record.foodGivenG - record.foodRemainingG).coerceAtLeast(0.0)
                } else null
            }
            InLifeRecordType.BODY_WEIGHT -> {
                if (record.foodGivenG > 0.0) {
                    (record.foodGivenG - record.foodRemainingG).coerceAtLeast(0.0)
                } else null
            }
            else -> null
        }
    }

    fun computeCohortTrends(
        study: Study,
        groupCode: String,
        animals: List<AnimalSubject>,
        inLifeRecords: List<InLifeRecord>,
    ): CohortTrendsSummary {
        val cleanGroup = groupCode.ifBlank { "G1" }
        val options = availableCohorts(study, animals)
        val groupLabel = options.firstOrNull { it.groupCode == cleanGroup }?.groupLabel ?: cleanGroup

        val cohortAnimals = animals
            .filter { it.studyId == study.id && it.groupCode.ifBlank { "G1" } == cleanGroup }
            .sortedBy { it.animalCode }
        val cohortAnimalIds = cohortAnimals.map { it.id }.toSet()

        val cohortRecords = inLifeRecords.filter { rec ->
            rec.studyId == study.id &&
                (rec.animalId in cohortAnimalIds ||
                    (cohortAnimalIds.isEmpty() && rec.groupCode.ifBlank { "G1" } == cleanGroup))
        }

        // Map per-animal daily values (explicit FEEDING takes priority over BODY_WEIGHT ration delta on same day)
        val trajectories = cohortAnimals.map { animal ->
            val animalRecords = cohortRecords.filter { it.animalId == animal.id }

            val weightByDay = animalRecords
                .filter { it.parsedType == InLifeRecordType.BODY_WEIGHT && it.bodyWeightG > 0.0 }
                .groupBy { it.studyDay }
                .toSortedMap()
                .mapValues { (_, list) -> list.last().bodyWeightG }

            val feedingByDay = animalRecords
                .filter { it.parsedType == InLifeRecordType.FEEDING }
                .mapNotNull { rec -> extractFoodConsumedG(rec)?.let { rec.studyDay to it } }
                .groupBy({ it.first }, { it.second })
                .mapValues { (_, list) -> list.last() }

            val fallbackFoodByDay = animalRecords
                .filter { it.parsedType == InLifeRecordType.BODY_WEIGHT }
                .mapNotNull { rec -> extractFoodConsumedG(rec)?.let { rec.studyDay to it } }
                .groupBy({ it.first }, { it.second })
                .mapValues { (_, list) -> list.last() }

            val mergedFoodByDay = (fallbackFoodByDay + feedingByDay).toSortedMap()

            val weightPoints = weightByDay.entries.map { it.key to it.value }
            val foodPoints = mergedFoodByDay.entries.map { it.key to it.value }
            val latestW = weightPoints.lastOrNull()?.second
                ?: animal.latestWeightG.takeIf { it > 0.0 }
            val baseW = weightPoints.firstOrNull()?.second
                ?: animal.baselineWeightG.takeIf { it > 0.0 }
            val deltaPct = if (latestW != null && baseW != null && baseW > 0.0) {
                ((latestW - baseW) / baseW) * 100.0
            } else null

            AnimalCohortTrajectory(
                animal = animal,
                weightPoints = weightPoints,
                foodPoints = foodPoints,
                latestWeightG = latestW,
                weightDeltaPct = deltaPct,
                meanFoodConsumedG = foodPoints.map { it.second }.takeIf { it.isNotEmpty() }?.average(),
            )
        }

        val allDays = sortedSetOf<Long>().apply {
            trajectories.forEach { traj ->
                traj.weightPoints.forEach { add(it.first) }
                traj.foodPoints.forEach { add(it.first) }
            }
            if (cohortAnimals.isEmpty()) {
                cohortRecords.forEach { rec ->
                    if ((rec.parsedType == InLifeRecordType.BODY_WEIGHT && rec.bodyWeightG > 0.0) ||
                        extractFoodConsumedG(rec) != null
                    ) {
                        add(rec.studyDay)
                    }
                }
            }
        }

        val dayPoints = allDays.map { day ->
            val dayWeights = if (trajectories.isNotEmpty()) {
                trajectories.mapNotNull { traj -> traj.weightPoints.firstOrNull { it.first == day }?.second }
            } else {
                cohortRecords
                    .filter { it.studyDay == day && it.parsedType == InLifeRecordType.BODY_WEIGHT && it.bodyWeightG > 0.0 }
                    .map { it.bodyWeightG }
            }
            val dayFoods = if (trajectories.isNotEmpty()) {
                trajectories.mapNotNull { traj -> traj.foodPoints.firstOrNull { it.first == day }?.second }
            } else {
                cohortRecords
                    .filter { it.studyDay == day }
                    .mapNotNull { extractFoodConsumedG(it) }
            }
            CohortTrendDayPoint(
                studyDay = day,
                meanBodyWeightG = dayWeights.takeIf { it.isNotEmpty() }?.average(),
                minBodyWeightG = dayWeights.minOrNull(),
                maxBodyWeightG = dayWeights.maxOrNull(),
                weightSampleCount = dayWeights.size,
                meanFoodConsumedG = dayFoods.takeIf { it.isNotEmpty() }?.average(),
                minFoodConsumedG = dayFoods.minOrNull(),
                maxFoodConsumedG = dayFoods.maxOrNull(),
                foodSampleCount = dayFoods.size,
            )
        }

        val latestWeights = trajectories.mapNotNull { it.latestWeightG }
        val weightChanges = trajectories.mapNotNull { it.weightDeltaPct }
        val dailyFoods = dayPoints.mapNotNull { it.meanFoodConsumedG }

        return CohortTrendsSummary(
            study = study,
            groupCode = cleanGroup,
            groupLabel = groupLabel,
            animalCount = cohortAnimals.size,
            dayPoints = dayPoints,
            animalTrajectories = trajectories,
            meanLatestWeightG = latestWeights.takeIf { it.isNotEmpty() }?.average(),
            meanWeightChangePct = weightChanges.takeIf { it.isNotEmpty() }?.average(),
            meanDailyFoodG = dailyFoods.takeIf { it.isNotEmpty() }?.average(),
        )
    }
}
