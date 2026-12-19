package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.db.ExtensionEntity
import com.example.data.prefs.SecuritySettings
import com.example.engine.AdBlockEngine
import com.example.engine.AdCheckResult
import com.example.engine.ExtensionEngine
import com.example.viewmodel.BrowserTab
import com.example.viewmodel.UserAgentPreset
import com.example.viewmodel.WebViewCommand
import kotlinx.coroutines.flow.SharedFlow
import java.io.ByteArrayInputStream

private class VelaJsBridge(
    private val onLookupWord: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun lookupWord(word: String?) {
        val clean = word?.trim().orEmpty()
        if (clean.isNotEmpty() && clean.length <= 48) {
            mainHandler.post { onLookupWord(clean) }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserWebView(
    tab: BrowserTab,
    settings: SecuritySettings,
    extensions: List<ExtensionEntity>,
    adBlockEngine: AdBlockEngine,
    commands: SharedFlow<WebViewCommand>,
    onPageStarted: (String) -> Unit,
    onProgressChanged: (Int) -> Unit,
    onNavigationUpdate: (String, String?, Boolean, Boolean) -> Unit,
    onPageFinished: (String, String?, Boolean, Boolean) -> Unit,
    onRequestBlocked: (String, AdCheckResult) -> Unit,
    onLookupBurmeseWord: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestSettings by rememberUpdatedState(settings)
    val latestExtensions by rememberUpdatedState(extensions)
    val latestPageUrl by rememberUpdatedState(tab.url)
    val latestOnBlocked by rememberUpdatedState(onRequestBlocked)
    val latestOnLookup by rememberUpdatedState(onLookupBurmeseWord)

    val webViewHolder = remember(tab.id) { arrayOfNulls<WebView>(1) }

    LaunchedEffect(tab.id, commands) {
        commands.collect { cmd ->
            val wv = webViewHolder[0] ?: return@collect
            when (cmd) {
                is WebViewCommand.LoadUrl -> if (cmd.tabId == tab.id) {
                    val headers = if (latestSettings.doNotTrack) {
                        mapOf("DNT" to "1", "Sec-GPC" to "1")
                    } else emptyMap()
                    wv.loadUrl(cmd.url, headers)
                }
                is WebViewCommand.GoBack -> if (cmd.tabId == tab.id && wv.canGoBack()) wv.goBack()
                is WebViewCommand.GoForward -> if (cmd.tabId == tab.id && wv.canGoForward()) wv.goForward()
                is WebViewCommand.Reload -> if (cmd.tabId == tab.id) wv.reload()
                is WebViewCommand.Stop -> if (cmd.tabId == tab.id) wv.stopLoading()
                is WebViewCommand.ReapplyExtensions -> if (cmd.tabId == tab.id) {
                    val currentUrl = wv.url.orEmpty()
                    if (currentUrl.startsWith("http")) {
                        val cosmetic = if (latestSettings.adBlockEnabled) {
                            adBlockEngine.buildCosmeticCssForPage(currentUrl)
                        } else ""
                        val script = ExtensionEngine.buildInjectionScript(
                            url = currentUrl,
                            extensions = latestExtensions,
                            extraCosmeticCss = cosmetic
                        )
                        wv.evaluateJavascript(script, null)
                    }
                }
                WebViewCommand.ClearAllCaches -> {
                    wv.clearCache(true)
                    wv.clearFormData()
                    wv.clearHistory()
                }
            }
        }
    }

    DisposableEffect(tab.id) {
        onDispose {
            webViewHolder[0]?.let { wv ->
                wv.stopLoading()
                wv.removeJavascriptInterface("VelaBridge")
                wv.destroy()
            }
            webViewHolder[0] = null
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                isFocusable = true
                isFocusableInTouchMode = true

                addJavascriptInterface(VelaJsBridge { word -> latestOnLookup(word) }, "VelaBridge")

                applySecuritySettings(this, latestSettings, tab.isIncognito)

                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        onProgressChanged(newProgress)
                    }

                    override fun onReceivedTitle(view: WebView?, title: String?) {
                        view?.let {
                            onNavigationUpdate(
                                it.url.orEmpty(),
                                title,
                                it.canGoBack(),
                                it.canGoForward()
                            )
                        }
                    }
                }

                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): WebResourceResponse? {
                        val reqUrl = request?.url?.toString() ?: return null
                        if (!latestSettings.adBlockEnabled) return null
                        if (!reqUrl.startsWith("http://") && !reqUrl.startsWith("https://")) return null
                        val check = adBlockEngine.checkUrl(reqUrl, latestPageUrl)
                        if (check.blocked) {
                            view?.post { latestOnBlocked(reqUrl, check) }
                            return WebResourceResponse(
                                "text/plain",
                                "utf-8",
                                ByteArrayInputStream(ByteArray(0))
                            )
                        }
                        return null
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val url = request?.url?.toString() ?: return false
                        if (url.startsWith("http://") && latestSettings.forceHttps &&
                            !url.contains("localhost") && !url.contains("127.0.0.1")
                        ) {
                            val upgraded = "https://" + url.removePrefix("http://")
                            val headers = if (latestSettings.doNotTrack) {
                                mapOf("DNT" to "1", "Sec-GPC" to "1")
                            } else emptyMap()
                            view?.loadUrl(upgraded, headers)
                            return true
                        }
                        return false
                    }

                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        val safeUrl = url.orEmpty()
                        onPageStarted(safeUrl)
                        if (safeUrl.startsWith("http") && latestSettings.javascriptEnabled) {
                            val startScript = ExtensionEngine.buildInjectionScript(
                                url = safeUrl,
                                extensions = latestExtensions,
                                runAtFilter = "document_start"
                            )
                            view?.evaluateJavascript(startScript, null)
                        }
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        val safeUrl = url.orEmpty()
                        val cosmetic = if (latestSettings.adBlockEnabled) {
                            adBlockEngine.buildCosmeticCssForPage(safeUrl)
                        } else ""
                        if (safeUrl.startsWith("http") && latestSettings.javascriptEnabled) {
                            val endScript = ExtensionEngine.buildInjectionScript(
                                url = safeUrl,
                                extensions = latestExtensions,
                                extraCosmeticCss = cosmetic,
                                runAtFilter = "document_end"
                            )
                            view?.evaluateJavascript(endScript, null)
                        }
                        view?.let {
                            onPageFinished(safeUrl, it.title, it.canGoBack(), it.canGoForward())
                        }
                    }
                }

                webViewHolder[0] = this
                if (tab.url.startsWith("http")) {
                    val headers = if (latestSettings.doNotTrack) {
                        mapOf("DNT" to "1", "Sec-GPC" to "1")
                    } else emptyMap()
                    loadUrl(tab.url, headers)
                }
            }
        },
        update = { wv ->
            applySecuritySettings(wv, settings, tab.isIncognito)
            val currentLoaded = wv.url.orEmpty()
            if (tab.url.startsWith("http") && currentLoaded.isEmpty()) {
                val headers = if (settings.doNotTrack) {
                    mapOf("DNT" to "1", "Sec-GPC" to "1")
                } else emptyMap()
                wv.loadUrl(tab.url, headers)
            }
        }
    )
}

