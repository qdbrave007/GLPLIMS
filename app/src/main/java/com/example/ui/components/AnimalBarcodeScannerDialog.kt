package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.AnimalQrHelper
import com.example.data.model.AnimalScanMatchResult
import com.example.data.model.AnimalSubject
import com.example.data.model.Study
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimalBarcodeScannerDialog(
    studies: List<Study>,
    animals: List<AnimalSubject>,
    preferredStudyId: String? = null,
    onDismiss: () -> Unit,
    onAnimalIdentified: (
        animal: AnimalSubject,
        study: Study?,
        matchedBy: String,
        rawPayload: String,
    ) -> Unit,
) {
    val strings = LocalStrings.current
    val context = LocalContext.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var torchEnabled by remember { mutableStateOf(false) }
    var manualQuery by remember { mutableStateOf("") }
    var feedbackError by remember { mutableStateOf<String?>(null) }
    var notFoundResult by remember { mutableStateOf<AnimalScanMatchResult.NotFound?>(null) }
    var ambiguousCage by remember { mutableStateOf<AnimalScanMatchResult.AmbiguousCage?>(null) }

    fun handleScanPayload(raw: String) {
        val clean = raw.trim()
        if (clean.isBlank()) return
        feedbackError = null
        when (
            val result = AnimalQrHelper.resolveAnimalForDataEntry(
                rawPayload = clean,
                animals = animals,
                studies = studies,
                preferredStudyId = preferredStudyId,
            )
        ) {
            is AnimalScanMatchResult.Matched -> {
                notFoundResult = null
                ambiguousCage = null
                onAnimalIdentified(result.animal, result.study, result.matchedBy, result.rawPayload)
            }
            is AnimalScanMatchResult.AmbiguousCage -> {
                notFoundResult = null
                ambiguousCage = result
            }
            is AnimalScanMatchResult.NotFound -> {
                ambiguousCage = null
                notFoundResult = result
            }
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
                                handleScanPayload(rawValue)
                            } else {
                                feedbackError = strings.scanDialogNoBarcodeInPhoto
                            }
                        }
                        .addOnFailureListener {
                            scanner.close()
                            feedbackError = strings.scanDialogNoBarcodeInPhoto
                        }
                }
                .onFailure {
                    feedbackError = strings.scanDialogNoBarcodeInPhoto
                }
        }
    }

    val quickPickAnimals = remember(animals, preferredStudyId) {
        val inStudy = if (!preferredStudyId.isNullOrBlank()) {
            animals.filter { it.studyId == preferredStudyId }
        } else emptyList()
        (inStudy.ifEmpty { animals }).take(8)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 520.dp)
                .heightIn(max = 680.dp)
                .testTag("animal_barcode_scanner_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.QrCodeScanner,
                                contentDescription = strings.scanSubjectDialogTitle,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.scanSubjectDialogTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = strings.scanSubjectDialogSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (hasCameraPermission) {
                            IconButton(
                                onClick = { torchEnabled = !torchEnabled },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("scan_dialog_torch_button"),
                            ) {
                                Icon(
                                    imageVector = if (torchEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                                    contentDescription = if (torchEnabled) strings.qrScannerTorchOnCd else strings.qrScannerTorchOffCd,
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("scan_dialog_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = strings.scanDialogCloseBtn,
                            )
                        }
                    }
                }

                // Live ML Kit CameraX View or Permission Fallback
                if (hasCameraPermission) {
                    InlineMlKitCameraPreview(
                        torchEnabled = torchEnabled,
                        promptText = strings.qrScannerCameraPrompt,
                        statusHint = strings.scanDialogCameraHint,
                        onBarcodeDetected = ::handleScanPayload,
                        onRequestPhotoScan = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    )
                } else {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("scan_dialog_permission_card"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.CameraAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = strings.qrScannerPermTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Text(
                                text = strings.qrScannerPermDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("scan_dialog_grant_camera_button"),
                                ) {
                                    Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.qrScannerGrantCameraBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("scan_dialog_pick_photo_button"),
                                ) {
                                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.qrScannerPickPhotoBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                // Photo error or NotFound warning
                if (feedbackError != null) {
                    Surface(
                        color = LabSemanticColors.WarningAmberBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = feedbackError ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = LabSemanticColors.WarningAmber,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                notFoundResult?.let { missing ->
                    Surface(
                        color = LabSemanticColors.AlertRedBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("scan_dialog_not_found_card"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WarningAmber,
                                contentDescription = null,
                                tint = LabSemanticColors.AlertRed,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = String.format(Locale.US, strings.qrScannerNotFoundFmt, missing.parsedToken),
                                style = MaterialTheme.typography.bodySmall,
                                color = LabSemanticColors.AlertRed,
                            )
                        }
                    }
                }

                ambiguousCage?.let { ambiguous ->
                    Surface(
                        color = LabSemanticColors.WarningAmberBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("scan_dialog_ambiguous_card"),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = String.format(Locale.US, strings.qrScannerAmbiguousCageFmt, ambiguous.cageId),
                                style = MaterialTheme.typography.labelLarge,
                                color = LabSemanticColors.WarningAmber,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                ambiguous.candidates.forEach { candidate ->
                                    val candidateStudy = studies.firstOrNull { it.id == candidate.studyId }
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            onAnimalIdentified(
                                                candidate,
                                                candidateStudy,
                                                "CAGE",
                                                ambiguous.rawPayload,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = "${candidate.animalCode} · ${candidate.groupCode}",
                                                style = LabMonoTextStyle,
                                            )
                                        },
                                        modifier = Modifier.testTag("scan_dialog_candidate_${candidate.animalCode}"),
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Barcode Wedge / Manual Lookup Input
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = manualQuery,
                        onValueChange = { manualQuery = it },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        placeholder = {
                            Text(
                                text = strings.scanDialogManualHint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { handleScanPayload(manualQuery) }),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("scan_dialog_manual_input"),
                    )
                    FilledTonalButton(
                        onClick = { handleScanPayload(manualQuery) },
                        enabled = manualQuery.isNotBlank(),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("scan_dialog_lookup_button"),
                    ) {
                        Text(strings.qrScannerLookupBtn)
                    }
                }

                if (quickPickAnimals.isNotEmpty()) {
                    Text(
                        text = strings.scanDialogQuickTagLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        quickPickAnimals.forEach { animal ->
                            FilterChip(
                                selected = false,
                                onClick = { handleScanPayload(AnimalQrHelper.encodeCageQrPayload(animal)) },
                                label = {
                                    Text(
                                        text = "${animal.animalCode} (${animal.cageId})",
                                        style = LabMonoTextStyle,
                                    )
                                },
                                modifier = Modifier.testTag("scan_dialog_quick_animal_${animal.animalCode}"),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text(strings.cancel)
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineMlKitCameraPreview(
    torchEnabled: Boolean,
    promptText: String,
    statusHint: String,
    onBarcodeDetected: (String) -> Unit,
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
                    val codeValue = result.getValue(barcodeScanner)
                        ?.firstOrNull { !it.rawValue.isNullOrBlank() }
                        ?.rawValue
                        ?.trim()
                    if (codeValue != null && codeValue != lastScannedValue) {
                        lastScannedValue = codeValue
                        onBarcodeDetected(codeValue)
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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = LabSemanticColors.HeroDeepBg),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scan_dialog_camera_card"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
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
                    InlineReticleOverlay(modifier = Modifier.fillMaxSize())
                } else {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = null,
                            tint = Color(0xFFA5F3FC),
                            modifier = Modifier.size(30.dp),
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
                    .background(Color(0xFF0A2E43))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = promptText,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = statusHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA5F3FC),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onRequestPhotoScan,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoLibrary,
                        contentDescription = strings.qrScannerPickPhotoCd,
                        tint = Color(0xFFA5F3FC),
                    )
                }
            }
        }
    }
}

@Composable
private fun InlineReticleOverlay(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "inline_scan_line")
    val sweep by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "inline_scan_sweep",
    )

    Canvas(modifier = modifier) {
        val frameSize = size.minDimension * 0.62f
        val left = (size.width - frameSize) / 2f
        val top = (size.height - frameSize) / 2f
        val right = left + frameSize
        val bottom = top + frameSize
        val cornerLen = frameSize * 0.2f
        val stroke = 4.dp.toPx()
        val accent = Color(0xFF22D3EE)

        drawLine(accent, Offset(left, top), Offset(left + cornerLen, top), stroke, StrokeCap.Round)
        drawLine(accent, Offset(left, top), Offset(left, top + cornerLen), stroke, StrokeCap.Round)
        drawLine(accent, Offset(right - cornerLen, top), Offset(right, top), stroke, StrokeCap.Round)
        drawLine(accent, Offset(right, top), Offset(right, top + cornerLen), stroke, StrokeCap.Round)
        drawLine(accent, Offset(left, bottom), Offset(left + cornerLen, bottom), stroke, StrokeCap.Round)
        drawLine(accent, Offset(left, bottom - cornerLen), Offset(left, bottom), stroke, StrokeCap.Round)
        drawLine(accent, Offset(right - cornerLen, bottom), Offset(right, bottom), stroke, StrokeCap.Round)
        drawLine(accent, Offset(right, bottom - cornerLen), Offset(right, bottom), stroke, StrokeCap.Round)

        val scanY = top + frameSize * sweep
        drawLine(
            color = accent.copy(alpha = 0.85f),
            start = Offset(left + 10.dp.toPx(), scanY),
            end = Offset(right - 10.dp.toPx(), scanY),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}
