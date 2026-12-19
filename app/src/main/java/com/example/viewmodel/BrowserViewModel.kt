package com.example.viewmodel

import android.app.Application
import android.webkit.CookieManager
import android.webkit.WebStorage
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AdRuleEntity
import com.example.data.db.BookmarkEntity
import com.example.data.db.ExtensionEntity
import com.example.data.db.HistoryEntity
import com.example.data.db.ProxyProfileEntity
import com.example.data.db.SeedData
import com.example.data.db.VelaDatabase
import com.example.data.prefs.BrowserPreferences
import com.example.data.repository.PlaceholderTranslationAiRepository
import com.example.data.repository.TranslationAiRepository
import com.example.engine.AdBlockEngine
import com.example.engine.AdCheckResult
import com.example.engine.ExtensionEngine
import com.example.engine.NetworkDiagnostics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.atomic.AtomicInteger

sealed interface WebViewCommand {
    data class LoadUrl(val tabId: String, val url: String) : WebViewCommand
    data class GoBack(val tabId: String) : WebViewCommand
    data class GoForward(val tabId: String) : WebViewCommand
    data class Reload(val tabId: String) : WebViewCommand
    data class Stop(val tabId: String) : WebViewCommand
    data class ReapplyExtensions(val tabId: String) : WebViewCommand
    data object ClearAllCaches : WebViewCommand
}

@OptIn(ExperimentalCoroutinesApi::class)
class BrowserViewModel(application: Application) : AndroidViewModel(application) {
    private val db = VelaDatabase.getInstance(application)
    private val dao = db.velaDao()
    private val prefs = BrowserPreferences(application)
    private val translationRepo: TranslationAiRepository = PlaceholderTranslationAiRepository(dao)

    val adBlockEngine = AdBlockEngine()

    private val initialTab = BrowserTab()
    private val _uiState = MutableStateFlow(
        BrowserUiState(
            tabs = listOf(initialTab),
            activeTabId = initialTab.id
        )
    )
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    private val _commands = MutableSharedFlow<WebViewCommand>(extraBufferCapacity = 32)
    val commands: SharedFlow<WebViewCommand> = _commands.asSharedFlow()

    private val dictQueryFlow = MutableStateFlow("")
    private val pendingBlockPersist = AtomicInteger(0)

