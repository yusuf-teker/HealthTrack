package com.yusufteker.healthtrack.feature.mealplanner.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.MealPlannerQuotaAction
import com.yusufteker.healthtrack.core.model.MealPlannerWeeklyQuota
import com.yusufteker.healthtrack.core.utils.formatDayMonthYear
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str

private val QuotaProGold = Color(0xFFF59E0B)
private val QuotaProPink = Color(0xFFEC4899)
private val QuotaAvailableGreen = Color(0xFF10B981)

@Composable
fun MealPlannerProQuotaDialog(
    action: MealPlannerQuotaAction,
    quota: MealPlannerWeeklyQuota,
    hasPremiumUpgradeFlow: Boolean,
    onUpgradeToPro: () -> Unit,
    onDismiss: () -> Unit
) {
    val language = appLang()
    val resetDateLabel = quota.nextResetDateIso
        .takeIf { it.isNotBlank() }
        ?.let { formatDayMonthYear(it, language) }

    val title = when (action) {
        MealPlannerQuotaAction.NEW_PLAN -> str(
            "Haftalık Yeni Plan Kotan Doldu",
            "Weekly Plan Quota Reached"
        )
        MealPlannerQuotaAction.SWAP_MEAL -> str(
            "Haftalık Değiştir Kotan Doldu",
            "Weekly Meal Swap Quota Reached"
        )
        MealPlannerQuotaAction.INFO -> str(
            "Ne Yesem? Haftalık Kota & Pro",
            "Meal Planner Quota & Pro"
        )
    }

    val bodyText = when (action) {
        MealPlannerQuotaAction.NEW_PLAN -> str(
            "Ücretsiz hesaplarda Ne Yesem? ile haftada 1 yeni haftalık plan oluşturma ve 1 öğün değiştirme hakkı bulunur. Bu haftaki yeni plan hakkını kullandın; yeni planlar oluşturmak için HealthTrack Pro'ya geçmen gerekir.",
            "Free accounts include 1 weekly meal plan creation and 1 meal swap per week in Meal Planner. You have used this week's plan creation quota; upgrade to HealthTrack Pro for unlimited weekly plans."
        )
        MealPlannerQuotaAction.SWAP_MEAL -> str(
            "Ücretsiz hesaplarda haftada 1 kez öğün değiştirme hakkı bulunur ve bu haftaki hakkını kullandın. İstediğin kadar öğün değiştirmek ve sınırsız plan oluşturmak için HealthTrack Pro'ya geçmen gerekir.",
            "Free accounts include 1 meal swap per week, and you have already used this week's swap. Upgrade to HealthTrack Pro to swap meals and generate new plans without limits."
        )
        MealPlannerQuotaAction.INFO -> str(
            "Ücretsiz kullanıcılar haftada 1 yeni haftalık plan oluşturabilir ve 1 öğün değiştirebilir. HealthTrack Pro ile tüm haftalık plan ve öğün değiştirme limitleri kalkar.",
            "Free users can create 1 weekly meal plan and swap 1 meal per week. With HealthTrack Pro, all weekly plan and meal swap limits are removed."
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.imePadding(),
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                QuotaProGold.copy(alpha = 0.22f),
                                QuotaProPink.copy(alpha = 0.18f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = QuotaProGold,
                    modifier = Modifier.size(30.dp)
                )
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = bodyText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, QuotaProGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuotaMetricRow(
                            icon = Icons.Default.AutoAwesome,
                            title = str("Yeni Plan Hakkı", "Weekly Plan Quota"),
                            remaining = quota.plansRemaining,
                            limit = quota.weeklyPlanLimit
                        )
                        QuotaMetricRow(
                            icon = Icons.Default.SwapHoriz,
                            title = str("Öğün Değiştir Hakkı", "Meal Swap Quota"),
                            remaining = quota.swapsRemaining,
                            limit = quota.weeklySwapLimit
                        )
                    }
                }

                if (!resetDateLabel.isNullOrBlank()) {
                    Text(
                        text = str(
                            "Ücretsiz haftalık hakların $resetDateLabel Pazartesi yenilenir.",
                            "Your free weekly quota resets on Monday, $resetDateLabel."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (hasPremiumUpgradeFlow) {
                Button(
                    onClick = onUpgradeToPro,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = QuotaProGold,
                        contentColor = Color.Black
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = str("HealthTrack Pro'ya Geç", "Upgrade to Pro"),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            } else {
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HealthColors.Primary,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = str("Anladım", "Got It"),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = if (hasPremiumUpgradeFlow) {
            {
                TextButton(onClick = onDismiss) {
                    Text(str("Kapat", "Close"))
                }
            }
        } else null
    )
}

@Composable
private fun QuotaMetricRow(
    icon: ImageVector,
    title: String,
    remaining: Int,
    limit: Int
) {
    val hasRemaining = remaining > 0
    val statusColor = if (hasRemaining) QuotaAvailableGreen else QuotaProGold
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = statusColor,
                modifier = Modifier.size(17.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = str(
                        "$remaining / $limit hak kalan",
                        "$remaining / $limit left this week"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = QuotaProGold.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, QuotaProGold.copy(alpha = 0.4f))
        ) {
            Text(
                text = str("Pro: Sınırsız", "Pro: Unlimited"),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = QuotaProGold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}
