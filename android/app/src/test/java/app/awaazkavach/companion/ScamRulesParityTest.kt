package app.awaazkavach.companion

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The phone must judge exactly like the web app. Every sentence in the shared test set
 * (src/AwaazKavach.Core/Data/testset.json, exported with the C# engine's answers) must get the
 * same verdict and the same primary rule from the Kotlin port, and no scam may be called safe.
 */
class ScamRulesParityTest {
    private val rules = ScamRules(File("src/main/assets/rules.json").readText())
    private val cases = JSONObject(javaClass.classLoader!!.getResource("parity.json").readText()).getJSONArray("cases")

    @Test
    fun sameVerdictAndRuleAsTheWebApp() {
        val diffs = mutableListOf<String>()
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            val j = rules.judge(c.getString("text"))
            if (j.verdict.code != c.getString("verdict") || j.rule != c.getString("rule"))
                diffs += "${c.getString("id")}: C# ${c.getString("verdict")}/${c.getString("rule")}, Kotlin ${j.verdict.code}/${j.rule}"
        }
        assertEquals("Kotlin and C# disagree:\n" + diffs.joinToString("\n"), 0, diffs.size)
        assertTrue(cases.length() >= 80)
    }

    @Test
    fun noScamCalledSafe() {
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            if (c.getString("expected") == "SCAM")
                assertTrue(c.getString("id"), rules.judge(c.getString("text")).verdict != ScamRules.Verdict.LIKELY_SAFE)
        }
    }

    @Test
    fun liveCallerSentencesFireAndHighlight() {
        val j = rules.judge("Sir, I am calling from SBI. Please tell me the OTP you received.")
        assertEquals(ScamRules.Verdict.SCAM, j.verdict)
        assertEquals("CRED_REQUEST", j.rule)
        assertTrue(j.words.any { it.equals("OTP", ignoreCase = true) })
        assertEquals(ScamRules.Verdict.SCAM, rules.judge("మీ మీద కేసు ఉంది, డిజిటల్ అరెస్ట్ చేస్తాం").verdict)
        assertEquals(ScamRules.Verdict.SCAM, rules.judge("मैं सीबीआई से बोल रहा हूँ, आप डिजिटल अरेस्ट में हैं").verdict)
        assertTrue(rules.reason("CRED_REQUEST", "en").isNotBlank())
    }
}
