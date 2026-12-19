package com.example.viewmodel

import com.example.data.db.AdRuleEntity
import com.example.data.db.BookmarkEntity
import com.example.data.db.DictEntryEntity
import com.example.data.db.ExtensionEntity
import com.example.data.db.HistoryEntity
import com.example.data.db.ProxyProfileEntity
import com.example.data.prefs.SecuritySettings
import com.example.data.repository.TranslationResult
import com.example.engine.DiagnosticResult
import java.util.UUID

enum class MainRoute {
    BROWSER,
    EXTENSIONS,
    AD_BLOCK,
    SECURITY_VPN,
    BOOKMARKS_HISTORY
}

enum class SearchEngine(val id: String, val label: String, val searchUrlPrefix: String) {
    DUCKDUCKGO("duckduckgo", "DuckDuckGo", "https://duckduckgo.com/?q="),
    GOOGLE("google", "Google", "https://www.google.com/search?q="),
    BING("bing", "Bing", "https://www.bing.com/search?q="),
    BRAVE("brave", "Brave", "https://search.brave.com/search?q=");

    companion object {
        fun fromId(id: String): SearchEngine = entries.firstOrNull { it.id == id } ?: DUCKDUCKGO
    }
}

enum class TranslateLanguage(val code: String, val displayName: String, val nativeLabel: String) {
    BURMESE("my", "Burmese", "မြန်မာ"),
    ENGLISH("en", "English", "English"),
    JAPANESE("ja", "Japanese", "日本語"),
    KOREAN("ko", "Korean", "한국어"),
    CHINESE("zh-CN", "Chinese", "中文"),
    THAI("th", "Thai", "ไทย"),
    SPANISH("es", "Spanish", "Español"),
    FRENCH("fr", "French", "Français"),
    GERMAN("de", "German", "Deutsch"),
    HINDI("hi", "Hindi", "हिन्दी"),
    ARABIC("ar", "Arabic", "العربية");

    companion object {
        fun fromCode(code: String): TranslateLanguage = entries.firstOrNull { it.code == code } ?: BURMESE
    }
}

enum class DnsProvider(val id: String, val label: String, val endpoint: String, val detail: String) {
    SYSTEM("system", "System Default", "", "Uses Android network DNS"),
    CLOUDFLARE("cloudflare", "Cloudflare 1.1.1.1", "https://cloudflare-dns.com/dns-query", "Fast privacy-first DoH"),
    QUAD9("quad9", "Quad9 9.9.9.9", "https://dns.quad9.net:5053/dns-query", "Malware-blocking DoH"),
    ADGUARD("adguard", "AdGuard DNS", "https://dns.adguard-dns.com/dns-query", "Ad & tracker filtering DoH");

    companion object {
        fun fromId(id: String): DnsProvider = entries.firstOrNull { it.id == id } ?: CLOUDFLARE
    }
}

enum class UserAgentPreset(val id: String, val label: String, val userAgent: String?) {
    MOBILE("mobile", "Android Mobile", null),
    DESKTOP_CHROME(
        "desktop_chrome",
        "Chrome Desktop",
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
    ),
    FIREFOX_MOBILE(
        "firefox_mobile",
        "Firefox Mobile",
        "Mozilla/5.0 (Android 14; Mobile; rv:127.0) Gecko/127.0 Firefox/127.0"
    );

    companion object {
        fun fromId(id: String): UserAgentPreset = entries.firstOrNull { it.id == id } ?: MOBILE
    }
}

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Start Page",
    val url: String = "",
    val isIncognito: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val blockedCount: Int = 0,
    val isSecureHttps: Boolean = false
)

data class BlockedRequestEntry(
    val id: String = UUID.randomUUID().toString(),
    val host: String,
    val url: String,
    val matchedRule: String,
    val listName: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class BrowserUiState(
    val tabs: List<BrowserTab> = listOf(BrowserTab()),
    val activeTabId: String = "",
    val currentRoute: MainRoute = MainRoute.BROWSER,
    val showTabsSheet: Boolean = false,
    val showTranslateSheet: Boolean = false,
    val showMenuSheet: Boolean = false,
    val translateSheetTab: Int = 0, // 0 = Translate, 1 = EN->MY Dictionary
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val history: List<HistoryEntity> = emptyList(),
    val extensions: List<ExtensionEntity> = emptyList(),
    val adRules: List<AdRuleEntity> = emptyList(),
    val proxyProfiles: List<ProxyProfileEntity> = emptyList(),
    val dictEntries: List<DictEntryEntity> = emptyList(),
    val dictQuery: String = "",
    val translateInput: String = "",
    val translationResult: TranslationResult? = null,
    val isTranslating: Boolean = false,
    val recentBlocked: List<BlockedRequestEntry> = emptyList(),
    val compiledRuleCount: Int = 0,
    val settings: SecuritySettings = SecuritySettings(),
    val dnsDiagnostic: DiagnosticResult? = null,
    val proxyDiagnostic: DiagnosticResult? = null,
    val isTestingNetwork: Boolean = false,
    val snackbarMessage: String? = null
) {
    val activeTab: BrowserTab
        get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()

    val isCurrentUrlBookmarked: Boolean
        get() {
            val u = activeTab.url
            return u.isNotBlank() && bookmarks.any { it.url == u }
        }

    val enabledExtensionCount: Int
        get() = extensions.count { it.enabled }

    val activeRuleListCount: Int
        get() = adRules.count { it.enabled }

    val activeProxy: ProxyProfileEntity?
        get() = proxyProfiles.firstOrNull { it.active }
}
