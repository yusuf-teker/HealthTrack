package com.yusufteker.healthtrack.feature.profile.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import kotlinx.coroutines.delay

const val DEVELOPER_FEEDBACK_EMAIL = "y.tkr.17@gmail.com"

enum class FeedbackCategory(
    val titleTr: String,
    val titleEn: String,
    val placeholderTr: String,
    val placeholderEn: String,
    val icon: ImageVector,
    val accentColor: Color
) {
    SUGGESTION(
        titleTr = "Özellik Önerisi",
        titleEn = "Feature Idea",
        placeholderTr = "Uygulamada görmek istediğiniz yeni bir özellik veya iyileştirmeyi yazın...",
        placeholderEn = "Describe a feature or improvement you would like to see...",
        icon = Icons.Rounded.Lightbulb,
        accentColor = Color(0xFFF59E0B)
    ),
    BUG(
        titleTr = "Hata Bildirimi",
        titleEn = "Bug Report",
        placeholderTr = "Karşılaştığınız sorunu ve hangi ekranda olduğunu kısaca anlatın...",
        placeholderEn = "Briefly describe the issue and which screen it occurred on...",
        icon = Icons.Rounded.BugReport,
        accentColor = Color(0xFFEF4444)
    ),
    QUESTION(
        titleTr = "Soru / Destek",
        titleEn = "Question / Support",
        placeholderTr = "Merak ettiğiniz veya yardıma ihtiyaç duyduğunuz konuyu yazın...",
        placeholderEn = "Write your question or what you need help with...",
        icon = Icons.AutoMirrored.Rounded.HelpOutline,
        accentColor = Color(0xFF38BDF8)
    ),
    OTHER(
        titleTr = "Diğer",
        titleEn = "Other",
        placeholderTr = "Görüş, düşünce veya mesajınızı buraya yazabilirsiniz...",
        placeholderEn = "Share your thoughts or message here...",
        icon = Icons.Rounded.ChatBubbleOutline,
        accentColor = Color(0xFF10B981)
    )
}

internal fun buildFeedbackEmailPayload(
    category: FeedbackCategory,
    message: String,
    includeDiagnostics: Boolean,
    appVersion: String,
    platformName: String,
    username: String,
    isGuest: Boolean,
    language: AppLanguage
): Pair<String, String> {
    val categoryTitle = trEn(category.titleTr, category.titleEn, language)
    val subject = "[HealthTrack] $categoryTitle"
    val trimmedMessage = message.trim()
    val body = buildString {
        if (trimmedMessage.isNotBlank()) {
            appendLine(trimmedMessage)
        } else {
            appendLine(
                trEn(
                    "Merhaba, HealthTrack hakkında geri bildirimim:",
                    "Hi, here is my feedback about HealthTrack:",
                    language
                )
            )
            appendLine()
        }
        if (includeDiagnostics) {
            appendLine()
            appendLine("---")
            appendLine(trEn("Uygulama Bilgileri", "App Diagnostics", language))
            appendLine("${trEn("Sürüm", "Version", language)}: v$appVersion")
            appendLine("${trEn("Platform", "Platform", language)}: $platformName")
            appendLine("${trEn("Dil", "Language", language)}: ${language.nativeLabel}")
            val accountLabel = when {
                isGuest -> trEn("Misafir", "Guest", language)
                username.isNotBlank() -> "@$username"
                else -> trEn("Kayıtlı Kullanıcı", "Signed-in User", language)
            }
            append("${trEn("Hesap", "Account", language)}: $accountLabel")
        }
    }
    return subject to body
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackBottomSheet(
    appVersion: String,
    platformName: String,
    username: String,
    isGuest: Boolean,
    onSendEmail: (subject: String, body: String) -> Unit,
    onCopyEmail: () -> Unit,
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
        FeedbackBottomSheetContent(
            appVersion = appVersion,
            platformName = platformName,
            username = username,
            isGuest = isGuest,
            onSendEmail = onSendEmail,
            onCopyEmail = onCopyEmail,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun FeedbackBottomSheetContent(
    appVersion: String,
    platformName: String,
    username: String,
    isGuest: Boolean,
    onSendEmail: (subject: String, body: String) -> Unit,
    onCopyEmail: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()

    var selectedCategory by remember { mutableStateOf(FeedbackCategory.SUGGESTION) }
    var message by remember { mutableStateOf("") }
    var includeDiagnostics by remember { mutableStateOf(true) }
    var copiedRecently by remember { mutableStateOf(false) }

    LaunchedEffect(copiedRecently) {
        if (copiedRecently) {
            delay(2000L)
            copiedRecently = false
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
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MarkEmailUnread,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = str("Geri Bildirim Gönder", "Send Feedback"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = str(
                            "Görüş, öneri ve hataları doğrudan geliştiriciye ilet",
                            "Share ideas, bugs, or questions directly with the developer"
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

        // ── Direct Developer Email Strip ──
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.12f else 0.08f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = str("Geliştirici E-posta", "Developer Email"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = DEVELOPER_FEEDBACK_EMAIL,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                FilledTonalButton(
                    onClick = {
                        copiedRecently = true
                        onCopyEmail()
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.bounceClick()
                ) {
                    Icon(
                        imageVector = if (copiedRecently) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = str("E-postayı Kopyala", "Copy Email"),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (copiedRecently) str("Kopyalandı", "Copied") else str("Kopyala", "Copy"),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // ── Category Selector (2x2 Grid) ──
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = str("Konu", "Topic"),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            val rows = FeedbackCategory.entries.chunked(2)
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { category ->
                        val isSelected = selectedCategory == category
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                category.accentColor.copy(alpha = if (isDark) 0.20f else 0.12f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) {
                                    category.accentColor.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .bounceClick()
                                .clickable { selectedCategory = category }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) category.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = str(category.titleTr, category.titleEn),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── Feedback Message Input ──
        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text(str("Mesajınız (isteğe bağlı)", "Your message (optional)")) },
            placeholder = {
                Text(
                    text = str(selectedCategory.placeholderTr, selectedCategory.placeholderEn),
                    style = MaterialTheme.typography.bodySmall
                )
            },
            minLines = 3,
            maxLines = 6,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // ── Diagnostics Info Toggle ──
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { includeDiagnostics = !includeDiagnostics }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = str("Uygulama & cihaz bilgisini ekle", "Include app & device info"),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "v$appVersion • $platformName",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = includeDiagnostics,
                    onCheckedChange = { includeDiagnostics = it }
                )
            }
        }

        // ── Send CTA Button ──
        Button(
            onClick = {
                val (subject, body) = buildFeedbackEmailPayload(
                    category = selectedCategory,
                    message = message,
                    includeDiagnostics = includeDiagnostics,
                    appVersion = appVersion,
                    platformName = platformName,
                    username = username,
                    isGuest = isGuest,
                    language = lang
                )
                onSendEmail(subject, body)
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .bounceClick()
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = str("E-posta ile Gönder", "Send via Email"),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
