package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.AnimalDobHelper
import com.example.data.model.AnimalHealthStatus
import com.example.data.model.AnimalHistorySummary
import com.example.data.model.AnimalQrHelper
import com.example.data.model.AnimalQrMatchResult
import com.example.data.model.AnimalSex
import com.example.data.model.AnimalSubject
import com.example.data.model.AuditAction
import com.example.data.model.AuditLog
import com.example.data.model.ClinPathSample
import com.example.data.model.InLifeRecord
import com.example.data.model.InLifeRecordType
import com.example.data.model.Study
import com.example.ui.components.AnimalQrTagCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SeverityBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.formatExactTimestamp
import com.example.ui.components.formatTimestamp
import com.example.ui.components.groupColorFor
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.Locale
import kotlinx.coroutines.launch

private enum class QrHistoryTab {
    ALL,
    IN_LIFE,
    CLIN_PATH,
    AUDIT,
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AnimalQrScannerScreen(
    studies: List<Study>,
    animals: List<AnimalSubject>,
    inLifeRecords: List<InLifeRecord>,
    clinPathSamples: List<ClinPathSample>,
    auditLogs: List<AuditLog>,
    initialAnimalCode: String? = null,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onOpenStudyDetail: (String) -> Unit,
    onOpenInLifeForStudy: (String) -> Unit,
    onOpenClinPathEntry: (studyId: String, animalId: String) -> Unit,
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var torchEnabled by remember { mutableStateOf(false) }
    var manualQuery by remember { mutableStateOf("") }
    var scannedPayload by remember { mutableStateOf(initialAnimalCode?.takeIf { it.isNotBlank() }) }
    var selectedAnimalId by remember { mutableStateOf<String?>(null) }
    var matchedViaLabel by remember { mutableStateOf<String?>(null) }
    var matchWarning by remember { mutableStateOf<AnimalQrMatchResult?>(null) }
    var historyTab by remember { mutableStateOf(QrHistoryTab.ALL) }

    fun handleQrToken(raw: String) {
        val clean = raw.trim()
        if (clean.isBlank()) return
        scannedPayload = clean
        when (
            val result = AnimalQrHelper.resolveAnimalHistory(
                rawPayload = clean,
                animals = animals,
                studies = studies,
                inLifeRecords = inLifeRecords,
                clinPathSamples = clinPathSamples,
                auditLogs = auditLogs,
            )
        ) {
            is AnimalQrMatchResult.Found -> {
                selectedAnimalId = result.history.animal.id
                matchedViaLabel = result.matchedBy
                matchWarning = null
                historyTab = QrHistoryTab.ALL
            }
            is AnimalQrMatchResult.AmbiguousCage -> {
                selectedAnimalId = null
                matchedViaLabel = null
                matchWarning = result
            }
            is AnimalQrMatchResult.NotFound -> {
                selectedAnimalId = null
                matchedViaLabel = null
                matchWarning = result
            }
        }
    }

    LaunchedEffect(initialAnimalCode, animals.size) {
        if (!initialAnimalCode.isNullOrBlank() && selectedAnimalId == null && animals.isNotEmpty()) {
            handleQrToken(initialAnimalCode)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching { InputImage.fromFilePath(context, uri) }
                .onSuccess { image ->
                    val options = BarcodeScannerOptions.Builder()
                        .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
                        .build()
                    val scanner = BarcodeScanning.getClient(options)
                    scanner.process(image)
                        .addOnSuccessListener { barcodes ->
                            val rawValue = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                            scanner.close()
                            if (rawValue != null) {
                                handleQrToken(rawValue)
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(strings.qrScannerPhotoNoQrMsg) }
                            }
                        }
                        .addOnFailureListener {
                            scanner.close()
                            scope.launch { snackbarHostState.showSnackbar(strings.qrScannerPhotoNoQrMsg) }
                        }
                }
                .onFailureListenerSafe(scope, snackbarHostState, strings.qrScannerPhotoNoQrMsg)
        }
    }

