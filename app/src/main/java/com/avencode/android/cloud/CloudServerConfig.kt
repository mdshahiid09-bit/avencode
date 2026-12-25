package com.avencode.android.cloud

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.avencode.android.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class CloudServerState(
    val cloudUrl: String = "",
    val hasToken: Boolean = false,
    val online: Boolean = false,
    val checking: Boolean = false,
    val serviceName: String = "",
    val uptimeSec: Long = 0L,
    val lastCheckedMs: Long = 0L,
    val lastError: String = ""
) {
    val isConfigured: Boolean
        get() = cloudUrl.startsWith("https://", ignoreCase = true) ||
            cloudUrl.startsWith("http://", ignoreCase = true)
}

data class CloudHealthResult(
    val ok: Boolean,
    val serviceName: String = "",
    val uptimeSec: Long = 0L,
    val httpCode: Int = 0,
    val errorMessage: String = ""
)

/**
 * Encrypted 24x7 Cloud Backend configuration store.
 * Persists the HTTPS Cloud Server URL and permanent Bearer token in EncryptedSharedPreferences.
 * Zero local server or hardcoded loopback URLs.
 */
object CloudServerConfig {
    private const val ENC_PREFS_NAME = "avencode_cloud_config_enc"
    private const val FALLBACK_PREFS_NAME = "avencode_cloud_config_fb"
    private const val KEY_CLOUD_URL = "cloud_url"
    private const val KEY_CLOUD_TOKEN = "cloud_token"

    const val EXPECTED_SERVICE_NAME = "avencode-cloud-bridge"
    const val FRIENDLY_401_MESSAGE =
        "Cloud token mismatch. Update your Cloud Server Token in Settings."
    const val FRIENDLY_403_MESSAGE =
        "Access denied by Cloud Server. Verify your Cloud Server Token in Settings."

    @Volatile private var cachedUrl: String = normalizeCloudUrl(BuildConfig.DEFAULT_CLOUD_URL)
    @Volatile private var cachedToken: String = BuildConfig.DEFAULT_CLOUD_TOKEN.trim()
    @Volatile private var initialized: Boolean = false

    private val _state = MutableStateFlow(
        CloudServerState(
            cloudUrl = cachedUrl,
            hasToken = cachedToken.isNotBlank()
        )
    )
    val state: StateFlow<CloudServerState> = _state.asStateFlow()

