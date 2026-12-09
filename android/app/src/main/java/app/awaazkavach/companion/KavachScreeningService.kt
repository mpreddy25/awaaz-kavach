package app.awaazkavach.companion

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.telecom.Call
import android.telecom.CallScreeningService

/**
 * Bound by the phone app for each incoming call while Kavach holds the call-screening role.
 * It always lets the call ring as normal: it never blocks, rejects, silences or hides a call.
 * For a number that is not a saved contact it shows the warning and starts watching for the end.
 */
class KavachScreeningService : CallScreeningService() {

    override fun onScreenCall(details: Call.Details) {
        // Answer the system first, with "allow", so nothing here can delay the call.
        respondToCall(details, CallResponse.Builder().build())

        if (details.callDirection != Call.Details.DIRECTION_INCOMING) return
        val number = details.handle?.schemeSpecificPart
        if (!number.isNullOrBlank() && isSavedContact(this, number)) return

        // When Kavach is the phone app, its own incoming screen carries the warning.
        if (PhoneData.isDefaultDialer(this)) return

        // A hidden number, an unknown number, or contacts not allowed: warn.
        Notifier.showWarning(this)
        CallTracker.onWarned(this)
    }

    companion object {
        /** True only when contacts are allowed and the number is saved. The number is never stored. */
        fun isSavedContact(ctx: Context, number: String): Boolean {
            if (ctx.checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) return false
            val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
            return try {
                ctx.contentResolver.query(uri, arrayOf(ContactsContract.PhoneLookup._ID), null, null, null)
                    ?.use { it.moveToFirst() } ?: false
            } catch (e: Exception) {
                false
            }
        }
    }
}
