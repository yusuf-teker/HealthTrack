package com.yusufteker.healthtrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.yusufteker.healthtrack.core.utils.buildCalendarMonthGrid
import com.yusufteker.healthtrack.core.utils.formatDisplayDateTr
import com.yusufteker.healthtrack.core.utils.getLocalizedMonthNamesShort
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.core.utils.parseYearMonth
import com.yusufteker.healthtrack.core.utils.shiftYearMonth
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str

/**
 * Stitch Luxury KMP calendar date-picker dialog allowing quick jumping to any past or future date.
 */
@Composable
fun HealthDatePickerDialog(
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    markedDates: Set<String> = emptySet()
) {
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()
    val todayIso = remember { getTodayIso() }
    val todayYearMonth = remember(todayIso) { parseYearMonth(todayIso) }

    var displayedYearMonth by remember(selectedDate) {
        mutableStateOf(parseYearMonth(selectedDate))
    }
    var isMonthYearPickerMode by remember { mutableStateOf(false) }

    val grid = remember(displayedYearMonth, lang) {
        buildCalendarMonthGrid(
            year = displayedYearMonth.first,
            month = displayedYearMonth.second,
            language = lang
        )
    }
    val shortMonthNames = remember(lang) { getLocalizedMonthNamesShort(lang) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            shape = RoundedCornerShape(28.dp),
            color = if (isDark) Color(0xFF0E1422) else HealthColors.SurfaceLight,
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        HealthColors.Primary.copy(alpha = 0.50f),
                        Color.White.copy(alpha = if (isDark) 0.14f else 0.55f),
                        HealthColors.PrimaryGlow.copy(alpha = 0.35f)
                    )
                )
            ),
            tonalElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // ── Header Row ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(HealthColors.Primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column {
                            Text(
                                text = str("Tarih Seç", "Select Date"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = formatDisplayDateTr(selectedDate, lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = str("Kapat", "Close"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // ── Month / Year Navigation Bar ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            displayedYearMonth = if (isMonthYearPickerMode) {
                                (displayedYearMonth.first - 1).coerceAtLeast(1900) to displayedYearMonth.second
                            } else {
                                shiftYearMonth(displayedYearMonth.first, displayedYearMonth.second, -1)
                            }
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isDark) HealthColors.SurfaceContainerHigh else HealthColors.SurfaceVariantLight)
                            .bounceClick()
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = if (isMonthYearPickerMode) {
                                str("Önceki Yıl", "Previous Year")
                            } else {
                                str("Önceki Ay", "Previous Month")
                            },
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        onClick = { isMonthYearPickerMode = !isMonthYearPickerMode },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isMonthYearPickerMode) {
                            HealthColors.Primary.copy(alpha = if (isDark) 0.18f else 0.12f)
                        } else {
                            if (isDark) HealthColors.SurfaceContainerLow else HealthColors.SurfaceVariantLight.copy(alpha = 0.7f)
                        },
                        modifier = Modifier.bounceClick()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isMonthYearPickerMode) "${displayedYearMonth.first}" else grid.monthTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isMonthYearPickerMode) HealthColors.Primary else MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = if (isMonthYearPickerMode) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = str("Ay ve Yıl Seçici", "Month and Year Picker"),
                                modifier = Modifier.size(16.dp),
                                tint = if (isMonthYearPickerMode) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            displayedYearMonth = if (isMonthYearPickerMode) {
                                (displayedYearMonth.first + 1).coerceAtMost(2100) to displayedYearMonth.second
                            } else {
                                shiftYearMonth(displayedYearMonth.first, displayedYearMonth.second, 1)
                            }
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isDark) HealthColors.SurfaceContainerHigh else HealthColors.SurfaceVariantLight)
                            .bounceClick()
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = if (isMonthYearPickerMode) {
                                str("Sonraki Yıl", "Next Year")
                            } else {
                                str("Sonraki Ay", "Next Month")
                            },
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // ── Calendar Body ──
                if (!isMonthYearPickerMode) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onHorizontalSwipe(
                                onSwipeLeft = {
                                    displayedYearMonth = shiftYearMonth(
                                        displayedYearMonth.first,
                                        displayedYearMonth.second,
                                        1
                                    )
                                },
                                onSwipeRight = {
                                    displayedYearMonth = shiftYearMonth(
                                        displayedYearMonth.first,
                                        displayedYearMonth.second,
                                        -1
                                    )
                                }
                            ),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Weekday Headers (Monday-first)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            grid.weekdayHeaders.forEach { header ->
                                Text(
                                    text = header,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 4.dp),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Week Rows
                        grid.weeks.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                week.forEach { cell ->
                                    val isSelected = cell.dateIso == selectedDate
                                    val isToday = cell.dateIso == todayIso
                                    val isMarked = markedDates.contains(cell.dateIso)

                                    val cellBg = when {
                                        isSelected -> HealthColors.Primary
                                        isToday -> HealthColors.Primary.copy(alpha = if (isDark) 0.16f else 0.12f)
                                        else -> Color.Transparent
                                    }
                                    val cellTextColor = when {
                                        isSelected -> HealthColors.OnPrimary
                                        isToday -> HealthColors.Primary
                                        cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurface
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                    }
                                    val cellBorderModifier = if (!isSelected && isToday) {
                                        Modifier.border(
                                            width = 1.dp,
                                            color = HealthColors.Primary.copy(alpha = 0.65f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                    } else {
                                        Modifier
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(cellBg)
                                            .then(cellBorderModifier)
                                            .clickable {
                                                onDateSelected(cell.dateIso)
                                                onDismiss()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = cell.dayNumber.toString(),
                                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                                fontWeight = when {
                                                    isSelected -> FontWeight.ExtraBold
                                                    isToday -> FontWeight.Bold
                                                    cell.isCurrentMonth -> FontWeight.Medium
                                                    else -> FontWeight.Normal
                                                },
                                                color = cellTextColor
                                            )
                                            if (isMarked) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isSelected) {
                                                                HealthColors.OnPrimary
                                                            } else {
                                                                MaterialTheme.colorScheme.tertiary
                                                            }
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Month Quick-Jump Grid (4 rows x 3 columns)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        shortMonthNames.chunked(3).forEachIndexed { rowIdx, rowMonths ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowMonths.forEachIndexed { colIdx, monthName ->
                                    val monthNumber = rowIdx * 3 + colIdx + 1
                                    val isDisplayedMonth = monthNumber == displayedYearMonth.second
                                    val isCurrentYearAndMonth =
                                        displayedYearMonth.first == todayYearMonth.first &&
                                            monthNumber == todayYearMonth.second

                                    val bg = when {
                                        isDisplayedMonth -> HealthColors.Primary
                                        isDark -> HealthColors.SurfaceContainerLow
                                        else -> HealthColors.SurfaceVariantLight.copy(alpha = 0.7f)
                                    }
                                    val borderMod = if (!isDisplayedMonth && isCurrentYearAndMonth) {
                                        Modifier.border(
                                            width = 1.dp,
                                            color = HealthColors.Primary.copy(alpha = 0.65f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                    } else {
                                        Modifier
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(bg)
                                            .then(borderMod)
                                            .clickable {
                                                displayedYearMonth = displayedYearMonth.first to monthNumber
                                                isMonthYearPickerMode = false
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = monthName,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (isDisplayedMonth) FontWeight.Bold else FontWeight.Medium,
                                            color = when {
                                                isDisplayedMonth -> HealthColors.OnPrimary
                                                isCurrentYearAndMonth -> HealthColors.Primary
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Footer Row ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            onDateSelected(todayIso)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = HealthColors.Primary.copy(alpha = if (isDark) 0.18f else 0.12f),
                        modifier = Modifier.bounceClick()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Today,
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = str("Bugüne Git", "Go to Today"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = HealthColors.Primary
                            )
                        }
                    }

                    TextButton(onClick = onDismiss) {
                        Text(
                            text = str("Kapat", "Close"),
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
