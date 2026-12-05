package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class OrgPermission {
    MANAGE_ORG,
    MANAGE_MEMBERS,
    MANAGE_STUDIES,
    WRITE_CLINICAL_DATA,
    ESIGN_APPROVE,
    VIEW_AUDIT,
    EXPORT_REPORTS,
}

enum class OrgRole(
    val code: String,
    val labelZh: String,
    val labelEn: String,
    val permissions: Set<OrgPermission>,
) {
    ORG_OWNER(
        code = "ORG_OWNER",
        labelZh = "组织管理员 (Owner)",
        labelEn = "Organization Owner",
        permissions = OrgPermission.entries.toSet(),
    ),
    STUDY_DIRECTOR(
        code = "STUDY_DIRECTOR",
        labelZh = "专题负责人 (SD)",
        labelEn = "Study Director",
        permissions = setOf(
            OrgPermission.MANAGE_STUDIES,
            OrgPermission.WRITE_CLINICAL_DATA,
            OrgPermission.ESIGN_APPROVE,
            OrgPermission.VIEW_AUDIT,
            OrgPermission.EXPORT_REPORTS,
        ),
    ),
    QA_AUDITOR(
        code = "QA_AUDITOR",
        labelZh = "QA 审计员",
        labelEn = "QA Auditor",
        permissions = setOf(
            OrgPermission.ESIGN_APPROVE,
            OrgPermission.VIEW_AUDIT,
            OrgPermission.EXPORT_REPORTS,
        ),
    ),
    RESEARCHER(
        code = "RESEARCHER",
        labelZh = "临床研究员",
        labelEn = "Clinical Researcher",
        permissions = setOf(
            OrgPermission.WRITE_CLINICAL_DATA,
            OrgPermission.VIEW_AUDIT,
            OrgPermission.EXPORT_REPORTS,
        ),
    ),
    VIVARIUM_TECH(
        code = "VIVARIUM_TECH",
        labelZh = "动物房技术员",
        labelEn = "Vivarium Tech",
        permissions = setOf(
            OrgPermission.WRITE_CLINICAL_DATA,
        ),
    ),
    VIEWER(
        code = "VIEWER",
        labelZh = "申办方只读访客",
        labelEn = "Sponsor Viewer",
        permissions = setOf(
            OrgPermission.VIEW_AUDIT,
        ),
    );

    fun hasPermission(permission: OrgPermission): Boolean = permission in permissions

    companion object {
        fun fromRaw(raw: String?): OrgRole =
            entries.firstOrNull { it.code.equals(raw?.trim(), ignoreCase = true) } ?: RESEARCHER
    }
}

enum class OrgPlanTier(
    val code: String,
    val labelZh: String,
    val labelEn: String,
    val seatLimit: Int,
) {
    STARTER("STARTER", "标准版 (Starter · 10席)", "Starter (10 seats)", 10),
    PRO_GLP("PRO_GLP", "GLP 合规专业版 (50席)", "GLP Pro (50 seats)", 50),
    ENTERPRISE("ENTERPRISE", "集团多中心企业版 (无限席)", "Enterprise (Unlimited)", 999);

    companion object {
        fun fromRaw(raw: String?): OrgPlanTier =
            entries.firstOrNull { it.code.equals(raw?.trim(), ignoreCase = true) } ?: PRO_GLP
    }
}

enum class OrgStatus(val code: String) {
    ACTIVE("ACTIVE"),
    SUSPENDED("SUSPENDED");

    companion object {
        fun fromRaw(raw: String?): OrgStatus =
            entries.firstOrNull { it.code.equals(raw?.trim(), ignoreCase = true) } ?: ACTIVE
    }
}

enum class OrgMemberStatus(
    val code: String,
    val labelZh: String,
    val labelEn: String,
) {
    ACTIVE("ACTIVE", "已激活", "Active"),
    INVITED("INVITED", "待接受", "Invited"),
    SUSPENDED("SUSPENDED", "已停用", "Suspended");

    companion object {
        fun fromRaw(raw: String?): OrgMemberStatus =
            entries.firstOrNull { it.code.equals(raw?.trim(), ignoreCase = true) } ?: ACTIVE
    }
}

