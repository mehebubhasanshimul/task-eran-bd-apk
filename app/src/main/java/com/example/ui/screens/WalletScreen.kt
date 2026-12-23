package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.WithdrawalDto
import com.example.ui.components.CyberActionButton
import com.example.ui.components.CyberGlassCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.BkashMagenta
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.viewmodel.MainUiState

@Composable
fun WalletScreen(
    uiState: MainUiState,
    onRefresh: () -> Unit,
    onSubmitWithdrawal: (method: String, walletNumber: String, amountText: String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    var selectedMethod by rememberSaveable { mutableStateOf("bKash") }
    var walletNumber by rememberSaveable { mutableStateOf("") }
    var amountText by rememberSaveable { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = if (selectedMethod == "bKash") BkashMagenta else NagadOrange,
        unfocusedBorderColor = appColors.border,
        focusedLabelColor = NeonCyan,
        unfocusedLabelColor = appColors.textSecondary,
        cursorColor = NeonCyan,
        focusedTextColor = appColors.textPrimary,
        unfocusedTextColor = appColors.textPrimary,
        focusedLeadingIconColor = NeonCyan,
        unfocusedLeadingIconColor = appColors.textSecondary,
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = strings.walletTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = appColors.textPrimary,
                    )
                    Text(
                        text = "Manual bKash & Nagad payout gateway",
                        style = MaterialTheme.typography.bodyMedium,
                        color = appColors.textSecondary,
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("wallet_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh wallet",
                        tint = NeonCyan,
                    )
                }
            }
        }

        // Balance Summary Card
        item {
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowAccent = CyberEmerald,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "WITHDRAWABLE BALANCE",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = CyberEmerald,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "৳ ${"%.2f".format(uiState.stats.balanceBdt)} BDT",
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = appColors.textPrimary,
                            modifier = Modifier.testTag("wallet_balance_text"),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CyberEmerald.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = CyberEmerald,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Points: ${uiState.stats.points} PTS (100 PTS = ৳1 server points) • Minimum payout: 50.00 BDT • Total withdrawn: ৳${"%.2f".format(uiState.stats.totalWithdrawnBdt)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = appColors.textSecondary,
                )
            }
        }

        // Manual Withdrawal Form
        item {
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowAccent = if (selectedMethod == "bKash") BkashMagenta else NagadOrange,
            ) {
                Text(
                    text = strings.walletWithdrawTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = appColors.textPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Requests are verified and dispatched directly via backend admin alert.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = appColors.textSecondary,
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Method Selector (bKash / Nagad)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PaymentMethodSelectorCard(
                        title = stringResource(R.string.wallet_method_bkash),
                        subtitle = "Mobile Wallet",
                        accent = BkashMagenta,
                        selected = selectedMethod == "bKash",
                        onClick = { selectedMethod = "bKash" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("method_bkash_card"),
                    )
                    PaymentMethodSelectorCard(
                        title = stringResource(R.string.wallet_method_nagad),
                        subtitle = "Mobile Wallet",
                        accent = NagadOrange,
                        selected = selectedMethod == "Nagad",
                        onClick = { selectedMethod = "Nagad" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("method_nagad_card"),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = walletNumber,
                    onValueChange = { walletNumber = it },
                    label = { Text("$selectedMethod ${stringResource(R.string.wallet_number_label)}") },
                    leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null) },
                    singleLine = true,
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_wallet_input"),
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(stringResource(R.string.wallet_amount_label)) },
                    leadingIcon = { Icon(Icons.Default.CurrencyExchange, contentDescription = null) },
                    singleLine = true,
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_amount_input"),
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("50", "100", "200", "500").forEach { preset ->
                        FilterChip(
                            selected = amountText == preset,
                            onClick = { amountText = preset },
                            label = {
                                Text(
                                    text = "৳$preset",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                                selectedLabelColor = NeonCyan,
                                containerColor = appColors.background,
                                labelColor = appColors.textSecondary,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = amountText == preset,
                                borderColor = appColors.border,
                                selectedBorderColor = NeonCyan,
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                CyberActionButton(
                    text = strings.walletSubmit,
                    onClick = { onSubmitWithdrawal(selectedMethod, walletNumber, amountText) },
                    isLoading = uiState.isSubmittingWithdrawal,
                    accentColor = if (selectedMethod == "bKash") BkashMagenta else NagadOrange,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "withdraw_submit_button",
                )
            }
        }

        // Withdrawal History Header
        item {
            Text(
                text = stringResource(R.string.wallet_history_title),
                color = appColors.textSecondary,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
            )
        }

        if (uiState.withdrawals.isEmpty()) {
            item {
                CyberGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    glowAccent = appColors.border,
                ) {
                    Text(
                        text = "No withdrawal requests submitted yet. Your bKash & Nagad ledger will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = appColors.textSecondary,
                    )
                }
            }
        } else {
            items(uiState.withdrawals, key = { it.id }) { item ->
                WithdrawalLedgerRow(item)
            }
        }
    }
}

@Composable
private fun PaymentMethodSelectorCard(
    title: String,
    subtitle: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appColors = LocalAppColors.current
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        color = if (selected) accent.copy(alpha = 0.16f) else appColors.cardBottom.copy(alpha = 0.7f),
        shape = shape,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else appColors.border,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = title,
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (selected) accent else appColors.textPrimary,
                )
                Text(
                    text = subtitle,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = appColors.textSecondary,
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "$title selected",
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun WithdrawalLedgerRow(item: WithdrawalDto) {
    val appColors = LocalAppColors.current
    val methodColor = if (item.method.equals("bKash", ignoreCase = true)) BkashMagenta else NagadOrange
    val statusColor = when (item.status.uppercase()) {
        "APPROVED" -> CyberEmerald
        "REJECTED" -> CrimsonAlert
        else -> AmberGlow
    }

    CyberGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("withdrawal_row_${item.id}"),
        glowAccent = methodColor.copy(alpha = 0.6f),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.method.uppercase(),
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = methodColor,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(statusColor.copy(alpha = 0.14f))
                            .border(1.dp, statusColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = item.status,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Wallet: ${item.walletNumber}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    color = appColors.textPrimary,
                )
                Text(
                    text = item.createdAt.take(19).replace("T", " "),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = appColors.textSecondary,
                )
            }

            Text(
                text = "৳${"%.2f".format(item.amountBdt)}",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = appColors.textPrimary,
            )
        }
    }
}
