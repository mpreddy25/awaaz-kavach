package app.awaazkavach.companion

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import android.telecom.VideoProfile
import android.util.Log

/** The call state on every Android version (Details.getState is Android 12+). */
@Suppress("DEPRECATION")
val Call.st: Int get() = if (android.os.Build.VERSION.SDK_INT >= 31) details.state else state

/**
 * The calls Android's telecom service gives Kavach as the phone app. Telecom owns every call:
 * Kavach only shows them and passes on the elder's taps (answer, decline, end, mute, speaker,
 * hold, swap, keypad tones). It never answers, rejects or ends a call on its own.
 * Every action is wrapped so a mistake in Kavach can never take down a call.
 */
object CallManager {
    private const val TAG = "KavachCalls"

    data class Info(
        val call: Call,
        val number: String,
        val name: String?,           // saved contact name, or null
        val unknown: Boolean,        // not a saved contact (or hidden): show the warning
        val emergency: Boolean,
        val incoming: Boolean,
        var answeredAt: Long = 0L,
        val addedAt: Long = System.currentTimeMillis(),
        var userDeclined: Boolean = false,  // the elder pressed Decline/End: not a missed call
    )

    @Volatile var service: InCallService? = null
    val calls = mutableListOf<Info>()
    var audio: CallAudioState? = null
        private set

    private val listeners = mutableSetOf<() -> Unit>()
    private val main = Handler(Looper.getMainLooper())

    fun addListener(l: () -> Unit) { listeners += l }
    fun removeListener(l: () -> Unit) { listeners -= l }
    private fun changed() { main.post { listeners.toList().forEach { safe("listener") { it() } } } }

    /** The call to show: ringing first, then active, then dialing, then held. */
    fun primary(): Info? = calls.firstOrNull { it.call.st == Call.STATE_RINGING }
        ?: calls.firstOrNull { it.call.st == Call.STATE_ACTIVE }
        ?: calls.firstOrNull { it.call.st in setOf(Call.STATE_DIALING, Call.STATE_CONNECTING, Call.STATE_SELECT_PHONE_ACCOUNT) }
        ?: calls.firstOrNull { it.call.st == Call.STATE_HOLDING }
        ?: calls.firstOrNull()

    /** A second call ringing while another is in progress (call waiting). */
    fun waiting(): Info? = if (calls.size > 1) calls.firstOrNull { it.call.st == Call.STATE_RINGING } else null
    fun other(than: Info?): Info? = calls.firstOrNull { it !== than && it.call.st != Call.STATE_DISCONNECTED }
    fun info(call: Call) = calls.firstOrNull { it.call === call }

    private val callback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            info(call)?.let { if (state == Call.STATE_ACTIVE && it.answeredAt == 0L) it.answeredAt = System.currentTimeMillis() }
            changed()
        }
        override fun onDetailsChanged(call: Call, details: Call.Details) { changed() }
    }

    fun onAdded(ctx: Context, call: Call) = safe("add") {
        val number = call.details.handle?.schemeSpecificPart ?: ""
        val name = PhoneData.nameFor(ctx, number) ?: call.details.contactDisplayNameOrNull()
        val incoming = call.details.callDirection == Call.Details.DIRECTION_INCOMING
        val emergency = number.isNotEmpty() && PhoneData.isEmergency(ctx, number)
        val info = Info(call, number, name, unknown = name == null && !emergency, emergency = emergency, incoming = incoming)
        if (call.st == Call.STATE_ACTIVE) info.answeredAt = System.currentTimeMillis()
        calls += info
        call.registerCallback(callback)
        changed()
    }

    /** Returns the removed call's info, so the ended screen can show it. */
    fun onRemoved(call: Call): Info? {
        val info = info(call)
        safe("remove") { call.unregisterCallback(callback); calls.removeAll { it.call === call } }
        changed()
        return info
    }

    fun onAudio(state: CallAudioState?) { audio = state; changed() }

    // ---------- the elder's taps ----------

    fun answer(i: Info) = safe("answer") {
        // Answering a second call puts the first on hold (Android does this for call waiting).
        i.call.answer(VideoProfile.STATE_AUDIO_ONLY)
    }
    fun decline(i: Info) = safe("decline") { i.userDeclined = true; i.call.reject(false, null) }
    fun end(i: Info) = safe("end") {
        if (i.call.st == Call.STATE_RINGING) { i.userDeclined = true; i.call.reject(false, null) } else i.call.disconnect()
    }
    fun toggleHold(i: Info) = safe("hold") {
        if (i.call.st == Call.STATE_HOLDING) i.call.unhold() else i.call.hold()
    }
    fun swap() = safe("swap") {
        val active = calls.firstOrNull { it.call.st == Call.STATE_ACTIVE }
        val held = calls.firstOrNull { it.call.st == Call.STATE_HOLDING }
        if (held != null) { active?.call?.hold(); held.call.unhold() }
    }
    fun dtmf(i: Info, c: Char) = safe("dtmf") { i.call.playDtmfTone(c); main.postDelayed({ safe("dtmf") { i.call.stopDtmfTone() } }, 180) }

    fun muted() = audio?.isMuted == true
    fun setMuted(on: Boolean) = safe("mute") { service?.setMuted(on) }
    fun route() = audio?.route ?: CallAudioState.ROUTE_EARPIECE
    fun supported(route: Int) = ((audio?.supportedRouteMask ?: 0) and route) != 0

    @Suppress("DEPRECATION")
    fun setRoute(route: Int) = safe("route") { service?.setAudioRoute(route) }

    /** Speaker on/off; off goes back to Bluetooth or a headset when one is connected. */
    fun toggleSpeaker() {
        if (route() == CallAudioState.ROUTE_SPEAKER) setRoute(
            when {
                supported(CallAudioState.ROUTE_BLUETOOTH) -> CallAudioState.ROUTE_BLUETOOTH
                supported(CallAudioState.ROUTE_WIRED_HEADSET) -> CallAudioState.ROUTE_WIRED_HEADSET
                else -> CallAudioState.ROUTE_EARPIECE
            })
        else setRoute(CallAudioState.ROUTE_SPEAKER)
    }

    private fun Call.Details.contactDisplayNameOrNull(): String? =
        if (android.os.Build.VERSION.SDK_INT >= 30) contactDisplayName?.toString()?.takeIf { it.isNotBlank() } else null

    inline fun safe(what: String, block: () -> Unit) {
        try { block() } catch (e: Throwable) { Log.w("KavachCalls", "$what failed", e) }
    }
}
