package com.example.ui.i18n

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class AppThemeMode(val code: String) {
    SYSTEM("SYSTEM"),
    LIGHT("LIGHT"),
    DARK("DARK");

    companion object {
        fun fromCode(code: String?): AppThemeMode =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

enum class AppLanguage(val code: String, val nativeLabel: String) {
    ZH("zh", "中文"),
    EN("en", "English");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ZH
    }
}

enum class ViewportPreset(
    val code: String,
    val targetWidthDp: Int?,
    val targetHeightDp: Int?,
) {
    AUTO("AUTO", null, null),
    PHONE_COMPACT("PHONE_COMPACT", 360, 780),
    PHONE_LARGE("PHONE_LARGE", 430, 932),
    IPAD_PORTRAIT("IPAD_PORTRAIT", 768, 1024),
    IPAD_PRO_LANDSCAPE("IPAD_PRO_LANDSCAPE", 1194, 834),
    DESKTOP_WIDE("DESKTOP_WIDE", 1366, 900);

    companion object {
        fun fromCode(code: String?): ViewportPreset =
            entries.firstOrNull { it.code == code } ?: AUTO
    }
}

enum class ScreenOrientationMode(val code: String) {
    AUTO("AUTO"),
    PORTRAIT("PORTRAIT"),
    LANDSCAPE("LANDSCAPE");

    companion object {
        fun fromCode(code: String?): ScreenOrientationMode =
            entries.firstOrNull { it.code == code } ?: AUTO
    }
}

data class LocalRegisteredAccount(
    val userId: String,
    val username: String,
    val email: String,
    val displayName: String,
    val jobTitle: String,
    val department: String,
    val passwordSalt: String,
    val passwordHash: String,
    val defaultOrgName: String,
    val defaultOrgCode: String,
    val defaultPlanTier: String,
    val joinInviteCode: String,
    val createdAtEpochMs: Long,
)

class AppPreferences(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("preclin_lims_prefs", Context.MODE_PRIVATE)

    fun loadThemeMode(): AppThemeMode =
        AppThemeMode.fromCode(prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.code))

    fun saveThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.code).apply()
    }

    fun loadLanguage(): AppLanguage =
        AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.ZH.code))

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun loadViewportPreset(): ViewportPreset =
        ViewportPreset.fromCode(prefs.getString(KEY_VIEWPORT_PRESET, ViewportPreset.AUTO.code))

    fun saveViewportPreset(preset: ViewportPreset) {
        prefs.edit().putString(KEY_VIEWPORT_PRESET, preset.code).apply()
    }

    fun loadUiScale(): Float =
        prefs.getFloat(KEY_UI_SCALE, 1.0f).coerceIn(MIN_UI_SCALE, MAX_UI_SCALE)

    fun saveUiScale(scale: Float) {
        prefs.edit().putFloat(KEY_UI_SCALE, scale.coerceIn(MIN_UI_SCALE, MAX_UI_SCALE)).apply()
    }

    fun loadOrientationMode(): ScreenOrientationMode =
        ScreenOrientationMode.fromCode(prefs.getString(KEY_ORIENTATION_MODE, ScreenOrientationMode.AUTO.code))

    fun saveOrientationMode(mode: ScreenOrientationMode) {
        prefs.edit().putString(KEY_ORIENTATION_MODE, mode.code).apply()
    }

    fun loadLocalAccounts(): List<LocalRegisteredAccount> {
        val raw = prefs.getString(KEY_LOCAL_ACCOUNTS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val uid = obj.optString("userId")
                    val username = obj.optString("username")
                    if (uid.isBlank() || username.isBlank()) continue
                    add(
                        LocalRegisteredAccount(
                            userId = uid,
                            username = username,
                            email = obj.optString("email"),
                            displayName = obj.optString("displayName"),
                            jobTitle = obj.optString("jobTitle", "Study Director"),
                            department = obj.optString("department", "Preclinical Toxicology"),
                            passwordSalt = obj.optString("passwordSalt"),
                            passwordHash = obj.optString("passwordHash"),
                            defaultOrgName = obj.optString("defaultOrgName"),
                            defaultOrgCode = obj.optString("defaultOrgCode"),
                            defaultPlanTier = obj.optString("defaultPlanTier", "PRO_GLP"),
                            joinInviteCode = obj.optString("joinInviteCode"),
                            createdAtEpochMs = obj.optLong("createdAtEpochMs", 0L),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveLocalAccount(account: LocalRegisteredAccount) {
        val existing = loadLocalAccounts().filterNot {
            it.username.equals(account.username, ignoreCase = true) ||
                (account.email.isNotBlank() && it.email.equals(account.email, ignoreCase = true))
        }
        val updated = listOf(account) + existing
        val arr = JSONArray()
        updated.forEach { acc ->
            arr.put(
                JSONObject().apply {
                    put("userId", acc.userId)
                    put("username", acc.username)
                    put("email", acc.email)
                    put("displayName", acc.displayName)
                    put("jobTitle", acc.jobTitle)
                    put("department", acc.department)
                    put("passwordSalt", acc.passwordSalt)
                    put("passwordHash", acc.passwordHash)
                    put("defaultOrgName", acc.defaultOrgName)
                    put("defaultOrgCode", acc.defaultOrgCode)
                    put("defaultPlanTier", acc.defaultPlanTier)
                    put("joinInviteCode", acc.joinInviteCode)
                    put("createdAtEpochMs", acc.createdAtEpochMs)
                }
            )
        }
        prefs.edit().putString(KEY_LOCAL_ACCOUNTS, arr.toString()).apply()
    }

    fun nextLocalUserId(): String =
        "acct_${UUID.randomUUID().toString().replace("-", "").take(12)}"

    companion object {
        const val MIN_UI_SCALE = 0.75f
        const val MAX_UI_SCALE = 1.35f
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_VIEWPORT_PRESET = "viewport_preset"
        private const val KEY_UI_SCALE = "ui_scale"
        private const val KEY_ORIENTATION_MODE = "screen_orientation_mode"
        private const val KEY_LOCAL_ACCOUNTS = "local_commercial_accounts"
    }
}
