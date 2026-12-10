package app.awaazkavach.companion

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.CallLog
import android.provider.ContactsContract
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telephony.PhoneNumberUtils

/**
 * Contacts, the call log, and placing calls. Kavach only reads them; adding or editing a contact
 * opens the phone's own Contacts editor, and a message opens the phone's own messaging app.
 */
object PhoneData {

    data class Contact(val id: Long, val lookupKey: String?, val name: String, val numbers: List<String>)
    data class RecentCall(val number: String, val name: String?, val type: Int, val date: Long, val seconds: Long)

    fun granted(ctx: Context, p: String) = ctx.checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED

    fun isDefaultDialer(ctx: Context) =
        ctx.getSystemService(RoleManager::class.java)?.isRoleHeld(RoleManager.ROLE_DIALER) == true

    /** The saved name for a number, or null. Needs contacts permission; never stores anything. */
    fun nameFor(ctx: Context, number: String?): String? {
        if (number.isNullOrBlank() || !granted(ctx, Manifest.permission.READ_CONTACTS)) return null
        val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
        return try {
            ctx.contentResolver.query(uri, arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME), null, null, null)
                ?.use { if (it.moveToFirst()) it.getString(0) else null }
        } catch (e: Exception) { null }
    }

    fun contacts(ctx: Context, filter: String, limit: Int = 400): List<Contact> {
        if (!granted(ctx, Manifest.permission.READ_CONTACTS)) return emptyList()
        val base = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val uri = if (filter.isBlank()) base
        else Uri.withAppendedPath(ContactsContract.CommonDataKinds.Phone.CONTENT_FILTER_URI, Uri.encode(filter.trim()))
        // One card per person, with all their numbers (the same number saved twice shows once).
        val out = LinkedHashMap<Long, Triple<String?, String, LinkedHashMap<String, String>>>()
        try {
            ctx.contentResolver.query(uri,
                arrayOf(ContactsContract.CommonDataKinds.Phone.CONTACT_ID, ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
                null, null, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " COLLATE NOCASE ASC")?.use { c ->
                while (c.moveToNext() && out.size < limit) {
                    val id = c.getLong(0)
                    val name = c.getString(2) ?: continue
                    val number = c.getString(3) ?: continue
                    val entry = out.getOrPut(id) { Triple(c.getString(1), name, LinkedHashMap()) }
                    entry.third.putIfAbsent(number.filter { it.isDigit() }.takeLast(10), number)
                }
            }
        } catch (e: Exception) { }
        return out.map { (id, e) -> Contact(id, e.first, e.second, e.third.values.toList()) }
    }

    fun recents(ctx: Context, limit: Int = 100): List<RecentCall> {
        if (!granted(ctx, Manifest.permission.READ_CALL_LOG)) return emptyList()
        val out = mutableListOf<RecentCall>()
        try {
            ctx.contentResolver.query(CallLog.Calls.CONTENT_URI,
                arrayOf(CallLog.Calls.NUMBER, CallLog.Calls.CACHED_NAME, CallLog.Calls.TYPE, CallLog.Calls.DATE, CallLog.Calls.DURATION),
                null, null, CallLog.Calls.DATE + " DESC")?.use { c ->
                while (c.moveToNext() && out.size < limit) {
                    out += RecentCall(c.getString(0) ?: "", c.getString(1)?.takeIf { it.isNotBlank() }, c.getInt(2), c.getLong(3), c.getLong(4))
                }
            }
        } catch (e: Exception) { }
        return out
    }

    /** Every call with one number, newest first (for the number's card). */
    fun history(ctx: Context, number: String): List<RecentCall> {
        val k = Shield.key(number)
        return recents(ctx, 500).filter { Shield.key(it.number) == k }.take(30)
    }

    /** The contact saved for a number, if any (for "Edit"). */
    fun contactFor(ctx: Context, number: String?): Contact? {
        if (number.isNullOrBlank() || !granted(ctx, Manifest.permission.READ_CONTACTS)) return null
        val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
        return try {
            ctx.contentResolver.query(uri, arrayOf(ContactsContract.PhoneLookup.CONTACT_ID, ContactsContract.PhoneLookup.LOOKUP_KEY,
                ContactsContract.PhoneLookup.DISPLAY_NAME), null, null, null)
                ?.use { if (it.moveToFirst()) Contact(it.getLong(0), it.getString(1), it.getString(2) ?: number, listOf(number)) else null }
        } catch (e: Exception) { null }
    }

    /** Opens the phone's messaging app with the number filled in. Nothing is sent by Kavach. */
    fun sms(act: Activity, number: String) = CallManager.safe("sms") {
        act.startActivity(Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", number, null)))
    }

    /** The phone's own "new contact" screen, with the number filled in when there is one. */
    fun newContactIntent(number: String?) = Intent(Intent.ACTION_INSERT, ContactsContract.Contacts.CONTENT_URI).apply {
        if (!number.isNullOrBlank()) putExtra(ContactsContract.Intents.Insert.PHONE, number)
        putExtra("finishActivityOnSaveCompleted", true)
    }

    /** The phone's own contact editor for this person. */
    fun editContactIntent(c: Contact) = Intent(Intent.ACTION_EDIT).apply {
        setDataAndType(ContactsContract.Contacts.getLookupUri(c.id, c.lookupKey ?: ""), ContactsContract.Contacts.CONTENT_ITEM_TYPE)
        putExtra("finishActivityOnSaveCompleted", true)
    }

    /** Emergency and helpline numbers: always placed straight away, never with a Kavach step in between. */
    fun isEmergency(ctx: Context, number: String): Boolean {
        val d = number.filter { it.isDigit() }
        if (d in setOf("112", "100", "101", "102", "108", "1930", "1091", "181", "1098")) return true
        return try { ctx.getSystemService(android.telephony.TelephonyManager::class.java).isEmergencyNumber(number) } catch (e: Exception) { false }
    }

    /**
     * Places a call through Android's telecom service, like any phone app. With two SIMs and no
     * default SIM for calls, asks which one (emergency numbers skip the question: Android picks).
     */
    @SuppressLint("MissingPermission")
    fun placeCall(act: Activity, number: String) {
        val n = number.trim()
        if (n.isEmpty()) return
        val tm = act.getSystemService(TelecomManager::class.java)
        val uri = Uri.fromParts("tel", n, null)
        if (!granted(act, Manifest.permission.CALL_PHONE)) {
            // Not allowed to call directly: hand the number to the system dialer screen.
            act.startActivity(Intent(Intent.ACTION_DIAL, uri)); return
        }
        val accounts: List<PhoneAccountHandle> = try {
            if (granted(act, Manifest.permission.READ_PHONE_STATE)) tm.callCapablePhoneAccounts else emptyList()
        } catch (e: Exception) { emptyList() }
        val hasDefault = try { tm.getDefaultOutgoingPhoneAccount("tel") != null } catch (e: Exception) { true }
        if (accounts.size > 1 && !hasDefault && !isEmergency(act, n)) {
            val lang = Prefs.lang(act)
            val labels = accounts.map { h -> (try { tm.getPhoneAccount(h)?.label?.toString() } catch (e: Exception) { null }) ?: "SIM" }
            AlertDialog.Builder(act)
                .setTitle(Copy.chooseSim[lang])
                .setItems(labels.toTypedArray()) { _, i -> place(tm, uri, accounts[i]) }
                .show()
        } else place(tm, uri, null)
    }

    @SuppressLint("MissingPermission")
    private fun place(tm: TelecomManager, uri: Uri, account: PhoneAccountHandle?) {
        val extras = Bundle()
        if (account != null) extras.putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, account)
        tm.placeCall(uri, extras)
    }

    fun normalizeForCompare(n: String?) = PhoneNumberUtils.normalizeNumber(n ?: "").takeLast(10)
}
