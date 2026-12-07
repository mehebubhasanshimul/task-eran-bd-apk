package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CyberActionButton
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.PulseStatusChip
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.viewmodel.MainUiState

@Composable
fun ProfileScreen(
    uiState: MainUiState,
    onSignOut: () -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    val user = uiState.user
    val device = uiState.deviceInfo
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = strings.profileTitle,
            style = MaterialTheme.typography.titleLarge,
            color = appColors.textPrimary,
        )

        // Operator Identity Card
        CyberGlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowAccent = NeonCyan,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_cyber_avatar_1796322055888),
                    contentDescription = "Operator Avatar",
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .border(2.dp, NeonCyan, CircleShape),
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user?.fullName ?: "Operator",
                        style = MaterialTheme.typography.titleLarge,
                        color = appColors.textPrimary,
                        modifier = Modifier.testTag("profile_name_text"),
                    )
                    Text(
                        text = user?.email.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeonCyan,
                        modifier = Modifier.testTag("profile_email_text"),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    PulseStatusChip(
                        label = user?.role ?: "OPERATOR",
                        color = CyberEmerald,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = appColors.border)
            Spacer(modifier = Modifier.height(10.dp))

            TelemetryRow("Operator ID", user?.id?.take(18)?.plus("...") ?: "N/A")
            if (!user?.phone.isNullOrBlank()) {
                TelemetryRow("Phone", user?.phone.orEmpty())
            }
            TelemetryRow("Completed Missions", "${uiState.stats.completedCount}")
            TelemetryRow("Cyber Points", "${uiState.stats.points} PTS")
        }

        // Device Security Telemetry Card
        CyberGlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowAccent = CyberEmerald,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Devices,
                    contentDescription = null,
                    tint = CyberEmerald,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.profile_device_telemetry),
                    style = MaterialTheme.typography.titleMedium,
                    color = appColors.textPrimary,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Captured on authentication & verified by backend security.",
                style = MaterialTheme.typography.bodyMedium,
                color = appColors.textSecondary,
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (device != null) {
                TelemetryRow("Device Model", device.model)
                TelemetryRow("Brand / Maker", "${device.brand} / ${device.manufacturer}")
                TelemetryRow("Android OS", "Android ${device.androidVersion} (SDK ${device.sdkInt})")
                TelemetryRow("App Version", "v${device.appVersion}")
                TelemetryRow("Network", device.networkType)
            }
            TelemetryRow("Alert Channel", uiState.lastDeviceAlertStatus)
        }

        // Branding & Developer Credit Card
        CyberGlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowAccent = ElectricBlue,
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Code,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.brand_title),
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = NeonCyan,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            TelemetryRow("Platform", stringResource(R.string.brand_subtitle))
            TelemetryRow("Developer", stringResource(R.string.developer_credit))
            TelemetryRow("API Node", "task-eran-bd-backend.vercel.app")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CyberEmerald.copy(alpha = 0.08f))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = CyberEmerald,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "All Telegram alerts are dispatched server-side. Zero bot secrets stored on device.",
                    color = appColors.textSecondary,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                )
            }
        }

        // Settings entry (language + theme)
        CyberGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_settings_card"),
            glowAccent = NeonCyan,
            onClick = onNavigateToSettings,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = appColors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open settings",
                    tint = NeonCyan,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${strings.settingsLanguage} • ${strings.settingsTheme}",
                style = MaterialTheme.typography.bodyMedium,
                color = appColors.textSecondary,
            )
        }

        CyberActionButton(
            text = strings.profileSignOut,
            onClick = onSignOut,
            accentColor = CrimsonAlert,
            modifier = Modifier.fillMaxWidth(),
            testTag = "sign_out_button",
        )
    }
}

@Composable
private fun TelemetryRow(label: String, value: String) {
    val appColors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = appColors.textSecondary,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = appColors.textPrimary,
        )
    }
}
