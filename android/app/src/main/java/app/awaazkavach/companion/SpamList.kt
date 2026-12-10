package app.awaazkavach.companion

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

/**
 * A small copy of the community spam list, kept on the phone so a reported number is recognised
 * even with no internet. Each entry is about 30 bytes: a short hash of the number (never the
 * number itself), the main report type, how many people reported it, and the verdict.
 * Synced from the server's /api/spamlist at most twice a day, only changes since the last sync.
 */
object SpamList {

    data class Entry(val hash: String, val reason: String, val reporters: Int, val verdict: String)

    /** The list's hash of a number: the first 16 hex characters of SHA-256, same as the server. */
    fun hashOf(raw: String?): String {
        val k = PhoneNumbers.key(raw)
        val d = MessageDigest.getInstance("SHA-256").digest(("awaaz-kavach/spamlist/v1:" + k).toByteArray())
        return d.take(8).joinToString("") { "%02x".format(it) }
    }

    /**
     * Applies a server reply to the list: entries with verdict "none" are removed (reports
     * expired or withdrawn). Returns the server's "updated" mark for the next sync.
     */
    fun apply(into: MutableMap<String, Entry>, reply: JSONObject): String {
        val a = reply.optJSONArray("entries")
        if (a != null) for (i in 0 until a.length()) {
            val e = a.optJSONArray(i) ?: continue
            val entry = Entry(e.optString(0), e.optString(1, "other"), e.optInt(2), e.optString(3, "none"))
            if (entry.hash.length != 16) continue
            if (entry.verdict == "none") into.remove(entry.hash) else into[entry.hash] = entry
        }
        return reply.optString("updated", "")
    }

    fun encode(e: Entry) = "${e.hash}\t${e.reason}\t${e.reporters}\t${e.verdict}"
    fun decode(line: String): Entry? = line.split('\t').takeIf { it.size == 4 }?.let { p ->
        p[2].toIntOrNull()?.let { Entry(p[0], p[1], it, p[3]) }
    }

    // ---------- on the phone ----------

    private const val SYNC_EVERY_MS = 12 * 60 * 60 * 1000L
    private var loaded: MutableMap<String, Entry>? = null

    private fun file(ctx: Context) = File(ctx.filesDir, "spamlist.tsv")
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("kavach", Context.MODE_PRIVATE)

    @Synchronized
    private fun all(ctx: Context): MutableMap<String, Entry> = loaded ?: HashMap<String, Entry>().also { m ->
        try { file(ctx).forEachLine { l -> decode(l)?.let { m[it.hash] = it } } } catch (e: Exception) { }
        loaded = m
    }

    @Synchronized fun size(ctx: Context) = all(ctx).size
    fun lastSync(ctx: Context): Long = prefs(ctx).getLong("spamListAt", 0L)

    /** The entry for a number, or null. Instant, works offline. */
    @Synchronized fun find(ctx: Context, raw: String?): Entry? = if (raw.isNullOrBlank()) null else all(ctx)[hashOf(raw)]

    /** Called from Shield's network thread: saves the server's changes. */
    @Synchronized
    fun save(ctx: Context, reply: JSONObject) {
        val m = all(ctx)
        val mark = apply(m, reply)
        val tmp = File(ctx.filesDir, "spamlist.tmp")
        tmp.bufferedWriter().use { w -> m.values.forEach { w.write(encode(it)); w.newLine() } }
        tmp.renameTo(file(ctx))
        prefs(ctx).edit().putString("spamListMark", mark).putLong("spamListAt", System.currentTimeMillis()).apply()
    }

    fun mark(ctx: Context): String = prefs(ctx).getString("spamListMark", "") ?: ""
    fun due(ctx: Context) = System.currentTimeMillis() - lastSync(ctx) > SYNC_EVERY_MS
}
