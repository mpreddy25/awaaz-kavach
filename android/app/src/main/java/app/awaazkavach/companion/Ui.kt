package app.awaazkavach.companion

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * The app's small design system, in code (framework widgets only). Same palette as the web app:
 * calm blues on white for everyday screens, deep navy for call screens, red/amber/green verdicts
 * that always come with words and an icon, never colour alone. Every text size is in sp, so the
 * phone's font-size setting applies; every control has a label TalkBack can read.
 */
object K {
    const val BLUE = 0xFF1D4FD8.toInt()
    const val BLUE_DARK = 0xFF0B3D91.toInt()
    const val BLUE_50 = 0xFFEEF4FF.toInt()
    const val BLUE_100 = 0xFFDBE7FF.toInt()
    const val NAVY = 0xFF071633.toInt()
    const val NAVY_2 = 0xFF0E2550.toInt()
    const val INK = 0xFF0F1B2D.toInt()
    const val INK_2 = 0xFF3B4A60.toInt()
    const val LINE = 0xFFD6E0EE.toInt()
    const val BG = 0xFFF4F7FC.toInt()
    const val WHITE = Color.WHITE
    const val RED = 0xFFB42318.toInt()
    const val RED_BRIGHT = 0xFFE5372A.toInt()
    const val RED_BG = 0xFFFEF1F0.toInt()
    const val AMBER = 0xFF8A4B00.toInt()
    const val AMBER_BG = 0xFFFFF6E5.toInt()
    const val AMBER_MARK = 0xFFFFD98A.toInt()
    const val GREEN = 0xFF126B3A.toInt()
    const val GREEN_CALL = 0xFF16A34A.toInt()
    const val GREEN_BG = 0xFFECF8F0.toInt()
}

fun Context.dp(v: Int): Int = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()
fun Context.dpf(v: Float): Float = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, resources.displayMetrics)

/** True when the phone asks for no animations (Developer options or Accessibility "Remove animations"). */
fun Context.reducedMotion(): Boolean =
    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

fun rounded(color: Int, radius: Float, stroke: Int = 0, strokeColor: Int = 0) = GradientDrawable().apply {
    cornerRadius = radius
    setColor(color)
    if (stroke > 0) setStroke(stroke, strokeColor)
}

fun oval(color: Int) = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(color) }

fun Context.text(s: CharSequence, sp: Float, color: Int = K.INK, bold: Boolean = false, center: Boolean = false) = TextView(this).apply {
    text = s
    setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
    setTextColor(color)
    setLineSpacing(0f, 1.2f)
    if (bold) typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
    if (center) gravity = Gravity.CENTER_HORIZONTAL
}

fun Context.heading(s: CharSequence, sp: Float = 26f, color: Int = K.INK) =
    text(s, sp, color, bold = true).apply { isAccessibilityHeading = true }

/** A big pill button. primary: filled blue; danger: filled red; otherwise white with a blue edge. */
fun Context.pill(label: CharSequence, style: Pill = Pill.SECONDARY, onClick: () -> Unit) = Button(this).apply {
    text = label
    isAllCaps = false
    setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
    typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
    minHeight = dp(60)
    minimumHeight = dp(60)
    stateListAnimator = null
    setPadding(dp(18), dp(12), dp(18), dp(12))
    val (bg, fg, edge) = when (style) {
        Pill.PRIMARY -> Triple(K.BLUE, K.WHITE, K.BLUE)
        Pill.DANGER -> Triple(K.RED, K.WHITE, K.RED)
        Pill.GO -> Triple(K.GREEN_CALL, K.WHITE, K.GREEN_CALL)
        Pill.SECONDARY -> Triple(K.WHITE, K.BLUE_DARK, K.BLUE)
        Pill.GHOST_DARK -> Triple(0x26FFFFFF, K.WHITE, 0x55FFFFFF)
    }
    setTextColor(fg)
    background = RippleDrawable(ColorStateList.valueOf(0x33000000), rounded(bg, dpf(30f), dp(2), edge), null)
    setOnClickListener { onClick() }
}

enum class Pill { PRIMARY, SECONDARY, DANGER, GO, GHOST_DARK }

/** A round icon button with a label under it, for call screens. */
fun Context.roundAction(icon: Int, label: CharSequence, bg: Int, size: Int = 72, fg: Int = K.WHITE, labelColor: Int = K.WHITE, onClick: () -> Unit): LinearLayout {
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
    val btn = FrameLayout(this).apply {
        background = RippleDrawable(ColorStateList.valueOf(0x44FFFFFF), oval(bg), null)
        isClickable = true; isFocusable = true
        contentDescription = label
        setOnClickListener { onClick() }
        addView(ImageView(context).apply {
            setImageResource(icon); imageTintList = ColorStateList.valueOf(fg)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }, FrameLayout.LayoutParams(dp(size * 4 / 9), dp(size * 4 / 9), Gravity.CENTER))
    }
    col.addView(btn, LinearLayout.LayoutParams(dp(size), dp(size)))
    col.addView(text(label, 15f, labelColor, center = true).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO },
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6) })
    return col
}

