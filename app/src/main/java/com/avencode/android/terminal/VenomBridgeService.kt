package com.avencode.android.terminal

import android.content.Context
import com.avencode.android.cloud.CloudServerConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BridgeServiceState(
    val serviceRunning: Boolean = false,
    val bridgeReachable: Boolean = false,
    val mode: String = "CLOUD_IDLE",
    val keepAlive24x7: Boolean = true,
    val restartCount: Int = 0,
    val hasRootfs: Boolean = true,
    val hasProot: Boolean = true,
    val hasNode: Boolean = true,
    val hasAgy: Boolean = true,
    val activePort: Int = 443,
    val lastStatusText: String = "Cloud backend not checked yet",
    val engineLogs: List<String> = emptyList()
)

/**
 * Pure Online Cloud Backend Status Facade.
 * Zero local server, zero PRoot, zero loopback ports.
 * Probes `GET <cloudUrl>/v1/health` via [CloudServerConfig].
 */
object VenomBridgeService {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow(BridgeServiceState())
    val state: StateFlow<BridgeServiceState> = _state.asStateFlow()

    fun activeBaseUrl(): String = CloudServerConfig.getBaseUrl()

    fun recordExternalLog(line: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val entry = "[$ts] $line"
        _state.update { st ->
            st.copy(engineLogs = (st.engineLogs + entry).takeLast(120))
        }
    }

    fun start(context: Context, keepAlive24x7: Boolean = true) {
        CloudServerConfig.init(context.applicationContext)
        probeNow("Checking Cloud Backend health...")
    }

    fun restart(context: Context, keepAlive24x7: Boolean = true) {
        CloudServerConfig.init(context.applicationContext)
        probeNow("Reconnecting to Cloud Backend...")
    }

    fun stop(context: Context) {
        _state.update {
            it.copy(
                serviceRunning = false,
                bridgeReachable = false,
                mode = "CLOUD_IDLE",
                lastStatusText = "Disconnected from Cloud Backend"
            )
        }
    }

    fun getSavedKeepAlive(context: Context): Boolean = true

    fun extractBundledBridgeScript(context: Context): File? = null

    private fun probeNow(startingText: String) {
        _state.update {
            it.copy(
                serviceRunning = true,
                mode = "CLOUD_CHECKING",
                lastStatusText = startingText
            )
        }
        scope.launch {
            val res = CloudServerConfig.checkHealth()
            if (res.ok) {
                val label = "Cloud Backend online (${res.serviceName}, up ${res.uptimeSec}s)"
                recordExternalLog(label)
                _state.update {
                    it.copy(
                        serviceRunning = true,
                        bridgeReachable = true,
                        mode = "CLOUD_ONLINE",
                        lastStatusText = label
                    )
                }
            } else {
                val msg = res.errorMessage.ifBlank { "Cloud Backend unreachable." }
                recordExternalLog("Health check failed: $msg")
                _state.update {
                    it.copy(
                        serviceRunning = true,
                        bridgeReachable = false,
                        mode = if (CloudServerConfig.isConfigured()) "CLOUD_OFFLINE" else "NOT_CONFIGURED",
                        lastStatusText = msg
                    )
                }
            }
        }
    }
}
