package app.awaazkavach.companion

import android.content.Context

/** The few things the companion remembers, on this phone only. No numbers are ever stored. */
object Prefs {
    private const val FILE = "kavach"
    const val WEB_APP = "https://mpreddy25.github.io/awaaz-kavach/"

    private fun p(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun lang(ctx: Context): String = p(ctx).getString("lang", "te") ?: "te"
    fun setLang(ctx: Context, lang: String) = p(ctx).edit().putString("lang", lang).apply()

    /** First run shows the language picker before anything else; set once a language is chosen. */
    fun langChosen(ctx: Context): Boolean = p(ctx).getBoolean("langChosen", false)
    fun setLangChosen(ctx: Context) = p(ctx).edit().putBoolean("langChosen", true).apply()

    /** Text size the elder chose in Settings: a multiplier on the system font scale. 1.0 = default. */
    fun textScale(ctx: Context): Float = p(ctx).getFloat("textScale", 1f)
    fun setTextScale(ctx: Context, v: Float) = p(ctx).edit().putFloat("textScale", v).apply()

    /** The language callers usually speak, for Listen. Defaults to the elder's own language. */
    fun callerLang(ctx: Context): String = p(ctx).getString("callerLang", null) ?: lang(ctx)
    fun setCallerLang(ctx: Context, lang: String) = p(ctx).edit().putString("callerLang", lang).apply()

    /** The web app's Home, in the elder's language, straight on the check (no first-run card). */
    fun checkUrl(ctx: Context): String = "${WEB_APP}?lang=${lang(ctx)}&from=call"

    /** The web app inside Kavach's own screen. */
    fun appUrl(ctx: Context): String = "${WEB_APP}?lang=${lang(ctx)}&from=app"

    /** Android refused the phone-app role without asking (restricted settings): show the steps. */
    fun roleDenied(ctx: Context): Boolean = p(ctx).getBoolean("roleDenied", false)
    fun setRoleDenied(ctx: Context, v: Boolean) = p(ctx).edit().putBoolean("roleDenied", v).apply()

    // A warned call in progress: when it was warned, and whether it was answered.
    fun warnedAt(ctx: Context): Long = p(ctx).getLong("warnedAt", 0L)
    fun answered(ctx: Context): Boolean = p(ctx).getBoolean("answered", false)
    fun markWarned(ctx: Context, at: Long) = p(ctx).edit().putLong("warnedAt", at).putBoolean("answered", false).commit()
    fun markAnswered(ctx: Context) = p(ctx).edit().putBoolean("answered", true).commit()
    fun clearCall(ctx: Context) = p(ctx).edit().remove("warnedAt").remove("answered").commit()
}
