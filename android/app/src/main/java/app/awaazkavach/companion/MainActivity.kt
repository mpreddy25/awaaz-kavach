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
class MainActivity : KavachActivity() {
    private val lang get() = Prefs.lang(this)
    private var tab = TAB_RECENT          // opens on Recent, like a phone app
    private var dialOpen = false          // the dial pad, opened from the round button at the bottom right
    private var number = StringBuilder()
    private var dialPeople: List<ContactSearch.Person>? = null   // contacts for search while dialling, loaded once per opening
    private var search = ""
    private lateinit var content: FrameLayout
    private lateinit var tabs: LinearLayout
    private var web: KavachWeb? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        edgeToEdge(lightBars = false)
        Notifier.ensureChannels(this)
        Shield.flush(this)
        Shield.syncList(this)
        Store.purgeOld(this)
        readIntent(intent)
        showScreen()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readIntent(intent)
        showScreen()
    }

    override fun onResume() {
        super.onResume()
        if (tab != TAB_KAVACH) showScreen()
    }

    override fun onDestroy() { web?.destroy(); super.onDestroy() }

    @Deprecated("Back without AndroidX")
    override fun onBackPressed() {
        val w = web
        when {
            dialOpen -> { dialOpen = false; build() }
            tab == TAB_KAVACH && w != null && w.view.canGoBack() -> w.view.goBack()
            else -> @Suppress("DEPRECATION") super.onBackPressed()
        }
    }

    private fun readIntent(i: Intent?) {
        i ?: return
        // "Dial this number" from other apps and from links in the web app; a plain "dial" opens the pad.
        val dialAction = i.action == Intent.ACTION_DIAL || i.action == Intent.ACTION_VIEW
        val dial = i.getStringExtra(EXTRA_DIAL) ?: if (dialAction) i.data?.schemeSpecificPart else null
        if (!dial.isNullOrBlank()) number = StringBuilder(dial.filter { it.isDigit() || it in "+*#" })
        if (!dial.isNullOrBlank() || dialAction) openDialPad()
        i.getStringExtra(EXTRA_TAB)?.let { t -> if (t == TAB_KEYPAD) openDialPad() else { tab = t; dialOpen = false } }
    }

    private fun openDialPad() {
        dialOpen = true
        if (tab == TAB_KAVACH) tab = TAB_RECENT
        dialPeople = null
    }

    // ---------- frame: top bar, content, bottom tabs ----------

    private fun build() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(K.BG) }

        val bar = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            background = android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(K.BLUE_DARK, 0xFF1546B0.toInt()))
            setPadding(dp(16), dp(10), dp(8), dp(10))
            elevation = dpf(4f)
        }
        bar.addView(ImageView(this).apply { setImageResource(R.drawable.ic_launcher) }, LinearLayout.LayoutParams(dp(36), dp(36)))
        bar.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
            addView(text("Awaaz Kavach", 20f, K.WHITE, bold = true))
            addView(text(if (PhoneData.isDefaultDialer(this@MainActivity)) Copy.phoneAppOn[lang] else Copy.tagline[lang], 13f, 0xFFDBE7FF.toInt()).apply { maxLines = 1 })
            if (BuildConfig.HELPER) addView(earStatusView())
        }, lp(0, -2, weight = 1f))
        bar.addView(roundIcon(R.drawable.ic_report, Copy.reports[lang]) { startActivity(Intent(this, ReportsActivity::class.java)) })
        bar.addView(roundIcon(R.drawable.ic_settings, Copy.settings[lang]) { startActivity(Intent(this, SettingsActivity::class.java)) })
        bar.padForBars(top = true)
        root.addView(bar)

        content = FrameLayout(this)
        root.addView(content, lp(h = 0, weight = 1f))

        tabs = LinearLayout(this).apply {
            setBackgroundColor(K.WHITE); elevation = dpf(8f)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(6), dp(4), dp(6))
        }
        for ((id, icon, label) in listOf(
            Triple(TAB_RECENT, R.drawable.ic_history, Copy.tabRecent[lang]),
            Triple(TAB_CONTACTS, R.drawable.ic_person, Copy.tabContacts[lang]),
            Triple(TAB_KAVACH, R.drawable.ic_shield, Copy.tabKavach[lang]),
        )) tabs.addView(tabButton(id, icon, label), lp(0, -2, weight = 1f))
        tabs.padForBars(bottom = true)
        root.addView(tabs)

        setContentView(root)
        showTab()
    }

    /** Demo edition: shows whether the call ear (USB-started) is running, so nobody demos with it off. Tap for Settings. */
    private fun earStatusView(): TextView {
        val tv = text(Copy.earChecking[lang], 13f, 0xFFDBE7FF.toInt(), bold = true).apply {
            maxLines = 1
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            setOnClickListener { startActivity(Intent(this@MainActivity, SettingsActivity::class.java)) }
        }
        val app = applicationContext
        Thread {
            val on = try { CallEar.ready(app) } catch (e: Throwable) { false }
            tv.post {
                tv.text = if (on) Copy.earOn[lang] else Copy.earOff[lang]
                tv.setTextColor(if (on) 0xFF9BF0B8.toInt() else 0xFFFFC2C2.toInt())
            }
        }.start()
        return tv
    }

    // First run: language first, then permissions, then the home. After a language is chosen the
    // normal home is built (which still offers the "make me the phone app" step if needed).
    private val onboardPerms = arrayOf(
        Manifest.permission.READ_CALL_LOG, Manifest.permission.READ_CONTACTS,
        Manifest.permission.CALL_PHONE, Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.RECORD_AUDIO, Manifest.permission.POST_NOTIFICATIONS)

    private fun showScreen() { if (!Prefs.langChosen(this)) buildOnboarding() else build() }

    private fun buildOnboarding() {
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(K.BG); setPadding(dp(28), dp(48), dp(28), dp(32))
        }
        col.addView(ImageView(this).apply { setImageResource(R.drawable.ic_launcher) }, LinearLayout.LayoutParams(dp(88), dp(88)))
        col.addView(text("Awaaz Kavach", 26f, K.INK, bold = true, center = true), lp(top = dp(14)))
        col.addView(text("\u0C2D\u0C3E\u0C37  \u00b7  \u092D\u093E\u0937\u093E  \u00b7  Language", 19f, K.INK_2, center = true), lp(top = dp(8)))
        for ((code, name) in listOf("te" to "\u0C24\u0C46\u0C32\u0C41\u0C17\u0C41", "hi" to "\u0939\u093F\u0928\u094D\u0926\u0940", "en" to "English"))
            col.addView(pill(name, Pill.PRIMARY) { Prefs.setLang(this, code); Prefs.setLangChosen(this); askOnboardPerms() }.apply { minimumHeight = dp(66) }, lp(top = dp(16)))
        setContentView(ScrollView(this).apply { setBackgroundColor(K.BG); addView(col) })
    }

    private fun askOnboardPerms() {
        val need = onboardPerms.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (need.isEmpty()) build() else requestPermissions(need.toTypedArray(), 7)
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
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            isClickable = true; isFocusable = true
            contentDescription = label + if (on) ", ${Copy.selected[lang]}" else ""
            minimumHeight = dp(64)
            background = android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(K.BLUE_100), null, rounded(K.WHITE, dpf(16f)))
            setOnClickListener { if (tab != id || dialOpen) { tab = id; dialOpen = false; build() } }
            val pillBg = FrameLayout(context).apply {
                background = if (on) rounded(K.BLUE_100, dpf(16f)) else null
                addView(icon(iconRes, if (on) K.BLUE_DARK else K.INK_2, 24), FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER))
            }
            addView(pillBg, LinearLayout.LayoutParams(dp(60), dp(32)).apply { gravity = Gravity.CENTER_HORIZONTAL })
            // One line, shrinks to fit (Telugu words are long), never cut off.
            addView(TextView(context).apply {
                text = label; setTextColor(if (on) K.BLUE_DARK else K.INK_2); gravity = Gravity.CENTER
                maxLines = 1; includeFontPadding = false
                if (on) typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setAutoSizeTextTypeUniformWithConfiguration(10, 14, 1, TypedValue.COMPLEX_UNIT_SP)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(-1, dp(24)).apply { topMargin = dp(4) })
        }
    }

    private fun showTab() {
        content.removeAllViews()
        if (dialOpen) { content.addView(keypadView()); return }
        when (tab) {
            TAB_CONTACTS -> content.addView(contactsView())
            TAB_KAVACH -> content.addView(kavachView())
            else -> content.addView(recentView())
        }
        if (tab != TAB_KAVACH) content.addView(dialButton(), FrameLayout.LayoutParams(dp(72), dp(72), Gravity.BOTTOM or Gravity.END).apply { setMargins(0, 0, dp(20), dp(20)) })
    }

    /** The round dial-pad button at the bottom right, like a phone's own dialer. */
    private fun dialButton() = FrameLayout(this).apply {
        contentDescription = Copy.tabKeypad[lang]; isClickable = true; isFocusable = true
        background = android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x44FFFFFF), oval(K.BLUE), null)
        elevation = dpf(6f)
        setOnClickListener { openDialPad(); build() }
        addView(icon(R.drawable.ic_dialpad, K.WHITE, 30), FrameLayout.LayoutParams(dp(30), dp(30), Gravity.CENTER))
        popIn()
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
        // The keys stay put at the bottom; the matching contacts above them scroll in the space left.
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(dp(16), dp(8), dp(16), dp(12)) }

        // Contacts that match what is typed (by number, or by name on the letter keys).
        val people = dialPeople ?: PhoneData.contacts(this, "", limit = 3000).map { ContactSearch.Person(it.name, it.numbers) }.also { dialPeople = it }
        val matches = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val matchScroll = ScrollView(this).apply { isFillViewport = false; addView(matches) }
        val matchCount = text("", 14f, K.INK_2, bold = true)
        col.addView(matchCount, lp())
        col.addView(matchScroll, LinearLayout.LayoutParams(-1, 0, 1f))

        numberView = text("", 38f, K.INK, bold = true, center = true).apply {
            maxLines = 1; setAutoSizeTextTypeUniformWithConfiguration(20, 40, 1, TypedValue.COMPLEX_UNIT_SP)
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        col.addView(numberView, lp(h = dp(50), top = dp(2)))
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
            matches.removeAllViews()
            matchScroll.scrollTo(0, 0)
            val hits = ContactSearch.find(people, s, limit = 30)
            for (h in hits) matches.addView(
                matchRow(h.name, h.number) { number = StringBuilder(h.number.filter { it.isDigit() || it == '+' }); update() },
                lp(top = dp(4)))
            matchCount.text = if (hits.size > 1) Copy.matches[lang].format(hits.size) else ""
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
            grid.addView(key, GridLayout.LayoutParams().apply { width = dp(70); height = dp(70); setMargins(dp(12), dp(3), dp(12), dp(3)) })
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
        return col
    }

    // ---------- Recent ----------

    private var recentToken = 0
    private fun recentView(): View {
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(12), dp(12), dp(104)) }
        setupCard()?.let { col.addView(it, lp()) }
        if (!PhoneData.granted(this, Manifest.permission.READ_CALL_LOG)) {
            col.addView(text(Copy.needCallLog[lang], 19f, K.INK_2, center = true), lp(top = dp(24)))
            col.addView(pill(Copy.allow[lang], Pill.PRIMARY) { requestPermissions(arrayOf(Manifest.permission.READ_CALL_LOG, Manifest.permission.CALL_PHONE), 3) }, lp(top = dp(12)))
            return ScrollView(this).apply { addView(col) }
        }
        // Load the call log and resolve contact names off the main thread; a per-row lookup on the
        // main thread was adding a second or two before Recent appeared. Consecutive calls from the
        // same number collapse into one row with a count; the full history is on the number screen.
        val scroll = ScrollView(this).apply { addView(col) }
        val token = ++recentToken
        Thread {
            val calls = PhoneData.recents(this@MainActivity)
            val groups = ArrayList<Pair<PhoneData.RecentCall, Int>>()
            for (c in calls) {
                val last = groups.lastOrNull()
                if (last != null && c.number.isNotBlank() && last.first.number == c.number)
                    groups[groups.size - 1] = last.first to (last.second + 1)
                else groups.add(c to 1)
            }
            val rows = groups.map { (c, n) -> Triple(c, n, c.name ?: PhoneData.nameFor(this@MainActivity, c.number)) }
            runOnUiThread {
                if (token != recentToken || tab != TAB_RECENT) return@runOnUiThread
                if (rows.isEmpty()) { col.addView(text(Copy.noRecent[lang], 20f, K.INK_2, center = true), lp(top = dp(32))); return@runOnUiThread }
                for ((i, row) in rows.withIndex()) {
                    val (c, count, name) = row
                    val (typeLabel, typeColor) = when (c.type) {
                        CallLog.Calls.MISSED_TYPE, CallLog.Calls.REJECTED_TYPE -> Copy.missed[lang] to K.RED
                        CallLog.Calls.OUTGOING_TYPE -> Copy.outgoingType[lang] to K.INK_2
                        else -> Copy.incomingType[lang] to K.INK_2
                    }
                    val whenText = DateUtils.getRelativeTimeSpanString(c.date, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS)
                    val sub = typeLabel + (if (count > 1) " (" + count + ")" else "") + " · " + whenText
                    col.addView(personRow(name, c.number, sub, typeColor) { openNumber(c.number, name) }.also { it.reveal(minOf(i, 8) * 30L) }, lp(top = dp(8)))
                }
            }
        }.start()
        return scroll
    }
    // ---------- Contacts ----------

    private fun contactsView(): View {
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(12), dp(12), dp(104)) }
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
            for (c in found) list.addView(contactCard(c), lp(top = dp(8)))
        }
        field.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) { }
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) { }
            override fun afterTextChanged(s: Editable?) { search = s?.toString().orEmpty(); fill() }
        })
        col.addView(field)
        col.addView(pill("＋  " + Copy.newContact[lang]) { CallManager.safe("new") { startActivity(PhoneData.newContactIntent(null)) } }, lp(top = dp(10)))
        col.addView(list, lp(top = dp(4)))
        fill()
        return ScrollView(this).apply { addView(col) }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 9 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) { web?.destroy(); web = null }
        build()
    }

    private fun openNumber(number: String, name: String?) =
        startActivity(Intent(this, NumberActivity::class.java).putExtra(NumberActivity.EXTRA_NUMBER, number).putExtra(NumberActivity.EXTRA_NAME, name))

    /** A contact: tap to open all their numbers with Call, Message and Edit. */
    private val expanded = HashSet<Long>()
    private fun contactCard(c: PhoneData.Contact): View {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = rounded(K.WHITE, dpf(18f), dp(1), K.LINE) }
        val open = c.id in expanded
        val head = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL; setPadding(dp(12), dp(10), dp(10), dp(10))
            isClickable = true; isFocusable = true
            background = android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(K.BLUE_100), null, rounded(K.WHITE, dpf(18f)))
            contentDescription = c.name + ", " + c.numbers.size
            setOnClickListener { if (!expanded.remove(c.id)) expanded += c.id; val parent = box.parent as LinearLayout; val i = parent.indexOfChild(box); parent.removeViewAt(i); parent.addView(contactCard(c), i, lp(top = dp(8))) }
        }
        head.addView(avatar(c.name, 52), LinearLayout.LayoutParams(dp(52), dp(52)))
        head.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, dp(8), 0)
            addView(text(c.name, 20f, K.INK, bold = true).apply { maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END })
            addView(text(prettyNumber(c.numbers.first()) + if (c.numbers.size > 1) "  +${c.numbers.size - 1}" else "", 15f, K.INK_2))
        }, lp(0, -2, weight = 1f))
        head.addView(icon(R.drawable.ic_expand, K.INK_2, 28).apply { rotation = if (open) 180f else 0f })
        box.addView(head)
        if (open) {
            val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), 0, dp(14), dp(14)) }
            for (n in c.numbers) body.addView(LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(6), 0, dp(6))
                addView(text(prettyNumber(n), 19f, K.INK), lp(0, -2, weight = 1f))
                addView(roundMini(R.drawable.ic_message, Copy.message[lang] + " " + n, K.BLUE) { PhoneData.sms(this@MainActivity, n) })
                addView(roundMini(R.drawable.ic_call, Copy.call[lang] + " " + n, K.GREEN_CALL) { PhoneData.placeCall(this@MainActivity, n) })
            })
            body.addView(LinearLayout(this).apply {
                weightSum = 2f
                addView(chipAction(R.drawable.ic_edit, Copy.editContact[lang]) { CallManager.safe("edit") { startActivity(PhoneData.editContactIntent(c)) } }, lp(0, -2, weight = 1f).apply { marginEnd = dp(6) })
                addView(chipAction(R.drawable.ic_history, Copy.callHistory[lang]) { openNumber(c.numbers.first(), c.name) }, lp(0, -2, weight = 1f).apply { marginStart = dp(6) })
            }, lp(top = dp(8)))
            box.addView(body)
            body.reveal()
        }
        return box
    }

    private fun roundMini(res: Int, label: String, bg: Int, onClick: () -> Unit) = FrameLayout(this).apply {
        background = android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x44FFFFFF), oval(bg), null)
        isClickable = true; isFocusable = true; contentDescription = label
        setOnClickListener { onClick() }
        addView(icon(res, K.WHITE, 24), FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER))
        layoutParams = LinearLayout.LayoutParams(dp(52), dp(52)).apply { marginStart = dp(8) }
    }

    /** One row: avatar, name (or "Unknown"), any warning sign, detail line, and a big green call button. Tap the row for the number's card. */
    /** A slim one-line contact for the dial pad's matches, so several fit above the keys. */
    private fun matchRow(name: String, number: String, onPick: () -> Unit): View = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        background = android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(K.BLUE_100), rounded(K.WHITE, dpf(14f), dp(1), K.LINE), null)
        setPadding(dp(12), dp(4), dp(4), dp(4))
        isClickable = true; isFocusable = true; setOnClickListener { onPick() }
        contentDescription = name + " " + number
        addView(text(name, 18f, K.INK, bold = true).apply { maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END }, lp(0, -2, weight = 1f))
        addView(text(prettyNumber(number), 15f, K.INK_2).apply { maxLines = 1 }, lp(-2, -2))
        addView(FrameLayout(context).apply {
            background = oval(K.GREEN_CALL); isClickable = true; isFocusable = true
            contentDescription = Copy.call[lang] + " " + name
            setOnClickListener { PhoneData.placeCall(this@MainActivity, number) }
            addView(icon(R.drawable.ic_call, K.WHITE, 20), FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER))
        }, LinearLayout.LayoutParams(dp(44), dp(44)).apply { marginStart = dp(8) })
    }

    private fun personRow(name: String?, number: String, sub: String, subColor: Int, onOpen: (() -> Unit)? = null): View {
        val row = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            background = android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(K.BLUE_100), rounded(K.WHITE, dpf(18f), dp(1), K.LINE), null)
            setPadding(dp(12), dp(10), dp(10), dp(10))
            if (onOpen != null) { isClickable = true; isFocusable = true; setOnClickListener { onOpen() } }
        }
        row.addView(avatar(name, 52, if (name == null) K.RED_BG else K.BLUE_100, if (name == null) K.RED else K.BLUE_DARK), LinearLayout.LayoutParams(dp(52), dp(52)))
        val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, dp(8), 0) }
        texts.addView(text(name ?: prettyNumber(number).ifEmpty { Copy.hidden[lang] }, 20f, K.INK, bold = true).apply { maxLines = 1 })
        val sign = Shield.signals(this, number).firstOrNull()
        if (sign != null) texts.addView(text((if (sign.level == Shield.Level.INFO) "ℹ " else "⚠ ") + sign.text(lang), 14f,
            if (sign.level == Shield.Level.INFO) K.BLUE_DARK else K.RED, bold = true).apply { maxLines = 2 })
        else if (name == null) texts.addView(text("⚠ " + Copy.unknown[lang], 15f, K.RED, bold = true))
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