/** A white rounded card with padding. */
fun Context.card(bg: Int = K.WHITE, stroke: Int = K.LINE): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    background = rounded(bg, dpf(22f), dp(1), stroke)
    setPadding(dp(18), dp(16), dp(18), dp(18))
    elevation = dpf(1f)
}

/** A circle with the first letter of a name, or a person icon for a number. */
fun Context.avatar(name: String?, size: Int, bg: Int = K.BLUE_100, fg: Int = K.BLUE_DARK): View {
    val letter = name?.trim()?.firstOrNull { it.isLetter() }?.uppercaseChar()
    return if (letter != null) text(letter.toString(), size / 2.6f, fg, bold = true).apply {
        gravity = Gravity.CENTER; background = oval(bg)
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    } else FrameLayout(this).apply {
        background = oval(bg)
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        addView(ImageView(context).apply { setImageResource(R.drawable.ic_person); imageTintList = ColorStateList.valueOf(fg) },
            FrameLayout.LayoutParams(dp(size / 2), dp(size / 2), Gravity.CENTER))
    }
}

fun Context.icon(res: Int, tint: Int, sizeDp: Int = 24) = ImageView(this).apply {
    setImageResource(res); imageTintList = ColorStateList.valueOf(tint)
    layoutParams = LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp))
    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
}

fun lp(w: Int = ViewGroup.LayoutParams.MATCH_PARENT, h: Int = ViewGroup.LayoutParams.WRAP_CONTENT, top: Int = 0, weight: Float = 0f) =
    LinearLayout.LayoutParams(w, h, weight).apply { topMargin = top }

/** "+91 98765 43210" style, for display only. */
fun prettyNumber(raw: String?): String {
    if (raw.isNullOrBlank()) return ""
    val d = raw.filter { it.isDigit() || it == '+' }
    return when {
        d.startsWith("+91") && d.length == 13 -> "+91 ${d.substring(3, 8)} ${d.substring(8)}"
        d.length == 10 && d.all { it.isDigit() } -> "${d.substring(0, 5)} ${d.substring(5)}"
        else -> raw
    }
}

fun formatDuration(seconds: Long): String = "%d:%02d".format(seconds / 60, seconds % 60)

// ---------- edge to edge (Android 15 draws apps under the status bar) ----------

/**
 * Draws behind the status and navigation bars on every Android version, the same way Android 15
 * forces it, so each screen pads itself with [padForBars] and nothing hides under the clock or
 * the battery icon. lightBars: dark icons on a light screen.
 */
fun android.app.Activity.edgeToEdge(lightBars: Boolean) {
    // Make the window's decor view first: Window.getInsetsController() reads it without creating
    // it, so calling it before setContentView threw a NullPointerException on every Android 11+
    // phone ("Awaaz Kavach keeps stopping" on open, 0.3). The look is never worth a crash.
    val decor = window.decorView
    if (android.os.Build.VERSION.SDK_INT >= 30) {
        window.setDecorFitsSystemWindows(false)
        val flag = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
        try { (window.insetsController ?: decor.windowInsetsController)?.setSystemBarsAppearance(if (lightBars) flag else 0, flag) }
        catch (e: Exception) { android.util.Log.w("Kavach", "bar colours", e) }
    } else {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or (if (lightBars) View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR else 0)
    }
    @Suppress("DEPRECATION")
    window.statusBarColor = Color.TRANSPARENT
    @Suppress("DEPRECATION")
    window.navigationBarColor = Color.TRANSPARENT
}

/** Adds the status-bar height on top and/or the navigation-bar (and keyboard) height below. */
fun View.padForBars(top: Boolean = false, bottom: Boolean = false) {
    val l = paddingLeft; val t = paddingTop; val r = paddingRight; val b = paddingBottom
    setOnApplyWindowInsetsListener { v, ins ->
        val (it0, ib) = if (android.os.Build.VERSION.SDK_INT >= 30) {
            val bars = ins.getInsets(android.view.WindowInsets.Type.systemBars())
            val ime = ins.getInsets(android.view.WindowInsets.Type.ime())
            bars.top to maxOf(bars.bottom, ime.bottom)
        } else {
            @Suppress("DEPRECATION")
            ins.systemWindowInsetTop to ins.systemWindowInsetBottom
        }
        v.setPadding(l, t + if (top) it0 else 0, r, b + if (bottom) ib else 0)
        ins
    }
    // A view added after the window got its insets (the call screen redraws itself) would never
    // be told them, and its top would sit under the clock: ask again once it is attached.
    if (isAttachedToWindow) requestApplyInsets()
    else addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
        override fun onViewAttachedToWindow(v: View) { v.removeOnAttachStateChangeListener(this); v.requestApplyInsets() }
        override fun onViewDetachedFromWindow(v: View) { }
    })
}

