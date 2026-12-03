package com.yusufteker.healthtrack.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.str

/**
 * Supported watch and smart scale brands for device sync guidance.
 */
enum class DeviceSyncBrand(
    val labelTr: String,
    val labelEn: String,
    val shortTagTr: String,
    val shortTagEn: String,
    val icon: ImageVector,
    val accentColor: Color
) {
    APPLE("Apple Watch", "Apple Watch", "iPhone & Saat", "iPhone & Watch", Icons.Rounded.Watch, Color(0xFF94A3B8)),
    SAMSUNG("Samsung", "Samsung", "Galaxy Saat", "Galaxy Watch", Icons.Rounded.Watch, Color(0xFF38BDF8)),
    XIAOMI("Xiaomi", "Xiaomi", "Saat & Tartı", "Band & Scale", Icons.Rounded.MonitorWeight, Color(0xFFF97316)),
    HUAWEI("Huawei", "Huawei", "Bulut & Saat", "Cloud & Watch", Icons.Rounded.DirectionsRun, Color(0xFFEF4444)),
    GARMIN("Garmin", "Garmin", "Saat & Tartı", "Watch & Scale", Icons.Rounded.FitnessCenter, Color(0xFF0EA5E9)),
    AMAZFIT("Amazfit", "Amazfit", "Zepp Cihaz", "Zepp Device", Icons.Rounded.DirectionsRun, Color(0xFFF59E0B)),
    WEAR_OS("WearOS", "WearOS", "Pixel & Fit", "Pixel & Fit", Icons.Rounded.HealthAndSafety, Color(0xFF10B981)),
    POLAR_FITBIT("Polar / Fitbit", "Polar / Fitbit", "Spor Saati", "Sport Watch", Icons.Rounded.Favorite, Color(0xFFEC4899)),
    OTHER("Diğer", "Other", "Diğer Marka", "Other Brand", Icons.Rounded.DevicesOther, Color(0xFF8B5CF6))
}

/**
 * Callbacks and status for optional Huawei Health Direct Cloud integration.
 */
data class HuaweiCloudControls(
    val isConnected: Boolean,
    val needsReauth: Boolean,
    val isBusy: Boolean,
    val lastSyncSummary: String?,
    val onConnect: () -> Unit,
    val onSyncNow: () -> Unit,
    val onRequestDisconnect: () -> Unit
)

private data class BrandStepCopy(
    val title: String,
    val nextActionSummary: String,
    val checklistSteps: List<String>
)

