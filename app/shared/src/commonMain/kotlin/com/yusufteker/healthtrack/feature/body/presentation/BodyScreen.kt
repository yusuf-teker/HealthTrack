package com.yusufteker.healthtrack.feature.body.presentation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.feature.body.presentation.components.Body3DViewer
import com.yusufteker.healthtrack.feature.body.presentation.components.BodyCustomizationAccordions
import com.yusufteker.healthtrack.feature.body.presentation.components.BodyMetricsBentoRow
import com.yusufteker.healthtrack.feature.body.presentation.components.BodyWaterProteinBentoRow
import com.yusufteker.healthtrack.feature.body.presentation.components.formatOneDecimal
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.ScreenInfoBottomSheet
import com.yusufteker.healthtrack.ui.components.ScreenInfoIconButton
import com.yusufteker.healthtrack.ui.components.ScreenInfoItem
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Pure, stateless "Vücudum" (My Body) bio-telemetry & 3D body transformation screen.
 *
 * Layout:
 * 1. Pinned Top Bar with BMI badge and Info button (opens reusable [ScreenInfoBottomSheet]).
 * 2. Full-width 3D Studio Chamber with floating Daily Water/Protein pods (left) and Muscle/Fat (right).
 * 3. History Transformation Timeline Slider (earliest record -> today).
 * 4. Height & Weight Bento Row (read-only from profile / weight records).
 * 5. Collapsible Regional Measurements & Daily Water/Protein Average Accordions.
 */
