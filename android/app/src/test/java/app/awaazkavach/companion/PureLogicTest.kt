package app.awaazkavach.companion

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The Android-free logic: dial-pad search, WhatsApp callers, the offline spam list. */
class PureLogicTest {
    private val people = listOf(
        ContactSearch.Person("Ramesh Kumar", listOf("+91 98765 43210")),
        ContactSearch.Person("Sita", listOf("08012345678")),
        ContactSearch.Person("Bank Helpline", listOf("1800 425 3800")),
    )

    @Test fun dialPadFindsByNumberAndByName() {
        assertEquals("Ramesh Kumar", ContactSearch.find(people, "98765").first().name)       // number prefix, without +91
        assertEquals("Sita", ContactSearch.find(people, "80123").first().name)               // landline without the 0
        assertEquals("Ramesh Kumar", ContactSearch.find(people, "726").first().name)          // R-A-M on 7-2-6
        assertEquals("Ramesh Kumar", ContactSearch.find(people, "5862").first().name)         // K-U-M-A on the second word
        assertTrue(ContactSearch.find(people, "9").isEmpty())                                  // one digit: too many matches
        assertEquals("726374", ContactSearch.keyDigits("Ramesh"))
    }

    @Test fun numberMatchesRankAboveNameMatches() {
        val two = listOf(ContactSearch.Person("Abe", listOf("+91 70000 00000")), ContactSearch.Person("Zed", listOf("+91 22300 11111")))
        assertEquals(listOf("Zed", "Abe"), ContactSearch.find(two, "223").map { it.name })  // Zed's number starts 223; "Abe" is 2-2-3
    }

    @Test fun whatsAppCallerFromNotificationTitle() {
        val n = WhatsAppCalls.caller("+92 300 1234567")!!
        assertTrue(n.unknown); assertEquals("+923001234567", n.number)
        val saved = WhatsAppCalls.caller("Amma")!!
        assertFalse(saved.unknown); assertNull(saved.number)
        assertTrue(WhatsAppCalls.caller("~ Rahul")!!.unknown)
        assertNull(WhatsAppCalls.caller("  "))
    }

    @Test fun numbersAndProtectedSeries() {
        assertEquals("+919876543210", PhoneNumbers.key("098765 43210"))
        assertTrue(PhoneNumbers.is1600("+91 1600 123 456"))
        assertTrue(PhoneNumbers.isInternational("+92 300 1234567"))
        assertFalse(PhoneNumbers.isInternational("+91 98765 43210"))
    }

    @Test fun spamListHashMatchesTheServer() {
        // Same value as the server test SpamListTests.HashMatchesTheApp (SHA-256 of "awaaz-kavach/spamlist/v1:+919876543210").
        assertEquals(SpamList.hashOf("+919876543210"), SpamList.hashOf("98765 43210"))
        assertEquals(16, SpamList.hashOf("+919876543210").length)
        assertEquals(EXPECTED_HASH, SpamList.hashOf("+919876543210"))
    }

    @Test fun spamListAppliesChangesAndRemovals() {
        val m = HashMap<String, SpamList.Entry>()
        val mark = SpamList.apply(m, JSONObject("""{"updated":"2026-12-10T10:00:00Z","entries":[["0123456789abcdef","real_estate",4,"likely_spam"],["fedcba9876543210","otp_bank",1,"caution"],["bad",1,1,"x"]]}"""))
        assertEquals("2026-12-10T10:00:00Z", mark)
        assertEquals(2, m.size)
        SpamList.apply(m, JSONObject("""{"updated":"x","entries":[["fedcba9876543210","otp_bank",0,"none"]]}"""))
        assertEquals(setOf("0123456789abcdef"), m.keys)
        val e = m.values.first()
        assertEquals(e, SpamList.decode(SpamList.encode(e)))
    }

    @Test fun adCallsAreNotFraud() {
        assertEquals("ad", SpamTypes.kindOf("real_estate"))
        assertEquals("fraud", SpamTypes.kindOf("otp_bank"))
        assertEquals("robot", SpamTypes.kindOf("ai_voice"))
    }

    companion object { const val EXPECTED_HASH = "7be9d9007fed5743" }

    @Test fun liveCaptionGivesOnlyNewCallerLines() {
        val seen = mutableSetOf<String>()
        assertEquals(emptyList<String>(), LiveCaptions.newLines(listOf("[Call started. Captions will appear here.]", "…"), seen))
        assertEquals(listOf("Your KYC is pending."), LiveCaptions.newLines(listOf("[Call started. Captions will appear here.]", "Your KYC is pending."), seen))
        assertEquals(listOf("Tell me the OTP."), LiveCaptions.newLines(listOf("Your KYC is pending.", " Tell me the OTP. "), seen))
        assertTrue(LiveCaptions.grows("Tell me", "Tell me the OTP"))
        assertTrue(LiveCaptions.grows("Kyc is spending.", "Kyc is spending. Tell me"))
        assertFalse(LiveCaptions.grows("Kyc is spending.", "Tell me"))
        assertFalse(LiveCaptions.grows(null, "Tell me"))
    }

    @Test fun moneyAppAlarmOnlyForListedAppsOpenedDuringTheCallAndOnce() {
        val opened = listOf("com.phonepe.app" to 90L, "com.whatsapp" to 110L, "com.anydesk.anydeskandroid" to 130L, "com.phonepe.app" to 120L)
        assertEquals("com.phonepe.app", MoneyApps.firstRisky(opened, 100L, emptySet()))
        assertEquals("com.anydesk.anydeskandroid", MoneyApps.firstRisky(opened, 100L, setOf("com.phonepe.app")))
        assertEquals(null, MoneyApps.firstRisky(opened, 200L, emptySet()))
        assertEquals(null, MoneyApps.firstRisky(listOf("com.whatsapp" to 110L), 100L, emptySet()))
    }

    @Test fun repeatCallsCountOnlyTheLastSevenDays() {
        val day = 24 * 60 * 60 * 1000L
        val now = 100 * day
        assertEquals(3, PhoneNumbers.countLastWeek(listOf(now, now - day, now - 6 * day, now - 7 * day, now - 30 * day), now))
        assertEquals(0, PhoneNumbers.countLastWeek(emptyList(), now))
    }

    @Test fun whatsAppCallScreenIsRecognised() {
        assertTrue(WhatsAppCalls.isCallScreen("com.whatsapp.voipcalling.VoipActivityV2"))
        assertTrue(WhatsAppCalls.isCallScreen("com.whatsapp.calling.callscreen.CallScreenActivity"))
        assertFalse(WhatsAppCalls.isCallScreen("com.whatsapp.HomeActivity"))
        assertFalse(WhatsAppCalls.isCallScreen("com.whatsapp.calling.calllog.CallLogActivity"))
    }

    @Test fun listenGainRaisesQuietSoundAndNeverOverdrives() {
        val g = ListenEngine.Gain()
        repeat(200) { g.next(500) }            // a quiet caller on speaker
        assertTrue(g.value > 15f)
        assertTrue(g.next(20000) < 1.0001f)    // a loud burst drops the gain at once
        repeat(50) { g.next(100) }             // near silence does not raise it
        assertTrue(g.value < 1.0001f)
    }
}
