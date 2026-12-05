package com.example.data.model

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class ESignSubmissionMetadata(
    val signedByUsername: String = "",
    val signatureMeaning: String = "",
    val reason: String = "",
) {
    val isSigned: Boolean
        get() = signedByUsername.isNotBlank() || signatureMeaning.isNotBlank()
}

enum class ESignErrorCode {
    EMPTY_USERNAME,
    USERNAME_MISMATCH,
    EMPTY_PASSWORD,
    PASSWORD_TOO_SHORT,
    CONFIRM_PASSWORD_MISMATCH,
    WRONG_PASSWORD,
    CREDENTIAL_NOT_ENROLLED,
    ENROLL_FAILED,
}

sealed interface ESignVerifyResult {
    data class Verified(val verifiedUsername: String) : ESignVerifyResult
    data class Failed(val errorCode: ESignErrorCode) : ESignVerifyResult
}

object GlpESignCredentialHelper {
    private const val PBKDF2_ITERATIONS = 12_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16
    private val secureRandom = SecureRandom()

    fun generateSaltHex(): String {
        val bytes = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(bytes)
        return bytes.toHex()
    }

    fun hashPassword(password: String, saltHex: String): String {
        val cleanSalt = saltHex.trim()
        val pbkdf2 = runCatching {
            val spec = PBEKeySpec(
                password.toCharArray(),
                cleanSalt.toByteArray(Charsets.UTF_8),
                PBKDF2_ITERATIONS,
                KEY_LENGTH_BITS,
            )
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded.toHex()
        }.getOrNull()
        if (!pbkdf2.isNullOrBlank()) return pbkdf2

        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$cleanSalt:$password".toByteArray(Charsets.UTF_8))
        return digest.toHex()
    }

    fun verifyPassword(password: String, saltHex: String, expectedHashHex: String): Boolean {
        if (password.isEmpty() || saltHex.isBlank() || expectedHashHex.isBlank()) return false
        val actualHash = hashPassword(password, saltHex).lowercase()
        val expectedNormalized = expectedHashHex.trim().lowercase()
        return MessageDigest.isEqual(
            actualHash.toByteArray(Charsets.UTF_8),
            expectedNormalized.toByteArray(Charsets.UTF_8),
        )
    }

    fun allowedUsernames(
        profile: LabProfile?,
        authDisplayName: String,
        authEmail: String,
        currentUserId: String,
        isDemoMode: Boolean,
    ): Set<String> = buildSet {
        fun addCandidate(raw: String?) {
            val trimmed = raw?.trim()?.lowercase().orEmpty()
            if (trimmed.isNotEmpty()) add(trimmed)
        }
        addCandidate(profile?.localUsername)
        addCandidate(profile?.email)
        addCandidate(profile?.email?.substringBefore('@')?.takeIf { it.isNotBlank() && profile.email.contains('@') })
        addCandidate(profile?.displayName)
        addCandidate(authEmail)
        addCandidate(authEmail.substringBefore('@').takeIf { it.isNotBlank() && authEmail.contains('@') })
        addCandidate(authDisplayName)
        addCandidate(currentUserId)
        if (isDemoMode || currentUserId == "demo_local_user") {
            add("demo")
        }
    }

    fun matchesOperatorUsername(
        inputUsername: String,
        profile: LabProfile?,
        authDisplayName: String,
        authEmail: String,
        currentUserId: String,
        isDemoMode: Boolean,
    ): Boolean {
        val clean = inputUsername.trim().lowercase()
        if (clean.isEmpty()) return false
        return clean in allowedUsernames(
            profile = profile,
            authDisplayName = authDisplayName,
            authEmail = authEmail,
            currentUserId = currentUserId,
            isDemoMode = isDemoMode,
        )
    }

    fun primaryUsernameHint(
        profile: LabProfile?,
        authDisplayName: String,
        authEmail: String,
        currentUserId: String,
        isDemoMode: Boolean,
    ): String {
        profile?.localUsername?.takeIf { it.isNotBlank() }?.let { return it }
        if (currentUserId == "demo_local_user" || (isDemoMode && profile?.email?.contains("demo") == true)) return "demo"
        return profile?.email?.takeIf { it.isNotBlank() }
            ?: authEmail.takeIf { it.isNotBlank() }
            ?: profile?.displayName?.takeIf { it.isNotBlank() }
            ?: authDisplayName.takeIf { it.isNotBlank() }
            ?: if (isDemoMode) "demo" else currentUserId
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
