package com.yusufteker.healthtrack.feature.workoutplanner.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yusufteker.healthtrack.core.model.ProgramCreationMode
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.WorkoutProgramDashboard
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.WorkoutWizardEnvironmentStep
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.WorkoutWizardEquipmentStep
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.WorkoutWizardModeAndGoalStep
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutPlannerScreen(
    state: WorkoutPlannerState,
    onIntent: (WorkoutPlannerIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { onIntent(WorkoutPlannerIntent.OnBackPressed) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = str("Geri", "Back")
                            )
                        }
                        Text(
                            text = if (state.mode == WorkoutPlannerMode.WIZARD) {
                                if (state.isEditingEquipmentOnly) {
                                    str("Ekipman Envanterim", "My Equipment Gear")
                                } else {
                                    str("Antrenman Planlayıcı", "Workout Planner")
                                }
                            } else {
                                str("Antrenman Programım", "My Workout Program")
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        IconButton(onClick = { onIntent(WorkoutPlannerIntent.OnCloseClicked) }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = str("Kapat", "Close")
                            )
                        }
                    }

                    if (state.mode == WorkoutPlannerMode.WIZARD && !state.isEditingEquipmentOnly) {
                        val progress = state.wizardStep.stepNumber / 3f
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape),
                            color = HealthColors.Primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (state.mode == WorkoutPlannerMode.WIZARD) {
                AnimatedVisibility(
                    visible = !WindowInsets.isImeVisible,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        tonalElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (state.wizardStep != WorkoutWizardStep.MODE_AND_GOAL && !state.isEditingEquipmentOnly) {
                                OutlinedButton(
                                    onClick = { onIntent(WorkoutPlannerIntent.OnBackPressed) },
                                    modifier = Modifier.weight(0.9f),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(str("Geri", "Back"))
                                }
                            }

                            val isFinalStep = state.wizardStep == WorkoutWizardStep.EQUIPMENT_AND_WEIGHTS
                            Button(
                                onClick = {
                                    if (isFinalStep) {
                                        onIntent(WorkoutPlannerIntent.OnGenerateOrSaveWizard)
                                    } else {
                                        onIntent(WorkoutPlannerIntent.OnNextWizardStep)
                                    }
                                },
                                modifier = Modifier.weight(1.4f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = HealthColors.Primary)
                            ) {
                                Icon(
                                    imageVector = if (isFinalStep) {
                                        if (state.isEditingEquipmentOnly) Icons.Default.Check else Icons.Default.AutoAwesome
                                    } else {
                                        Icons.Default.Check
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        state.isEditingEquipmentOnly -> str("Ekipmanları Kaydet", "Save Equipment")
                                        isFinalStep && state.creationMode == ProgramCreationMode.AI_SMART ->
                                            str("Programı Oluştur", "Generate Program")
                                        isFinalStep ->
                                            str("Boş Şablonu Aç", "Create Template")
                                        else -> str("Devam Et", "Continue")
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .clearFocusOnTap()
        ) {
            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = HealthColors.Primary)
                    }
                }
                state.mode == WorkoutPlannerMode.WIZARD -> {
                    when (state.wizardStep) {
                        WorkoutWizardStep.MODE_AND_GOAL -> WorkoutWizardModeAndGoalStep(
                            state = state,
                            onIntent = onIntent
                        )
                        WorkoutWizardStep.ENVIRONMENT_AND_DAYS -> WorkoutWizardEnvironmentStep(
                            state = state,
                            onIntent = onIntent
                        )
                        WorkoutWizardStep.EQUIPMENT_AND_WEIGHTS -> WorkoutWizardEquipmentStep(
                            state = state,
                            onIntent = onIntent
                        )
                    }
                }
                state.activeProgram != null -> {
                    WorkoutProgramDashboard(
                        program = state.activeProgram,
                        state = state,
                        onIntent = onIntent
                    )
                }
                else -> {
                    WorkoutWizardModeAndGoalStep(state = state, onIntent = onIntent)
                }
            }
        }
    }
}
