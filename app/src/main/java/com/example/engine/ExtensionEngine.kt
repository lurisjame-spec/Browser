package com.example.engine

import android.util.Base64
import com.example.data.db.ExtensionEntity

object ExtensionEngine {
    fun matchesPattern(url: String, rawPattern: String): Boolean {
        val target = url.trim().lowercase()
        val patterns = rawPattern.split(",", "\n", " ")
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
        if (patterns.isEmpty()) return false

        return patterns.any { pattern ->
            when {
                pattern == "*" || pattern == "<all_urls>" || pattern == "*://*/*" ->
                    target.startsWith("http://") || target.startsWith("https://")
                else -> {
                    val escaped = buildString {
                        pattern.forEach { ch ->
                            when (ch) {
                                '*' -> append(".*")
                                '.', '?', '+', '^', '$', '(', ')', '[', ']', '{', '}', '|', '\\' -> {
                                    append('\\')
                                    append(ch)
                                }
                                else -> append(ch)
                            }
                        }
                    }
                    runCatching { Regex("^$escaped$").matches(target) }.getOrDefault(false)
                }
            }
        }
    }

    fun buildInjectionScript(
        url: String,
        extensions: List<ExtensionEntity>,
        extraCosmeticCss: String = "",
        runAtFilter: String? = null
    ): String {
        val matched = extensions.filter { ext ->
            ext.enabled &&
                (runAtFilter == null || ext.runAt == runAtFilter) &&
                matchesPattern(url, ext.matchPattern)
        }
        val sb = StringBuilder()
        sb.append("(function(){")

        // Extra cosmetic CSS from AdBlock rule lists
        if (extraCosmeticCss.isNotBlank() && (runAtFilter == null || runAtFilter == "document_end")) {
            appendCssInjection(sb, "__vela_adblock_css", extraCosmeticCss)
        }

        matched.forEach { ext ->
            if (ext.cssCode.isNotBlank()) {
                appendCssInjection(sb, "__vela_ext_css_${ext.id}", ext.cssCode)
            }
            if (ext.jsCode.isNotBlank()) {
                sb.append("try{")
                sb.append(ext.jsCode)
                sb.append("}catch(e){console.warn('Vela ext ${ext.id}:',e);}")
            }
        }

        sb.append("})();")
        return sb.toString()
    }

    private fun appendCssInjection(sb: StringBuilder, styleId: String, css: String) {
        val encoded = Base64.encodeToString(css.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        sb.append(
            """
            try {
                var id = '$styleId';
                var el = document.getElementById(id);
                if (!el) {
                    el = document.createElement('style');
                    el.id = id;
                    (document.head || document.documentElement).appendChild(el);
                }
                el.textContent = atob('$encoded');
            } catch(e) {}
            """.trimIndent()
        )
    }

    fun extractMetadataFromUserscript(fileName: String, content: String): ExtensionEntity {
        fun meta(tag: String): String? {
            val regex = Regex("""//\s*@$tag\s+(.+)""", RegexOption.IGNORE_CASE)
            return regex.find(content)?.groupValues?.getOrNull(1)?.trim()
        }

        val isCssOnly = fileName.endsWith(".css", ignoreCase = true)
        val cleanName = meta("name") ?: fileName.substringBeforeLast(".").replace("_", " ").replace("-", " ")
        val desc = meta("description") ?: if (isCssOnly) "Imported custom CSS stylesheet extension." else "Imported custom userscript extension."
        val version = meta("version") ?: "1.0.0"
        val author = meta("author") ?: "Imported"
        val match = meta("match") ?: meta("include") ?: "*://*/*"
        val runAt = if (meta("run-at")?.contains("start", ignoreCase = true) == true) "document_start" else "document_end"

        return ExtensionEntity(
            name = cleanName.take(60),
            description = desc.take(220),
            version = version.take(20),
            author = author.take(40),
            category = "Custom",
            matchPattern = match,
            runAt = runAt,
            jsCode = if (isCssOnly) "" else content,
            cssCode = if (isCssOnly) content else "",
            enabled = true,
            builtIn = false
        )
    }
}
