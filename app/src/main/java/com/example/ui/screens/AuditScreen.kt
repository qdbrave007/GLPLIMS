package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AuditAction
import com.example.data.model.AuditCategory
import com.example.data.model.AuditLog
import com.example.data.model.ESignVerifyResult
import com.example.data.model.LabProfile
import com.example.data.model.Study
import com.example.data.model.StudyStatus
import com.example.ui.components.AppearanceSettingsCard
import com.example.ui.components.ESignDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusPill
import com.example.ui.components.formatExactTimestamp
import com.example.ui.components.formatTimestamp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppThemeMode
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuditScreen(
    profileState: UiState<LabProfile?>,
    studiesState: UiState<List<Study>>,
    auditLogsState: UiState<List<AuditLog>>,
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    expectedUsernameHint: String = "",
    needsPasswordSetup: Boolean = false,
    onAuthenticateESign: (suspend (String, String, String) -> ESignVerifyResult)? = null,
    onUpdateProfileRole: (String, String, String) -> Unit,
    onSignOffStudy: (Study, Boolean, String, String, String) -> Unit,
    onSignOut: () -> Unit,
    onOpenManual: () -> Unit = {},
) {
    val strings = LocalStrings.current
    val profile = (profileState as? UiState.Success)?.data
    val studies = (studiesState as? UiState.Success)?.data.orEmpty()
    val logs = (auditLogsState as? UiState.Success)?.data.orEmpty()

    val pendingStudies = remember(studies) {
        studies.filter { !it.qaSigned && it.parsedStatus != StudyStatus.LOCKED }
    }

    var filterCategory by remember { mutableStateOf<AuditCategory?>(null) }
    var filterAction by remember { mutableStateOf<AuditAction?>(null) }
    var clinicalOnlyFilter by remember { mutableStateOf(false) }
    var auditSearchQuery by remember { mutableStateOf("") }
    val filteredLogs = remember(logs, filterCategory, filterAction, clinicalOnlyFilter, auditSearchQuery) {
        val q = auditSearchQuery.trim().lowercase()
        logs.filter { log ->
            val catOk = filterCategory == null || log.parsedCategory == filterCategory
            val actOk = filterAction == null || log.parsedAction == filterAction
            val clinOk = !clinicalOnlyFilter ||
                log.parsedCategory == AuditCategory.IN_LIFE ||
                log.parsedCategory == AuditCategory.CLINPATH ||
                log.entityType == "InLifeRecord" ||
                log.entityType == "ClinPathSample"
            val qOk = q.isEmpty() ||
                log.operatorName.lowercase().contains(q) ||
                log.resolvedOperatorId.lowercase().contains(q) ||
                log.entityLabel.lowercase().contains(q) ||
                log.summary.lowercase().contains(q) ||
                log.reason.lowercase().contains(q) ||
                log.beforeData.lowercase().contains(q) ||
                log.afterData.lowercase().contains(q)
            catOk && actOk && clinOk && qOk
        }
    }

    var showProfileDialog by remember { mutableStateOf(false) }
    var studyToSign by remember { mutableStateOf<Study?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("audit_lazy_column"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = strings.auditHeader,
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = strings.auditSubheader,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Theme & Language Card inside app
        item {
            AppearanceSettingsCard(
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,
                language = language,
                onLanguageChange = onLanguageChange,
            )
        }

        // In-App Operations Manual Entry
        item {
            OutlinedButton(
                onClick = onOpenManual,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("audit_open_manual_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(strings.openUserManualBtn)
            }
        }

        // Operator Identity & Role Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile?.displayName ?: strings.defaultResearcher,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "${profile?.roleTitle ?: strings.defaultRole} · ${profile?.department ?: strings.defaultDept}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            if (!profile?.email.isNullOrBlank()) {
                                Text(
                                    text = profile?.email ?: "",
                                    style = LabMonoTextStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(onClick = { showProfileDialog = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = strings.editRoleCd)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth().testTag("sign_out_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.signOutBtn)
                    }
                }
            }
        }

        // Pending E-Sign Studies Queue
        if (pendingStudies.isNotEmpty()) {
            item {
                Text(
                    text = "${strings.pendingESignQueue} (${pendingStudies.size})",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            items(pendingStudies, key = { "pending_${it.id}" }) { st ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = st.studyCode,
                                style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = st.title,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(onClick = { studyToSign = st }) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.signShortBtn)
                        }
                    }
                }
            }
        }

        // Audit Trail Filter & Stream
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${strings.fullAuditTrail} (${filteredLogs.size})",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = auditSearchQuery,
                onValueChange = { auditSearchQuery = it },
                placeholder = { Text(strings.auditSearchHint, style = MaterialTheme.typography.bodySmall) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("audit_search_input"),
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FilterChip(
                    selected = filterCategory == null && !clinicalOnlyFilter,
                    onClick = {
                        filterCategory = null
                        clinicalOnlyFilter = false
                    },
                    label = { Text(strings.all) },
                )
                FilterChip(
                    selected = clinicalOnlyFilter,
                    onClick = {
                        clinicalOnlyFilter = !clinicalOnlyFilter
                        if (clinicalOnlyFilter) filterCategory = null
                    },
                    label = { Text(strings.auditClinicalFilterChip, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("audit_filter_clinical_data"),
                )
                AuditCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = filterCategory == cat,
                        onClick = {
                            clinicalOnlyFilter = false
                            filterCategory = if (filterCategory == cat) null else cat
                        },
                        label = { Text(strings.auditCategory(cat), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FilterChip(
                    selected = filterAction == null,
                    onClick = { filterAction = null },
                    label = { Text(strings.auditAllActionsChip, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("audit_action_chip_ALL"),
                )
                listOf(AuditAction.CREATE, AuditAction.UPDATE, AuditAction.E_SIGN, AuditAction.STATUS_CHANGE, AuditAction.DISPENSE).forEach { act ->
                    FilterChip(
                        selected = filterAction == act,
                        onClick = { filterAction = if (filterAction == act) null else act },
                        label = { Text(strings.auditAction(act), style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("audit_action_chip_${act.code}"),
                    )
                }
            }
        }

        if (filteredLogs.isEmpty()) {
            item {
                EmptyStateView(
                    title = strings.emptyAuditTitle,
                    subtitle = strings.emptyAuditSub,
                )
            }
        } else {
            items(filteredLogs, key = { it.id }) { log ->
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
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(
                                    label = strings.auditCategory(log.parsedCategory),
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                StatusPill(
                                    label = strings.auditAction(log.parsedAction),
                                    containerColor = if (log.signatureMeaning.isNotBlank()) LabSemanticColors.VerifiedGreenBg else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (log.signatureMeaning.isNotBlank()) LabSemanticColors.VerifiedGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = formatTimestamp(log.createdAt),
                                style = LabMonoTextStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = log.entityLabel,
                            style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = log.summary,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        val exactDateTime = remember(log.createdAt) {
                            val date = (log.createdAt ?: com.google.firebase.Timestamp.now()).toDate()
                            java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(date)
                        }
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "${strings.auditReasonPrefix}${log.reason}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (log.beforeData.isNotBlank() || log.afterData.isNotBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("audit_diff_block_${log.id}"),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            if (log.beforeData.isNotBlank()) {
                                                Text(
                                                    text = "${strings.auditBeforeLabel}: ${log.beforeData}",
                                                    style = LabMonoTextStyle,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            if (log.afterData.isNotBlank()) {
                                                Text(
                                                    text = "${strings.auditAfterLabel}: ${log.afterData}",
                                                    style = LabMonoTextStyle,
                                                    color = MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                        }
                                    }
                                }
                                if (log.signatureMeaning.isNotBlank()) {
                                    Text(
                                        text = "${strings.auditMeaningPrefix}${log.signatureMeaning}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LabSemanticColors.VerifiedGreen,
                                    )
                                }
                                if (log.signedAt != null || log.signedByUsername.isNotBlank()) {
                                    val signedTime = formatExactTimestamp(log.signedAt ?: log.createdAt)
                                    Text(
                                        text = "${strings.eSignSignedByLabel}${log.signedByUsername.ifBlank { log.operatorName }} · ${strings.eSignSignedAtLabel}$signedTime",
                                        style = LabMonoTextStyle,
                                        color = LabSemanticColors.VerifiedGreen,
                                        modifier = Modifier.testTag("audit_esign_timestamp_${log.id}"),
                                    )
                                }
                                Text(
                                    text = "${strings.auditOperatorPrefix}${log.operatorName} · ${strings.auditOperatorIdPrefix}${log.resolvedOperatorId}",
                                    style = LabMonoTextStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.testTag("audit_operator_id_${log.id}"),
                                )
                                Text(
                                    text = "${strings.auditTimestampPrefix}$exactDateTime",
                                    style = LabMonoTextStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.testTag("audit_timestamp_${log.id}"),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        var name by remember { mutableStateOf(profile?.displayName ?: "") }
        var role by remember { mutableStateOf(profile?.roleTitle ?: strings.defaultRole) }
        var dept by remember { mutableStateOf(profile?.department ?: strings.defaultDept) }
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text(strings.editProfileTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings.displayNameLabel) }, singleLine = true)
                    OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text(strings.roleTitleLabel) }, singleLine = true)
                    OutlinedTextField(value = dept, onValueChange = { dept = it }, label = { Text(strings.departmentLabel) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfileRole(name, role, dept)
                        showProfileDialog = false
                    },
                    enabled = name.isNotBlank() && role.isNotBlank() && dept.isNotBlank(),
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) { Text(strings.cancel) }
            },
        )
    }

    studyToSign?.let { st ->
        ESignDialog(
            targetTitle = "${st.studyCode} (${st.title})",
            allowLockOption = true,
            signerName = profile?.displayName ?: strings.defaultResearcher,
            signerId = profile?.userId ?: "",
            operationSummary = "${strings.studyStatus(st.parsedStatus)} · ${st.species}",
            expectedUsernameHint = expectedUsernameHint,
            needsPasswordSetup = needsPasswordSetup,
            onAuthenticate = onAuthenticateESign,
            onDismiss = { studyToSign = null },
            onConfirm = { verifiedUsername, meaning, reason, lock ->
                onSignOffStudy(st, lock, meaning, reason, verifiedUsername)
                studyToSign = null
            },
        )
    }
}
