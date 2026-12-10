package app.awaazkavach.companion

/**
 * WhatsApp calls do not go through the phone app (WhatsApp shows its own call screen), so Kavach
 * cannot replace that screen. What it can do, with the elder's "Kavach call helper" turned on, is
 * notice WhatsApp's own call notification and put its warning and Listen button on top.
 * This file is the pure part: which apps, and who is calling, from the notification's title.
 * No Android types, so it is unit-tested on the JVM.
 */
object WhatsAppCalls {

    /** WhatsApp and WhatsApp Business. */
    val packages = setOf("com.whatsapp", "com.whatsapp.w4b")

    /**
     * Who is calling. WhatsApp shows the saved name for a contact, and the phone number (sometimes
     * with "~" and the name the caller chose for themselves) for anyone not saved.
     */
    data class Caller(val display: String, val number: String?, val unknown: Boolean)

    fun caller(title: String?): Caller? {
        val t = title?.trim().orEmpty()
        if (t.isEmpty()) return null
        val digits = t.count { it.isDigit() }
        val number = if (digits >= 8) Regex("\\+?[\\d\\s()-]{8,}").find(t)?.value?.filter { it.isDigit() || it == '+' } else null
        val selfNamed = t.startsWith("~")
        return Caller(display = t.removePrefix("~").trim(), number = number, unknown = number != null || selfNamed)
    }

    /** WhatsApp's call screen, from the activity's class name (e.g. ...voipcalling.VoipActivityV2). */
    fun isCallScreen(className: String): Boolean {
        val c = className.lowercase()
        return "voip" in c || "callscreen" in c || c.endsWith("callactivity")
    }
}
