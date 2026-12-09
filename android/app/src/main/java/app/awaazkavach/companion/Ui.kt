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
