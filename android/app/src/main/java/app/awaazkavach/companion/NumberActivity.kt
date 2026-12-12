package app.awaazkavach.companion

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.provider.CallLog
import android.text.format.DateUtils
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.Toast

/**
 * One number's card, opened from Recent or Contacts: who it is, every warning sign Kavach knows
 * (blocked, reported by you, community reports, 1600/140 series, international), the actions
 * (Call, Message, Add or Edit contact, Block or Unblock, Report, Copy) and the calls with it.
 */
class NumberActivity : KavachActivity() {
    private val lang get() = Prefs.lang(this)
    private lateinit var number: String
    private var name: String? = null
    private var community: Shield.Community? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        number = intent.getStringExtra(EXTRA_NUMBER).orEmpty()
        name = intent.getStringExtra(EXTRA_NAME)
        if (number.isBlank()) { finish(); return }
    }

    override fun onResume() {
        super.onResume()
        name = PhoneData.nameFor(this, number) ?: name
        render()
        Shield.lookup(number) { c -> if (c != null && !isFinishing) { community = c; render() } }
    }

    private fun render() {
        val l = lang
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(dp(18), dp(18), dp(18), dp(32)) }

        val signs = Shield.signals(this, number).toMutableList()
        community?.let { c -> if (signs.none { it.kind == Shield.Kind.COMMUNITY }) Shield.communitySignal(c)?.let { signs.add(0, it) } }
        val danger = signs.any { it.level == Shield.Level.DANGER }

        col.addView(avatar(name, 96, if (danger) K.RED_BG else if (name == null) K.AMBER_BG else K.BLUE_100,
            if (danger) K.RED else if (name == null) K.AMBER else K.BLUE_DARK), LinearLayout.LayoutParams(dp(96), dp(96)))
        col.addView(text(name ?: prettyNumber(number), 28f, K.INK, bold = true, center = true).apply { isAccessibilityHeading = true }, lp(top = dp(10)))
        if (name != null) col.addView(text(prettyNumber(number), 19f, K.INK_2, center = true))
        else col.addView(text(Copy.unknown[l], 17f, K.AMBER, bold = true, center = true))
        if (community?.verdict == "likely_spam") col.addView(text("⛔ " + Copy.likelySpam[l], 20f, K.RED, bold = true, center = true), lp(top = dp(6)))

        for ((i, s) in signs.withIndex()) col.addView(signalBadge(s, l).also { it.reveal(i * 60L) }, lp(top = dp(8)))

        // Actions: big labelled tiles, three per row.
        val grid = GridLayout(this).apply { columnCount = 3 }
        fun tile(v: View) = grid.addView(v, GridLayout.LayoutParams().apply {
            width = 0; columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f); setMargins(dp(4), dp(4), dp(4), dp(4))
        })
        tile(chipAction(R.drawable.ic_call, Copy.call[l], K.WHITE, K.GREEN_CALL) { PhoneData.placeCall(this, number) })
        tile(chipAction(R.drawable.ic_message, Copy.message[l]) { PhoneData.sms(this, number) })
        val saved = PhoneData.contactFor(this, number)
        if (saved != null) tile(chipAction(R.drawable.ic_edit, Copy.editContact[l]) { CallManager.safe("edit") { startActivity(PhoneData.editContactIntent(saved)) } })
        else tile(chipAction(R.drawable.ic_person_add, Copy.addContact[l]) { CallManager.safe("add") { startActivity(PhoneData.newContactIntent(number)) } })
        val blocked = Shield.isBlocked(this, number)
        if (blocked) tile(chipAction(R.drawable.ic_block, Copy.unblock[l], K.GREEN, K.GREEN_BG) { Shield.unblock(this, number); toast(Copy.unblockDone[l]); render() })
        else tile(chipAction(R.drawable.ic_block, Copy.block[l], K.RED, K.RED_BG) { askBlock() })
        tile(chipAction(R.drawable.ic_report, Copy.reportNumber[l], K.RED, K.RED_BG) {
            startActivity(Intent(this, AfterCallActivity::class.java).putExtra(AfterCallActivity.EXTRA_NUMBER, number).putExtra(AfterCallActivity.EXTRA_NAME, name))
        })
        tile(chipAction(R.drawable.ic_copy, Copy.copyNumber[l]) {
            getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Number", number)); toast(Copy.copied[l])
        })
        col.addView(grid, lp(top = dp(16)))

        // Calls with this number
        col.addView(heading(Copy.callHistory[l], 21f).apply { gravity = Gravity.START }, lp(top = dp(22)))
        val history = PhoneData.history(this, number)
        if (history.isEmpty()) col.addView(text(Copy.noHistory[l], 17f, K.INK_2), lp(top = dp(6)))
        val list = card().apply { setPadding(dp(16), dp(6), dp(16), dp(6)) }
        for (c in history) {
            val (label, color) = when (c.type) {
                CallLog.Calls.MISSED_TYPE, CallLog.Calls.REJECTED_TYPE -> Copy.missed[l] to K.RED
                CallLog.Calls.BLOCKED_TYPE -> Copy.block[l] to K.RED
                CallLog.Calls.OUTGOING_TYPE -> Copy.outgoingType[l] to K.INK_2
                else -> Copy.incomingType[l] to K.INK_2
            }
            list.addView(LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(10), 0, dp(10))
                addView(text(label, 17f, color, bold = true), lp(0, -2, weight = 1f))
                addView(text(DateUtils.formatDateTime(this@NumberActivity, c.date, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_MONTH) +
                    if (c.seconds > 0) "  ·  " + formatDuration(c.seconds) else "", 16f, K.INK_2))
            })
        }
        if (history.isNotEmpty()) col.addView(list, lp(top = dp(8)))

        setContentView(screen(name ?: prettyNumber(number), col))
    }

    private fun askBlock() {
        val (ok, why) = Shield.canBlock(this, number)
        if (!ok) { AlertDialog.Builder(this).setMessage((why ?: Copy.unknown)[lang]).setPositiveButton("OK", null).show(); return }
        AlertDialog.Builder(this).setMessage(Copy.blockConfirm[lang])
            .setPositiveButton(Copy.block[lang]) { _, _ -> if (Shield.block(this, number)) toast(Copy.blockDone[lang]); render() }
            .setNegativeButton(Copy.back[lang], null).show()
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    companion object {
        const val EXTRA_NUMBER = "number"
        const val EXTRA_NAME = "name"
    }
}
