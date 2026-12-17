package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.preferences.AppThemeMode
import com.example.ui.components.AmBrandFooter
import com.example.ui.components.AmBrandHeader
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LocalAmColors
import com.example.ui.theme.PlusJakartaSansFamily

@Composable
fun SettingsScreen(
    currentThemeMode: AppThemeMode,
    onThemeSelected: (AppThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val amColors = LocalAmColors.current
    var showThemeDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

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
                text = "Settings",
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = amColors.primaryText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Preferensi tampilan, privasi, dan informasi pengembang.",
                fontFamily = InterFamily,
                fontSize = 13.5.sp,
                color = amColors.secondaryText
            )

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(amColors.card)
                    .border(1.dp, amColors.border, RoundedCornerShape(24.dp))
            ) {
                SettingsRowItem(
                    icon = Icons.Outlined.Palette,
                    title = "Tema Aplikasi",
                    subtitle = currentThemeMode.label,
                    trailingArrow = true,
                    onClick = { showThemeDialog = true },
                    modifier = Modifier.testTag("settings_theme_row")
                )
                HorizontalDivider(color = amColors.border.copy(alpha = 0.65f))
                SettingsRowItem(
                    icon = Icons.Outlined.Code,
                    title = "Developer",
                    subtitle = stringResource(R.string.developer_brand),
                    trailingArrow = false,
                    onClick = null
                )
                HorizontalDivider(color = amColors.border.copy(alpha = 0.65f))
                SettingsRowItem(
                    icon = Icons.Outlined.Verified,
                    title = "Versi Aplikasi",
                    subtitle = stringResource(R.string.app_version_value),
                    trailingArrow = false,
                    onClick = null
                )
                HorizontalDivider(color = amColors.border.copy(alpha = 0.65f))
                SettingsRowItem(
                    icon = Icons.Outlined.Policy,
                    title = "Kebijakan Privasi",
                    subtitle = "Perlindungan data & kredensial resmi",
                    trailingArrow = true,
                    onClick = { showPrivacyDialog = true },
                    modifier = Modifier.testTag("settings_privacy_row")
                )
                HorizontalDivider(color = amColors.border.copy(alpha = 0.65f))
                SettingsRowItem(
                    icon = Icons.Outlined.Info,
                    title = "Tentang Aplikasi",
                    subtitle = "AM GENERATOR • BY LVNG",
                    trailingArrow = true,
                    onClick = { showAboutDialog = true },
                    modifier = Modifier.testTag("settings_about_row")
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            AmBrandFooter()
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            containerColor = amColors.card,
            titleContentColor = amColors.primaryText,
            textContentColor = amColors.secondaryText,
            title = {
                Text(
                    text = "Pilih Tema Aplikasi",
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemeMode.entries.forEach { mode ->
                        val selected = mode == currentThemeMode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) amColors.primaryAccent.copy(alpha = 0.14f)
                                    else amColors.secondarySurface
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) amColors.primaryAccent else amColors.border,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    onThemeSelected(mode)
                                    showThemeDialog = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = {
                                    onThemeSelected(mode)
                                    showThemeDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = amColors.primaryAccent,
                                    unselectedColor = amColors.secondaryText
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mode.label,
                                    fontFamily = InterFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = amColors.primaryText
                                )
                                Text(
                                    text = mode.description,
                                    fontFamily = InterFamily,
                                    fontSize = 12.sp,
                                    color = amColors.secondaryText
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = amColors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text("Tutup", color = amColors.primaryAccent)
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = amColors.card,
            titleContentColor = amColors.primaryText,
            textContentColor = amColors.secondaryText,
            title = {
                Text(
                    text = "Kebijakan Privasi",
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "• AM GENERATOR tidak pernah meminta atau menyimpan kata sandi Gmail Anda.\n" +
                        "• Autentikasi menggunakan Google OAuth resmi melalui Jetpack Credential Manager.\n" +
                        "• Token sensitif tidak disimpan di database maupun dicatat ke log aplikasi.\n" +
                        "• Riwayat pemeriksaan menyimpan alamat email dalam bentuk tersamarkan dan terisolasi per User ID melalui koneksi HTTPS terenkripsi.",
                    fontFamily = InterFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Mengerti", color = amColors.primaryAccent)
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = amColors.card,
            titleContentColor = amColors.primaryText,
            textContentColor = amColors.secondaryText,
            title = {
                Text(
                    text = "Tentang AM GENERATOR",
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "AM GENERATOR dikembangkan oleh BY LVNG untuk membantu pengguna mengelola akun serta memverifikasi status akun dan keanggotaan secara aman, transparan, dan terstruktur.\n\n" +
                        "Versi: 1.0.0 (Build 1)\nPackage: com.lvng.amgenerator",
                    fontFamily = InterFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Tutup", color = amColors.primaryAccent)
                }
            }
        )
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingArrow: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val amColors = LocalAmColors.current
    val clickableModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    } else {
        modifier.fillMaxWidth()
    }

    Row(
        modifier = clickableModifier.padding(horizontal = 18.dp, vertical = 16.dp),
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
                contentDescription = title,
                tint = amColors.primaryAccent,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = InterFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                color = amColors.primaryText
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = InterFamily,
                fontSize = 12.5.sp,
                color = amColors.secondaryText
            )
        }
        if (trailingArrow) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = amColors.mutedText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
