package com.yusufteker.healthtrack.feature.analytics.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yusufteker.healthtrack.core.model.AnalysisPeriodType
import com.yusufteker.healthtrack.core.utils.rememberExternalAppLauncher
import com.yusufteker.healthtrack.core.utils.rememberWeeklyReportNotifier
import com.yusufteker.healthtrack.feature.analytics.presentation.components.ActiveReportSummaryCard
import com.yusufteker.healthtrack.feature.analytics.presentation.components.AiAnalysisHeroCard
import com.yusufteker.healthtrack.feature.analytics.presentation.components.AnalyticsCategoriesGrid
import com.yusufteker.healthtrack.feature.analytics.presentation.components.CompactPeriodHeader
import com.yusufteker.healthtrack.feature.analytics.presentation.components.DiscoveriesCategoryView
import com.yusufteker.healthtrack.feature.analytics.presentation.components.MetabolismTdeeCategoryView
import com.yusufteker.healthtrack.feature.analytics.presentation.components.PendingAutoWeeklyStrip
import com.yusufteker.healthtrack.feature.analytics.presentation.components.ReportArchiveCategoryView
import com.yusufteker.healthtrack.feature.analytics.presentation.components.ReportDetailCategoryView
import com.yusufteker.healthtrack.feature.analytics.presentation.components.WhatsAppAutomationCategoryView
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.HealthToastHost
import com.yusufteker.healthtrack.ui.components.SpotlightTargetId
import com.yusufteker.healthtrack.ui.components.ToastType
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import com.yusufteker.healthtrack.ui.components.spotlightTarget