@Keep
@IgnoreExtraProperties
data class Organization(
    @DocumentId val id: String = "",
    val orgCode: String = "",
    val name: String = "",
    val planTier: String = OrgPlanTier.PRO_GLP.code,
    val ownerUid: String = "",
    val ownerName: String = "",
    val inviteCode: String = "",
    val status: String = OrgStatus.ACTIVE.code,
    val memberCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedPlanTier: OrgPlanTier get() = OrgPlanTier.fromRaw(planTier)
    val parsedStatus: OrgStatus get() = OrgStatus.fromRaw(status)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "orgCode" to orgCode.trim().uppercase().take(24),
        "name" to name.trim().take(80),
        "planTier" to parsedPlanTier.code,
        "ownerUid" to ownerUid,
        "ownerName" to ownerName.trim().take(60).ifBlank { "Owner" },
        "inviteCode" to inviteCode.trim().uppercase().take(24),
        "status" to parsedStatus.code,
        "memberCount" to memberCount.coerceAtLeast(1L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class OrgMember(
    @DocumentId val id: String = "",
    val orgId: String = "",
    val orgName: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = OrgRole.RESEARCHER.code,
    val department: String = "",
    val status: String = OrgMemberStatus.ACTIVE.code,
    val invitedByUid: String = "",
    val inviteCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedRole: OrgRole get() = OrgRole.fromRaw(role)
    val parsedStatus: OrgMemberStatus get() = OrgMemberStatus.fromRaw(status)

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("orgId", orgId)
        put("orgName", orgName.trim().take(80))
        put("userId", userId)
        put("displayName", displayName.trim().take(60).ifBlank { "Member" })
        put("email", email.trim().take(120))
        put("role", parsedRole.code)
        put("department", department.trim().take(60).ifBlank { "Preclinical Lab" })
        put("status", parsedStatus.code)
        put("invitedByUid", invitedByUid)
        if (inviteCode.isNotBlank()) put("inviteCode", inviteCode.trim().uppercase().take(24))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class OrgMembershipSummary(
    @DocumentId val id: String = "",
    val orgId: String = "",
    val orgCode: String = "",
    val orgName: String = "",
    val planTier: String = OrgPlanTier.PRO_GLP.code,
    val role: String = OrgRole.RESEARCHER.code,
    val status: String = OrgMemberStatus.ACTIVE.code,
    val inviteCode: String = "",
    @ServerTimestamp val joinedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedRole: OrgRole get() = OrgRole.fromRaw(role)
    val parsedPlanTier: OrgPlanTier get() = OrgPlanTier.fromRaw(planTier)
    val parsedStatus: OrgMemberStatus get() = OrgMemberStatus.fromRaw(status)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "orgId" to orgId,
        "orgCode" to orgCode.trim().uppercase().take(24),
        "orgName" to orgName.trim().take(80),
        "planTier" to parsedPlanTier.code,
        "role" to parsedRole.code,
        "status" to parsedStatus.code,
        "inviteCode" to inviteCode.trim().uppercase().take(24),
        "joinedAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class OrgInvite(
    @DocumentId val id: String = "",
    val inviteCode: String = "",
    val orgId: String = "",
    val orgName: String = "",
    val orgCode: String = "",
    val planTier: String = OrgPlanTier.PRO_GLP.code,
    val defaultRole: String = OrgRole.RESEARCHER.code,
    val createdByUid: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedRole: OrgRole get() = OrgRole.fromRaw(defaultRole)
    val parsedPlanTier: OrgPlanTier get() = OrgPlanTier.fromRaw(planTier)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "inviteCode" to inviteCode.trim().uppercase().take(24),
        "orgId" to orgId,
        "orgName" to orgName.trim().take(80),
        "orgCode" to orgCode.trim().uppercase().take(24),
        "planTier" to parsedPlanTier.code,
        "defaultRole" to parsedRole.code,
        "createdByUid" to createdByUid,
        "active" to active,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

object OrgCodeHelper {
    fun generateInviteCode(orgCode: String): String {
        val prefix = orgCode.trim().uppercase().replace(Regex("[^A-Z0-9]"), "").take(6).ifBlank { "GLP" }
        val suffix = java.util.UUID.randomUUID().toString().replace("-", "").uppercase().take(6)
        return "$prefix-$suffix"
    }

    fun normalizeOrgCode(raw: String): String =
        raw.trim().uppercase().replace(Regex("[^A-Z0-9_-]"), "").take(20).ifBlank { "ORG-${System.currentTimeMillis() % 10000}" }
}
