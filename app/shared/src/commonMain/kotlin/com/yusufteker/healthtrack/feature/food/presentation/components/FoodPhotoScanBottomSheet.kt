package com.yusufteker.healthtrack.feature.food.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.utils.CapturedPhoto
import com.yusufteker.healthtrack.core.utils.CropRect
import com.yusufteker.healthtrack.core.utils.rememberCameraPhotoLauncher
import com.yusufteker.healthtrack.feature.food.presentation.FoodScanTarget
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.ImageCropDialog
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodPhotoScanBottomSheet(
    isAnalyzing: Boolean,
    initialTarget: FoodScanTarget = FoodScanTarget.INVENTORY,
    onAnalyze: (textOrPrompt: String, imageBase64: String?, target: FoodScanTarget, customName: String?) -> Unit,
    onLookupBarcode: (barcode: String, target: FoodScanTarget, customName: String?) -> Unit = { _, _, _ -> },
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cameraLauncher = rememberCameraPhotoLauncher()

    var selectedTarget by remember { mutableStateOf(initialTarget) }
    var capturedPhoto by remember { mutableStateOf<CapturedPhoto?>(null) }
    var isCropDialogOpen by remember { mutableStateOf(false) }

    var customProductName by remember { mutableStateOf("") }
    var labelInputText by remember { mutableStateOf("") }
    var labelPortionInfo by remember { mutableStateOf(trEn("1 paket / 1 porsiyon", "1 pack / 1 serving", lang)) }
    var ocrFailedNoText by remember { mutableStateOf(false) }

    // Interactive Crop Dialog
    if (isCropDialogOpen && capturedPhoto?.imageBitmap != null) {
        ImageCropDialog(
            photo = capturedPhoto!!.imageBitmap!!,
            isProcessing = cameraLauncher.isScanning,
            onConfirmCrop = { cropRect: CropRect, rotation: Int ->
                cameraLauncher.cropAndScan(cropRect, rotation) { cropped ->
                    capturedPhoto = cropped
                    isCropDialogOpen = false
                    val text = cropped.extractedText?.trim()
                    if (!text.isNullOrBlank()) {
                        labelInputText = text
                        ocrFailedNoText = false
                    } else {
                        ocrFailedNoText = true
                    }
                }
            },
            onScanFull = { rotation: Int ->
                cameraLauncher.cropAndScan(CropRect(0f, 0f, 1f, 1f), rotation) { fullPhoto ->
                    capturedPhoto = fullPhoto
                    isCropDialogOpen = false
                    val text = fullPhoto.extractedText?.trim()
                    if (!text.isNullOrBlank()) {
                        labelInputText = text
                        ocrFailedNoText = false
                    } else {
                        ocrFailedNoText = true
                    }
                }
            },
            onDismiss = { isCropDialogOpen = false }
        )
    }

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
            .clearFocusOnTap()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── Top Header ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(HealthColors.Primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DocumentScanner,
                            contentDescription = null,
                            tint = HealthColors.Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = when (selectedTarget) {
                                FoodScanTarget.INVENTORY -> str("Barkod & Etiket Tara", "Scan Barcode & Label")
                                FoodScanTarget.DAILY_MEAL -> str("Barkod · Etiket · Tabak Tara", "Scan Barcode · Label · Plate")
                                FoodScanTarget.MENU -> str("Restoran Menüsü Tara 🍽️", "Scan Restaurant Menu 🍽️")
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = when (selectedTarget) {
                                FoodScanTarget.INVENTORY -> str(
                                    "Ürün barkodunu veya besin etiketini çekin, envantere kaydedin",
                                    "Scan product barcode or nutrition label to save to inventory"
                                )
                                FoodScanTarget.DAILY_MEAL -> str(
                                    "Barkod, besin etiketi veya yemek fotoğrafı çekin",
                                    "Snap a barcode, nutrition label, or meal photo"
                                )
                                FoodScanTarget.MENU -> str(
                                    "Menü fotoğrafı çekin, çıkan yemekleri kutucuklardan seçin",
                                    "Snap a menu photo and pick dishes from selectable boxes"
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp).bounceClick()
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = str("Kapat", "Close"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ── Target Switcher: Envanterim vs Günlük Öğün vs Menü ──
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) HealthColors.SurfaceContainerLow else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    TargetSegmentTab(
                        title = str("🏷️ Envanter", "🏷️ Inventory"),
                        subtitle = str("Kalıcı ürün", "Reusable item"),
                        isSelected = selectedTarget == FoodScanTarget.INVENTORY,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTarget = FoodScanTarget.INVENTORY }
                    )
                    TargetSegmentTab(
                        title = str("📅 Öğün", "📅 Meal"),
                        subtitle = str("Tek tabak/etiket", "Plate / label"),
                        isSelected = selectedTarget == FoodScanTarget.DAILY_MEAL,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTarget = FoodScanTarget.DAILY_MEAL }
                    )
                    TargetSegmentTab(
                        title = str("🍽️ Menü", "🍽️ Menu"),
                        subtitle = str("Kutu kutu seç", "Pick dishes"),
                        isSelected = selectedTarget == FoodScanTarget.MENU,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTarget = FoodScanTarget.MENU }
                    )
                }
            }

            // ── Ongoing Analysis Loading State Card ──
            AnimatedVisibility(
                visible = isAnalyzing,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HealthColors.Primary.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp,
                            color = HealthColors.Primary
                        )
                        Column {
                            val isBarcodeScan = !capturedPhoto?.detectedBarcode.isNullOrBlank()
                            Text(
                                text = if (isBarcodeScan) {
                                    str("Barkod Sorgulanıyor...", "Looking Up Barcode...")
                                } else {
                                    str("Yapay Zeka Analiz Ediyor...", "AI Is Analyzing...")
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isBarcodeScan) {
                                    str(
                                        "Ürün bilgileri ücretsiz OpenFoodFacts veritabanından getiriliyor...",
                                        "Fetching product nutrition from the free OpenFoodFacts database..."
                                    )
                                } else when (selectedTarget) {
                                    FoodScanTarget.INVENTORY -> str(
                                        "Ürün isimleri, paket birimleri ve tüm makrolar envanter formatına dönüştürülüyor...",
                                        "Converting product names, package units, and macros into inventory format..."
                                    )
                                    FoodScanTarget.DAILY_MEAL -> str(
                                        "Etiketteki besin değerleri günlüğünüze aktarılıyor...",
                                        "Extracting nutrition values from the label into your log..."
                                    )
                                    FoodScanTarget.MENU -> str(
                                        "Menüdeki yemekler ayrıştırılıyor — birazdan kutucuklardan seçebileceksin...",
                                        "Parsing dishes on the menu into selectable option boxes..."
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // ── Optional Custom Product Name (for Inventory) ──
            if (selectedTarget == FoodScanTarget.INVENTORY) {
                OutlinedTextField(
                    value = customProductName,
                    onValueChange = { customProductName = it },
                    label = { Text(str("Ürün Adı (Opsiyonel)", "Product Name (Optional)")) },
                    placeholder = {
                        Text(
                            str("Boş bırakırsan AI / barkod belirler", "Leave blank to use AI / barcode name"),
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // ── Action Buttons: Camera & Gallery ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val resolvedCustomName = customProductName.trim().takeIf { it.isNotBlank() }
                Button(
                    onClick = {
                        cameraLauncher.launchCamera { photo ->
                            capturedPhoto = photo
                            val barcode = photo.detectedBarcode
                            if (!barcode.isNullOrBlank()) {
                                isCropDialogOpen = false
                                ocrFailedNoText = false
                                onLookupBarcode(barcode, selectedTarget, resolvedCustomName)
                            } else {
                                if (photo.imageBitmap != null) {
                                    isCropDialogOpen = true
                                }
                                if (!photo.extractedText.isNullOrBlank()) {
                                    labelInputText = photo.extractedText
                                    ocrFailedNoText = false
                                } else {
                                    ocrFailedNoText = true
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .bounceClick(),
                    shape = RoundedCornerShape(14.dp),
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
                        str("Fotoğraf Çek", "Take Photo"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = {
                        cameraLauncher.launchGallery { photo ->
                            capturedPhoto = photo
                            val barcode = photo.detectedBarcode
                            if (!barcode.isNullOrBlank()) {
                                isCropDialogOpen = false
                                ocrFailedNoText = false
                                onLookupBarcode(barcode, selectedTarget, resolvedCustomName)
                            } else {
                                if (photo.imageBitmap != null) {
                                    isCropDialogOpen = true
                                }
                                if (!photo.extractedText.isNullOrBlank()) {
                                    labelInputText = photo.extractedText
                                    ocrFailedNoText = false
                                } else {
                                    ocrFailedNoText = true
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .bounceClick(),
                    shape = RoundedCornerShape(14.dp),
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
                        str("Galeriden Seç", "Choose from Gallery"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // ── Scanning OCR Progress Banner ──
            AnimatedVisibility(
                visible = cameraLauncher.isScanning,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HealthColors.Primary.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = HealthColors.Primary
                        )
                        Text(
                            text = str(
                                "Barkod ve besin tablosu taranıyor...",
                                "Scanning barcode and nutrition label..."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // ── Captured Photo Preview (With Crop / Re-Crop Action) ──
            if (capturedPhoto?.imageBitmap != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) Color(0xFF141A28) else Color(0xFFF3F5FA),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            bitmap = capturedPhoto!!.imageBitmap!!,
                            contentDescription = str("Çekilen Etiket", "Captured Label"),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            if (!ocrFailedNoText && labelInputText.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (capturedPhoto?.isCropped == true) {
                                            str("Kırpılmış Alan Okundu ✓", "Cropped Area Read ✓")
                                        } else {
                                            str("Besin Tablosu Okundu ✓", "Nutrition Table Read ✓")
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF10B981)
                                    )
                                }
                                Text(
                                    text = str(
                                        "Değerler aşağıdaki alana aktarıldı. Kontrol edip onaylayabilirsiniz.",
                                        "Values transferred below. Review and confirm."
                                    ),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = str("Tablo Metni Bulunamadı", "No Table Text Found"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                Text(
                                    text = str(
                                        "Görsel net okunamadı. 'Alanı Kırp' butonuna basarak sadece tabloyu çerçeveleyin.",
                                        "Image couldn't be read clearly. Tap 'Crop Area' to frame only the table."
                                    ),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Re-Crop Button
                        IconButton(
                            onClick = { isCropDialogOpen = true },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(HealthColors.Primary.copy(alpha = 0.12f))
                                .bounceClick()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Crop,
                                contentDescription = str("Alanı Kırp", "Crop Area"),
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // ── Editable Label Text Field ──
            OutlinedTextField(
                value = labelInputText,
                onValueChange = {
                    labelInputText = it
                    if (it.isNotBlank()) ocrFailedNoText = false
                },
                label = {
                    Text(
                        when (selectedTarget) {
                            FoodScanTarget.INVENTORY -> str("Taranan Envanter / Ürün Metni", "Scanned Inventory / Product Text")
                            FoodScanTarget.DAILY_MEAL -> str("Taranan / Girilen Besin Tablosu Metni", "Scanned / Entered Nutrition Label Text")
                            FoodScanTarget.MENU -> str("Menü Metni (İsteğe Bağlı)", "Menu Text (Optional)")
                        }
                    )
                },
                placeholder = {
                    Text(
                        if (selectedTarget == FoodScanTarget.MENU) {
                            str(
                                "Örn: Makarna, Izgara Tavuk, Hamburger, Mercimek Çorbası... (veya yukarıdan fotoğraf çek)",
                                "E.g.: Pasta, Grilled Chicken, Burger, Lentil Soup... (or snap a menu photo)"
                            )
                        } else {
                            str(
                                "Kameradan taranan veya elle girilen metin: 100g için 280 kcal, 22g protein, 18g karb, 9g yağ...",
                                "Text scanned from camera or entered manually: per 100g 280 kcal, 22g protein, 18g carbs, 9g fat..."
                            )
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                minLines = 3,
                maxLines = 6
            )

            // ── Consumed Portion Field (Relevant for Daily Meal) ──
            if (selectedTarget == FoodScanTarget.DAILY_MEAL) {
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

            Spacer(modifier = Modifier.height(4.dp))

            // ── Primary Action Button: Extract & Calculate with AI ──
            Button(
                onClick = {
                    val promptBase = labelInputText.trim()
                    val fullPrompt = when (selectedTarget) {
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
                            trEn(
                                "Fotoğraftaki yemeği ve porsiyonunu analiz et (Tüketilen porsiyon: $labelPortionInfo)",
                                "Analyze the meal and portion in this photo (Consumed serving: $labelPortionInfo)",
                                lang
                            )
                        } else {
                            trEn(
                                "$promptBase (Tüketilen porsiyon: $labelPortionInfo)",
                                "$promptBase (Consumed serving: $labelPortionInfo)",
                                lang
                            )
                        }
                        FoodScanTarget.INVENTORY -> promptBase
                    }
                    // In MENU mode always send imageBase64 when captured so Gemini Vision sees menu layout cleanly
                    val imagePayload = if (selectedTarget == FoodScanTarget.MENU || promptBase.isBlank()) {
                        capturedPhoto?.base64
                    } else null
                    val resolvedName = if (selectedTarget == FoodScanTarget.INVENTORY) {
                        customProductName.trim().takeIf { it.isNotBlank() }
                    } else null
                    onAnalyze(fullPrompt, imagePayload, selectedTarget, resolvedName)
                },
                enabled = (labelInputText.isNotBlank() || !capturedPhoto?.base64.isNullOrBlank()) && !isAnalyzing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .bounceClick(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HealthColors.Primary,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (selectedTarget) {
                        FoodScanTarget.INVENTORY -> str("AI ile Envanterime Çıkar ve Kaydet", "Extract & Save to Inventory with AI")
                        FoodScanTarget.DAILY_MEAL -> str("AI ile Besin Değerlerini Çıkar ve Ekle", "Extract & Add Nutrition with AI")
                        FoodScanTarget.MENU -> str("AI ile Menü Seçeneklerini Çıkar", "Extract Menu Options with AI")
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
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
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = titleColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.Normal,
                color = subtitleColor
            )
        }
    }
}
