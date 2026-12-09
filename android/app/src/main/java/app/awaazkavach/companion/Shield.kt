package app.awaazkavach.companion

import android.content.Context
import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors

/**
 * Truecaller-style protection, built for elders and for India's rules:
 * - a block list the elder fills themselves (Kavach blocks nothing on its own);
 * - signs on a number from this phone (blocked, reported by you, international) and from India's
 *   official series: 1600 = bank and government service calls, 140 = promotional calls. TRAI's
 *   clarification of 10 July 2026 says apps may not tag, block or filter 1600 calls, nor tag or
 *   filter 140 calls (those are stopped through the DND registry), so Kavach only explains them;
 * - optional community reports from the Awaaz Kavach server (Azure), when it is set up.
 *   Nothing is sent unless the elder ticks "Warn other users"; the server gets the number and the
 *   reason, never the elder's name or number.
 */
object Shield {

    enum class Level { INFO, CAUTION, DANGER }
    enum class Kind { SERVICE_1600, PROMO_140, BLOCKED, REPORTED_BY_YOU, COMMUNITY, INTERNATIONAL }

    class Signal(val kind: Kind, val level: Level, private val words: (String) -> String) {
        fun text(lang: String) = words(lang)
    }

    // ---------- numbers ----------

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

    /** Numbers TRAI's rules (or plain safety) keep out of blocking: 1600, 140, emergency. */
    fun canBlock(ctx: Context, raw: String): Pair<Boolean, Tri?> = when {
        is1600(raw) -> false to Copy.cannotBlock1600
        is140(raw) -> false to Copy.cannotBlock140
        PhoneData.isEmergency(ctx, raw) -> false to Copy.emergencyNote
        key(raw).length < 3 -> false to null
        else -> true to null
    }

    // ---------- block list (only numbers the elder chose) ----------

    private fun blockFile(ctx: Context) = File(ctx.filesDir, "blocked.json")
    private fun logFile(ctx: Context) = File(ctx.filesDir, "blocked-log.json")

    @Synchronized
    fun blocked(ctx: Context): List<Pair<String, Long>> = try {
        val a = JSONArray(blockFile(ctx).readText())
        List(a.length()) { a.getJSONObject(it).let { o -> o.getString("n") to o.getLong("at") } }
    } catch (e: Exception) { emptyList() }

    fun isBlocked(ctx: Context, raw: String?): Boolean {
        if (raw.isNullOrBlank()) return false
        val k = key(raw)
        return blocked(ctx).any { it.first == k }
    }

    @Synchronized
    fun block(ctx: Context, raw: String): Boolean {
        if (!canBlock(ctx, raw).first) return false
        val k = key(raw)
        val all = blocked(ctx).filter { it.first != k } + (k to System.currentTimeMillis())
        blockFile(ctx).writeText(JSONArray(all.map { JSONObject().put("n", it.first).put("at", it.second) }).toString())
        return true
    }

    @Synchronized
    fun unblock(ctx: Context, raw: String) {
        val k = key(raw)
        blockFile(ctx).writeText(JSONArray(blocked(ctx).filter { it.first != k }.map { JSONObject().put("n", it.first).put("at", it.second) }).toString())
    }

    /** Each call Kavach stopped (number, time), so the elder can see what was blocked. */
    @Synchronized
    fun logBlockedCall(ctx: Context, raw: String) {
        val all = blockedLog(ctx).takeLast(199) + (key(raw) to System.currentTimeMillis())
        logFile(ctx).writeText(JSONArray(all.map { JSONObject().put("n", it.first).put("at", it.second) }).toString())
    }

    @Synchronized
    fun blockedLog(ctx: Context): List<Pair<String, Long>> = try {
        val a = JSONArray(logFile(ctx).readText())
        List(a.length()) { a.getJSONObject(it).let { o -> o.getString("n") to o.getLong("at") } }
    } catch (e: Exception) { emptyList() }

    // ---------- signs on a number ----------

    private fun day(at: Long) = SimpleDateFormat("d MMM", Locale.ENGLISH).format(Date(at))

