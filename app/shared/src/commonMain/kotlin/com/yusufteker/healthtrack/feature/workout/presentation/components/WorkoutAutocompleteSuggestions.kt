package com.yusufteker.healthtrack.feature.workout.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.model.displayTitle
import com.yusufteker.healthtrack.core.utils.normalizeSearchText
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.theme.strFmt
import com.yusufteker.healthtrack.ui.components.bounceClick

enum class WorkoutAutocompleteSource(val labelTr: String, val labelEn: String) {
    HISTORY("Geçmiş", "Recent"),
    PRESET("Öneri", "Preset");

    fun localizedLabel(language: AppLanguage): String = trEn(labelTr, labelEn, language)
}

data class WorkoutAutocompleteCandidate(
    val id: String,
    val activityName: String,
    val lastDurationMinutes: Int? = null,
    val lastCaloriesBurned: Int? = null,
    val source: WorkoutAutocompleteSource
)

private val durationPrefixRegex = Regex(
    """^(?:yaklaşık\s+|about\s+)?\d+(?:[.,]\d+)?\s*(?:dk|dakika|min|mins|minute|minutes|saat|sa|hr|hrs|hour|hours)\s+""",
    RegexOption.IGNORE_CASE
)
private val durationSuffixRegex = Regex(
    """\s+\d+(?:[.,]\d+)?\s*(?:dk|dakika|min|mins|minute|minutes|saat|sa|hr|hrs|hour|hours)$""",
    RegexOption.IGNORE_CASE
)
private val leadingNumberOnlyRegex = Regex("""^(\d+(?:[.,]\d+)?(?:\s*(?:dk|dakika|min|saat))?\s+)(.+)$""", RegexOption.IGNORE_CASE)

/**
 * Strips leading/trailing duration tokens (e.g. "30 dk Eliptik bisiklet" -> "Eliptik bisiklet")
 * so the user can pick the activity name and enter their own minutes freely.
 */
fun stripWorkoutDuration(raw: String): String {
    var cleaned = raw.trim()
    cleaned = cleaned.replace(durationPrefixRegex, "").trim()
    cleaned = cleaned.replace(durationSuffixRegex, "").trim()
    return cleaned.replaceFirstChar { it.uppercaseChar() }
}

/**
 * Builds the text to place in the workout input when the user picks an autocomplete item.
 * - If the user typed "el", fills "Eliptik bisiklet " so they can type minutes immediately.
 * - If the user typed "40 el" or "40 dk el", preserves the duration: "40 dk Eliptik bisiklet".
 */
fun applyWorkoutAutocompleteSelection(
    currentQuery: String,
    selectedActivityName: String,
    language: AppLanguage
): String {
    val trimmed = currentQuery.trim()
    val leadMatch = leadingNumberOnlyRegex.find(trimmed)
    if (leadMatch != null) {
        val rawPrefix = leadMatch.groupValues[1].trim()
        val hasUnit = Regex("""(?:dk|dakika|min|saat)""", RegexOption.IGNORE_CASE).containsMatchIn(rawPrefix)
        val normalizedPrefix = if (hasUnit) rawPrefix else "$rawPrefix ${trEn("dk", "min", language)}"
        return "$normalizedPrefix $selectedActivityName"
    }
    return "$selectedActivityName "
}

private data class WorkoutPresetSeed(val tr: String, val en: String)

private val commonWorkoutPresets = listOf(
    WorkoutPresetSeed("Eliptik bisiklet", "Elliptical trainer"),
    WorkoutPresetSeed("Koşu bandı", "Treadmill run"),
    WorkoutPresetSeed("Tempolu yürüyüş", "Brisk walking"),
    WorkoutPresetSeed("Ağırlık antrenmanı", "Weight training"),
    WorkoutPresetSeed("Yüzme", "Swimming"),
    WorkoutPresetSeed("Bisiklet", "Cycling"),
    WorkoutPresetSeed("Spinning", "Spinning"),
    WorkoutPresetSeed("Pilates", "Pilates"),
    WorkoutPresetSeed("Yoga", "Yoga"),
    WorkoutPresetSeed("HIIT kardiyo", "HIIT cardio"),
    WorkoutPresetSeed("Kürek çekme", "Rowing machine"),
    WorkoutPresetSeed("İp atlama", "Jump rope"),
    WorkoutPresetSeed("Merdiven çıkma", "Stair climber"),
    WorkoutPresetSeed("Futbol", "Football"),
    WorkoutPresetSeed("Basketbol", "Basketball"),
    WorkoutPresetSeed("Tenis", "Tennis"),
    WorkoutPresetSeed("Kickboks", "Kickboxing"),
    WorkoutPresetSeed("CrossFit", "CrossFit"),
    WorkoutPresetSeed("Doğa yürüyüşü", "Hiking"),
    WorkoutPresetSeed("Esneme & Mobilite", "Stretching & Mobility")
)

