package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.velaDataStore: DataStore<Preferences> by preferencesDataStore(name = "vela_prefs")

data class SecuritySettings(
    val adBlockEnabled: Boolean = true,
    val forceHttps: Boolean = true,
    val safeBrowsing: Boolean = true,
    val blockThirdPartyCookies: Boolean = true,
    val blockMixedContent: Boolean = true,
    val blockPopups: Boolean = true,
    val doNotTrack: Boolean = true,
    val javascriptEnabled: Boolean = true,
    val blockImagesDataSaver: Boolean = false,
    val desktopMode: Boolean = false,
    val incognitoFlagSecure: Boolean = true,
    val searchEngineId: String = "duckduckgo",
    val userAgentId: String = "mobile",
    val dnsProviderId: String = "cloudflare",
    val targetLanguageCode: String = "my",
    val themeMode: String = "system", // system | light | dark
    val vpnProtocol: String = "WireGuard",
    val vpnServerEndpoint: String = "",
    val totalAdsBlocked: Int = 0
)

class BrowserPreferences(private val context: Context) {
    private object Keys {
        val AD_BLOCK = booleanPreferencesKey("ad_block")
        val FORCE_HTTPS = booleanPreferencesKey("force_https")
        val SAFE_BROWSING = booleanPreferencesKey("safe_browsing")
        val BLOCK_3P_COOKIES = booleanPreferencesKey("block_3p_cookies")
        val BLOCK_MIXED_CONTENT = booleanPreferencesKey("block_mixed_content")
        val BLOCK_POPUPS = booleanPreferencesKey("block_popups")
        val DO_NOT_TRACK = booleanPreferencesKey("do_not_track")
        val JS_ENABLED = booleanPreferencesKey("js_enabled")
        val BLOCK_IMAGES = booleanPreferencesKey("block_images")
        val DESKTOP_MODE = booleanPreferencesKey("desktop_mode")
        val INCOGNITO_FLAG_SECURE = booleanPreferencesKey("incognito_flag_secure")
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val USER_AGENT = stringPreferencesKey("user_agent")
        val DNS_PROVIDER = stringPreferencesKey("dns_provider")
        val TARGET_LANG = stringPreferencesKey("target_lang")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val VPN_PROTOCOL = stringPreferencesKey("vpn_protocol")
        val VPN_ENDPOINT = stringPreferencesKey("vpn_endpoint")
        val TOTAL_ADS_BLOCKED = intPreferencesKey("total_ads_blocked")
    }

    val settings: Flow<SecuritySettings> = context.velaDataStore.data.map { p ->
        SecuritySettings(
            adBlockEnabled = p[Keys.AD_BLOCK] ?: true,
            forceHttps = p[Keys.FORCE_HTTPS] ?: true,
            safeBrowsing = p[Keys.SAFE_BROWSING] ?: true,
            blockThirdPartyCookies = p[Keys.BLOCK_3P_COOKIES] ?: true,
            blockMixedContent = p[Keys.BLOCK_MIXED_CONTENT] ?: true,
            blockPopups = p[Keys.BLOCK_POPUPS] ?: true,
            doNotTrack = p[Keys.DO_NOT_TRACK] ?: true,
            javascriptEnabled = p[Keys.JS_ENABLED] ?: true,
            blockImagesDataSaver = p[Keys.BLOCK_IMAGES] ?: false,
            desktopMode = p[Keys.DESKTOP_MODE] ?: false,
            incognitoFlagSecure = p[Keys.INCOGNITO_FLAG_SECURE] ?: true,
            searchEngineId = p[Keys.SEARCH_ENGINE] ?: "duckduckgo",
            userAgentId = p[Keys.USER_AGENT] ?: "mobile",
            dnsProviderId = p[Keys.DNS_PROVIDER] ?: "cloudflare",
            targetLanguageCode = p[Keys.TARGET_LANG] ?: "my",
            themeMode = p[Keys.THEME_MODE] ?: "system",
            vpnProtocol = p[Keys.VPN_PROTOCOL] ?: "WireGuard",
            vpnServerEndpoint = p[Keys.VPN_ENDPOINT] ?: "",
            totalAdsBlocked = p[Keys.TOTAL_ADS_BLOCKED] ?: 0
        )
    }

    suspend fun updateBoolean(keyName: String, value: Boolean) {
        context.velaDataStore.edit { p ->
            when (keyName) {
                "ad_block" -> p[Keys.AD_BLOCK] = value
                "force_https" -> p[Keys.FORCE_HTTPS] = value
                "safe_browsing" -> p[Keys.SAFE_BROWSING] = value
                "block_3p_cookies" -> p[Keys.BLOCK_3P_COOKIES] = value
                "block_mixed_content" -> p[Keys.BLOCK_MIXED_CONTENT] = value
                "block_popups" -> p[Keys.BLOCK_POPUPS] = value
                "do_not_track" -> p[Keys.DO_NOT_TRACK] = value
                "js_enabled" -> p[Keys.JS_ENABLED] = value
                "block_images" -> p[Keys.BLOCK_IMAGES] = value
                "desktop_mode" -> p[Keys.DESKTOP_MODE] = value
                "incognito_flag_secure" -> p[Keys.INCOGNITO_FLAG_SECURE] = value
            }
        }
    }

    suspend fun updateString(keyName: String, value: String) {
        context.velaDataStore.edit { p ->
            when (keyName) {
                "search_engine" -> p[Keys.SEARCH_ENGINE] = value
                "user_agent" -> p[Keys.USER_AGENT] = value
                "dns_provider" -> p[Keys.DNS_PROVIDER] = value
                "target_lang" -> p[Keys.TARGET_LANG] = value
                "theme_mode" -> p[Keys.THEME_MODE] = value
                "vpn_protocol" -> p[Keys.VPN_PROTOCOL] = value
                "vpn_endpoint" -> p[Keys.VPN_ENDPOINT] = value
            }
        }
    }

    suspend fun incrementAdsBlocked(delta: Int = 1) {
        context.velaDataStore.edit { p ->
            p[Keys.TOTAL_ADS_BLOCKED] = (p[Keys.TOTAL_ADS_BLOCKED] ?: 0) + delta
        }
    }
}