    /** Everything Kavach knows about a number, most serious first. Local only, instant. */
    fun signals(ctx: Context, raw: String?): List<Signal> {
        if (raw.isNullOrBlank()) return emptyList()
        val out = mutableListOf<Signal>()
        if (is1600(raw)) return listOf(Signal(Kind.SERVICE_1600, Level.INFO) { Copy.sig1600[it] })
        if (is140(raw)) return listOf(Signal(Kind.PROMO_140, Level.INFO) { Copy.sig140[it] })
        if (isBlocked(ctx, raw)) out += Signal(Kind.BLOCKED, Level.DANGER) { Copy.sigBlocked[it] }
        val k = key(raw)
        Store.reports(ctx).firstOrNull { key(it.number) == k }?.let { r ->
            out += Signal(Kind.REPORTED_BY_YOU, Level.DANGER) { Copy.sigReported[it].format(day(r.at)) }
        }
        cachedCommunity(k)?.let { c -> communitySignal(c)?.let { out += it } }
        if (isInternational(raw)) out += Signal(Kind.INTERNATIONAL, Level.CAUTION) { Copy.sigInternational[it] }
        return out
    }

    // ---------- community reports (Azure Functions), optional ----------

    data class Community(val reports: Int, val reporters: Int, val reasons: List<Pair<String, Int>>, val lastAt: Long, val verdict: String)

    val categories = listOf("otp_bank", "digital_arrest", "parcel", "prize", "loan_investment", "other")
    fun categoryLabel(c: String): Tri = when (c) {
        "otp_bank" -> Copy.catOtp; "digital_arrest" -> Copy.catArrest; "parcel" -> Copy.catParcel
        "prize" -> Copy.catPrize; "loan_investment" -> Copy.catLoan; else -> Copy.catOther
    }

    /** Maps a rules-engine rule id to a report category. */
    fun categoryForRule(rule: String): String = when {
        rule.contains("otp") || rule.contains("pin") || rule.contains("kyc") || rule.contains("bank") || rule.contains("upi") || rule.contains("qr") -> "otp_bank"
        rule.contains("arrest") || rule.contains("police") || rule.contains("threat") -> "digital_arrest"
        rule.contains("parcel") || rule.contains("courier") -> "parcel"
        rule.contains("prize") || rule.contains("lottery") -> "prize"
        rule.contains("loan") || rule.contains("invest") || rule.contains("task") -> "loan_investment"
        else -> "other"
    }

    private val io = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private val cache = HashMap<String, Pair<Long, Community?>>()

    fun serverOn() = BuildConfig.SPAM_API.isNotBlank()

    private fun cachedCommunity(k: String): Community? = synchronized(cache) {
        cache[k]?.takeIf { System.currentTimeMillis() - it.first < 10 * 60_000 }?.second
    }

    fun communitySignal(c: Community): Signal? {
        if (c.reporters < 1) return null
        val level = if (c.verdict == "likely_spam") Level.DANGER else Level.CAUTION
        return Signal(Kind.COMMUNITY, level) { lang ->
            val reasons = c.reasons.take(3).joinToString(", ") { "${categoryLabel(it.first)[lang]} (${it.second})" }
            val ago = android.text.format.DateUtils.getRelativeTimeSpanString(c.lastAt, System.currentTimeMillis(), android.text.format.DateUtils.MINUTE_IN_MILLIS).toString()
            Copy.sigCommunity[lang].format(c.reporters, reasons, ago)
        }
    }

    /**
     * Looks a number up on the community server, at most once per 10 minutes, off the main thread.
     * Calls back on the main thread with null when the server is not set up, offline or down:
     * the app then shows only its own signs, with no error.
     */
    fun lookup(raw: String?, done: (Community?) -> Unit) {
        if (!serverOn() || raw.isNullOrBlank() || is1600(raw) || is140(raw)) { done(null); return }
        val k = key(raw)
        synchronized(cache) { cache[k]?.takeIf { System.currentTimeMillis() - it.first < 10 * 60_000 } }?.let { done(it.second); return }
        io.execute {
            val c = try {
                val o = http("GET", "api/lookup?number=" + URLEncoder.encode(k, "UTF-8"), null)
                o?.let { parse(it) }
            } catch (e: Exception) { null }
            synchronized(cache) { cache[k] = System.currentTimeMillis() to c }
            main.post { done(c) }
        }
    }

