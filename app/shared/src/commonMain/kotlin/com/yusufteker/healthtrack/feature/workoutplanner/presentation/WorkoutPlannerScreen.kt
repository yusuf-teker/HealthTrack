package com.yusufteker.healthtrack.feature.workoutplanner.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yusufteker.healthtrack.core.model.ProgramCreationMode
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.GuidedWorkoutPlayer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.ShareWorkoutProgramSheet
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.SharedProgramPreviewSheet
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.SharedProgramsInboxSheet
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.WorkoutPlanGeneratingStep
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.WorkoutProgramDashboard
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.WorkoutProgramStudioHub
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.WorkoutWizardDayFocusStep
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.WorkoutWizardEnvironmentStep
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.WorkoutWizardEquipmentStep
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.theme.strFmt
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WorkoutPlannerScreen(
    state: WorkoutPlannerState,
    onIntent: (WorkoutPlannerIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    var isDashboardMenuExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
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
                                when {
                                    state.isEditingEquipmentOnly -> str("Ekipman Envanterim", "My Equipment Gear")
                                    state.wizardStep == WorkoutWizardStep.MODE_AND_GOAL -> str("Program Stüdyosu", "Program Studio")
                                    else -> str("Programı Özelleştir", "Customize Program")
                                }
                            } else {
                                str("Antrenman Programım", "My Workout Program")
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (state.mode == WorkoutPlannerMode.DASHBOARD) {
                            val hasPending = state.pendingSharedCount > 0
                            Box {
                                IconButton(onClick = { isDashboardMenuExpanded = true }) {
                                    Box {
                                        Icon(
                                            imageVector = Icons.Default.MoreVert,
                                            contentDescription = str("Program Menüsü", "Program Menu")
                                        )
                                        if (hasPending) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF10B981))
                                            )
                                        }
                                    }
                                }

                                DropdownMenu(
                                    expanded = isDashboardMenuExpanded,
                                    onDismissRequest = { isDashboardMenuExpanded = false },
                                    shape = RoundedCornerShape(16.dp),
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                                    )
                                ) {
                                    if (state.activeProgram != null) {
                                        DropdownMenuItem(
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.BookmarkAdd,
                                                    contentDescription = null,
                                                    tint = HealthColors.Primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            },
                                            text = {
                                                Text(
                                                    text = str("Programı Kaydet", "Save Program"),
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            },
                                            onClick = {
                                                isDashboardMenuExpanded = false
                                                onIntent(WorkoutPlannerIntent.OnSetSaveProgramDialogOpen(true))
                                            }
                                        )
                                    }

                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Bookmarks,
                                                contentDescription = null,
                                                tint = HealthColors.Primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        },
                                        text = {
                                            Text(
                                                text = str("Kayıtlı Programlar", "Saved Programs"),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        },
                                        trailingIcon = if (state.savedPrograms.isNotEmpty()) {
                                            {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = HealthColors.Primary.copy(alpha = 0.16f)
                                                ) {
                                                    Text(
                                                        text = "${state.savedPrograms.size}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = HealthColors.Primary,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        } else null,
                                        onClick = {
                                            isDashboardMenuExpanded = false
                                            onIntent(WorkoutPlannerIntent.OnSetSavedProgramsSheetOpen(true))
                                        }
                                    )

                                    state.activeProgram?.let { activeProgram ->
                                        DropdownMenuItem(
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Share,
                                                    contentDescription = null,
                                                    tint = HealthColors.Primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            },
                                            text = {
                                                Text(
                                                    text = str("Arkadaşla Paylaş", "Share Program"),
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            },
                                            onClick = {
                                                isDashboardMenuExpanded = false
                                                onIntent(WorkoutPlannerIntent.OnOpenShareProgramSheet(activeProgram))
                                            }
                                        )
                                    }

                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Inbox,
                                                contentDescription = null,
                                                tint = if (hasPending) Color(0xFF10B981) else HealthColors.Primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        },
                                        text = {
                                            Text(
                                                text = if (hasPending) {
                                                    str("Gelen Programlar", "Shared Inbox")
                                                } else {
                                                    str("Paylaşılanlar", "Shared Programs")
                                                },
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (hasPending) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        trailingIcon = if (hasPending) {
                                            {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = Color(0xFF10B981).copy(alpha = 0.18f)
                                                ) {
                                                    Text(
                                                        text = "${state.pendingSharedCount}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF10B981),
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        } else null,
                                        onClick = {
                                            isDashboardMenuExpanded = false
                                            onIntent(WorkoutPlannerIntent.OnSetSharedInboxSheetOpen(true))
                                        }
                                    )

                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 4.dp),
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
                                    )

                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Explore,
                                                contentDescription = null,
                                                tint = HealthColors.Primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        },
                                        text = {
                                            Text(
                                                text = str("Hazır Programlar & Yeni Kur", "Ready Programs & Studio"),
                                                fontWeight = FontWeight.Bold,
                                                color = HealthColors.Primary
                                            )
                                        },
                                        onClick = {
                                            isDashboardMenuExpanded = false
                                            onIntent(WorkoutPlannerIntent.OnOpenReadyTemplates)
                                        }
                                    )

                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Tune,
                                                contentDescription = null,
                                                tint = HealthColors.Primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        },
                                        text = {
                                            Text(
                                                text = str("Ekipman Envanterim", "My Equipment Gear"),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        },
                                        onClick = {
                                            isDashboardMenuExpanded = false
                                            onIntent(WorkoutPlannerIntent.OnOpenEditEquipment)
                                        }
                                    )
                                }
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (!state.isGuest && !state.isEditingEquipmentOnly) {
                                    val hasPending = state.pendingSharedCount > 0
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onIntent(WorkoutPlannerIntent.OnSetSharedInboxSheetOpen(true)) },
                                        color = if (hasPending) Color(0xFF10B981).copy(alpha = 0.18f) else HealthColors.Primary.copy(alpha = 0.14f),
                                        border = if (hasPending) BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)) else null,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Inbox,
                                                contentDescription = null,
                                                tint = if (hasPending) Color(0xFF10B981) else HealthColors.Primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (hasPending) {
                                                    strFmt("Gelen ({0})", "Inbox ({0})", state.pendingSharedCount)
                                                } else {
                                                    str("Gelenler", "Inbox")
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (hasPending) Color(0xFF10B981) else HealthColors.Primary
                                            )
                                        }
                                    }
                                }
                                IconButton(onClick = { onIntent(WorkoutPlannerIntent.OnCloseClicked) }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = str("Kapat", "Close")
                                    )
                                }
                            }
                        }
                    }

                    if (state.mode == WorkoutPlannerMode.WIZARD &&
                        !state.isEditingEquipmentOnly &&
                        state.wizardStep != WorkoutWizardStep.MODE_AND_GOAL
                    ) {
                        val progress = state.wizardStep.stepNumber / 4f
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
            val showWizardBottomBar = state.mode == WorkoutPlannerMode.WIZARD && (
                state.isEditingEquipmentOnly ||
                    state.wizardStep != WorkoutWizardStep.MODE_AND_GOAL ||
                    state.studioTab != WorkoutStudioTab.READY_PROGRAMS
                )
            if (showWizardBottomBar) {
                val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
                AnimatedVisibility(
                    visible = !isImeVisible,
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
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            when {
                                state.wizardStep == WorkoutWizardStep.MODE_AND_GOAL &&
                                    !state.isEditingEquipmentOnly &&
                                    state.studioTab == WorkoutStudioTab.SMART_EXPRESS -> {
                                    OutlinedButton(
                                        onClick = { onIntent(WorkoutPlannerIntent.OnNextWizardStep) },
                                        modifier = Modifier.weight(0.95f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                                    ) {
                                        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(str("Özelleştir", "Customize"), fontWeight = FontWeight.Bold, maxLines = 1)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1.35f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Brush.horizontalGradient(HealthColors.currentAccent.gradient))
                                            .bounceClick()
                                            .clickable { onIntent(WorkoutPlannerIntent.OnQuickGenerateNow) }
                                            .padding(vertical = 13.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = str("Hemen Oluştur", "Generate Now"),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }

                                state.wizardStep == WorkoutWizardStep.MODE_AND_GOAL &&
                                    !state.isEditingEquipmentOnly &&
                                    state.studioTab == WorkoutStudioTab.MANUAL_CUSTOM -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Brush.horizontalGradient(HealthColors.currentAccent.gradient))
                                            .bounceClick()
                                            .clickable { onIntent(WorkoutPlannerIntent.OnQuickCreateManualNow) }
                                            .padding(vertical = 13.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.FitnessCenter,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = str("Programı Kur & Hareket Ekle", "Create & Add Exercises"),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }

                                else -> {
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
                                            imageVector = when {
                                                state.isEditingEquipmentOnly -> Icons.Default.Check
                                                isFinalStep && state.creationMode == ProgramCreationMode.AI_SMART ->
                                                    Icons.Default.AutoAwesome
                                                else -> Icons.AutoMirrored.Filled.ArrowForward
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
                state.mode == WorkoutPlannerMode.GENERATING -> {
                    WorkoutPlanGeneratingStep(
                        completedSteps = state.generatingCompletedSteps,
                        biometrics = state.userBiometrics,
                        fitnessGoal = state.fitnessGoal,
                        experienceLevel = state.experienceLevel,
                        duration = state.duration,
                        daysPerWeek = state.daysPerWeek,
                        sessionMinutes = state.sessionMinutes,
                        inventory = state.inventory
                    )
                }
                state.mode == WorkoutPlannerMode.WIZARD -> {
                    when (state.wizardStep) {
                        WorkoutWizardStep.MODE_AND_GOAL -> WorkoutProgramStudioHub(
                            state = state,
                            onIntent = onIntent
                        )
                        WorkoutWizardStep.ENVIRONMENT_AND_DAYS -> WorkoutWizardEnvironmentStep(
                            state = state,
                            onIntent = onIntent
                        )
                        WorkoutWizardStep.DAY_MUSCLE_FOCUS -> WorkoutWizardDayFocusStep(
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
                    WorkoutProgramStudioHub(state = state, onIntent = onIntent)
                }
            }
        }
    }

    if (state.isSaveProgramDialogOpen) {
        AlertDialog(
            onDismissRequest = { onIntent(WorkoutPlannerIntent.OnSetSaveProgramDialogOpen(false)) },
            modifier = Modifier.imePadding(),
            title = {
                Text(
                    text = str("Haftalık Antrenmanı Kaydet", "Save Weekly Program"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = str(
                            "Bu programı şablon olarak kaydet; istediğin hafta tek dokunuşla yeniden başlatabilirsin.",
                            "Save this program as a template so you can start it for any week with one tap."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = state.saveProgramNameInput,
                        onValueChange = { onIntent(WorkoutPlannerIntent.OnSaveProgramNameInputChanged(it)) },
                        label = { Text(str("Kayıtlı Program Adı", "Saved Program Name")) },
                        placeholder = { Text(str("Örn: 4 Günlük Üst/Alt", "e.g. 4-Day Upper/Lower")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { onIntent(WorkoutPlannerIntent.OnConfirmSaveCurrentProgram) },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthColors.Primary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(str("Kaydet", "Save"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(WorkoutPlannerIntent.OnSetSaveProgramDialogOpen(false)) }) {
                    Text(str("İptal", "Cancel"))
                }
            }
        )
    }

    if (state.isSavedProgramsSheetOpen) {
        val language = appLang()
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { onIntent(WorkoutPlannerIntent.OnSetSavedProgramsSheetOpen(false)) },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = str("Kayıtlı Antrenmanlarım", "My Saved Programs"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = str(
                                "İstediğin kayıtlı programı bu hafta için tek dokunuşla başlat.",
                                "Start any saved program for this week with a single tap."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onIntent(WorkoutPlannerIntent.OnSetSavedProgramsSheetOpen(false)) }) {
                        Icon(Icons.Default.Close, contentDescription = null)
                    }
                }

                if (state.savedPrograms.isEmpty()) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = str("Henüz kayıtlı programın yok", "No saved programs yet"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = str(
                                    "Sağ üstteki menüden 'Programı Kaydet' ile mevcut planını saklayıp istediğin hafta kolayca başlatabilirsin.",
                                    "Use 'Save Program' from the top-right menu to reuse your active plan any week."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.savedPrograms, key = { it.id }) { saved ->
                            val firstWeek = saved.weeks.firstOrNull()
                            val activeDaysCount = firstWeek?.days?.count { !it.isRestDay } ?: saved.daysPerWeek
                            val totalExercises = firstWeek?.days?.sumOf { it.exercises.size } ?: 0
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                elevation = 3.dp
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = saved.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = strFmt("{0} gün/hafta • {1} hareket • {2}", "{0} days/wk • {1} exercises • {2}", activeDaysCount, totalExercises, saved.inventory.environment.localizedLabel(language)),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { onIntent(WorkoutPlannerIntent.OnOpenShareProgramSheet(saved)) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Share,
                                                    contentDescription = str("Paylaş", "Share"),
                                                    tint = HealthColors.Primary
                                                )
                                            }
                                            IconButton(
                                                onClick = { onIntent(WorkoutPlannerIntent.OnDeleteSavedProgram(saved.id)) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = str("Sil", "Delete"),
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = { onIntent(WorkoutPlannerIntent.OnStartSavedProgramForWeek(saved.id)) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = HealthColors.Primary)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = str("Bu Hafta Başlat", "Start for This Week"),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (state.isShareProgramSheetOpen) {
        val targetProgram = state.programBeingShared ?: state.activeProgram
        if (targetProgram != null) {
            ShareWorkoutProgramSheet(
                program = targetProgram,
                friends = state.shareFriends,
                isLoadingFriends = state.isLoadingShareFriends,
                selectedFriendIds = state.selectedShareFriendIds,
                searchQuery = state.shareFriendSearchQuery,
                noteInput = state.shareNoteInput,
                isSubmitting = state.isSharingProgram,
                errorMessage = state.shareErrorMessage,
                onIntent = onIntent,
                onDismiss = { onIntent(WorkoutPlannerIntent.OnCloseShareProgramSheet) }
            )
        }
    }

    if (state.isSharedInboxSheetOpen) {
        SharedProgramsInboxSheet(
            incoming = state.incomingSharedPrograms,
            sent = state.sentSharedPrograms,
            isLoading = state.isLoadingSharedPrograms,
            respondingShareId = state.respondingShareId,
            onIntent = onIntent,
            onDismiss = { onIntent(WorkoutPlannerIntent.OnSetSharedInboxSheetOpen(false)) }
        )
    }

    state.previewingSharedProgram?.let { previewShare ->
        val isIncoming = state.incomingSharedPrograms.any { it.id == previewShare.id }
        SharedProgramPreviewSheet(
            share = previewShare,
            isIncoming = isIncoming,
            isBusy = state.respondingShareId == previewShare.id,
            onStartNow = {
                onIntent(
                    WorkoutPlannerIntent.OnAcceptSharedProgram(
                        share = previewShare,
                        startImmediately = true
                    )
                )
            },
            onSaveLibrary = {
                onIntent(
                    WorkoutPlannerIntent.OnAcceptSharedProgram(
                        share = previewShare,
                        startImmediately = false
                    )
                )
            },
            onDismiss = { onIntent(WorkoutPlannerIntent.OnPreviewSharedProgram(null)) }
        )
    }

    // Full-Screen Step-by-Step Guided Workout Player
    val guidedDay = state.currentDay
    AnimatedVisibility(
        visible = state.isFullScreenWorkoutPlayerOpen &&
            state.mode == WorkoutPlannerMode.DASHBOARD &&
            guidedDay != null &&
            !guidedDay.isRestDay &&
            guidedDay.exercises.isNotEmpty(),
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut()
    ) {
        if (guidedDay != null && guidedDay.exercises.isNotEmpty()) {
            GuidedWorkoutPlayer(
                day = guidedDay,
                state = state,
                onIntent = onIntent
            )
        }
    }
    }
}