    // Recompute history dynamically whenever Firestore flows update
    val resolvedHistory: AnimalHistorySummary? = remember(
        selectedAnimalId,
        animals,
        studies,
        inLifeRecords,
        clinPathSamples,
        auditLogs,
    ) {
        val targetId = selectedAnimalId ?: return@remember null
        val targetAnimal = animals.firstOrNull { it.id == targetId } ?: return@remember null
        AnimalQrHelper.buildHistory(
            animal = targetAnimal,
            studies = studies,
            inLifeRecords = inLifeRecords,
            clinPathSamples = clinPathSamples,
            auditLogs = auditLogs,
        )
    }

    val showLiveScanner = resolvedHistory == null && matchWarning == null

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.qrScannerScreenTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.qrScannerScreenSubtitle,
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
                        modifier = Modifier.testTag("qr_scanner_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backToPreviousCd,
                        )
                    }
                },
                actions = {
                    if (hasCameraPermission && showLiveScanner) {
                        IconButton(
                            onClick = { torchEnabled = !torchEnabled },
                            modifier = Modifier.testTag("qr_torch_toggle"),
                        ) {
                            Icon(
                                imageVector = if (torchEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                                contentDescription = if (torchEnabled) strings.qrScannerTorchOnCd else strings.qrScannerTorchOffCd,
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("qr_pick_photo_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = strings.qrScannerPickPhotoCd,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("qr_scanner_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (resolvedHistory == null) {
                // Camera Scanner / Permission Card
                item {
                    if (hasCameraPermission && showLiveScanner) {
                        LiveQrCameraCard(
                            torchEnabled = torchEnabled,
                            promptText = strings.qrScannerCameraPrompt,
                            statusHint = strings.qrScannerCameraActiveHint,
                            onQrDetected = { raw -> handleQrToken(raw) },
                            onRequestPhotoScan = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        )
                    } else if (!hasCameraPermission) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("qr_permission_rationale_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.QrCodeScanner,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.qrScannerPermTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = strings.qrScannerPermDesc,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Button(
                                        onClick = {
                                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("qr_request_camera_button"),
                                    ) {
                                        Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.qrScannerGrantCameraBtn)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("qr_pick_photo_card_button"),
                                    ) {
                                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.qrScannerPickPhotoBtn)
                                    }
                                }
                            }
                        }
                    }
                }

                // Match warning (Not Found or Ambiguous Cage)
                matchWarning?.let { warning ->
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = LabSemanticColors.WarningAmberBg,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("qr_match_warning_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                when (warning) {
                                    is AnimalQrMatchResult.NotFound -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.WarningAmber,
                                                contentDescription = null,
                                                tint = LabSemanticColors.WarningAmber,
                                            )
                                            Text(
                                                text = strings.qrScannerNotFoundTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = LabSemanticColors.WarningAmber,
                                            )
                                        }
                                        Text(
                                            text = String.format(Locale.US, strings.qrScannerNotFoundFmt, warning.parsedToken.ifBlank { warning.rawPayload }),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    is AnimalQrMatchResult.AmbiguousCage -> {
                                        Text(
                                            text = String.format(Locale.US, strings.qrScannerAmbiguousCageFmt, warning.cageId),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            warning.candidates.forEach { candidate ->
                                                FilterChip(
                                                    selected = false,
                                                    onClick = { handleQrToken(candidate.animalCode) },
                                                    label = {
                                                        Text(
                                                            text = "${candidate.animalCode} (${candidate.groupCode})",
                                                            style = LabMonoTextStyle,
                                                        )
                                                    },
                                                    modifier = Modifier.testTag("qr_ambiguous_candidate_${candidate.animalCode}"),
                                                )
                                            }
                                        }
                                    }
                                    is AnimalQrMatchResult.Found -> Unit
                                }
                                OutlinedButton(
                                    onClick = {
                                        matchWarning = null
                                        scannedPayload = null
                                    },
                                    modifier = Modifier.testTag("qr_retry_scan_button"),
                                ) {
                                    Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.qrScannerScanAgainBtn)
                                }
                            }
                        }
                    }
                }

                // Manual QR / Animal Code / RFID Lookup Card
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
                            Text(
                                text = strings.qrScannerManualTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OutlinedTextField(
                                    value = manualQuery,
                                    onValueChange = { manualQuery = it },
                                    placeholder = { Text(strings.qrScannerManualHint) },
                                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                    trailingIcon = if (manualQuery.isNotEmpty()) {
                                        {
                                            IconButton(onClick = { manualQuery = "" }) {
                                                Icon(Icons.Filled.Close, contentDescription = strings.clearSelectionLabel)
                                            }
                                        }
                                    } else null,
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { handleQrToken(manualQuery) }),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("qr_manual_input"),
                                )
                                Button(
                                    onClick = { handleQrToken(manualQuery) },
                                    enabled = manualQuery.isNotBlank(),
                                    modifier = Modifier.testTag("qr_manual_lookup_button"),
                                ) {
                                    Text(strings.qrScannerLookupBtn)
                                }
                            }

                            if (animals.isEmpty()) {
                                Text(
                                    text = strings.qrScannerNoAnimalsHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                Text(
                                    text = strings.qrScannerQuickPickLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    animals.take(12).forEach { animal ->
                                        FilterChip(
                                            selected = false,
                                            onClick = { handleQrToken(AnimalQrHelper.encodeCageQrPayload(animal)) },
                                            label = {
                                                Text(
                                                    text = "${animal.animalCode} · ${animal.groupCode} (${animal.cageId})",
                                                    style = LabMonoTextStyle,
                                                )
                                            },
                                            modifier = Modifier.testTag("qr_quick_animal_${animal.animalCode}"),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Resolved Animal Record History
                item {
                    AnimalHistoryHeaderCard(
                        history = resolvedHistory,
                        matchedBy = matchedViaLabel ?: "QR",
                        onScanNext = {
                            selectedAnimalId = null
                            matchWarning = null
                            scannedPayload = null
                            manualQuery = ""
                        },
                    )
                }

                item {
                    AnimalQrTagCard(
                        animal = resolvedHistory.animal,
                        qrSize = 88.dp,
                        tagLabel = strings.qrCageTagLabel,
                    )
                }

                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilledTonalButton(
                            onClick = {
                                if (resolvedHistory.animal.studyId.isNotBlank()) {
                                    onOpenInLifeForStudy(resolvedHistory.animal.studyId)
                                }
                            },
                            modifier = Modifier.testTag("qr_history_go_inlife_btn"),
                        ) {
                            Icon(Icons.Filled.MonitorWeight, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.qrHistoryGoInLifeBtn)
                        }
                        FilledTonalButton(
                            onClick = {
                                onOpenClinPathEntry(resolvedHistory.animal.studyId, resolvedHistory.animal.id)
                            },
                            modifier = Modifier.testTag("qr_history_go_clinpath_btn"),
                        ) {
                            Icon(Icons.Filled.Science, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.qrHistoryGoClinPathBtn)
                        }
                        if (resolvedHistory.animal.studyId.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    onOpenStudyDetail(resolvedHistory.animal.studyId)
                                },
                                modifier = Modifier.testTag("qr_history_go_study_btn"),
                            ) {
                                Icon(Icons.Filled.Biotech, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.qrHistoryGoStudyBtn)
                            }
                        }
                    }
                }

                // History Filter Tabs
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FilterChip(
                            selected = historyTab == QrHistoryTab.ALL,
                            onClick = { historyTab = QrHistoryTab.ALL },
                            label = { Text(String.format(Locale.US, strings.qrHistoryTabAll, resolvedHistory.totalHistoryCount)) },
                            modifier = Modifier.testTag("qr_history_tab_all"),
                        )
                        FilterChip(
                            selected = historyTab == QrHistoryTab.IN_LIFE,
                            onClick = { historyTab = QrHistoryTab.IN_LIFE },
                            label = { Text(String.format(Locale.US, strings.qrHistoryTabInLife, resolvedHistory.inLifeRecords.size)) },
                            modifier = Modifier.testTag("qr_history_tab_inlife"),
                        )
                        FilterChip(
                            selected = historyTab == QrHistoryTab.CLIN_PATH,
                            onClick = { historyTab = QrHistoryTab.CLIN_PATH },
                            label = { Text(String.format(Locale.US, strings.qrHistoryTabClinPath, resolvedHistory.clinPathSamples.size)) },
                            modifier = Modifier.testTag("qr_history_tab_clinpath"),
                        )
                        FilterChip(
                            selected = historyTab == QrHistoryTab.AUDIT,
                            onClick = { historyTab = QrHistoryTab.AUDIT },
                            label = { Text(String.format(Locale.US, strings.qrHistoryTabAudit, resolvedHistory.auditLogs.size)) },
                            modifier = Modifier.testTag("qr_history_tab_audit"),
                        )
                    }
                }

                val showInLife = historyTab == QrHistoryTab.ALL || historyTab == QrHistoryTab.IN_LIFE
                val showClinPath = historyTab == QrHistoryTab.ALL || historyTab == QrHistoryTab.CLIN_PATH
                val showAudit = historyTab == QrHistoryTab.ALL || historyTab == QrHistoryTab.AUDIT

                if (showInLife) {
                    item {
                        SectionHeadingRow(
                            title = String.format(Locale.US, strings.qrHistoryTabInLife, resolvedHistory.inLifeRecords.size),
                            icon = Icons.Filled.MonitorWeight,
                        )
                    }
                    if (resolvedHistory.inLifeRecords.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = strings.qrHistoryEmptyInLife,
                                subtitle = resolvedHistory.animal.animalCode,
                            )
                        }
                    } else {
                        items(resolvedHistory.inLifeRecords, key = { "inlife_${it.id}" }) { rec ->
                            HistoryInLifeRecordCard(record = rec)
                        }
                    }
                }

                if (showClinPath) {
                    item {
                        SectionHeadingRow(
                            title = String.format(Locale.US, strings.qrHistoryTabClinPath, resolvedHistory.clinPathSamples.size),
                            icon = Icons.Filled.Science,
                        )
                    }
                    if (resolvedHistory.clinPathSamples.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = strings.qrHistoryEmptyClinPath,
                                subtitle = resolvedHistory.animal.animalCode,
                            )
                        }
                    } else {
                        items(resolvedHistory.clinPathSamples, key = { "cp_${it.id}" }) { sample ->
                            HistoryClinPathSampleCard(sample = sample)
                        }
                    }
                }

                if (showAudit) {
                    item {
                        SectionHeadingRow(
                            title = String.format(Locale.US, strings.qrHistoryTabAudit, resolvedHistory.auditLogs.size),
                            icon = Icons.Filled.History,
                        )
                    }
                    if (resolvedHistory.auditLogs.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = strings.qrHistoryEmptyAudit,
                                subtitle = resolvedHistory.animal.animalCode,
                            )
                        }
                    } else {
                        items(resolvedHistory.auditLogs, key = { "audit_${it.id}" }) { log ->
                            HistoryAuditLogCard(log = log)
                        }
                    }
                }
            }
        }
    }
}

