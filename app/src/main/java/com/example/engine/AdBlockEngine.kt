package com.example.engine

import android.net.Uri
import com.example.data.db.AdRuleEntity
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.atomic.AtomicReference

data class CompiledAdRules(
    val blockDomains: Map<String, Pair<String, String>>, // domain -> (rule, listName)
    val allowDomains: Set<String>,
    val pathPatterns: List<Triple<String, String, String>>, // substring -> (rule, listName)
    val globalCssSelectors: List<String>,
    val domainCssSelectors: Map<String, List<String>>
) {
    companion object {
        val EMPTY = CompiledAdRules(emptyMap(), emptySet(), emptyList(), emptyList(), emptyMap())
    }
}

data class AdCheckResult(
    val blocked: Boolean,
    val host: String,
    val matchedRule: String? = null,
    val listName: String? = null
)

class AdBlockEngine {
    private val compiledRef = AtomicReference(CompiledAdRules.EMPTY)
    private val siteAllowlist = CopyOnWriteArraySet<String>()

    fun compileRules(ruleLists: List<AdRuleEntity>) {
        val blockDomains = HashMap<String, Pair<String, String>>()
        val allowDomains = HashSet<String>()
        val pathPatterns = ArrayList<Triple<String, String, String>>()
        val globalCss = LinkedHashSet<String>()
        val domainCss = HashMap<String, MutableList<String>>()

        ruleLists.filter { it.enabled }.forEach { list ->
            val listName = list.name
            list.content.lineSequence().forEach { rawLine ->
                val line = rawLine.trim()
                if (line.isEmpty() || line.startsWith("!")) return@forEach

                // Cosmetic CSS rule: ##.selector or domain.com##.selector
                val cssIdx = line.indexOf("##")
                if (cssIdx >= 0) {
                    val domainPart = line.substring(0, cssIdx).trim().lowercase()
                    val selector = line.substring(cssIdx + 2).trim()
                    if (selector.isNotEmpty() && !selector.contains("</style")) {
                        if (domainPart.isEmpty()) {
                            globalCss.add(selector)
                        } else {
                            domainPart.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { d ->
                                domainCss.getOrPut(d) { mutableListOf() }.add(selector)
                            }
                        }
                    }
                    return@forEach
                }

                // Skip shell/hosts comment
                if (line.startsWith("#")) return@forEach

                // Exception rule: @@||example.com^
                if (line.startsWith("@@")) {
                    val cleaned = extractDomain(line.removePrefix("@@"))
                    if (cleaned.isNotEmpty()) allowDomains.add(cleaned)
                    return@forEach
                }

                // Hosts file line: 0.0.0.0 ads.example.com or 127.0.0.1 tracker.net
                if (line.startsWith("0.0.0.0 ") || line.startsWith("127.0.0.1 ") || line.startsWith("0.0.0.0\t") || line.startsWith("127.0.0.1\t")) {
                    val parts = line.split(Regex("\\s+"))
                    if (parts.size >= 2) {
                        val host = parts[1].trim().lowercase()
                        if (host.isNotEmpty() && host != "localhost") {
                            blockDomains[host] = line to listName
                        }
                    }
                    return@forEach
                }

                // Adblock domain rule: ||doubleclick.net^
                if (line.startsWith("||")) {
                    val domain = extractDomain(line)
                    if (domain.isNotEmpty()) {
                        blockDomains[domain] = line to listName
                    }
                    return@forEach
                }

                // Simple path or substring rule
                val cleanedPattern = line.trim('*').lowercase()
                if (cleanedPattern.length >= 4 && !cleanedPattern.contains(" ")) {
                    pathPatterns.add(Triple(cleanedPattern, line, listName))
                }
            }
        }

        compiledRef.set(
            CompiledAdRules(
                blockDomains = blockDomains,
                allowDomains = allowDomains,
                pathPatterns = pathPatterns,
                globalCssSelectors = globalCss.toList(),
                domainCssSelectors = domainCss
            )
        )
    }