@Composable
fun BodyScreen(
    state: BodyState,
    onIntent: (BodyIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    var showInfoSheet by remember { mutableStateOf(false) }

    val bgGradient = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0A0E17),
                Color(0xFF0D1422),
                HealthColors.BackgroundDark
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF0F4FA),
                Color(0xFFF6F9FD),
                HealthColors.BackgroundLight
            )
        )
    }

    val (bmiCategoryLabel, bmiBadgeColor) = when {
        state.bmi < 18.5f -> str("Zayıf", "Underweight") to Color(0xFF38BDF8)
        state.bmi < 25.0f -> str("İdeal", "Healthy") to HealthColors.NutrientFiber
        state.bmi < 30.0f -> str("Fazla Kilolu", "Elevated") to HealthColors.NutrientCarbs
        else -> str("Yüksek", "High") to Color(0xFFFB7185)
    }

    if (showInfoSheet) {
        ScreenInfoBottomSheet(
            title = str("Vücudum Ekranı Nasıl Çalışır?", "How My Body Works"),
            subtitle = str(
                "3D vücut analizin ve kişisel ölçümlerin hakkında",
                "About your 3D body analysis & personal measurements"
            ),
            items = listOf(
                ScreenInfoItem(
                    icon = Icons.Rounded.AccessibilityNew,
                    title = str("Otomatik 3D Vücut Modeli", "Automatic 3D Body Model"),
                    description = str(
                        "Özel bir ölçü girmezsen 3D modelin; profilindeki boy ve cinsiyet ile kilo kayıtlarındaki kilo, yağ oranı ve kas oranına göre otomatik olarak oluşturulur.",
                        "If you don't enter custom measurements, your 3D model is automatically generated from your profile's height and gender along with your weight, body fat %, and muscle % logs."
                    ),
                    accentColor = HealthColors.PrimaryGlow
                ),
                ScreenInfoItem(
                    icon = Icons.Rounded.Straighten,
                    title = str("İsteğe Bağlı Bölgesel Ölçüler", "Optional Regional Measurements"),
                    description = str(
                        "İstersen Bölgesel Ölçümler bölümünü açıp göğüs, bel, kalça, kol, bacak ve baldır ölçülerini cm cinsinden girebilir; dilediğinde tek dokunuşla önerilen değerlere sıfırlayabilirsin.",
                        "You can expand Regional Measurements to enter custom chest, waist, hip, arm, thigh, and calf sizes in cm, or reset to recommended values anytime."
                    ),
                    accentColor = HealthColors.NutrientFiber
                ),
                ScreenInfoItem(
                    icon = Icons.Rounded.WaterDrop,
                    title = str("Günlük Su & Protein Ortalaması", "Daily Water & Protein Average"),
                    description = str(
                        "Su ve protein göstergeleri varsayılan olarak uygulamaya girdiğin günlük kayıtlardan beslenir. Her öğününü girmiyorsan alttaki bölümden kendi ortalama değerlerini seçebilirsin.",
                        "Water and protein gauges use your logged daily intake by default. If you don't log every meal, you can set your own daily averages in the collapsible section below."
                    ),
                    accentColor = Color(0xFF38BDF8)
                ),
                ScreenInfoItem(
                    icon = Icons.Rounded.Timeline,
                    title = str("Geçmişten Bugüne Değişim", "Transformation Over Time"),
                    description = str(
                        "Kilo sekmesine farklı tarihlerde kayıt ekledikçe zaman çizelgesi kaydırıcısı aktif olur ve ilk kaydından bugüne vücut değişimini 3D olarak izleyebilirsin.",
                        "As you log weights on different dates, the timeline slider unlocks so you can scrub from your first record to today and watch your 3D body change."
                    ),
                    accentColor = HealthColors.NutrientCarbs
                )
            ),
            onDismiss = { showInfoSheet = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bgGradient)
            .clearFocusOnTap()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // ── Pinned Top Navigation Bar ────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onIntent(BodyIntent.OnBackPressed) },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.75f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = str("Geri", "Back"),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = str("Vücudum", "My Body"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "BMI ${formatOneDecimal(state.bmi)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(bmiBadgeColor.copy(alpha = if (isDark) 0.18f else 0.14f))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = bmiCategoryLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = bmiBadgeColor
                            )
                        }
                    }
                }
            }

            // Info Button (opens ScreenInfoBottomSheet)
            ScreenInfoIconButton(
                onClick = { showInfoSheet = true },
                contentDescription = str("Ekran Bilgisi", "Screen Info")
            )
        }

        // ── Smooth Vertically Scrollable Studio Content ──────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── 1. Full-Width 3D Studio Character Chamber ────────────────────
            BodyStudioHeroChamber(state = state)

            // ── 2. Past-to-Present Body Transformation Timeline Slider ───────
            BodyHistoryTimelineCard(
                state = state,
                onSelectIndex = { idx -> onIntent(BodyIntent.OnSelectHistoryIndex(idx)) }
            )

            // ── 3. Height & Weight Bento Row (Read-Only from Profile/Weight) ─
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = str("Temel Ölçüler", "Core Metrics"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = str(
                            "Yağsız ${formatOneDecimal(state.leanMassKg)} kg",
                            "Lean ${formatOneDecimal(state.leanMassKg)} kg"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = HealthColors.PrimaryGlow
                    )
                }

                BodyMetricsBentoRow(state = state)
                BodyWaterProteinBentoRow(state = state)
            }

            // ── 4. Collapsible Regional Measurements & Water/Protein Accordions
            BodyCustomizationAccordions(
                state = state,
                onIntent = onIntent
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun BodyStudioHeroChamber(
    state: BodyState
) {
    val isDark = LocalIsDarkTheme.current
    val chamberBg = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0D1422),
                Color(0xFF111C2E),
                Color(0xFF0A101B)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFEAF1FA),
                Color(0xFFF6F9FE),
                Color(0xFFE3ECF6)
            )
        )
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        borderGradient = listOf(
            HealthColors.PrimaryGlow.copy(alpha = if (isDark) 0.34f else 0.26f),
            Color.White.copy(alpha = if (isDark) 0.06f else 0.45f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(chamberBg)
                .padding(12.dp)
        ) {
            // ── Center 3D Studio Canvas ──────────────────────────────────────
            val accentColor = HealthColors.PrimaryGlow
            val accentHex = remember(accentColor) {
                val r = (accentColor.red * 255f).roundToInt().coerceIn(0, 255)
                val g = (accentColor.green * 255f).roundToInt().coerceIn(0, 255)
                val b = (accentColor.blue * 255f).roundToInt().coerceIn(0, 255)
                fun hex2(v: Int): String = v.toString(16).padStart(2, '0')
                "#${hex2(r)}${hex2(g)}${hex2(b)}"
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(345.dp),
                contentAlignment = Alignment.Center
            ) {
                Body3DViewer(
                    state = state,
                    isDark = isDark,
                    accentHex = accentHex,
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // ── Body Composition Segmented Ratio Bar ─────────────────────────
            BodyCompositionRatioBar(state = state)
        }
    }
}

@Composable
private fun BodyHistoryTimelineCard(
    state: BodyState,
    onSelectIndex: (Int) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderGradient = listOf(
            HealthColors.PrimaryGlow.copy(alpha = if (isDark) 0.28f else 0.22f),
            HealthColors.NutrientCarbs.copy(alpha = 0.08f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timeline,
                        contentDescription = null,
                        tint = HealthColors.PrimaryGlow,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = str("Vücut Değişim Çizelgesi", "Body Transformation Timeline"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (state.hasHistoryTimeline) {
                    val delta = state.weightDeltaFromFirstKg ?: 0f
                    val deltaSign = if (delta > 0.05f) "+" else if (delta < -0.05f) "-" else ""
                    val deltaColor = when {
                        delta < -0.1f -> HealthColors.NutrientFiber
                        delta > 0.1f -> Color(0xFF38BDF8)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(deltaColor.copy(alpha = if (isDark) 0.16f else 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (abs(delta) < 0.05f) {
                                str("Başlangıç", "Start")
                            } else {
                                "$deltaSign${formatOneDecimal(abs(delta))} kg"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = deltaColor
                        )
                    }
                }
            }

            if (state.hasHistoryTimeline) {
                val maxIndex = state.historyTimeline.lastIndex
                val firstDate = formatShortTurkishDate(state.historyTimeline.first().dateIso)
                val lastDate = formatShortTurkishDate(state.historyTimeline.last().dateIso)
                val selectedDate = state.selectedSnapshotDateIso?.let { formatShortTurkishDate(it) } ?: lastDate

                TimelineScrubberTrack(
                    totalSteps = state.historyTimeline.size,
                    selectedIndex = state.selectedHistoryIndex,
                    onSelectIndex = onSelectIndex,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = firstDate,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (state.isViewingHistory) {
                            "$selectedDate • ${formatOneDecimal(state.weightKg)} kg"
                        } else {
                            "${str("Güncel", "Current")} ($selectedDate)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = HealthColors.PrimaryGlow
                    )
                    Text(
                        text = lastDate,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Text(
                    text = str(
                        "Kilo sekmesine en az 2 farklı tarihte kayıt eklediğinde geçmişten bugüne vücut değişimini buradan kaydırarak izleyebilirsin.",
                        "Log your weight on at least 2 different dates in the Weight tab to scrub through your 3D body transformation over time."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TimelineScrubberTrack(
    totalSteps: Int,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val maxIndex = (totalSteps - 1).coerceAtLeast(1)
    val targetFraction = (selectedIndex.toFloat() / maxIndex.toFloat()).coerceIn(0f, 1f)
    val animFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 160),
        label = "timelineFraction"
    )
    val accent = HealthColors.PrimaryGlow
    val trackBg = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFF0F172A).copy(alpha = 0.09f)
    val tickColor = if (isDark) Color.White.copy(alpha = 0.16f) else Color(0xFF0F172A).copy(alpha = 0.14f)

    Canvas(
        modifier = modifier
            .pointerInput(maxIndex) {
                detectTapGestures { offset ->
                    val pad = 14.dp.toPx()
                    val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                    val frac = ((offset.x - pad) / usable).coerceIn(0f, 1f)
                    onSelectIndex((frac * maxIndex).roundToInt().coerceIn(0, maxIndex))
                }
            }
            .pointerInput(maxIndex) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val pad = 14.dp.toPx()
                    val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                    val frac = ((change.position.x - pad) / usable).coerceIn(0f, 1f)
                    onSelectIndex((frac * maxIndex).roundToInt().coerceIn(0, maxIndex))
                }
            }
    ) {
        val pad = 14.dp.toPx()
        val cy = size.height * 0.5f
        val startX = pad
        val endX = size.width - pad
        val trackW = (endX - startX).coerceAtLeast(1f)
        val trackH = 6.dp.toPx()

        // Ruler micro-ticks along the track
        val tickCount = 24
        for (i in 0..tickCount) {
            val tx = startX + (i / tickCount.toFloat()) * trackW
            val isMajor = i % 6 == 0
            val halfH = if (isMajor) 8.dp.toPx() else 4.5.dp.toPx()
            drawLine(
                color = tickColor,
                start = Offset(tx, cy - halfH),
                end = Offset(tx, cy + halfH),
                strokeWidth = if (isMajor) 1.4.dp.toPx() else 1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Base inactive pill track
        drawRoundRect(
            color = trackBg,
            topLeft = Offset(startX, cy - trackH * 0.5f),
            size = Size(trackW, trackH),
            cornerRadius = CornerRadius(trackH, trackH)
        )

        // Active gradient track up to selected milestone
        val activeW = (trackW * animFraction).coerceAtLeast(0f)
        if (activeW > 1f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(HealthColors.Primary, accent),
                    startX = startX,
                    endX = startX + activeW
                ),
                topLeft = Offset(startX, cy - trackH * 0.5f),
                size = Size(activeW, trackH),
                cornerRadius = CornerRadius(trackH, trackH)
            )
        }

        // Milestone dots for each recorded weight date (if <= 20 points so it stays clean)
        if (totalSteps <= 20) {
            for (i in 0 until totalSteps) {
                val nx = startX + (i.toFloat() / maxIndex.toFloat()) * trackW
                val passed = i <= selectedIndex
                drawCircle(
                    color = if (passed) accent else trackColorForNode(isDark),
                    radius = if (i == 0 || i == maxIndex) 3.8.dp.toPx() else 2.6.dp.toPx(),
                    center = Offset(nx, cy)
                )
            }
        }

        // Luminous tactile thumb pod
        val thumbX = startX + activeW
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.36f), Color.Transparent),
                center = Offset(thumbX, cy),
                radius = 16.dp.toPx()
            ),
            radius = 16.dp.toPx(),
            center = Offset(thumbX, cy)
        )
        drawCircle(
            color = if (isDark) Color(0xFF0F172A) else Color.White,
            radius = 10.dp.toPx(),
            center = Offset(thumbX, cy)
        )
        drawCircle(
            color = accent,
            radius = 6.5.dp.toPx(),
            center = Offset(thumbX, cy)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.9f),
            radius = 2.4.dp.toPx(),
            center = Offset(thumbX, cy)
        )
    }
}

private fun trackColorForNode(isDark: Boolean): Color =
    if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)

