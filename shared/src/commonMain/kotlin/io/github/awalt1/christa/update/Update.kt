package io.github.awalt1.christa.update

import io.github.awalt1.christa.i18n.Strings
import io.github.awalt1.christa.i18n.StringsDe

/** Ein veröffentlichtes Release mit APK (ADR 0010). */
data class Release(val tag: String, val version: List<Int>, val apkName: String, val apkUrl: String, val apkSize: Long)

/**
 * Update über GitHub Releases, nur Android und nur im Admin-Bereich (ADR 0010).
 * Fehler als Ausnahme mit einer Meldung in der Sprache von [Strings] (ADR 0025).
 */
interface Updater {
    /** Fragt `releases/latest` ab. `null`, wenn das Release kein APK enthält. */
    suspend fun latest(s: Strings): Release?

    /** Lädt das APK und übergibt es an den System-Dialog. [progress] von 0 bis 1. */
    suspend fun downloadAndInstall(release: Release, s: Strings, progress: (Float) -> Unit)
}

class UpdateException(message: String) : Exception(message)

object UpdateCheck {
    const val REPOSITORY = "awalt1/christa"
    const val LATEST_URL = "https://api.github.com/repos/$REPOSITORY/releases/latest"

    /** „v1.2.3“, „1.2.3“ oder „0.1.0 (Desktop)“ → [1, 2, 3]; `null` ohne erkennbare Version. */
    fun parseVersion(s: String): List<Int>? {
        val m = Regex("^v?(\\d+(?:\\.\\d+)*)").find(s.trim()) ?: return null
        return m.groupValues[1].split('.').map { it.toIntOrNull() ?: return null }
    }

    /** Ist [remote] neuer als [installed]? Fehlende Stellen zählen als 0 (keine Downgrades, ADR 0010). */
    fun isNewer(remote: List<Int>, installed: List<Int>): Boolean {
        for (i in 0 until maxOf(remote.size, installed.size)) {
            val a = remote.getOrElse(i) { 0 }
            val b = installed.getOrElse(i) { 0 }
            if (a != b) return a > b
        }
        return false
    }

    /** Liest die Antwort von `releases/latest`. Wirft [UpdateException], wenn sie nicht lesbar ist. */
    fun parseLatest(json: String, s: Strings = StringsDe): Release? {
        val root = runCatching { Json.parse(json) }.getOrNull() as? Map<*, *> ?: throw UpdateException(s.updUnreadableResponse)
        val tag = root["tag_name"] as? String ?: throw UpdateException(s.updNoVersion)
        val version = parseVersion(tag) ?: throw UpdateException(s.updUnknownVersion(tag))
        val assets = root["assets"] as? List<*> ?: emptyList<Any>()
        val apk = assets.filterIsInstance<Map<*, *>>().firstOrNull { (it["name"] as? String)?.endsWith(".apk", ignoreCase = true) == true }
            ?: return null
        val url = apk["browser_download_url"] as? String ?: return null
        if (!url.startsWith("https://")) return null
        return Release(tag, version, apk["name"] as String, url, (apk["size"] as? Number)?.toLong() ?: -1L)
    }
}

/** Minimaler JSON-Leser (Objekte, Listen, Texte, Zahlen, true/false/null). Nur für die Release-Antwort. */
internal object Json {
    fun parse(s: String): Any? {
        val p = Parser(s)
        val v = p.value()
        p.ws()
        require(p.i == s.length) { "Rest nach JSON" }
        return v
    }

    private class Parser(val s: String) {
        var i = 0

        fun ws() {
            while (i < s.length && s[i].isWhitespace()) i++
        }

        fun value(): Any? {
            ws()
            require(i < s.length) { "Ende" }
            return when (val ch = s[i]) {
                '{' -> obj()
                '[' -> arr()
                '"' -> str()
                't' -> word("true", true)
                'f' -> word("false", false)
                'n' -> word("null", null)
                else -> if (ch == '-' || ch.isDigit()) num() else error("Zeichen $ch")
            }
        }

        fun word(w: String, v: Any?): Any? {
            require(s.startsWith(w, i)) { "erwartet $w" }
            i += w.length
            return v
        }

        fun obj(): Map<String, Any?> {
            i++
            val m = LinkedHashMap<String, Any?>()
            ws()
            if (s[i] == '}') { i++; return m }
            while (true) {
                ws()
                val k = str()
                ws()
                require(s[i] == ':') { "erwartet :" }
                i++
                m[k] = value()
                ws()
                when (s[i++]) {
                    ',' -> continue
                    '}' -> return m
                    else -> error("erwartet , oder }")
                }
            }
        }

        fun arr(): List<Any?> {
            i++
            val l = ArrayList<Any?>()
            ws()
            if (s[i] == ']') { i++; return l }
            while (true) {
                l.add(value())
                ws()
                when (s[i++]) {
                    ',' -> continue
                    ']' -> return l
                    else -> error("erwartet , oder ]")
                }
            }
        }

        fun str(): String {
            require(s[i] == '"') { "erwartet \"" }
            i++
            val b = StringBuilder()
            while (true) {
                val ch = s[i++]
                when (ch) {
                    '"' -> return b.toString()
                    '\\' -> when (val e = s[i++]) {
                        'n' -> b.append('\n')
                        't' -> b.append('\t')
                        'r' -> b.append('\r')
                        'b' -> b.append('\b')
                        'f' -> b.append('\u000C')
                        'u' -> { b.append(s.substring(i, i + 4).toInt(16).toChar()); i += 4 }
                        else -> b.append(e)
                    }
                    else -> b.append(ch)
                }
            }
        }

        fun num(): Number {
            val start = i
            while (i < s.length && (s[i].isDigit() || s[i] in "+-.eE")) i++
            val t = s.substring(start, i)
            return t.toLongOrNull() ?: t.toDouble()
        }
    }
}
