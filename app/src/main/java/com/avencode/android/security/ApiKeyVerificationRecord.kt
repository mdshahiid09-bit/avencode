package com.avencode.android.security

import kotlinx.serialization.Serializable
import java.security.MessageDigest

/**
 * Non-secret verification receipt for an optional user-provided API key.
 * Never stores the raw key, only its SHA-256 fingerprint bound to providerId + baseUrl + modelId.
 */
@Serializable
data class ApiKeyVerificationRecord(
    val providerId: String = "",
    val baseUrl: String = "",
    val modelId: String = "",
    val keyFingerprint: String = "",
    val validated: Boolean = false,
    val validatedAt: Long = 0L,
    val lastFailureReason: String = ""
) {
    fun matches(
        providerId: String,
        baseUrl: String,
        modelId: String,
        rawKey: String
    ): Boolean {
        if (!validated || validatedAt <= 0L || keyFingerprint.isBlank()) return false
        val cleanedKey = rawKey.trim()
        if (cleanedKey.isEmpty()) return false
        val expectedFingerprint = ApiKeyFingerprinter.sha256Hex(cleanedKey)
        return this.providerId.equals(providerId.trim(), ignoreCase = true) &&
            this.baseUrl.trim().trimEnd('/').equals(baseUrl.trim().trimEnd('/'), ignoreCase = true) &&
            this.modelId.trim().equals(modelId.trim(), ignoreCase = true) &&
            this.keyFingerprint == expectedFingerprint
    }
}

object ApiKeyFingerprinter {
    fun sha256Hex(rawKey: String): String {
        val cleaned = rawKey.trim()
        if (cleaned.isEmpty()) return ""
        val digest = MessageDigest.getInstance("SHA-256").digest(cleaned.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