    private fun extractDomain(raw: String): String {
        var s = raw.trim().lowercase()
        if (s.startsWith("||")) s = s.substring(2)
        if (s.startsWith("http://")) s = s.substring(7)
        if (s.startsWith("https://")) s = s.substring(8)
        val stopIdx = s.indexOfFirst { it == '^' || it == '/' || it == '$' || it == '*' }
        if (stopIdx >= 0) s = s.substring(0, stopIdx)
        return s.trim().trimStart('.')
    }

    fun setSiteAllowlisted(host: String, allowlisted: Boolean) {
        val clean = host.lowercase().removePrefix("www.")
        if (clean.isBlank()) return
        if (allowlisted) siteAllowlist.add(clean) else siteAllowlist.remove(clean)
    }

    fun isSiteAllowlisted(urlOrHost: String): Boolean {
        val host = parseHost(urlOrHost)
        return host.isNotEmpty() && siteAllowlist.any { host == it || host.endsWith(".$it") }
    }

    fun checkUrl(requestUrl: String, pageUrl: String = ""): AdCheckResult {
        val reqHost = parseHost(requestUrl)
        if (reqHost.isEmpty()) return AdCheckResult(false, "")
        if (pageUrl.isNotEmpty() && isSiteAllowlisted(pageUrl)) {
            return AdCheckResult(false, reqHost, matchedRule = "site allowlisted")
        }

        val rules = compiledRef.get()

        // Allowlist takes priority
        if (matchesDomainSet(reqHost, rules.allowDomains)) {
            return AdCheckResult(false, reqHost, matchedRule = "@@allowlisted")
        }

        // Check domain and parent domains
        var candidate = reqHost
        while (candidate.isNotEmpty()) {
            val hit = rules.blockDomains[candidate]
            if (hit != null) {
                return AdCheckResult(true, reqHost, matchedRule = hit.first, listName = hit.second)
            }
            val dot = candidate.indexOf('.')
            candidate = if (dot >= 0 && dot < candidate.length - 1) candidate.substring(dot + 1) else ""
        }

        // Check path/pattern rules
        val lowerUrl = requestUrl.lowercase()
        for ((needle, ruleText, listName) in rules.pathPatterns) {
            if (lowerUrl.contains(needle)) {
                return AdCheckResult(true, reqHost, matchedRule = ruleText, listName = listName)
            }
        }

        return AdCheckResult(false, reqHost)
    }

    fun buildCosmeticCssForPage(pageUrl: String): String {
        if (isSiteAllowlisted(pageUrl)) return ""
        val host = parseHost(pageUrl)
        val rules = compiledRef.get()
        val selectors = LinkedHashSet<String>()
        selectors.addAll(rules.globalCssSelectors)
        if (host.isNotEmpty()) {
            rules.domainCssSelectors.forEach { (domain, list) ->
                if (host == domain || host.endsWith(".$domain")) {
                    selectors.addAll(list)
                }
            }
        }
        if (selectors.isEmpty()) return ""
        return selectors.joinToString(",") + " { display: none !important; visibility: hidden !important; height: 0 !important; }"
    }

    private fun matchesDomainSet(host: String, domainSet: Set<String>): Boolean {
        var candidate = host
        while (candidate.isNotEmpty()) {
            if (candidate in domainSet) return true
            val dot = candidate.indexOf('.')
            candidate = if (dot >= 0 && dot < candidate.length - 1) candidate.substring(dot + 1) else ""
        }
        return false
    }

    fun parseHost(urlOrHost: String): String {
        val trimmed = urlOrHost.trim()
        if (trimmed.isEmpty()) return ""
        val uriHost = try {
            if (trimmed.contains("://")) Uri.parse(trimmed).host else Uri.parse("https://$trimmed").host
        } catch (_: Exception) {
            null
        }
        return (uriHost ?: trimmed.substringBefore("/").substringBefore(":"))
            .lowercase()
            .removePrefix("www.")
    }

    fun totalCompiledCount(): Int {
        val r = compiledRef.get()
        return r.blockDomains.size + r.pathPatterns.size + r.globalCssSelectors.size + r.allowDomains.size
    }
}
