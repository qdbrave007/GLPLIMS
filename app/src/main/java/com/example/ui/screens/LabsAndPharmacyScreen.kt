package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.export.ClinPathExportFormat
import com.example.data.export.ClinPathReportExporter
import com.example.data.export.ClinPathReportFilter
import com.example.data.model.AnimalDobHelper
import com.example.data.model.AnimalSubject
import com.example.data.model.ClinPathBiomarker
import com.example.data.model.ClinPathPanel
import com.example.data.model.ClinPathRefRanges
import com.example.data.model.ClinPathSample
import com.example.data.model.ClinPathStatus
import com.example.data.model.CoaStatus
import com.example.data.model.ESignSubmissionMetadata
import com.example.data.model.ESignVerifyResult
import com.example.data.model.InLifeRecord
import com.example.data.model.Study
import com.example.data.model.TestArticle
import com.example.ui.adaptive.LocalAdaptiveSpec
import com.example.ui.components.AnimalBarcodeScannerDialog
import com.example.ui.components.AnimalHematologyTrendChartCard
import com.example.ui.components.AnimalHematologyTrendHelper
import com.example.ui.components.CohortTrendsDashboardCard
import com.example.ui.components.ESignDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusPill
import com.example.ui.components.formatExactTimestamp
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class PendingSampleCreatePayload(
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
)

private data class PendingSampleEditPayload(
    val existing: ClinPathSample,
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
    val reason: String,
)

private data class PendingDispensePayload(
    val article: TestArticle,
    val dispenseQty: Double,
    val reason: String,
)

