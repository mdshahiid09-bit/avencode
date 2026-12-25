package com.avencode.android.terminal

import android.content.Context
import com.avencode.android.cloud.CloudServerConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

enum class LinuxEnvStatus {
    NOT_INSTALLED,
    DOWNLOADING,
    EXTRACTING,
    INSTALLED,
    ERROR
}

data class LinuxEnvState(
    val status: LinuxEnvStatus = LinuxEnvStatus.NOT_INSTALLED,
    val progressPercent: Int = 0,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val speedBytesPerSec: Long = 0L,
    val installedSizeBytes: Long = 0L,
    val prootAvailable: Boolean = true,
    val rootfsPath: String = "",
    val currentStage: String = "",
    val currentFileName: String = "",
    val sourceLabel: String = "24x7 Cloud HTTPS",
    val statusMessage: String = "Runs 24x7 online on your Cloud Server (zero phone storage used)"
)

/**
 * Pure Online Cloud Environment Manager.
 * Replaces the 400 MB local Linux RootFS download with instant Cloud Server HTTPS health status.
 */
object VenomLinuxEnvManager {
    private const val AUTH_VAULT_DIR_NAME = "agy_auth_vault"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(LinuxEnvState())
    val state: StateFlow<LinuxEnvState> = _state.asStateFlow()

    fun getRootfsDir(context: Context): File =
        File(context.applicationContext.filesDir.canonicalFile, "cloud_workspace")

    fun getAuthVaultDir(context: Context): File =
        File(context.applicationContext.filesDir.canonicalFile, AUTH_VAULT_DIR_NAME).apply { mkdirs() }

    fun ensureAuthVaultDirs(context: Context): File {
        val vault = getAuthVaultDir(context)
        listOf("config", "local_state", "antigravity", "agy").forEach { sub ->
            File(vault, sub).mkdirs()
        }
        return vault
    }

    fun migrateLegacyAuthToVault(context: Context) {
        ensureAuthVaultDirs(context)
    }

    fun softRepairIfPresent(context: Context): Boolean {
        CloudServerConfig.init(context.applicationContext)
        refreshState(context.applicationContext)
        return CloudServerConfig.isConfigured()
    }

    fun isInstalled(context: Context): Boolean {
        CloudServerConfig.init(context.applicationContext)
        return CloudServerConfig.state.value.online
    }

    fun findProotBinary(context: Context): File? = null
    fun findProotLoader(context: Context): File? = null
    fun ensureNetworkConfig(rootfs: File) {}

    fun refreshState(context: Context) {
        CloudServerConfig.init(context.applicationContext)
        val cloud = CloudServerConfig.state.value
        _state.value = when {
            cloud.online -> LinuxEnvState(
                status = LinuxEnvStatus.INSTALLED,
                progressPercent = 100,
                prootAvailable = true,
                rootfsPath = cloud.cloudUrl,
                currentStage = "Cloud Online",
                sourceLabel = "24x7 Cloud HTTPS",
                statusMessage = "Connected to ${cloud.cloudUrl} (${cloud.serviceName})"
            )
            cloud.isConfigured && cloud.lastError.isNotBlank() -> LinuxEnvState(
                status = LinuxEnvStatus.ERROR,
                progressPercent = 0,
                rootfsPath = cloud.cloudUrl,
                currentStage = "Cloud Offline",
                sourceLabel = "24x7 Cloud HTTPS",
                statusMessage = cloud.lastError
            )
            cloud.isConfigured -> LinuxEnvState(
                status = LinuxEnvStatus.NOT_INSTALLED,
                progressPercent = 0,
                rootfsPath = cloud.cloudUrl,
                currentStage = "Connecting to Cloud",
                sourceLabel = "24x7 Cloud HTTPS",
                statusMessage = "Tap Check Status to verify ${cloud.cloudUrl}/v1/health"
            )
            else -> LinuxEnvState(
                status = LinuxEnvStatus.NOT_INSTALLED,
                progressPercent = 0,
                currentStage = "Cloud Not Configured",
                sourceLabel = "24x7 Cloud HTTPS",
                statusMessage = "Enter your Cloud Server URL & Token to connect."
            )
        }
    }

    fun startInstall(
        context: Context,
        downloadUrl: String = "",
        expectedSha256: String = "",
        forceReinstall: Boolean = false
    ) {
        CloudServerConfig.init(context.applicationContext)
        scope.launch {
            CloudServerConfig.checkHealth()
            refreshState(context.applicationContext)
        }
    }

    fun cancelInstall(context: Context) {
        refreshState(context.applicationContext)
    }

    fun uninstall(context: Context) {
        CloudServerConfig.clearConfig(context.applicationContext)
        refreshState(context.applicationContext)
    }
}