    private fun parse(o: JSONObject): Community {
        val rs = o.optJSONArray("topReasons") ?: JSONArray()
        val reasons = List(rs.length()) { rs.getJSONObject(it).let { r -> r.optString("reason") to r.optInt("count") } }
        val last = o.optString("lastReported").let { s ->
            try { java.time.Instant.parse(s).toEpochMilli() } catch (e: Exception) { 0L }
        }
        return Community(o.optInt("reports"), o.optInt("distinctReporters"), reasons, last, o.optString("verdict", "none"))
    }

    /** A random id made on this phone once. It names no person and no phone number. */
    fun deviceId(ctx: Context): String {
        val p = ctx.getSharedPreferences("kavach", Context.MODE_PRIVATE)
        return p.getString("deviceId", null) ?: UUID.randomUUID().toString().also { p.edit().putString("deviceId", it).apply() }
    }

    private fun queueFile(ctx: Context) = File(ctx.filesDir, "community-queue.json")

    /**
     * Shares a report with other users: queued on the phone first, then sent. Returns true when it
     * was sent now, false when it waits for the internet (sent at the next app start or report).
     */
    fun share(ctx: Context, raw: String, category: String, note: String, lang: String, done: (Boolean) -> Unit) {
        if (!serverOn() || is1600(raw) || is140(raw)) { done(false); return }
        val item = JSONObject().put("number", key(raw)).put("reason", category).put("note", cleanNote(note))
            .put("language", lang).put("deviceId", deviceId(ctx))
        synchronized(this) {
            val q = try { JSONArray(queueFile(ctx).readText()) } catch (e: Exception) { JSONArray() }
            q.put(item); queueFile(ctx).writeText(q.toString())
        }
        flush(ctx, done)
    }

    /** Sends any queued reports. Safe to call often. */
    fun flush(ctx: Context, done: ((Boolean) -> Unit)? = null) {
        if (!serverOn()) { done?.invoke(false); return }
        val app = ctx.applicationContext
        io.execute {
            var allSent = true
            val q = synchronized(this) { try { JSONArray(queueFile(app).readText()) } catch (e: Exception) { JSONArray() } }
            val left = JSONArray()
            for (i in 0 until q.length()) {
                val item = q.getJSONObject(i)
                val ok = try { http("POST", "api/report", item) != null } catch (e: Exception) { false }
                if (!ok) { left.put(item); allSent = false }
            }
            synchronized(this) { queueFile(app).writeText(left.toString()) }
            synchronized(cache) { cache.clear() }
            main.post { done?.invoke(allSent && q.length() > 0) }
        }
    }

    /** Keeps a note short and drops anything that looks like an OTP, PIN, card or account number. */
    fun cleanNote(note: String): String = note.replace(Regex("\\d[\\d\\s-]{3,}\\d"), "…").take(140).trim()

    private fun http(method: String, path: String, body: JSONObject?): JSONObject? {
        val base = BuildConfig.SPAM_API.trimEnd('/') + "/"
        val c = URL(base + path).openConnection() as HttpURLConnection
        try {
            c.requestMethod = method
            c.connectTimeout = 4000; c.readTimeout = 5000
            c.setRequestProperty("Accept", "application/json")
            if (body != null) {
                c.doOutput = true
                c.setRequestProperty("Content-Type", "application/json")
                c.outputStream.use { it.write(body.toString().toByteArray()) }
            }
            val code = c.responseCode
            if (code !in 200..299) return null
            val txt = c.inputStream.bufferedReader().use { it.readText() }
            return if (txt.isBlank()) JSONObject() else JSONObject(txt)
        } finally { c.disconnect() }
    }
}