private fun formatShortTurkishDate(isoDate: String): String {
    val parts = isoDate.split("-")
    if (parts.size != 3) return isoDate
    val day = parts[2].toIntOrNull() ?: return isoDate
    val month = parts[1].toIntOrNull() ?: return isoDate
    val yearShort = parts[0].takeLast(2)
    val monthNames = listOf(
        "Oca", "Şub", "Mar", "Nis", "May", "Haz",
        "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"
    )
    val mLabel = monthNames.getOrNull(month - 1) ?: parts[1]
    return "$day $mLabel '$yearShort"
}

@Composable
private fun BodyCompositionRatioBar(state: BodyState) {
    val muscleWeight = state.musclePercent.coerceAtLeast(10f)
    val fatWeight = state.bodyFatPercent.coerceAtLeast(4f)
    val otherWeight = state.otherMassPercent.coerceAtLeast(8f)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50)),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(muscleWeight)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(HealthColors.NutrientFiber)
            )
            Box(
                modifier = Modifier
                    .weight(fatWeight)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(HealthColors.NutrientCarbs)
            )
            Box(
                modifier = Modifier
                    .weight(otherWeight)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF38BDF8))
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLegendItem(
                color = HealthColors.NutrientFiber,
                label = "${str("Kas", "Muscle")} %${state.musclePercent.roundToInt()}"
            )
            CompositionLegendItem(
                color = HealthColors.NutrientCarbs,
                label = "${str("Yağ", "Fat")} %${state.bodyFatPercent.roundToInt()}"
            )
            CompositionLegendItem(
                color = Color(0xFF38BDF8),
                label = "${str("Su & Kemik", "Water & Bone")} %${state.otherMassPercent.roundToInt()}"
            )
        }
    }
}

@Composable
private fun CompositionLegendItem(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
