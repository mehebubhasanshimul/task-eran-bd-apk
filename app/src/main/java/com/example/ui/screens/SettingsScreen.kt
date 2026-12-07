package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.components.CyberGlassCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.OrbitronFontFamily
import com.example.util.SettingsManager

/**
 * Settings: language (বাংলা / English) + theme (Dark কালো / Light সাদা).
 * Choices are persisted in SharedPreferences via SettingsManager and apply
 * immediately (language recomposes through LocalAppStrings, theme through
 * TaskEarningBDTheme's darkTheme flag).
 */
@Composable
fun SettingsScreen(
    language: String,
    isDarkTheme: Boolean,
    onLanguageChange: (String) -> Unit,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.settingsBack,
                    tint = NeonCyan,
                )
            }
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.titleLarge,
                color = appColors.textPrimary,
            )
        }

        // Language section
        CyberGlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowAccent = NeonCyan,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.settingsLanguage,
                    style = MaterialTheme.typography.titleMedium,
                    color = appColors.textPrimary,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SettingsOptionCard(
                    title = strings.settingsLanguageBn,
                    selected = language == SettingsManager.LANG_BN,
                    onClick = { onLanguageChange(SettingsManager.LANG_BN) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_lang_bn"),
                )
                SettingsOptionCard(
                    title = strings.settingsLanguageEn,
                    selected = language == SettingsManager.LANG_EN,
                    onClick = { onLanguageChange(SettingsManager.LANG_EN) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_lang_en"),
                )
            }
        }

        // Theme section
        CyberGlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowAccent = CyberEmerald,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null,
                    tint = CyberEmerald,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.settingsTheme,
                    style = MaterialTheme.typography.titleMedium,
                    color = appColors.textPrimary,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SettingsOptionCard(
                    title = strings.settingsDark,
                    icon = Icons.Default.DarkMode,
                    selected = isDarkTheme,
                    onClick = { onThemeChange(true) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_theme_dark"),
                )
                SettingsOptionCard(
                    title = strings.settingsLight,
                    icon = Icons.Default.LightMode,
                    selected = !isDarkTheme,
                    onClick = { onThemeChange(false) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_theme_light"),
                )
            }
        }

        // About section
        CyberGlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowAccent = NeonCyan,
        ) {
            Text(
                text = strings.settingsAbout,
                style = MaterialTheme.typography.titleMedium,
                color = appColors.textPrimary,
            )
            Spacer(modifier = Modifier.height(10.dp))
            SettingsInfoRow(strings.settingsVersion, "v${BuildConfig.VERSION_NAME}")
            SettingsInfoRow("Developer", "MEHEBUB HASAN SHIMUL")
            SettingsInfoRow("Platform", "CYBER TEAM HELP")
        }
    }
}

@Composable
private fun SettingsOptionCard(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val appColors = LocalAppColors.current
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        color = if (selected) NeonCyan.copy(alpha = 0.16f) else appColors.cardBottom,
        shape = shape,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) NeonCyan else appColors.border,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) NeonCyan else appColors.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = title,
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (selected) NeonCyan else appColors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "$title selected",
                    tint = NeonCyan,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun SettingsInfoRow(label: String, value: String) {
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
