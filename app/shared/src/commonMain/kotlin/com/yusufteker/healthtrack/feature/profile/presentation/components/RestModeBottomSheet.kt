package com.yusufteker.healthtrack.feature.profile.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.RestModeConfig
import com.yusufteker.healthtrack.core.model.RestModeReason
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap

private data class RestDurationOption(
    val days: Int?,
    val titleTr: String,
    val titleEn: String
)

private val restDurationOptions = listOf(
    RestDurationOption(2, "2 Gün", "2 Days"),
    RestDurationOption(3, "3 Gün", "3 Days"),
    RestDurationOption(7, "1 Hafta", "1 Week"),
    RestDurationOption(14, "2 Hafta", "2 Weeks"),
    RestDurationOption(null, "Süresiz", "Until I Return")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestModeBottomSheet(
    config: RestModeConfig,
    onActivate: (reason: RestModeReason, durationDays: Int?, muteReminders: Boolean) -> Unit,
    onDisable: () -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        scrimColor = Color.Black.copy(alpha = 0.65f),
        containerColor = if (isDark) HealthColors.SurfaceContainerHigh else MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
    ) {
        RestModeBottomSheetContent(
            config = config,
            onActivate = onActivate,
            onDisable = onDisable,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun RestModeBottomSheetContent(
    config: RestModeConfig,
    onActivate: (reason: RestModeReason, durationDays: Int?, muteReminders: Boolean) -> Unit,
    onDisable: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()
    val todayIso = remember { getTodayIso() }
    val isActiveNow = config.isActiveOn(todayIso)

    var selectedReason by remember(config) { mutableStateOf(config.reason) }
    var selectedDurationDays by remember(config) {
        mutableStateOf(
            if (isActiveNow) config.remainingDays(todayIso) else 7
        )
    }
    var muteReminders by remember(config) { mutableStateOf(config.muteReminders) }

    val calmEmerald = Color(0xFF10B981)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clearFocusOnTap()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ── Header ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(calmEmerald.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Spa,
                        contentDescription = null,
                        tint = calmEmerald,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = str("Dinlenme & Tatil Modu", "Rest & Vacation Mode"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = str(
                            "Ara verdiğinde serin bozulmaz, bildirim baskısı durur",
                            "Protect your streak and pause nagging reminders"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Rounded.Close, contentDescription = str("Kapat", "Close"))
            }
        }

        // ── Active Status Banner ──
        if (isActiveNow) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = calmEmerald.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, calmEmerald.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = config.reason.emoji, fontSize = 20.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = str("Şu anda Dinlenme Modundasın", "Rest Mode Currently Active"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = calmEmerald
                        )
                        Text(
                            text = config.localizedStatusSummary(todayIso, lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // ── Reason Selector ──
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = str("Mola Sebebi", "Reason"),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            RestModeReason.entries.forEach { reason ->
                val isSelected = selectedReason == reason
                val bg by animateColorAsState(
                    if (isSelected) calmEmerald.copy(alpha = if (isDark) 0.18f else 0.12f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f)
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(
                        1.2.dp,
                        if (isSelected) calmEmerald else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .bounceClick()
                        .clickable { selectedReason = reason }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = reason.emoji, fontSize = 22.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = reason.localizedTitle(lang),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = reason.localizedSubtitle(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) calmEmerald
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── Duration Selector ──
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = str("Süre", "Duration"),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                restDurationOptions.forEach { opt ->
                    val selected = selectedDurationDays == opt.days
                    FilterChip(
                        selected = selected,
                        onClick = { selectedDurationDays = opt.days },
                        label = {
                            Text(
                                text = str(opt.titleTr, opt.titleEn),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    )
                }
            }
        }

        // ── Mute Reminders Toggle ──
        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = str("Hatırlatma bildirimlerini sustur", "Silence reminder notifications"),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = str(
                            "Tartı, spor ve öğün hatırlatmaları mola bitene kadar beklemede kalır",
                            "Weight, workout, and meal reminders pause until your break ends"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = muteReminders,
                    onCheckedChange = { muteReminders = it }
                )
            }
        }

        // ── Guarantees Strip ──
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = str("🔥 Serin dondurulur — geri döndüğünde kaldığın yerden devam eder", "🔥 Your streak stays frozen — resume right where you left off"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = str("💚 Kalori aşım uyarıları mola süresince yumuşatılır", "💚 Harsh calorie limit popups stay quiet during rest"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ── Actions ──
        Button(
            onClick = { onActivate(selectedReason, selectedDurationDays, muteReminders) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .bounceClick(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = calmEmerald,
                contentColor = Color.White
            )
        ) {
            Text(
                text = if (isActiveNow) {
                    str("Dinlenme Modunu Güncelle", "Update Rest Mode")
                } else {
                    str("Dinlenme Modunu Başlat", "Start Rest Mode")
                },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }

        if (isActiveNow) {
            OutlinedButton(
                onClick = onDisable,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .bounceClick(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text(
                    text = str("İyileştim / Döndüm — Modu Kapat", "I'm Back — Turn Off Rest Mode"),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