@Composable
private fun brandStepCopy(
    brand: DeviceSyncBrand,
    platformName: String
): BrandStepCopy {
    val isAppleHealth = platformName.contains("Apple", ignoreCase = true)
    return when (brand) {
        DeviceSyncBrand.APPLE -> BrandStepCopy(
            title = str("Apple Watch & Sağlık", "Apple Watch & Health"),
            nextActionSummary = if (isAppleHealth) {
                str(
                    "Apple Sağlık okuma izinlerini açın, verileriniz otomatik gelsin.",
                    "Allow Apple Health read permissions so your data syncs automatically."
                )
            } else {
                str(
                    "iPhone'unuzda aynı hesapla giriş yapınca Apple Watch verileri buluttan otomatik gelir.",
                    "Sign in with the same account on your iPhone to sync Apple Watch data via cloud."
                )
            },
            checklistSteps = if (isAppleHealth) {
                listOf(
                    str("Aşağıdan Apple Sağlık ayarlarını açın.", "Open Apple Health settings below."),
                    str("Egzersiz, Adım, Nabız ve Kilo izinlerini aktif edin.", "Enable Workout, Steps, Heart Rate & Weight permissions."),
                    str("Geri dönüp Devam Et'e dokunun.", "Return and tap Continue.")
                )
            } else {
                listOf(
                    str("Apple Watch yalnızca iPhone'daki Apple Sağlık ile çalışır.", "Apple Watch pairs only with Apple Health on iPhone."),
                    str("iPhone'da HealthTrack uygulamasına aynı hesabınızla girin.", "Sign into HealthTrack on your iPhone with this same account."),
                    str("Antrenman ve kilolarınız Android cihazınıza otomatik yansır.", "Workouts and weigh-ins sync automatically to Android.")
                )
            }
        )

        DeviceSyncBrand.HUAWEI -> BrandStepCopy(
            title = str("Huawei Sağlık", "Huawei Health"),
            nextActionSummary = str(
                "HUAWEI ID ile bağlanın; adım, antrenman ve tartı verileriniz doğrudan aktarılsın.",
                "Connect with your HUAWEI ID to sync steps, workouts, and weigh-ins directly."
            ),
            checklistSteps = listOf(
                str("Huawei Sağlık uygulamasında Ben → Ayarlar → Verileri bulutla eşitle açık olsun.", "In Huawei Health app, keep Me → Settings → Sync data to cloud enabled."),
                str("Aşağıdaki butonla HUAWEI ID üzerinden tüm izinleri onaylayın.", "Tap the button below and approve all permissions via HUAWEI ID."),
                str("İsteğe bağlı olarak $platformName üzerinden yerel köprü de kullanabilirsiniz.", "Optionally, you can also sync via local $platformName bridge.")
            )
        )

        DeviceSyncBrand.SAMSUNG -> BrandStepCopy(
            title = str("Samsung Health", "Samsung Health"),
            nextActionSummary = str(
                "Samsung Health içinden $platformName paylaşımını açın.",
                "Enable $platformName sharing inside Samsung Health."
            ),
            checklistSteps = listOf(
                str("Samsung Health → Ayarlar → $platformName menüsünü açın.", "Open Samsung Health → Settings → $platformName."),
                str("Egzersiz, Adım, Nabız ve Kilo izinlerini açın.", "Allow Exercise, Steps, Heart Rate, and Weight."),
                str("HealthTrack'e dönüp Devam Et'e dokunun.", "Return to HealthTrack and tap Continue.")
            )
        )

        DeviceSyncBrand.XIAOMI -> BrandStepCopy(
            title = str("Xiaomi Saat & Tartı", "Xiaomi Band & Scale"),
            nextActionSummary = str(
                "Mi Fitness veya Zepp Life üzerinden $platformName paylaşımını aktif edin.",
                "Enable $platformName sharing in Mi Fitness or Zepp Life."
            ),
            checklistSteps = listOf(
                str("Mi Fitness / Zepp: Profil → Üçüncü Taraf Verileri → $platformName'i açın.", "Mi Fitness / Zepp: Profile → Third-Party Data → enable $platformName."),
                str("Zepp Life (eski Mi Fit) için Google Fit köprüsünü etkinleştirin.", "For Zepp Life, connect Google Fit and sync it with $platformName."),
                str("Mi Scale 1 & 2 için Kilo sekmesindeki Tartıl butonunu doğrudan kullanabilirsiniz.", "For Mi Scale 1 & 2, tap Scale directly on the Weight screen.")
            )
        )

        DeviceSyncBrand.GARMIN -> BrandStepCopy(
            title = str("Garmin Connect", "Garmin Connect"),
            nextActionSummary = str(
                "Garmin Connect üzerinden $platformName paylaşımını etkinleştirin.",
                "Enable $platformName sharing inside Garmin Connect."
            ),
            checklistSteps = listOf(
                str("Garmin Connect → Ayarlar → Bağlı Uygulamalar'a girin.", "Open Garmin Connect → Settings → Connected Apps."),
                str("\"$platformName\" seçeneğini aktif edip veri izinlerini açın.", "Enable \"$platformName\" and allow data sharing."),
                str("Geri dönüp Devam Et'e dokunun.", "Return and tap Continue.")
            )
        )

        DeviceSyncBrand.AMAZFIT -> BrandStepCopy(
            title = str("Amazfit (Zepp)", "Amazfit (Zepp)"),
            nextActionSummary = str(
                "Zepp uygulamasından $platformName paylaşımını onaylayın.",
                "Approve $platformName sharing in the Zepp app."
            ),
            checklistSteps = listOf(
                str("Zepp → Profil → Hesap Ekle menüsüne girin.", "Open Zepp → Profile → Add Accounts."),
                str("\"$platformName\" seçeneğini seçip izinleri onaylayın.", "Select \"$platformName\" and grant permissions."),
                str("HealthTrack'e dönüp eşitleyin.", "Return to HealthTrack and sync.")
            )
        )

        DeviceSyncBrand.WEAR_OS -> BrandStepCopy(
            title = str("WearOS & Google Fit", "WearOS & Google Fit"),
            nextActionSummary = str(
                "Saat verileri için $platformName okuma izinlerini onaylayın.",
                "Allow $platformName read permissions for your watch data."
            ),
            checklistSteps = listOf(
                str("Aşağıdan $platformName ayarlarını açın.", "Open $platformName settings below."),
                str("Google Fit kullanıyorsanız Fit ayarlarından $platformName senkronunu açın.", "If using Google Fit, enable $platformName sync in Fit settings."),
                str("Geri dönüp Devam Et'e dokunun.", "Return and tap Continue.")
            )
        )

        DeviceSyncBrand.POLAR_FITBIT -> BrandStepCopy(
            title = str("Polar & Fitbit", "Polar & Fitbit"),
            nextActionSummary = str(
                "Polar Flow veya Fitbit ayarlarından $platformName senkronunu açın.",
                "Turn on $platformName sync in Polar Flow or Fitbit settings."
            ),
            checklistSteps = listOf(
                str("Uygulamanızda Ayarlar → Bağlı Uygulamalar bölümünü açın.", "Open Settings → Connected Apps in your companion app."),
                str("\"$platformName\" veri yazma iznini etkinleştirin.", "Enable writing data to \"$platformName\"."),
                str("HealthTrack'e dönüp eşitleyin.", "Return to HealthTrack and sync.")
            )
        )

        DeviceSyncBrand.OTHER -> BrandStepCopy(
            title = str("Diğer Saat & Tartı", "Other Watch & Scale"),
            nextActionSummary = str(
                "Cihaz uygulamanızda $platformName veri yazma iznini açın.",
                "Allow writing data to $platformName in your device's companion app."
            ),
            checklistSteps = listOf(
                str("Cihaz uygulamanızda Ayarlar → Bağlı Uygulamalar'ı açın.", "Open Settings → Connected Apps in your device app."),
                str("\"$platformName\" paylaşımını aktif edin.", "Enable sharing with \"$platformName\"."),
                str("HealthTrack'e dönüp Devam Et'e dokunun.", "Return to HealthTrack and tap Continue.")
            )
        )
    }
}

