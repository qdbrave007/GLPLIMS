package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.data.model.BiomarkerRangeStatus
import com.example.data.model.ClinPathBiomarker
import com.example.data.model.ClinPathPanel
import com.example.data.model.ClinPathRefRanges
import com.example.data.model.ClinPathSample
import com.example.data.model.ClinPathStatus
import com.example.data.model.ESignSubmissionMetadata
import com.example.data.model.ESignVerifyResult
import com.example.data.model.Study
import com.example.data.model.StudyStatus
import com.example.ui.components.AnimalBarcodeScannerDialog
import com.example.ui.components.AnimalHematologyTrendChartCard
import com.example.ui.components.ESignDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusPill
import com.example.ui.components.formatExactTimestamp
import com.example.ui.components.groupColorFor
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import java.util.Locale

private data class BiomarkerInputState(
    val raw: String,
    val parsedOrZero: Double,
    val isSyntaxError: Boolean,
    val rangeStatus: BiomarkerRangeStatus,
)

private data class PendingClinPathSubmission(
    val continueAdding: Boolean,
    val study: Study,
    val animal: AnimalSubject,
    val sampleCode: String,
    val matrix: String,
    val panel: ClinPathPanel,
    val studyDay: Long,
    val wbc: Double,
    val rbc: Double,
    val hgb: Double,
    val plt: Double,
    val alt: Double,
    val ast: Double,
    val bun: Double,
    val crea: Double,
    val notes: String,
    val status: ClinPathStatus,
)