private inline fun <T> Result<T>.onFailureListenerSafe(
    scope: kotlinx.coroutines.CoroutineScope,
    snackbarHostState: SnackbarHostState,
    message: String,
): Result<T> = onFailure {
    scope.launch { snackbarHostState.showSnackbar(message) }
}

@Composable
private fun LiveQrCameraCard(
    torchEnabled: Boolean,
    promptText: String,
    statusHint: String,
    onQrDetected: (String) -> Unit,
    onRequestPhotoScan: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val strings = LocalStrings.current
    var cameraBindError by remember { mutableStateOf<String?>(null) }
    var lastScannedValue by remember { mutableStateOf<String?>(null) }

    val cameraController = remember(context) {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
        }
    }

    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .build()
        BarcodeScanning.getClient(options)
    }

    LaunchedEffect(torchEnabled) {
        runCatching { cameraController.enableTorch(torchEnabled) }
    }

    DisposableEffect(lifecycleOwner, cameraController, barcodeScanner) {
        val mainExecutor = ContextCompat.getMainExecutor(context)
        runCatching {
            cameraController.setImageAnalysisAnalyzer(
                mainExecutor,
                MlKitAnalyzer(
                    listOf(barcodeScanner),
                    CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
                    mainExecutor,
                ) { result ->
                    val qrValue = result.getValue(barcodeScanner)
                        ?.firstOrNull { !it.rawValue.isNullOrBlank() }
                        ?.rawValue
                        ?.trim()
                    if (qrValue != null && qrValue != lastScannedValue) {
                        lastScannedValue = qrValue
                        onQrDetected(qrValue)
                    }
                },
            )
            cameraController.bindToLifecycle(lifecycleOwner)
        }.onFailure { err ->
            cameraBindError = err.message ?: "Camera unavailable"
        }

        onDispose {
            runCatching {
                cameraController.clearImageAnalysisAnalyzer()
                cameraController.unbind()
            }
            runCatching { barcodeScanner.close() }
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LabSemanticColors.HeroDeepBg),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qr_live_camera_card"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (cameraBindError == null) {
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                                controller = cameraController
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                    ScannerReticleOverlay(modifier = Modifier.fillMaxSize())
                } else {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = null,
                            tint = Color(0xFFA5F3FC),
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = cameraBindError ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                        )
                        FilledTonalButton(onClick = onRequestPhotoScan) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.qrScannerPickPhotoBtn)
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = promptText,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                    )
                    Text(
                        text = statusHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA5F3FC),
                    )
                }
                Icon(
                    imageVector = Icons.Filled.QrCodeScanner,
                    contentDescription = null,
                    tint = Color(0xFF22D3EE),
                )
            }
        }
    }
}

