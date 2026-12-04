package com.asimalimikial.aas2.ui
import android.app.Activity
import android.net.Uri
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
import java.io.ByteArrayInputStream
import java.util.concurrent.atomic.AtomicBoolean
import com.asimalimikial.aas2.learning.WebPracticeProgressService

private fun isTrustedLearnerAssetUrl(url: String): Boolean {
    val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
    return uri.scheme == "https" &&
        uri.host == "appassets.androidplatform.net" &&
        uri.path?.startsWith("/assets/learner/") == true
}

private class Aas2NativeBridge(
    private val webView: WebView,
    private val bridgeScope: CoroutineScope,
    private val progressService: WebPracticeProgressService,
    private val trustedOrigin: AtomicBoolean
) {
    @JavascriptInterface
    fun synchronizeProgress(learnerId: String, requestId: String, legacyProgressJson: String) {
        if (!trustedOrigin() || !validLearner(learnerId) || !validRequestId(requestId)) return
        bridgeScope.launch {
            val result = runCatching { progressService.synchronize(learnerId, legacyProgressJson) }
            dispatch("window.__aas2ProgressResult", requestId, result)
        }
    }

    @JavascriptInterface
    fun submitPracticeAttempt(
        learnerId: String,
        activityId: String,
        selectedOptionId: String,
        usedHint: Boolean,
        isFinalAttempt: Boolean,
        requestId: String
    ) {
        if (!trustedOrigin() || !validLearner(learnerId) || !validRequestId(requestId)) return
        bridgeScope.launch {
            val result = runCatching {
                progressService.submitAttempt(learnerId, activityId, selectedOptionId, usedHint, requestId, isFinalAttempt)
            }
            dispatch("window.__aas2AttemptResult", requestId, result)
        }
    }

    @JavascriptInterface
    fun resetPracticeProgress(learnerId: String, requestId: String) {
        if (!trustedOrigin() || !validLearner(learnerId) || !validRequestId(requestId)) return
        // Keep a native confirmation boundary as defence in depth; the WebView
        // parent gate alone must not authorize a destructive Room operation.
        webView.post {
            val learnerName = if (learnerId == "ali") "Ali" else "Aboudy"
            AlertDialog.Builder(webView.context)
                .setTitle("Reset $learnerName practice progress?")
                .setMessage("Only WebView practice history will be cleared. Book-based learning attempts, adult guided-task observations and parent assessment records will be kept.")
                .setNegativeButton(android.R.string.cancel) { _, _ ->
                    dispatch(
                        "window.__aas2ResetResult",
                        requestId,
                        Result.failure(IllegalStateException("Reset cancelled by parent"))
                    )
                }
                .setPositiveButton("Reset practice") { _, _ ->
                    bridgeScope.launch {
                        val result = runCatching { progressService.reset(learnerId) }
                        dispatch("window.__aas2ResetResult", requestId, result)
                    }
                }
                .setOnCancelListener {
                    dispatch(
                        "window.__aas2ResetResult",
                        requestId,
                        Result.failure(IllegalStateException("Reset cancelled by parent"))
                    )
                }
                .show()
        }
    }

    private fun dispatch(callback: String, requestId: String, result: Result<String>) {
        val payload = JSONObject.quote(result.getOrDefault("{}"))
        val error = JSONObject.quote(result.exceptionOrNull()?.message.orEmpty())
        val script = "if(typeof $callback==='function'){$callback(" +
            "${JSONObject.quote(requestId)},$payload,$error);}"
        webView.post { runCatching { webView.evaluateJavascript(script, null) } }
    }

    private fun trustedOrigin(): Boolean = trustedOrigin.get()

    private fun validLearner(learnerId: String) = learnerId == "ali" || learnerId == "aboudy"
    private fun validRequestId(requestId: String) =
        requestId.matches(Regex("[A-Za-z0-9._-]{8,120}"))
}
@Composable
fun Aas2WebExperience(
    modifier: Modifier = Modifier,
    progressService: WebPracticeProgressService
) {
    val context = LocalContext.current
    val assetLoader = remember(context) {
        WebViewAssetLoader.Builder().addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context)).build()
    }
    val bridgeScope = remember(context) { CoroutineScope(SupervisorJob() + Dispatchers.IO) }
    val trustedOrigin = remember(context) { AtomicBoolean(true) }
    val webView = remember(context, assetLoader, bridgeScope, trustedOrigin) {
        WebView(context).apply {
            addJavascriptInterface(Aas2NativeBridge(this, bridgeScope, progressService, trustedOrigin), "AAS2Native")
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
                override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                    trustedOrigin.set(isTrustedLearnerAssetUrl(url))
                }

                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val trusted = isTrustedLearnerAssetUrl(request.url.toString())
                    if (trusted) trustedOrigin.set(true)
                    return !trusted
                }

                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                    if (request.isForMainFrame && !isTrustedLearnerAssetUrl(request.url.toString())) {
                        trustedOrigin.set(false)
                        return WebResourceResponse(
                            "text/plain",
                            "UTF-8",
                            403,
                            "Blocked",
                            mapOf("Cache-Control" to "no-store"),
                            ByteArrayInputStream(ByteArray(0))
                        )
                    }
                    return assetLoader.shouldInterceptRequest(request.url) ?: super.shouldInterceptRequest(view, request)
                }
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
