package app.awaazkavach.companion

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.provider.CallLog
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.text.format.DateUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * Kavach's phone app: Keypad, Recent, Contacts and the Kavach tab (the web app inside the app),
 * with Settings in the top bar. Opens on the keypad, and handles "dial this number" from other
 * apps (needed to be the default phone app). If Kavach is not yet the phone app, a card on top
 * says so and offers it.
 */
class MainActivity : Activity() {
    private val lang get() = Prefs.lang(this)
    private var tab = TAB_KEYPAD
    private var number = StringBuilder()
    private var search = ""
    private lateinit var content: FrameLayout
    private lateinit var tabs: LinearLayout
    private var web: KavachWeb? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = K.BLUE_DARK
        Notifier.ensureChannels(this)
        Store.purgeOld(this)
        readIntent(intent)
        build()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readIntent(intent)
        build()
    }

    override fun onResume() {
        super.onResume()
        if (tab != TAB_KAVACH) build()
    }

    override fun onDestroy() { web?.destroy(); super.onDestroy() }

    @Deprecated("Back without AndroidX")
    override fun onBackPressed() {
        val w = web
        if (tab == TAB_KAVACH && w != null && w.view.canGoBack()) w.view.goBack() else @Suppress("DEPRECATION") super.onBackPressed()
    }

    private fun readIntent(i: Intent?) {
        i ?: return
        // "Dial this number" from other apps and from links in the web app.
        val dial = i.getStringExtra(EXTRA_DIAL) ?: if (i.action == Intent.ACTION_DIAL || i.action == Intent.ACTION_VIEW) i.data?.schemeSpecificPart else null
        if (!dial.isNullOrBlank()) { number = StringBuilder(dial.filter { it.isDigit() || it in "+*#" }); tab = TAB_KEYPAD }
        i.getStringExtra(EXTRA_TAB)?.let { tab = it }
    }

    // ---------- frame: top bar, content, bottom tabs ----------

    private fun build() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(K.BG) }

        val bar = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(K.BLUE_DARK)
            setPadding(dp(16), dp(12), dp(8), dp(12))
        }
        bar.addView(ImageView(this).apply { setImageResource(R.drawable.ic_launcher) }, LinearLayout.LayoutParams(dp(36), dp(36)))
        bar.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
            addView(text("Awaaz Kavach", 20f, K.WHITE, bold = true))
            addView(text(if (PhoneData.isDefaultDialer(this@MainActivity)) Copy.phoneAppOn[lang] else Copy.tagline[lang], 13f, 0xFFDBE7FF.toInt()).apply { maxLines = 1 })
        }, lp(0, -2, weight = 1f))
        bar.addView(roundIcon(R.drawable.ic_report, Copy.reports[lang]) { startActivity(Intent(this, ReportsActivity::class.java)) })
        bar.addView(roundIcon(R.drawable.ic_settings, Copy.settings[lang]) { startActivity(Intent(this, SettingsActivity::class.java)) })
        root.addView(bar)

        content = FrameLayout(this)
        root.addView(content, lp(h = 0, weight = 1f))

        tabs = LinearLayout(this).apply {
            setBackgroundColor(K.WHITE); elevation = dpf(8f)
            setPadding(0, dp(6), 0, dp(6))
        }
        for ((id, icon, label) in listOf(
            Triple(TAB_KEYPAD, R.drawable.ic_dialpad, Copy.tabKeypad[lang]),
            Triple(TAB_RECENT, R.drawable.ic_history, Copy.tabRecent[lang]),
            Triple(TAB_CONTACTS, R.drawable.ic_person, Copy.tabContacts[lang]),
            Triple(TAB_KAVACH, R.drawable.ic_shield, Copy.tabKavach[lang]),
        )) tabs.addView(tabButton(id, icon, label), lp(0, -2, weight = 1f))
        root.addView(tabs)

        setContentView(root)
        showTab()
    }

    private fun roundIcon(res: Int, label: String, onClick: () -> Unit) = FrameLayout(this).apply {
        contentDescription = label; isClickable = true; isFocusable = true
        background = android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, oval(K.WHITE))
        setOnClickListener { onClick() }
        addView(icon(res, K.WHITE, 26), FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER))
        layoutParams = LinearLayout.LayoutParams(dp(52), dp(52))
    }

    private fun tabButton(id: String, iconRes: Int, label: String): View {
        val on = id == tab
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            isClickable = true; isFocusable = true
            contentDescription = label + if (on) ", ${Copy.selected[lang]}" else ""
            minimumHeight = dp(64)
            setOnClickListener { tab = id; build() }
            val pillBg = FrameLayout(context).apply {
                background = if (on) rounded(K.BLUE_100, dpf(16f)) else null
                addView(icon(iconRes, if (on) K.BLUE_DARK else K.INK_2, 26), FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER))
            }
            addView(pillBg, LinearLayout.LayoutParams(dp(64), dp(32)))
            addView(text(label, 14f, if (on) K.BLUE_DARK else K.INK_2, bold = on).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO })
        }
    }

    private fun showTab() {
        content.removeAllViews()
        when (tab) {
            TAB_RECENT -> content.addView(recentView())
            TAB_CONTACTS -> content.addView(contactsView())
            TAB_KAVACH -> content.addView(kavachView())
            else -> content.addView(keypadView())
        }
    }

    /** A card on top while Kavach is not the phone app yet. */
    private fun setupCard(): View? {
        if (PhoneData.isDefaultDialer(this)) return null
        return card(K.BLUE_50, K.BLUE_100).apply {
            addView(text("🛡  " + Copy.phoneAppOff[lang], 19f, K.BLUE_DARK, bold = true))
            addView(text(Copy.whyPhoneApp[lang], 16f, K.INK), lp(top = dp(4)))
            addView(pill(Copy.makePhoneApp[lang], Pill.PRIMARY) { startActivity(Intent(this@MainActivity, SettingsActivity::class.java).putExtra(SettingsActivity.EXTRA_ASK_ROLE, true)) }, lp(top = dp(10)))
        }
    }

    // ---------- Keypad ----------

    private lateinit var numberView: TextView

    private fun keypadView(): View {
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(dp(16), dp(12), dp(16), dp(12)) }
        setupCard()?.let { col.addView(it, lp()) }

        numberView = text("", 38f, K.INK, bold = true, center = true).apply {
            maxLines = 1; setAutoSizeTextTypeUniformWithConfiguration(20, 40, 1, TypedValue.COMPLEX_UNIT_SP)
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        col.addView(numberView, lp(h = dp(64), top = dp(10)))
        val nameHint = text("", 18f, K.INK_2, center = true)
        col.addView(nameHint)
        fun update() {
            numberView.text = number.toString()
            numberView.contentDescription = number.toString().toCharArray().joinToString(" ")
            val s = number.toString()
            nameHint.text = when {
                s.length >= 3 && PhoneData.isEmergency(this, s) -> Copy.emergencyNote[lang]
                s.length >= 6 -> PhoneData.nameFor(this, s) ?: ""
                else -> ""
            }
        }
        update()

        val grid = GridLayout(this).apply { columnCount = 3 }
        val letters = mapOf('2' to "ABC", '3' to "DEF", '4' to "GHI", '5' to "JKL", '6' to "MNO", '7' to "PQRS", '8' to "TUV", '9' to "WXYZ", '0' to "+")
        for (k in listOf('1', '2', '3', '4', '5', '6', '7', '8', '9', '*', '0', '#')) {
            val key = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                background = android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(K.BLUE_100), oval(K.WHITE), null)
                elevation = dpf(1.5f)
                isClickable = true; isFocusable = true
                contentDescription = k.toString()
                addView(text(k.toString(), 32f, K.INK, bold = true, center = true).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO })
                letters[k]?.let { addView(text(it, 11f, K.INK_2, center = true).apply { letterSpacing = 0.15f; importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO }) }
                setOnClickListener { if (number.length < 20) number.append(k); update() }
                if (k == '0') setOnLongClickListener { number.append('+'); update(); true }
            }
            grid.addView(key, GridLayout.LayoutParams().apply { width = dp(84); height = dp(84); setMargins(dp(10), dp(8), dp(10), dp(8)) })
        }
        col.addView(grid, lp(w = -2, top = dp(8)))

        val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        row.addView(View(this), LinearLayout.LayoutParams(dp(72), 1))
        row.addView(roundAction(R.drawable.ic_call, Copy.call[lang], K.GREEN_CALL, size = 80, labelColor = K.INK) {
            if (number.isNotEmpty()) PhoneData.placeCall(this, number.toString())
        }, LinearLayout.LayoutParams(-2, -2).apply { setMargins(dp(16), 0, dp(16), 0) })
        row.addView(FrameLayout(this).apply {
            contentDescription = "⌫"; isClickable = true; isFocusable = true
            setOnClickListener { if (number.isNotEmpty()) number.deleteCharAt(number.length - 1); update() }
            setOnLongClickListener { number.clear(); update(); true }
            addView(icon(R.drawable.ic_backspace, K.INK_2, 30), FrameLayout.LayoutParams(dp(30), dp(30), Gravity.CENTER))
        }, LinearLayout.LayoutParams(dp(72), dp(72)))
        col.addView(row, lp(w = -2, top = dp(6)))
        return ScrollView(this).apply { addView(col) }
    }

    // ---------- Recent ----------

    private fun recentView(): View {
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(12), dp(12), dp(24)) }
        setupCard()?.let { col.addView(it, lp()) }
        if (!PhoneData.granted(this, Manifest.permission.READ_CALL_LOG)) {
            col.addView(text(Copy.needCallLog[lang], 19f, K.INK_2, center = true), lp(top = dp(24)))
            col.addView(pill(Copy.allow[lang], Pill.PRIMARY) { requestPermissions(arrayOf(Manifest.permission.READ_CALL_LOG, Manifest.permission.CALL_PHONE), 3) }, lp(top = dp(12)))
            return ScrollView(this).apply { addView(col) }
        }
        val calls = PhoneData.recents(this)
        if (calls.isEmpty()) col.addView(text(Copy.noRecent[lang], 20f, K.INK_2, center = true), lp(top = dp(32)))
        for (c in calls) {
            val name = c.name ?: PhoneData.nameFor(this, c.number)
            val (typeLabel, typeColor) = when (c.type) {
                CallLog.Calls.MISSED_TYPE, CallLog.Calls.REJECTED_TYPE -> Copy.missed[lang] to K.RED
                CallLog.Calls.OUTGOING_TYPE -> Copy.outgoingType[lang] to K.INK_2
                else -> Copy.incomingType[lang] to K.INK_2
            }
            val sub = typeLabel + " · " + DateUtils.getRelativeTimeSpanString(c.date, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS)
            col.addView(personRow(name, c.number, sub, typeColor), lp(top = dp(8)))
        }
        return ScrollView(this).apply { addView(col) }
    }

    // ---------- Contacts ----------

    private fun contactsView(): View {
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(12), dp(12), dp(24)) }
        if (!PhoneData.granted(this, Manifest.permission.READ_CONTACTS)) {
            col.addView(text(Copy.needContacts[lang], 19f, K.INK_2, center = true), lp(top = dp(24)))
            col.addView(pill(Copy.allow[lang], Pill.PRIMARY) { requestPermissions(arrayOf(Manifest.permission.READ_CONTACTS), 2) }, lp(top = dp(12)))
            return col
        }
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val field = EditText(this).apply {
            hint = Copy.search[lang]; setText(search); textSize = 20f; inputType = InputType.TYPE_CLASS_TEXT
            background = rounded(K.WHITE, dpf(28f), dp(1), K.LINE); setPadding(dp(20), dp(14), dp(20), dp(14))
            contentDescription = Copy.search[lang]
        }
        fun fill() {
            list.removeAllViews()
            val found = PhoneData.contacts(this, search)
            if (found.isEmpty()) list.addView(text(Copy.noContacts[lang], 19f, K.INK_2, center = true), lp(top = dp(24)))
            for (c in found) list.addView(personRow(c.name, c.number, prettyNumber(c.number), K.INK_2), lp(top = dp(8)))
        }
        field.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) { }
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) { }
            override fun afterTextChanged(s: Editable?) { search = s?.toString().orEmpty(); fill() }
        })
        col.addView(field)
        col.addView(list, lp(top = dp(4)))
        fill()
        return ScrollView(this).apply { addView(col) }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 9 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) { web?.destroy(); web = null }
        build()
    }

    /** One row: avatar, name (or "Unknown"), detail line, and a big green call button. */
    private fun personRow(name: String?, number: String, sub: String, subColor: Int): View {
        val row = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(K.WHITE, dpf(18f), dp(1), K.LINE)
            setPadding(dp(12), dp(10), dp(10), dp(10))
        }
        row.addView(avatar(name, 52, if (name == null) K.RED_BG else K.BLUE_100, if (name == null) K.RED else K.BLUE_DARK), LinearLayout.LayoutParams(dp(52), dp(52)))
        val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, dp(8), 0) }
        texts.addView(text(name ?: prettyNumber(number).ifEmpty { Copy.hidden[lang] }, 20f, K.INK, bold = true).apply { maxLines = 1 })
        if (name == null) texts.addView(text("⚠ " + Copy.unknown[lang], 15f, K.RED, bold = true))
        texts.addView(text(sub, 15f, subColor).apply { maxLines = 1 })
        row.addView(texts, lp(0, -2, weight = 1f))
        row.addView(FrameLayout(this).apply {
            background = oval(K.GREEN_CALL); isClickable = true; isFocusable = true
            contentDescription = Copy.call[lang] + " " + (name ?: number)
            setOnClickListener { PhoneData.placeCall(this@MainActivity, number) }
            addView(icon(R.drawable.ic_call, K.WHITE, 26), FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER))
        }, LinearLayout.LayoutParams(dp(56), dp(56)))
        return row
    }

    // ---------- Kavach (the web app inside the app) ----------

    private fun kavachView(): View {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(dp(24), dp(24), dp(24), dp(24)) }
            col.addView(OrbView(this).apply { mood = OrbView.Mood.LISTENING }, lp(dp(180), dp(180)))
            col.addView(text(Copy.micForKavach[lang], 21f, K.INK, center = true), lp(top = dp(16)))
            col.addView(pill(Copy.allow[lang], Pill.PRIMARY) { requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 9) }, lp(top = dp(16)))
            return col
        }
        val w = web ?: KavachWeb(this).also { it.setUp(); it.load(); web = it }
        (w.view.parent as? android.view.ViewGroup)?.removeView(w.view)
        val frame = FrameLayout(this)
        frame.addView(w.view, FrameLayout.LayoutParams(-1, -1))
        w.onOfflineError = {
            frame.addView(card(K.AMBER_BG, K.AMBER_MARK).apply {
                addView(text(Copy.offline[lang], 18f, K.INK))
                addView(pill(Copy.retry[lang], Pill.PRIMARY) { w.load(); frame.removeView(this) }, lp(top = dp(10)))
            }, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply { setMargins(dp(12), dp(12), dp(12), dp(12)) })
        }
        return frame
    }

    companion object {
        const val EXTRA_TAB = "tab"
        const val EXTRA_DIAL = "dial"
        const val TAB_KEYPAD = "keypad"
        const val TAB_RECENT = "recent"
        const val TAB_CONTACTS = "contacts"
        const val TAB_KAVACH = "kavach"
    }
}