private fun parseBiomarkerInput(raw: String, biomarker: ClinPathBiomarker): BiomarkerInputState {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) {
        return BiomarkerInputState(
            raw = raw,
            parsedOrZero = 0.0,
            isSyntaxError = false,
            rangeStatus = BiomarkerRangeStatus.NOT_ENTERED,
        )
    }
    val parsed = trimmed.toDoubleOrNull()
    if (parsed == null) {
        return BiomarkerInputState(
            raw = raw,
            parsedOrZero = 0.0,
            isSyntaxError = true,
            rangeStatus = BiomarkerRangeStatus.OUT_OF_BOUNDS,
        )
    }
    val status = biomarker.evaluate(parsed)
    return BiomarkerInputState(
        raw = raw,
        parsedOrZero = parsed,
        isSyntaxError = status == BiomarkerRangeStatus.OUT_OF_BOUNDS,
        rangeStatus = status,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ClinPathEntryScreen(
    studies: List<Study>,
    animals: List<AnimalSubject>,
    existingSamples: List<ClinPathSample>,
    initialStudyId: String? = null,
    initialAnimalId: String? = null,
    isMutating: Boolean,
    snackbarHostState: SnackbarHostState,
    operatorName: String = "",
    operatorId: String = "",
    expectedUsernameHint: String = "",
    needsPasswordSetup: Boolean = false,
    onAuthenticateESign: (suspend (String, String, String) -> ESignVerifyResult)? = null,
    onBack: () -> Unit,
    onSubmitSample: (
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
        status: ClinPathStatus,
        eSign: ESignSubmissionMetadata,
    ) -> Unit,
    onLoadDemoStudy: () -> Unit,
    onOpenAnimalEntry: (String?) -> Unit,
    onGoToStudies: () -> Unit,
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current

    val initialAnimal = remember(animals, initialAnimalId) {
        initialAnimalId?.let { id -> animals.firstOrNull { it.id == id } }
    }

    var selectedStudyId by remember(studies, initialStudyId, initialAnimal?.studyId) {
        val validInitial = initialAnimal?.studyId?.takeIf { sid -> studies.any { it.id == sid } }
            ?: initialStudyId?.takeIf { sid -> studies.any { it.id == sid } }
        mutableStateOf(validInitial ?: studies.firstOrNull()?.id)
    }
    val selectedStudy = remember(studies, selectedStudyId) {
        studies.firstOrNull { it.id == selectedStudyId } ?: studies.firstOrNull()
    }

    val studyAnimals = remember(animals, selectedStudy?.id) {
        if (selectedStudy == null) emptyList()
        else animals.filter { it.studyId == selectedStudy.id }
            .sortedWith(compareBy<AnimalSubject> { it.groupCode }.thenBy { it.animalCode })
    }

    var animalSearchQuery by remember { mutableStateOf("") }
    var selectedAnimalId by remember(initialAnimalId) {
        mutableStateOf(initialAnimalId)
    }
    LaunchedEffect(studyAnimals, initialAnimalId) {
        if (initialAnimalId != null && studyAnimals.any { it.id == initialAnimalId } && selectedAnimalId == null) {
            selectedAnimalId = initialAnimalId
        } else if (studyAnimals.none { it.id == selectedAnimalId }) {
            selectedAnimalId = studyAnimals.firstOrNull()?.id
        }
    }
    val selectedAnimal = remember(studyAnimals, selectedAnimalId) {
        studyAnimals.firstOrNull { it.id == selectedAnimalId } ?: studyAnimals.firstOrNull()
    }
    var showScannerDialog by remember { mutableStateOf(false) }
    var scanMatchBanner by remember { mutableStateOf<String?>(null) }

    val filteredAnimals = remember(studyAnimals, animalSearchQuery) {
        val q = animalSearchQuery.trim()
        if (q.isEmpty()) studyAnimals
        else studyAnimals.filter {
            it.animalCode.contains(q, ignoreCase = true) ||
                it.id.contains(q, ignoreCase = true) ||
                it.cageId.contains(q, ignoreCase = true) ||
                it.groupCode.contains(q, ignoreCase = true) ||
                it.rfidTag.contains(q, ignoreCase = true) ||
                it.species.contains(q, ignoreCase = true)
        }
    }

    var dayStr by remember { mutableStateOf("28") }
    val parsedStudyDay = dayStr.trim().toLongOrNull()
    val isDayValid = parsedStudyDay != null && parsedStudyDay in -30L..1095L

    var sampleCode by remember { mutableStateOf("") }
    var matrix by remember { mutableStateOf("Whole Blood / Serum") }
    var primaryPanel by remember { mutableStateOf(ClinPathPanel.HEMATOLOGY) }
    var enterBothPanels by remember { mutableStateOf(true) }
    var sampleStatus by remember { mutableStateOf(ClinPathStatus.IN_ANALYSIS) }

    var wbcStr by remember { mutableStateOf("") }
    var rbcStr by remember { mutableStateOf("") }
    var hgbStr by remember { mutableStateOf("") }
    var pltStr by remember { mutableStateOf("") }

    var altStr by remember { mutableStateOf("") }
    var astStr by remember { mutableStateOf("") }
    var bunStr by remember { mutableStateOf("") }
    var creaStr by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    LaunchedEffect(selectedAnimal?.id, existingSamples.size) {
        if (selectedAnimal != null && sampleCode.isBlank()) {
            sampleCode = ClinPathRefRanges.suggestNextSampleCode(
                existingSamples = existingSamples,
                animalCode = selectedAnimal.animalCode,
                studyDay = parsedStudyDay ?: 28L,
            )
        }
    }

    val showHemCard = enterBothPanels || primaryPanel == ClinPathPanel.HEMATOLOGY
    val showChemCard = enterBothPanels || primaryPanel == ClinPathPanel.BIOCHEMISTRY

    val wbcState = remember(wbcStr) { parseBiomarkerInput(wbcStr, ClinPathBiomarker.WBC) }
    val rbcState = remember(rbcStr) { parseBiomarkerInput(rbcStr, ClinPathBiomarker.RBC) }
    val hgbState = remember(hgbStr) { parseBiomarkerInput(hgbStr, ClinPathBiomarker.HGB) }
    val pltState = remember(pltStr) { parseBiomarkerInput(pltStr, ClinPathBiomarker.PLT) }

    val altState = remember(altStr) { parseBiomarkerInput(altStr, ClinPathBiomarker.ALT) }
    val astState = remember(astStr) { parseBiomarkerInput(astStr, ClinPathBiomarker.AST) }
    val bunState = remember(bunStr) { parseBiomarkerInput(bunStr, ClinPathBiomarker.BUN) }
    val creaState = remember(creaStr) { parseBiomarkerInput(creaStr, ClinPathBiomarker.CREA) }

    val activeWbc = if (showHemCard) wbcState.parsedOrZero else 0.0
    val activeRbc = if (showHemCard) rbcState.parsedOrZero else 0.0
    val activeHgb = if (showHemCard) hgbState.parsedOrZero else 0.0
    val activePlt = if (showHemCard) pltState.parsedOrZero else 0.0

    val activeAlt = if (showChemCard) altState.parsedOrZero else 0.0
    val activeAst = if (showChemCard) astState.parsedOrZero else 0.0
    val activeBun = if (showChemCard) bunState.parsedOrZero else 0.0
    val activeCrea = if (showChemCard) creaState.parsedOrZero else 0.0

    val hasAnySyntaxOrBoundsError =
        (showHemCard && (wbcState.isSyntaxError || rbcState.isSyntaxError || hgbState.isSyntaxError || pltState.isSyntaxError)) ||
            (showChemCard && (altState.isSyntaxError || astState.isSyntaxError || bunState.isSyntaxError || creaState.isSyntaxError))

    val hasAtLeastOneMetric =
        activeWbc > 0.0 || activeRbc > 0.0 || activeHgb > 0.0 || activePlt > 0.0 ||
            activeAlt > 0.0 || activeAst > 0.0 || activeBun > 0.0 || activeCrea > 0.0

    val isDuplicateSampleCode = remember(sampleCode, existingSamples) {
        val clean = sampleCode.trim()
        clean.isNotEmpty() && existingSamples.any { it.sampleCode.equals(clean, ignoreCase = true) }
    }

    val previewFlags = remember(activeWbc, activeRbc, activeHgb, activePlt, activeAlt, activeAst, activeBun, activeCrea) {
        ClinPathRefRanges.computeAbnormalFlags(
            wbc = activeWbc,
            rbc = activeRbc,
            hgb = activeHgb,
            plt = activePlt,
            alt = activeAlt,
            ast = activeAst,
            bun = activeBun,
            crea = activeCrea,
        )
    }

    val isLocked = selectedStudy?.parsedStatus == StudyStatus.LOCKED
    val canSubmit = selectedStudy != null &&
        selectedAnimal != null &&
        selectedAnimal.id.isNotBlank() &&
        !isLocked &&
        !isMutating &&
        sampleCode.trim().length in 2..40 &&
        !isDuplicateSampleCode &&
        matrix.trim().length in 1..40 &&
        isDayValid &&
        !hasAnySyntaxOrBoundsError &&
        hasAtLeastOneMetric

    var pendingSubmission by remember { mutableStateOf<PendingClinPathSubmission?>(null) }

    val submitCurrentForm: (continueAdding: Boolean) -> Unit = { continueAdding ->
        val st = selectedStudy
        val an = selectedAnimal
        val day = parsedStudyDay
        if (st != null && an != null && day != null && canSubmit) {
            pendingSubmission = PendingClinPathSubmission(
                continueAdding = continueAdding,
                study = st,
                animal = an,
                sampleCode = sampleCode.trim(),
                matrix = matrix.trim(),
                panel = primaryPanel,
                studyDay = day,
                wbc = activeWbc,
                rbc = activeRbc,
                hgb = activeHgb,
                plt = activePlt,
                alt = activeAlt,
                ast = activeAst,
                bun = activeBun,
                crea = activeCrea,
                notes = notes.trim(),
                status = sampleStatus,
            )
        }
    }

    val animalHistorySamples = remember(existingSamples, selectedAnimal?.id) {
        if (selectedAnimal == null) emptyList()
        else existingSamples.filter { it.animalId == selectedAnimal.id }
            .sortedByDescending { it.studyDay }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.clinPathEntryScreenTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.clinPathEntryScreenSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("clinpath_entry_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backToPreviousCd,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (studies.isEmpty() || selectedStudy == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                EmptyStateView(
                    title = strings.clinPathNoStudiesTitle,
                    subtitle = strings.clinPathNoStudiesSub,
                    actionLabel = strings.goToStudiesBtn,
                    onAction = onGoToStudies,
                )
                Button(
                    onClick = onLoadDemoStudy,
                    enabled = !isMutating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clinpath_entry_load_demo_button"),
                ) {
                    Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.entryLoadDemoBtn)
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("clinpath_entry_lazy_column"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 56.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Section 1: Study & Specific Animal ID Linking Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clinpath_animal_link_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Pets,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = strings.clinPathAnimalLinkSectionTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            FilledTonalButton(
                                onClick = { showScannerDialog = true },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("clinpath_scan_qr_button"),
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
                        if (scanMatchBanner != null) {
                            Surface(
                                color = LabSemanticColors.VerifiedGreenBg,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("clinpath_scan_autofill_banner"),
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
                                            text = scanMatchBanner ?: "",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = LabSemanticColors.VerifiedGreen,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(
                                        onClick = { scanMatchBanner = null },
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

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            studies.forEach { study ->
                                FilterChip(
                                    selected = study.id == selectedStudy.id,
                                    onClick = {
                                        selectedStudyId = study.id
                                        val firstInStudy = animals.firstOrNull { it.studyId == study.id }
                                        selectedAnimalId = firstInStudy?.id
                                        if (firstInStudy != null) {
                                            sampleCode = ClinPathRefRanges.suggestNextSampleCode(
                                                existingSamples = existingSamples,
                                                animalCode = firstInStudy.animalCode,
                                                studyDay = parsedStudyDay ?: 28L,
                                            )
                                        }
                                    },
                                    label = { Text(study.studyCode, style = LabMonoTextStyle) },
                                    modifier = Modifier.testTag("clinpath_study_chip_${study.studyCode}"),
                                )
                            }
                        }

                        if (studyAnimals.isEmpty()) {
                            EmptyStateView(
                                title = String.format(Locale.US, strings.clinPathNoAnimalsInStudyTitleFmt, selectedStudy.studyCode),
                                subtitle = strings.clinPathNoAnimalsInStudySub,
                                actionLabel = strings.enrollNowBtn,
                                onAction = { onOpenAnimalEntry(selectedStudy.id) },
                            )
                        } else {
                            OutlinedTextField(
                                value = animalSearchQuery,
                                onValueChange = { animalSearchQuery = it },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                trailingIcon = if (animalSearchQuery.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { animalSearchQuery = "" }) {
                                            Icon(Icons.Filled.Close, contentDescription = strings.clearSelectionLabel)
                                        }
                                    }
                                } else null,
                                placeholder = { Text(strings.clinPathAnimalSearchHint) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("clinpath_animal_search_input"),
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                filteredAnimals.forEach { animal ->
                                    val isSel = animal.id == selectedAnimal?.id
                                    FilterChip(
                                        selected = isSel,
                                        onClick = {
                                            selectedAnimalId = animal.id
                                            sampleCode = ClinPathRefRanges.suggestNextSampleCode(
                                                existingSamples = existingSamples,
                                                animalCode = animal.animalCode,
                                                studyDay = parsedStudyDay ?: 28L,
                                            )
                                        },
                                        leadingIcon = if (isSel) {
                                            { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                        } else null,
                                        label = {
                                            Text(
                                                text = "${animal.animalCode} (${animal.groupCode} · ${animal.cageId})",
                                                style = LabMonoTextStyle,
                                            )
                                        },
                                        modifier = Modifier.testTag("clinpath_animal_chip_${animal.animalCode}"),
                                    )
                                }
                            }

                            selectedAnimal?.let { animal ->
                                val groupColor = groupColorFor(animal.groupCode)
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("clinpath_linked_animal_banner"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(groupColor.copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = animal.groupCode,
                                                style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                                color = groupColor,
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = String.format(
                                                    Locale.US,
                                                    strings.clinPathLinkedBannerFmt,
                                                    animal.animalCode,
                                                    animal.species.ifBlank { selectedStudy.species },
                                                    strings.animalSex(animal.parsedSex),
                                                    animal.groupLabel,
                                                    animal.cageId,
                                                ),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = String.format(
                                                    Locale.US,
                                                    strings.clinPathLinkedFirestoreFmt,
                                                    selectedStudy.id,
                                                    animal.id,
                                                ),
                                                style = LabMonoTextStyle,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isLocked) {
                item {
                    Surface(
                        color = LabSemanticColors.LockedSlateBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = LabSemanticColors.LockedSlate, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.studyLockedBanner,
                                style = MaterialTheme.typography.bodySmall,
                                color = LabSemanticColors.LockedSlate,
                            )
                        }
                    }
                }
            }

            if (studyAnimals.isNotEmpty() && selectedAnimal != null) {
                // Section 2: Sample Metadata & Analytical Panels Card
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Biotech,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = strings.clinPathSampleMetaSectionTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = sampleCode,
                                    onValueChange = { sampleCode = it.take(40) },
                                    label = { Text(strings.sampleCodeLabel) },
                                    singleLine = true,
                                    isError = isDuplicateSampleCode || (sampleCode.isNotEmpty() && sampleCode.trim().length < 2),
                                    supportingText = if (isDuplicateSampleCode) {
                                        { Text(strings.clinPathDuplicateCodeHint) }
                                    } else null,
                                    trailingIcon = {
                                        TextButton(
                                            onClick = {
                                                sampleCode = ClinPathRefRanges.suggestNextSampleCode(
                                                    existingSamples = existingSamples,
                                                    animalCode = selectedAnimal.animalCode,
                                                    studyDay = parsedStudyDay ?: 28L,
                                                )
                                            },
                                            modifier = Modifier.testTag("clinpath_form_suggest_code_button"),
                                        ) {
                                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.entrySuggestCodeBtn, style = MaterialTheme.typography.labelSmall)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .testTag("clinpath_form_sample_code_input"),
                                )
                                OutlinedTextField(
                                    value = dayStr,
                                    onValueChange = { dayStr = it.take(5) },
                                    label = { Text(strings.studyDayLabel) },
                                    singleLine = true,
                                    isError = !isDayValid,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .testTag("clinpath_form_day_input"),
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                listOf(1L, 7L, 14L, 28L).forEach { dayPreset ->
                                    FilterChip(
                                        selected = parsedStudyDay == dayPreset,
                                        onClick = {
                                            dayStr = dayPreset.toString()
                                            sampleCode = ClinPathRefRanges.suggestNextSampleCode(
                                                existingSamples = existingSamples,
                                                animalCode = selectedAnimal.animalCode,
                                                studyDay = dayPreset,
                                            )
                                        },
                                        label = { Text("Day $dayPreset", style = LabMonoTextStyle) },
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = matrix,
                                onValueChange = { matrix = it.take(40) },
                                label = { Text(strings.clinPathMatrixLabel) },
                                singleLine = true,
                                isError = matrix.isBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("clinpath_form_matrix_input"),
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                strings.clinPathMatrixPresets.forEach { preset ->
                                    FilterChip(
                                        selected = matrix.equals(preset, ignoreCase = true),
                                        onClick = { matrix = preset },
                                        label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                                    )
                                }
                            }

                            Text(
                                text = strings.clinPathPanelLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                listOf(ClinPathPanel.HEMATOLOGY, ClinPathPanel.BIOCHEMISTRY).forEach { panel ->
                                    FilterChip(
                                        selected = primaryPanel == panel,
                                        onClick = {
                                            primaryPanel = panel
                                            if (!enterBothPanels) {
                                                matrix = if (panel == ClinPathPanel.HEMATOLOGY) {
                                                    "Whole Blood EDTA"
                                                } else {
                                                    "Serum"
                                                }
                                            }
                                        },
                                        label = { Text(strings.clinPathPanel(panel)) },
                                        modifier = Modifier.testTag("clinpath_form_panel_${panel.code}"),
                                    )
                                }
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp),
                                onClick = {
                                    enterBothPanels = !enterBothPanels
                                    if (enterBothPanels) {
                                        matrix = "Whole Blood / Serum"
                                    } else {
                                        matrix = if (primaryPanel == ClinPathPanel.HEMATOLOGY) "Whole Blood EDTA" else "Serum"
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Checkbox(
                                        checked = enterBothPanels,
                                        onCheckedChange = { checked ->
                                            enterBothPanels = checked
                                            matrix = if (checked) {
                                                "Whole Blood / Serum"
                                            } else if (primaryPanel == ClinPathPanel.HEMATOLOGY) {
                                                "Whole Blood EDTA"
                                            } else {
                                                "Serum"
                                            }
                                        },
                                        modifier = Modifier.testTag("clinpath_form_both_panels_checkbox"),
                                    )
                                    Text(
                                        text = strings.enterBothPanelsToggle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }

                            Text(
                                text = strings.clinPathSampleStatusLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(ClinPathStatus.COLLECTED, ClinPathStatus.IN_ANALYSIS).forEach { st ->
                                    FilterChip(
                                        selected = sampleStatus == st,
                                        onClick = { sampleStatus = st },
                                        label = { Text(strings.clinPathStatus(st)) },
                                        modifier = Modifier.testTag("clinpath_form_status_${st.code}"),
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 3: Hematology Panel Card (WBC, RBC, HGB, PLT)
                if (showHemCard) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("clinpath_hematology_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Science,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = strings.clinPathHemSectionTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(
                                            onClick = {
                                                wbcStr = "8.6"
                                                rbcStr = "7.8"
                                                hgbStr = "149.0"
                                                pltStr = "890.0"
                                            },
                                            modifier = Modifier.testTag("clinpath_fill_normal_hem"),
                                        ) {
                                            Text(strings.clinPathFillNormalBtn, style = MaterialTheme.typography.labelSmall)
                                        }
                                        if (wbcStr.isNotEmpty() || rbcStr.isNotEmpty() || hgbStr.isNotEmpty() || pltStr.isNotEmpty()) {
                                            TextButton(
                                                onClick = {
                                                    wbcStr = ""
                                                    rbcStr = ""
                                                    hgbStr = ""
                                                    pltStr = ""
                                                },
                                            ) {
                                                Text(strings.clinPathClearValuesBtn, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }

                                BiomarkerResponsiveGrid(
                                    items = listOf(
                                        Triple(ClinPathBiomarker.WBC, wbcStr to { v: String -> wbcStr = v }, wbcState to "clinpath_form_wbc_input"),
                                        Triple(ClinPathBiomarker.RBC, rbcStr to { v: String -> rbcStr = v }, rbcState to "clinpath_form_rbc_input"),
                                        Triple(ClinPathBiomarker.HGB, hgbStr to { v: String -> hgbStr = v }, hgbState to "clinpath_form_hgb_input"),
                                        Triple(ClinPathBiomarker.PLT, pltStr to { v: String -> pltStr = v }, pltState to "clinpath_form_plt_input"),
                                    ),
                                )
                            }
                        }
                    }
                }

                // Section 4: Blood Biochemistry Panel Card (ALT, AST, BUN, CREA)
                if (showChemCard) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("clinpath_biochemistry_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Biotech,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = strings.clinPathChemSectionTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(
                                            onClick = {
                                                altStr = "42.0"
                                                astStr = "98.0"
                                                bunStr = "6.4"
                                                creaStr = "45.0"
                                            },
                                            modifier = Modifier.testTag("clinpath_fill_normal_chem"),
                                        ) {
                                            Text(strings.clinPathFillNormalBtn, style = MaterialTheme.typography.labelSmall)
                                        }
                                        if (altStr.isNotEmpty() || astStr.isNotEmpty() || bunStr.isNotEmpty() || creaStr.isNotEmpty()) {
                                            TextButton(
                                                onClick = {
                                                    altStr = ""
                                                    astStr = ""
                                                    bunStr = ""
                                                    creaStr = ""
                                                },
                                            ) {
                                                Text(strings.clinPathClearValuesBtn, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }

                                BiomarkerResponsiveGrid(
                                    items = listOf(
                                        Triple(ClinPathBiomarker.ALT, altStr to { v: String -> altStr = v }, altState to "clinpath_form_alt_input"),
                                        Triple(ClinPathBiomarker.AST, astStr to { v: String -> astStr = v }, astState to "clinpath_form_ast_input"),
                                        Triple(ClinPathBiomarker.BUN, bunStr to { v: String -> bunStr = v }, bunState to "clinpath_form_bun_input"),
                                        Triple(ClinPathBiomarker.CREA, creaStr to { v: String -> creaStr = v }, creaState to "clinpath_form_crea_input"),
                                    ),
                                )
                            }
                        }
                    }
                }

                // Section 5: Auto Abnormal Flags Preview, Lab Notes & Save Actions
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                color = when {
                                    hasAnySyntaxOrBoundsError -> LabSemanticColors.AlertRedBg
                                    previewFlags.isNotBlank() -> LabSemanticColors.AlertRedBg
                                    hasAtLeastOneMetric -> LabSemanticColors.VerifiedGreenBg
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("clinpath_form_flags_banner"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (previewFlags.isNotBlank() || hasAnySyntaxOrBoundsError) {
                                            Icons.Filled.WarningAmber
                                        } else {
                                            Icons.Filled.VerifiedUser
                                        },
                                        contentDescription = null,
                                        tint = when {
                                            hasAnySyntaxOrBoundsError || previewFlags.isNotBlank() -> LabSemanticColors.AlertRed
                                            hasAtLeastOneMetric -> LabSemanticColors.VerifiedGreen
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = when {
                                            hasAnySyntaxOrBoundsError -> strings.clinPathStatusOutOfBounds
                                            previewFlags.isNotBlank() -> String.format(Locale.US, strings.liveFlagsPreviewFmt, previewFlags)
                                            hasAtLeastOneMetric -> strings.liveFlagsNormalHint
                                            else -> strings.clinPathNeedAtLeastOneMetric
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = when {
                                            hasAnySyntaxOrBoundsError || previewFlags.isNotBlank() -> LabSemanticColors.AlertRed
                                            hasAtLeastOneMetric -> LabSemanticColors.VerifiedGreen
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it.take(300) },
                                label = { Text(strings.labNotesLabel) },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("clinpath_form_notes_input"),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { submitCurrentForm(true) },
                                    enabled = canSubmit,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("clinpath_save_continue_button"),
                                ) {
                                    Text(
                                        text = strings.entrySaveContinueBtn,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Button(
                                    onClick = { submitCurrentForm(false) },
                                    enabled = canSubmit,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("clinpath_save_done_button"),
                                ) {
                                    if (isMutating) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp,
                                        )
                                        Spacer(Modifier.width(6.dp))
                                    } else {
                                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = strings.entrySaveDoneBtn,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 6: Selected Animal Hematology Trend Chart & Existing Linked Samples
                item {
                    AnimalHematologyTrendChartCard(
                        selectedAnimal = selectedAnimal,
                        samples = existingSamples,
                        showAnimalSelector = false,
                    )
                }

                item {
                    Text(
                        text = String.format(Locale.US, strings.clinPathAnimalHistoryTitleFmt, animalHistorySamples.size),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.testTag("clinpath_animal_history_section"),
                    )
                }

                if (animalHistorySamples.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = strings.clinPathAnimalHistoryEmpty,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                } else {
                    items(animalHistorySamples, key = { it.id }) { sample ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("clinpath_history_card_${sample.sampleCode}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${sample.sampleCode} · Day ${sample.studyDay}",
                                        style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    StatusPill(
                                        label = strings.clinPathStatus(sample.parsedStatus),
                                        containerColor = if (sample.parsedStatus == ClinPathStatus.VERIFIED) LabSemanticColors.VerifiedGreenBg else LabSemanticColors.InLifeCyanBg,
                                        contentColor = if (sample.parsedStatus == ClinPathStatus.VERIFIED) LabSemanticColors.VerifiedGreen else LabSemanticColors.InLifeCyan,
                                    )
                                }
                                Text(
                                    text = sample.metricsSnapshot(),
                                    style = LabMonoTextStyle,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (sample.abnormalFlags.isNotBlank()) {
                                    Text(
                                        text = "${strings.abnormalFlagPrefix}${sample.abnormalFlags}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LabSemanticColors.AlertRed,
                                    )
                                }
                                if (sample.signedAt != null || sample.signedByUsername.isNotBlank()) {
                                    val signedTime = formatExactTimestamp(sample.signedAt ?: sample.createdAt)
                                    Text(
                                        text = "${strings.eSignSignedByLabel}${sample.signedByUsername.ifBlank { operatorName }} · ${strings.eSignSignedAtLabel}$signedTime",
                                        style = LabMonoTextStyle,
                                        color = LabSemanticColors.VerifiedGreen,
                                        modifier = Modifier.testTag("clinpath_history_signed_at_${sample.sampleCode}"),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingSubmission?.let { pending ->
        ESignDialog(
            targetTitle = "${pending.sampleCode} (${pending.animal.animalCode})",
            allowLockOption = false,
            signerName = operatorName,
            signerId = operatorId,
            operationSummary = String.format(
                Locale.US,
                strings.eSignSubmitClinPathSummaryFmt,
                pending.sampleCode,
                pending.animal.animalCode,
                pending.studyDay,
                strings.clinPathPanel(pending.panel),
            ),
            expectedUsernameHint = expectedUsernameHint,
            needsPasswordSetup = needsPasswordSetup,
            onAuthenticate = onAuthenticateESign,
            onDismiss = { pendingSubmission = null },
            onConfirm = { verifiedUsername, meaning, reason, _ ->
                onSubmitSample(
                    pending.study,
                    pending.animal,
                    pending.sampleCode,
                    pending.matrix,
                    pending.panel,
                    pending.studyDay,
                    pending.wbc,
                    pending.rbc,
                    pending.hgb,
                    pending.plt,
                    pending.alt,
                    pending.ast,
                    pending.bun,
                    pending.crea,
                    pending.notes,
                    pending.status,
                    ESignSubmissionMetadata(
                        signedByUsername = verifiedUsername,
                        signatureMeaning = meaning,
                        reason = reason,
                    ),
                )
                pendingSubmission = null
                if (pending.continueAdding) {
                    val currentIdx = studyAnimals.indexOfFirst { it.id == pending.animal.id }
                    val nextAnimal = if (currentIdx >= 0 && studyAnimals.size > 1) {
                        studyAnimals[(currentIdx + 1) % studyAnimals.size]
                    } else {
                        pending.animal
                    }
                    selectedAnimalId = nextAnimal.id
                    sampleCode = ClinPathRefRanges.suggestNextSampleCode(
                        existingSamples = existingSamples + ClinPathSample(sampleCode = pending.sampleCode),
                        animalCode = nextAnimal.animalCode,
                        studyDay = pending.studyDay,
                    )
                    wbcStr = ""
                    rbcStr = ""
                    hgbStr = ""
                    pltStr = ""
                    altStr = ""
                    astStr = ""
                    bunStr = ""
                    creaStr = ""
                    notes = ""
                } else {
                    onBack()
                }
            },
        )
    }

    if (showScannerDialog) {
        AnimalBarcodeScannerDialog(
            studies = studies,
            animals = animals,
            preferredStudyId = selectedStudy?.id,
            onDismiss = { showScannerDialog = false },
            onAnimalIdentified = { matchedAnimal, matchedStudy, matchedBy, _ ->
                if (matchedStudy != null) {
                    selectedStudyId = matchedStudy.id
                } else if (matchedAnimal.studyId.isNotBlank()) {
                    selectedStudyId = matchedAnimal.studyId
                }
                selectedAnimalId = matchedAnimal.id
                animalSearchQuery = matchedAnimal.animalCode
                sampleCode = ClinPathRefRanges.suggestNextSampleCode(
                    existingSamples = existingSamples,
                    animalCode = matchedAnimal.animalCode,
                    studyDay = parsedStudyDay ?: 28L,
                )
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

@Composable
private fun BiomarkerResponsiveGrid(
    items: List<Triple<ClinPathBiomarker, Pair<String, (String) -> Unit>, Pair<BiomarkerInputState, String>>>,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val useTwoColumns = maxWidth >= 340.dp
        if (useTwoColumns) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { (biomarker, rawPair, stateTagPair) ->
                            ClinPathBiomarkerField(
                                biomarker = biomarker,
                                rawValue = rawPair.first,
                                onValueChange = rawPair.second,
                                inputState = stateTagPair.first,
                                fieldTestTag = stateTagPair.second,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.forEach { (biomarker, rawPair, stateTagPair) ->
                    ClinPathBiomarkerField(
                        biomarker = biomarker,
                        rawValue = rawPair.first,
                        onValueChange = rawPair.second,
                        inputState = stateTagPair.first,
                        fieldTestTag = stateTagPair.second,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun ClinPathBiomarkerField(
    biomarker: ClinPathBiomarker,
    rawValue: String,
    onValueChange: (String) -> Unit,
    inputState: BiomarkerInputState,
    fieldTestTag: String,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val (statusLabel, statusBg, statusFg) = when (inputState.rangeStatus) {
        BiomarkerRangeStatus.NOT_ENTERED -> Triple(
            strings.clinPathStatusBlank,
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
        BiomarkerRangeStatus.NORMAL -> Triple(
            strings.clinPathStatusNormal,
            LabSemanticColors.VerifiedGreenBg,
            LabSemanticColors.VerifiedGreen,
        )
        BiomarkerRangeStatus.HIGH -> Triple(
            strings.clinPathStatusHigh,
            LabSemanticColors.AlertRedBg,
            LabSemanticColors.AlertRed,
        )
        BiomarkerRangeStatus.LOW -> Triple(
            strings.clinPathStatusLow,
            LabSemanticColors.WarningAmberBg,
            LabSemanticColors.WarningAmber,
        )
        BiomarkerRangeStatus.OUT_OF_BOUNDS -> Triple(
            strings.clinPathStatusOutOfBounds,
            LabSemanticColors.AlertRedBg,
            LabSemanticColors.AlertRed,
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (strings.isEnglish) biomarker.code else biomarker.label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(4.dp))
                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            OutlinedTextField(
                value = rawValue,
                onValueChange = { onValueChange(it.take(12)) },
                label = { Text("${biomarker.code} (${biomarker.unit})") },
                singleLine = true,
                isError = inputState.isSyntaxError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                supportingText = {
                    val text = if (inputState.rangeStatus == BiomarkerRangeStatus.OUT_OF_BOUNDS) {
                        String.format(
                            Locale.US,
                            strings.clinPathValidBoundsFmt,
                            biomarker.validMin.toInt().toString(),
                            biomarker.validMax.toInt().toString(),
                            biomarker.unit,
                        )
                    } else {
                        String.format(
                            Locale.US,
                            strings.refRangeHintFmt,
                            biomarker.normalMin.toString(),
                            biomarker.normalMax.toString(),
                            biomarker.unit,
                        )
                    }
                    Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(fieldTestTag),
            )
        }
    }
}