    init {
        viewModelScope.launch {
            VelaDatabase.ensureSeeded(db)
        }
        viewModelScope.launch {
            prefs.settings.collect { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
        }
        viewModelScope.launch {
            dao.observeBookmarks().collect { list ->
                _uiState.update { it.copy(bookmarks = list) }
            }
        }
        viewModelScope.launch {
            dao.observeHistory().collect { list ->
                _uiState.update { it.copy(history = list) }
            }
        }
        viewModelScope.launch {
            dao.observeExtensions().collect { list ->
                _uiState.update { it.copy(extensions = list) }
            }
        }
        viewModelScope.launch {
            dao.observeAdRules().collect { list ->
                withContext(Dispatchers.Default) {
                    adBlockEngine.compileRules(list)
                }
                _uiState.update {
                    it.copy(
                        adRules = list,
                        compiledRuleCount = adBlockEngine.totalCompiledCount()
                    )
                }
            }
        }
        viewModelScope.launch {
            dao.observeProxyProfiles().collect { list ->
                _uiState.update { it.copy(proxyProfiles = list) }
            }
        }
        viewModelScope.launch {
            dictQueryFlow
                .flatMapLatest { q ->
                    val cleaned = q.trim()
                    if (cleaned.isEmpty()) dao.observeAllDictEntries()
                    else dao.searchDictEntries(cleaned)
                }
                .collect { entries ->
                    _uiState.update { it.copy(dictEntries = entries) }
                }
        }
    }

    // Navigation & Screens
    fun navigateTo(route: MainRoute) {
        _uiState.update { it.copy(currentRoute = route, showMenuSheet = false) }
    }

    fun setTabsSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showTabsSheet = visible, showMenuSheet = false) }
    }

    fun setMenuSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showMenuSheet = visible) }
    }

    fun openTranslateSheet(tabIndex: Int = 0, prefillWord: String? = null) {
        _uiState.update { state ->
            val updatedDictQuery = if (prefillWord != null) prefillWord else state.dictQuery
            val updatedTranslateInput = if (prefillWord != null) prefillWord else state.translateInput
            state.copy(
                showTranslateSheet = true,
                showMenuSheet = false,
                translateSheetTab = tabIndex,
                dictQuery = updatedDictQuery,
                translateInput = updatedTranslateInput
            )
        }
        if (prefillWord != null) {
            dictQueryFlow.value = prefillWord
            if (tabIndex == 0) {
                runTranslation(prefillWord)
            }
        }
    }

    fun setTranslateSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showTranslateSheet = visible) }
    }

    fun setTranslateSheetTab(index: Int) {
        _uiState.update { it.copy(translateSheetTab = index) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    // Tab Management
    fun createTab(url: String = "", incognito: Boolean = false) {
        val tab = BrowserTab(
            url = normalizeInputToUrl(url),
            isIncognito = incognito,
            title = if (incognito) "Incognito Tab" else "Start Page"
        )
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs + tab,
                activeTabId = tab.id,
                currentRoute = MainRoute.BROWSER,
                showTabsSheet = false,
                showMenuSheet = false
            )
        }
        if (tab.url.isNotEmpty()) {
            _commands.tryEmit(WebViewCommand.LoadUrl(tab.id, tab.url))
        }
    }

    fun selectTab(tabId: String) {
        _uiState.update { state ->
            if (state.tabs.any { it.id == tabId }) {
                state.copy(activeTabId = tabId, currentRoute = MainRoute.BROWSER, showTabsSheet = false)
            } else state
        }
    }

    fun closeTab(tabId: String) {
        var closedIncognito = false
        _uiState.update { state ->
            val target = state.tabs.firstOrNull { it.id == tabId }
            closedIncognito = target?.isIncognito == true
            val remaining = state.tabs.filterNot { it.id == tabId }
            if (remaining.isEmpty()) {
                val fresh = BrowserTab()
                state.copy(tabs = listOf(fresh), activeTabId = fresh.id)
            } else {
                val nextActive = if (state.activeTabId == tabId) remaining.last().id else state.activeTabId
                state.copy(tabs = remaining, activeTabId = nextActive)
            }
        }
        if (closedIncognito && _uiState.value.tabs.none { it.isIncognito }) {
            clearCookiesOnly()
            showMessage("Incognito session closed & cookies wiped.")
        }
    }

    fun closeAllIncognitoTabs() {
        _uiState.update { state ->
            val remaining = state.tabs.filterNot { it.isIncognito }
            if (remaining.isEmpty()) {
                val fresh = BrowserTab()
                state.copy(tabs = listOf(fresh), activeTabId = fresh.id, showTabsSheet = false)
            } else {
                val nextActive = if (remaining.any { it.id == state.activeTabId }) state.activeTabId else remaining.last().id
                state.copy(tabs = remaining, activeTabId = nextActive, showTabsSheet = false)
            }
        }
        clearCookiesOnly()
        showMessage("All incognito tabs closed & session data cleared.")
    }

    // URL & Page Loading
    fun normalizeInputToUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        val forceHttps = _uiState.value.settings.forceHttps
        return when {
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("http://", ignoreCase = true) ->
                if (forceHttps && !trimmed.contains("localhost") && !trimmed.contains("127.0.0.1")) {
                    "https://" + trimmed.removePrefix("http://").removePrefix("HTTP://")
                } else trimmed
            !trimmed.contains(" ") && trimmed.contains(".") ->
                if (forceHttps) "https://$trimmed" else "http://$trimmed"
            else -> {
                val engine = SearchEngine.fromId(_uiState.value.settings.searchEngineId)
                engine.searchUrlPrefix + URLEncoder.encode(trimmed, "UTF-8")
            }
        }
    }

    fun loadInActiveTab(input: String) {
        val url = normalizeInputToUrl(input)
        val tabId = _uiState.value.activeTab.id
        _uiState.update { state ->
            state.copy(
                currentRoute = MainRoute.BROWSER,
                showMenuSheet = false,
                showTabsSheet = false,
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) {
                        tab.copy(
                            url = url,
                            isLoading = url.isNotEmpty(),
                            progress = if (url.isNotEmpty()) 10 else 0,
                            blockedCount = 0,
                            isSecureHttps = url.startsWith("https://", ignoreCase = true)
                        )
                    } else tab
                }
            )
        }
        if (url.isNotEmpty()) {
            _commands.tryEmit(WebViewCommand.LoadUrl(tabId, url))
        }
    }

    fun goHome() {
        val tabId = _uiState.value.activeTab.id
        _uiState.update { state ->
            state.copy(
                currentRoute = MainRoute.BROWSER,
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) {
                        tab.copy(
                            url = "",
                            title = if (tab.isIncognito) "Incognito Tab" else "Start Page",
                            isLoading = false,
                            progress = 0,
                            blockedCount = 0,
                            isSecureHttps = false
                        )
                    } else tab
                }
            )
        }
    }

    fun goBack() = _commands.tryEmit(WebViewCommand.GoBack(_uiState.value.activeTab.id))
    fun goForward() = _commands.tryEmit(WebViewCommand.GoForward(_uiState.value.activeTab.id))
    fun reloadPage() = _commands.tryEmit(WebViewCommand.Reload(_uiState.value.activeTab.id))
    fun stopLoading() = _commands.tryEmit(WebViewCommand.Stop(_uiState.value.activeTab.id))

    fun onTabPageStarted(tabId: String, url: String) {
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) {
                        tab.copy(
                            url = url,
                            isLoading = true,
                            progress = 15,
                            blockedCount = 0,
                            isSecureHttps = url.startsWith("https://", ignoreCase = true)
                        )
                    } else tab
                }
            )
        }
    }

    fun onTabProgressChanged(tabId: String, progress: Int) {
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) tab.copy(progress = progress, isLoading = progress < 100) else tab
                }
            )
        }
    }

    fun onTabNavigationState(tabId: String, url: String, title: String?, canGoBack: Boolean, canGoForward: Boolean) {
        var recordHistory: HistoryEntity? = null
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) {
                        val safeTitle = title?.takeIf { it.isNotBlank() } ?: tab.title.ifBlank { url }
                        if (!tab.isIncognito && url.startsWith("http") && url != tab.url) {
                            recordHistory = HistoryEntity(title = safeTitle, url = url)
                        }
                        tab.copy(
                            url = url,
                            title = safeTitle,
                            canGoBack = canGoBack,
                            canGoForward = canGoForward,
                            isSecureHttps = url.startsWith("https://", ignoreCase = true)
                        )
                    } else tab
                }
            )
        }
        recordHistory?.let { entry ->
            viewModelScope.launch { dao.insertHistory(entry) }
        }
    }

    fun onTabPageFinished(tabId: String, url: String, title: String?, canGoBack: Boolean, canGoForward: Boolean) {
        var recordHistory: HistoryEntity? = null
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) {
                        val safeTitle = title?.takeIf { it.isNotBlank() } ?: adBlockEngine.parseHost(url).ifBlank { "Webpage" }
                        if (!tab.isIncognito && url.startsWith("http")) {
                            recordHistory = HistoryEntity(title = safeTitle, url = url)
                        }
                        tab.copy(
                            url = url,
                            title = safeTitle,
                            isLoading = false,
                            progress = 100,
                            canGoBack = canGoBack,
                            canGoForward = canGoForward,
                            isSecureHttps = url.startsWith("https://", ignoreCase = true)
                        )
                    } else tab
                }
            )
        }
        recordHistory?.let { entry ->
            viewModelScope.launch { dao.insertHistory(entry) }
        }
    }

    fun onRequestBlocked(tabId: String, url: String, result: AdCheckResult) {
        val entry = BlockedRequestEntry(
            host = result.host,
            url = url,
            matchedRule = result.matchedRule ?: "filter",
            listName = result.listName ?: "Vela Shield"
        )
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) tab.copy(blockedCount = tab.blockedCount + 1) else tab
                },
                recentBlocked = (listOf(entry) + state.recentBlocked).take(60)
            )
        }
        if (pendingBlockPersist.incrementAndGet() >= 1) {
            val delta = pendingBlockPersist.getAndSet(0)
            viewModelScope.launch { prefs.incrementAdsBlocked(delta) }
        }
    }

    fun toggleSiteAllowlist(urlOrHost: String) {
        val host = adBlockEngine.parseHost(urlOrHost)
        if (host.isBlank()) return
        val currentlyAllowlisted = adBlockEngine.isSiteAllowlisted(host)
        adBlockEngine.setSiteAllowlisted(host, !currentlyAllowlisted)
        reloadPage()
        showMessage(if (!currentlyAllowlisted) "Ad Shield paused for $host" else "Ad Shield resumed for $host")
    }

    fun clearRecentBlockedLog() {
        _uiState.update { it.copy(recentBlocked = emptyList()) }
    }

    // Bookmarks & History
    fun toggleBookmarkForActiveTab() {
        val tab = _uiState.value.activeTab
        if (tab.url.isBlank()) {
            showMessage("Open a webpage first to bookmark it.")
            return
        }
        viewModelScope.launch {
            val existing = dao.getBookmarkByUrl(tab.url)
            if (existing != null) {
                dao.deleteBookmark(existing)
                showMessage("Removed from local bookmarks.")
            } else {
                dao.insertBookmark(
                    BookmarkEntity(
                        title = tab.title.ifBlank { adBlockEngine.parseHost(tab.url) },
                        url = tab.url,
                        folder = "Saved"
                    )
                )
                showMessage("Saved to local bookmarks.")
            }
        }
    }

    fun addBookmark(title: String, url: String, folder: String, pinned: Boolean) {
        val cleanUrl = normalizeInputToUrl(url)
        if (cleanUrl.isBlank()) return
        viewModelScope.launch {
            dao.insertBookmark(
                BookmarkEntity(
                    title = title.trim().ifBlank { adBlockEngine.parseHost(cleanUrl) },
                    url = cleanUrl,
                    folder = folder.trim().ifBlank { "General" },
                    isPinnedOnStart = pinned
                )
            )
            showMessage("Bookmark saved locally.")
        }
    }

    fun toggleBookmarkPinned(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            dao.updateBookmark(bookmark.copy(isPinnedOnStart = !bookmark.isPinnedOnStart))
        }
    }

    fun deleteBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch { dao.deleteBookmark(bookmark) }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { dao.deleteHistoryById(id) }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            dao.clearHistory()
            showMessage("Browsing history cleared.")
        }
    }

    fun exportBookmarksJson(): String {
        val arr = JSONArray()
        _uiState.value.bookmarks.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("title", b.title)
                    put("url", b.url)
                    put("folder", b.folder)
                    put("accentHex", b.accentHex)
                    put("pinned", b.isPinnedOnStart)
                }
            )
        }
        return JSONObject().apply {
            put("app", "Vela Browser")
            put("version", 1)
            put("bookmarks", arr)
        }.toString(2)
    }

    fun importBookmarksJson(jsonContent: String) {
        viewModelScope.launch {
            try {
                val root = JSONObject(jsonContent)
                val arr = root.getJSONArray("bookmarks")
                val imported = mutableListOf<BookmarkEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val url = o.optString("url").trim()
                    if (url.startsWith("http://") || url.startsWith("https://")) {
                        imported.add(
                            BookmarkEntity(
                                title = o.optString("title", url),
                                url = url,
                                folder = o.optString("folder", "Imported"),
                                accentHex = o.optString("accentHex", "#007A78"),
                                isPinnedOnStart = o.optBoolean("pinned", false)
                            )
                        )
                    }
                }
                if (imported.isNotEmpty()) {
                    dao.insertBookmarks(imported)
                    showMessage("Imported ${imported.size} bookmarks.")
                } else {
                    showMessage("No valid bookmarks found in file.")
                }
            } catch (e: Exception) {
                showMessage("Invalid bookmark JSON file.")
            }
        }
    }

    // Extensions
    fun setExtensionEnabled(id: Long, enabled: Boolean) {
        viewModelScope.launch {
            dao.setExtensionEnabled(id, enabled)
            _commands.tryEmit(WebViewCommand.ReapplyExtensions(_uiState.value.activeTab.id))
        }
    }

    fun saveExtension(ext: ExtensionEntity) {
        viewModelScope.launch {
            dao.insertExtension(ext.copy(modifiedAt = System.currentTimeMillis()))
            _commands.tryEmit(WebViewCommand.ReapplyExtensions(_uiState.value.activeTab.id))
            showMessage("Extension \"${ext.name}\" saved.")
        }
    }

    fun duplicateExtension(ext: ExtensionEntity) {
        viewModelScope.launch {
            dao.insertExtension(
                ext.copy(
                    id = 0,
                    name = "${ext.name} (Modified)",
                    author = "Custom",
                    builtIn = false,
                    category = "Custom",
                    modifiedAt = System.currentTimeMillis()
                )
            )
            showMessage("Created editable copy.")
        }
    }

    fun importExtensionFile(fileName: String, content: String) {
        viewModelScope.launch {
            val ext = ExtensionEngine.extractMetadataFromUserscript(fileName, content)
            dao.insertExtension(ext)
            showMessage("Imported extension \"${ext.name}\".")
        }
    }

    fun deleteExtension(ext: ExtensionEntity) {
        viewModelScope.launch {
            dao.deleteExtension(ext)
            showMessage("Deleted \"${ext.name}\".")
        }
    }

    // Ad Rules
    fun setAdRuleEnabled(id: Long, enabled: Boolean) {
        viewModelScope.launch { dao.setAdRuleEnabled(id, enabled) }
    }

    fun saveAdRule(rule: AdRuleEntity) {
        viewModelScope.launch {
            val count = SeedData.countActiveRules(rule.content)
            dao.insertAdRule(rule.copy(ruleCount = count, updatedAt = System.currentTimeMillis()))
            showMessage("Saved ${count} rules in \"${rule.name}\".")
        }
    }

    fun importAdRuleFile(fileName: String, content: String) {
        viewModelScope.launch {
            val count = SeedData.countActiveRules(content)
            val rule = AdRuleEntity(
                name = fileName.substringBeforeLast(".").take(50).ifBlank { "Custom Filter List" },
                description = "Imported custom ad-blocking rule file ($count active rules).",
                sourceLabel = fileName,
                content = content,
                ruleCount = count,
                enabled = true,
                builtIn = false
            )
            dao.insertAdRule(rule)
            showMessage("Imported \"$fileName\" ($count rules).")
        }
    }

    fun deleteAdRule(rule: AdRuleEntity) {
        viewModelScope.launch {
            dao.deleteAdRule(rule)
            showMessage("Removed rule list \"${rule.name}\".")
        }
    }

    // Proxy Profiles
    fun saveProxyProfile(profile: ProxyProfileEntity) {
        viewModelScope.launch {
            dao.insertProxyProfile(profile.copy(updatedAt = System.currentTimeMillis()))
            showMessage("Proxy \"${profile.name}\" saved.")
        }
    }

    fun toggleProxyProfileActive(profile: ProxyProfileEntity) {
        viewModelScope.launch {
            if (profile.active) {
                dao.deactivateAllProxies()
                showMessage("Proxy disconnected.")
            } else {
                dao.deactivateAllProxies()
                dao.activateProxyById(profile.id)
                showMessage("Active profile set to ${profile.protocol} ${profile.host}:${profile.port}.")
            }
        }
    }

    fun deleteProxyProfile(profile: ProxyProfileEntity) {
        viewModelScope.launch { dao.deleteProxyProfile(profile) }
    }

    fun testActiveOrCustomProxy(host: String, port: Int, protocol: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isTestingNetwork = true) }
            val result = NetworkDiagnostics.testProxyReachability(host, port, protocol)
            _uiState.update { it.copy(isTestingNetwork = false, proxyDiagnostic = result) }
        }
    }

    fun testDohProvider(provider: DnsProvider) {
        viewModelScope.launch {
            _uiState.update { it.copy(isTestingNetwork = true) }
            val result = NetworkDiagnostics.testDohEndpoint(provider.label, provider.endpoint)
            _uiState.update { it.copy(isTestingNetwork = false, dnsDiagnostic = result) }
        }
    }

    // Preferences
    fun setBoolPref(key: String, value: Boolean) {
        viewModelScope.launch {
            prefs.updateBoolean(key, value)
            if (key == "desktop_mode" || key == "js_enabled" || key == "block_images" || key == "ad_block") {
                reloadPage()
            }
        }
    }

    fun setStringPref(key: String, value: String) {
        viewModelScope.launch {
            prefs.updateString(key, value)
            if (key == "user_agent") {
                reloadPage()
            }
        }
    }

    // Translation & English -> Burmese Dictionary
    fun updateDictQuery(query: String) {
        _uiState.update { it.copy(dictQuery = query) }
        dictQueryFlow.value = query
    }

    fun updateTranslateInput(text: String) {
        _uiState.update { it.copy(translateInput = text) }
    }

    fun runTranslation(textOverride: String? = null) {
        val text = (textOverride ?: _uiState.value.translateInput).trim()
        if (text.isBlank()) return
        val lang = TranslateLanguage.fromCode(_uiState.value.settings.targetLanguageCode)
        viewModelScope.launch {
            _uiState.update { it.copy(isTranslating = true) }
            val res = translationRepo.translate(text, lang.code, lang.displayName)
            _uiState.update { it.copy(isTranslating = false, translationResult = res) }
        }
    }

    fun openCurrentPageInGoogleTranslate() {
        val currentUrl = _uiState.value.activeTab.url
        val lang = _uiState.value.settings.targetLanguageCode
        val translateUrl = if (currentUrl.startsWith("http")) {
            "https://translate.google.com/translate?sl=auto&tl=$lang&u=" + URLEncoder.encode(currentUrl, "UTF-8")
        } else {
            "https://translate.google.com/?sl=auto&tl=$lang"
        }
        _uiState.update { it.copy(showTranslateSheet = false) }
        loadInActiveTab(translateUrl)
    }

    // Data Clearing
    fun clearCookiesOnly() {
        runCatching {
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
        }
    }

    fun clearAllBrowsingData() {
        viewModelScope.launch {
            clearCookiesOnly()
            runCatching { WebStorage.getInstance().deleteAllData() }
            dao.clearHistory()
            _commands.tryEmit(WebViewCommand.ClearAllCaches)
            showMessage("History, cookies, cache & site storage wiped.")
        }
    }
}