/**
 * Clean 2x2 big-icon brand launcher for Profile → Devices & Account.
 * Tapping any brand opens the 3-step guided wizard directly on Step 2 for that brand.
 */
@Composable
fun BrandSyncHelperSection(
    platformName: String,
    isDeviceSyncing: Boolean,
    huaweiControls: HuaweiCloudControls? = null,
    onOpenHealthSettings: () -> Unit,
    onSyncDeviceBridge: () -> Unit,
    onOpenFullGuide: (DeviceSyncBrand?) -> Unit,
    initialSelectedBrand: DeviceSyncBrand? = null,
    modifier: Modifier = Modifier
) {
    val primaryBrands = remember {
        listOf(
            DeviceSyncBrand.HUAWEI,
            DeviceSyncBrand.APPLE,
            DeviceSyncBrand.SAMSUNG,
            DeviceSyncBrand.XIAOMI
        )
    }
    val initialHighlighted = initialSelectedBrand

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = str("Markanı Seç", "Choose Your Brand"),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { onOpenFullGuide(null) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = str("Tümü", "All"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        primaryBrands.chunked(2).forEach { rowBrands ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowBrands.forEach { brand ->
                    val isHighlighted = initialHighlighted == brand
                    val isHuaweiConnected = brand == DeviceSyncBrand.HUAWEI &&
                        huaweiControls?.isConnected == true &&
                        !huaweiControls.needsReauth

                    Surface(
                        color = if (isHighlighted) {
                            brand.accentColor.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isHighlighted) {
                                brand.accentColor.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenFullGuide(brand) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(brand.accentColor.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = brand.icon,
                                    contentDescription = null,
                                    tint = brand.accentColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = str(brand.labelTr, brand.labelEn),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (isHuaweiConnected) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981))
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 3-step guided wizard for connecting smartwatches and smart scales across supported brands.
 */
@Composable
fun DeviceConnectionGuideDialog(
    platformName: String = "Health Connect",
    onOpenHealthSettings: () -> Unit,
    onSyncNow: () -> Unit,
    onDismiss: () -> Unit,
    initialBrand: DeviceSyncBrand? = null,
    huaweiControls: HuaweiCloudControls? = null
) {
    var selectedBrand by remember(initialBrand) { mutableStateOf(initialBrand) }
    var currentStep by remember(initialBrand) { mutableStateOf(if (initialBrand != null) 2 else 1) }
    var showDetails by remember(selectedBrand, currentStep) { mutableStateOf(false) }

    val isAppleHealth = remember(platformName) {
        platformName.contains("Apple", ignoreCase = true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.imePadding(),
        shape = RoundedCornerShape(26.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (currentStep > 1) {
                        IconButton(
                            onClick = {
                                showDetails = false
                                currentStep = (currentStep - 1).coerceAtLeast(1)
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = str("Geri", "Back"),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(34.dp))
                    }

                    Surface(
                        color = HealthColors.Primary.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = str("Adım $currentStep/3", "Step $currentStep/3"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = HealthColors.Primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = str("Kapat", "Close"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (1..3).forEach { stepIdx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (stepIdx <= currentStep) {
                                        HealthColors.Primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                    }
                                )
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "device_wizard_step"
                ) { step ->
                    when (step) {
                        1 -> WizardStepSelectBrand(
                            huaweiControls = huaweiControls,
                            onSelectBrand = { brand ->
                                selectedBrand = brand
                                showDetails = false
                                currentStep = 2
                            }
                        )

                        2 -> {
                            val activeBrand = selectedBrand ?: DeviceSyncBrand.HUAWEI
                            WizardStepConnectBrand(
                                brand = activeBrand,
                                platformName = platformName,
                                isAppleHealth = isAppleHealth,
                                huaweiControls = huaweiControls,
                                showDetails = showDetails,
                                onToggleDetails = { showDetails = !showDetails },
                                onOpenHealthSettings = onOpenHealthSettings,
                                onContinueToSync = {
                                    showDetails = false
                                    currentStep = 3
                                },
                                onDismiss = onDismiss
                            )
                        }

                        else -> WizardStepFinalSync(
                            showDetails = showDetails,
                            onToggleDetails = { showDetails = !showDetails },
                            onSyncNow = {
                                onSyncNow()
                                onDismiss()
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = null
    )
}

@Composable
private fun WizardStepSelectBrand(
    huaweiControls: HuaweiCloudControls?,
    onSelectBrand: (DeviceSyncBrand) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = str("Cihazını Seç", "Select Your Device"),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = str("Başlamak için markana dokun.", "Tap your brand to get started."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        DeviceSyncBrand.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { brand ->
                    val isHuaweiConnected = brand == DeviceSyncBrand.HUAWEI &&
                        huaweiControls?.isConnected == true &&
                        !huaweiControls.needsReauth

                    Surface(
                        color = brand.accentColor.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, brand.accentColor.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectBrand(brand) }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(brand.accentColor.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = brand.icon,
                                        contentDescription = null,
                                        tint = brand.accentColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                if (isHuaweiConnected) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF10B981))
                                    )
                                }
                            }
                            Text(
                                text = str(brand.labelTr, brand.labelEn),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = str(brand.shortTagTr, brand.shortTagEn),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun WizardStepConnectBrand(
    brand: DeviceSyncBrand,
    platformName: String,
    isAppleHealth: Boolean,
    huaweiControls: HuaweiCloudControls?,
    showDetails: Boolean,
    onToggleDetails: () -> Unit,
    onOpenHealthSettings: () -> Unit,
    onContinueToSync: () -> Unit,
    onDismiss: () -> Unit
) {
    val copy = brandStepCopy(brand = brand, platformName = platformName)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(brand.accentColor.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = brand.icon,
                contentDescription = null,
                tint = brand.accentColor,
                modifier = Modifier.size(30.dp)
            )
        }

        Text(
            text = copy.title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Text(
            text = copy.nextActionSummary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        when {
            brand == DeviceSyncBrand.HUAWEI && huaweiControls != null -> {
                huaweiControls.lastSyncSummary?.let { summary ->
                    Surface(
                        color = brand.accentColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, brand.accentColor.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (!huaweiControls.isConnected || huaweiControls.needsReauth) {
                    Button(
                        onClick = huaweiControls.onConnect,
                        enabled = !huaweiControls.isBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = brand.accentColor,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().height(50.dp).bounceClick()
                    ) {
                        if (huaweiControls.isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                huaweiControls.isBusy -> str("Hazırlanıyor...", "Preparing...")
                                huaweiControls.needsReauth -> str("Huawei'yi Yeniden Bağla", "Reconnect Huawei")
                                else -> str("Huawei ile Bağlan", "Connect Huawei")
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                } else {
                    Button(
                        onClick = huaweiControls.onSyncNow,
                        enabled = !huaweiControls.isBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HealthColors.Primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().height(50.dp).bounceClick()
                    ) {
                        if (huaweiControls.isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (huaweiControls.isBusy) str("Eşitleniyor...", "Syncing...") else str("Şimdi Eşitle", "Sync Now"),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    OutlinedButton(
                        onClick = huaweiControls.onRequestDisconnect,
                        enabled = !huaweiControls.isBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth().height(46.dp).bounceClick()
                    ) {
                        Text(
                            text = str("Bağlantıyı Kes", "Disconnect"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }

            brand == DeviceSyncBrand.APPLE && !isAppleHealth -> {
                Surface(
                    color = brand.accentColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudSync,
                            contentDescription = null,
                            tint = brand.accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = str(
                                "iPhone'da aynı hesapla giriş yapınca veriler buluttan otomatik gelir.",
                                "Sign in with the same account on your iPhone to sync via cloud."
                            ),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HealthColors.Primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp).bounceClick()
                ) {
                    Text(
                        text = str("Anladım", "Got It"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            else -> {
                Button(
                    onClick = onOpenHealthSettings,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = brand.accentColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp).bounceClick()
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = str("$platformName Ayarlarını Aç", "Open $platformName Settings"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                FilledTonalButton(
                    onClick = onContinueToSync,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).bounceClick()
                ) {
                    Text(
                        text = str("İzin Verdim · Devam Et", "Allowed · Continue"),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        ExpandableChecklistBlock(
            title = str("Yapılacakları Gör", "See Steps"),
            accentColor = brand.accentColor,
            expanded = showDetails,
            onToggle = onToggleDetails,
            items = copy.checklistSteps,
            numbered = true
        )
    }
}

@Composable
private fun WizardStepFinalSync(
    showDetails: Boolean,
    onToggleDetails: () -> Unit,
    onSyncNow: () -> Unit
) {
    val protectionPoints = listOf(
        str("Aynı gün birden fazla tartım varsa en son ölçüm alınır.", "Multiple weigh-ins on the same day keep the latest reading."),
        str("Aynı antrenman saat ve telefondan gelirse çift sayılmaz.", "Duplicate workouts from watch and phone aren't double-counted."),
        str("Sildiğiniz kayıtlar tekrar eşitlemede geri gelmez.", "Records you delete won't return on future syncs.")
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(HealthColors.Primary.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Sync,
                contentDescription = null,
                tint = HealthColors.Primary,
                modifier = Modifier.size(30.dp)
            )
        }

        Text(
            text = str("Son Adım: Eşitle", "Final Step: Sync"),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Text(
            text = str(
                "İzinleri açtıysan verilerini şimdi alalım.",
                "If permissions are ready, let's pull your data now."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Button(
            onClick = onSyncNow,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = HealthColors.Primary,
                contentColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth().height(50.dp).bounceClick()
        ) {
            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = str("Şimdi Eşitle", "Sync Now"),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }

        ExpandableChecklistBlock(
            title = str("Verilerim nasıl korunur?", "How is my data protected?"),
            accentColor = HealthColors.NutrientProtein,
            expanded = showDetails,
            onToggle = onToggleDetails,
            items = protectionPoints,
            numbered = false
        )
    }
}

@Composable
private fun ExpandableChecklistBlock(
    title: String,
    accentColor: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    items: List<String>,
    numbered: Boolean
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items.forEachIndexed { idx, line ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (numbered) "${idx + 1}." else "•",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = accentColor
                            )
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dismissible ("Tekrar Gösterme") prompt card shown on Workout/Weight screens
 * when no smartwatch or smart scale is connected yet.
 */
@Composable
fun DeviceConnectHintCard(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    description: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    onDismissForever: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = accentColor.copy(alpha = 0.08f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.26f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = accentColor.copy(alpha = 0.18f),
                        contentColor = accentColor
                    ),
                    modifier = Modifier.weight(1f).bounceClick()
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                TextButton(
                    onClick = onDismissForever,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = str("Tekrar Gösterme", "Don't Show Again"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
