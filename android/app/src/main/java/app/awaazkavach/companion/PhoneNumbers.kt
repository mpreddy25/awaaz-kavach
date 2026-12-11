package app.awaazkavach.companion

/** Number rules for India, with no Android types (unit-tested on the JVM). Same rules as the server. */
object PhoneNumbers {
    /** The 10 digits of an Indian number (drops +91, 0091, 0), or null for anything else. */
    fun indian(raw: String?): String? {
        val d = (raw ?: "").filter { it.isDigit() || it == '+' }
        val n = when {
            d.startsWith("+91") -> d.substring(3)
            d.startsWith("0091") -> d.substring(4)
            d.startsWith("+") -> return null
            d.length == 11 && d.startsWith("0") -> d.substring(1)
            d.length == 12 && d.startsWith("91") -> d.substring(2)
            else -> d
        }
        return n.takeIf { it.length == 10 && it.all { c -> c.isDigit() } }
    }

    /** A stable key for comparing numbers: E.164 for Indian numbers, digits otherwise. */
    fun key(raw: String?): String = indian(raw)?.let { "+91$it" } ?: (raw ?: "").filter { it.isDigit() || it == '+' }

    fun is1600(raw: String?) = indian(raw)?.startsWith("1600") == true
    fun is140(raw: String?) = indian(raw)?.startsWith("140") == true
    fun isInternational(raw: String?): Boolean {
        val d = (raw ?: "").filter { it.isDigit() || it == '+' }
        return (d.startsWith("+") && !d.startsWith("+91")) || (d.startsWith("00") && !d.startsWith("0091"))
    }

    /** How many of these call times fall in the last 7 days. */
    fun countLastWeek(times: List<Long>, now: Long) = times.count { it <= now && now - it < 7 * 24 * 60 * 60 * 1000L }
}
