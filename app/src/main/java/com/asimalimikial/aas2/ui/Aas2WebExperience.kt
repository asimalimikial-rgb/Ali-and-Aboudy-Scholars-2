package com.asimalimikial.aas2.ui
import android.app.Activity
import android.app.AlertDialog
import android.text.InputType
import android.webkit.JavascriptInterface
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.EditText
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewClientCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.json.JSONObject

private class Aas2NativeBridge(
    private val webView: WebView,
    private val bridgeScope: CoroutineScope,
    private val legacyProgressProvider: suspend (String) -> String
) {
    @JavascriptInterface
    fun requestLegacyProgress(learnerId: String, requestId: String) {
        if (learnerId !in setOf("ali", "aboudy") || requestId.isBlank() || requestId.length > 128) return
        bridgeScope.launch {
            val payload = runCatching { legacyProgressProvider(learnerId) }.getOrDefault("{}")
            val script = "if(typeof window.__aas2LegacyProgressResult==='function'){" +
                "window.__aas2LegacyProgressResult(${JSONObject.quote(requestId)},${JSONObject.quote(payload)});}"
            webView.post {
                if (webView.isAttachedToWindow) webView.evaluateJavascript(script, null)
            }
        }
    }
}

@Composable
fun Aas2WebExperience(
    modifier: Modifier = Modifier,
    legacyProgressProvider: suspend (String) -> String = { "{}" }
) {
    val context = LocalContext.current
    val assetLoader = remember(context) {
        WebViewAssetLoader.Builder().addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context)).build()
    }
    val bridgeScope = remember(context) { CoroutineScope(SupervisorJob() + Dispatchers.IO) }
    val webView = remember(context, assetLoader, bridgeScope) {
        WebView(context).apply {
            addJavascriptInterface(Aas2NativeBridge(this, bridgeScope, legacyProgressProvider), "AAS2Native")
            setBackgroundColor(android.graphics.Color.rgb(247, 248, 252))
            isVerticalScrollBarEnabled = false
            overScrollMode = android.view.View.OVER_SCROLL_NEVER
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                allowFileAccess = false
                allowContentAccess = false
                javaScriptCanOpenWindowsAutomatically = false
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            }
            webViewClient = object : WebViewClientCompat() {
                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                    assetLoader.shouldInterceptRequest(request.url) ?: super.shouldInterceptRequest(view, request)
            }
            webChromeClient = object : WebChromeClient() {
                override fun onJsAlert(view: WebView?, url: String?, message: String?, result: JsResult): Boolean {
                    AlertDialog.Builder(context).setTitle("Ali & Aboudy Scholars 2").setMessage(message.orEmpty())
                        .setPositiveButton(android.R.string.ok) { _, _ -> result.confirm() }
                        .setOnCancelListener { result.cancel() }.show()
                    return true
                }
                override fun onJsConfirm(view: WebView?, url: String?, message: String?, result: JsResult): Boolean {
                    AlertDialog.Builder(context).setTitle("Ali & Aboudy Scholars 2").setMessage(message.orEmpty())
                        .setPositiveButton(android.R.string.ok) { _, _ -> result.confirm() }
                        .setNegativeButton(android.R.string.cancel) { _, _ -> result.cancel() }
                        .setOnCancelListener { result.cancel() }.show()
                    return true
                }
                override fun onJsPrompt(view: WebView?, url: String?, message: String?, defaultValue: String?, result: JsPromptResult): Boolean {
                    val input = EditText(context).apply {
                        inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
                        setText(defaultValue.orEmpty()); setSelection(text.length)
                    }
                    AlertDialog.Builder(context).setTitle(message.orEmpty()).setView(input)
                        .setPositiveButton(android.R.string.ok) { _, _ -> result.confirm(input.text.toString()) }
                        .setNegativeButton(android.R.string.cancel) { _, _ -> result.cancel() }
                        .setOnCancelListener { result.cancel() }.show()
                    return true
                }
            }
            loadUrl("https://appassets.androidplatform.net/assets/learner/index.html")
        }
    }
    BackHandler {
        webView.evaluateJavascript("(function(){if(typeof window.__aas2BackHandler==='function'){window.__aas2BackHandler();return true;}return false;})()") {
            if (it != "true") (context as? Activity)?.finish()
        }
    }
    AndroidView(modifier = modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing), factory = { webView })
    DisposableEffect(webView, bridgeScope) {
        onDispose {
            bridgeScope.cancel()
            webView.stopLoading()
            webView.destroy()
        }
    }
}
