package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ads.BannerAd
import com.example.ui.components.AnimatedGradientText
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.PulseStatusChip
import com.example.ui.components.TypewriterCyberText
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CoolSlateText
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.viewmodel.MainUiState

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onRefresh: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    val animatedBalance by animateFloatAsState(
        targetValue = uiState.stats.balanceBdt.toFloat(),
        animationSpec = tween(durationMillis = 650),
        label = "balance_anim",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Top Cyber Brand Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                AnimatedGradientText(
                    text = stringResource(R.string.brand_title),
                    fontSizeSp = 19,
                )
                Spacer(modifier = Modifier.height(2.dp))
                TypewriterCyberText(
                    fullText = stringResource(R.string.brand_subtitle),
                    color = appColors.textSecondary,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                PulseStatusChip(
                    label = if (uiState.isRefreshing) "SYNCING" else "LIVE SYNC",
                    color = if (uiState.isRefreshing) AmberGlow else CyberEmerald,
                )
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("home_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh dashboard",
                        tint = NeonCyan,
                    )
                }
                IconButton(
                    onClick = onNavigateToSettings,
                    modifier = Modifier.testTag("home_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Open settings",
                        tint = NeonCyan,
                    )
                }
            }
        }

        // Hero Balance Banner Card with Generated Cyberpunk Art
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.65f), ElectricBlue.copy(alpha = 0.35f))),
                    shape = RoundedCornerShape(22.dp),
                ),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_cyber_hero_banner_1796322055875),
                contentDescription = "Cyberpunk dashboard banner",
                modifier = Modifier
                    .matchParentSize(),
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianVoid.copy(alpha = 0.55f),
                                ObsidianVoid.copy(alpha = 0.90f),
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.homeBalance,
                        color = NeonCyan,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.2.sp,
                    )
                    Text(
                        text = "OP: ${uiState.user?.fullName?.uppercase() ?: "OPERATOR"}",
                        color = IceWhite.copy(alpha = 0.85f),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                AnimatedGradientText(
                    text = "৳ ${"%.2f".format(animatedBalance)} BDT",
                    fontSizeSp = 30,
                    modifier = Modifier.testTag("home_balance_value"),
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MiniMetricTag(
                        label = "TODAY",
                        value = "+৳${"%.2f".format(uiState.stats.todayEarnedBdt)}",
                        color = CyberEmerald,
                        modifier = Modifier.weight(1f),
                    )
                    MiniMetricTag(
                        label = "WITHDRAWN",
                        value = "৳${"%.2f".format(uiState.stats.totalWithdrawnBdt)}",
                        color = NeonCyan,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Real-Time Stats Grid (Points, Completed, Pending)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatCyberTile(
                title = strings.homePoints,
                value = "${uiState.stats.points}",
                icon = Icons.Default.Stars,
                accent = NeonCyan,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_points_card"),
            )
            StatCyberTile(
                title = strings.homeCompleted,
                value = "${uiState.stats.completedCount}",
                icon = Icons.Default.CheckCircle,
                accent = CyberEmerald,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_completed_card"),
            )
            StatCyberTile(
                title = strings.homePending,
                value = "${uiState.stats.pendingCount}",
                icon = Icons.Default.HourglassTop,
                accent = AmberGlow,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_pending_card"),
            )
        }

        // Quick Actions Console
        Text(
            text = strings.homeQuickActions,
            color = appColors.textSecondary,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.2.sp,
        )

        CyberGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_start_tasks_card"),
            glowAccent = NeonCyan,
            onClick = onNavigateToTasks,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeonCyan.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Launch Verified Ads & Tasks",
                            style = MaterialTheme.typography.titleMedium,
                            color = appColors.textPrimary,
                        )
                        Text(
                            text = "${uiState.tasks.count { it.userStatus == "AVAILABLE" }} missions ready • Instant server credit",
                            style = MaterialTheme.typography.bodyMedium,
                            color = appColors.textSecondary,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Tasks",
                    tint = NeonCyan,
                )
            }
        }

        CyberGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_withdraw_card"),
            glowAccent = CyberEmerald,
            onClick = onNavigateToWallet,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CyberEmerald.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = CyberEmerald,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Withdraw via bKash / Nagad",
                            style = MaterialTheme.typography.titleMedium,
                            color = appColors.textPrimary,
                        )
                        Text(
                            text = "Manual backend dispatch with instant admin alert",
                            style = MaterialTheme.typography.bodyMedium,
                            color = appColors.textSecondary,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Wallet",
                    tint = CyberEmerald,
                )
            }
        }

        // Security & Developer Footer Card
        CyberGlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowAccent = ElectricBlue,
            contentPadding = PaddingValues(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = uiState.lastDeviceAlertStatus,
                    color = appColors.textSecondary,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "TASK EARNING BD • POWERED BY CYBER TEAM HELP • DEV: MEHEBUB HASAN SHIMUL",
                color = appColors.textSecondary.copy(alpha = 0.75f),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
            )
        }

        // AdMob banner (retries up to 3 times on slow networks before giving up).
        BannerAd(modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun MiniMetricTag(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianVoid.copy(alpha = 0.65f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = CoolSlateText,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
        )
        Text(
            text = value,
            color = color,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
        )
    }
}

@Composable
private fun StatCyberTile(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val appColors = LocalAppColors.current
    CyberGlassCard(
        modifier = modifier,
        glowAccent = accent,
        contentPadding = PaddingValues(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accent,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = appColors.textPrimary,
        )
        Text(
            text = title,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            color = appColors.textSecondary,
            maxLines = 1,
        )
    }
}