/**
 * A full screen with a blue top bar (back arrow and title) and a scrolling body, padded for the
 * status bar and the navigation bar. Used by every screen except the call screens.
 */
fun android.app.Activity.screen(title: String, body: View, scroll: Boolean = true, actions: List<View> = emptyList()): View {
    edgeToEdge(lightBars = false)
    val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(K.BG) }
    val bar = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        background = android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(K.BLUE_DARK, 0xFF1546B0.toInt()))
        setPadding(dp(4), dp(6), dp(8), dp(6))
        elevation = dpf(4f)
    }
    bar.addView(iconButton(R.drawable.ic_arrow_back, Copy.back[Prefs.lang(this)], K.WHITE) { finish() })
    bar.addView(text(title, 22f, K.WHITE, bold = true).apply { maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END; isAccessibilityHeading = true },
        lp(0, -2, weight = 1f).apply { marginStart = dp(4) })
    actions.forEach { bar.addView(it) }
    bar.padForBars(top = true)
    root.addView(bar)
    val content: View = if (scroll) ScrollView(this).apply { isFillViewport = true; addView(body); clipToPadding = false } else body
    content.padForBars(bottom = true)
    root.addView(content, lp(h = 0, weight = 1f))
    return root
}

/** A 52 dp round icon button (ripple), labelled for TalkBack. */
fun Context.iconButton(res: Int, label: String, tint: Int, onClick: () -> Unit) = FrameLayout(this).apply {
    contentDescription = label; isClickable = true; isFocusable = true
    background = RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, oval(Color.WHITE))
    setOnClickListener { onClick() }
    addView(icon(res, tint, 26), FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER))
    layoutParams = LinearLayout.LayoutParams(dp(52), dp(52))
}

/** A soft rounded chip with an icon and a label, for actions on a person's card. */
fun Context.chipAction(res: Int, label: String, fg: Int = K.BLUE_DARK, bg: Int = K.BLUE_50, onClick: () -> Unit) = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
    isClickable = true; isFocusable = true; contentDescription = label
    background = RippleDrawable(ColorStateList.valueOf(0x22000000), rounded(bg, dpf(18f)), null)
    setPadding(dp(4), dp(12), dp(4), dp(10))
    minimumHeight = dp(76)
    setOnClickListener { onClick() }
    addView(icon(res, fg, 26), LinearLayout.LayoutParams(dp(26), dp(26)))
    addView(text(label, 14f, fg, bold = true, center = true).apply {
        maxLines = 2; importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
}

/** The coloured line that explains why a number is flagged: always words and an icon, never colour alone. */
fun Context.signalBadge(s: Shield.Signal, lang: String, dark: Boolean = false): View {
    val (bg, fg, mark) = when (s.level) {
        Shield.Level.DANGER -> Triple(if (dark) 0x40E5372A else K.RED_BG, if (dark) K.WHITE else K.RED, "⚠")
        Shield.Level.CAUTION -> Triple(if (dark) 0x40FFB020 else K.AMBER_BG, if (dark) K.WHITE else K.AMBER, "⚠")
        Shield.Level.INFO -> Triple(if (dark) 0x332E6BFF else K.BLUE_50, if (dark) K.WHITE else K.BLUE_DARK, "ℹ")
    }
    return text("$mark  " + s.text(lang), 16f, fg, bold = true).apply {
        background = rounded(bg, dpf(14f)); setPadding(dp(12), dp(8), dp(12), dp(8))
    }
}

// ---------- motion (always skipped when the phone asks for no animations) ----------

/** Fades and lifts a view in. */
fun View.reveal(delay: Long = 0) {
    if (context.reducedMotion()) return
    alpha = 0f; translationY = context.dpf(16f)
    animate().alpha(1f).translationY(0f).setStartDelay(delay).setDuration(260)
        .setInterpolator(android.view.animation.DecelerateInterpolator()).start()
}

/** Pops a view in from slightly smaller (the red alarm, the verdict). */
fun View.popIn() {
    if (context.reducedMotion()) return
    alpha = 0f; scaleX = 0.92f; scaleY = 0.92f
    animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(280)
        .setInterpolator(android.view.animation.OvershootInterpolator(1.2f)).start()
}

/** A gentle, endless breathing pulse (the Answer button while ringing). */
fun View.breathe() {
    if (context.reducedMotion()) return
    val a = android.animation.ObjectAnimator.ofPropertyValuesHolder(this,
        android.animation.PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.08f),
        android.animation.PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.08f))
    a.duration = 900; a.repeatCount = android.animation.ValueAnimator.INFINITE; a.repeatMode = android.animation.ValueAnimator.REVERSE
    a.start()
    addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
        override fun onViewAttachedToWindow(v: View) { }
        override fun onViewDetachedFromWindow(v: View) { a.cancel() }
    })
}
