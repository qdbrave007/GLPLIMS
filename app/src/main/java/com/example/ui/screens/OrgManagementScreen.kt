package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.OrgCodeHelper
import com.example.data.model.OrgMember
import com.example.data.model.OrgMemberStatus
import com.example.data.model.OrgMembershipSummary
import com.example.data.model.OrgPermission
import com.example.data.model.OrgPlanTier
import com.example.data.model.OrgRole
import com.example.data.model.Organization
import com.example.ui.adaptive.LocalAdaptiveSpec
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OrgManagementScreen(
    currentUserId: String,
    activeOrgRole: OrgRole,
    orgMembershipsState: UiState<List<OrgMembershipSummary>>,
    activeOrganizationState: UiState<Organization?>,
    orgMembersState: UiState<List<OrgMember>>,
    isMutating: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onCreateOrganization: (orgName: String, orgCode: String, planTier: OrgPlanTier) -> Unit,
    onJoinOrganizationByInvite: (inviteCode: String) -> Unit,
    onSwitchOrganization: (orgId: String) -> Unit,
    onAddMember: (orgId: String, memberUserId: String, displayName: String, email: String, role: OrgRole, department: String) -> Unit,
    onUpdateMemberRoleAndStatus: (orgId: String, memberId: String, newRole: OrgRole, newStatus: OrgMemberStatus, newDepartment: String) -> Unit,
    onRemoveMember: (orgId: String, memberId: String) -> Unit,
    onRotateInviteCode: (orgId: String, defaultRole: OrgRole) -> Unit,
    onOpenDisplaySpec: (() -> Unit)? = null,
) {
    BackHandler { onBack() }

    val strings = LocalStrings.current
    val spec = LocalAdaptiveSpec.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    val memberships = (orgMembershipsState as? UiState.Success)?.data.orEmpty()
    val activeOrg = (activeOrganizationState as? UiState.Success)?.data
    val members = (orgMembersState as? UiState.Success)?.data.orEmpty()
    val isOwner = activeOrgRole == OrgRole.ORG_OWNER ||
        (activeOrg != null && activeOrg.ownerUid == currentUserId)

    var showCreateOrgDialog by remember { mutableStateOf(false) }
    var showJoinOrgDialog by remember { mutableStateOf(false) }
    var showRotateInviteDialog by remember { mutableStateOf(false) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var editingMember by remember { mutableStateOf<OrgMember?>(null) }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                modifier = Modifier.statusBarsPadding(),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("org_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backToPreviousCd,
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = strings.orgConsoleTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.orgConsoleSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    if (onOpenDisplaySpec != null) {
                        IconButton(
                            onClick = onOpenDisplaySpec,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("org_display_spec_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AspectRatio,
                                contentDescription = strings.displaySpecOpenBtn,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    IconButton(
                        onClick = { showJoinOrgDialog = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_join_org_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GroupAdd,
                            contentDescription = strings.orgJoinByInviteBtn,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(
                        onClick = { showCreateOrgDialog = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_create_org_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddBusiness,
                            contentDescription = strings.orgCreateNewBtn,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding(),
        ) {
            if (activeOrganizationState is UiState.Loading && activeOrg == null && memberships.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (spec.isTwoPane && activeOrg != null) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = spec.horizontalPadding, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.46f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OrgHeroAndSwitcherSection(
                            activeOrg = activeOrg,
                            memberships = memberships,
                            activeOrgRole = activeOrgRole,
                            isOwner = isOwner,
                            isMutating = isMutating,
                            onCopyInvite = { code ->
                                clipboard.setText(AnnotatedString(code))
                                scope.launch {
                                    snackbarHostState.showSnackbar(strings.orgInviteCopiedMsgFmt.format(code))
                                }
                            },
                            onOpenRotateInvite = { showRotateInviteDialog = true },
                            onSwitchOrg = onSwitchOrganization,
                            onOpenCreateOrg = { showCreateOrgDialog = true },
                            onOpenJoinOrg = { showJoinOrgDialog = true },
                        )
                        BuiltInRoleMatrixCard(activeRole = activeOrgRole)
                    }

                    LazyColumn(
                        modifier = Modifier
                            .weight(0.54f)
                            .fillMaxHeight()
                            .testTag("org_lazy_column"),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        item {
                            OrgMembersHeaderRow(
                                membersCount = members.size,
                                isOwner = isOwner,
                                isMutating = isMutating,
                                onAddMember = { showAddMemberDialog = true },
                            )
                        }
                        if (!isOwner) {
                            item { ReadOnlyNoticeBanner() }
                        }
                        items(members, key = { it.id }) { member ->
                            OrgMemberCard(
                                member = member,
                                isCurrentUser = member.userId == currentUserId || member.id == currentUserId,
                                canManage = isOwner,
                                onEdit = { editingMember = member },
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("org_lazy_column"),
                    contentPadding = PaddingValues(
                        horizontal = spec.horizontalPadding,
                        vertical = 14.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (activeOrg == null) {
                        item {
                            EmptyStateView(
                                title = strings.orgNoOrgTitle,
                                subtitle = strings.orgNoOrgSub,
                                actionLabel = strings.orgCreateNewBtn,
                                onAction = { showCreateOrgDialog = true },
                            )
                        }
                        item {
                            OutlinedButton(
                                onClick = { showJoinOrgDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("empty_join_org_button"),
                            ) {
                                Icon(Icons.Filled.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(strings.orgJoinByInviteBtn)
                            }
                        }
                        if (memberships.isNotEmpty()) {
                            item {
                                OrgSwitcherCard(
                                    memberships = memberships,
                                    activeOrgId = "",
                                    onSwitchOrg = onSwitchOrganization,
                                    onOpenCreateOrg = { showCreateOrgDialog = true },
                                    onOpenJoinOrg = { showJoinOrgDialog = true },
                                )
                            }
                        }
                    } else {
                        item {
                            OrgHeroAndSwitcherSection(
                                activeOrg = activeOrg,
                                memberships = memberships,
                                activeOrgRole = activeOrgRole,
                                isOwner = isOwner,
                                isMutating = isMutating,
                                onCopyInvite = { code ->
                                    clipboard.setText(AnnotatedString(code))
                                    scope.launch {
                                        snackbarHostState.showSnackbar(strings.orgInviteCopiedMsgFmt.format(code))
                                    }
                                },
                                onOpenRotateInvite = { showRotateInviteDialog = true },
                                onSwitchOrg = onSwitchOrganization,
                                onOpenCreateOrg = { showCreateOrgDialog = true },
                                onOpenJoinOrg = { showJoinOrgDialog = true },
                            )
                        }
                        item {
                            OrgMembersHeaderRow(
                                membersCount = members.size,
                                isOwner = isOwner,
                                isMutating = isMutating,
                                onAddMember = { showAddMemberDialog = true },
                            )
                        }
                        if (!isOwner) {
                            item { ReadOnlyNoticeBanner() }
                        }
                        items(members, key = { it.id }) { member ->
                            OrgMemberCard(
                                member = member,
                                isCurrentUser = member.userId == currentUserId || member.id == currentUserId,
                                canManage = isOwner,
                                onEdit = { editingMember = member },
                            )
                        }
                    }

                    item {
                        BuiltInRoleMatrixCard(activeRole = activeOrgRole)
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }

    if (showCreateOrgDialog) {
        CreateOrganizationDialog(
            onDismiss = { showCreateOrgDialog = false },
            onConfirm = { name, code, tier ->
                showCreateOrgDialog = false
                onCreateOrganization(name, code, tier)
            },
        )
    }

    if (showJoinOrgDialog) {
        JoinOrganizationDialog(
            onDismiss = { showJoinOrgDialog = false },
            onConfirm = { invite ->
                showJoinOrgDialog = false
                onJoinOrganizationByInvite(invite)
            },
        )
    }

    if (showRotateInviteDialog && activeOrg != null) {
        RotateInviteCodeDialog(
            orgName = activeOrg.name,
            onDismiss = { showRotateInviteDialog = false },
            onConfirm = { defaultRole ->
                showRotateInviteDialog = false
                onRotateInviteCode(activeOrg.id, defaultRole)
            },
        )
    }

    if (showAddMemberDialog && activeOrg != null) {
        AddOrgMemberDialog(
            orgName = activeOrg.name,
            onDismiss = { showAddMemberDialog = false },
            onConfirm = { memberUid, name, email, role, dept ->
                showAddMemberDialog = false
                onAddMember(activeOrg.id, memberUid, name, email, role, dept)
            },
        )
    }

    val memberToEdit = editingMember
    if (memberToEdit != null && activeOrg != null) {
        EditOrgMemberDialog(
            member = memberToEdit,
            canRemove = memberToEdit.userId != currentUserId && memberToEdit.id != currentUserId,
            onDismiss = { editingMember = null },
            onSave = { role, status, dept ->
                editingMember = null
                onUpdateMemberRoleAndStatus(activeOrg.id, memberToEdit.id, role, status, dept)
            },
            onRemove = {
                editingMember = null
                onRemoveMember(activeOrg.id, memberToEdit.id)
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrgHeroAndSwitcherSection(
    activeOrg: Organization,
    memberships: List<OrgMembershipSummary>,
    activeOrgRole: OrgRole,
    isOwner: Boolean,
    isMutating: Boolean,
    onCopyInvite: (String) -> Unit,
    onOpenRotateInvite: () -> Unit,
    onSwitchOrg: (String) -> Unit,
    onOpenCreateOrg: () -> Unit,
    onOpenJoinOrg: () -> Unit,
) {
    val strings = LocalStrings.current
    val planTier = activeOrg.parsedPlanTier
    val seatText = strings.orgSeatsCountFmt.format(activeOrg.memberCount.toInt(), planTier.seatLimit)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("active_org_hero_card"),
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
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Business,
                                    contentDescription = activeOrg.name,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = activeOrg.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${activeOrg.orgCode} · $seatText",
                                style = LabMonoTextStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    StatusPill(
                        label = strings.orgActiveBadge,
                        containerColor = LabSemanticColors.VerifiedGreenBg,
                        contentColor = LabSemanticColors.VerifiedGreen,
                        icon = Icons.Filled.CheckCircle,
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = strings.orgPlanLabel(planTier),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("org_active_role_badge"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = strings.orgCurrentRoleBadgeFmt.format(strings.orgRoleLabel(activeOrgRole)),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                if (activeOrg.inviteCode.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Key,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${strings.orgInviteCodePrefix}${activeOrg.inviteCode}",
                                    style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onCopyInvite(activeOrg.inviteCode) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("copy_invite_code_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = strings.orgCopyInviteCd,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                if (isOwner) {
                                    TextButton(
                                        onClick = onOpenRotateInvite,
                                        enabled = !isMutating,
                                        modifier = Modifier.testTag("rotate_invite_code_button"),
                                    ) {
                                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.orgRotateInviteBtn, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        OrgSwitcherCard(
            memberships = memberships,
            activeOrgId = activeOrg.id,
            onSwitchOrg = onSwitchOrg,
            onOpenCreateOrg = onOpenCreateOrg,
            onOpenJoinOrg = onOpenJoinOrg,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrgSwitcherCard(
    memberships: List<OrgMembershipSummary>,
    activeOrgId: String,
    onSwitchOrg: (String) -> Unit,
    onOpenCreateOrg: () -> Unit,
    onOpenJoinOrg: () -> Unit,
) {
    val strings = LocalStrings.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.SwapHoriz,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.orgSwitchLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onOpenJoinOrg,
                        modifier = Modifier.testTag("switcher_join_org_button"),
                    ) {
                        Text(strings.orgJoinByInviteBtn, style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(
                        onClick = onOpenCreateOrg,
                        modifier = Modifier.testTag("switcher_create_org_button"),
                    ) {
                        Text(strings.orgCreateNewBtn, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            if (memberships.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    memberships.forEach { membership ->
                        val selected = membership.orgId == activeOrgId
                        FilterChip(
                            selected = selected,
                            onClick = { if (!selected) onSwitchOrg(membership.orgId) },
                            label = {
                                Text(
                                    text = "${membership.orgName} (${strings.orgRoleLabel(membership.parsedRole)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            modifier = Modifier.testTag("switch_org_${membership.orgId}"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrgMembersHeaderRow(
    membersCount: Int,
    isOwner: Boolean,
    isMutating: Boolean,
    onAddMember: () -> Unit,
) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("org_members_section"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "${strings.orgMembersTitle} ($membersCount)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (isOwner) {
            Button(
                onClick = onAddMember,
                enabled = !isMutating,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("add_org_member_button"),
            ) {
                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.orgAddMemberBtn, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun ReadOnlyNoticeBanner() {
    val strings = LocalStrings.current
    Surface(
        color = LabSemanticColors.WarningAmberBg,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("org_readonly_notice"),
    ) {
        Text(
            text = strings.orgOwnerReadOnlyNotice,
            style = MaterialTheme.typography.bodySmall,
            color = LabSemanticColors.WarningAmber,
            modifier = Modifier.padding(12.dp),
        )
    }
}

@Composable
private fun OrgMemberCard(
    member: OrgMember,
    isCurrentUser: Boolean,
    canManage: Boolean,
    onEdit: () -> Unit,
) {
    val strings = LocalStrings.current
    val role = member.parsedRole
    val status = member.parsedStatus
    val (statusBg, statusFg) = when (status) {
        OrgMemberStatus.ACTIVE -> LabSemanticColors.VerifiedGreenBg to LabSemanticColors.VerifiedGreen
        OrgMemberStatus.INVITED -> LabSemanticColors.WarningAmberBg to LabSemanticColors.WarningAmber
        OrgMemberStatus.SUSPENDED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (isCurrentUser) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("org_member_card_${member.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = member.displayName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    StatusPill(
                        label = strings.orgMemberStatusLabel(status),
                        containerColor = statusBg,
                        contentColor = statusFg,
                    )
                }
                Text(
                    text = "${member.email.ifBlank { member.userId }} · ${member.department}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = strings.orgRoleLabel(role),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            if (canManage) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("edit_member_${member.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = strings.orgEditMemberTitleFmt.format(member.displayName),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuiltInRoleMatrixCard(activeRole: OrgRole) {
    val strings = LocalStrings.current
    var expandedRole by remember { mutableStateOf<OrgRole?>(activeRole) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("org_builtin_roles_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = strings.orgBuiltinRolesTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.orgBuiltinRolesSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            HorizontalDivider()

            OrgRole.entries.forEach { role ->
                val isCurrent = role == activeRole
                val isExpanded = expandedRole == role || isCurrent
                Surface(
                    color = if (isCurrent) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expandedRole = if (expandedRole == role) null else role
                        }
                        .testTag("builtin_role_row_${role.code}"),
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
                                text = strings.orgRoleLabel(role),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${role.permissions.size}/${OrgPermission.entries.size}",
                                style = LabMonoTextStyle,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (isExpanded) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                OrgPermission.entries.forEach { perm ->
                                    val granted = role.hasPermission(perm)
                                    Surface(
                                        color = if (granted) {
                                            LabSemanticColors.VerifiedGreenBg
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        },
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Text(
                                            text = (if (granted) "✓ " else "— ") + strings.orgPermissionLabel(perm),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (granted) {
                                                LabSemanticColors.VerifiedGreen
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                            },
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateOrganizationDialog(
    onDismiss: () -> Unit,
    onConfirm: (orgName: String, orgCode: String, planTier: OrgPlanTier) -> Unit,
) {
    val strings = LocalStrings.current
    var orgName by remember { mutableStateOf("") }
    var orgCode by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf(OrgPlanTier.PRO_GLP) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("create_org_dialog"),
        title = { Text(strings.orgCreateNewBtn) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = orgName,
                    onValueChange = { orgName = it },
                    label = { Text(strings.authOrgNameLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_org_name_input"),
                )
                OutlinedTextField(
                    value = orgCode,
                    onValueChange = { orgCode = it.uppercase() },
                    label = { Text(strings.authOrgCodeLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_org_code_input"),
                )
                Text(strings.authOrgPlanLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OrgPlanTier.entries.forEach { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = tier },
                            label = { Text(strings.orgPlanLabel(tier), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("plan_tier_${tier.code}"),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val resolvedName = orgName.trim()
                    val resolvedCode = OrgCodeHelper.normalizeOrgCode(orgCode.ifBlank { resolvedName.take(8) })
                    onConfirm(resolvedName, resolvedCode, selectedTier)
                },
                enabled = orgName.trim().length >= 2,
                modifier = Modifier.testTag("confirm_create_org_button"),
            ) {
                Text(strings.confirm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
private fun JoinOrganizationDialog(
    onDismiss: () -> Unit,
    onConfirm: (inviteCode: String) -> Unit,
) {
    val strings = LocalStrings.current
    var inviteCode by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("join_org_dialog"),
        title = { Text(strings.orgJoinByInviteBtn) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = inviteCode,
                    onValueChange = { inviteCode = it.uppercase() },
                    label = { Text(strings.authInviteCodeLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("join_org_code_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(inviteCode.trim().uppercase()) },
                enabled = inviteCode.trim().length >= 4,
                modifier = Modifier.testTag("confirm_join_org_button"),
            ) {
                Text(strings.confirm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RotateInviteCodeDialog(
    orgName: String,
    onDismiss: () -> Unit,
    onConfirm: (defaultRole: OrgRole) -> Unit,
) {
    val strings = LocalStrings.current
    var selectedRole by remember { mutableStateOf(OrgRole.RESEARCHER) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("rotate_invite_dialog"),
        title = { Text(strings.orgRotateInviteDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(orgName, style = MaterialTheme.typography.titleSmall)
                Text(strings.orgRotateDefaultRoleLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OrgRole.entries.filter { it != OrgRole.ORG_OWNER }.forEach { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = { Text(strings.orgRoleLabel(role), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("rotate_role_${role.code}"),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedRole) },
                modifier = Modifier.testTag("confirm_rotate_invite_button"),
            ) {
                Text(strings.confirm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddOrgMemberDialog(
    orgName: String,
    onDismiss: () -> Unit,
    onConfirm: (memberUid: String, displayName: String, email: String, role: OrgRole, dept: String) -> Unit,
) {
    val strings = LocalStrings.current
    var uidOrEmail by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var department by remember { mutableStateOf(strings.defaultDept) }
    var selectedRole by remember { mutableStateOf(OrgRole.RESEARCHER) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("add_member_dialog"),
        title = { Text("${strings.orgAddMemberTitle} ($orgName)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = uidOrEmail,
                    onValueChange = { uidOrEmail = it },
                    label = { Text(strings.orgMemberEmailOrUidLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_member_uid_input"),
                )
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text(strings.orgMemberNameLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_member_name_input"),
                )
                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text(strings.departmentLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_member_dept_input"),
                )
                Text(strings.orgMemberRoleLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OrgRole.entries.forEach { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = { Text(strings.orgRoleLabel(role), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("add_member_role_${role.code}"),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanInput = uidOrEmail.trim()
                    val isEmail = "@" in cleanInput
                    val resolvedUid = if (isEmail) {
                        "mbr_" + cleanInput.lowercase().replace(Regex("[^a-z0-9]"), "_").take(24)
                    } else {
                        cleanInput
                    }
                    onConfirm(
                        resolvedUid,
                        displayName.trim(),
                        if (isEmail) cleanInput else "",
                        selectedRole,
                        department.trim().ifBlank { strings.defaultDept },
                    )
                },
                enabled = uidOrEmail.trim().isNotBlank() && displayName.trim().isNotBlank(),
                modifier = Modifier.testTag("confirm_add_member_button"),
            ) {
                Text(strings.confirm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditOrgMemberDialog(
    member: OrgMember,
    canRemove: Boolean,
    onDismiss: () -> Unit,
    onSave: (role: OrgRole, status: OrgMemberStatus, department: String) -> Unit,
    onRemove: () -> Unit,
) {
    val strings = LocalStrings.current
    var selectedRole by remember(member) { mutableStateOf(member.parsedRole) }
    var selectedStatus by remember(member) { mutableStateOf(member.parsedStatus) }
    var department by remember(member) { mutableStateOf(member.department) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("edit_member_dialog"),
        title = { Text(strings.orgEditMemberTitleFmt.format(member.displayName)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text(strings.departmentLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_member_dept_input"),
                )
                Text(strings.orgMemberRoleLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OrgRole.entries.forEach { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = { Text(strings.orgRoleLabel(role), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("edit_member_role_${role.code}"),
                        )
                    }
                }

                Text(strings.orgMemberStatusLabelText, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OrgMemberStatus.entries.forEach { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { selectedStatus = status },
                            label = { Text(strings.orgMemberStatusLabel(status), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("edit_member_status_${status.code}"),
                        )
                    }
                }

                if (canRemove) {
                    HorizontalDivider()
                    TextButton(
                        onClick = onRemove,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("remove_member_button"),
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.orgRemoveMemberBtn)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedRole, selectedStatus, department.trim().ifBlank { member.department }) },
                modifier = Modifier.testTag("confirm_edit_member_button"),
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}
