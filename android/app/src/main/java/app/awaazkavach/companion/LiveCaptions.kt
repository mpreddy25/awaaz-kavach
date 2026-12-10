package app.awaazkavach.companion

import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Reads the phone's own Live Caption box during a call (helper edition only).
 *
 * Android never gives an app the call audio, but Google's Live Caption (Android System
 * Intelligence) does caption calls on some phones, the owner's Redmi included, and shows the
 * caller's words in its caption box. The call helper reads only that box's lines and hands each
 * new line to the call screen, which judges it like a Listen phrase. Nothing is stored or sent.
 */
object LiveCaptions {
    const val PACKAGE = "com.google.android.as"
    private const val TEXT_ID = "$PACKAGE:id/captions_text"

    /**
     * The call screen sets this while a call is open; called on the main thread with each new line.
     * Live Caption grows a line in place ("Tell me" -> "Tell me the OTP."), so `grows` is true when
     * the line replaces the previous one rather than adding to it.
     */
    @Volatile var listener: ((line: String, grows: Boolean) -> Unit)? = null
    @Volatile var lastLineAt = 0L
        private set

    private val seen = LinkedHashSet<String>()
    private var last: String? = null
    private val main by lazy { Handler(Looper.getMainLooper()) }

    fun reset() = synchronized(seen) { seen.clear(); last = null }

    /** True when `line` is `previous` grown by Live Caption, not a new sentence. Pure, for tests. */
    internal fun grows(previous: String?, line: String): Boolean {
        val stem = previous?.trimEnd('.', '?', '!', '…', ' ')?.lowercase() ?: return false
        return stem.isNotEmpty() && line.lowercase().startsWith(stem)
    }

    /** Lines from Live Caption's own status messages, such as "[Call started. ...]". */
    internal fun isStatusLine(s: String) = s.isBlank() || s == "…" || s == "..." || (s.startsWith("[") && s.endsWith("]"))

    /** Returns the lines not seen before, in screen order. Pure, for tests. */
    internal fun newLines(lines: List<String>, seenSoFar: MutableSet<String>): List<String> =
        lines.map { it.trim() }.filter { !isStatusLine(it) && seenSoFar.add(it) }

    /** Called by the helper for each Live Caption window event. */
    fun read(roots: List<AccessibilityNodeInfo>) {
        val lines = roots.flatMap { r -> r.findAccessibilityNodeInfosByViewId(TEXT_ID).mapNotNull { it.text?.toString() } }
        if (lines.isEmpty()) { android.util.Log.i(KavachHelperService.TAG, "live caption: no caption text yet"); return }
        val fresh = synchronized(seen) { newLines(lines, seen) }
        if (fresh.isEmpty()) return
        lastLineAt = System.currentTimeMillis()
        android.util.Log.i(KavachHelperService.TAG, "live caption: ${fresh.size} new line(s)")
        val out = synchronized(seen) { fresh.map { line -> (line to grows(last, line)).also { last = line } } }
        out.forEach { (line, g) -> main.post { listener?.invoke(line, g) } }
    }
}
