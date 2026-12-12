package app.awaazkavach.companion

import android.app.Activity
import android.content.Context
import android.content.res.Configuration

/**
 * Base for every Kavach screen: applies the text size the elder chose in Settings by scaling this
 * screen's font scale. At the default size it is a no-op, so nothing changes unless Small or Large
 * is picked. The Kavach (web) tab is scaled separately by the WebView's textZoom.
 */
abstract class KavachActivity : Activity() {
    override fun attachBaseContext(newBase: Context) {
        val scale = Prefs.textScale(newBase)
        if (scale == 1f) { super.attachBaseContext(newBase); return }
        val cfg = Configuration(newBase.resources.configuration)
        cfg.fontScale *= scale
        super.attachBaseContext(newBase.createConfigurationContext(cfg))
    }
}
