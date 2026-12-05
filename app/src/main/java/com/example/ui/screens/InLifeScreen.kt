package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AnimalSubject
import com.example.data.model.ESignSubmissionMetadata
import com.example.data.model.ESignVerifyResult
import com.example.data.model.InLifeRecord
import com.example.data.model.InLifeRecordType
import com.example.data.model.ObsSeverity
import com.example.data.model.Study
import com.example.data.model.StudyStatus
import com.example.ui.adaptive.LocalAdaptiveSpec
import com.example.ui.components.AnimalBarcodeScannerDialog
import com.example.ui.components.DailyVitalsEntryForm
import com.example.ui.components.ESignDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SeverityBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.formatExactTimestamp
import com.example.ui.components.formatTimestamp
import com.example.ui.components.groupColorFor
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import com.example.ui.viewmodel.UiState
import java.util.Locale

private sealed interface PendingInLifeSubmission {
    val study: Study
    val animal: AnimalSubject
    val studyDay: Long
    val notes: String

    data class BodyWeight(
        override val study: Study,
        override val animal: AnimalSubject,
        override val studyDay: Long,
        val weightG: Double,
        val foodGivenG: Double = 0.0,
        val foodRemainingG: Double,
        val bodyTempC: Double = 0.0,
        val obsCategory: String = "",
        val obsFinding: String = "",
        val obsSeverity: ObsSeverity = ObsSeverity.NONE,
        override val notes: String,
    ) : PendingInLifeSubmission

    data class Observation(
        override val study: Study,
        override val animal: AnimalSubject,
        override val studyDay: Long,
        val category: String,
        val finding: String,
        val severity: ObsSeverity,
        override val notes: String,
    ) : PendingInLifeSubmission

    data class Dosing(
        override val study: Study,
        override val animal: AnimalSubject,
        override val studyDay: Long,
        val doseTargetMgKg: Double,
        val doseVolumeMl: Double,
        val doseRoute: String,
        val testArticleLot: String,
        override val notes: String,
    ) : PendingInLifeSubmission

    data class Feeding(
        override val study: Study,
        override val animal: AnimalSubject,
        override val studyDay: Long,
        val foodGivenG: Double,
        val foodRemainingG: Double,
        override val notes: String,
    ) : PendingInLifeSubmission
}

