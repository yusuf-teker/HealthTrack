package com.yusufteker.healthtrack

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.detectSystemLanguage
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.utils.WidgetDeepLinkBus

class MainActivity : ComponentActivity() {
    /**
     * Uygulamanın başlangıç noktası.
     * Splash ekranını ve edge-to-edge görünümü başlatır; intent'ten başlangıç sekmesini,
     * AI Analiz açılışını ve deep link'i çözer, [App] arayüzünü yükler ve Health Connect
     * izin açıklaması intent'i geldiyse veri kullanım diyalogunu gösterir.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val isHealthRationaleIntent = intent?.action == "androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE" ||
            intent?.action == "android.intent.action.VIEW_PERMISSION_USAGE"

        val initialTab = resolveTabFromIntent(intent)
        val initialOpenAnalytics = resolveOpenAnalyticsFromIntent(intent)
        dispatchDeepLinkIfPresent(intent)

        setContent {
            App(initialTab = initialTab, initialOpenAnalytics = initialOpenAnalytics)
        }

        if (isHealthRationaleIntent) {
            val savedCode = getSharedPreferences("${packageName}_preferences", MODE_PRIVATE)
                .getString(LocalizationManager.KEY_APP_LANGUAGE, null)
            val lang = AppLanguage.fromCode(savedCode) ?: detectSystemLanguage()

            AlertDialog.Builder(this)
                .setTitle(trEn("Health Connect Veri Kullanımı", "Health Connect Data Usage", lang))
                .setMessage(
                    trEn(
                        "HealthTrack; kilo, vücut yağı, kas kütlesi, adım, mesafe, egzersiz, yakılan kalori ve kalp atış hızı verilerinizi yalnızca uygulama içi sağlık analizlerinizi sunmak ve cihazlarınız arasında senkronize etmek amacıyla okur. Verileriniz üçüncü taraflara satılmaz ve reklam amacıyla kullanılmaz.",
                        "HealthTrack reads your weight, body fat, muscle mass, steps, distance, workouts, burned calories, and heart rate data solely to provide in-app health insights and sync across your devices. Your data is never sold to third parties or used for advertising.",
                        lang
                    )
                )
                .setPositiveButton(trEn("Gizlilik Politikası", "Privacy Policy", lang)) { _, _ ->
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://healthtrack-38ke.onrender.com/privacy")))
                }
                .setNegativeButton(trEn("Kapat", "Close", lang), null)
                .show()
        }
    }

    private var fcmRefreshPosted = false

    /**
     * Uygulama ön plana her geldiğinde UI açılışını bloklamadan 1.5 sn gecikmeyle
     * push bildirim token'ının yenilenmesini tetikler.
     */
    override fun onResume() {
        super.onResume()
        if (!fcmRefreshPosted) {
            fcmRefreshPosted = true
            window.decorView.postDelayed({
                fcmRefreshPosted = false
                refreshFcmToken()
            }, 1500L)
        }
    }

    /**
     * Firebase (FCM) / Huawei (HMS) push bildirim token'ını alıp sunucuya senkronize eder.
     * Push bildirimlerinin çalışması için gereklidir.
     */
    private fun refreshFcmToken() {
        MobileServicesHelper.refreshPushToken(this, lifecycleScope)
    }

    /**
     * Uygulama zaten açıkken (`singleTask`) widget, bildirim veya `healthtrack://` deep link'i
     * ile yeniden açıldığında yeni intent'i yakalayıp ilgili sekmeye veya aksiyona yönlendirir.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        dispatchDeepLinkIfPresent(intent)
    }

    /**
     * Açılış intent'indeki `tab` sorgu parametresi, `open_tab` extra'sı veya URI host'undan
     * başlangıç sekmesini (`WORKOUT`, `WEIGHT`, `CHALLENGE`, varsayılan `FOOD`) belirler.
     */
    private fun resolveTabFromIntent(intent: Intent?): HealthTab? {
        val data = intent?.data
        val tabParam = data?.getQueryParameter("tab")?.uppercase()
            ?: intent?.getStringExtra("open_tab")?.uppercase()
            ?: data?.host?.uppercase()
        return when (tabParam) {
            "FOOD" -> HealthTab.FOOD
            "WORKOUT" -> HealthTab.WORKOUT
            "WEIGHT" -> HealthTab.WEIGHT
            "CHALLENGE" -> HealthTab.CHALLENGE
            else -> null
        }
    }

    /**
     * Intent hedefi `ANALYTICS` ise uygulamanın doğrudan AI Analiz ekranıyla açılıp
     * açılmayacağını belirler (widget veya bildirimden AI Analiz kısayolu kullanmıyorsan kaldırılabilir).
     */
    private fun resolveOpenAnalyticsFromIntent(intent: Intent?): Boolean {
        val data = intent?.data
        val tabParam = data?.getQueryParameter("tab")?.uppercase()
            ?: intent?.getStringExtra("open_tab")?.uppercase()
            ?: data?.host?.uppercase()
        return tabParam == "ANALYTICS"
    }

    /**
     * `healthtrack://` deep link URI'lerini (Huawei Health OAuth dönüşü, widget aksiyonları) veya
     * `open_tab`/`open_action` extra'larını [WidgetDeepLinkBus] üzerinden uygulama içi dinleyicilere iletir.
     */
    private fun dispatchDeepLinkIfPresent(intent: Intent?) {
        val data = intent?.dataString
        if (!data.isNullOrBlank() && data.startsWith("healthtrack://", ignoreCase = true)) {
            WidgetDeepLinkBus.emitFromUri(data)
            return
        }
        val tab = intent?.getStringExtra("open_tab")
        if (!tab.isNullOrBlank()) {
            WidgetDeepLinkBus.emit(tabName = tab, action = intent.getStringExtra("open_action"))
        }
    }
}

/**
 * Sadece Android Studio Compose tasarım önizlemesi içindir;
 * çalışma zamanında kullanılmaz, istersen güvenle kaldırabilirsin.
 */
@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
