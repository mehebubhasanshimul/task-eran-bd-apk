package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CyberActionButton
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.PulseStatusChip
import com.example.ui.components.ShimmeringCyberTitle
import com.example.ui.components.TypewriterCyberText
import com.example.ui.theme.CoolSlateText
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.IceWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.SubtleBorder
import com.example.ui.viewmodel.MainUiState

@Composable
fun AuthScreen(
    uiState: MainUiState,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, String) -> Unit,
    onGoogleSignIn: () -> Unit,
    onClearError: () -> Unit,
) {
    var isRegisterMode by rememberSaveable { mutableStateOf(false) }
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NeonCyan,
        unfocusedBorderColor = SubtleBorder,
        focusedLabelColor = NeonCyan,
        unfocusedLabelColor = CoolSlateText,
        cursorColor = NeonCyan,
        focusedTextColor = IceWhite,
        unfocusedTextColor = IceWhite,
        focusedLeadingIconColor = NeonCyan,
        unfocusedLeadingIconColor = CoolSlateText,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_cyber_1796322055451),
                contentDescription = "Task Earning BD Emblem",
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.5.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop,
            )

            Spacer(modifier = Modifier.height(14.dp))

            ShimmeringCyberTitle(
                text = stringResource(R.string.brand_title),
                fontSizeSp = 24,
            )

            Spacer(modifier = Modifier.height(4.dp))

            TypewriterCyberText(
                fullText = stringResource(R.string.brand_subtitle),
                color = NeonCyan,
            )

            Spacer(modifier = Modifier.height(12.dp))

            PulseStatusChip(
                label = when (uiState.isBackendOnline) {
                    true -> "BACKEND NODE ONLINE"
                    false -> "BACKEND CHECK FAILED"
                    null -> "CONNECTING TO NODE..."
                },
                color = if (uiState.isBackendOnline == false) CrimsonAlert else CyberEmerald,
            )

            Spacer(modifier = Modifier.height(22.dp))

            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowAccent = NeonCyan,
            ) {
                Text(
                    text = if (isRegisterMode) {
                        stringResource(R.string.auth_register_title)
                    } else {
                        stringResource(R.string.auth_login_title)
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = IceWhite,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Live Supabase session + device security telemetry",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoolSlateText,
                )

                Spacer(modifier = Modifier.height(18.dp))

                AnimatedVisibility(visible = isRegisterMode) {
                    Column {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                onClearError()
                            },
                            label = { Text(stringResource(R.string.auth_name_label)) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            singleLine = true,
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_name_input"),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it
                                onClearError()
                            },
                            label = { Text(stringResource(R.string.auth_phone_label)) },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                            singleLine = true,
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_phone_input"),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        onClearError()
                    },
                    label = { Text(stringResource(R.string.auth_email_label)) },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    singleLine = true,
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_email_input"),
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        onClearError()
                    },
                    label = { Text(stringResource(R.string.auth_password_label)) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = CoolSlateText,
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_password_input"),
                )

                AnimatedVisibility(
                    visible = !uiState.authError.isNullOrBlank(),
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CrimsonAlert.copy(alpha = 0.14f))
                            .border(1.dp, CrimsonAlert.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = uiState.authError.orEmpty(),
                            color = CrimsonAlert,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.testTag("auth_error_text"),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                CyberActionButton(
                    text = if (isRegisterMode) {
                        stringResource(R.string.auth_register)
                    } else {
                        stringResource(R.string.auth_sign_in)
                    },
                    onClick = {
                        if (isRegisterMode) {
                            onRegister(fullName, email, phone, password)
                        } else {
                            onLogin(email, password)
                        }
                    },
                    isLoading = uiState.isAuthBusy,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "auth_submit_button",
                )

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(
                    onClick = {
                        isRegisterMode = !isRegisterMode
                        onClearError()
                    },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("auth_toggle_mode_button"),
                ) {
                    Text(
                        text = if (isRegisterMode) {
                            stringResource(R.string.auth_switch_to_login)
                        } else {
                            stringResource(R.string.auth_switch_to_register)
                        },
                        color = NeonCyan,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.auth_google_divider),
                    color = CoolSlateText,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(10.dp))

                CyberActionButton(
                    text = stringResource(R.string.auth_google_button),
                    onClick = onGoogleSignIn,
                    isLoading = uiState.isGoogleBusy,
                    accentColor = CyberEmerald,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "auth_google_button",
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(SlateDeep.copy(alpha = 0.75f))
                    .border(1.dp, SubtleBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = CyberEmerald,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Device telemetry verified on sign-in",
                    color = CoolSlateText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "DEV: ${stringResource(R.string.developer_credit)}",
                color = CoolSlateText.copy(alpha = 0.8f),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}
