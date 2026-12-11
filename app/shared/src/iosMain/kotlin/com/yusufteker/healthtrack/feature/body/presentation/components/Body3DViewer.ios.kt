package com.yusufteker.healthtrack.feature.body.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import com.yusufteker.healthtrack.feature.body.presentation.BodyState
import healthtrack.app.shared.generated.resources.Res
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import org.jetbrains.compose.resources.ExperimentalResourceApi
import platform.CoreGraphics.CGRectZero
import platform.UIKit.UIColor
import platform.WebKit.WKNavigation
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.darwin.NSObject
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

@OptIn(ExperimentalResourceApi::class, ExperimentalForeignApi::class, ExperimentalEncodingApi::class)
@Composable
actual fun Body3DViewer(
    state: BodyState,
    isDark: Boolean,
    accentHex: String,
    modifier: Modifier
) {
    var htmlText by remember { mutableStateOf<String?>(null) }
    var glbBase64 by remember { mutableStateOf<String?>(null) }
    var pageLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        runCatching {
            htmlText = Res.readBytes("files/body3d/body_viewer.html").decodeToString()
            glbBase64 = Base64.encode(Res.readBytes("files/body3d/human_body.glb"))
        }
    }

    val stateJson = remember(state, isDark, accentHex) {
        buildBody3DStateJson(state, isDark, accentHex)
    }

    Box(modifier = modifier) {
        if (htmlText == null || glbBase64 == null) {
            AnatomicalBodyCanvas(
                gender = state.gender,
                heightCm = state.heightCm,
                weightKg = state.weightKg,
                bodyFatPercent = state.bodyFatPercent,
                musclePercent = state.musclePercent,
                waterProgress = state.waterProgress,
                visualMode = state.visualMode,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val loadedHtml = htmlText!!
            val loadedB64 = glbBase64!!
            val navDelegate = remember(loadedB64) {
                object : NSObject(), WKNavigationDelegateProtocol {
                    override fun webView(webView: WKWebView, didFinishNavigation: WKNavigation?) {
                        pageLoaded = true
                        webView.evaluateJavaScript("window.loadGlbBase64 && window.loadGlbBase64('$loadedB64');", null)
                        webView.evaluateJavaScript("window.updateBodyState && window.updateBodyState($stateJson);", null)
                    }
                }
            }

            UIKitView(
                modifier = Modifier.fillMaxSize(),
                factory = {
                    val cfg = WKWebViewConfiguration()
                    WKWebView(frame = CGRectZero.readValue(), configuration = cfg).apply {
                        opaque = false
                        backgroundColor = UIColor.clearColor
                        scrollView.scrollEnabled = false
                        scrollView.bounces = false
                        navigationDelegate = navDelegate
                        loadHTMLString(loadedHtml, baseURL = null)
                    }
                },
                update = { webView ->
                    if (pageLoaded) {
                        webView.evaluateJavaScript(
                            "window.updateBodyState && window.updateBodyState($stateJson);",
                            null
                        )
                    }
                }
            )
        }
    }
}