private data class PendingInLifeEditPayload(
    val existing: InLifeRecord,
    val updated: InLifeRecord,
    val reason: String,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InLifeScreen(
    studiesState: UiState<List<Study>>,
    animalsState: UiState<List<AnimalSubject>>,
    inLifeState: UiState<List<InLifeRecord>>,
    preselectedStudyId: String?,
    preselectedAnimalId: String? = null,
    isMutating: Boolean,
    operatorName: String = "",
    operatorId: String = "",
    expectedUsernameHint: String = "",
    needsPasswordSetup: Boolean = false,
    onAuthenticateESign: (suspend (String, String, String) -> ESignVerifyResult)? = null,
    onCaptureWeight: (Study, AnimalSubject, Long, Double, Double, String, ESignSubmissionMetadata) -> Unit,
    onCaptureDailyVitals: ((Study, AnimalSubject, Long, Double, Double, Double, Double, String, String, ObsSeverity, String, ESignSubmissionMetadata) -> Unit)? = null,
    onCaptureObservation: (Study, AnimalSubject, Long, String, String, ObsSeverity, String, ESignSubmissionMetadata) -> Unit,
    onCaptureDosing: (Study, AnimalSubject, Long, Double, Double, String, String, String, ESignSubmissionMetadata) -> Unit,
    onCaptureFeeding: (Study, AnimalSubject, Long, Double, Double, String, ESignSubmissionMetadata) -> Unit = { _, _, _, _, _, _, _ -> },
    onUpdateRecord: (InLifeRecord, InLifeRecord, String, ESignSubmissionMetadata?) -> Unit = { _, _, _, _ -> },
    onSignOffRecord: (InLifeRecord, String, String, String) -> Unit,
    onGoToStudies: () -> Unit,
) {
    val strings = LocalStrings.current
    val spec = LocalAdaptiveSpec.current
    val studies = (studiesState as? UiState.Success)?.data.orEmpty()
    val animals = (animalsState as? UiState.Success)?.data.orEmpty()
    val records = (inLifeState as? UiState.Success)?.data.orEmpty()

    var selectedStudyId by remember { mutableStateOf(preselectedStudyId) }
    LaunchedEffect(studies, preselectedStudyId) {
        if (preselectedStudyId != null) selectedStudyId = preselectedStudyId
        else if (selectedStudyId == null && studies.isNotEmpty()) {
            selectedStudyId = studies.firstOrNull { it.parsedStatus != StudyStatus.LOCKED }?.id ?: studies.first().id
        }
    }

    val currentStudy = studies.firstOrNull { it.id == selectedStudyId }
    val studyAnimals = remember(animals, currentStudy?.id) {
        if (currentStudy == null) emptyList() else animals.filter { it.studyId == currentStudy.id }
    }
    val studyRecords = remember(records, currentStudy?.id) {
        if (currentStudy == null) emptyList() else records.filter { it.studyId == currentStudy.id }
    }

    var selectedAnimalId by remember { mutableStateOf<String?>(preselectedAnimalId) }
    LaunchedEffect(studyAnimals, preselectedAnimalId) {
        if (preselectedAnimalId != null && studyAnimals.any { it.id == preselectedAnimalId }) {
            selectedAnimalId = preselectedAnimalId
        } else if (studyAnimals.none { it.id == selectedAnimalId }) {
            selectedAnimalId = studyAnimals.firstOrNull()?.id
        }
    }
    val currentAnimal = studyAnimals.firstOrNull { it.id == selectedAnimalId }

    var showScannerDialog by remember { mutableStateOf(false) }
    var subjectIdInput by remember { mutableStateOf("") }
    var scanMatchBanner by remember { mutableStateOf<String?>(null) }

    var captureModeIndex by remember { mutableIntStateOf(0) }
    val captureModes = listOf(
        InLifeRecordType.BODY_WEIGHT,
        InLifeRecordType.FEEDING,
        InLifeRecordType.CLINICAL_OBS,
        InLifeRecordType.DOSING,
    )

    var studyDayStr by remember { mutableStateOf("22") }
    // Body Weight & Feeding inputs
    var weightInput by remember { mutableStateOf("") }
    var foodGivenInput by remember { mutableStateOf("45.0") }
    var foodRemainingInput by remember { mutableStateOf("18.0") }
    // Clinical Observation inputs (Standardized Lexicon)
    val obsCategories = strings.obsCategories
    val obsLexicon = strings.obsLexicon
    var selectedCategory by remember(strings.isEnglish) { mutableStateOf(obsCategories.first()) }
    var selectedFinding by remember(strings.isEnglish) { mutableStateOf(obsLexicon.first()) }
    var selectedSeverity by remember { mutableStateOf(ObsSeverity.NONE) }
    // Dosing inputs
    var doseConcMgMl by remember { mutableStateOf("15.0") }
    var doseRoute by remember(strings.isEnglish) { mutableStateOf(strings.defaultDoseRoute) }
    var testArticleLot by remember { mutableStateOf("LOT-20261015") }
    var notesInput by remember { mutableStateOf("") }

    var eSignTarget by remember { mutableStateOf<InLifeRecord?>(null) }
    var pendingSubmission by remember { mutableStateOf<PendingInLifeSubmission?>(null) }
    var editingRecord by remember { mutableStateOf<InLifeRecord?>(null) }
    var pendingEditForESign by remember { mutableStateOf<PendingInLifeEditPayload?>(null) }

    LaunchedEffect(currentAnimal?.id) {
        if (currentAnimal != null) {
            if (weightInput.isBlank()) {
                weightInput = String.format(Locale.US, "%.1f", currentAnimal.latestWeightG)
            }
            if (subjectIdInput.isBlank()) {
                subjectIdInput = currentAnimal.animalCode
            }
        }
    }

    val onAnimalChipClick: (AnimalSubject) -> Unit = { animal ->
        selectedAnimalId = animal.id
        subjectIdInput = animal.animalCode
        scanMatchBanner = null
        weightInput = String.format(Locale.US, "%.1f", animal.latestWeightG)
    }

    val onSubjectIdChange: (String) -> Unit = { typed ->
        subjectIdInput = typed
        scanMatchBanner = null
        val clean = typed.trim()
        if (clean.isNotEmpty()) {
            val matched = studyAnimals.firstOrNull {
                it.animalCode.equals(clean, ignoreCase = true) ||
                    it.rfidTag.equals(clean, ignoreCase = true) ||
                    it.id == clean
            } ?: animals.firstOrNull {
                it.animalCode.equals(clean, ignoreCase = true) ||
                    it.rfidTag.equals(clean, ignoreCase = true) ||
                    it.id == clean
            }
            if (matched != null) {
                if (matched.studyId != selectedStudyId && matched.studyId.isNotBlank()) {
                    selectedStudyId = matched.studyId
                }
                selectedAnimalId = matched.id
                weightInput = String.format(Locale.US, "%.1f", matched.latestWeightG)
            }
        }
    }

    if (spec.isTwoPane && studies.isNotEmpty() && !(currentStudy != null && studyAnimals.isEmpty())) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = spec.horizontalPadding, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column {
                Text(
                    text = strings.inLifeHeader,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = strings.inLifeSubheader,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                studies.forEach { st ->
                    FilterChip(
                        selected = st.id == currentStudy?.id,
                        onClick = { selectedStudyId = st.id },
                        label = { Text(st.studyCode, style = LabMonoTextStyle) },
                    )
                }
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.52f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    InLifeAnimalSelectorCard(
                        studyAnimals = studyAnimals,
                        currentAnimal = currentAnimal,
                        subjectIdInput = subjectIdInput,
                        scanMatchBanner = scanMatchBanner,
                        onSubjectIdChange = onSubjectIdChange,
                        onClearSubjectId = {
                            subjectIdInput = ""
                            scanMatchBanner = null
                        },
                        onClearScanBanner = { scanMatchBanner = null },
                        onOpenScanner = { showScannerDialog = true },
                        onSelectAnimal = onAnimalChipClick,
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        captureModes.forEachIndexed { idx, mode ->
                            SegmentedButton(
                                selected = captureModeIndex == idx,
                                onClick = { captureModeIndex = idx },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = captureModes.size),
                                icon = {
                                    val icon = when (mode) {
                                        InLifeRecordType.BODY_WEIGHT -> Icons.Filled.MonitorWeight
                                        InLifeRecordType.FEEDING -> Icons.Filled.Restaurant
                                        InLifeRecordType.CLINICAL_OBS -> Icons.Filled.Visibility
                                        InLifeRecordType.DOSING,
                                        InLifeRecordType.TEMPERATURE,
                                        InLifeRecordType.QUARANTINE -> Icons.Filled.Medication
                                    }
                                    Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = {
                                    Text(
                                        text = when (mode) {
                                            InLifeRecordType.BODY_WEIGHT -> strings.modeBodyWeight
                                            InLifeRecordType.FEEDING -> strings.modeFeeding
                                            InLifeRecordType.CLINICAL_OBS -> strings.modeClinicalObs
                                            InLifeRecordType.DOSING -> strings.modeDosing
                                            else -> strings.inLifeType(mode)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                },
                                modifier = Modifier.testTag("inlife_mode_${mode.code}"),
                            )
                        }
                    }
                    if (currentStudy != null && currentAnimal != null) {
                        val isStudyLocked = currentStudy.parsedStatus == StudyStatus.LOCKED
                        if (captureModes[captureModeIndex] == InLifeRecordType.BODY_WEIGHT) {
                            DailyVitalsEntryForm(
                                study = currentStudy,
                                animal = currentAnimal,
                                isMutating = isMutating,
                                isStudyLocked = isStudyLocked,
                                initialStudyDay = studyDayStr.toLongOrNull() ?: 22L,
                                onSubmitVitals = { day, weight, foodGiven, foodRemaining, tempC, symptomCategory, symptomFinding, symptomSeverity, vitalsNotes ->
                                    studyDayStr = day.toString()
                                    pendingSubmission = PendingInLifeSubmission.BodyWeight(
                                        study = currentStudy,
                                        animal = currentAnimal,
                                        studyDay = day,
                                        weightG = weight,
                                        foodGivenG = foodGiven,
                                        foodRemainingG = foodRemaining,
                                        bodyTempC = tempC ?: 0.0,
                                        obsCategory = symptomCategory,
                                        obsFinding = symptomFinding,
                                        obsSeverity = symptomSeverity,
                                        notes = vitalsNotes,
                                    )
                                },
                            )
                        } else {
                            InLifeOtherCaptureCard(
                                mode = captureModes[captureModeIndex],
                                currentStudy = currentStudy,
                                currentAnimal = currentAnimal,
                                isMutating = isMutating,
                                isStudyLocked = isStudyLocked,
                                studyDayStr = studyDayStr,
                                onStudyDayChange = { studyDayStr = it },
                                notesInput = notesInput,
                                onNotesChange = { notesInput = it },
                                foodGivenInput = foodGivenInput,
                                onFoodGivenChange = { foodGivenInput = it },
                                foodRemainingInput = foodRemainingInput,
                                onFoodRemainingChange = { foodRemainingInput = it },
                                obsCategories = obsCategories,
                                selectedCategory = selectedCategory,
                                onSelectCategory = { selectedCategory = it },
                                obsLexicon = obsLexicon,
                                selectedFinding = selectedFinding,
                                onSelectFinding = { finding ->
                                    selectedFinding = finding
                                    selectedSeverity = if (finding == strings.normalLexiconItem) ObsSeverity.NONE else ObsSeverity.MILD
                                },
                                selectedSeverity = selectedSeverity,
                                onSelectSeverity = { selectedSeverity = it },
                                doseConcMgMl = doseConcMgMl,
                                onDoseConcChange = { doseConcMgMl = it },
                                doseRoute = doseRoute,
                                onDoseRouteChange = { doseRoute = it },
                                testArticleLot = testArticleLot,
                                onLotChange = { testArticleLot = it },
                                onSetPendingSubmission = { pendingSubmission = it },
                            )
                        }
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .weight(0.48f)
                        .fillMaxHeight()
                        .testTag("inlife_lazy_column"),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Text(
                            text = "${strings.recentInLifeTitle} (${studyRecords.size})",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    if (studyRecords.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = strings.emptyInLifeTitle,
                                subtitle = strings.emptyInLifeSub,
                            )
                        }
                    } else {
                        items(studyRecords.take(25), key = { it.id }) { rec ->
                            InLifeHistoryRecordCard(
                                rec = rec,
                                isMutating = isMutating,
                                onEdit = { editingRecord = rec },
                                onESign = { eSignTarget = rec },
                            )
                        }
                    }
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("inlife_lazy_column"),
            contentPadding = PaddingValues(spec.horizontalPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(
                    text = strings.inLifeHeader,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = strings.inLifeSubheader,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (studies.isEmpty()) {
                item {
                    EmptyStateView(
                        title = strings.noStudyForInLife,
                        subtitle = strings.noStudyForInLifeSub,
                        actionLabel = strings.goToStudiesBtn,
                        onAction = onGoToStudies,
                    )
                }
                return@LazyColumn
            }

            // Study Selector Chips
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    studies.forEach { st ->
                        FilterChip(
                            selected = st.id == currentStudy?.id,
                            onClick = { selectedStudyId = st.id },
                            label = { Text(st.studyCode, style = LabMonoTextStyle) },
                        )
                    }
                }
            }

            if (currentStudy != null && studyAnimals.isEmpty()) {
                item {
                    EmptyStateView(
                        title = String.format(Locale.US, strings.noAnimalsInStudyFmt, currentStudy.studyCode),
                        subtitle = strings.noAnimalsInStudySub,
                        actionLabel = strings.goToStudyBtn,
                        onAction = onGoToStudies,
                    )
                }
                return@LazyColumn
            }

            // Animal Selector Strip
            item {
                InLifeAnimalSelectorCard(
                    studyAnimals = studyAnimals,
                    currentAnimal = currentAnimal,
                    subjectIdInput = subjectIdInput,
                    scanMatchBanner = scanMatchBanner,
                    onSubjectIdChange = onSubjectIdChange,
                    onClearSubjectId = {
                        subjectIdInput = ""
                        scanMatchBanner = null
                    },
                    onClearScanBanner = { scanMatchBanner = null },
                    onOpenScanner = { showScannerDialog = true },
                    onSelectAnimal = onAnimalChipClick,
                )
            }

            // Capture Mode Segmented Tabs
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    captureModes.forEachIndexed { idx, mode ->
                        SegmentedButton(
                            selected = captureModeIndex == idx,
                            onClick = { captureModeIndex = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = captureModes.size),
                            icon = {
                                val icon = when (mode) {
                                    InLifeRecordType.BODY_WEIGHT -> Icons.Filled.MonitorWeight
                                    InLifeRecordType.FEEDING -> Icons.Filled.Restaurant
                                    InLifeRecordType.CLINICAL_OBS -> Icons.Filled.Visibility
                                    InLifeRecordType.DOSING,
                                    InLifeRecordType.TEMPERATURE,
                                    InLifeRecordType.QUARANTINE -> Icons.Filled.Medication
                                }
                                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = {
                                Text(
                                    text = when (mode) {
                                        InLifeRecordType.BODY_WEIGHT -> strings.modeBodyWeight
                                        InLifeRecordType.FEEDING -> strings.modeFeeding
                                        InLifeRecordType.CLINICAL_OBS -> strings.modeClinicalObs
                                        InLifeRecordType.DOSING -> strings.modeDosing
                                        else -> strings.inLifeType(mode)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                )
                            },
                            modifier = Modifier.testTag("inlife_mode_${mode.code}"),
                        )
                    }
                }
            }

            // Active Capture Form Card
            if (currentStudy != null && currentAnimal != null) {
                val isStudyLocked = currentStudy.parsedStatus == StudyStatus.LOCKED
                item {
                    if (captureModes[captureModeIndex] == InLifeRecordType.BODY_WEIGHT) {
                        DailyVitalsEntryForm(
                            study = currentStudy,
                            animal = currentAnimal,
                            isMutating = isMutating,
                            isStudyLocked = isStudyLocked,
                            initialStudyDay = studyDayStr.toLongOrNull() ?: 22L,
                            onSubmitVitals = { day, weight, foodGiven, foodRemaining, tempC, symptomCategory, symptomFinding, symptomSeverity, vitalsNotes ->
                                studyDayStr = day.toString()
                                pendingSubmission = PendingInLifeSubmission.BodyWeight(
                                    study = currentStudy,
                                    animal = currentAnimal,
                                    studyDay = day,
                                    weightG = weight,
                                    foodGivenG = foodGiven,
                                    foodRemainingG = foodRemaining,
                                    bodyTempC = tempC ?: 0.0,
                                    obsCategory = symptomCategory,
                                    obsFinding = symptomFinding,
                                    obsSeverity = symptomSeverity,
                                    notes = vitalsNotes,
                                )
                            },
                        )
                    } else {
                        InLifeOtherCaptureCard(
                            mode = captureModes[captureModeIndex],
                            currentStudy = currentStudy,
                            currentAnimal = currentAnimal,
                            isMutating = isMutating,
                            isStudyLocked = isStudyLocked,
                            studyDayStr = studyDayStr,
                            onStudyDayChange = { studyDayStr = it },
                            notesInput = notesInput,
                            onNotesChange = { notesInput = it },
                            foodGivenInput = foodGivenInput,
                            onFoodGivenChange = { foodGivenInput = it },
                            foodRemainingInput = foodRemainingInput,
                            onFoodRemainingChange = { foodRemainingInput = it },
                            obsCategories = obsCategories,
                            selectedCategory = selectedCategory,
                            onSelectCategory = { selectedCategory = it },
                            obsLexicon = obsLexicon,
                            selectedFinding = selectedFinding,
                            onSelectFinding = { finding ->
                                selectedFinding = finding
                                selectedSeverity = if (finding == strings.normalLexiconItem) ObsSeverity.NONE else ObsSeverity.MILD
                            },
                            selectedSeverity = selectedSeverity,
                            onSelectSeverity = { selectedSeverity = it },
                            doseConcMgMl = doseConcMgMl,
                            onDoseConcChange = { doseConcMgMl = it },
                            doseRoute = doseRoute,
                            onDoseRouteChange = { doseRoute = it },
                            testArticleLot = testArticleLot,
                            onLotChange = { testArticleLot = it },
                            onSetPendingSubmission = { pendingSubmission = it },
                        )
                    }
                }
            }

            // In-Life Capture History Stream
            item {
                Text(
                    text = "${strings.recentInLifeTitle} (${studyRecords.size})",
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            if (studyRecords.isEmpty()) {
                item {
                    EmptyStateView(
                        title = strings.emptyInLifeTitle,
                        subtitle = strings.emptyInLifeSub,
                    )
                }
            } else {
                items(studyRecords.take(25), key = { it.id }) { rec ->
                    InLifeHistoryRecordCard(
                        rec = rec,
                        isMutating = isMutating,
                        onEdit = { editingRecord = rec },
                        onESign = { eSignTarget = rec },
                    )
                }
            }
        }
    }

    pendingSubmission?.let { pending ->
        val summary = when (pending) {
            is PendingInLifeSubmission.BodyWeight -> if (
                pending.foodGivenG > 0.0 ||
                pending.bodyTempC > 0.0 ||
                pending.obsFinding.isNotBlank() ||
                pending.obsSeverity != ObsSeverity.NONE
            ) {
                val netFood = (pending.foodGivenG - pending.foodRemainingG).coerceAtLeast(0.0)
                val tempPart = if (pending.bodyTempC > 0.0) String.format(Locale.US, " · %.1f°C", pending.bodyTempC) else ""
                val symptomPart = if (pending.obsFinding.isNotBlank() || pending.obsSeverity != ObsSeverity.NONE) {
                    String.format(
                        Locale.US,
                        strings.dailyVitalsSummarySymptomFmt,
                        pending.obsFinding.ifBlank { strings.severity(pending.obsSeverity) },
                        strings.severity(pending.obsSeverity),
                    )
                } else ""
                String.format(
                    Locale.US,
                    strings.eSignSubmitVitalsSummaryFmt,
                    pending.studyDay,
                    pending.weightG,
                    netFood,
                    "$tempPart$symptomPart",
                )
            } else {
                String.format(
                    Locale.US,
                    strings.eSignSubmitWeightSummaryFmt,
                    pending.studyDay,
                    pending.weightG,
                    pending.foodRemainingG,
                )
            }
            is PendingInLifeSubmission.Observation -> String.format(
                Locale.US,
                strings.eSignSubmitObsSummaryFmt,
                pending.studyDay,
                pending.category,
                pending.finding,
                strings.severity(pending.severity),
            )
            is PendingInLifeSubmission.Dosing -> String.format(
                Locale.US,
                strings.eSignSubmitDosingSummaryFmt,
                pending.studyDay,
                pending.doseTargetMgKg,
                pending.doseVolumeMl,
                pending.doseRoute,
            )
            is PendingInLifeSubmission.Feeding -> String.format(
                Locale.US,
                strings.eSignSubmitFeedingSummaryFmt,
                pending.studyDay,
                pending.foodGivenG,
                pending.foodRemainingG,
                (pending.foodGivenG - pending.foodRemainingG).coerceAtLeast(0.0),
            )
        }
        ESignDialog(
            targetTitle = "${pending.study.studyCode} / ${pending.animal.animalCode} · Day ${pending.studyDay}",
            allowLockOption = false,
            signerName = operatorName,
            signerId = operatorId,
            operationSummary = summary,
            expectedUsernameHint = expectedUsernameHint,
            needsPasswordSetup = needsPasswordSetup,
            onAuthenticate = onAuthenticateESign,
            onDismiss = { pendingSubmission = null },
            onConfirm = { verifiedUsername, meaning, reason, _ ->
                val eSign = ESignSubmissionMetadata(
                    signedByUsername = verifiedUsername,
                    signatureMeaning = meaning,
                    reason = reason,
                )
                when (pending) {
                    is PendingInLifeSubmission.BodyWeight -> {
                        val dailyHandler = onCaptureDailyVitals
                        if (dailyHandler != null) {
                            dailyHandler(
                                pending.study,
                                pending.animal,
                                pending.studyDay,
                                pending.weightG,
                                pending.foodGivenG,
                                pending.foodRemainingG,
                                pending.bodyTempC,
                                pending.obsCategory,
                                pending.obsFinding,
                                pending.obsSeverity,
                                pending.notes,
                                eSign,
                            )
                        } else {
                            onCaptureWeight(
                                pending.study,
                                pending.animal,
                                pending.studyDay,
                                pending.weightG,
                                pending.foodRemainingG,
                                pending.notes,
                                eSign,
                            )
                        }
                    }
                    is PendingInLifeSubmission.Observation -> onCaptureObservation(
                        pending.study,
                        pending.animal,
                        pending.studyDay,
                        pending.category,
                        pending.finding,
                        pending.severity,
                        pending.notes,
                        eSign,
                    )
                    is PendingInLifeSubmission.Dosing -> onCaptureDosing(
                        pending.study,
                        pending.animal,
                        pending.studyDay,
                        pending.doseTargetMgKg,
                        pending.doseVolumeMl,
                        pending.doseRoute,
                        pending.testArticleLot,
                        pending.notes,
                        eSign,
                    )
                    is PendingInLifeSubmission.Feeding -> onCaptureFeeding(
                        pending.study,
                        pending.animal,
                        pending.studyDay,
                        pending.foodGivenG,
                        pending.foodRemainingG,
                        pending.notes,
                        eSign,
                    )
                }
                notesInput = ""
                pendingSubmission = null
            },
        )
    }

    editingRecord?.let { target ->
        EditInLifeRecordDialog(
            record = target,
            onDismiss = { editingRecord = null },
            onProceedToESign = { updated, reason ->
                pendingEditForESign = PendingInLifeEditPayload(
                    existing = target,
                    updated = updated,
                    reason = reason,
                )
                editingRecord = null
            },
        )
    }

    pendingEditForESign?.let { payload ->
        ESignDialog(
            targetTitle = "${payload.existing.studyCode} / ${payload.existing.animalCode} · Day ${payload.updated.studyDay}",
            allowLockOption = false,
            signerName = operatorName,
            signerId = operatorId,
            operationSummary = "${payload.reason} | ${payload.existing.clinicalSnapshot()} -> ${payload.updated.clinicalSnapshot()}",
            expectedUsernameHint = expectedUsernameHint,
            needsPasswordSetup = needsPasswordSetup,
            initialReason = payload.reason,
            onAuthenticate = onAuthenticateESign,
            onDismiss = { pendingEditForESign = null },
            onConfirm = { verifiedUsername, meaning, signReason, _ ->
                onUpdateRecord(
                    payload.existing,
                    payload.updated,
                    signReason,
                    ESignSubmissionMetadata(
                        signedByUsername = verifiedUsername,
                        signatureMeaning = meaning,
                        reason = signReason,
                    ),
                )
                pendingEditForESign = null
            },
        )
    }

    eSignTarget?.let { target ->
        ESignDialog(
            targetTitle = "${target.studyCode} / ${target.animalCode} Day ${target.studyDay}",
            allowLockOption = false,
            signerName = operatorName,
            signerId = operatorId,
            expectedUsernameHint = expectedUsernameHint,
            needsPasswordSetup = needsPasswordSetup,
            onAuthenticate = onAuthenticateESign,
            onDismiss = { eSignTarget = null },
            onConfirm = { verifiedUsername, meaning, reason, _ ->
                onSignOffRecord(target, meaning, reason, verifiedUsername)
                eSignTarget = null
            },
        )
    }

    if (showScannerDialog) {
        AnimalBarcodeScannerDialog(
            studies = studies,
            animals = animals,
            preferredStudyId = currentStudy?.id,
            onDismiss = { showScannerDialog = false },
            onAnimalIdentified = { matchedAnimal, matchedStudy, matchedBy, _ ->
                if (matchedStudy != null) {
                    selectedStudyId = matchedStudy.id
                } else if (matchedAnimal.studyId.isNotBlank()) {
                    selectedStudyId = matchedAnimal.studyId
                }
                selectedAnimalId = matchedAnimal.id
                subjectIdInput = matchedAnimal.animalCode
                weightInput = String.format(Locale.US, "%.1f", matchedAnimal.latestWeightG)
                scanMatchBanner = String.format(
                    Locale.US,
                    strings.scanAutoFilledBannerFmt,
                    matchedAnimal.animalCode,
                    matchedStudy?.studyCode ?: matchedAnimal.studyCode,
                    matchedBy,
                )
                showScannerDialog = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InLifeAnimalSelectorCard(
    studyAnimals: List<AnimalSubject>,
    currentAnimal: AnimalSubject?,
    subjectIdInput: String,
    scanMatchBanner: String?,
    onSubjectIdChange: (String) -> Unit,
    onClearSubjectId: () -> Unit,
    onClearScanBanner: () -> Unit,
    onOpenScanner: () -> Unit,
    onSelectAnimal: (AnimalSubject) -> Unit,
) {
    val strings = LocalStrings.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.selectAnimalTitle,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = onOpenScanner,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("inlife_scan_qr_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCodeScanner,
                        contentDescription = strings.scanSubjectBtn,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.scanSubjectBtn, maxLines = 1)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = subjectIdInput,
                onValueChange = onSubjectIdChange,
                label = { Text(strings.subjectIdAutoFillLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                placeholder = { Text(strings.subjectIdAutoFillHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                trailingIcon = if (subjectIdInput.isNotEmpty()) {
                    {
                        IconButton(onClick = onClearSubjectId) {
                            Icon(Icons.Filled.Close, contentDescription = strings.clearSelectionLabel)
                        }
                    }
                } else null,
                singleLine = true,
                textStyle = LabMonoTextStyle,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("inlife_subject_id_input"),
            )
            if (scanMatchBanner != null) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = LabSemanticColors.VerifiedGreenBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inlife_scan_autofill_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = LabSemanticColors.VerifiedGreen,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = scanMatchBanner,
                                style = MaterialTheme.typography.labelMedium,
                                color = LabSemanticColors.VerifiedGreen,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = onClearScanBanner,
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = strings.scanAutoFillClearCd,
                                tint = LabSemanticColors.VerifiedGreen,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                studyAnimals.forEach { animal ->
                    FilterChip(
                        selected = animal.id == currentAnimal?.id,
                        onClick = { onSelectAnimal(animal) },
                        label = {
                            Text(
                                text = "${animal.groupCode}·${animal.animalCode}",
                                style = LabMonoTextStyle,
                            )
                        },
                        modifier = Modifier.testTag("inlife_animal_chip_${animal.animalCode}"),
                    )
                }
            }
            if (currentAnimal != null) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = String.format(Locale.US, strings.cageAndDoseFmt, currentAnimal.cageId, currentAnimal.doseLevelMgKg.toString()),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            strings.animalWeightSummaryFmt,
                            currentAnimal.baselineWeightG,
                            currentAnimal.latestWeightG,
                            currentAnimal.weightChangePct,
                        ),
                        style = LabMonoTextStyle,
                        color = if (currentAnimal.weightChangePct <= -8.0) LabSemanticColors.AlertRed else MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InLifeOtherCaptureCard(
    mode: InLifeRecordType,
    currentStudy: Study,
    currentAnimal: AnimalSubject,
    isMutating: Boolean,
    isStudyLocked: Boolean,
    studyDayStr: String,
    onStudyDayChange: (String) -> Unit,
    notesInput: String,
    onNotesChange: (String) -> Unit,
    foodGivenInput: String,
    onFoodGivenChange: (String) -> Unit,
    foodRemainingInput: String,
    onFoodRemainingChange: (String) -> Unit,
    obsCategories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    obsLexicon: List<String>,
    selectedFinding: String,
    onSelectFinding: (String) -> Unit,
    selectedSeverity: ObsSeverity,
    onSelectSeverity: (ObsSeverity) -> Unit,
    doseConcMgMl: String,
    onDoseConcChange: (String) -> Unit,
    doseRoute: String,
    onDoseRouteChange: (String) -> Unit,
    testArticleLot: String,
    onLotChange: (String) -> Unit,
    onSetPendingSubmission: (PendingInLifeSubmission) -> Unit,
) {
    val strings = LocalStrings.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = studyDayStr,
                    onValueChange = onStudyDayChange,
                    label = { Text(strings.studyDayLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = onNotesChange,
                    label = { Text(strings.cageSideNotesLabel) },
                    singleLine = true,
                    modifier = Modifier.weight(1.4f),
                )
            }

            when (mode) {
                InLifeRecordType.FEEDING -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = foodGivenInput,
                            onValueChange = onFoodGivenChange,
                            label = { Text(strings.foodGivenLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("input_food_given"),
                        )
                        OutlinedTextField(
                            value = foodRemainingInput,
                            onValueChange = onFoodRemainingChange,
                            label = { Text(strings.foodRemainingLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("input_food_remaining"),
                        )
                    }
                    val givenVal = foodGivenInput.toDoubleOrNull() ?: 0.0
                    val remVal = foodRemainingInput.toDoubleOrNull() ?: 0.0
                    val consumedVal = (givenVal - remVal).coerceAtLeast(0.0)
                    Surface(
                        color = LabSemanticColors.VerifiedGreenBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = String.format(Locale.US, strings.foodConsumedPreviewFmt, consumedVal),
                            style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                            color = LabSemanticColors.VerifiedGreen,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                    Button(
                        onClick = {
                            val given = foodGivenInput.toDoubleOrNull() ?: return@Button
                            val rem = foodRemainingInput.toDoubleOrNull() ?: 0.0
                            val day = studyDayStr.toLongOrNull() ?: 1L
                            onSetPendingSubmission(
                                PendingInLifeSubmission.Feeding(
                                    study = currentStudy,
                                    animal = currentAnimal,
                                    studyDay = day,
                                    foodGivenG = given,
                                    foodRemainingG = rem,
                                    notes = notesInput,
                                )
                            )
                        },
                        enabled = !isMutating && !isStudyLocked && (foodGivenInput.toDoubleOrNull() ?: 0.0) > 0.0,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_feeding_button"),
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isStudyLocked) strings.studyLockedBtn else strings.submitFeedingBtn)
                    }
                }

                InLifeRecordType.CLINICAL_OBS -> {
                    Text(strings.obsCategoryLabel, style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        obsCategories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { onSelectCategory(cat) },
                                label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                    Text(strings.obsLexiconLabel, style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        obsLexicon.forEach { finding ->
                            FilterChip(
                                selected = selectedFinding == finding,
                                onClick = { onSelectFinding(finding) },
                                label = { Text(finding, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                    Text(strings.obsSeverityLabel, style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ObsSeverity.entries.forEach { sev ->
                            FilterChip(
                                selected = selectedSeverity == sev,
                                onClick = { onSelectSeverity(sev) },
                                label = { Text(strings.severity(sev), style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                    Button(
                        onClick = {
                            val day = studyDayStr.toLongOrNull() ?: 1L
                            onSetPendingSubmission(
                                PendingInLifeSubmission.Observation(
                                    study = currentStudy,
                                    animal = currentAnimal,
                                    studyDay = day,
                                    category = selectedCategory,
                                    finding = selectedFinding,
                                    severity = selectedSeverity,
                                    notes = notesInput,
                                )
                            )
                        },
                        enabled = !isMutating && !isStudyLocked,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_obs_button"),
                    ) {
                        Text(strings.submitObsBtn)
                    }
                }

                InLifeRecordType.DOSING -> {
                    val conc = doseConcMgMl.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1.0
                    val targetDose = currentAnimal.doseLevelMgKg
                    val bwKg = currentAnimal.latestWeightG / 1000.0
                    val calcVolMl = if (targetDose <= 0.0) bwKg * 10.0 else (bwKg * targetDose) / conc
                    val formattedVol = String.format(Locale.US, "%.2f", calcVolMl)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = doseConcMgMl,
                            onValueChange = onDoseConcChange,
                            label = { Text(strings.doseConcLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = doseRoute,
                            onValueChange = onDoseRouteChange,
                            label = { Text(strings.doseRouteLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutlinedTextField(
                        value = testArticleLot,
                        onValueChange = onLotChange,
                        label = { Text(strings.testArticleLotLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = String.format(Locale.US, strings.targetDoseWeightFmt, targetDose.toString(), currentAnimal.latestWeightG),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = String.format(Locale.US, strings.calcDoseVolFmt, formattedVol),
                                style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                    Button(
                        onClick = {
                            val day = studyDayStr.toLongOrNull() ?: 1L
                            onSetPendingSubmission(
                                PendingInLifeSubmission.Dosing(
                                    study = currentStudy,
                                    animal = currentAnimal,
                                    studyDay = day,
                                    doseTargetMgKg = targetDose,
                                    doseVolumeMl = formattedVol.toDoubleOrNull() ?: 0.0,
                                    doseRoute = doseRoute,
                                    testArticleLot = testArticleLot,
                                    notes = notesInput,
                                )
                            )
                        },
                        enabled = !isMutating && !isStudyLocked,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_dosing_button"),
                    ) {
                        Text(strings.submitDosingBtn)
                    }
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun InLifeHistoryRecordCard(
    rec: InLifeRecord,
    isMutating: Boolean,
    onEdit: () -> Unit,
    onESign: () -> Unit,
) {
    val strings = LocalStrings.current
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(groupColorFor(rec.groupCode).copy(alpha = 0.16f))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = "${rec.groupCode} · ${rec.animalCode}",
                            style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                            color = groupColorFor(rec.groupCode),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Day ${rec.studyDay} · ${strings.inLifeType(rec.parsedType)}",
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                Text(
                    text = formatTimestamp(rec.createdAt),
                    style = LabMonoTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(6.dp))
            val detailLine = when (rec.parsedType) {
                InLifeRecordType.BODY_WEIGHT -> buildString {
                    if (rec.foodGivenG > 0.0) {
                        append(
                            String.format(
                                Locale.US,
                                strings.weightAndFoodDetailFmt,
                                rec.bodyWeightG.toString(),
                                rec.foodGivenG.toString(),
                                rec.foodRemainingG.toString(),
                                String.format(Locale.US, "%.1f", rec.computedFoodConsumedG),
                            )
                        )
                    } else {
                        append(
                            String.format(
                                Locale.US,
                                strings.weightDetailFmt,
                                rec.bodyWeightG.toString(),
                                rec.foodRemainingG.toString(),
                            )
                        )
                    }
                    if (rec.bodyTempC > 0.0) {
                        append(" · ${rec.bodyTempC} °C")
                    }
                    if (rec.obsFinding.isNotBlank() || rec.parsedSeverity != ObsSeverity.NONE) {
                        append(" · ")
                        append(
                            String.format(
                                Locale.US,
                                strings.dailyVitalsSymptomDetailFmt,
                                rec.obsCategory.ifBlank { strings.obsCategories.first() },
                                rec.obsFinding.ifBlank { strings.severity(rec.parsedSeverity) },
                                strings.severity(rec.parsedSeverity),
                            )
                        )
                    }
                }
                InLifeRecordType.CLINICAL_OBS -> "[${rec.obsCategory}] ${rec.obsFinding}"
                InLifeRecordType.DOSING -> String.format(Locale.US, strings.dosingDetailFmt, rec.doseTargetMgKg.toString(), rec.doseVolumeMl.toString(), rec.doseRoute, rec.testArticleLot)
                InLifeRecordType.FEEDING -> String.format(
                    Locale.US,
                    strings.feedingDetailFmt,
                    rec.foodGivenG.toString(),
                    rec.foodRemainingG.toString(),
                    String.format(Locale.US, "%.1f", rec.computedFoodConsumedG),
                )
                InLifeRecordType.TEMPERATURE -> "${rec.bodyTempC} °C"
                InLifeRecordType.QUARANTINE -> rec.obsFinding.ifBlank { strings.inLifeType(rec.parsedType) }
            }
            Text(text = detailLine, style = MaterialTheme.typography.bodyMedium)
            if (rec.notes.isNotBlank()) {
                Text(
                    text = String.format(Locale.US, strings.notesPrefixFmt, rec.notes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (rec.signedAt != null || rec.signedByUsername.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                val signedTime = formatExactTimestamp(rec.signedAt ?: rec.createdAt)
                val signerDisplay = rec.signedByUsername.ifBlank { rec.operatorName }
                val stampText = if (rec.signatureMeaning.isNotBlank()) {
                    String.format(Locale.US, strings.eSignAuthorStampFmt, signerDisplay, rec.signatureMeaning, signedTime)
                } else {
                    "${strings.eSignSignedByLabel}$signerDisplay · ${strings.eSignSignedAtLabel}$signedTime"
                }
                Text(
                    text = stampText,
                    style = LabMonoTextStyle,
                    color = LabSemanticColors.VerifiedGreen,
                    modifier = Modifier.testTag("inlife_signed_at_${rec.id}"),
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (rec.parsedType == InLifeRecordType.CLINICAL_OBS ||
                        (rec.parsedType == InLifeRecordType.BODY_WEIGHT &&
                            (rec.parsedSeverity != ObsSeverity.NONE || rec.obsFinding.isNotBlank()))
                    ) {
                        SeverityBadge(rec.parsedSeverity)
                    }
                    if (rec.qaSigned) {
                        StatusPill(
                            label = strings.signedLockedBadge,
                            containerColor = LabSemanticColors.VerifiedGreenBg,
                            contentColor = LabSemanticColors.VerifiedGreen,
                            icon = Icons.Filled.VerifiedUser,
                        )
                    }
                }
                if (!rec.qaSigned) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = onEdit,
                            enabled = !isMutating,
                            modifier = Modifier.testTag("edit_inlife_record_${rec.id}"),
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.editClinicalRecordBtn, style = MaterialTheme.typography.labelSmall)
                        }
                        TextButton(onClick = onESign) {
                            Text(strings.eSignAction)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditInLifeRecordDialog(
    record: InLifeRecord,
    onDismiss: () -> Unit,
    onProceedToESign: (InLifeRecord, String) -> Unit,
) {
    val strings = LocalStrings.current
    var dayStr by remember(record.id) { mutableStateOf(record.studyDay.toString()) }
    var weightStr by remember(record.id) { mutableStateOf(record.bodyWeightG.toString()) }
    var foodGivenStr by remember(record.id) { mutableStateOf(record.foodGivenG.toString()) }
    var foodRemStr by remember(record.id) { mutableStateOf(record.foodRemainingG.toString()) }
    var doseTargetStr by remember(record.id) { mutableStateOf(record.doseTargetMgKg.toString()) }
    var doseVolStr by remember(record.id) { mutableStateOf(record.doseVolumeMl.toString()) }
    var doseRouteStr by remember(record.id) { mutableStateOf(record.doseRoute) }
    var lotStr by remember(record.id) { mutableStateOf(record.testArticleLot) }
    var tempStr by remember(record.id) { mutableStateOf(record.bodyTempC.toString()) }
    var notesStr by remember(record.id) { mutableStateOf(record.notes) }
    var reasonStr by remember(record.id) { mutableStateOf(strings.defaultEditClinicalReason) }

    val canSubmit = reasonStr.trim().isNotBlank() && when (record.parsedType) {
        InLifeRecordType.BODY_WEIGHT -> (weightStr.toDoubleOrNull() ?: 0.0) > 0.0
        InLifeRecordType.FEEDING -> (foodGivenStr.toDoubleOrNull() ?: 0.0) > 0.0
        InLifeRecordType.DOSING -> (doseVolStr.toDoubleOrNull() ?: 0.0) >= 0.0 && (doseTargetStr.toDoubleOrNull() ?: -1.0) >= 0.0
        InLifeRecordType.TEMPERATURE -> (tempStr.toDoubleOrNull() ?: 0.0) in 20.0..45.0
        else -> true
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = String.format(Locale.US, strings.editClinicalRecordTitleFmt, record.animalCode, record.studyDay),
                style = MaterialTheme.typography.titleMedium,
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("edit_inlife_dialog"),
            ) {
                OutlinedTextField(
                    value = dayStr,
                    onValueChange = { dayStr = it },
                    label = { Text(strings.studyDayLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                when (record.parsedType) {
                    InLifeRecordType.BODY_WEIGHT -> {
                        OutlinedTextField(
                            value = weightStr,
                            onValueChange = { weightStr = it },
                            label = { Text(strings.measuredWeightLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth().testTag("edit_inlife_weight_input"),
                        )
                        OutlinedTextField(
                            value = foodRemStr,
                            onValueChange = { foodRemStr = it },
                            label = { Text(strings.foodRemainingLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    InLifeRecordType.FEEDING -> {
                        OutlinedTextField(
                            value = foodGivenStr,
                            onValueChange = { foodGivenStr = it },
                            label = { Text(strings.foodGivenLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth().testTag("edit_inlife_food_given_input"),
                        )
                        OutlinedTextField(
                            value = foodRemStr,
                            onValueChange = { foodRemStr = it },
                            label = { Text(strings.foodRemainingLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth().testTag("edit_inlife_food_rem_input"),
                        )
                    }
                    InLifeRecordType.DOSING -> {
                        OutlinedTextField(
                            value = doseTargetStr,
                            onValueChange = { doseTargetStr = it },
                            label = { Text("Target Dose (mg/kg)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth().testTag("edit_inlife_dose_target_input"),
                        )
                        OutlinedTextField(
                            value = doseVolStr,
                            onValueChange = { doseVolStr = it },
                            label = { Text("Dose Volume (mL)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth().testTag("edit_inlife_dose_vol_input"),
                        )
                        OutlinedTextField(
                            value = doseRouteStr,
                            onValueChange = { doseRouteStr = it },
                            label = { Text(strings.doseRouteLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = lotStr,
                            onValueChange = { lotStr = it },
                            label = { Text(strings.testArticleLotLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    InLifeRecordType.TEMPERATURE -> {
                        OutlinedTextField(
                            value = tempStr,
                            onValueChange = { tempStr = it },
                            label = { Text("Body Temp (°C)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    else -> Unit
                }
                OutlinedTextField(
                    value = notesStr,
                    onValueChange = { notesStr = it },
                    label = { Text(strings.cageSideNotesLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = reasonStr,
                    onValueChange = { reasonStr = it },
                    label = { Text(strings.editClinicalReasonLabel) },
                    singleLine = false,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("edit_inlife_reason_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updated = record.copy(
                        studyDay = dayStr.toLongOrNull() ?: record.studyDay,
                        bodyWeightG = weightStr.toDoubleOrNull() ?: record.bodyWeightG,
                        foodGivenG = foodGivenStr.toDoubleOrNull() ?: record.foodGivenG,
                        foodRemainingG = foodRemStr.toDoubleOrNull() ?: record.foodRemainingG,
                        doseTargetMgKg = doseTargetStr.toDoubleOrNull() ?: record.doseTargetMgKg,
                        doseVolumeMl = doseVolStr.toDoubleOrNull() ?: record.doseVolumeMl,
                        doseRoute = doseRouteStr.trim(),
                        testArticleLot = lotStr.trim(),
                        bodyTempC = tempStr.toDoubleOrNull() ?: record.bodyTempC,
                        notes = notesStr.trim(),
                    )
                    onProceedToESign(updated, reasonStr.trim())
                },
                enabled = canSubmit,
                modifier = Modifier.testTag("confirm_edit_inlife_button"),
            ) {
                Text(strings.saveClinicalChangesBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        },
    )
}
