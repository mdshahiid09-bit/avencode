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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avencode.android.R
import com.avencode.android.cloud.CloudServerState
import com.avencode.android.ui.theme.VenomColors

/**
 * Instant 24x7 Cloud Backend connection screen.
 * Checks `GET <cloudUrl>/v1/health` — zero 400 MB downloads, zero local server.
 */
@Composable
fun AvencodeSetupScreen(
    cloudState: CloudServerState,
    initialToken: String,
    onTestAndSave: (url: String, token: String) -> Unit,
    onOpenSettings: () -> Unit,
    onContinueToStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    var urlInput by remember(cloudState.cloudUrl) { mutableStateOf(cloudState.cloudUrl) }
    var tokenInput by remember { mutableStateOf(initialToken) }
    var showToken by remember { mutableStateOf(false) }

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
                    tint = Color.Unspecified,
                    modifier = Modifier.size(60.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Connect Cloud Server",
                style = MaterialTheme.typography.headlineMedium,
                color = textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "100% online HTTPS backend. Zero local server and zero 400 MB downloads on your phone.",
                style = MaterialTheme.typography.bodyMedium,
                color = textSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(cardBg)
                    .border(1.dp, border, RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live Cloud status pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when {
                                cloudState.online -> VenomColors.EmeraldAccent.copy(alpha = 0.14f)
                                cloudState.lastError.isNotBlank() -> VenomColors.CrimsonAccent.copy(alpha = 0.14f)
                                else -> VenomColors.GlassFillStrong
                            }
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (cloudState.checking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = accent
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        cloudState.online -> VenomColors.EmeraldAccent
                                        cloudState.lastError.isNotBlank() -> VenomColors.CrimsonAccent
                                        else -> textSecondary
                                    }
                                )
                        )
                    }
                    Text(
                        text = when {
                            cloudState.checking -> "Checking /v1/health..."
                            cloudState.online -> "Online: ${cloudState.serviceName.ifBlank { "avencode-cloud-bridge" }} (${cloudState.uptimeSec}s uptime)"
                            cloudState.lastError.isNotBlank() -> cloudState.lastError
                            else -> "Enter your Cloud Server URL and secret token"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = when {
                            cloudState.online -> VenomColors.EmeraldAccent
                            cloudState.lastError.isNotBlank() -> VenomColors.CrimsonAccent
                            else -> textSecondary
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Cloud Server URL") },
                    placeholder = { Text("https://avencode-cloud-bridge.onrender.com") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = VenomColors.GlassFillStrong,
                        unfocusedContainerColor = VenomColors.GlassFillStrong,
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedBorderColor = accent,
                        unfocusedBorderColor = border,
                        focusedLabelColor = accent,
                        unfocusedLabelColor = textSecondary,
                        cursorColor = accent
                    )
                )

                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it },
                    label = { Text("Secret Bearer Token") },
                    placeholder = { Text("AVENCODE_CLOUD_TOKEN") },
                    singleLine = true,
                    visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { showToken = !showToken }) {
                            Text(if (showToken) "Hide" else "Show", color = accent)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = VenomColors.GlassFillStrong,
                        unfocusedContainerColor = VenomColors.GlassFillStrong,
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedBorderColor = accent,
                        unfocusedBorderColor = border,
                        focusedLabelColor = accent,
                        unfocusedLabelColor = textSecondary,
                        cursorColor = accent
                    )
                )

                Button(
                    onClick = { onTestAndSave(urlInput.trim(), tokenInput.trim()) },
                    enabled = !cloudState.checking && urlInput.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primary,
                        contentColor = VenomColors.onAccent(primary)
                    )
                ) {
                    Text(
                        text = if (cloudState.checking) "Testing Connection..." else "Test & Save",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (cloudState.online) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onContinueToStudio,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = VenomColors.onAccent(accent)
                    )
                ) {
                    Text("Continue to Google Sign-In", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