@Composable
fun AnalyticsScreen(
    state: AnalyticsState,
    onIntent: (AnalyticsIntent) -> Unit,
    showInlineCategoryHeader: Boolean = true,
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val appLauncher = rememberExternalAppLauncher()
    val reportNotifier = rememberWeeklyReportNotifier()
    val hubScrollState = rememberScrollState()

    LaunchedEffect(state.autoWeeklyWhatsApp) {
        if (state.autoWeeklyWhatsApp) {
            reportNotifier.scheduleSundayEveningReminder(hour = 21, minute = 0)
        } else {
            reportNotifier.cancelSundayEveningReminder()
        }
    }

    val permGrantedMsg = str(
        "🔔 Bildirim izni verildi! Haftalık raporlarınız kilit ekranınıza gelecek.",
        "🔔 Notification permission granted! Your weekly reports will arrive on your lock screen."
    )
    val permDeniedMsg = str(
        "⚠️ Bildirim izni verilmedi. Ayarlardan bildirimlere izin verebilirsiniz.",
        "⚠️ Notification permission denied. You can enable notifications in Settings."
    )
    val testNotifSentMsg = str(
        "🔔 Test bildirimi gönderildi! Bildirime dokunarak doğrudan WhatsApp'ı açabilirsiniz.",
        "🔔 Test notification sent! Tap the notification to open WhatsApp directly."
    )
    val reportPreparingMsg = str(
        "Rapor hazırlanıyor, tamamlanınca bildirimi test edebilirsiniz.",
        "Generating report, you can test the notification once it is ready."
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedContent(
            targetState = state.activeCategory,
            transitionSpec = {
                val enteringCategory = targetState != null && initialState == null
                if (enteringCategory) {
                    (slideInHorizontally(tween(240)) { it / 5 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(200)) { -it / 6 } + fadeOut(tween(180)))
                } else {
                    (slideInHorizontally(tween(240)) { -it / 6 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(200)) { it / 5 } + fadeOut(tween(180)))
                }
            },
            label = "analytics_category_nav"
        ) { category ->
            when (category) {
                null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .clearFocusOnTap()
                            .verticalScroll(hubScrollState)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AnimatedVisibility(
                            visible = state.pendingAutoWeeklyReport != null,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            state.pendingAutoWeeklyReport?.let { autoReport ->
                                PendingAutoWeeklyStrip(
                                    report = autoReport,
                                    onOpenReport = {
                                        onIntent(AnalyticsIntent.OnSelectSavedReport(autoReport))
                                        onIntent(AnalyticsIntent.OnDismissPendingAutoReport)
                                    },
                                    onDismiss = { onIntent(AnalyticsIntent.OnDismissPendingAutoReport) }
                                )
                            }
                        }

                        CompactPeriodHeader(
                            state = state,
                            onPeriodChanged = { onIntent(AnalyticsIntent.OnPeriodTypeChanged(it)) },
                            onDateSelected = { onIntent(AnalyticsIntent.OnDateSelected(it)) },
                            onShiftDay = { onIntent(AnalyticsIntent.OnShiftDay(it)) },
                            onShiftWeek = { onIntent(AnalyticsIntent.OnShiftWeek(it)) },
                            onSelectWeekMonday = { onIntent(AnalyticsIntent.OnSelectWeekByDate(it)) }
                        )

                        AiAnalysisHeroCard(
                            state = state,
                            onGenerateClick = { onIntent(AnalyticsIntent.OnGenerateReportClicked) }
                        )

                        state.currentReport?.let { activeReport ->
                            ActiveReportSummaryCard(
                                report = activeReport,
                                onOpenReportDetail = {
                                    onIntent(AnalyticsIntent.OnOpenCategory(AnalyticsCategory.REPORT_DETAIL))
                                },
                                modifier = Modifier.spotlightTarget(SpotlightTargetId.ANALYTICS_REPORT_CARD)
                            )
                        }

                        AnalyticsCategoriesGrid(
                            state = state,
                            onOpenCategory = { selectedCategory ->
                                onIntent(AnalyticsIntent.OnOpenCategory(selectedCategory))
                            }
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

                AnalyticsCategory.REPORT_DETAIL -> {
                    ReportDetailCategoryView(
                        state = state,
                        showInlineCategoryHeader = showInlineCategoryHeader,
                        onBack = { onIntent(AnalyticsIntent.OnCloseCategory) },
                        onShareWhatsApp = { report ->
                            val formatted = report.toWhatsAppMessage(state.userName, lang)
                            appLauncher.shareToWhatsApp(formatted, state.whatsAppPhone)
                            onIntent(AnalyticsIntent.OnReportSentToWhatsApp(report.id))
                        }
                    )
                }

                AnalyticsCategory.METABOLISM_TDEE -> {
                    MetabolismTdeeCategoryView(
                        result = state.adaptiveTdee,
                        showInlineCategoryHeader = showInlineCategoryHeader,
                        onBack = { onIntent(AnalyticsIntent.OnCloseCategory) },
                        onApplyTarget = { newCal ->
                            onIntent(AnalyticsIntent.OnApplyAdaptiveCalorieTarget(newCal))
                        }
                    )
                }

                AnalyticsCategory.DISCOVERIES -> {
                    DiscoveriesCategoryView(
                        state = state,
                        showInlineCategoryHeader = showInlineCategoryHeader,
                        onBack = { onIntent(AnalyticsIntent.OnCloseCategory) }
                    )
                }

                AnalyticsCategory.REPORT_ARCHIVE -> {
                    ReportArchiveCategoryView(
                        state = state,
                        showInlineCategoryHeader = showInlineCategoryHeader,
                        onBack = { onIntent(AnalyticsIntent.OnCloseCategory) },
                        onSelectReport = { onIntent(AnalyticsIntent.OnSelectSavedReport(it)) },
                        onShareWhatsApp = { item ->
                            val formatted = item.toWhatsAppMessage(state.userName, lang)
                            appLauncher.shareToWhatsApp(formatted, state.whatsAppPhone)
                            onIntent(AnalyticsIntent.OnReportSentToWhatsApp(item.id))
                        },
                        onDeleteReport = { reportId ->
                            onIntent(AnalyticsIntent.OnDeleteReport(reportId))
                        }
                    )
                }

                AnalyticsCategory.WHATSAPP_AUTOMATION -> {
                    WhatsAppAutomationCategoryView(
                        state = state,
                        showInlineCategoryHeader = showInlineCategoryHeader,
                        hasNotificationPermission = reportNotifier.hasPermission,
                        onBack = { onIntent(AnalyticsIntent.OnCloseCategory) },
                        onIntent = onIntent,
                        onRequestNotificationPermission = {
                            reportNotifier.requestPermission { granted ->
                                if (granted) {
                                    onIntent(AnalyticsIntent.OnShowInfoMessage(permGrantedMsg))
                                } else {
                                    onIntent(AnalyticsIntent.OnShowInfoMessage(permDeniedMsg))
                                }
                            }
                        },
                        onSendTestNotification = {
                            val targetReport = state.currentReport
                                ?: state.recentReports.firstOrNull { it.periodType == AnalysisPeriodType.WEEKLY }
                                ?: state.recentReports.firstOrNull()
                            if (targetReport != null) {
                                reportNotifier.sendReportNotification(
                                    report = targetReport,
                                    whatsAppPhone = state.whatsAppPhone,
                                    userName = state.userName
                                )
                                onIntent(AnalyticsIntent.OnShowInfoMessage(testNotifSentMsg))
                            } else {
                                onIntent(AnalyticsIntent.OnPeriodTypeChanged(AnalysisPeriodType.WEEKLY))
                                onIntent(AnalyticsIntent.OnGenerateReportClicked)
                                onIntent(AnalyticsIntent.OnShowInfoMessage(reportPreparingMsg))
                            }
                        },
                        onSendLatestWeeklyNow = {
                            val weekly = state.currentReport?.takeIf { it.periodType == AnalysisPeriodType.WEEKLY }
                                ?: state.recentReports.firstOrNull { it.periodType == AnalysisPeriodType.WEEKLY }
                                ?: state.currentReport
                            if (weekly != null) {
                                val formatted = weekly.toWhatsAppMessage(state.userName, lang)
                                appLauncher.shareToWhatsApp(formatted, state.whatsAppPhone)
                                onIntent(AnalyticsIntent.OnReportSentToWhatsApp(weekly.id))
                            } else {
                                onIntent(AnalyticsIntent.OnPeriodTypeChanged(AnalysisPeriodType.WEEKLY))
                                onIntent(AnalyticsIntent.OnGenerateReportClicked)
                            }
                        }
                    )
                }
            }
        }

        HealthToastHost(
            message = state.errorMessage,
            type = ToastType.ERROR,
            onDismiss = { onIntent(AnalyticsIntent.OnDismissErrorMessage) }
        )
        HealthToastHost(
            message = state.infoMessage,
            type = ToastType.SUCCESS,
            onDismiss = { onIntent(AnalyticsIntent.OnDismissInfoMessage) }
        )
    }
}
