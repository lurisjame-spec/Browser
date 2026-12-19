package com.example.ui

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.BrowserBottomBar
import com.example.ui.components.BrowserTopBar
import com.example.ui.components.BrowserWebView
import com.example.ui.components.StartPageView
import com.example.ui.screens.AdBlockScreen
import com.example.ui.screens.BookmarksHistoryScreen
import com.example.ui.screens.BrowserMenuSheet
import com.example.ui.screens.ExtensionsScreen
import com.example.ui.screens.SecurityVpnScreen
import com.example.ui.screens.TabsSwitcherSheet
import com.example.ui.screens.TranslateDictSheet
import com.example.ui.theme.VelaBrowserTheme
import com.example.viewmodel.BrowserViewModel
import com.example.viewmodel.MainRoute

@Composable
fun VelaApp(viewModel: BrowserViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeTab = state.activeTab
    val snackbarHostState = remember { SnackbarHostState() }

    val darkTheme = when (state.settings.themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    // Apply FLAG_SECURE dynamically when viewing an Incognito tab with screen-lock enabled
    val view = LocalView.current
    val shouldLockScreen = activeTab.isIncognito && state.settings.incognitoFlagSecure && state.currentRoute == MainRoute.BROWSER
    DisposableEffect(shouldLockScreen, view) {
        val window = (view.context as? Activity)?.window
        if (shouldLockScreen) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar()
    }

    // Hardware back navigation inside active WebView
    BackHandler(enabled = state.currentRoute == MainRoute.BROWSER && activeTab.canGoBack) {
        viewModel.goBack()
    }

    VelaBrowserTheme(
        darkTheme = darkTheme,
        incognitoMode = activeTab.isIncognito && state.currentRoute == MainRoute.BROWSER
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (state.currentRoute) {
                    MainRoute.BROWSER -> {
                        val activeProxyLabel = state.activeProxy?.let { "${it.protocol} ${it.host}:${it.port}" }
                        Column(modifier = Modifier.fillMaxSize()) {
                            BrowserTopBar(
                                tab = activeTab,
                                adBlockEnabled = state.settings.adBlockEnabled,
                                isBookmarked = state.isCurrentUrlBookmarked,
                                onSubmitUrl = { viewModel.loadInActiveTab(it) },
                                onReloadOrStop = {
                                    if (activeTab.isLoading) viewModel.stopLoading()
                                    else viewModel.reloadPage()
                                },
                                onOpenTranslate = { viewModel.openTranslateSheet(tabIndex = 0) },
                                onOpenAdBlock = { viewModel.navigateTo(MainRoute.AD_BLOCK) },
                                onToggleBookmark = { viewModel.toggleBookmarkForActiveTab() }
                            )

                            Box(modifier = Modifier.weight(1f)) {
                                if (activeTab.url.isBlank()) {
                                    StartPageView(
                                        isIncognito = activeTab.isIncognito,
                                        pinnedBookmarks = state.bookmarks.filter { it.isPinnedOnStart }.take(6),
                                        totalAdsBlocked = state.settings.totalAdsBlocked,
                                        compiledRuleCount = state.compiledRuleCount,
                                        enabledExtensionsCount = state.enabledExtensionCount,
                                        activeProxyLabel = activeProxyLabel,
                                        onOpenUrl = { viewModel.loadInActiveTab(it) },
                                        onOpenTranslate = { viewModel.openTranslateSheet(tabIndex = 0) },
                                        onOpenDictionary = { viewModel.openTranslateSheet(tabIndex = 1) },
                                        onOpenExtensions = { viewModel.navigateTo(MainRoute.EXTENSIONS) },
                                        onOpenAdBlock = { viewModel.navigateTo(MainRoute.AD_BLOCK) },
                                        onOpenSecurity = { viewModel.navigateTo(MainRoute.SECURITY_VPN) },
                                        onOpenBookmarks = { viewModel.navigateTo(MainRoute.BOOKMARKS_HISTORY) },
                                        onNewIncognitoTab = { viewModel.createTab(incognito = true) }
                                    )
                                } else {
                                    BrowserWebView(
                                        tab = activeTab,
                                        settings = state.settings,
                                        extensions = state.extensions,
                                        adBlockEngine = viewModel.adBlockEngine,
                                        commands = viewModel.commands,
                                        onPageStarted = { url -> viewModel.onTabPageStarted(activeTab.id, url) },
                                        onProgressChanged = { p -> viewModel.onTabProgressChanged(activeTab.id, p) },
                                        onNavigationUpdate = { url, title, back, fwd ->
                                            viewModel.onTabNavigationState(activeTab.id, url, title, back, fwd)
                                        },
                                        onPageFinished = { url, title, back, fwd ->
                                            viewModel.onTabPageFinished(activeTab.id, url, title, back, fwd)
                                        },
                                        onRequestBlocked = { reqUrl, res ->
                                            viewModel.onRequestBlocked(activeTab.id, reqUrl, res)
                                        },
                                        onLookupBurmeseWord = { word ->
                                            viewModel.openTranslateSheet(tabIndex = 1, prefillWord = word)
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            BrowserBottomBar(
                                canGoBack = activeTab.canGoBack,
                                canGoForward = activeTab.canGoForward,
                                tabCount = state.tabs.size,
                                incognitoCount = state.tabs.count { it.isIncognito },
                                enabledExtensionsCount = state.enabledExtensionCount,
                                onBack = { viewModel.goBack() },
                                onForward = { viewModel.goForward() },
                                onHome = { viewModel.goHome() },
                                onOpenTabs = { viewModel.setTabsSheetVisible(true) },
                                onOpenExtensions = { viewModel.navigateTo(MainRoute.EXTENSIONS) },
                                onOpenMenu = { viewModel.setMenuSheetVisible(true) }
                            )
                        }
                    }

                    MainRoute.EXTENSIONS -> ExtensionsScreen(
                        extensions = state.extensions,
                        onBack = { viewModel.navigateTo(MainRoute.BROWSER) },
                        onToggleExtension = { id, enabled -> viewModel.setExtensionEnabled(id, enabled) },
                        onSaveExtension = { viewModel.saveExtension(it) },
                        onDuplicateExtension = { viewModel.duplicateExtension(it) },
                        onImportFile = { name, content -> viewModel.importExtensionFile(name, content) },
                        onDeleteExtension = { viewModel.deleteExtension(it) },
                        onShowMessage = { viewModel.showMessage(it) }
                    )

                    MainRoute.AD_BLOCK -> AdBlockScreen(
                        adBlockEnabled = state.settings.adBlockEnabled,
                        totalBlocked = state.settings.totalAdsBlocked,
                        compiledRuleCount = state.compiledRuleCount,
                        currentSiteUrl = activeTab.url,
                        adRules = state.adRules,
                        recentBlocked = state.recentBlocked,
                        adBlockEngine = viewModel.adBlockEngine,
                        onBack = { viewModel.navigateTo(MainRoute.BROWSER) },
                        onToggleMaster = { viewModel.setBoolPref("ad_block", it) },
                        onToggleSiteAllowlist = { viewModel.toggleSiteAllowlist(it) },
                        onToggleRuleList = { id, enabled -> viewModel.setAdRuleEnabled(id, enabled) },
                        onSaveRuleList = { viewModel.saveAdRule(it) },
                        onImportRuleFile = { name, content -> viewModel.importAdRuleFile(name, content) },
                        onDeleteRuleList = { viewModel.deleteAdRule(it) },
                        onClearBlockedLog = { viewModel.clearRecentBlockedLog() },
                        onShowMessage = { viewModel.showMessage(it) }
                    )

                    MainRoute.SECURITY_VPN -> SecurityVpnScreen(
                        settings = state.settings,
                        proxyProfiles = state.proxyProfiles,
                        dnsDiagnostic = state.dnsDiagnostic,
                        proxyDiagnostic = state.proxyDiagnostic,
                        isTestingNetwork = state.isTestingNetwork,
                        onBack = { viewModel.navigateTo(MainRoute.BROWSER) },
                        onSetBool = { k, v -> viewModel.setBoolPref(k, v) },
                        onSetString = { k, v -> viewModel.setStringPref(k, v) },
                        onSaveProxy = { viewModel.saveProxyProfile(it) },
                        onToggleProxyActive = { viewModel.toggleProxyProfileActive(it) },
                        onDeleteProxy = { viewModel.deleteProxyProfile(it) },
                        onTestProxy = { h, p, proto -> viewModel.testActiveOrCustomProxy(h, p, proto) },
                        onTestDoh = { viewModel.testDohProvider(it) },
                        onClearAllData = { viewModel.clearAllBrowsingData() }
                    )

                    MainRoute.BOOKMARKS_HISTORY -> BookmarksHistoryScreen(
                        bookmarks = state.bookmarks,
                        history = state.history,
                        onBack = { viewModel.navigateTo(MainRoute.BROWSER) },
                        onOpenUrl = { url -> viewModel.loadInActiveTab(url) },
                        onAddBookmark = { t, u, f, p -> viewModel.addBookmark(t, u, f, p) },
                        onTogglePin = { viewModel.toggleBookmarkPinned(it) },
                        onDeleteBookmark = { viewModel.deleteBookmark(it) },
                        onDeleteHistory = { viewModel.deleteHistoryItem(it) },
                        onClearHistory = { viewModel.clearAllHistory() },
                        onExportBookmarksJson = { viewModel.exportBookmarksJson() },
                        onImportBookmarksJson = { viewModel.importBookmarksJson(it) },
                        onShowMessage = { viewModel.showMessage(it) }
                    )
                }
            }
        }

        if (state.showTabsSheet) {
            TabsSwitcherSheet(
                tabs = state.tabs,
                activeTabId = activeTab.id,
                onSelectTab = { viewModel.selectTab(it) },
                onCloseTab = { viewModel.closeTab(it) },
                onNewTab = { viewModel.createTab(incognito = false) },
                onNewIncognitoTab = { viewModel.createTab(incognito = true) },
                onCloseAllIncognito = { viewModel.closeAllIncognitoTabs() },
                onDismiss = { viewModel.setTabsSheetVisible(false) }
            )
        }

        if (state.showMenuSheet) {
            BrowserMenuSheet(
                desktopMode = state.settings.desktopMode,
                adBlockEnabled = state.settings.adBlockEnabled,
                enabledExtensionsCount = state.enabledExtensionCount,
                activeProxyLabel = state.activeProxy?.let { "${it.protocol} ${it.host}:${it.port}" },
                onToggleDesktopMode = { viewModel.setBoolPref("desktop_mode", it) },
                onToggleAdBlock = { viewModel.setBoolPref("ad_block", it) },
                onNavigate = { viewModel.navigateTo(it) },
                onOpenTranslate = { viewModel.openTranslateSheet(tabIndex = 0) },
                onOpenDictionary = { viewModel.openTranslateSheet(tabIndex = 1) },
                onNewIncognitoTab = { viewModel.createTab(incognito = true) },
                onClearAllData = { viewModel.clearAllBrowsingData() },
                onDismiss = { viewModel.setMenuSheetVisible(false) }
            )
        }

        if (state.showTranslateSheet) {
            TranslateDictSheet(
                selectedTab = state.translateSheetTab,
                currentPageUrl = activeTab.url,
                targetLanguageCode = state.settings.targetLanguageCode,
                translateInput = state.translateInput,
                translationResult = state.translationResult,
                dictQuery = state.dictQuery,
                dictEntries = state.dictEntries,
                onTabSelected = { viewModel.setTranslateSheetTab(it) },
                onLanguageSelected = { viewModel.setStringPref("target_lang", it) },
                onTranslateInputChanged = { viewModel.updateTranslateInput(it) },
                onTranslateClick = { viewModel.runTranslation() },
                onOpenGoogleTranslateWeb = { viewModel.openCurrentPageInGoogleTranslate() },
                onDictQueryChanged = { viewModel.updateDictQuery(it) },
                onCopyToast = { viewModel.showMessage(it) },
                onDismiss = { viewModel.setTranslateSheetVisible(false) }
            )
        }
    }
}
