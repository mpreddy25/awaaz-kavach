package app.awaazkavach.companion

/**
 * Finds contacts while the elder types on the dial pad, like a phone's own dialer:
 * by number ("98765" finds +91 98765 43210) and by name on the letter keys ("726" finds Ramesh,
 * R-A-M on 7-2-6). Pure logic with no Android types, so it is unit-tested on the JVM.
 */
object ContactSearch {

    data class Person(val name: String, val numbers: List<String>)
    data class Hit(val name: String, val number: String, val byName: Boolean)

    private val keys = mapOf(
        '2' to "abc", '3' to "def", '4' to "ghi", '5' to "jkl",
        '6' to "mno", '7' to "pqrs", '8' to "tuv", '9' to "wxyz",
    )
    private val letterToKey: Map<Char, Char> = keys.flatMap { (k, letters) -> letters.map { it to k } }.toMap()

    /** A name as the digits of its letters ("Ramesh" -> "726374"); other characters are dropped. */
    fun keyDigits(word: String): String = word.lowercase().mapNotNull { letterToKey[it] }.joinToString("")

    /**
     * Up to [limit] matches for what was typed, best first: numbers that start with it, then names
     * whose word starts with it on the letter keys, then numbers that contain it. Fewer than two
     * digits finds nothing (too many matches to help).
     */
    fun find(people: List<Person>, typed: String, limit: Int = 4): List<Hit> {
        val q = typed.filter { it.isDigit() }
        if (q.length < 2) return emptyList()
        val scored = mutableListOf<Pair<Int, Hit>>()
        for (p in people) {
            var best: Pair<Int, Hit>? = null
            for (n in p.numbers) {
                val d = localDigits(n)
                val score = when {
                    d.startsWith(q) || n.filter { it.isDigit() }.startsWith(q) -> 0
                    d.contains(q) -> 2
                    else -> continue
                }
                if (best == null || score < best.first) best = score to Hit(p.name, n, byName = false)
            }
            if ((best == null || best.first > 1) && p.numbers.isNotEmpty() && nameMatches(p.name, q))
                best = 1 to Hit(p.name, p.numbers.first(), byName = true)
            best?.let { scored += it }
        }
        return scored.sortedWith(compareBy({ it.first }, { it.second.name.lowercase() })).map { it.second }.take(limit)
    }

    private fun nameMatches(name: String, q: String): Boolean {
        val words = name.split(' ', '.', '-', '_').filter { it.isNotBlank() }
        return words.any { keyDigits(it).startsWith(q) } || keyDigits(name).startsWith(q)
    }

    /** The number without the country code, so "98765" matches "+91 98765 43210". */
    private fun localDigits(n: String): String {
        val d = n.filter { it.isDigit() }
        return when {
            n.trim().startsWith("+91") && d.length == 12 -> d.substring(2)
            d.length == 11 && d.startsWith("0") -> d.substring(1)
            else -> d
        }
    }
}