fun buildWorkoutAutocompleteSuggestions(
    query: String,
    allWorkouts: List<WorkoutLog>,
    language: AppLanguage
): List<WorkoutAutocompleteCandidate> {
    val trimmed = query.trim()
    if (trimmed.length < 2 || trimmed.contains(",")) return emptyList()

    val searchPart = leadingNumberOnlyRegex.find(trimmed)?.groupValues?.get(2)?.trim() ?: trimmed
    val normalizedQuery = normalizeSearchText(searchPart)
    if (normalizedQuery.length < 2) return emptyList()

    val results = mutableListOf<WorkoutAutocompleteCandidate>()
    val seenNormNames = mutableSetOf<String>()

    // 1. User's past workouts (most recent first, deduplicated by base activity name)
    val sortedHistory = allWorkouts
        .filter { !it.isDeleted && !it.isDailySteps && it.rawText.isNotBlank() }
        .sortedWith(compareByDescending<WorkoutLog> { it.date }.thenByDescending { it.updatedAt })

    for (log in sortedHistory) {
        val rawClean = log.rawText.trim().replace(Regex("""\s+"""), " ")
        val preferredSource = if (rawClean.length in 2..45 && !rawClean.contains(',') && !rawClean.contains('.')) {
            rawClean
        } else {
            log.displayTitle(language).ifBlank { rawClean }
        }
        val baseName = stripWorkoutDuration(preferredSource).ifBlank { preferredSource }
        val normBase = normalizeSearchText(baseName)
        if (normBase.isBlank() || normBase == normalizedQuery) continue
        if (normBase.contains(normalizedQuery) && seenNormNames.add(normBase)) {
            results.add(
                WorkoutAutocompleteCandidate(
                    id = "wauto_hist_${log.id}",
                    activityName = baseName,
                    lastDurationMinutes = log.durationMinutes.takeIf { it > 0 },
                    lastCaloriesBurned = log.caloriesBurned.takeIf { it > 0 },
                    source = WorkoutAutocompleteSource.HISTORY
                )
            )
            if (results.size >= 5) return results
        }
    }

    // 2. Curated common sports presets
    for (preset in commonWorkoutPresets) {
        val label = trEn(preset.tr, preset.en, language)
        val normLabel = normalizeSearchText(label)
        val normTr = normalizeSearchText(preset.tr)
        val normEn = normalizeSearchText(preset.en)
        if (normLabel == normalizedQuery) continue
        if ((normTr.contains(normalizedQuery) || normEn.contains(normalizedQuery)) && seenNormNames.add(normLabel)) {
            results.add(
                WorkoutAutocompleteCandidate(
                    id = "wauto_preset_$normLabel",
                    activityName = label,
                    source = WorkoutAutocompleteSource.PRESET
                )
            )
            if (results.size >= 5) return results
        }
    }

    return results
}

@Composable
fun WorkoutAutocompleteDropdown(
    suggestions: List<WorkoutAutocompleteCandidate>,
    language: AppLanguage,
    onSelect: (WorkoutAutocompleteCandidate) -> Unit,
    modifier: Modifier = Modifier
) {
    if (suggestions.isEmpty()) return
    val isDark = LocalIsDarkTheme.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) Color(0xFF151C2C) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.tertiary.copy(alpha = if (isDark) 0.32f else 0.25f)
        ),
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            suggestions.forEachIndexed { idx, candidate ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(candidate) }
                        .bounceClick()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(
                                    if (candidate.source == WorkoutAutocompleteSource.HISTORY) {
                                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                                    } else {
                                        HealthColors.Primary.copy(alpha = 0.14f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (candidate.source == WorkoutAutocompleteSource.HISTORY) {
                                    Icons.Default.History
                                } else {
                                    Icons.Default.FitnessCenter
                                },
                                contentDescription = null,
                                tint = if (candidate.source == WorkoutAutocompleteSource.HISTORY) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    HealthColors.Primary
                                },
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = candidate.activityName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subText = buildString {
                                append(candidate.source.localizedLabel(language))
                                if (candidate.lastDurationMinutes != null) {
                                    append(" • ")
                                    append(strFmt("Son: {0} dk", "Last: {0} min", candidate.lastDurationMinutes))
                                }
                                if (candidate.lastCaloriesBurned != null) {
                                    append(" (${candidate.lastCaloriesBurned} kcal)")
                                }
                            }
                            Text(
                                text = subText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = str("Seç", "Select"),
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                if (idx < suggestions.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                    )
                }
            }
        }
    }
}
