package app.awaazkavach.companion

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.PI
import kotlin.math.sin

/**
 * Kavach's "listening" orb: a glowing core that breathes with the caller's voice, two thin rings
 * turning in opposite directions, and short sound bars around the edge. Our own design (shield
 * blue), not anyone else's character. Colour follows the state: blue listening, amber careful,
 * red scam. With "Remove animations" on, it is drawn still, and the state is always also in words.
 */
class OrbView(context: Context) : View(context) {
    enum class Mood { IDLE, LISTENING, CAREFUL, SCAM }

    var mood = Mood.IDLE
        set(v) { field = v; invalidate() }

    /** 0..1, how loud the audio is right now. */
    var level = 0f
        set(v) { field = v.coerceIn(0f, 1f) }

    private var t = 0f
    private val still = context.reducedMotion()
    private val anim = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 6000; repeatCount = ValueAnimator.INFINITE; interpolator = LinearInterpolator()
        addUpdateListener { t = it.animatedValue as Float; smooth += (level - smooth) * 0.2f; invalidate() }
    }
    private var smooth = 0f
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val core = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val bar = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    private val oval = RectF()

    init { importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); if (!still) anim.start() }
    override fun onDetachedFromWindow() { anim.cancel(); super.onDetachedFromWindow() }

    private fun colors(): Pair<Int, Int> = when (mood) {
        Mood.SCAM -> 0xFFFF4D3D.toInt() to 0xFFB42318.toInt()
        Mood.CAREFUL -> 0xFFFFC94D.toInt() to 0xFFB86E00.toInt()
        Mood.LISTENING -> 0xFF6FA8FF.toInt() to 0xFF1D4FD8.toInt()
        Mood.IDLE -> 0xFF9DB8E8.toInt() to 0xFF2E4F8F.toInt()
    }

    override fun onDraw(c: Canvas) {
        val cx = width / 2f; val cy = height / 2f
        val r = minOf(width, height) / 2f
        val (light, deep) = colors()
        val active = mood != Mood.IDLE
        val breathe = if (still || !active) 0f else (sin(t * 2 * PI * 3).toFloat() * 0.04f + smooth * 0.12f)

        // Outer glow
        glow.shader = RadialGradient(cx, cy, r, intArrayOf(light and 0x66FFFFFF, light and 0x00FFFFFF), null, Shader.TileMode.CLAMP)
        c.drawCircle(cx, cy, r, glow)

        // Core
        val coreR = r * (0.42f + breathe)
        core.shader = RadialGradient(cx - coreR * 0.3f, cy - coreR * 0.35f, coreR * 1.3f, intArrayOf(0xFFFFFFFF.toInt(), light, deep), floatArrayOf(0f, 0.35f, 1f), Shader.TileMode.CLAMP)
        c.drawCircle(cx, cy, coreR, core)

        // Two rings turning in opposite directions
        val spin = if (still) 0f else t * 360f
        ring.strokeWidth = r * 0.025f
        ring.color = light
        oval.set(cx - r * 0.62f, cy - r * 0.62f, cx + r * 0.62f, cy + r * 0.62f)
        c.drawArc(oval, spin, 110f, false, ring); c.drawArc(oval, spin + 180f, 110f, false, ring)
        ring.color = (light and 0x00FFFFFF) or 0x99000000.toInt()
        oval.set(cx - r * 0.74f, cy - r * 0.74f, cx + r * 0.74f, cy + r * 0.74f)
        c.drawArc(oval, -spin * 1.5f, 70f, false, ring); c.drawArc(oval, -spin * 1.5f + 120f, 70f, false, ring); c.drawArc(oval, -spin * 1.5f + 240f, 70f, false, ring)

        // Sound bars around the edge, moving with the voice
        if (active) {
            bar.color = light
            bar.strokeWidth = r * 0.03f
            val n = 36
            for (i in 0 until n) {
                val a = (i.toFloat() / n) * 2 * PI
                val wave = if (still) 0.3f else (0.5f + 0.5f * sin(a * 3 + t * 2 * PI * 4).toFloat())
                val len = r * (0.04f + 0.12f * wave * (0.3f + smooth))
                val r0 = r * 0.82f
                val sx = cx + (r0 * kotlin.math.cos(a)).toFloat(); val sy = cy + (r0 * sin(a)).toFloat()
                val ex = cx + ((r0 + len) * kotlin.math.cos(a)).toFloat(); val ey = cy + ((r0 + len) * sin(a)).toFloat()
                c.drawLine(sx, sy, ex, ey, bar)
            }
        }
    }
}
