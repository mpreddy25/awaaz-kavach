package app.awaazkavach.companion

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Reports and Listen transcripts, kept only in the app's private storage on this phone
 * (nothing goes to a server; there is none). Transcripts are deleted after 24 hours unless a
 * saved report keeps them.
 */
object Store {
    private const val DAY_MS = 24 * 60 * 60 * 1000L

    data class Report(
        val id: Long, val number: String, val name: String?, val at: Long, val seconds: Long,
        val verdict: String, val rule: String, val transcript: String, val to1930: Boolean,
    ) {
        fun toJson() = JSONObject().put("id", id).put("number", number).put("name", name ?: "").put("at", at)
            .put("seconds", seconds).put("verdict", verdict).put("rule", rule).put("transcript", transcript).put("to1930", to1930)

        companion object {
            fun from(o: JSONObject) = Report(o.getLong("id"), o.optString("number"), o.optString("name").ifBlank { null },
                o.getLong("at"), o.optLong("seconds"), o.optString("verdict"), o.optString("rule"), o.optString("transcript"), o.optBoolean("to1930"))
        }
    }

    private fun reportsFile(ctx: Context) = File(ctx.filesDir, "reports.json")
    private fun transcriptsDir(ctx: Context) = File(ctx.filesDir, "transcripts").apply { mkdirs() }

    @Synchronized
    fun reports(ctx: Context): List<Report> = try {
        val a = JSONArray(reportsFile(ctx).readText())
        List(a.length()) { Report.from(a.getJSONObject(it)) }.sortedByDescending { it.at }
    } catch (e: Exception) { emptyList() }

    @Synchronized
    fun save(ctx: Context, r: Report) {
        val all = reports(ctx).filter { it.id != r.id } + r
        reportsFile(ctx).writeText(JSONArray(all.map { it.toJson() }).toString())
    }

    @Synchronized
    fun delete(ctx: Context, id: Long) {
        reportsFile(ctx).writeText(JSONArray(reports(ctx).filter { it.id != id }.map { it.toJson() }).toString())
    }

    /** Appends a line to the transcript of one call (file name = call start time). */
    fun appendTranscript(ctx: Context, callStart: Long, lang: String, line: String) = try {
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        File(transcriptsDir(ctx), "$callStart.txt").appendText("[$stamp $lang] $line\n")
    } catch (e: Exception) { }

    fun transcript(ctx: Context, callStart: Long): String = try {
        File(transcriptsDir(ctx), "$callStart.txt").readText()
    } catch (e: Exception) { "" }

    fun transcriptCount(ctx: Context) = transcriptsDir(ctx).listFiles()?.size ?: 0

    /** Deletes transcripts older than a day. A saved report keeps its own copy of the text. */
    fun purgeOld(ctx: Context) {
        val cutoff = System.currentTimeMillis() - DAY_MS
        transcriptsDir(ctx).listFiles()?.forEach { if (it.lastModified() < cutoff) it.delete() }
    }

    fun deleteAllTranscripts(ctx: Context) { transcriptsDir(ctx).listFiles()?.forEach { it.delete() } }

    fun draftText(ctx: Context, r: Report): String {
        val when_ = SimpleDateFormat("d MMM yyyy, h:mm a", Locale.ENGLISH).format(Date(r.at))
        return buildString {
            append("Suspected fraud call (draft from Awaaz Kavach)\n")
            append("Caller number: ${prettyNumber(r.number).ifEmpty { "hidden" }}\n")
            append("When: $when_\n")
            append("Duration: ${formatDuration(r.seconds)}\n")
            append("How contacted: Phone call\n")
            if (r.rule.isNotBlank() && r.verdict == "SCAM") append("Warning sign: ${Kavach.rules(ctx).why(r.rule, "en")}\n")
            if (r.transcript.isNotBlank()) append("What the caller said (as heard by the phone):\n${r.transcript.trim()}\n")
        }
    }
}

/** What happens when a call ends: the report screen, straight away or by a notification. */
object AfterCall {
    @Volatile var pending: CallManager.Info? = null
    @Volatile var listenedAt: Long = 0L   // the call (by start time) that Listen ran on

    fun onCallEnded(ctx: Context, info: CallManager.Info) {
        val listened = listenedAt == info.addedAt
        // Only calls that were answered and either unknown or listened to; saved contacts are left alone.
        if (info.answeredAt == 0L || info.emergency || !(info.unknown || listened)) return
        pending = info
        // The call screen, if open, moves to the report itself; this covers the case where it is not.
        remind(ctx)
    }

    /** The "Was that call suspicious?" notification, which opens the report later. */
    fun remind(ctx: Context) {
        val open = PendingIntent.getActivity(ctx, 40, Intent(ctx, AfterCallActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val lang = Prefs.lang(ctx)
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("after_call", Copy.channelAfter[lang], NotificationManager.IMPORTANCE_HIGH))
        nm.notify(Notifier.ID_AFTER, Notification.Builder(ctx, "after_call")
            .setSmallIcon(R.drawable.ic_notify).setColor(K.BLUE)
            .setContentTitle(Copy.wasSuspicious[lang]).setContentText(Copy.reportTitle[lang])
            .setContentIntent(open).setAutoCancel(true).setTimeoutAfter(6 * 60 * 60 * 1000L).build())
    }
}

/** One shared rules engine for the app, loaded once from assets. */
object Kavach {
    @Volatile private var engine: ScamRules? = null
    fun rules(ctx: Context): ScamRules = engine ?: synchronized(this) {
        engine ?: ScamRules(ctx.assets.open("rules.json").bufferedReader().readText()).also { engine = it }
    }
}
