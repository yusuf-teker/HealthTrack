package com.yusufteker.healthtrack.feature.analytics.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.utils.rememberExternalAppLauncher
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.bounceClick
import kotlinx.coroutines.Dispatchers
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreenRoot(
    viewModel: AnalyticsViewModel = koinViewModel(),
    onClose: (() -> Unit)? = null,
    onShowToast: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)
    val appLauncher = rememberExternalAppLauncher()
    val lang = appLang()

    @Suppress("DEPRECATION")
    BackHandler(enabled = state.activeCategory != null || onClose != null) {
        if (state.activeCategory != null) {
            viewModel.onIntent(AnalyticsIntent.OnCloseCategory)
        } else {
            onClose?.invoke()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is AnalyticsEffect.ShareToWhatsApp -> {
                    val launched = appLauncher.shareToWhatsApp(effect.message, effect.phoneNumber)
                    if (launched) {
                        viewModel.onIntent(AnalyticsIntent.OnReportSentToWhatsApp(effect.reportId))
                    } else {
                        onShowToast(trEn("WhatsApp açılamadı.", "Could not open WhatsApp."))
                    }
                }
            }
        }
    }

    if (onClose != null) {
        Scaffold(
            modifier = modifier,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = state.activeCategory?.localizedTitle(lang)
                                ?: str("AI Analiz & Rapor", "AI Analytics & Reports"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                if (state.activeCategory != null) {
                                    viewModel.onIntent(AnalyticsIntent.OnCloseCategory)
                                } else {
                                    onClose()
                                }
                            },
                            modifier = Modifier.bounceClick()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = str("Geri", "Back")
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
            ) {
                AnalyticsScreen(
                    state = state,
                    onIntent = viewModel::onIntent,
                    showInlineCategoryHeader = false,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    } else {
        AnalyticsScreen(
            state = state,
            onIntent = viewModel::onIntent,
            modifier = modifier
        )
    }
}

