package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VerificationHistoryEntry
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
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun HistoryScreen(
    historyState: UiState<List<VerificationHistoryEntry>>,
    onDeleteEntry: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val amColors = LocalAmColors.current
    val dateFormatter = remember {
        SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.forLanguageTag("id-ID"))
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AmBrandHeader()
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "History",
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = amColors.primaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Riwayat pemeriksaan akun dengan alamat email tersamarkan.",
                    fontFamily = InterFamily,
                    fontSize = 13.5.sp,
                    color = amColors.secondaryText
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            when (historyState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(amColors.card)
                                .border(1.dp, amColors.border, RoundedCornerShape(22.dp))
                                .padding(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = amColors.primaryAccent,
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.5.dp
                            )
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(amColors.card)
                                .border(1.dp, StatusFailed.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = StatusFailed,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = historyState.message,
                                fontFamily = InterFamily,
                                fontSize = 13.5.sp,
                                color = amColors.secondaryText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    val entries = historyState.data
                    if (entries.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(amColors.card)
                                    .border(1.dp, amColors.border, RoundedCornerShape(22.dp))
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(amColors.iconContainer)
                                        .border(1.dp, amColors.iconContainerBorder, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.History,
                                        contentDescription = null,
                                        tint = amColors.primaryAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Belum Ada Riwayat",
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 17.sp,
                                    color = amColors.primaryText
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Lakukan verifikasi Gmail pada halaman Home untuk melihat catatan pemeriksaan Anda di sini.",
                                    fontFamily = InterFamily,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = amColors.secondaryText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(entries, key = { it.id }) { entry ->
                            HistoryItemCard(
                                entry = entry,
                                formattedDate = entry.checkedAt?.toDate()?.let {
                                    dateFormatter.format(it)
                                } ?: "Baru saja",
                                onDelete = { onDeleteEntry(entry.id) }
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))
                AmBrandFooter()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun HistoryItemCard(
    entry: VerificationHistoryEntry,
    formattedDate: String,
    onDelete: () -> Unit
) {
    val amColors = LocalAmColors.current
    val status = entry.resolvedStatus()
    val statusColor = when (status) {
        VerificationStatus.BELUM_DIPROSES -> StatusIdle
        VerificationStatus.MENUNGGU_VERIFIKASI -> StatusWaiting
        VerificationStatus.MEMVERIFIKASI_AKUN -> StatusVerifying
        VerificationStatus.BERHASIL_DIVERIFIKASI -> StatusVerified
        VerificationStatus.GAGAL_VERIFIKASI -> StatusFailed
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(amColors.card)
            .border(1.dp, amColors.border, RoundedCornerShape(20.dp))
            .padding(start = 18.dp, top = 14.dp, end = 8.dp, bottom = 16.dp)
            .testTag("history_item_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.maskedEmail,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.5.sp,
                    color = amColors.primaryText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formattedDate,
                    fontFamily = InterFamily,
                    fontSize = 12.sp,
                    color = amColors.secondaryText
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Hapus riwayat",
                    tint = amColors.mutedText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(statusColor.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = status.label,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    color = statusColor
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(amColors.secondarySurface)
                    .border(1.dp, amColors.border, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.membershipStatus,
                    fontFamily = InterFamily,
                    fontSize = 11.5.sp,
                    color = amColors.secondaryText
                )
            }
        }

        if (entry.statusMessage.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = entry.statusMessage,
                fontFamily = InterFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = amColors.secondaryText,
                modifier = Modifier.padding(end = 10.dp)
            )
        }
    }
}
