package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.GoogleAuthManager
import com.example.data.model.VerificationStatus
import com.example.ui.components.AmBrandFooter
import com.example.ui.components.AmBrandHeader
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LocalAmColors
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusIdle
import com.example.ui.theme.StatusVerified
import com.example.ui.theme.StatusVerifying
import com.example.ui.theme.StatusWaiting
import com.example.ui.viewmodel.HomeUiState

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onEmailChanged: (String) -> Unit,
    onContinueClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val amColors = LocalAmColors.current
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isInputFocused by remember { mutableStateOf(false) }
    val inputBorderColor by animateColorAsState(
        targetValue = when {
            uiState.emailError != null -> StatusFailed
            isInputFocused -> amColors.primaryAccent
            else -> amColors.border
        },
        animationSpec = tween(220),
        label = "inputBorder"
    )

    val buttonInteractionSource = remember { MutableInteractionSource() }
    val isPressed by buttonInteractionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = 600f),
        label = "buttonScale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 18.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AmBrandHeader()

            Spacer(modifier = Modifier.height(28.dp))

            // Hero Section matching screenshot proportions
            Text(
                text = stringResource(R.string.hero_title_line_1),
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 33.sp,
                lineHeight = 38.sp,
                color = amColors.primaryText,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.hero_title_line_2),
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 35.sp,
                lineHeight = 40.sp,
                color = amColors.primaryAccent,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.hero_description),
                fontFamily = InterFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = amColors.secondaryText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Main Generator Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(amColors.card)
                    .border(1.dp, amColors.border, RoundedCornerShape(24.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(amColors.iconContainer)
                        .border(1.dp, amColors.iconContainerBorder, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = "Ikon Email",
                        tint = amColors.primaryAccent,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.input_card_title),
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp,
                    color = amColors.primaryText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.input_card_description),
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = amColors.secondaryText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Gmail Input Field
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(amColors.secondarySurface)
                        .border(1.dp, inputBorderColor, RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = null,
                        tint = if (isInputFocused) amColors.primaryAccent else amColors.secondaryText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (uiState.emailInput.isEmpty()) {
                            Text(
                                text = stringResource(R.string.email_placeholder),
                                fontFamily = InterFamily,
                                fontSize = 15.sp,
                                color = amColors.mutedText
                            )
                        }
                        BasicTextField(
                            value = uiState.emailInput,
                            onValueChange = onEmailChanged,
                            singleLine = true,
                            enabled = !uiState.isProcessing,
                            textStyle = TextStyle(
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 15.sp,
                                color = amColors.primaryText
                            ),
                            cursorBrush = SolidColor(amColors.primaryAccent),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    onContinueClicked()
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isInputFocused = it.isFocused }
                                .testTag("gmail_input")
                        )
                    }
                }

                AnimatedVisibility(
                    visible = uiState.emailError != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = uiState.emailError.orEmpty(),
                        fontFamily = InterFamily,
                        fontSize = 12.5.sp,
                        color = StatusFailed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, start = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Continue Primary Button
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        onContinueClicked()
                    },
                    enabled = !uiState.isProcessing,
                    interactionSource = buttonInteractionSource,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White,
                        disabledContainerColor = amColors.primaryAccent.copy(alpha = 0.55f),
                        disabledContentColor = Color.White.copy(alpha = 0.85f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .scale(buttonScale)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    amColors.primaryAccentLight,
                                    amColors.primaryAccent
                                )
                            )
                        )
                        .testTag("continue_button")
                ) {
                    if (uiState.isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.action_verifying),
                            style = MaterialTheme.typography.labelLarge
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.action_continue),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = uiState.isEmailMismatch) {
                    TextButton(
                        onClick = {
                            GoogleAuthManager.onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {},
                                onAuthError = {},
                                scope = scope
                            )
                        },
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .testTag("switch_google_account_button")
                    ) {
                        Text(
                            text = "Ganti Akun Google via Credential Manager",
                            fontFamily = InterFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = amColors.primaryAccent
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Status Verification Card matching screenshot
            VerificationStatusCard(
                status = uiState.verificationStatus,
                message = uiState.statusMessage,
                membershipStatus = uiState.membershipStatus
            )

            Spacer(modifier = Modifier.height(26.dp))

            AmBrandFooter()

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun VerificationStatusCard(
    status: VerificationStatus,
    message: String,
    membershipStatus: String
) {
    val amColors = LocalAmColors.current

    val indicatorColor by animateColorAsState(
        targetValue = when (status) {
            VerificationStatus.BELUM_DIPROSES -> StatusIdle
            VerificationStatus.MENUNGGU_VERIFIKASI -> StatusWaiting
            VerificationStatus.MEMVERIFIKASI_AKUN -> StatusVerifying
            VerificationStatus.BERHASIL_DIVERIFIKASI -> StatusVerified
            VerificationStatus.GAGAL_VERIFIKASI -> StatusFailed
        },
        animationSpec = tween(250),
        label = "statusDotColor"
    )

    val iconTint by animateColorAsState(
        targetValue = when (status) {
            VerificationStatus.BELUM_DIPROSES -> amColors.primaryAccent
            else -> indicatorColor
        },
        animationSpec = tween(250),
        label = "statusIconTint"
    )

    val isActiveProgress =
        status == VerificationStatus.MENUNGGU_VERIFIKASI ||
            status == VerificationStatus.MEMVERIFIKASI_AKUN

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(amColors.card)
            .border(1.dp, amColors.border, RoundedCornerShape(20.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp)
            .testTag("status_verification_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedContent(
                targetState = status,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                label = "statusIcon"
            ) { currentStatus ->
                val icon = when (currentStatus) {
                    VerificationStatus.BELUM_DIPROSES -> Icons.Outlined.VerifiedUser
                    VerificationStatus.MENUNGGU_VERIFIKASI -> Icons.Rounded.Schedule
                    VerificationStatus.MEMVERIFIKASI_AKUN -> Icons.Rounded.Sync
                    VerificationStatus.BERHASIL_DIVERIFIKASI -> Icons.Rounded.CheckCircle
                    VerificationStatus.GAGAL_VERIFIKASI -> Icons.Rounded.ErrorOutline
                }
                Icon(
                    imageVector = icon,
                    contentDescription = currentStatus.label,
                    tint = iconTint,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(34.dp)
                    .background(amColors.border)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.status_card_title),
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    color = amColors.primaryText
                )
                Spacer(modifier = Modifier.height(2.dp))
                AnimatedContent(
                    targetState = status.label,
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                    label = "statusLabel"
                ) { label ->
                    Text(
                        text = label,
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = if (status == VerificationStatus.BELUM_DIPROSES) {
                            amColors.secondaryText
                        } else {
                            indicatorColor
                        }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(10.dp)
                    .alpha(if (isActiveProgress) pulseAlpha else 1f)
                    .clip(CircleShape)
                    .background(indicatorColor)
            )
        }

        AnimatedVisibility(visible = status != VerificationStatus.BELUM_DIPROSES) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(amColors.border.copy(alpha = 0.7f))
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = message,
                    fontFamily = InterFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = amColors.secondaryText
                )
                if (status == VerificationStatus.BERHASIL_DIVERIFIKASI ||
                    status == VerificationStatus.GAGAL_VERIFIKASI
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(amColors.secondarySurface)
                            .border(1.dp, amColors.border, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Keanggotaan: ",
                            fontFamily = InterFamily,
                            fontSize = 12.sp,
                            color = amColors.secondaryText
                        )
                        Text(
                            text = membershipStatus,
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = amColors.primaryText
                        )
                    }
                }
            }
        }
    }
}
