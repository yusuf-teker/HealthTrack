package com.yusufteker.healthtrack.feature.body.presentation.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import com.yusufteker.healthtrack.feature.body.presentation.BodyState
import healthtrack.app.shared.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi
import java.io.ByteArrayInputStream
import kotlin.math.abs

private const val BODY3D_HOST = "body3d.local"
private const val BODY3D_HTML_URL = "https://$BODY3D_HOST/body_viewer.html"

@OptIn(ExperimentalResourceApi::class)
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
actual fun Body3DViewer(
    state: BodyState,
    isDark: Boolean,
    accentHex: String,
    modifier: Modifier
) {
    if (LocalInspectionMode.current) {
        AnatomicalBodyCanvas(
            gender = state.gender,
            heightCm = state.heightCm,
            weightKg = state.weightKg,
            bodyFatPercent = state.bodyFatPercent,
            musclePercent = state.musclePercent,
            waterProgress = state.waterProgress,
            visualMode = state.visualMode,
            modifier = modifier
        )
        return
    }

    var htmlBytes by remember { mutableStateOf<ByteArray?>(null) }
    var glbBytes by remember { mutableStateOf<ByteArray?>(null) }
    var pageLoaded by remember { mutableStateOf(false) }
    var webGlReady by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        runCatching {
            htmlBytes = Res.readBytes("files/body3d/body_viewer.html")
            glbBytes = Res.readBytes("files/body3d/human_body.glb")
        }.onFailure { err ->
            Log.e("Body3DViewer", "Failed to read body3d resources", err)
        }
    }

    val stateJson = remember(state, isDark, accentHex) {
        buildBody3DStateJson(state, isDark, accentHex)
    }

    Box(modifier = modifier) {
        val loadedHtml = htmlBytes
        val loadedGlb = glbBytes

        if (loadedHtml != null && loadedGlb != null) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    WebView(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(AndroidColor.TRANSPARENT)
                        overScrollMode = View.OVER_SCROLL_NEVER
                        isVerticalScrollBarEnabled = false
                        isHorizontalScrollBarEnabled = false

                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = false
                            cacheMode = WebSettings.LOAD_NO_CACHE
                            allowFileAccess = false
                            allowContentAccess = false
                            setSupportZoom(false)
                            builtInZoomControls = false
                            displayZoomControls = false
                        }

                        addJavascriptInterface(
                            object {
                                @JavascriptInterface
                                fun onReady() {
                                    post { webGlReady = true }
                                }
                            },
                            "AndroidBody3D"
                        )

                        webChromeClient = object : WebChromeClient() {
                            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                                consoleMessage?.let {
                                    Log.d("Body3DViewer", "[JS ${it.messageLevel()}] ${it.message()} (line ${it.lineNumber()})")
                                }
                                return true
                            }
                        }

                        // Keep both horizontal 360° orbit and vertical scan-ring drag inside the 3D canvas
                        setOnTouchListener { v, event ->
                            when (event.actionMasked) {
                                MotionEvent.ACTION_DOWN,
                                MotionEvent.ACTION_MOVE -> {
                                    v.parent?.requestDisallowInterceptTouchEvent(true)
                                }
                                MotionEvent.ACTION_UP,
                                MotionEvent.ACTION_CANCEL -> {
                                    v.parent?.requestDisallowInterceptTouchEvent(false)
                                }
                            }
                            false
                        }

                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                val uri = request?.url ?: return null
                                if (uri.host != BODY3D_HOST) return null
                                val corsHeaders = mapOf("Access-Control-Allow-Origin" to "*")
                                return when (uri.path) {
                                    "/body_viewer.html" -> WebResourceResponse(
                                        "text/html",
                                        "utf-8",
                                        200,
                                        "OK",
                                        corsHeaders,
                                        ByteArrayInputStream(loadedHtml)
                                    )
                                    "/human_body.glb" -> WebResourceResponse(
                                        "model/gltf-binary",
                                        null,
                                        200,
                                        "OK",
                                        corsHeaders,
                                        ByteArrayInputStream(loadedGlb)
                                    )
                                    else -> null
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                pageLoaded = true
                                view?.evaluateJavascript(
                                    "window.updateBodyState && window.updateBodyState($stateJson);",
                                    null
                                )
                            }
                        }

                        loadUrl(BODY3D_HTML_URL)
                    }
                },
                update = { webView ->
                    if (pageLoaded) {
                        webView.evaluateJavascript(
                            "window.updateBodyState && window.updateBodyState($stateJson);",
                            null
                        )
                    }
                },
                onRelease = { webView ->
                    webView.stopLoading()
                    webView.destroy()
                }
            )
        }

        // Keep fallback visible until the real 3D WebGL model confirms first rendered frame
        AnimatedVisibility(
            visible = !webGlReady,
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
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
        }
    }
}
