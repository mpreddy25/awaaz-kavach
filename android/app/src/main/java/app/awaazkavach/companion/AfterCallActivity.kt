package app.awaazkavach.companion

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast

/**
 * After an answered call from an unknown number (or one Kavach listened to): "Was this call
 * suspicious?" and one-tap Report with two choices. "Save in Awaaz Kavach" (on by default) keeps
 * the report on this phone only. "1930" then offers to call the cyber helpline or open
 * cybercrime.gov.in with the complaint details copied, ready to paste. Nothing is filed for the
 * elder and nothing is sent anywhere without their tap.
 */
class AfterCallActivity : KavachActivity() {
    private val lang get() = Prefs.lang(this)
    private var saved: Store.Report? = null
    private var keptHere = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Notifier.cancelAfter(this)
        render()
    }

    // One report screen at a time: a newer report replaces the one on screen.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent); saved = null; keptHere = false
        Notifier.cancelAfter(this)
        render()
    }

    // A new call always wins: this screen steps aside for the call screen, and the report waits in
    // a notification ("Was that call suspicious?") so nothing typed here is forced on the elder.
    private val onCalls: () -> Unit = {
        val live = CallManager.calls.any { it.call.st != android.telecom.Call.STATE_DISCONNECTED && it.call.st != android.telecom.Call.STATE_DISCONNECTING }
        if (live && !isFinishing) {
            if (saved == null && AfterCall.pending != null) AfterCall.remind(this)
            KavachInCallService.showCallScreen(this, ringing = CallManager.primary()?.call?.st == android.telecom.Call.STATE_RINGING)
            finish()
        }
    }

    override fun onStart() { super.onStart(); CallManager.addListener(onCalls); onCalls() }
    override fun onStop() { CallManager.removeListener(onCalls); super.onStop() }

    private fun report(): Store.Report {
        val demo = intent.getBooleanExtra(EXTRA_DEMO, false)
        // From a number's card ("Report"), or after a WhatsApp call: the number (and what Listen heard).
        intent.getStringExtra(EXTRA_NUMBER)?.let { n ->
            val now = System.currentTimeMillis()
            val heard = intent.getStringExtra(EXTRA_HEARD).orEmpty()
            val j = heard.takeIf { it.isNotBlank() }?.let { Kavach.rules(this).judge(it) }
            return Store.Report(id = now, number = n, name = intent.getStringExtra(EXTRA_NAME), at = now, seconds = 0,
                verdict = j?.verdict?.code ?: "BE_CAREFUL", rule = j?.rule.orEmpty(), transcript = heard, to1930 = false)
        }
        val info = AfterCall.pending
        val heard = intent.getStringExtra(EXTRA_HEARD).orEmpty()
        val start = intent.getLongExtra(EXTRA_CALL_START, info?.addedAt ?: 0L)
        val transcript = heard.ifBlank { if (start > 0) Store.transcript(this, start) else "" }
        val judged = transcript.takeIf { it.isNotBlank() }?.let { Kavach.rules(this).judge(it) }
        val rule = intent.getStringExtra(EXTRA_RULE).orEmpty().ifBlank { judged?.rule.orEmpty() }
        val verdict = if (rule.isNotBlank() && Kavach.rules(this).rules.any { it.id == rule && it.strength == "hard" }) "SCAM" else judged?.verdict?.code ?: "BE_CAREFUL"
        val ended = System.currentTimeMillis()
        val secs = if (info != null && info.answeredAt > 0) (ended - info.answeredAt) / 1000 else 0
        return Store.Report(
            id = ended, number = if (demo) "+91 80000 12345" else info?.number.orEmpty(), name = info?.name,
            at = info?.addedAt ?: ended, seconds = secs, verdict = verdict, rule = rule, transcript = transcript, to1930 = false)
    }

    private fun render() {
        val r = saved ?: report()
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(32))
        }
        if (!intent.hasExtra(EXTRA_NUMBER)) col.addView(text(Copy.ended[lang], 18f, K.INK_2, bold = true))
        col.addView(heading(r.name ?: prettyNumber(r.number).ifEmpty { Copy.hidden[lang] }, 30f), lp(top = dp(4)))
        if (r.seconds > 0) col.addView(text("${Copy.duration[lang]}: ${formatDuration(r.seconds)}", 18f, K.INK_2))

        if (r.verdict == "SCAM" && r.rule.isNotBlank()) {
            val rules = Kavach.rules(this)
            col.addView(card(K.RED_BG, 0xFFF4B4AE.toInt()).apply {
                addView(text("⚠ " + rules.headline(ScamRules.Verdict.SCAM, lang), 24f, K.RED, bold = true))
                addView(text(rules.reason(r.rule, lang), 19f, K.INK), lp(top = dp(6)))
            }, lp(top = dp(18)))
        }
        if (r.transcript.isNotBlank()) {
            col.addView(card().apply {
                addView(text(Copy.heard[lang], 16f, K.INK_2, bold = true))
                addView(text(r.transcript.trim().takeLast(600), 17f, K.INK), lp(top = dp(4)))
            }, lp(top = dp(12)))
        }

        if (saved == null) {
            col.addView(heading(Copy.wasSuspicious[lang], 26f), lp(top = dp(24)))
            val box = card()
            box.addView(text(Copy.reportTitle[lang], 18f, K.INK_2, bold = true))
            val kavach = CheckBox(this).apply { text = Copy.reportKavach[lang]; textSize = 20f; isChecked = true; setTextColor(K.INK); minHeight = dp(56) }
            val helpline = CheckBox(this).apply { text = Copy.report1930[lang]; textSize = 20f; isChecked = r.verdict == "SCAM"; setTextColor(K.INK); minHeight = dp(56) }
            box.addView(kavach, lp(top = dp(6)))
            box.addView(helpline)
            // Optional: warn other users through the community server (only when it is set up).
            var category = if (r.rule.isNotBlank()) Shield.categoryForRule(r.rule) else "other"
            val community = CheckBox(this).apply { text = Copy.shareConsent[lang]; textSize = 18f; isChecked = false; setTextColor(K.INK); minHeight = dp(56) }
            val canShare = Shield.serverOn() && r.number.isNotBlank() && !Shield.is1600(r.number) && !Shield.is140(r.number)
            if (canShare) {
                box.addView(community)
                box.addView(text(Copy.whatKindCall[lang], 16f, K.INK_2, bold = true), lp(top = dp(6)))
                val chips = android.widget.HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
                val row = LinearLayout(this)
                fun paint() { for (i in 0 until row.childCount) (row.getChildAt(i) as android.widget.Button).let { b ->
                    val on = b.tag == category
                    b.background = rounded(if (on) K.BLUE else K.WHITE, dpf(22f), dp(2), K.BLUE); b.setTextColor(if (on) K.WHITE else K.BLUE_DARK)
                    b.contentDescription = b.text.toString() + if (on) ", " + Copy.selected[lang] else "" } }
                for (c in Shield.categories) row.addView(android.widget.Button(this).apply {
                    tag = c; text = Shield.categoryLabel(c)[lang]; isAllCaps = false; textSize = 16f; stateListAnimator = null
                    setPadding(dp(14), 0, dp(14), 0); minHeight = dp(48)
                    setOnClickListener { category = c; community.isChecked = true; paint() }
                }, LinearLayout.LayoutParams(-2, dp(48)).apply { marginEnd = dp(8) })
                paint()
                chips.addView(row)
                box.addView(chips, lp(top = dp(4)))
            }
            box.addView(pill("🛡  " + Copy.reportButton[lang], Pill.PRIMARY) {
                if (canShare && community.isChecked) Shield.share(this, r.number, category, "", lang) { sent ->
                    Toast.makeText(this, if (sent) Copy.sentToCommunity[lang] else Copy.queuedForCommunity[lang], Toast.LENGTH_SHORT).show()
                }
                submit(r, kavach.isChecked, helpline.isChecked)
            }, lp(top = dp(12)))
            col.addView(box, lp(top = dp(10)))
            col.addView(pill(Copy.notSuspicious[lang]) { finishToHome() }, lp(top = dp(12)))
            col.addView(pill("🎙  " + Copy.tellWhatHappened[lang]) { openCheck() }, lp(top = dp(10)))
        } else {
            if (keptHere) col.addView(text(Copy.reportSaved[lang], 20f, K.GREEN, bold = true), lp(top = dp(20)))
            if (saved!!.to1930) {
                col.addView(pill("📞  " + Copy.call1930Now[lang], Pill.DANGER) { call1930() }, lp(top = dp(14)))
                col.addView(pill("🌐  " + Copy.fileOnline[lang], Pill.PRIMARY) { fileOnline(saved!!) }, lp(top = dp(10)))
            }
            col.addView(pill(Copy.done[lang]) { finishToHome() }, lp(top = dp(10)))
        }
        setContentView(screen(Copy.reportTitle[lang], col))
        col.reveal()
    }

    private fun submit(r: Store.Report, toKavach: Boolean, to1930: Boolean) {
        val rep = r.copy(to1930 = to1930)
        if (toKavach) Store.save(this, rep)
        keptHere = toKavach
        if (!toKavach && !to1930) { finishToHome(); return }
        saved = rep
        render()
        if (to1930) Toast.makeText(this, Copy.draftCopied[lang], Toast.LENGTH_LONG).also { copyDraft(rep) }.show()
    }

    private fun copyDraft(r: Store.Report) = CallManager.safe("clip") {
        getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Complaint draft", Store.draftText(this, r)))
    }

    private fun call1930() = CallManager.safe("1930") { PhoneData.placeCall(this, "1930") }

    private fun fileOnline(r: Store.Report) = CallManager.safe("web") {
        copyDraft(r)
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://cybercrime.gov.in/")))
    }

    private fun openCheck() {
        startActivity(Intent(this, MainActivity::class.java).putExtra(MainActivity.EXTRA_TAB, MainActivity.TAB_KAVACH)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        AfterCall.pending = null
        finish()
    }

    private fun finishToHome() { AfterCall.pending = null; finish() }

    companion object {
        const val EXTRA_DEMO = "demo"
        const val EXTRA_HEARD = "heard"
        const val EXTRA_RULE = "rule"
        const val EXTRA_CALL_START = "start"
        const val EXTRA_NUMBER = "number"
        const val EXTRA_NAME = "name"
    }
}