    private val healthClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val prefs = getPrefs(context.applicationContext)
            val savedUrl = prefs.getString(KEY_CLOUD_URL, null).orEmpty()
            val savedToken = prefs.getString(KEY_CLOUD_TOKEN, null).orEmpty()
            cachedUrl = normalizeCloudUrl(savedUrl.ifBlank { BuildConfig.DEFAULT_CLOUD_URL })
            cachedToken = savedToken.ifBlank { BuildConfig.DEFAULT_CLOUD_TOKEN }.trim()
            _state.update {
                it.copy(
                    cloudUrl = cachedUrl,
                    hasToken = cachedToken.isNotBlank()
                )
            }
            initialized = true
        }
    }

    fun getBaseUrl(): String = cachedUrl

    fun getToken(): String = cachedToken

    fun isConfigured(): Boolean = cachedUrl.isNotBlank()

    fun normalizeCloudUrl(raw: String): String {
        var cleaned = raw.trim().trimEnd('/')
        if (cleaned.isEmpty()) return ""
        if (cleaned.endsWith("/v1")) {
            cleaned = cleaned.removeSuffix("/v1").trimEnd('/')
        }
        if (cleaned.endsWith("/v1/health")) {
            cleaned = cleaned.removeSuffix("/v1/health").trimEnd('/')
        }
        if (!cleaned.startsWith("https://", ignoreCase = true) &&
            !cleaned.startsWith("http://", ignoreCase = true)
        ) {
            cleaned = "https://$cleaned"
        }
        return cleaned
    }

    fun saveConfig(context: Context, rawUrl: String, rawToken: String) {
        val url = normalizeCloudUrl(rawUrl)
        val token = rawToken.trim()
        val prefs = getPrefs(context.applicationContext)
        prefs.edit()
            .putString(KEY_CLOUD_URL, url)
            .putString(KEY_CLOUD_TOKEN, token)
            .apply()
        cachedUrl = url
        cachedToken = token
        initialized = true
        _state.update {
            it.copy(
                cloudUrl = url,
                hasToken = token.isNotBlank(),
                lastError = ""
            )
        }
    }

    fun clearConfig(context: Context) {
        getPrefs(context.applicationContext).edit().clear().apply()
        cachedUrl = ""
        cachedToken = ""
        _state.value = CloudServerState()
    }

    fun attachAuthHeader(builder: Request.Builder): Request.Builder {
        val token = cachedToken
        if (token.isNotBlank()) {
            builder.header("Authorization", "Bearer $token")
        }
        return builder
    }

    /**
     * OkHttp interceptor that automatically injects `Authorization: Bearer <token>`
     * on every authenticated `/v1/*` call except unauthenticated `GET /v1/health`.
     */
    fun cloudAuthInterceptor(): Interceptor = Interceptor { chain ->
        val original = chain.request()
        val path = original.url.encodedPath
        if (path == "/v1/health" || path == "/health") {
            return@Interceptor chain.proceed(original)
        }
        val token = cachedToken
        if (token.isBlank() || original.header("Authorization") != null) {
            return@Interceptor chain.proceed(original)
        }
        val authed = original.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        chain.proceed(authed)
    }

    /**
     * Unauthenticated `GET /v1/health` probe for instant startup check and Render keep-alive.
     */
    suspend fun checkHealth(overrideUrl: String? = null): CloudHealthResult =
        withContext(Dispatchers.IO) {
            val base = normalizeCloudUrl(overrideUrl ?: cachedUrl)
            if (base.isBlank()) {
                val res = CloudHealthResult(
                    ok = false,
                    errorMessage = "Cloud Server URL is not configured yet."
                )
                _state.update {
                    it.copy(
                        online = false,
                        checking = false,
                        lastCheckedMs = System.currentTimeMillis(),
                        lastError = res.errorMessage
                    )
                }
                return@withContext res
            }

            _state.update { it.copy(checking = true, lastError = "") }

            val result = runCatching {
                val req = Request.Builder()
                    .url("$base/v1/health")
                    .get()
                    .addHeader("Accept", "application/json")
                    .build()
                healthClient.newCall(req).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        return@use CloudHealthResult(
                            ok = false,
                            httpCode = resp.code,
                            errorMessage = friendlyErrorMessage(resp.code, raw)
                        )
                    }
                    val obj = runCatching { JSONObject(raw) }.getOrNull()
                    val okFlag = obj?.optBoolean("ok", false) ?: false
                    val service = obj?.optString("service").orEmpty()
                    val uptime = obj?.optLong("uptimeSec", 0L) ?: 0L
                    if (!okFlag && service.isBlank()) {
                        CloudHealthResult(
                            ok = false,
                            httpCode = resp.code,
                            errorMessage = "Server responded, but is not a valid AVENCODE Cloud Bridge."
                        )
                    } else {
                        CloudHealthResult(
                            ok = true,
                            serviceName = service.ifBlank { EXPECTED_SERVICE_NAME },
                            uptimeSec = uptime,
                            httpCode = resp.code
                        )
                    }
                }
            }.getOrElse { err ->
                CloudHealthResult(
                    ok = false,
                    errorMessage = err.message?.takeIf { it.isNotBlank() }
                        ?: "Could not reach Cloud Server. Check URL and internet."
                )
            }

            _state.update {
                it.copy(
                    online = result.ok,
                    checking = false,
                    serviceName = if (result.ok) result.serviceName else it.serviceName,
                    uptimeSec = result.uptimeSec,
                    lastCheckedMs = System.currentTimeMillis(),
                    lastError = if (result.ok) "" else result.errorMessage
                )
            }
            result
        }

    /**
     * Converts raw HTTP status codes and JSON error blobs into crisp, human-readable messages.
     * Never exposes raw JSON like `{"ok":false,"error":{"message":"Unauthorized"}}` in UI.
     */
    fun friendlyErrorMessage(httpCode: Int, rawBody: String = ""): String {
        if (httpCode == 401) return FRIENDLY_401_MESSAGE
        if (httpCode == 403) return FRIENDLY_403_MESSAGE
        val trimmed = rawBody.trim()
        if (trimmed.contains("\"Unauthorized\"", ignoreCase = true) && httpCode in listOf(0, 401)) {
            return FRIENDLY_401_MESSAGE
        }
        if (trimmed.startsWith("{")) {
            val extracted = runCatching {
                val obj = JSONObject(trimmed)
                obj.optJSONObject("error")?.optString("message").orEmpty()
                    .ifBlank { obj.optString("message") }
                    .ifBlank { obj.optString("error") }
            }.getOrDefault("")
            if (extracted.equals("Unauthorized", ignoreCase = true)) {
                return FRIENDLY_401_MESSAGE
            }
            if (extracted.isNotBlank() && !extracted.startsWith("{")) {
                return extracted
            }
        }
        return when {
            httpCode == 404 -> "Cloud endpoint not found (HTTP 404). Verify your Cloud Server URL."
            httpCode >= 500 -> "Cloud Server error (HTTP $httpCode). Service may be waking up — retry shortly."
            httpCode > 0 -> "Cloud Server returned HTTP $httpCode."
            trimmed.isNotBlank() && !trimmed.startsWith("{") -> trimmed.take(180)
            else -> "Cloud Server request failed. Check connection and retry."
        }
    }

    fun isUnauthorizedError(message: String?): Boolean {
        if (message.isNullOrBlank()) return false
        val low = message.lowercase()
        return low.contains("token mismatch") ||
            low.contains("unauthorized") ||
            low.contains("http 401") ||
            low.contains("401")
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return runCatching {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                ENC_PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }.getOrElse {
            context.getSharedPreferences(FALLBACK_PREFS_NAME, Context.MODE_PRIVATE)
        }
    }
}
