package com.yusufteker.healthtrack.feature.food.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.i18n.trEnFmt
import com.yusufteker.healthtrack.core.network.HealthAiQuotaDto
import com.yusufteker.healthtrack.core.utils.CapturedPhoto
import com.yusufteker.healthtrack.core.utils.CropRect
import com.yusufteker.healthtrack.core.utils.rememberCameraPhotoLauncher
import com.yusufteker.healthtrack.feature.food.presentation.FoodScanTarget
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.HealthBrandLoadingAnimation
import com.yusufteker.healthtrack.ui.components.ImageCropDialog
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodPhotoScanBottomSheet(
    isAnalyzing: Boolean,
    initialTarget: FoodScanTarget = FoodScanTarget.MEAL_PHOTO,
    aiQuota: HealthAiQuotaDto? = null,
    hasCustomGeminiKey: Boolean = false,
    onAnalyze: (
        textOrPrompt: String,
        imageBase64: String?,
        target: FoodScanTarget,
        customName: String?,
        photoBitmap: ImageBitmap?
    ) -> Unit,
    onLookupBarcode: (barcode: String, target: FoodScanTarget, customName: String?) -> Unit = { _, _, _ -> },
    onOpenPro: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cameraLauncher = rememberCameraPhotoLauncher()

    val effectiveQuota = aiQuota?.takeIf { !hasCustomGeminiKey && !it.isPremium }
    val isQuotaExhausted = effectiveQuota != null && effectiveQuota.dailyRemaining <= 0

    var selectedTarget by remember(initialTarget) { mutableStateOf(initialTarget) }
    var capturedPhoto by remember { mutableStateOf<CapturedPhoto?>(null) }
    var isCropDialogOpen by remember { mutableStateOf(false) }

    var customProductName by remember { mutableStateOf("") }
    var labelInputText by remember { mutableStateOf("") }
    var mealPhotoNote by remember { mutableStateOf("") }
    var labelPortionInfo by remember { mutableStateOf(trEn("1 paket / 1 porsiyon", "1 pack / 1 serving", lang)) }
    var showManualTextField by remember { mutableStateOf(false) }

    fun submitAnalysis(
        photo: CapturedPhoto? = capturedPhoto,
        overrideText: String? = null
    ) {
        val promptBase = (overrideText ?: labelInputText).trim()
        val fullPrompt = when (selectedTarget) {
            FoodScanTarget.MEAL_PHOTO -> {
                val note = mealPhotoNote.trim()
                if (note.isBlank()) {
                    trEn(
                        "Fotoğraftaki yemeğin adını belirle ve içindeki tüm malzemeleri tahmini gramaj ve kalorileriyle tek tek çıkar.",
                        "Identify the dish in this photo and list every ingredient with estimated gram weights and calories.",
                        lang
                    )
                } else {
                    trEnFmt(
                        "Fotoğraftaki yemeği ve tüm malzemelerini tahmini gramaj/kalorileriyle tek tek çıkar. Kullanıcı notu: {0}",
                        "Identify the dish and list all ingredients with estimated grams/calories. User note: {0}",
                        note,
                        lang = lang
                    )
                }
            }
            FoodScanTarget.MENU -> if (promptBase.isBlank()) {
                trEn(
                    "Fotoğraftaki restoran menüsündeki yemekleri ayrı ayrı çıkar",
                    "Extract all distinct dishes from this restaurant menu photo",
                    lang
                )
            } else {
                promptBase
            }
            FoodScanTarget.DAILY_MEAL -> if (promptBase.isBlank()) {
                trEnFmt(
                    "Fotoğraftaki besin etiketini ve porsiyonunu analiz et (Tüketilen porsiyon: {0})",
                    "Analyze the nutrition label and portion in this photo (Consumed serving: {0})",
                    labelPortionInfo,
                    lang = lang
                )
            } else {
                trEnFmt(
                    "{0} (Tüketilen porsiyon: {1})",
                    "{0} (Consumed serving: {1})",
                    promptBase,
                    labelPortionInfo,
                    lang = lang
                )
            }
            FoodScanTarget.INVENTORY -> if (promptBase.isBlank()) {
                trEn(
                    "Fotoğraftaki ürünün besin değerleri etiketini envanter için çıkar.",
                    "Extract the nutrition label of the product in this photo for inventory.",
                    lang
                )
            } else {
                promptBase
            }
        }
        val imagePayload = photo?.base64
        val resolvedName = if (selectedTarget == FoodScanTarget.INVENTORY) {
            customProductName.trim().takeIf { it.isNotBlank() }
        } else null
        val bitmapToCarry = if (selectedTarget == FoodScanTarget.MEAL_PHOTO) {
            photo?.imageBitmap
        } else null
        onAnalyze(fullPrompt, imagePayload, selectedTarget, resolvedName, bitmapToCarry)
    }

    fun handlePhotoCaptured(photo: CapturedPhoto, resolvedCustomName: String?) {
        capturedPhoto = photo
        isCropDialogOpen = false
        val barcode = photo.detectedBarcode
        val ocrText = photo.extractedText?.trim().orEmpty()
        if (selectedTarget != FoodScanTarget.MEAL_PHOTO && ocrText.isNotBlank()) {
            labelInputText = ocrText
        }
        if ((selectedTarget == FoodScanTarget.DAILY_MEAL || selectedTarget == FoodScanTarget.INVENTORY) &&
            !barcode.isNullOrBlank()
        ) {
            onLookupBarcode(barcode, selectedTarget, resolvedCustomName)
        } else {
            submitAnalysis(
                photo = photo,
                overrideText = if (selectedTarget != FoodScanTarget.MEAL_PHOTO) {
                    ocrText.ifBlank { labelInputText }
                } else null
            )
        }
    }

    // Interactive Crop Dialog (optional, accessible from preview card if user wants to re-crop & retry)
    if (isCropDialogOpen && capturedPhoto?.imageBitmap != null) {
        ImageCropDialog(
            photo = capturedPhoto!!.imageBitmap!!,
            isProcessing = cameraLauncher.isScanning,
            onConfirmCrop = { cropRect: CropRect, rotation: Int ->
                cameraLauncher.cropAndScan(cropRect, rotation) { cropped ->
                    capturedPhoto = cropped
                    isCropDialogOpen = false
                    val text = cropped.extractedText?.trim().orEmpty()
                    if (selectedTarget != FoodScanTarget.MEAL_PHOTO && text.isNotBlank()) {
                        labelInputText = text
                    }
                    submitAnalysis(photo = cropped, overrideText = text.ifBlank { labelInputText })
                }
            },
            onScanFull = { rotation: Int ->
                cameraLauncher.cropAndScan(CropRect(0f, 0f, 1f, 1f), rotation) { fullPhoto ->
                    capturedPhoto = fullPhoto
                    isCropDialogOpen = false
                    val text = fullPhoto.extractedText?.trim().orEmpty()
                    if (selectedTarget != FoodScanTarget.MEAL_PHOTO && text.isNotBlank()) {
                        labelInputText = text
                    }
                    submitAnalysis(photo = fullPhoto, overrideText = text.ifBlank { labelInputText })
                }
            },
            onDismiss = { isCropDialogOpen = false }
        )
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isAnalyzing) onDismiss() },
        sheetState = sheetState,
        scrimColor = Color.Black.copy(alpha = 0.65f),
        containerColor = if (isDark) HealthColors.SurfaceContainerHigh else MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = !isAnalyzing),
        modifier = Modifier
            .fillMaxWidth()
            .clearFocusOnTap()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Scrollable upper section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // ── Top Header ──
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
                                .clip(CircleShape)
                                .background(HealthColors.Primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selectedTarget == FoodScanTarget.MEAL_PHOTO) {
                                    Icons.Default.Restaurant
                                } else {
                                    Icons.Default.DocumentScanner
                                },
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (selectedTarget) {
                                    FoodScanTarget.MEAL_PHOTO -> str("Görselden Kalori Hesapla", "Photo Calorie Calculator")
                                    FoodScanTarget.DAILY_MEAL -> str("Etiket & Barkod Tara", "Scan Label & Barcode")
                                    FoodScanTarget.INVENTORY -> str("Etiket → Envanter", "Label → Inventory")
                                    FoodScanTarget.MENU -> str("Restoran Menüsü Tara", "Scan Restaurant Menu")
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when (selectedTarget) {
                                    FoodScanTarget.MEAL_PHOTO -> str(
                                        "Fotoğraf çek veya seç — içindekileri gramaj ve kalorileriyle hemen çıkaralım",
                                        "Snap or pick a photo — we'll break down ingredients & calories right away"
                                    )
                                    FoodScanTarget.DAILY_MEAL -> str(
                                        "Barkod veya besin etiketi çek — değerler doğrudan günlüğe hesaplanır",
                                        "Snap a barcode or nutrition label — analyzed straight for your log"
                                    )
                                    FoodScanTarget.INVENTORY -> str(
                                        "Barkod veya besin etiketi çek — envantere hazır hale getirelim",
                                        "Snap a barcode or nutrition label — formatted ready for inventory"
                                    )
                                    FoodScanTarget.MENU -> str(
                                        "Menü fotoğrafı çek — çıkan yemeklerden yediklerini işaretle",
                                        "Snap a menu photo — pick the dishes you ate"
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (effectiveQuota != null) {
                            val quotaColor = if (isQuotaExhausted) Color(0xFFD97706) else HealthColors.Primary
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = quotaColor.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, quotaColor.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .then(
                                        if (onOpenPro != null) {
                                            Modifier.clickable {
                                                onDismiss()
                                                onOpenPro()
                                            }
                                        } else {
                                            Modifier
                                        }
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = quotaColor,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "${effectiveQuota.dailyRemaining}/${effectiveQuota.dailyLimit}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = quotaColor
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { if (!isAnalyzing) onDismiss() },
                            enabled = !isAnalyzing,
                            modifier = Modifier.size(32.dp).bounceClick()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = str("Kapat", "Close"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // ── Target Switcher: Yemek · Etiket · Envanter · Menü ──
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) HealthColors.SurfaceContainerLow else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TargetSegmentTab(
                            title = str("📸 Yemek", "📸 Meal"),
                            subtitle = str("İçerik & gr", "Ingredients"),
                            isSelected = selectedTarget == FoodScanTarget.MEAL_PHOTO,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTarget = FoodScanTarget.MEAL_PHOTO }
                        )
                        TargetSegmentTab(
                            title = str("🏷️ Etiket", "🏷️ Label"),
                            subtitle = str("Barkod/tablo", "Barcode"),
                            isSelected = selectedTarget == FoodScanTarget.DAILY_MEAL,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTarget = FoodScanTarget.DAILY_MEAL }
                        )
                        TargetSegmentTab(
                            title = str("📦 Envanter", "📦 Pantry"),
                            subtitle = str("Kalıcı ürün", "Reusable"),
                            isSelected = selectedTarget == FoodScanTarget.INVENTORY,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTarget = FoodScanTarget.INVENTORY }
                        )
                        TargetSegmentTab(
                            title = str("🍽️ Menü", "🍽️ Menu"),
                            subtitle = str("Yemek seç", "Pick dishes"),
                            isSelected = selectedTarget == FoodScanTarget.MENU,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTarget = FoodScanTarget.MENU }
                        )
                    }
                }

                // ── Ongoing Analysis / Camera Preparation State ──
                AnimatedVisibility(
                    visible = isAnalyzing || cameraLauncher.isScanning,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = HealthColors.Primary.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (capturedPhoto?.imageBitmap != null) {
                                Image(
                                    bitmap = capturedPhoto!!.imageBitmap!!,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.5.dp,
                                    color = HealthColors.Primary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                val isBarcodeScan = selectedTarget != FoodScanTarget.MEAL_PHOTO && !capturedPhoto?.detectedBarcode.isNullOrBlank()
                                Text(
                                    text = when {
                                        cameraLauncher.isScanning -> str("Fotoğraf Hazırlanıyor...", "Preparing Photo...")
                                        isBarcodeScan -> str("Barkod Sorgulanıyor...", "Looking Up Barcode...")
                                        selectedTarget == FoodScanTarget.MEAL_PHOTO -> str("Yemek ve Malzemeler Ayrıştırılıyor...", "Decomposing Your Meal...")
                                        selectedTarget == FoodScanTarget.DAILY_MEAL -> str("Etiket Analiz Ediliyor...", "Analyzing Nutrition Label...")
                                        selectedTarget == FoodScanTarget.INVENTORY -> str("Envanter Ürünü Çıkarılıyor...", "Extracting Inventory Product...")
                                        else -> str("Menü Ayrıştırılıyor...", "Parsing Menu Dishes...")
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when {
                                        cameraLauncher.isScanning -> str("Görsel işleniyor...", "Processing image...")
                                        isBarcodeScan -> str("OpenFoodFacts üzerinden ürün bilgileri getiriliyor...", "Fetching product info from OpenFoodFacts...")
                                        selectedTarget == FoodScanTarget.MEAL_PHOTO -> str("Her malzemenin gramajı ve kalorisi hesaplanıyor...", "Estimating ingredient grams & calories...")
                                        else -> str("Besin değerleri hesaplanıyor...", "Calculating nutrition values...")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (capturedPhoto?.imageBitmap != null) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.2.dp,
                                    color = HealthColors.Primary
                                )
                            }
                        }
                    }
                }

                // ── Captured Photo Preview (shown when not actively analyzing, e.g. retry / crop / switch mode) ──
                if (capturedPhoto?.imageBitmap != null && !isAnalyzing && !cameraLauncher.isScanning) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Color(0xFF141A28) else Color(0xFFF3F5FA),
                        border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                bitmap = capturedPhoto!!.imageBitmap!!,
                                contentDescription = str("Seçilen Fotoğraf", "Selected Photo"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = str("Fotoğraf Hazır", "Photo Ready"),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = str("Kırpabilir veya tekrar analiz edebilirsin", "You can crop or re-analyze"),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { isCropDialogOpen = true },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(HealthColors.Primary.copy(alpha = 0.12f))
                                    .bounceClick()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Crop,
                                    contentDescription = str("Kırp", "Crop"),
                                    tint = HealthColors.Primary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = HealthColors.Primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { submitAnalysis() }
                                    .bounceClick()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = str("Analiz Et", "Analyze"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Mode-specific Optional Inputs (before snapping photo) ──
                when (selectedTarget) {
                    FoodScanTarget.MEAL_PHOTO -> {
                        OutlinedTextField(
                            value = mealPhotoNote,
                            onValueChange = { mealPhotoNote = it },
                            label = { Text(str("İsteğe Bağlı Not", "Optional Note")) },
                            placeholder = {
                                Text(
                                    str(
                                        "Örn: Az yağlı yapıldı, yarısını yedim...",
                                        "E.g.: Light oil, ate half..."
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    FoodScanTarget.DAILY_MEAL -> {
                        OutlinedTextField(
                            value = labelPortionInfo,
                            onValueChange = { labelPortionInfo = it },
                            label = { Text(str("Tükettiğiniz Miktar / Porsiyon", "Consumed Amount / Serving")) },
                            placeholder = {
                                Text(
                                    str(
                                        "Örn: 1 paket (45g), yarım kutu veya 1 porsiyon",
                                        "E.g.: 1 pack (45g), half carton, or 1 serving"
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true
                        )
                    }

                    FoodScanTarget.INVENTORY -> {
                        OutlinedTextField(
                            value = customProductName,
                            onValueChange = { customProductName = it },
                            label = { Text(str("Ürün Adı (Opsiyonel)", "Product Name (Optional)")) },
                            placeholder = {
                                Text(
                                    str("Boş bırakırsan AI / barkod belirler", "Leave blank for AI / barcode name"),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    FoodScanTarget.MENU -> Unit
                }

                // ── Optional Manual Text Input (for Label / Inventory / Menu if user prefers typing instead of photo) ──
                if (selectedTarget != FoodScanTarget.MEAL_PHOTO) {
                    if (!showManualTextField && labelInputText.isBlank()) {
                        Text(
                            text = str("+ Fotoğraf yerine elle metin gir", "+ Enter text manually instead of photo"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = HealthColors.Primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showManualTextField = true }
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                        )
                    } else {
                        OutlinedTextField(
                            value = labelInputText,
                            onValueChange = { labelInputText = it },
                            label = {
                                Text(
                                    when (selectedTarget) {
                                        FoodScanTarget.INVENTORY -> str("Ürün / Etiket Metni", "Product / Label Text")
                                        FoodScanTarget.DAILY_MEAL -> str("Besin Tablosu Metni", "Nutrition Label Text")
                                        FoodScanTarget.MENU -> str("Menü Metni", "Menu Text")
                                        FoodScanTarget.MEAL_PHOTO -> ""
                                    }
                                )
                            },
                            placeholder = {
                                Text(
                                    if (selectedTarget == FoodScanTarget.MENU) {
                                        str(
                                            "Örn: Makarna, Izgara Tavuk, Hamburger...",
                                            "E.g.: Pasta, Grilled Chicken, Burger..."
                                        )
                                    } else {
                                        str(
                                            "Örn: 100g için 280 kcal, 22g protein, 18g karb, 9g yağ...",
                                            "E.g.: per 100g 280 kcal, 22g protein, 18g carbs, 9g fat..."
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            minLines = 2,
                            maxLines = 4
                        )

                        if (labelInputText.isNotBlank() && !isAnalyzing) {
                            OutlinedButton(
                                onClick = {
                                    if (isQuotaExhausted && onOpenPro != null) {
                                        onDismiss()
                                        onOpenPro()
                                    } else {
                                        submitAnalysis()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .bounceClick(),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.55f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = HealthColors.Primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = str("Metni Analiz Et", "Analyze Text"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = HealthColors.Primary
                                )
                            }
                        }
                    }
                }
            }

            // ── Quota Exhausted Early-Access Pro Banner ──
            if (isQuotaExhausted) {
                val quotaAmber = Color(0xFFD97706)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = quotaAmber.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, quotaAmber.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = str("Günlük AI Hakkın Doldu (0/${effectiveQuota.dailyLimit})", "Daily AI Quota Reached (0/${effectiveQuota.dailyLimit})"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = quotaAmber
                            )
                            Text(
                                text = str(
                                    "Erken erişimde Pro sayfasından devam edebilir veya yarın yenilenmesini bekleyebilirsin.",
                                    "Continue via the Pro page in early access, or wait for tomorrow's reset."
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (onOpenPro != null) {
                            Button(
                                onClick = {
                                    onDismiss()
                                    onOpenPro()
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = quotaAmber,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.bounceClick()
                            ) {
                                Text(
                                    text = str("Pro'ya Geç", "Go Pro"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // ── Bottom Primary Action Bar: Fotoğraf Çek & Galeriden Seç (directly captures & analyzes for active tab) ──
            val resolvedCustomName = customProductName.trim().takeIf { it.isNotBlank() }
            val requiresAiOnPhotoCapture = selectedTarget == FoodScanTarget.MEAL_PHOTO || selectedTarget == FoodScanTarget.MENU
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (isQuotaExhausted && requiresAiOnPhotoCapture && onOpenPro != null) {
                            onDismiss()
                            onOpenPro()
                        } else {
                            cameraLauncher.launchCamera { photo ->
                                handlePhotoCaptured(photo, resolvedCustomName)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .bounceClick(),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HealthColors.Primary,
                        contentColor = Color.White
                    ),
                    enabled = !cameraLauncher.isScanning && !isAnalyzing
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = str("Fotoğraf Çek", "Take Photo"),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (isQuotaExhausted && requiresAiOnPhotoCapture && onOpenPro != null) {
                            onDismiss()
                            onOpenPro()
                        } else {
                            cameraLauncher.launchGallery { photo ->
                                handlePhotoCaptured(photo, resolvedCustomName)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .bounceClick(),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = HealthColors.Primary
                    ),
                    enabled = !cameraLauncher.isScanning && !isAnalyzing
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = str("Galeriden Seç", "Gallery"),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun TargetSegmentTab(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        if (isSelected) HealthColors.Primary else Color.Transparent
    )
    val titleColor by animateColorAsState(
        if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
    )
    val subtitleColor by animateColorAsState(
        if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
    )

    Surface(
        shape = RoundedCornerShape(11.dp),
        color = backgroundColor,
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
            .bounceClick()
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                fontWeight = FontWeight.Normal,
                color = subtitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Full-screen non-dismissible blocking overlay shown while AI is analyzing a captured food/label/menu image.
 * Displays the signature [HealthBrandLoadingAnimation] and prevents navigating away until analysis completes.
 */
@Composable
fun AiPhotoAnalysisLoadingDialog(
    target: FoodScanTarget,
    photoBitmap: ImageBitmap? = null
) {
    val isDark = LocalIsDarkTheme.current
    var elapsedSec by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            elapsedSec++
        }
    }

    val titleText = when (target) {
        FoodScanTarget.MEAL_PHOTO -> str("Görsel AI ile Analiz Ediliyor", "Analyzing Photo with AI")
        FoodScanTarget.DAILY_MEAL -> str("Besin Etiketi Hesaplanıyor", "Analyzing Nutrition Label")
        FoodScanTarget.INVENTORY -> str("Envanter Ürünü Çıkarılıyor", "Extracting Pantry Product")
        FoodScanTarget.MENU -> str("Menü Yemekleri Ayrıştırılıyor", "Parsing Menu Dishes")
    }
    val subtitleText = when {
        elapsedSec >= 10 -> str(
            "Detaylı besin değerleri hesaplanıyor, az kaldı...",
            "Finalizing detailed nutrition breakdown, almost done..."
        )
        target == FoodScanTarget.MEAL_PHOTO -> str(
            "İçindekiler gramaj ve kalorileriyle tek tek belirleniyor...",
            "Identifying ingredients with estimated grams & calories..."
        )
        target == FoodScanTarget.MENU -> str(
            "Menüdeki yemekler ve tahmini porsiyonlar hazırlanıyor...",
            "Extracting menu dishes and estimated portions..."
        )
        else -> str(
            "Kalori, makro ve mikro besin değerleri hesaplanıyor...",
            "Calculating calories, macros, and micronutrients..."
        )
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF070B14).copy(alpha = if (isDark) 0.38f else 0.24f))
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = if (isDark) Color(0xFF111827).copy(alpha = 0.96f) else Color.White.copy(alpha = 0.97f),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isDark) Color.White.copy(alpha = 0.14f) else HealthColors.Primary.copy(alpha = 0.22f)
                ),
                shadowElevation = 24.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    HealthBrandLoadingAnimation(
                        size = 132.dp,
                        loop = true
                    )

                    if (photoBitmap != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = HealthColors.Primary.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.28f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    bitmap = photoBitmap,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Text(
                                    text = str("Fotoğraf işleniyor", "Processing photo"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = HealthColors.Primary
                                )
                            }
                        }
                    }

                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = str(
                            "İşlem bitene kadar lütfen bekleyin",
                            "Please wait until analysis finishes"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = HealthColors.Primary.copy(alpha = 0.85f),
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
