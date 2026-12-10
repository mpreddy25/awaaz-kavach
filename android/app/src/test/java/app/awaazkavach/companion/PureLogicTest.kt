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
}