@SuppressLint("SetJavaScriptEnabled")
private fun applySecuritySettings(wv: WebView, s: SecuritySettings, incognito: Boolean) {
    val ws = wv.settings
    ws.javaScriptEnabled = s.javascriptEnabled
    ws.domStorageEnabled = !incognito
    ws.loadsImagesAutomatically = !s.blockImagesDataSaver
    ws.blockNetworkImage = s.blockImagesDataSaver
    ws.setSupportZoom(true)
    ws.builtInZoomControls = true
    ws.displayZoomControls = false
    ws.loadWithOverviewMode = s.desktopMode
    ws.useWideViewPort = true
    ws.javaScriptCanOpenWindowsAutomatically = !s.blockPopups
    ws.setSupportMultipleWindows(!s.blockPopups)
    ws.mixedContentMode = if (s.blockMixedContent) {
        WebSettings.MIXED_CONTENT_NEVER_ALLOW
    } else {
        WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        ws.safeBrowsingEnabled = s.safeBrowsing
    }
    ws.cacheMode = if (incognito) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
    @Suppress("DEPRECATION")
    ws.saveFormData = !incognito
    ws.allowFileAccess = false
    ws.allowContentAccess = false

    val uaPreset = UserAgentPreset.fromId(s.userAgentId)
    ws.userAgentString = if (s.desktopMode) {
        UserAgentPreset.DESKTOP_CHROME.userAgent
    } else {
        uaPreset.userAgent
    }

    val cm = CookieManager.getInstance()
    cm.setAcceptCookie(!incognito || true)
    cm.setAcceptThirdPartyCookies(wv, !s.blockThirdPartyCookies && !incognito)
}
