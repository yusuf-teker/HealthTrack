package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.ExerciseCatalog
import com.yusufteker.healthtrack.core.model.FriendUserDto
import com.yusufteker.healthtrack.core.model.SharedProgramStatus
import com.yusufteker.healthtrack.core.model.SharedWorkoutProgramDto
import com.yusufteker.healthtrack.core.model.WorkoutProgram
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.WorkoutPlannerIntent
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.AvatarImage
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.GradientText
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import com.yusufteker.healthtrack.ui.components.rememberKeyboardDismisser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareWorkoutProgramSheet(
    program: WorkoutProgram,
    friends: List<FriendUserDto>,
    isLoadingFriends: Boolean,
    selectedFriendIds: Set<Int>,
    searchQuery: String,
    noteInput: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    onIntent: (WorkoutPlannerIntent) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
    ) {
        ShareWorkoutProgramSheetContent(
            program = program,
            friends = friends,
            isLoadingFriends = isLoadingFriends,
            selectedFriendIds = selectedFriendIds,
            searchQuery = searchQuery,
            noteInput = noteInput,
            isSubmitting = isSubmitting,
            errorMessage = errorMessage,
            onIntent = onIntent,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun ShareWorkoutProgramSheetContent(
    program: WorkoutProgram,
    friends: List<FriendUserDto>,
    isLoadingFriends: Boolean,
    selectedFriendIds: Set<Int>,
    searchQuery: String,
    noteInput: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    onIntent: (WorkoutPlannerIntent) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val isDark = LocalIsDarkTheme.current
    val dismissKeyboard = rememberKeyboardDismisser()
    val firstWeek = program.weeks.firstOrNull()
    val activeDays = firstWeek?.days?.count { !it.isRestDay } ?: program.daysPerWeek
    val totalExercises = firstWeek?.days?.sumOf { it.exercises.size } ?: 0
    val shortDays = if (lang == AppLanguage.TR) {
        listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clearFocusOnTap()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 6.dp),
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
                    text = str("Haftalık Programı Paylaş", "Share Weekly Program"),
                    colors = HealthColors.GradientPrimary,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                )
                Text(
                    text = str(
                        "Arkadaşların uygulamadan anında inceleyip haftalık planına ekleyebilir.",
                        "Friends can preview and start your weekly plan right inside the app."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = str("Kapat", "Close"))
            }
        }

        // Program Summary Preview Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(HealthColors.Primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = HealthColors.Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = program.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = str(
                                "$activeDays gün/hafta • $totalExercises hareket • ${program.inventory.environment.localizedLabel(lang)}",
                                "$activeDays days/wk • $totalExercises exercises • ${program.inventory.environment.localizedLabel(lang)}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (firstWeek != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        firstWeek.days.forEach { day ->
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                color = if (day.isRestDay) {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                } else {
                                    HealthColors.Primary.copy(alpha = 0.15f)
                                }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = shortDays.getOrElse(day.dayIndex) { "D" },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (day.isRestDay) MaterialTheme.colorScheme.onSurfaceVariant else HealthColors.Primary
                                    )
                                    Text(
                                        text = if (day.isRestDay) "—" else "${day.exercises.size}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (day.isRestDay) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Optional Note Input
        OutlinedTextField(
            value = noteInput,
            onValueChange = { onIntent(WorkoutPlannerIntent.OnShareNoteChanged(it)) },
            label = { Text(str("Not ekle (Opsiyonel)", "Add a note (Optional)")) },
            placeholder = {
                Text(
                    str("Örn: Bu haftaki üst/alt programım, mutlaka dene!", "e.g. My Upper/Lower split for this week!"),
                    style = MaterialTheme.typography.bodySmall
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
            modifier = Modifier.fillMaxWidth()
        )

        // Friend Picker Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = str("Gönderilecek Arkadaşlar", "Select Friends"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = HealthColors.Primary.copy(alpha = 0.15f)
            ) {
                Text(
                    text = if (selectedFriendIds.isEmpty()) {
                        str("En az 1 kişi seç", "Pick 1+")
                    } else {
                        str("${selectedFriendIds.size} kişi seçili", "${selectedFriendIds.size} selected")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = HealthColors.Primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        if (friends.size > 4) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { onIntent(WorkoutPlannerIntent.OnShareFriendSearchQueryChanged(it)) },
                placeholder = { Text(str("Arkadaş ara...", "Search friends...")) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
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
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(26.dp),
                    color = HealthColors.Primary
                )
            }
        } else {
            val filteredFriends = friends.filter { friend ->
                val q = searchQuery.trim()
                q.isBlank() ||
                    friend.name.contains(q, ignoreCase = true) ||
                    friend.username.contains(q, ignoreCase = true)
            }
            if (filteredFriends.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = str(
                            "Henüz arkadaşın yok. Profil > Arkadaşlar bölümünden arkadaş ekleyip haftalık programlarını paylaşabilirsin.",
                            "No friends found yet. Add friends from Profile > Friends to share weekly programs."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredFriends.take(30).forEach { friend ->
                        val isSelected = friend.id in selectedFriendIds
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .bounceClick()
                                .clickable {
                                    dismissKeyboard()
                                    onIntent(WorkoutPlannerIntent.OnToggleShareFriend(friend.id))
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                HealthColors.Primary.copy(alpha = if (isDark) 0.2f else 0.12f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) HealthColors.Primary.copy(alpha = 0.7f)
                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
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
                                    modifier = Modifier.size(38.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = friend.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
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
                                            if (isSelected) HealthColors.Primary
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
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

        if (!errorMessage.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Button(
            onClick = {
                dismissKeyboard()
                onIntent(WorkoutPlannerIntent.OnConfirmShareProgram)
            },
            enabled = selectedFriendIds.isNotEmpty() && !isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .bounceClick(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HealthColors.Primary)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(str("Paylaşılıyor...", "Sharing..."), fontWeight = FontWeight.Bold, color = Color.White)
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (selectedFriendIds.isNotEmpty()) {
                        str(
                            "Programı Paylaş (${selectedFriendIds.size} kişi)",
                            "Share Program (${selectedFriendIds.size})"
                        )
                    } else {
                        str("Programı Paylaş", "Share Program")
                    },
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharedProgramsInboxSheet(
    incoming: List<SharedWorkoutProgramDto>,
    sent: List<SharedWorkoutProgramDto>,
    isLoading: Boolean,
    respondingShareId: String?,
    onIntent: (WorkoutPlannerIntent) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        SharedProgramsInboxSheetContent(
            incoming = incoming,
            sent = sent,
            isLoading = isLoading,
            respondingShareId = respondingShareId,
            onIntent = onIntent,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun SharedProgramsInboxSheetContent(
    incoming: List<SharedWorkoutProgramDto>,
    sent: List<SharedWorkoutProgramDto>,
    isLoading: Boolean,
    respondingShareId: String?,
    onIntent: (WorkoutPlannerIntent) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val isDark = LocalIsDarkTheme.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Gelenler, 1 = Gönderilenler
    val pendingCount = incoming.count { it.parsedStatus == SharedProgramStatus.PENDING }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = str("Paylaşılan Programlar", "Shared Programs"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = str(
                        "Arkadaşlarından gelen haftalık programları incele ve hemen başlat.",
                        "Inspect weekly plans shared by friends and start them in one tap."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onIntent(WorkoutPlannerIntent.OnRefreshSharedPrograms) },
                    enabled = !isLoading
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = str("Yenile", "Refresh"),
                        tint = HealthColors.Primary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = str("Kapat", "Close"))
                }
            }
        }

        // Segmented Tabs: Gelenler vs Gönderilenler
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.35f else 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tabs = listOf(
                    if (pendingCount > 0) str("Gelenler ($pendingCount yeni)", "Incoming ($pendingCount new)")
                    else str("Gelenler (${incoming.size})", "Incoming (${incoming.size})"),
                    str("Gönderilenler (${sent.size})", "Sent (${sent.size})")
                )
                tabs.forEachIndexed { idx, label ->
                    val isSelected = selectedTab == idx
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedTab = idx },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) HealthColors.Primary else Color.Transparent
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)
                        )
                    }
                }
            }
        }

        if (isLoading && incoming.isEmpty() && sent.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 36.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = HealthColors.Primary)
            }
        } else {
            val activeList = if (selectedTab == 0) incoming else sent
            if (activeList.isEmpty()) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedTab == 0) Icons.Default.Inbox else Icons.Default.Share,
                            contentDescription = null,
                            tint = HealthColors.Primary,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = if (selectedTab == 0) {
                                str("Henüz gelen program yok", "No shared programs yet")
                            } else {
                                str("Henüz program paylaşmadın", "You haven't shared a program yet")
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (selectedTab == 0) {
                                str(
                                    "Bir arkadaşın sana haftalık antrenman programını gönderdiğinde burada görünecek.",
                                    "When a friend shares a weekly workout program with you, it will appear here."
                                )
                            } else {
                                str(
                                    "Aktif veya kayıtlı programındaki 'Paylaş' butonuna dokunarak arkadaşlarına gönderebilirsin.",
                                    "Tap 'Share' on your active or saved program to send it to your friends."
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(activeList, key = { it.id }) { share ->
                        SharedProgramInboxCard(
                            share = share,
                            isIncoming = selectedTab == 0,
                            isBusy = respondingShareId == share.id,
                            language = lang,
                            onPreview = { onIntent(WorkoutPlannerIntent.OnPreviewSharedProgram(share)) },
                            onStartNow = { onIntent(WorkoutPlannerIntent.OnAcceptSharedProgram(share, startImmediately = true)) },
                            onSaveLibrary = { onIntent(WorkoutPlannerIntent.OnAcceptSharedProgram(share, startImmediately = false)) },
                            onDecline = { onIntent(WorkoutPlannerIntent.OnDeclineSharedProgram(share.id)) },
                            onDelete = { onIntent(WorkoutPlannerIntent.OnDeleteSharedProgram(share.id)) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun SharedProgramInboxCard(
    share: SharedWorkoutProgramDto,
    isIncoming: Boolean,
    isBusy: Boolean,
    language: AppLanguage,
    onPreview: () -> Unit,
    onStartNow: () -> Unit,
    onSaveLibrary: () -> Unit,
    onDecline: () -> Unit,
    onDelete: () -> Unit
) {
    val status = share.parsedStatus
    val statusColor = when (status) {
        SharedProgramStatus.PENDING -> HealthColors.Primary
        SharedProgramStatus.ACCEPTED -> Color(0xFF10B981)
        SharedProgramStatus.SAVED -> Color(0xFF38BDF8)
        SharedProgramStatus.DECLINED -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val peerName = if (isIncoming) share.senderName else share.recipientName
    val peerUsername = if (isIncoming) share.senderUsername else share.recipientUsername
    val peerAvatar = if (isIncoming) share.senderProfileImageUrl else share.recipientProfileImageUrl

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPreview),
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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AvatarImage(
                    profileImageUrl = peerAvatar,
                    fallbackInitial = peerName,
                    modifier = Modifier.size(36.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isIncoming) {
                            str("$peerName paylaştı", "Shared by $peerName")
                        } else {
                            str("$peerName kişisine gönderildi", "Sent to $peerName")
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (peerUsername.isNotBlank()) {
                        Text(
                            text = "@$peerUsername",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = statusColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = status.localizedLabel(language),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = share.programName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = str(
                        "${share.daysPerWeek} gün/hafta • ${share.exerciseCount} hareket • ${share.parsedEnvironment.localizedLabel(language)}",
                        "${share.daysPerWeek} days/wk • ${share.exerciseCount} exercises • ${share.parsedEnvironment.localizedLabel(language)}"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!share.note.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = HealthColors.Primary.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "\"${share.note}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPreview,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(11.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Visibility, null, Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        str("İncele", "Preview"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                if (isIncoming) {
                    Button(
                        onClick = onStartNow,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(11.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HealthColors.Primary),
                        modifier = Modifier.weight(1.25f)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.PlayArrow, null, Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                str("Başlat", "Start"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    IconButton(
                        onClick = onSaveLibrary,
                        enabled = !isBusy,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(HealthColors.Primary.copy(alpha = 0.12f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdd,
                            contentDescription = str("Kayıtlılara Ekle", "Save to Library"),
                            tint = HealthColors.Primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = if (status == SharedProgramStatus.PENDING) onDecline else onDelete,
                        enabled = !isBusy,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = str("Kaldır", "Remove"),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    IconButton(
                        onClick = onDelete,
                        enabled = !isBusy,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = str("Sil", "Delete"),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharedProgramPreviewSheet(
    share: SharedWorkoutProgramDto,
    isIncoming: Boolean,
    isBusy: Boolean,
    onStartNow: () -> Unit,
    onSaveLibrary: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val lang = appLang()
    val decoded = remember(share.programJson) { share.decodeProgram() }
    val firstWeek = decoded?.weeks?.firstOrNull()
    val firstActiveDayIdx = remember(firstWeek) {
        firstWeek?.days?.firstOrNull { !it.isRestDay }?.dayIndex ?: 0
    }
    var selectedDayIndex by remember(share.id) { mutableIntStateOf(firstActiveDayIdx) }
    val selectedDay = firstWeek?.days?.firstOrNull { it.dayIndex == selectedDayIndex }
    val shortDays = if (lang == AppLanguage.TR) {
        listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = share.programName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = str(
                            "${share.senderName} • ${share.daysPerWeek} gün • ${share.exerciseCount} hareket",
                            "${share.senderName} • ${share.daysPerWeek} days • ${share.exerciseCount} exercises"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = str("Kapat", "Close"))
                }
            }

            if (firstWeek != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    firstWeek.days.forEach { day ->
                        val isSelected = day.dayIndex == selectedDayIndex
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedDayIndex = day.dayIndex },
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isSelected -> HealthColors.Primary.copy(alpha = 0.22f)
                                day.isRestDay -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            },
                            border = BorderStroke(
                                if (isSelected) 1.5.dp else 0.8.dp,
                                if (isSelected) HealthColors.Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = shortDays.getOrElse(day.dayIndex) { "D" },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (day.isRestDay) "—" else "${day.exercises.size}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (selectedDay != null) {
                    Text(
                        text = selectedDay.displayTitle(
                            dayMuscleFocus = decoded.inventory.dayMuscleFocus[selectedDay.dayIndex],
                            language = lang
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = HealthColors.Primary
                    )
                    if (selectedDay.isRestDay || selectedDay.exercises.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = str("Dinlenme günü 🧘", "Rest day 🧘"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 280.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(selectedDay.exercises, key = { it.id }) { planned ->
                                val def = ExerciseCatalog.byId(planned.exerciseId)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = def?.localizedName(lang) ?: planned.exerciseId,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val weightText = planned.formattedWeight(lang)?.let { " • $it" }.orEmpty()
                                            Text(
                                                text = "${planned.sets} x ${planned.reps}$weightText • ${planned.restSeconds}s",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        def?.primaryMuscle?.let { muscle ->
                                            Text(
                                                text = muscle.localizedLabel(lang),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = HealthColors.Primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isIncoming && decoded != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onSaveLibrary,
                        enabled = !isBusy,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.BookmarkAdd, null, Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(str("Kayıtlılara Ekle", "Save"), fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onStartNow,
                        enabled = !isBusy,
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HealthColors.Primary)
                    ) {
                        Icon(Icons.Default.PlayArrow, null, Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(str("Bu Hafta Başlat", "Start This Week"), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
