package app.awaazkavach.companion

import org.json.JSONObject
import java.text.Normalizer

/**
 * The web app's keyless rules engine, ported to Kotlin so the phone judges a live call with the
 * same words and rules. The word lists, rules and spoken reasons come from assets/rules.json,
 * generated from src/AwaazKavach.Core (tests/AwaazKavach.Eval --export-android); a unit test checks
 * that every sentence in the shared test set gets the same verdict as the C# engine.
 * Any hard pattern means SCAM; when unsure, BE_CAREFUL; never LIKELY_SAFE if a hard pattern appears.
 */
class ScamRules(json: String) {

    enum class Verdict(val code: String) { SCAM("SCAM"), BE_CAREFUL("BE_CAREFUL"), LIKELY_SAFE("LIKELY_SAFE") }

    data class Rule(val id: String, val strength: String, val slots: List<List<String>>)

    /** words: the matched phrases, in the original text. */
    data class Judgement(val verdict: Verdict, val rule: String, val fired: List<String>, val words: List<String>)

    private val groups: Map<String, List<String>>
    val rules: List<Rule>
    private val texts: JSONObject
    private val headlines: JSONObject

    init {
        val root = JSONObject(json)
        val g = root.getJSONObject("groups")
        groups = g.keys().asSequence().associateWith { k ->
            val a = g.getJSONArray(k); List(a.length()) { a.getString(it) }
        }
        val r = root.getJSONArray("rules")
        rules = List(r.length()) { i ->
            val o = r.getJSONObject(i)
            val s = o.getJSONArray("slots")
            Rule(o.getString("id"), o.getString("strength"), List(s.length()) { s.getString(it).split('|') })
        }
        texts = root.getJSONObject("texts")
        headlines = root.getJSONObject("headlines")
    }

    fun judge(transcript: String): Judgement {
        val norm = normalize(transcript)
        val hits = HashMap<String, MutableList<IntRange>>()
        for ((group, patterns) in groups) {
            val spans = mutableListOf<IntRange>()
            for (p in patterns) findAll(norm.text, p, spans)
            if (spans.isNotEmpty()) hits[group] = spans
        }
        val fired = rules.filter { rule -> rule.slots.all { alts -> alts.any { hits.containsKey(it) } } }
        val hard = fired.firstOrNull { it.strength == "hard" }
        val soft = fired.firstOrNull { it.strength == "soft" }
        val safe = fired.firstOrNull { it.strength == "safe" }
        val (verdict, primary) = when {
            hard != null -> Verdict.SCAM to hard.id
            soft != null -> Verdict.BE_CAREFUL to soft.id
            safe != null -> Verdict.LIKELY_SAFE to safe.id
            else -> Verdict.BE_CAREFUL to UNSURE
        }
        val strength = when (verdict) { Verdict.SCAM -> "hard"; Verdict.BE_CAREFUL -> "soft"; else -> "safe" }
        val relevant = fired.filter { it.strength == strength }.flatMap { it.slots.flatten() }.filter { hits.containsKey(it) }.toSet()
        val words = relevant.flatMap { hits[it]!! }.sortedBy { it.first }
            .map { norm.original.substring(norm.map[it.first], norm.map[it.last] + 1) }
            .distinct()
        return Judgement(verdict, primary, fired.map { it.id }, words)
    }

    fun headline(v: Verdict, lang: String) = headlines.getJSONObject(v.code).optString(lang)
    fun reason(rule: String, lang: String) = text(rule, "reason", lang)
    fun action(rule: String, lang: String) = text(rule, "action", lang)
    fun why(rule: String, lang: String) = text(rule, "why", lang)
    private fun text(rule: String, field: String, lang: String) =
        (texts.optJSONObject(rule) ?: texts.getJSONObject(UNSURE)).getJSONObject(field).optString(lang)

    // ---------- the same normalisation as TextNormalizer.cs ----------

    class Norm(val original: String, val text: String, val map: IntArray)

    companion object {
        const val UNSURE = "UNSURE"

        fun normalize(input: String?): Norm {
            val original = Normalizer.normalize(input ?: "", Normalizer.Form.NFC)
            val sb = StringBuilder(original.length)
            val map = ArrayList<Int>(original.length)
            var lastWasSpace = true
            for (i in original.indices) {
                val c = fold(original[i])
                if (c == '\u0000') continue
                val numberPunct = (c == ',' || c == '.' || c == ':' || c == '/' || c == '-') &&
                    i > 0 && i + 1 < original.length && isDigitLike(original[i - 1]) && isDigitLike(original[i + 1])
                if (!numberPunct && isSeparator(c)) {
                    if (!lastWasSpace) { sb.append(' '); map.add(i); lastWasSpace = true }
                    continue
                }
                sb.append(c); map.add(i); lastWasSpace = false
            }
            if (sb.isNotEmpty() && sb[sb.length - 1] == ' ') { sb.setLength(sb.length - 1); map.removeAt(map.size - 1) }
            return Norm(original, sb.toString(), map.toIntArray())
        }

        private fun isDigitLike(c: Char) = c in '0'..'9' || c in '०'..'९' || c in '౦'..'౯'

        private fun isSeparator(c: Char): Boolean {
            if (Character.isWhitespace(c) || c == ' ') return true
            return when (Character.getType(c).toByte()) {
                Character.OTHER_PUNCTUATION, Character.DASH_PUNCTUATION, Character.START_PUNCTUATION,
                Character.END_PUNCTUATION, Character.INITIAL_QUOTE_PUNCTUATION, Character.FINAL_QUOTE_PUNCTUATION,
                Character.CONNECTOR_PUNCTUATION -> true
                else -> c == '।' || c == '॥'
            }
        }

        private fun fold(c: Char): Char = when (c) {
            '\u200B', '\u200C', '\u200D', '\uFEFF', '\u093C' -> '\u0000'
            'ँ' -> 'ं'
            'क़' -> 'क'; 'ख़' -> 'ख'; 'ग़' -> 'ग'; 'ज़' -> 'ज'
            'ड़' -> 'ड'; 'ढ़' -> 'ढ'; 'फ़' -> 'फ'; 'य़' -> 'य'
            in '०'..'९' -> '0' + (c - '०')
            in '౦'..'౯' -> '0' + (c - '౦')
            else -> c.lowercaseChar()
        }

        private fun isAsciiWord(c: Char) = c in 'a'..'z' || c in '0'..'9'

        /** Latin patterns need word boundaries (a plural "s" allowed); Indic patterns match as substrings. */
        private fun findAll(text: String, pattern: String, out: MutableList<IntRange>) {
            if (pattern.isEmpty()) return
            val ascii = pattern.all { it.code < 128 }
            var from = 0
            while (from <= text.length - pattern.length) {
                val i = text.indexOf(pattern, from)
                if (i < 0) return
                val end = i + pattern.length
                if (!ascii) out.add(i until end)
                else {
                    val leftOk = i == 0 || !isAsciiWord(text[i - 1])
                    var right = end
                    if (right < text.length && text[right] == 's') right++
                    val rightOk = right >= text.length || !isAsciiWord(text[right])
                    if (leftOk && rightOk) out.add(i until right)
                }
                from = i + 1
            }
        }
    }
}
