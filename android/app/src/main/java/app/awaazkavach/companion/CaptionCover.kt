package app.awaazkavach.companion

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.graphics.Rect
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

/**
 * Experiment (helper edition): cover Live Caption's caption box with Kavach's own calm panel,
 * so the elder does not see scrolling captions while the helper still reads their text.
 * Uses an accessibility overlay window, which only the call helper may add.
 */
object CaptionCover {
    private var view: TextView? = null
    private val last = Rect()

    /** Called on each Live Caption event with that package's windows. */
    fun update(svc: AccessibilityService, enabled: Boolean) = CallManager.safe("cover") {
        val wins = svc.windows.filter { it.root?.packageName?.toString() == LiveCaptions.PACKAGE }
        val r = Rect()
        wins.forEach { w ->
            w.getBoundsInScreen(r)
            Log.i(KavachHelperService.TAG, "caption window: type=${w.type} layer=${w.layer} bounds=$r actions=${w.root?.actionList?.map { it.id }}")
        }
        val box = wins.map { Rect().also { b -> it.getBoundsInScreen(b) } }.maxByOrNull { it.width() * it.height() }
        if (!enabled || box == null || box.isEmpty) { remove(svc); return@safe }
        val wm = svc.getSystemService(WindowManager::class.java)
        val lp = WindowManager.LayoutParams(box.width(), box.height(),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.OPAQUE).apply { gravity = Gravity.TOP or Gravity.START; x = box.left; y = box.top }
        val v = view
        if (v == null) {
            val t = TextView(svc).apply {
                text = "🛡 Kavach is checking this call"
                textSize = 18f; gravity = Gravity.CENTER
                setTextColor(0xFFFFFFFF.toInt()); setBackgroundColor(0xFF1E40AF.toInt())
            }
            wm.addView(t, lp); view = t
            Log.i(KavachHelperService.TAG, "caption cover added at $box")
        } else if (box != last) {
            wm.updateViewLayout(v, lp)
        }
        last.set(box)
    }

    fun remove(svc: AccessibilityService) = CallManager.safe("cover-off") {
        view?.let { svc.getSystemService(WindowManager::class.java).removeView(it); Log.i(KavachHelperService.TAG, "caption cover removed") }
        view = null; last.setEmpty()
    }
}
