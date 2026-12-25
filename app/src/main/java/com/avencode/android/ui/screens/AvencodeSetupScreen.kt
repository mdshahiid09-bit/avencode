package com.avencode.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avencode.android.R
import com.avencode.android.terminal.LinuxEnvState
import com.avencode.android.terminal.LinuxEnvStatus
import com.avencode.android.terminal.TerminalFormatters
import com.avencode.android.ui.theme.VenomColors

/**
 * Real onboarding and ARM64 Linux PRoot + Antigravity CLI (~400 MB) Installer screen.
 * Displays strictly real download/extract telemetry from [VenomLinuxEnvManager] —
 * zero simulated progress bars or fake stubs.
 */
@Composable
fun AvencodeSetupScreen(
    linuxState: LinuxEnvState,
    onInstallClick: () -> Unit,
    onSoftRepairClick: () -> Unit,
    onCancelClick: () -> Unit,
    onContinueToStudio: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgTop = VenomColors.DeepSpace
    val cardBg = VenomColors.MidnightSurface
    val border = VenomColors.GlassBorderSubtle
    val primary = VenomColors.VioletAccent
    val accent = VenomColors.CyanAccent
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    CompositionLocalProvider(LocalContentColor provides textPrimary) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(bgTop, VenomColors.GlassFill.copy(alpha = 0.96f), bgTop)
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AVENCODE",
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                    color = accent
                )
                TextButton(onClick = onOpenSettings) {
                    Text("Settings", color = textSecondary)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(cardBg)
                    .border(1.5.dp, primary.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_avencode_logo),
                    contentDescription = "AVENCODE",
                    tint = androidx.compose.ui.graphics.Color.Unspecified,
                    modifier = Modifier.size(60.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Built-In Linux Coding Studio",
                style = MaterialTheme.typography.headlineMedium,
                color = textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Runs the real ARM64 Debian Bookworm Linux engine with Node 22, Python 3, Git, ripgrep, and Antigravity CLI (agy) inside PRoot. Zero Termux required.",
                style = MaterialTheme.typography.bodyMedium,
                color = textSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Real telemetry card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(cardBg)
                    .border(1.dp, border, RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = linuxState.currentStage.ifBlank {
                            when (linuxState.status) {
                                LinuxEnvStatus.NOT_INSTALLED -> "Ready to install"
                                LinuxEnvStatus.DOWNLOADING -> "Downloading Linux RootFS"
                                LinuxEnvStatus.EXTRACTING -> "Extracting POSIX RootFS"
                                LinuxEnvStatus.INSTALLED -> "Environment ready"
                                LinuxEnvStatus.ERROR -> "Install error"
                            }
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = when (linuxState.status) {
                            LinuxEnvStatus.INSTALLED -> VenomColors.EmeraldAccent
                            LinuxEnvStatus.ERROR -> VenomColors.CrimsonAccent
                            else -> textPrimary
                        }
                    )
                    Text(
                        text = "${linuxState.progressPercent}%",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace),
                        color = accent
                    )
                }

                if (linuxState.status == LinuxEnvStatus.DOWNLOADING || linuxState.status == LinuxEnvStatus.EXTRACTING) {
                    if (linuxState.status == LinuxEnvStatus.EXTRACTING && linuxState.progressPercent >= 99) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = accent,
                            trackColor = VenomColors.GlassFillStrong
                        )
                    } else {
                        LinearProgressIndicator(
                            progress = { (linuxState.progressPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = primary,
                            trackColor = VenomColors.GlassFillStrong
                        )
                    }
                }

                Text(
                    text = linuxState.statusMessage,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                    color = textSecondary
                )

                TelemetryRow("Archive", linuxState.currentFileName.ifBlank { "venom-linux-arm64.tar.gz" })
                if (linuxState.sourceLabel.isNotBlank()) {
                    TelemetryRow("Mirror", linuxState.sourceLabel)
                }
                if (linuxState.downloadedBytes > 0L) {
                    val totalText = if (linuxState.totalBytes > 0L) {
                        " / ${TerminalFormatters.formatBytes(linuxState.totalBytes)}"
                    } else ""
                    TelemetryRow("Transfer", "${TerminalFormatters.formatBytes(linuxState.downloadedBytes)}$totalText")
                }
                if (linuxState.speedBytesPerSec > 0L) {
                    TelemetryRow("Speed", "${TerminalFormatters.formatBytes(linuxState.speedBytesPerSec)}/s")
                }
                if (linuxState.installedSizeBytes > 0L) {
                    TelemetryRow("Disk Used", TerminalFormatters.formatBytes(linuxState.installedSizeBytes))
                }
                TelemetryRow(
                    "PRoot Binary",
                    if (linuxState.prootAvailable) "Bundled (arm64-v8a)" else "Not bundled in APK"
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            when (linuxState.status) {
                LinuxEnvStatus.DOWNLOADING, LinuxEnvStatus.EXTRACTING -> {
                    OutlinedButton(
                        onClick = onCancelClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Cancel Installation", color = textPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
                LinuxEnvStatus.INSTALLED -> {
                    Button(
                        onClick = onContinueToStudio,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primary,
                            contentColor = VenomColors.onAccent(primary)
                        )
                    ) {
                        Text("Open AVENCODE Studio", fontWeight = FontWeight.Bold)
                    }
                }
                else -> {
                    Button(
                        onClick = onInstallClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primary,
                            contentColor = VenomColors.onAccent(primary)
                        )
                    ) {
                        Text(
                            if (linuxState.status == LinuxEnvStatus.ERROR) "Retry Download & Install (~400 MB)"
                            else "Download & Install Linux Engine (~400 MB)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onSoftRepairClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Soft-Repair Existing RootFS (Zero Redownload)", color = textPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onContinueToStudio) {
                Text(
                    text = "Enter Studio Workspace Now",
                    color = textSecondary
                )
            }
        }
    }
}

@Composable
private fun TelemetryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