@Composable
private fun ScannerReticleOverlay(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "qr_laser")
    val sweepProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "qr_laser_y",
    )

    Canvas(modifier = modifier) {
        val boxSide = size.minDimension * 0.62f
        val left = (size.width - boxSide) / 2f
        val top = (size.height - boxSide) / 2f
        val right = left + boxSide
        val bottom = top + boxSide
        val cornerLen = boxSide * 0.16f
        val stroke = 4.dp.toPx()
        val accent = Color(0xFF22D3EE)

        // Subtle dark vignette outside reticle
        val scrim = Color.Black.copy(alpha = 0.34f)
        drawRect(color = scrim, topLeft = Offset.Zero, size = androidx.compose.ui.geometry.Size(size.width, top))
        drawRect(color = scrim, topLeft = Offset(0f, bottom), size = androidx.compose.ui.geometry.Size(size.width, size.height - bottom))
        drawRect(color = scrim, topLeft = Offset(0f, top), size = androidx.compose.ui.geometry.Size(left, boxSide))
        drawRect(color = scrim, topLeft = Offset(right, top), size = androidx.compose.ui.geometry.Size(size.width - right, boxSide))

        // Corner brackets
        // Top-left
        drawLine(accent, Offset(left, top), Offset(left + cornerLen, top), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(accent, Offset(left, top), Offset(left, top + cornerLen), strokeWidth = stroke, cap = StrokeCap.Round)
        // Top-right
        drawLine(accent, Offset(right - cornerLen, top), Offset(right, top), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(accent, Offset(right, top), Offset(right, top + cornerLen), strokeWidth = stroke, cap = StrokeCap.Round)
        // Bottom-left
        drawLine(accent, Offset(left, bottom - cornerLen), Offset(left, bottom), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(accent, Offset(left, bottom), Offset(left + cornerLen, bottom), strokeWidth = stroke, cap = StrokeCap.Round)
        // Bottom-right
        drawLine(accent, Offset(right, bottom - cornerLen), Offset(right, bottom), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(accent, Offset(right - cornerLen, bottom), Offset(right, bottom), strokeWidth = stroke, cap = StrokeCap.Round)

        // Laser sweep line
        val laserY = top + 8.dp.toPx() + (boxSide - 16.dp.toPx()) * sweepProgress
        drawLine(
            color = accent.copy(alpha = 0.85f),
            start = Offset(left + 10.dp.toPx(), laserY),
            end = Offset(right - 10.dp.toPx(), laserY),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimalHistoryHeaderCard(
    history: AnimalHistorySummary,
    matchedBy: String,
    onScanNext: () -> Unit,
) {
    val strings = LocalStrings.current
    val animal = history.animal
    val groupColor = groupColorFor(animal.groupCode)
    val ageWeeks = remember(animal.birthDate) { AnimalDobHelper.ageWeeksOrNull(animal.birthDate) }
    val (hsBg, hsFg) = when (animal.parsedHealthStatus) {
        AnimalHealthStatus.HEALTHY -> LabSemanticColors.VerifiedGreenBg to LabSemanticColors.VerifiedGreen
        AnimalHealthStatus.OBSERVATION,
        AnimalHealthStatus.MILD_SYMPTOM,
        AnimalHealthStatus.RECOVERING -> LabSemanticColors.WarningAmberBg to LabSemanticColors.WarningAmber
        AnimalHealthStatus.CRITICAL -> LabSemanticColors.AlertRedBg to LabSemanticColors.AlertRed
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qr_history_header_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusPill(
                    label = String.format(Locale.US, strings.qrScannerMatchedByFmt, matchedBy),
                    containerColor = LabSemanticColors.InLifeCyanBg,
                    contentColor = LabSemanticColors.InLifeCyan,
                    icon = Icons.Filled.QrCodeScanner,
                )
                OutlinedButton(
                    onClick = onScanNext,
                    modifier = Modifier.testTag("qr_scan_next_button"),
                ) {
                    Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.qrScannerScanAgainBtn)
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(groupColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = animal.groupCode,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = LabMonoTextStyle.fontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = groupColor,
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${strings.qrHistoryOverviewTitle} · ${animal.animalCode}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("qr_history_animal_code"),
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        StatusPill(
                            label = strings.animalSex(animal.parsedSex),
                            containerColor = if (animal.parsedSex == AnimalSex.M) LabSemanticColors.InLifeCyanBg else MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = if (animal.parsedSex == AnimalSex.M) LabSemanticColors.InLifeCyan else MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        StatusPill(
                            label = strings.animalHealthStatus(animal.parsedHealthStatus),
                            containerColor = hsBg,
                            contentColor = hsFg,
                        )
                        StatusPill(
                            label = strings.animalStatus(animal.parsedStatus),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        history.study?.let { st ->
                            StatusPill(
                                label = "${st.studyCode} · ${strings.studyStatus(st.parsedStatus)}",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }

            // Key Metadata Summary
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${animal.groupLabel} (${animal.doseLevelMgKg} mg/kg) · ${animal.cageId}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "${animal.species.ifBlank { history.study?.species ?: "-" }} / ${animal.strain.ifBlank { history.study?.strain ?: "-" }} · ${animal.source}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val dobText = if (ageWeeks != null) {
                        "${animal.birthDate} (${String.format(Locale.US, strings.entryAgeWeeksFmt, ageWeeks)})"
                    } else {
                        animal.birthDate.ifBlank { "-" }
                    }
                    Text(
                        text = "${strings.entryBirthDateLabel.substringBefore(" (")}: $dobText · ${animal.rfidTag.ifBlank { "-" }}",
                        style = LabMonoTextStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            strings.qrHistoryWeightDeltaFmt,
                            animal.baselineWeightG,
                            animal.latestWeightG,
                            animal.weightChangePct,
                        ),
                        style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                        color = if (animal.weightChangePct <= -8.0) LabSemanticColors.AlertRed else LabSemanticColors.VerifiedGreen,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeadingRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun HistoryInLifeRecordCard(record: InLifeRecord) {
    val strings = LocalStrings.current
    val icon = when (record.parsedType) {
        InLifeRecordType.BODY_WEIGHT -> Icons.Filled.MonitorWeight
        InLifeRecordType.CLINICAL_OBS -> Icons.Filled.Visibility
        InLifeRecordType.DOSING -> Icons.Filled.Medication
        InLifeRecordType.FEEDING -> Icons.Filled.Restaurant
        InLifeRecordType.TEMPERATURE -> Icons.Filled.Thermostat
        InLifeRecordType.QUARANTINE -> Icons.Filled.VerifiedUser
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qr_history_inlife_${record.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        text = "${strings.inLifeType(record.parsedType)} · Day ${record.studyDay}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (record.qaSigned) {
                    StatusPill(
                        label = strings.signedBadge,
                        containerColor = LabSemanticColors.VerifiedGreenBg,
                        contentColor = LabSemanticColors.VerifiedGreen,
                        icon = Icons.Filled.CheckCircle,
                    )
                } else {
                    SeverityBadge(severity = record.parsedSeverity)
                }
            }
            Text(
                text = record.clinicalSnapshot(),
                style = LabMonoTextStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${record.operatorName} · ${formatTimestamp(record.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HistoryClinPathSampleCard(sample: ClinPathSample) {
    val strings = LocalStrings.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qr_history_clinpath_${sample.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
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
                    label = strings.clinPathPanel(sample.parsedPanel),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            Text(
                text = sample.metricsSnapshot(),
                style = LabMonoTextStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (sample.abnormalFlags.isNotBlank()) {
                StatusPill(
                    label = sample.abnormalFlags,
                    containerColor = LabSemanticColors.AlertRedBg,
                    contentColor = LabSemanticColors.AlertRed,
                    icon = Icons.Filled.WarningAmber,
                )
            }
            Text(
                text = "${strings.clinPathStatus(sample.parsedStatus)} · ${formatTimestamp(sample.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HistoryAuditLogCard(log: AuditLog) {
    val strings = LocalStrings.current
    val (actionBg, actionFg) = when (log.parsedAction) {
        AuditAction.E_SIGN -> LabSemanticColors.VerifiedGreenBg to LabSemanticColors.VerifiedGreen
        AuditAction.STATUS_CHANGE -> LabSemanticColors.WarningAmberBg to LabSemanticColors.WarningAmber
        AuditAction.DELETE -> LabSemanticColors.AlertRedBg to LabSemanticColors.AlertRed
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qr_history_audit_${log.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusPill(
                    label = strings.auditAction(log.parsedAction),
                    containerColor = actionBg,
                    contentColor = actionFg,
                )
                Text(
                    text = formatExactTimestamp(log.createdAt),
                    style = LabMonoTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = log.summary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            if (log.beforeData.isNotBlank() || log.afterData.isNotBlank()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                if (log.beforeData.isNotBlank()) {
                    Text(
                        text = "${strings.auditBeforeLabel}: ${log.beforeData}",
                        style = LabMonoTextStyle,
                        color = LabSemanticColors.AlertRed,
                    )
                }
                if (log.afterData.isNotBlank()) {
                    Text(
                        text = "${strings.auditAfterLabel}: ${log.afterData}",
                        style = LabMonoTextStyle,
                        color = LabSemanticColors.VerifiedGreen,
                    )
                }
            }
            Text(
                text = "${strings.auditOperatorPrefix}${log.operatorName} · ${strings.auditOperatorIdPrefix}${log.resolvedOperatorId} · ${log.reason}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
