package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ads.AdConfig
import com.example.data.model.TaskDto
import com.example.ui.components.CyberActionButton
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.PulseStatusChip
import com.example.ui.components.TaskProgressRing
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.viewmodel.ActiveTaskRun
import com.example.ui.viewmodel.MainUiState

@Composable
fun TasksScreen(
    uiState: MainUiState,
    onRefresh: () -> Unit,
    onStartTask: (TaskDto) -> Unit,
    onCompleteActiveTask: () -> Unit,
    onCancelActiveTask: () -> Unit,
    onWatchRewardedAd: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = strings.tasksTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = appColors.textPrimary,
                    )
                    Text(
                        text = "Server-verified ad streams & cyber missions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = appColors.textSecondary,
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("tasks_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh tasks",
                        tint = NeonCyan,
                    )
                }
            }
        }

        // Watch Ad & Earn — rewarded AdMob ad, server-credited (fixed ৳1.00 + 10 PTS).
        item {
            CyberGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rewarded_ad_card"),
                glowAccent = CyberEmerald,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CyberEmerald.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoLibrary,
                            contentDescription = null,
                            tint = CyberEmerald,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.tasksRewardedTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = appColors.textPrimary,
                        )
                        Text(
                            text = "অ্যাড দেখুন, +৳${"%.2f".format(AdConfig.REWARDED_AD_BDT)} BDT ও +${AdConfig.REWARDED_AD_POINTS} PTS জমা হবে",
                            style = MaterialTheme.typography.bodyMedium,
                            color = appColors.textSecondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                CyberActionButton(
                    text = "WATCH AD & EARN ৳${"%.2f".format(AdConfig.REWARDED_AD_BDT)}",
                    onClick = onWatchRewardedAd,
                    isLoading = uiState.isRewardedAdBusy,
                    accentColor = CyberEmerald,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "watch_rewarded_ad_button",
                )
            }
        }

        // Active Ad / Task Verification Console
        item {
            AnimatedVisibility(
                visible = uiState.activeTaskRun != null,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                uiState.activeTaskRun?.let { active ->
                    ActiveMissionConsole(
                        active = active,
                        onClaim = onCompleteActiveTask,
                        onDismiss = onCancelActiveTask,
                    )
                }
            }
        }

        if (uiState.tasks.isEmpty()) {
            item {
                CyberGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    glowAccent = ElectricBlue,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assignment,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(44.dp),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.tasks_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = appColors.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        CyberActionButton(
                            text = "SYNC MISSIONS",
                            onClick = onRefresh,
                            isLoading = uiState.isRefreshing,
                            testTag = "tasks_empty_refresh_button",
                        )
                    }
                }
            }
        } else {
            items(uiState.tasks, key = { it.id }) { task ->
                TaskMissionCard(
                    task = task,
                    isStarting = uiState.startingTaskId == task.id,
                    hasActiveRun = uiState.activeTaskRun != null,
                    onStart = { onStartTask(task) },
                )
            }
        }
    }
}

@Composable
private fun ActiveMissionConsole(
    active: ActiveTaskRun,
    onClaim: () -> Unit,
    onDismiss: () -> Unit,
) {
    val appColors = LocalAppColors.current
    CyberGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_task_console"),
        glowAccent = if (active.readyToClaim) CyberEmerald else NeonCyan,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PulseStatusChip(
                label = if (active.readyToClaim) "READY TO VERIFY" else "STREAMING TELEMETRY",
                color = if (active.readyToClaim) CyberEmerald else NeonCyan,
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close timer console",
                    tint = appColors.textSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TaskProgressRing(
                progress = active.progress,
                secondsRemaining = active.remainingSeconds,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = active.task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = appColors.textPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (active.readyToClaim) {
                        "Timer verified. Tap below to credit +৳${"%.2f".format(active.task.rewardBdt)} BDT & +${active.task.rewardPoints} PTS."
                    } else {
                        "Keep mission open for ${active.remainingSeconds}s while server validates your session."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = appColors.textSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = { active.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = if (active.readyToClaim) CyberEmerald else NeonCyan,
            trackColor = appColors.background,
        )

        Spacer(modifier = Modifier.height(14.dp))

        CyberActionButton(
            text = if (active.readyToClaim) {
                stringResource(R.string.tasks_claim_action)
            } else {
                "VERIFYING (${active.remainingSeconds}s)"
            },
            onClick = onClaim,
            enabled = active.readyToClaim,
            isLoading = active.isVerifying,
            accentColor = if (active.readyToClaim) CyberEmerald else NeonCyan,
            modifier = Modifier.fillMaxWidth(),
            testTag = "claim_task_button",
        )
    }
}

@Composable
private fun TaskMissionCard(
    task: TaskDto,
    isStarting: Boolean,
    hasActiveRun: Boolean,
    onStart: () -> Unit,
) {
    val appColors = LocalAppColors.current
    val typeIcon = when (task.type) {
        "VIDEO_AD" -> Icons.Default.VideoLibrary
        "DAILY_CHECKIN" -> Icons.Default.CheckCircle
        "CYBER_SURVEY" -> Icons.Default.Quiz
        else -> Icons.Default.PlayArrow
    }

    val statusColor = when (task.userStatus) {
        "AVAILABLE" -> CyberEmerald
        "IN_PROGRESS" -> NeonCyan
        else -> AmberGlow
    }

    val isAvailable = task.userStatus == "AVAILABLE" || task.userStatus == "IN_PROGRESS"

    CyberGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_card_${task.id}"),
        glowAccent = if (isAvailable) NeonCyan else appColors.border,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NeonCyan.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = typeIcon,
                        contentDescription = task.type,
                        tint = NeonCyan,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = task.type.replace("_", " "),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = appColors.textPrimary,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(statusColor.copy(alpha = 0.12f))
                    .border(1.dp, statusColor.copy(alpha = 0.4f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text = task.userStatus,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = task.description,
            style = MaterialTheme.typography.bodyMedium,
            color = appColors.textSecondary,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RewardBadge(text = "+৳${"%.2f".format(task.rewardBdt)}", color = CyberEmerald)
                RewardBadge(text = "+${task.rewardPoints} PTS", color = NeonCyan)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = appColors.textSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${task.durationSeconds}s",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = appColors.textSecondary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        CyberActionButton(
            text = when {
                task.userStatus == "COOLDOWN" -> "ON COOLDOWN"
                task.userStatus == "IN_PROGRESS" -> "RESUME VERIFICATION"
                else -> stringResource(R.string.tasks_start_action)
            },
            onClick = onStart,
            enabled = isAvailable && !hasActiveRun,
            isLoading = isStarting,
            accentColor = if (isAvailable) NeonCyan else appColors.border,
            modifier = Modifier.fillMaxWidth(),
            testTag = "start_task_${task.id}",
        )
    }
}

@Composable
private fun RewardBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = color,
        )
    }
}
