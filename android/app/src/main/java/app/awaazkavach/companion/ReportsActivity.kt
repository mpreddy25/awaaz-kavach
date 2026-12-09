package app.awaazkavach.companion

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import java.text.DateFormat
import java.util.Date

/** The reports saved on this phone: each with what was heard, share, the 1930 steps, and delete. */
class ReportsActivity : Activity() {
    private val lang get() = Prefs.lang(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = K.BLUE_DARK
    }

    override fun onResume() { super.onResume(); render() }

    private fun render() {
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(24), dp(16), dp(40)); setBackgroundColor(K.BG) }
        col.addView(heading(Copy.reports[lang], 30f))
        val all = Store.reports(this)
        if (all.isEmpty()) col.addView(text(Copy.noReports[lang], 20f, K.INK_2, center = true), lp(top = dp(40)))
        val rules = Kavach.rules(this)
        for (r in all) {
            val scam = r.verdict == "SCAM"
            col.addView(card(if (scam) K.RED_BG else K.WHITE, if (scam) 0xFFF4B4AE.toInt() else K.LINE).apply {
                addView(text(r.name ?: prettyNumber(r.number).ifEmpty { Copy.hidden[lang] }, 22f, K.INK, bold = true))
                addView(text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(r.at)) +
                    if (r.seconds > 0) " · ${formatDuration(r.seconds)}" else "", 15f, K.INK_2))
                if (scam && r.rule.isNotBlank()) addView(text("⚠ " + rules.why(r.rule, lang), 18f, K.RED, bold = true), lp(top = dp(6)))
                if (r.transcript.isNotBlank()) addView(text("“" + r.transcript.trim().takeLast(240) + "”", 16f, K.INK), lp(top = dp(6)))
                val row = LinearLayout(context).apply { weightSum = 3f }
                row.addView(pill(Copy.share[lang]) { share(r) }, lp(0, -2, weight = 1f).apply { marginEnd = dp(4) })
                row.addView(pill("1930", Pill.DANGER) { PhoneData.placeCall(this@ReportsActivity, "1930") }, lp(0, -2, weight = 1f).apply { marginEnd = dp(4) })
                row.addView(pill(Copy.delete[lang]) { Store.delete(this@ReportsActivity, r.id); render() }, lp(0, -2, weight = 1f))
                addView(row, lp(top = dp(10)))
            }, lp(top = dp(12)))
        }
        setContentView(ScrollView(this).apply { addView(col); setBackgroundColor(K.BG) })
    }

    /** Share the complaint draft (for example to a son or daughter on WhatsApp). Only when tapped. */
    private fun share(r: Store.Report) = CallManager.safe("share") {
        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, Store.draftText(this, r)), Copy.share[lang]))
    }
}
