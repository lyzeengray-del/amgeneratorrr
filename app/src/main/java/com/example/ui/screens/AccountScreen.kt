package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.GoogleAuthManager
import com.example.data.model.UserAccountRecord
import com.example.ui.components.AmBrandFooter
import com.example.ui.components.AmBrandHeader
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LocalAmColors
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusVerified
import com.example.ui.theme.StatusWaiting
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AccountScreen(
    accountState: UiState<UserAccountRecord?>,
    fallbackEmail: String,
    userId: String,
    modifier: Modifier = Modifier
) {
    val amColors = LocalAmColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isSigningOut by remember { mutableStateOf(false) }

    val dateFormatter = remember {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    }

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
                .fillMaxWidth()
        ) {
            AmBrandHeader()

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Account",
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = amColors.primaryText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Detail sesi autentikasi dan status keanggotaan terhubung.",
                fontFamily = InterFamily,
                fontSize = 13.5.sp,
                color = amColors.secondaryText
            )

            Spacer(modifier = Modifier.height(20.dp))

            when (accountState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(amColors.card)
                            .border(1.dp, amColors.border, RoundedCornerShape(24.dp))
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = amColors.primaryAccent,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.5.dp
                        )
                    }
                }

                is UiState.Error -> {
                    AccountDetailsCard(
                        email = fallbackEmail.ifBlank { "Tidak tersedia" },
                        userId = userId,
                        authStatus = "Terautentikasi (Google OAuth)",
                        membershipStatus = "Belum dapat diverifikasi",
                        registeredText = "Menunggu sinkronisasi",
                        syncNotice = accountState.message
                    )
                }

                is UiState.Success -> {
                    val record = accountState.data
                    val email = record?.verifiedEmail?.ifBlank { fallbackEmail }
                        ?: fallbackEmail.ifBlank { "Tidak tersedia" }
                    val authStatus = record?.authStatus ?: "Terautentikasi (Google OAuth)"
                    val membership = record?.membershipStatus ?: "Belum dapat diverifikasi"
                    val registeredText = record?.registeredAt?.toDate()?.let {
                        dateFormatter.format(it)
                    } ?: "Baru terdaftar"

                    AccountDetailsCard(
                        email = email,
                        userId = userId,
                        authStatus = authStatus,
                        membershipStatus = membership,
                        registeredText = registeredText,
                        syncNotice = null
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Honest API disclosure card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(amColors.card)
                    .border(1.dp, amColors.border, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = amColors.primaryAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "AM GENERATOR menampilkan status keanggotaan secara jujur dari server. Jika API resmi Alight Motion tidak tersedia, status tetap ditampilkan sebagai \"Belum dapat diverifikasi\".",
                    fontFamily = InterFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = amColors.secondaryText
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedButton(
                onClick = {
                    if (!isSigningOut) {
                        isSigningOut = true
                        GoogleAuthManager.signOut(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = { isSigningOut = false }
                        )
                    }
                },
                enabled = !isSigningOut,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = StatusFailed.copy(alpha = 0.5f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = StatusFailed.copy(alpha = 0.08f),
                    contentColor = StatusFailed
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("logout_button")
            ) {
                if (isSigningOut) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = StatusFailed,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Keluar…", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.logout_action),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            AmBrandFooter()
        }
    }
}

@Composable
private fun AccountDetailsCard(
    email: String,
    userId: String,
    authStatus: String,
    membershipStatus: String,
    registeredText: String,
    syncNotice: String?
) {
    val amColors = LocalAmColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(amColors.card)
            .border(1.dp, amColors.border, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        AccountInfoRow(
            icon = Icons.Outlined.Email,
            label = "Email Terhubung",
            value = email
        )
        HorizontalDivider(
            color = amColors.border.copy(alpha = 0.7f),
            modifier = Modifier.padding(vertical = 14.dp)
        )
        AccountInfoRow(
            icon = Icons.Outlined.VerifiedUser,
            label = "Status Autentikasi",
            value = authStatus,
            dotColor = StatusVerified
        )
        HorizontalDivider(
            color = amColors.border.copy(alpha = 0.7f),
            modifier = Modifier.padding(vertical = 14.dp)
        )
        AccountInfoRow(
            icon = Icons.Rounded.WorkspacePremium,
            label = "Status Keanggotaan",
            value = membershipStatus,
            dotColor = if (membershipStatus.contains("Belum", ignoreCase = true)) {
                StatusWaiting
            } else {
                StatusVerified
            }
        )
        HorizontalDivider(
            color = amColors.border.copy(alpha = 0.7f),
            modifier = Modifier.padding(vertical = 14.dp)
        )
        AccountInfoRow(
            icon = Icons.Outlined.AccountCircle,
            label = "User ID & Waktu Daftar",
            value = "${userId.take(12)}… • $registeredText"
        )

        if (!syncNotice.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = syncNotice,
                fontFamily = InterFamily,
                fontSize = 12.sp,
                color = StatusFailed
            )
        }
    }
}

@Composable
private fun AccountInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    dotColor: androidx.compose.ui.graphics.Color? = null
) {
    val amColors = LocalAmColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(amColors.secondarySurface)
                .border(1.dp, amColors.border, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = amColors.primaryAccent,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontFamily = InterFamily,
                fontSize = 12.sp,
                color = amColors.secondaryText
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontFamily = InterFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                color = amColors.primaryText
            )
        }
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}