private enum class ExportDatePreset {
    ALL,
    TODAY,
    LAST_7_DAYS,
    LAST_30_DAYS,
    CUSTOM,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabsAndPharmacyScreen(
    studiesState: UiState<List<Study>>,
    animalsState: UiState<List<AnimalSubject>>,
    clinPathState: UiState<List<ClinPathSample>>,
    testArticlesState: UiState<List<TestArticle>>,
    inLifeRecords: List<InLifeRecord> = emptyList(),
    isMutating: Boolean,
    operatorName: String = "",
    operatorId: String = "",
    expectedUsernameHint: String = "",
    needsPasswordSetup: Boolean = false,
    onAuthenticateESign: (suspend (String, String, String) -> ESignVerifyResult)? = null,
    onCreateSample: (Study, AnimalSubject, String, String, ClinPathPanel, Long, Double, Double, Double, Double, Double, Double, Double, Double, String, ESignSubmissionMetadata?) -> Unit,
    onUpdateSample: (ClinPathSample, String, ClinPathPanel, Long, Double, Double, Double, Double, Double, Double, Double, Double, String, String, ESignSubmissionMetadata?) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
    onSignOffSample: (ClinPathSample, String, String, String) -> Unit,
    onCreateTestArticle: (String, String, String, Double, String, Double, String, String, CoaStatus, String) -> Unit,
    onDispenseTestArticle: (TestArticle, Double, String) -> Unit,
    onDispenseTestArticleSigned: ((TestArticle, Double, String, ESignSubmissionMetadata) -> Unit)? = null,
    onOpenSummaryAnalytics: () -> Unit = {},
    onOpenClinPathEntry: (() -> Unit)? = null,
    onReportExportFeedback: (String) -> Unit = {},
) {
    val strings = LocalStrings.current
    val spec = LocalAdaptiveSpec.current
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val studies = (studiesState as? UiState.Success)?.data.orEmpty()
    val animals = (animalsState as? UiState.Success)?.data.orEmpty()
    val samples = (clinPathState as? UiState.Success)?.data.orEmpty()
    val articles = (testArticlesState as? UiState.Success)?.data.orEmpty()
    val animalsById = remember(animals) { animals.associateBy { it.id } }
    var selectedTrendAnimalId by remember(animals, samples) {
        mutableStateOf(AnimalHematologyTrendHelper.pickDefaultAnimalId(animals, samples))
    }
    val selectedTrendAnimal = remember(animals, selectedTrendAnimalId, samples) {
        animals.firstOrNull { it.id == selectedTrendAnimalId }
            ?: animals.firstOrNull { it.id == AnimalHematologyTrendHelper.pickDefaultAnimalId(animals, samples) }
    }
    val sortedTrendAnimals = remember(animals, samples) {
        val counts = samples.groupingBy { it.animalId }.eachCount()
        animals.sortedWith(
            compareByDescending<AnimalSubject> { counts[it.id] ?: 0 }
                .thenBy { it.groupCode }
                .thenBy { it.animalCode }
        )
    }

    var showAddSampleDialog by remember { mutableStateOf(false) }
    var pendingSampleCreateForESign by remember { mutableStateOf<PendingSampleCreatePayload?>(null) }
    var editingSample by remember { mutableStateOf<ClinPathSample?>(null) }
    var pendingSampleEditForESign by remember { mutableStateOf<PendingSampleEditPayload?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showAddArticleDialog by remember { mutableStateOf(false) }
    var dispenseTarget by remember { mutableStateOf<TestArticle?>(null) }
    var pendingDispenseForESign by remember { mutableStateOf<PendingDispensePayload?>(null) }
    var eSignSampleTarget by remember { mutableStateOf<ClinPathSample?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("labs_lazy_column"),
        contentPadding = PaddingValues(spec.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = strings.labsHeader,
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = strings.labsSubheader,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 3),
                    icon = { Icon(Icons.Filled.Science, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("${strings.tabClinPath} (${samples.size})") },
                    modifier = Modifier.testTag("labs_tab_clinpath"),
                )
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 3),
                    icon = { Icon(Icons.Filled.BarChart, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(strings.labsTabTrends) },
                    modifier = Modifier.testTag("labs_tab_trends"),
                )
                SegmentedButton(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    shape = SegmentedButtonDefaults.itemShape(2, 3),
                    icon = { Icon(Icons.Filled.LocalPharmacy, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("${strings.tabPharmacy} (${articles.size})") },
                    modifier = Modifier.testTag("labs_tab_pharmacy"),
                )
            }
        }

        if (selectedTab == 0) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(strings.clinPathBoardTitle, style = MaterialTheme.typography.titleMedium)
                        FilledTonalButton(
                            onClick = {
                                if (onOpenClinPathEntry != null) {
                                    onOpenClinPathEntry()
                                } else {
                                    showAddSampleDialog = true
                                }
                            },
                            enabled = studies.isNotEmpty() && animals.isNotEmpty(),
                            modifier = Modifier.testTag("add_clinpath_button"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.addSampleBtn)
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedButton(
                            onClick = { showExportDialog = true },
                            enabled = samples.isNotEmpty(),
                            modifier = Modifier.testTag("export_clinpath_button"),
                        ) {
                            Icon(Icons.Filled.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.exportReportBtn)
                        }
                        OutlinedButton(
                            onClick = onOpenSummaryAnalytics,
                            enabled = studies.isNotEmpty(),
                            modifier = Modifier.testTag("open_summary_analytics_btn"),
                        ) {
                            Icon(Icons.Filled.BarChart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.openSummaryAnalyticsBtn)
                        }
                    }
                }
            }

            if (animals.isNotEmpty()) {
                item {
                    AnimalHematologyTrendChartCard(
                        selectedAnimal = selectedTrendAnimal,
                        availableAnimals = sortedTrendAnimals,
                        samples = samples,
                        onSelectAnimal = { selectedTrendAnimalId = it },
                        showAnimalSelector = true,
                    )
                }
            }

            if (samples.isEmpty()) {
                item {
                    EmptyStateView(
                        title = strings.emptySamplesTitle,
                        subtitle = if (animals.isEmpty()) strings.emptySamplesSubNoAnimals else strings.emptySamplesSub,
                    )
                }
            } else if (spec.isTwoPane) {
                val sampleRows = samples.chunked(2)
                items(sampleRows, key = { row -> "sample_row_" + row.joinToString("_") { it.id } }) { rowSamples ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowSamples.forEach { sample ->
                            ClinPathSampleCard(
                                sample = sample,
                                linkedAnimal = animalsById[sample.animalId],
                                operatorName = operatorName,
                                isMutating = isMutating,
                                onEdit = { editingSample = sample },
                                onESign = { eSignSampleTarget = sample },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("clinpath_card_${sample.sampleCode}"),
                            )
                        }
                        if (rowSamples.size < 2) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(samples, key = { it.id }) { sample ->
                    ClinPathSampleCard(
                        sample = sample,
                        linkedAnimal = animalsById[sample.animalId],
                        operatorName = operatorName,
                        isMutating = isMutating,
                        onEdit = { editingSample = sample },
                        onESign = { eSignSampleTarget = sample },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clinpath_card_${sample.sampleCode}"),
                    )
                }
            }
        } else if (selectedTab == 1) {
            if (studies.isEmpty()) {
                item {
                    EmptyStateView(
                        title = strings.summaryNoStudiesTitle,
                        subtitle = strings.summaryNoStudiesSub,
                    )
                }
            } else {
                item {
                    var selectedTrendsStudyId by remember(studies) { mutableStateOf(studies.first().id) }
                    val trendStudy = studies.firstOrNull { it.id == selectedTrendsStudyId } ?: studies.first()
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (studies.size > 1) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                studies.forEach { st ->
                                    FilterChip(
                                        selected = st.id == trendStudy.id,
                                        onClick = { selectedTrendsStudyId = st.id },
                                        label = { Text(st.studyCode, style = LabMonoTextStyle) },
                                    )
                                }
                            }
                        }
                        CohortTrendsDashboardCard(
                            study = trendStudy,
                            animals = animals,
                            inLifeRecords = inLifeRecords,
                        )
                        OutlinedButton(
                            onClick = onOpenSummaryAnalytics,
                            modifier = Modifier.fillMaxWidth().testTag("trends_open_full_analytics_btn"),
                        ) {
                            Icon(Icons.Filled.BarChart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.openSummaryAnalyticsBtn)
                        }
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(strings.pharmacyBoardTitle, style = MaterialTheme.typography.titleMedium)
                    FilledTonalButton(
                        onClick = { showAddArticleDialog = true },
                        modifier = Modifier.testTag("add_test_article_button"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.addArticleBtn)
                    }
                }
            }

            if (articles.isEmpty()) {
                item {
                    EmptyStateView(
                        title = strings.emptyArticlesTitle,
                        subtitle = strings.emptyArticlesSub,
                        actionLabel = strings.addArticleNowBtn,
                        onAction = { showAddArticleDialog = true },
                    )
                }
            } else if (spec.isTwoPane) {
                val articleRows = articles.chunked(2)
                items(articleRows, key = { row -> "article_row_" + row.joinToString("_") { it.id } }) { rowArticles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowArticles.forEach { article ->
                            TestArticleInventoryCard(
                                article = article,
                                isMutating = isMutating,
                                onDispenseClick = { dispenseTarget = article },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowArticles.size < 2) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(articles, key = { it.id }) { article ->
                    TestArticleInventoryCard(
                        article = article,
                        isMutating = isMutating,
                        onDispenseClick = { dispenseTarget = article },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    if (showAddSampleDialog && studies.isNotEmpty() && animals.isNotEmpty()) {
        ClinPathEntryEditDialog(
            studies = studies,
            animals = animals,
            existingSample = null,
            onDismiss = { showAddSampleDialog = false },
            onCreateConfirm = { st, an, code, matrix, panel, day, wbc, rbc, hgb, plt, alt, ast, bun, crea, notes ->
                showAddSampleDialog = false
                pendingSampleCreateForESign = PendingSampleCreatePayload(
                    study = st,
                    animal = an,
                    sampleCode = code,
                    matrix = matrix,
                    panel = panel,
                    studyDay = day,
                    wbc = wbc,
                    rbc = rbc,
                    hgb = hgb,
                    plt = plt,
                    alt = alt,
                    ast = ast,
                    bun = bun,
                    crea = crea,
                    notes = notes,
                )
            },
            onEditConfirm = { _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
        )
    }

    pendingSampleCreateForESign?.let { pending ->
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
            onDismiss = { pendingSampleCreateForESign = null },
            onConfirm = { verifiedUsername, meaning, reason, _ ->
                onCreateSample(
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
                    ESignSubmissionMetadata(
                        signedByUsername = verifiedUsername,
                        signatureMeaning = meaning,
                        reason = reason,
                    ),
                )
                pendingSampleCreateForESign = null
            },
        )
    }

    editingSample?.let { target ->
        ClinPathEntryEditDialog(
            studies = studies,
            animals = animals,
            existingSample = target,
            onDismiss = { editingSample = null },
            onCreateConfirm = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
            onEditConfirm = { existing, matrix, panel, day, wbc, rbc, hgb, plt, alt, ast, bun, crea, notes, reason ->
                editingSample = null
                pendingSampleEditForESign = PendingSampleEditPayload(
                    existing = existing,
                    matrix = matrix,
                    panel = panel,
                    studyDay = day,
                    wbc = wbc,
                    rbc = rbc,
                    hgb = hgb,
                    plt = plt,
                    alt = alt,
                    ast = ast,
                    bun = bun,
                    crea = crea,
                    notes = notes,
                    reason = reason,
                )
            },
        )
    }

    pendingSampleEditForESign?.let { pending ->
        ESignDialog(
            targetTitle = "${pending.existing.sampleCode} (${pending.existing.animalCode})",
            allowLockOption = false,
            signerName = operatorName,
            signerId = operatorId,
            operationSummary = "${pending.reason} | Day ${pending.studyDay}",
            expectedUsernameHint = expectedUsernameHint,
            needsPasswordSetup = needsPasswordSetup,
            onAuthenticate = onAuthenticateESign,
            onDismiss = { pendingSampleEditForESign = null },
            onConfirm = { verifiedUsername, meaning, signReason, _ ->
                onUpdateSample(
                    pending.existing,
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
                    "${pending.reason} ($signReason)".take(200),
                    ESignSubmissionMetadata(
                        signedByUsername = verifiedUsername,
                        signatureMeaning = meaning,
                        reason = signReason,
                    ),
                )
                pendingSampleEditForESign = null
            },
        )
    }

    if (showExportDialog) {
        ClinPathExportDialog(
            samples = samples,
            animals = animals,
            operatorName = operatorName.ifBlank { strings.defaultResearcher },
            onDismiss = { showExportDialog = false },
            onExportSuccess = { msg ->
                showExportDialog = false
                onReportExportFeedback(msg)
            },
            onShareFile = { file, format ->
                val intent = ClinPathReportExporter.buildShareIntent(
                    context = context,
                    file = file,
                    format = format,
                    title = strings.exportDialogTitle,
                )
                context.startActivity(Intent.createChooser(intent, strings.exportShareBtn))
            },
        )
    }

    if (showAddArticleDialog) {
        AddTestArticleDialog(
            onDismiss = { showAddArticleDialog = false },
            onConfirm = { code, name, lot, purity, storage, qty, unit, exp, coa, notes ->
                onCreateTestArticle(code, name, lot, purity, storage, qty, unit, exp, coa, notes)
                showAddArticleDialog = false
            },
        )
    }

    dispenseTarget?.let { article ->
        var qtyStr by remember { mutableStateOf("10.0") }
        var reason by remember(strings.isEnglish) { mutableStateOf(strings.defaultDispenseReason) }
        AlertDialog(
            onDismissRequest = { dispenseTarget = null },
            title = { Text(String.format(Locale.US, strings.dispenseTitleFmt, article.compoundCode)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = String.format(Locale.US, strings.dispenseStockFmt, article.lotNumber, article.balanceQty.toString(), article.unit),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = qtyStr,
                        onValueChange = { qtyStr = it },
                        label = { Text(String.format(Locale.US, strings.dispenseQtyFmt, article.unit)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text(strings.dispenseReasonLabel) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                val qty = qtyStr.toDoubleOrNull() ?: 0.0
                Button(
                    onClick = {
                        pendingDispenseForESign = PendingDispensePayload(
                            article = article,
                            dispenseQty = qty,
                            reason = reason,
                        )
                        dispenseTarget = null
                    },
                    enabled = qty > 0.0 && qty <= article.balanceQty && reason.isNotBlank(),
                    modifier = Modifier.testTag("confirm_dispense_button"),
                ) { Text(strings.confirmDispenseBtn) }
            },
            dismissButton = {
                TextButton(onClick = { dispenseTarget = null }) { Text(strings.cancel) }
            },
        )
    }

    pendingDispenseForESign?.let { pending ->
        ESignDialog(
            targetTitle = "${pending.article.compoundCode} / ${pending.article.lotNumber}",
            allowLockOption = false,
            signerName = operatorName,
            signerId = operatorId,
            operationSummary = String.format(
                Locale.US,
                strings.eSignSubmitDispenseSummaryFmt,
                pending.article.compoundCode,
                pending.article.lotNumber,
                pending.dispenseQty,
                pending.article.unit,
            ),
            expectedUsernameHint = expectedUsernameHint,
            needsPasswordSetup = needsPasswordSetup,
            initialReason = pending.reason,
            onAuthenticate = onAuthenticateESign,
            onDismiss = { pendingDispenseForESign = null },
            onConfirm = { verifiedUsername, meaning, signReason, _ ->
                val eSign = ESignSubmissionMetadata(
                    signedByUsername = verifiedUsername,
                    signatureMeaning = meaning,
                    reason = signReason,
                )
                if (onDispenseTestArticleSigned != null) {
                    onDispenseTestArticleSigned(pending.article, pending.dispenseQty, signReason, eSign)
                } else {
                    onDispenseTestArticle(pending.article, pending.dispenseQty, signReason)
                }
                pendingDispenseForESign = null
            },
        )
    }

    eSignSampleTarget?.let { sample ->
        ESignDialog(
            targetTitle = "${sample.sampleCode} (${sample.animalCode} · ${strings.clinPathPanel(sample.parsedPanel)})",
            allowLockOption = false,
            signerName = operatorName,
            signerId = operatorId,
            operationSummary = sample.metricsSnapshot(),
            expectedUsernameHint = expectedUsernameHint,
            needsPasswordSetup = needsPasswordSetup,
            onAuthenticate = onAuthenticateESign,
            onDismiss = { eSignSampleTarget = null },
            onConfirm = { verifiedUsername, meaning, reason, _ ->
                onSignOffSample(sample, meaning, reason, verifiedUsername)
                eSignSampleTarget = null
            },
        )
    }
}

@Composable
private fun ClinPathSampleCard(
    sample: ClinPathSample,
    linkedAnimal: AnimalSubject?,
    operatorName: String,
    isMutating: Boolean,
    onEdit: () -> Unit,
    onESign: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val hasHem = sample.wbc > 0.0 || sample.rbc > 0.0 || sample.hgb > 0.0 || sample.plt > 0.0
    val hasBio = sample.alt > 0.0 || sample.ast > 0.0 || sample.bun > 0.0 || sample.crea > 0.0

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${sample.sampleCode} · ${sample.animalCode}",
                    style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                        label = strings.clinPathStatus(sample.parsedStatus),
                        containerColor = if (sample.parsedStatus == ClinPathStatus.VERIFIED) LabSemanticColors.VerifiedGreenBg else LabSemanticColors.InLifeCyanBg,
                        contentColor = if (sample.parsedStatus == ClinPathStatus.VERIFIED) LabSemanticColors.VerifiedGreen else LabSemanticColors.InLifeCyan,
                    )
                    if (sample.qaSigned) {
                        StatusPill(
                            label = strings.signedBadge,
                            containerColor = LabSemanticColors.VerifiedGreenBg,
                            contentColor = LabSemanticColors.VerifiedGreen,
                            icon = Icons.Filled.VerifiedUser,
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${sample.studyCode} · ${strings.clinPathPanel(sample.parsedPanel)} · ${sample.matrix} · Day ${sample.studyDay}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (linkedAnimal != null) {
                Text(
                    text = String.format(
                        Locale.US,
                        strings.sampleAnimalSummaryFmt,
                        linkedAnimal.species,
                        linkedAnimal.strain,
                        strings.animalSex(linkedAnimal.parsedSex),
                        linkedAnimal.groupCode,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Spacer(Modifier.height(10.dp))

            if (hasHem || sample.parsedPanel == ClinPathPanel.HEMATOLOGY) {
                LabMetricStrip(
                    listOf(
                        "WBC" to "${sample.wbc} 10⁹/L",
                        "RBC" to "${sample.rbc} 10¹²/L",
                        "HGB" to "${sample.hgb} g/L",
                        "PLT" to "${sample.plt} 10⁹/L",
                    )
                )
            }
            if (hasBio || sample.parsedPanel == ClinPathPanel.BIOCHEMISTRY) {
                if (hasHem || sample.parsedPanel == ClinPathPanel.HEMATOLOGY) {
                    Spacer(Modifier.height(6.dp))
                }
                LabMetricStrip(
                    listOf(
                        "ALT" to "${sample.alt} U/L",
                        "AST" to "${sample.ast} U/L",
                        "BUN" to "${sample.bun} mmol/L",
                        "CREA" to "${sample.crea} μmol/L",
                    )
                )
            }

            if (sample.abnormalFlags.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = LabSemanticColors.AlertRedBg,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "${strings.abnormalFlagPrefix}${sample.abnormalFlags}",
                        style = MaterialTheme.typography.labelMedium,
                        color = LabSemanticColors.AlertRed,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            if (sample.notes.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = sample.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (sample.signedAt != null || sample.signedByUsername.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                val signedTime = formatExactTimestamp(sample.signedAt ?: sample.createdAt)
                Text(
                    text = "${strings.eSignSignedByLabel}${sample.signedByUsername.ifBlank { operatorName }} · ${strings.eSignSignedAtLabel}$signedTime",
                    style = LabMonoTextStyle,
                    color = LabSemanticColors.VerifiedGreen,
                    modifier = Modifier.testTag("clinpath_signed_at_${sample.sampleCode}"),
                )
            }

            if (!sample.qaSigned) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        enabled = !isMutating,
                        modifier = Modifier.testTag("edit_clinpath_${sample.sampleCode}"),
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.editSampleBtn)
                    }
                    FilledTonalButton(
                        onClick = onESign,
                        enabled = !isMutating,
                    ) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.verifyAndSignBtn)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TestArticleInventoryCard(
    article: TestArticle,
    isMutating: Boolean,
    onDispenseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${article.compoundCode} · ${article.lotNumber}",
                    style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                StatusPill(
                    label = strings.coaStatus(article.parsedCoaStatus),
                    containerColor = if (article.parsedCoaStatus == CoaStatus.APPROVED) LabSemanticColors.VerifiedGreenBg else LabSemanticColors.WarningAmberBg,
                    contentColor = if (article.parsedCoaStatus == CoaStatus.APPROVED) LabSemanticColors.VerifiedGreen else LabSemanticColors.WarningAmber,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(text = article.name, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StatusPill(
                    label = String.format(Locale.US, strings.purityFmt, article.purityPct.toString()),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StatusPill(
                    label = article.storageCondition,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                StatusPill(
                    label = String.format(Locale.US, strings.expiryFmt, article.expiryDate),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.balanceLabel}${article.balanceQty} ${article.unit}",
                        style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                        color = if (article.balanceQty < 50.0) LabSemanticColors.WarningAmber else MaterialTheme.colorScheme.onSurface,
                    )
                    if (article.notes.isNotBlank()) {
                        Text(
                            text = article.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onDispenseClick,
                    enabled = !isMutating && article.balanceQty > 0.0 && article.parsedCoaStatus == CoaStatus.APPROVED,
                    modifier = Modifier.testTag("dispense_article_btn_${article.id}"),
                ) {
                    Icon(Icons.Filled.Inventory2, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.dispenseBtn)
                }
            }
        }
    }
}

@Composable
private fun LabMetricStrip(items: List<Pair<String, String>>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEach { (k, v) ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = k,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = v,
                        style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClinPathEntryEditDialog(
    studies: List<Study>,
    animals: List<AnimalSubject>,
    existingSample: ClinPathSample?,
    onDismiss: () -> Unit,
    onCreateConfirm: (Study, AnimalSubject, String, String, ClinPathPanel, Long, Double, Double, Double, Double, Double, Double, Double, Double, String) -> Unit,
    onEditConfirm: (ClinPathSample, String, ClinPathPanel, Long, Double, Double, Double, Double, Double, Double, Double, Double, String, String) -> Unit,
) {
    val strings = LocalStrings.current
    val isEditMode = existingSample != null
    var selectedStudy by remember {
        mutableStateOf(
            studies.firstOrNull { it.id == existingSample?.studyId } ?: studies.first()
        )
    }
    val studyAnimals = remember(selectedStudy, animals) {
        animals.filter { it.studyId == selectedStudy.id }.ifEmpty { animals }
    }
    var selectedAnimal by remember {
        mutableStateOf(
            studyAnimals.firstOrNull { it.id == existingSample?.animalId } ?: studyAnimals.first()
        )
    }
    var showScannerDialog by remember { mutableStateOf(false) }
    var scanAutoFillBanner by remember { mutableStateOf<String?>(null) }
    var sampleCode by remember { mutableStateOf(existingSample?.sampleCode ?: "CP-2026-${(100..999).random()}") }
    var panel by remember { mutableStateOf(existingSample?.parsedPanel ?: ClinPathPanel.HEMATOLOGY) }
    var matrix by remember { mutableStateOf(existingSample?.matrix ?: "Whole Blood / Serum") }
    var dayStr by remember { mutableStateOf(existingSample?.studyDay?.toString() ?: "28") }
    var enterBothPanels by remember {
        mutableStateOf(
            if (existingSample != null) {
                (existingSample.wbc > 0 || existingSample.hgb > 0) &&
                    (existingSample.alt > 0 || existingSample.ast > 0)
            } else true
        )
    }

    var wbc by remember { mutableStateOf(existingSample?.let { if (it.wbc > 0) it.wbc.toString() else "" } ?: "8.6") }
    var rbc by remember { mutableStateOf(existingSample?.let { if (it.rbc > 0) it.rbc.toString() else "" } ?: "7.8") }
    var hgb by remember { mutableStateOf(existingSample?.let { if (it.hgb > 0) it.hgb.toString() else "" } ?: "149.0") }
    var plt by remember { mutableStateOf(existingSample?.let { if (it.plt > 0) it.plt.toString() else "" } ?: "890.0") }
    var alt by remember { mutableStateOf(existingSample?.let { if (it.alt > 0) it.alt.toString() else "" } ?: "42.0") }
    var ast by remember { mutableStateOf(existingSample?.let { if (it.ast > 0) it.ast.toString() else "" } ?: "98.0") }
    var bun by remember { mutableStateOf(existingSample?.let { if (it.bun > 0) it.bun.toString() else "" } ?: "6.4") }
    var crea by remember { mutableStateOf(existingSample?.let { if (it.crea > 0) it.crea.toString() else "" } ?: "45.0") }
    var notes by remember { mutableStateOf(existingSample?.notes ?: "") }
    var editReason by remember(strings.isEnglish) { mutableStateOf(strings.defaultEditSampleReason) }

    val parsedWbc = if (enterBothPanels || panel == ClinPathPanel.HEMATOLOGY) (wbc.toDoubleOrNull() ?: 0.0) else 0.0
    val parsedRbc = if (enterBothPanels || panel == ClinPathPanel.HEMATOLOGY) (rbc.toDoubleOrNull() ?: 0.0) else 0.0
    val parsedHgb = if (enterBothPanels || panel == ClinPathPanel.HEMATOLOGY) (hgb.toDoubleOrNull() ?: 0.0) else 0.0
    val parsedPlt = if (enterBothPanels || panel == ClinPathPanel.HEMATOLOGY) (plt.toDoubleOrNull() ?: 0.0) else 0.0
    val parsedAlt = if (enterBothPanels || panel == ClinPathPanel.BIOCHEMISTRY) (alt.toDoubleOrNull() ?: 0.0) else 0.0
    val parsedAst = if (enterBothPanels || panel == ClinPathPanel.BIOCHEMISTRY) (ast.toDoubleOrNull() ?: 0.0) else 0.0
    val parsedBun = if (enterBothPanels || panel == ClinPathPanel.BIOCHEMISTRY) (bun.toDoubleOrNull() ?: 0.0) else 0.0
    val parsedCrea = if (enterBothPanels || panel == ClinPathPanel.BIOCHEMISTRY) (crea.toDoubleOrNull() ?: 0.0) else 0.0

    val previewFlags = ClinPathRefRanges.computeAbnormalFlags(
        wbc = parsedWbc,
        rbc = parsedRbc,
        hgb = parsedHgb,
        plt = parsedPlt,
        alt = parsedAlt,
        ast = parsedAst,
        bun = parsedBun,
        crea = parsedCrea,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditMode) {
                    String.format(Locale.US, strings.editSampleTitleFmt, existingSample!!.sampleCode, existingSample.animalCode)
                } else {
                    strings.registerSampleTitle
                },
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!isEditMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.selectStudyAnimalLabel,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f),
                        )
                        FilledTonalButton(
                            onClick = { showScannerDialog = true },
                            modifier = Modifier.testTag("labs_dialog_scan_qr_button"),
                        ) {
                            Icon(Icons.Filled.QrCodeScanner, contentDescription = strings.scanSubjectBtn, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.scanSubjectBtn, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (scanAutoFillBanner != null) {
                        Surface(
                            color = LabSemanticColors.VerifiedGreenBg,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("labs_dialog_scan_autofill_banner"),
                        ) {
                            Text(
                                text = scanAutoFillBanner ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = LabSemanticColors.VerifiedGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        studies.forEach { st ->
                            FilterChip(
                                selected = selectedStudy.id == st.id,
                                onClick = {
                                    selectedStudy = st
                                    val firstAn = animals.firstOrNull { it.studyId == st.id }
                                    if (firstAn != null) selectedAnimal = firstAn
                                },
                                label = { Text(st.studyCode, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        studyAnimals.forEach { an ->
                            FilterChip(
                                selected = selectedAnimal.id == an.id,
                                onClick = { selectedAnimal = an },
                                label = { Text("${an.animalCode} (${an.groupCode})", style = LabMonoTextStyle) },
                            )
                        }
                    }
                    Text(
                        text = String.format(
                            Locale.US,
                            strings.sampleAnimalSummaryFmt,
                            selectedAnimal.species,
                            selectedAnimal.strain,
                            strings.animalSex(selectedAnimal.parsedSex),
                            selectedAnimal.groupCode,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sampleCode,
                        onValueChange = { if (!isEditMode) sampleCode = it },
                        enabled = !isEditMode,
                        label = { Text(strings.sampleCodeLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("clinpath_sample_code_input"),
                    )
                    OutlinedTextField(
                        value = dayStr,
                        onValueChange = { dayStr = it },
                        label = { Text("Day") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.6f),
                    )
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(ClinPathPanel.HEMATOLOGY, ClinPathPanel.BIOCHEMISTRY).forEach { p ->
                        FilterChip(
                            selected = panel == p,
                            onClick = {
                                panel = p
                                if (!enterBothPanels) {
                                    matrix = if (p == ClinPathPanel.HEMATOLOGY) "Whole Blood EDTA" else "Serum"
                                }
                            },
                            label = { Text(strings.clinPathPanel(p), style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = enterBothPanels,
                        onCheckedChange = { enterBothPanels = it },
                        modifier = Modifier.testTag("clinpath_both_panels_checkbox"),
                    )
                    Text(
                        text = strings.enterBothPanelsToggle,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                if (enterBothPanels || panel == ClinPathPanel.HEMATOLOGY) {
                    Text(
                        text = "${strings.clinPathPanel(ClinPathPanel.HEMATOLOGY)} · ${
                            String.format(
                                Locale.US,
                                strings.refRangeHintFmt,
                                ClinPathBiomarker.WBC.normalMin.toString(),
                                ClinPathBiomarker.WBC.normalMax.toString(),
                                ClinPathBiomarker.WBC.unit,
                            )
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = wbc,
                            onValueChange = { wbc = it },
                            label = { Text("WBC (10⁹/L)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("clinpath_wbc_input"),
                        )
                        OutlinedTextField(
                            value = rbc,
                            onValueChange = { rbc = it },
                            label = { Text("RBC (10¹²/L)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("clinpath_rbc_input"),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = hgb,
                            onValueChange = { hgb = it },
                            label = { Text("HGB (g/L)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("clinpath_hgb_input"),
                        )
                        OutlinedTextField(
                            value = plt,
                            onValueChange = { plt = it },
                            label = { Text("PLT (10⁹/L)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("clinpath_plt_input"),
                        )
                    }
                }

                if (enterBothPanels || panel == ClinPathPanel.BIOCHEMISTRY) {
                    Text(
                        text = "${strings.clinPathPanel(ClinPathPanel.BIOCHEMISTRY)} · ${
                            String.format(
                                Locale.US,
                                strings.refRangeHintFmt,
                                ClinPathBiomarker.ALT.normalMin.toString(),
                                ClinPathBiomarker.ALT.normalMax.toString(),
                                ClinPathBiomarker.ALT.unit,
                            )
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = alt,
                            onValueChange = { alt = it },
                            label = { Text("ALT (U/L)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("clinpath_alt_input"),
                        )
                        OutlinedTextField(
                            value = ast,
                            onValueChange = { ast = it },
                            label = { Text("AST (U/L)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("clinpath_ast_input"),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = bun,
                            onValueChange = { bun = it },
                            label = { Text("BUN (mmol/L)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("clinpath_bun_input"),
                        )
                        OutlinedTextField(
                            value = crea,
                            onValueChange = { crea = it },
                            label = { Text("CREA (μmol/L)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("clinpath_crea_input"),
                        )
                    }
                }

                Surface(
                    color = if (previewFlags.isNotBlank()) LabSemanticColors.AlertRedBg else LabSemanticColors.VerifiedGreenBg,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (previewFlags.isNotBlank()) {
                            String.format(Locale.US, strings.liveFlagsPreviewFmt, previewFlags)
                        } else {
                            strings.liveFlagsNormalHint
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (previewFlags.isNotBlank()) LabSemanticColors.AlertRed else LabSemanticColors.VerifiedGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.labNotesLabel) },
                    modifier = Modifier.fillMaxWidth(),
                )

                if (isEditMode) {
                    OutlinedTextField(
                        value = editReason,
                        onValueChange = { editReason = it },
                        label = { Text(strings.editSampleReasonLabel) },
                        modifier = Modifier.fillMaxWidth().testTag("clinpath_edit_reason_input"),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val day = dayStr.toLongOrNull() ?: 1L
                    if (isEditMode) {
                        onEditConfirm(
                            existingSample!!,
                            matrix,
                            panel,
                            day,
                            parsedWbc,
                            parsedRbc,
                            parsedHgb,
                            parsedPlt,
                            parsedAlt,
                            parsedAst,
                            parsedBun,
                            parsedCrea,
                            notes,
                            editReason,
                        )
                    } else {
                        onCreateConfirm(
                            selectedStudy,
                            selectedAnimal,
                            sampleCode,
                            matrix,
                            panel,
                            day,
                            parsedWbc,
                            parsedRbc,
                            parsedHgb,
                            parsedPlt,
                            parsedAlt,
                            parsedAst,
                            parsedBun,
                            parsedCrea,
                            notes,
                        )
                    }
                },
                enabled = sampleCode.trim().length >= 2 && (!isEditMode || editReason.isNotBlank()),
                modifier = Modifier.testTag("submit_clinpath_sample_button"),
            ) {
                Text(if (isEditMode) strings.saveSampleChangesBtn else strings.submitSampleBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )

    if (showScannerDialog) {
        AnimalBarcodeScannerDialog(
            studies = studies,
            animals = animals,
            preferredStudyId = selectedStudy.id,
            onDismiss = { showScannerDialog = false },
            onAnimalIdentified = { matchedAnimal, matchedStudy, matchedBy, _ ->
                if (matchedStudy != null) {
                    selectedStudy = matchedStudy
                } else {
                    studies.firstOrNull { it.id == matchedAnimal.studyId }?.let { selectedStudy = it }
                }
                selectedAnimal = matchedAnimal
                sampleCode = "CP-${matchedAnimal.animalCode}-D${dayStr.toLongOrNull() ?: 28L}"
                scanAutoFillBanner = String.format(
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun ClinPathExportDialog(
    samples: List<ClinPathSample>,
    animals: List<AnimalSubject>,
    operatorName: String,
    onDismiss: () -> Unit,
    onExportSuccess: (String) -> Unit,
    onShareFile: (java.io.File, ClinPathExportFormat) -> Unit,
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val animalsById = remember(animals) { animals.associateBy { it.id } }

    var selectedFormat by remember { mutableStateOf(ClinPathExportFormat.PDF) }
    var selectedAnimalId by remember { mutableStateOf<String?>(null) }
    var datePreset by remember { mutableStateOf(ExportDatePreset.ALL) }
    var customStartMillis by remember { mutableStateOf<Long?>(null) }
    var customEndMillis by remember { mutableStateOf<Long?>(null) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    val (resolvedStart, resolvedEnd) = remember(datePreset, customStartMillis, customEndMillis) {
        val now = System.currentTimeMillis()
        when (datePreset) {
            ExportDatePreset.ALL -> null to null
            ExportDatePreset.TODAY -> {
                val cal = Calendar.getInstance().apply {
                    timeInMillis = now
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                cal.timeInMillis to now
            }
            ExportDatePreset.LAST_7_DAYS -> (now - 7L * 24L * 3600L * 1000L) to now
            ExportDatePreset.LAST_30_DAYS -> (now - 30L * 24L * 3600L * 1000L) to now
            ExportDatePreset.CUSTOM -> customStartMillis to (customEndMillis?.let { it + 24L * 3600L * 1000L - 1L })
        }
    }

    val filter = remember(selectedAnimalId, resolvedStart, resolvedEnd) {
        ClinPathReportFilter(
            animalId = selectedAnimalId,
            startDateMillis = resolvedStart,
            endDateMillis = resolvedEnd,
        )
    }
    val filteredSamples = remember(samples, filter) {
        ClinPathReportExporter.filterSamples(samples, filter)
    }
    val filterSummary = remember(selectedAnimalId, animalsById, datePreset, resolvedStart, resolvedEnd) {
        val animalText = selectedAnimalId?.let { id -> animalsById[id]?.animalCode ?: id } ?: strings.exportAllAnimals
        val dateText = when (datePreset) {
            ExportDatePreset.ALL -> strings.exportDateAll
            ExportDatePreset.TODAY -> strings.exportDateToday
            ExportDatePreset.LAST_7_DAYS -> strings.exportDate7d
            ExportDatePreset.LAST_30_DAYS -> strings.exportDate30d
            ExportDatePreset.CUSTOM -> "${resolvedStart?.let { AnimalDobHelper.formatUtcMillis(it) } ?: "*"} ~ ${resolvedEnd?.let { AnimalDobHelper.formatUtcMillis(it) } ?: "*"}"
        }
        "Animal=$animalText | Range=$dateText"
    }

    val saveDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(selectedFormat.mimeType),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { os ->
                    when (selectedFormat) {
                        ClinPathExportFormat.CSV -> ClinPathReportExporter.writeCsvToStream(
                            os, filteredSamples, animalsById, filterSummary, operatorName
                        )
                        ClinPathExportFormat.PDF -> ClinPathReportExporter.writePdfToStream(
                            os, filteredSamples, animalsById, filterSummary, operatorName
                        )
                    }
                }
            }.onSuccess {
                onExportSuccess(String.format(Locale.US, strings.exportSuccessMsgFmt, "${selectedFormat.name} (${filteredSamples.size})"))
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.exportDialogTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(strings.exportFormatLabel, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedFormat == ClinPathExportFormat.PDF,
                        onClick = { selectedFormat = ClinPathExportFormat.PDF },
                        label = { Text("PDF (.pdf)", style = LabMonoTextStyle) },
                        modifier = Modifier.testTag("export_format_pdf"),
                    )
                    FilterChip(
                        selected = selectedFormat == ClinPathExportFormat.CSV,
                        onClick = { selectedFormat = ClinPathExportFormat.CSV },
                        label = { Text("CSV (.csv)", style = LabMonoTextStyle) },
                        modifier = Modifier.testTag("export_format_csv"),
                    )
                }

                Text(strings.exportAnimalFilterLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FilterChip(
                        selected = selectedAnimalId == null,
                        onClick = { selectedAnimalId = null },
                        label = { Text(strings.exportAllAnimals, style = MaterialTheme.typography.labelSmall) },
                    )
                    val sampleAnimalIds = samples.map { it.animalId }.distinct()
                    sampleAnimalIds.forEach { anId ->
                        val anCode = animalsById[anId]?.animalCode ?: anId
                        FilterChip(
                            selected = selectedAnimalId == anId,
                            onClick = { selectedAnimalId = if (selectedAnimalId == anId) null else anId },
                            label = { Text(anCode, style = LabMonoTextStyle) },
                            modifier = Modifier.testTag("export_animal_chip_$anCode"),
                        )
                    }
                }

                Text(strings.exportDateRangeLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val presets = listOf(
                        ExportDatePreset.ALL to strings.exportDateAll,
                        ExportDatePreset.TODAY to strings.exportDateToday,
                        ExportDatePreset.LAST_7_DAYS to strings.exportDate7d,
                        ExportDatePreset.LAST_30_DAYS to strings.exportDate30d,
                        ExportDatePreset.CUSTOM to strings.exportCustomRangeLabel,
                    )
                    presets.forEach { (preset, label) ->
                        FilterChip(
                            selected = datePreset == preset,
                            onClick = { datePreset = preset },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }

                if (datePreset == ExportDatePreset.CUSTOM) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showStartPicker = true },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = customStartMillis?.let { AnimalDobHelper.formatUtcMillis(it) } ?: strings.exportStartDateBtn,
                                style = LabMonoTextStyle,
                            )
                        }
                        OutlinedButton(
                            onClick = { showEndPicker = true },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = customEndMillis?.let { AnimalDobHelper.formatUtcMillis(it) } ?: strings.exportEndDateBtn,
                                style = LabMonoTextStyle,
                            )
                        }
                    }
                }

                val abnormalCount = filteredSamples.count { it.abnormalFlags.isNotBlank() }
                Surface(
                    color = if (filteredSamples.isNotEmpty()) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else LabSemanticColors.WarningAmberBg,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (filteredSamples.isNotEmpty()) {
                            String.format(Locale.US, strings.exportMatchedCountFmt, filteredSamples.size, abnormalCount)
                        } else {
                            strings.exportNoMatchesWarning
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (filteredSamples.isNotEmpty()) MaterialTheme.colorScheme.primary else LabSemanticColors.WarningAmber,
                        modifier = Modifier.padding(10.dp),
                    )
                }

                OutlinedButton(
                    onClick = {
                        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                        saveDocLauncher.launch("ClinPath_Report_${stamp}.${selectedFormat.extension}")
                    },
                    enabled = filteredSamples.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().testTag("export_save_local_button"),
                ) {
                    Icon(Icons.Filled.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${strings.exportSaveLocalBtn} (${selectedFormat.name})")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    runCatching {
                        ClinPathReportExporter.exportToCacheFile(
                            context = context,
                            format = selectedFormat,
                            samples = filteredSamples,
                            animalsById = animalsById,
                            filterSummary = filterSummary,
                            operatorName = operatorName,
                        )
                    }.onSuccess { file ->
                        onShareFile(file, selectedFormat)
                        onExportSuccess(String.format(Locale.US, strings.exportSuccessMsgFmt, file.name))
                    }
                },
                enabled = filteredSamples.isNotEmpty(),
                modifier = Modifier.testTag("export_share_button"),
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.exportShareBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )

    if (showStartPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = customStartMillis ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    customStartMillis = state.selectedDateMillis
                    showStartPicker = false
                }) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showStartPicker = false }) { Text(strings.cancel) }
            },
        ) { DatePicker(state = state) }
    }

    if (showEndPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = customEndMillis ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    customEndMillis = state.selectedDateMillis
                    showEndPicker = false
                }) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showEndPicker = false }) { Text(strings.cancel) }
            },
        ) { DatePicker(state = state) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddTestArticleDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Double, String, Double, String, String, CoaStatus, String) -> Unit,
) {
    val strings = LocalStrings.current
    var code by remember { mutableStateOf("PC-2026-B") }
    var name by remember { mutableStateOf("") }
    var lot by remember { mutableStateOf("LOT-20261101") }
    var purity by remember { mutableStateOf("99.2") }
    var storage by remember { mutableStateOf("-20°C Dark") }
    var qty by remember { mutableStateOf("250.0") }
    var unit by remember { mutableStateOf("g") }
    var expiry by remember { mutableStateOf("2028-11-01") }
    var coa by remember { mutableStateOf(CoaStatus.APPROVED) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.registerArticleTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text(strings.compoundCodeLabel) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = lot, onValueChange = { lot = it }, label = { Text(strings.lotNumberLabel) }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings.articleNameLabel) }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text(strings.initialQtyLabel) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text(strings.unitLabel) }, modifier = Modifier.weight(0.6f))
                    OutlinedTextField(value = purity, onValueChange = { purity = it }, label = { Text(strings.purityLabel) }, modifier = Modifier.weight(0.8f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = storage, onValueChange = { storage = it }, label = { Text(strings.storageCondLabel) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = expiry, onValueChange = { expiry = it }, label = { Text(strings.expiryDateLabel) }, modifier = Modifier.weight(1f))
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CoaStatus.entries.forEach { st ->
                        FilterChip(
                            selected = coa == st,
                            onClick = { coa = st },
                            label = { Text(strings.coaStatus(st), style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(strings.notesLabel) }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        code,
                        name,
                        lot,
                        purity.toDoubleOrNull() ?: 99.0,
                        storage,
                        qty.toDoubleOrNull() ?: 0.0,
                        unit.ifBlank { "g" },
                        expiry,
                        coa,
                        notes,
                    )
                },
                enabled = code.trim().length >= 2 && name.trim().length >= 2 && lot.trim().length >= 2,
            ) { Text(strings.saveArticleBtn) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}
