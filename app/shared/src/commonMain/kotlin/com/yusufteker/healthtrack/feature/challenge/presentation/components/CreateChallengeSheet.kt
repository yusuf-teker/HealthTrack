package com.yusufteker.healthtrack.feature.challenge.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.ChallengeDurationPreset
import com.yusufteker.healthtrack.core.model.ChallengeMode
import com.yusufteker.healthtrack.core.model.ChallengeRewardPreset
import com.yusufteker.healthtrack.core.model.ChallengeType
import com.yusufteker.healthtrack.core.model.CoopGoalType
import com.yusufteker.healthtrack.core.model.FriendUserDto
import com.yusufteker.healthtrack.core.model.formatChallengeNumber
import com.yusufteker.healthtrack.feature.challenge.presentation.ChallengeCreateFormState
import com.yusufteker.healthtrack.feature.challenge.presentation.ChallengeIntent
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.AvatarImage
import com.yusufteker.healthtrack.ui.components.GradientText
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import com.yusufteker.healthtrack.ui.components.rememberKeyboardDismisser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateChallengeSheet(
    form: ChallengeCreateFormState,
    friends: List<FriendUserDto>,
    isLoadingFriends: Boolean,
    isSubmitting: Boolean,
    errorMessage: String?,
    onIntent: (ChallengeIntent) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        CreateChallengeSheetContent(
            form = form,
            friends = friends,
            isLoadingFriends = isLoadingFriends,
            isSubmitting = isSubmitting,
            errorMessage = errorMessage,
            onIntent = onIntent,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun CreateChallengeSheetContent(
    form: ChallengeCreateFormState,
    friends: List<FriendUserDto>,
    isLoadingFriends: Boolean,
    isSubmitting: Boolean,
    errorMessage: String?,
    onIntent: (ChallengeIntent) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val isDark = LocalIsDarkTheme.current
    val selectedCount = form.selectedFriendIds.size
    val dismissKeyboard = rememberKeyboardDismisser()
    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    var hadImeVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        dismissKeyboard()
    }

    LaunchedEffect(isImeVisible) {
        if (isImeVisible) {
            hadImeVisible = true
        } else if (hadImeVisible) {
            hadImeVisible = false
            dismissKeyboard()
        }
    }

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
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                GradientText(
                    text = str("Yeni Challenge Başlat", "Start New Challenge"),
                    colors = HealthColors.GradientPrimary,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                )
                Text(
                    text = if (form.mode == ChallengeMode.COOP) {
                        str(
                            "Arkadaşlarınla ortak hedefe koş, ödülü birlikte kazan",
                            "Team up on a shared goal and unlock the reward together"
                        )
                    } else {
                        str(
                            "1 kişi seçersen 1v1 düello, 2+ seçersen grup yarışması",
                            "Pick 1 friend for 1v1 duel, or 2+ for a group challenge"
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Rounded.Close, contentDescription = str("Kapat", "Close"))
            }
        }

        // Mode Switcher: Co-op vs Competitive
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.35f else 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ChallengeMode.entries.forEach { modeOption ->
                    val selected = form.mode == modeOption
                    val modeAccent = if (modeOption == ChallengeMode.COOP) Color(0xFF10B981) else Color(0xFFF59E0B)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .bounceClick()
                            .clickable {
                                dismissKeyboard()
                                onIntent(ChallengeIntent.OnModeSelected(modeOption))
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) modeAccent.copy(alpha = if (isDark) 0.22f else 0.16f) else Color.Transparent,
                        border = if (selected) BorderStroke(1.2.dp, modeAccent.copy(alpha = 0.7f)) else null
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (modeOption == ChallengeMode.COOP) {
                                    "🤝 ${modeOption.localizedTitle(lang)}"
                                } else {
                                    "⚔️ ${modeOption.localizedTitle(lang)}"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                ),
                                color = if (selected) modeAccent else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = modeOption.localizedSubtitle(lang),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Quick Templates
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = str("Hızlı Şablonlar", "Quick Templates"),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (form.mode == ChallengeMode.COOP) {
                    QuickTemplateChip(
                        label = str("✈️ 100K kcal Tatil", "✈️ 100K kcal Trip"),
                        onClick = {
                            dismissKeyboard()
                            onIntent(ChallengeIntent.OnCoopGoalTypeSelected(CoopGoalType.CALORIES_BURNED))
                            onIntent(ChallengeIntent.OnCoopTargetChanged("100000"))
                            onIntent(ChallengeIntent.OnDurationPresetSelected(ChallengeDurationPreset.THREE_MONTHS))
                            onIntent(ChallengeIntent.OnRewardEmojiSelected("✈️"))
                            if (form.rewardTitle.isBlank()) {
                                onIntent(ChallengeIntent.OnRewardTitleChanged(trEn("Hafta Sonu Tatili", "Weekend Trip", lang)))
                            }
                        }
                    )
                    QuickTemplateChip(
                        label = str("🍔 25K kcal Ziyafet", "🍔 25K kcal Feast"),
                        onClick = {
                            dismissKeyboard()
                            onIntent(ChallengeIntent.OnCoopGoalTypeSelected(CoopGoalType.CALORIES_BURNED))
                            onIntent(ChallengeIntent.OnCoopTargetChanged("25000"))
                            onIntent(ChallengeIntent.OnDurationPresetSelected(ChallengeDurationPreset.ONE_MONTH))
                            onIntent(ChallengeIntent.OnRewardEmojiSelected("🍽️"))
                            if (form.rewardTitle.isBlank()) {
                                onIntent(ChallengeIntent.OnRewardTitleChanged(trEn("Güzel Bir Akşam Yemeği", "Celebration Dinner", lang)))
                            }
                        }
                    )
                    QuickTemplateChip(
                        label = str("⏱️ 1.000 dk Spor", "⏱️ 1,000m Workout"),
                        onClick = {
                            dismissKeyboard()
                            onIntent(ChallengeIntent.OnCoopGoalTypeSelected(CoopGoalType.WORKOUT_MINUTES))
                            onIntent(ChallengeIntent.OnCoopTargetChanged("1000"))
                            onIntent(ChallengeIntent.OnDurationPresetSelected(ChallengeDurationPreset.ONE_MONTH))
                        }
                    )
                    QuickTemplateChip(
                        label = str("🏋️ 30 Ortak Gün", "🏋️ 30 Team Days"),
                        onClick = {
                            dismissKeyboard()
                            onIntent(ChallengeIntent.OnCoopGoalTypeSelected(CoopGoalType.WORKOUT_DAYS))
                            onIntent(ChallengeIntent.OnCoopTargetChanged("30"))
                            onIntent(ChallengeIntent.OnDurationPresetSelected(ChallengeDurationPreset.ONE_MONTH))
                        }
                    )
                } else {
                    QuickTemplateChip(
                        label = str("🏋️ 3 Gün Spor (20 dk)", "🏋️ 3d Workout (20m)"),
                        onClick = {
                            dismissKeyboard()
                            onIntent(ChallengeIntent.OnTypeSelected(ChallengeType.WORKOUT_DAYS))
                            onIntent(ChallengeIntent.OnTargetDaysSelected(3))
                            onIntent(ChallengeIntent.OnMinMinutesSelected(20))
                        }
                    )
                    QuickTemplateChip(
                        label = str("🥗 5 Gün Kalori (%5)", "🥗 5d Calorie (5%)"),
                        onClick = {
                            dismissKeyboard()
                            onIntent(ChallengeIntent.OnTypeSelected(ChallengeType.CALORIE_LIMIT))
                            onIntent(ChallengeIntent.OnTargetDaysSelected(5))
                            onIntent(ChallengeIntent.OnCalorieToleranceSelected(5))
                        }
                    )
                    QuickTemplateChip(
                        label = str("🔥 5 Gün Sıkı Spor (30 dk)", "🔥 5d Intense (30m)"),
                        onClick = {
                            dismissKeyboard()
                            onIntent(ChallengeIntent.OnTypeSelected(ChallengeType.WORKOUT_DAYS))
                            onIntent(ChallengeIntent.OnTargetDaysSelected(5))
                            onIntent(ChallengeIntent.OnMinMinutesSelected(30))
                        }
                    )
                }
            }
        }

        // ── Reward & Penalty Stakes Hero Section ──
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFF59E0B).copy(alpha = if (isDark) 0.10f else 0.08f),
            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = str("🏆 Ödül & Ceza (Motivasyon Vitrini)", "🏆 Reward & Stakes"),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFFF59E0B)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ChallengeRewardPreset.entries.forEach { preset ->
                        val active = form.rewardEmoji == preset.emoji
                        FilterChip(
                            selected = active,
                            onClick = {
                                dismissKeyboard()
                                onIntent(ChallengeIntent.OnRewardEmojiSelected(preset.emoji))
                                if (form.rewardTitle.isBlank()) {
                                    onIntent(ChallengeIntent.OnRewardTitleChanged(preset.localizedSample(lang)))
                                }
                            },
                            label = {
                                Text(
                                    text = "${preset.emoji} ${preset.localizedLabel(lang)}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = form.rewardTitle,
                    onValueChange = { onIntent(ChallengeIntent.OnRewardTitleChanged(it)) },
                    label = {
                        Text(
                            if (form.mode == ChallengeMode.COOP) {
                                str("Kazanırsak Ödülümüz", "Shared Reward if We Win")
                            } else {
                                str("Kazananın Ödülü (isteğe bağlı)", "Winner's Reward (optional)")
                            }
                        )
                    },
                    placeholder = {
                        Text(
                            str(
                                "Örn: Kapadokya tatiline gideceğiz / Burger ziyafeti",
                                "e.g. Weekend trip / Dinner feast"
                            ),
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    leadingIcon = {
                        Text(
                            text = form.rewardEmoji.ifBlank { "🏆" },
                            fontSize = 18.sp
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = form.penaltyTitle,
                    onValueChange = { onIntent(ChallengeIntent.OnPenaltyTitleChanged(it)) },
                    label = {
                        Text(
                            if (form.mode == ChallengeMode.COOP) {
                                str("Başaramazsak Ceza (isteğe bağlı)", "Penalty if We Miss (optional)")
                            } else {
                                str("Kaybedenin Cezası (isteğe bağlı)", "Loser's Penalty (optional)")
                            }
                        )
                    },
                    placeholder = {
                        Text(
                            if (form.mode == ChallengeMode.COOP) {
                                str("Örn: En az katkı yapan yemekleri ısmarlar", "e.g. Lowest contributor buys dinner")
                            } else {
                                str("Örn: Kaybeden akşam yemeğini öder", "e.g. Loser pays for dinner")
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    leadingIcon = { Text("😈", fontSize = 16.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }

        if (form.mode == ChallengeMode.COOP) {
            // Co-op Goal Type Cards
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = str("Ortak Hedef Türü", "Team Goal Metric"),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CoopGoalType.entries.forEach { goalType ->
                        val selected = form.coopGoalType == goalType
                        val accent = Color(0xFF10B981)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .bounceClick()
                                .clickable {
                                    dismissKeyboard()
                                    onIntent(ChallengeIntent.OnCoopGoalTypeSelected(goalType))
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = BorderStroke(
                                1.2.dp,
                                if (selected) accent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(text = goalType.emoji, fontSize = 18.sp)
                                Text(
                                    text = goalType.localizedTitle(lang),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                    ),
                                    color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Co-op Target Presets + Custom Input
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = str(
                        "Takımca Ulaşılacak Hedef (${form.coopGoalType.localizedUnit(lang)})",
                        "Shared Team Target (${form.coopGoalType.localizedUnit(lang)})"
                    ),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    form.coopGoalType.presets.forEach { presetVal ->
                        val selected = form.effectiveCoopTarget == presetVal
                        FilterChip(
                            selected = selected,
                            onClick = {
                                dismissKeyboard()
                                onIntent(ChallengeIntent.OnCoopTargetChanged(presetVal.toString()))
                            },
                            label = {
                                Text(
                                    text = "${formatChallengeNumber(presetVal)} ${form.coopGoalType.localizedUnit(lang)}",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        )
                    }
                }
                OutlinedTextField(
                    value = form.coopTargetInput,
                    onValueChange = { onIntent(ChallengeIntent.OnCoopTargetChanged(it)) },
                    label = { Text(str("Özel Hedef Miktarı", "Custom Target Amount")) },
                    suffix = { Text(form.coopGoalType.localizedUnit(lang)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                val totalPeople = (selectedCount + 1).coerceAtLeast(2)
                val totalDays = (form.effectiveDurationWeeks * 7).coerceAtLeast(7)
                val perPersonPerDay = if (form.effectiveCoopTarget > 0) {
                    (form.effectiveCoopTarget.toDouble() / (totalPeople * totalDays)).let {
                        kotlin.math.ceil(it).toInt().coerceAtLeast(1)
                    }
                } else 0
                if (perPersonPerDay > 0) {
                    Text(
                        text = str(
                            "💡 $totalPeople kişi × $totalDays gün için kişi başı günde ~$perPersonPerDay ${form.coopGoalType.localizedUnit(lang)}",
                            "💡 For $totalPeople people over $totalDays days: ~$perPersonPerDay ${form.coopGoalType.localizedUnit(lang)}/person/day"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF10B981)
                    )
                }
            }
        } else {
        // Category Toggle
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = str("Challenge Türü", "Category"),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChallengeType.entries.forEach { itemType ->
                    val selected = form.type == itemType
                    val accent = if (itemType == ChallengeType.WORKOUT_DAYS) Color(0xFFF59E0B) else Color(0xFF10B981)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .bounceClick()
                            .clickable {
                                dismissKeyboard()
                                onIntent(ChallengeIntent.OnTypeSelected(itemType))
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(
                            1.2.dp,
                            if (selected) accent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (itemType == ChallengeType.WORKOUT_DAYS) Icons.Rounded.FitnessCenter else Icons.Rounded.Restaurant,
                                contentDescription = null,
                                tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = itemType.localizedTitle(lang),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                ),
                                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Weekly Target Days (1..7)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = str("Haftalık Hedef Gün Sayısı", "Weekly Target Days"),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (1..7).forEach { day ->
                    val selected = form.targetDaysPerWeek == day
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .bounceClick()
                            .clickable {
                                dismissKeyboard()
                                onIntent(ChallengeIntent.OnTargetDaysSelected(day))
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$day",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) HealthColors.OnPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Type-specific threshold
        if (form.type == ChallengeType.WORKOUT_DAYS) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = str(
                        "Bir günün sayılması için minimum spor süresi",
                        "Minimum workout duration per qualifying day"
                    ),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = form.customMinutesInput,
                        onValueChange = { onIntent(ChallengeIntent.OnCustomMinutesChanged(it)) },
                        singleLine = true,
                        suffix = {
                            Text(
                                text = str("dk", "m"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                        modifier = Modifier.width(96.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                    listOf(20, 45, 60).forEach { mins ->
                        val selected = form.effectiveMinMinutes == mins
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .bounceClick()
                                .clickable {
                                    dismissKeyboard()
                                    onIntent(ChallengeIntent.OnMinMinutesSelected(mins))
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = BorderStroke(
                                1.2.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$mins ${str("dk", "m")}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = str(
                        "Kalori sınırı esneme payı (herkesin kendi hedefine göre)",
                        "Calorie limit tolerance (relative to each user's goal)"
                    ),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0, 5, 10, 15).forEach { pct ->
                        val selected = form.calorieTolerancePercent == pct
                        FilterChip(
                            selected = selected,
                            onClick = {
                                dismissKeyboard()
                                onIntent(ChallengeIntent.OnCalorieToleranceSelected(pct))
                            },
                            label = {
                                Text(
                                    text = if (pct == 0) str("Tam %0", "Exact 0%") else "+%$pct",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text(
                    text = str(
                        "Not: Günün geçerli sayılması için en az 1 öğün kaydedilmiş olmalıdır.",
                        "Note: At least 1 meal must be logged for a day to qualify."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        }

        // Duration Selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = if (form.mode == ChallengeMode.COOP) {
                    str("Hedef Süresi (Erken Bitirirseniz Hemen Kazanılır)", "Goal Window (Unlocks Early if Completed)")
                } else {
                    str("Challenge Süresi (Haftalık Tur Puanlamalı)", "Duration (Weekly Round Scoring)")
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChallengeDurationPreset.entries.forEach { preset ->
                    val selected = form.durationPreset == preset
                    FilterChip(
                        selected = selected,
                        onClick = {
                            dismissKeyboard()
                            onIntent(ChallengeIntent.OnDurationPresetSelected(preset))
                        },
                        label = { Text(preset.localizedTitle(lang), fontWeight = FontWeight.SemiBold) }
                    )
                }
            }
            if (form.durationPreset == ChallengeDurationPreset.CUSTOM) {
                OutlinedTextField(
                    value = form.customWeeksInput,
                    onValueChange = { onIntent(ChallengeIntent.OnCustomWeeksChanged(it)) },
                    label = { Text(str("Özel hafta sayısı (1 - 52)", "Custom weeks (1 - 52)")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }

        // Friend Multi-Select
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = str("Arkadaş Seç", "Select Friends"),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (selectedCount >= 2) Color(0xFFA855F7).copy(alpha = 0.16f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedCount >= 2) Icons.Rounded.Group else Icons.Rounded.Person,
                            contentDescription = null,
                            tint = if (selectedCount >= 2) Color(0xFFA855F7) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = when {
                                selectedCount == 0 -> str("En az 1 kişi", "Pick 1+")
                                form.mode == ChallengeMode.COOP -> str("Ortak (${selectedCount + 1} Kişi)", "Co-op (${selectedCount + 1})")
                                selectedCount == 1 -> str("1v1 Düello", "1v1 Duel")
                                else -> str("Grup (${selectedCount + 1} Kişi)", "Group (${selectedCount + 1})")
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selectedCount >= 2) Color(0xFFA855F7) else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (friends.size > 4) {
                OutlinedTextField(
                    value = form.friendSearchQuery,
                    onValueChange = { onIntent(ChallengeIntent.OnFriendSearchQueryChanged(it)) },
                    placeholder = { Text(str("Arkadaş ara...", "Search friends...")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            if (isLoadingFriends) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            } else {
                val filteredFriends = friends.filter { f ->
                    val q = form.friendSearchQuery.trim()
                    q.isBlank() || f.name.contains(q, ignoreCase = true) || f.username.contains(q, ignoreCase = true)
                }
                if (filteredFriends.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = str(
                                "Henüz arkadaşın yok. Profil > Arkadaşlar veya Arena > Liderlik'ten arkadaş ekleyebilirsin.",
                                "No friends yet. Add friends from Profile or Leaderboard first."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        filteredFriends.take(25).forEach { friend ->
                            val isSelected = form.selectedFriendIds.contains(friend.id)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .bounceClick()
                                    .clickable {
                                        dismissKeyboard()
                                        onIntent(ChallengeIntent.OnToggleFriendSelection(friend.id))
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.18f else 0.12f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AvatarImage(
                                        profileImageUrl = friend.profileImageUrl,
                                        fallbackInitial = friend.name,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = friend.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (friend.username.isNotBlank()) {
                                            Text(
                                                text = "@${friend.username}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = HealthColors.OnPrimary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Optional Title & Note
        OutlinedTextField(
            value = form.title,
            onValueChange = { onIntent(ChallengeIntent.OnTitleChanged(it)) },
            label = { Text(str("Challenge Başlığı (isteğe bağlı)", "Challenge Title (optional)")) },
            placeholder = {
                Text(
                    if (form.type == ChallengeType.WORKOUT_DAYS) {
                        str("Örn: Yaz Fitliği Düellosu", "e.g. Summer Fitness Duel")
                    } else {
                        str("Örn: Temiz Beslenme Serisi", "e.g. Clean Nutrition Streak")
                    }
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        OutlinedTextField(
            value = form.note,
            onValueChange = { onIntent(ChallengeIntent.OnNoteChanged(it)) },
            label = { Text(str("Ek Motivasyon Notu (isteğe bağlı)", "Extra Note (optional)")) },
            placeholder = { Text(str("Örn: Akşamları yürüyüşle destekleyelim 💪", "e.g. Let's stay consistent every evening 💪")) },
            maxLines = 2,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        if (!errorMessage.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Button(
            onClick = {
                dismissKeyboard()
                onIntent(ChallengeIntent.OnSubmitCreate)
            },
            enabled = !isSubmitting && selectedCount > 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = HealthColors.OnPrimary
            )
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = HealthColors.OnPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = str("Davet Gönder", "Send Challenge Invite"),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun QuickTemplateChip(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .bounceClick()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
