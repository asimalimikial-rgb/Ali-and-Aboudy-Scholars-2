package com.asimalimikial.aas2.ui

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.webkit.WebViewAssetLoader
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class Aas2WebExperienceSmokeTest {
    @Test
    fun bundledVercelLearnerHomeLoadsFromLocalAssets() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
            .build()
        val loaded = CountDownLatch(1)
        val pageText = AtomicReference("")
        val webViewRef = AtomicReference<WebView>()

        instrumentation.runOnMainSync {
            val webView = WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                        assetLoader.shouldInterceptRequest(request.url) ?: super.shouldInterceptRequest(view, request)

                    override fun onPageFinished(view: WebView, url: String) {
                        val handler = Handler(Looper.getMainLooper())
                        val deadline = SystemClock.uptimeMillis() + 12_000L
                        val poll = object : Runnable {
                            override fun run() {
                                view.evaluateJavascript(
                                    "(function(){const root=document.getElementById('app');return document.title+'|'+(root?.innerText||'')})()"
                                ) { value ->
                                    pageText.set(value.orEmpty())
                                    if (value?.contains("Ali") == true && value.contains("Aboudy")) {
                                        loaded.countDown()
                                    } else if (SystemClock.uptimeMillis() < deadline) {
                                        handler.postDelayed(this, 250L)
                                    }
                                }
                            }
                        }
                        handler.postDelayed(poll, 250L)
                    }
                }
            }
            webViewRef.set(webView)
            webView.loadUrl("https://appassets.androidplatform.net/assets/learner/index.html")
        }

        assertTrue(
            "The bundled Vercel learner home did not render both learner profiles: ${pageText.get()}",
            loaded.await(20, TimeUnit.SECONDS)
        )
        assertTrue(pageText.get().contains("Ali"))
        assertTrue(pageText.get().contains("Aboudy"))
        instrumentation.runOnMainSync { webViewRef.get()?.destroy() }
    }
}
