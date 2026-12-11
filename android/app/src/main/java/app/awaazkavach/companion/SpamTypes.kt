package app.awaazkavach.companion

/**
 * The kinds of spam call people report, the same list as the server: fraud (OTP/bank, digital
 * arrest, parcel, prize, investment), advert calls (loans, flats, shops, other sales) and robot or
 * AI voices. Pure logic, unit-tested on the JVM.
 */
object SpamTypes {
    /** Report types, fraud first, then advert calls, then robot calls. */
    val categories = listOf("otp_bank", "digital_arrest", "parcel", "prize", "investment",
        "loan_offer", "real_estate", "shopping", "telemarketing", "ai_voice", "other")
    fun categoryLabel(c: String): Tri = when (c) {
        "otp_bank" -> Copy.catOtp; "digital_arrest" -> Copy.catArrest; "parcel" -> Copy.catParcel
        "prize" -> Copy.catPrize; "investment" -> Copy.catInvestment; "loan_investment" -> Copy.catLoan
        "loan_offer" -> Copy.catLoanOffer; "real_estate" -> Copy.catRealEstate; "shopping" -> Copy.catShopping
        "telemarketing" -> Copy.catTelemarketing; "ai_voice" -> Copy.catAiVoice; else -> Copy.catOther
    }

    /** fraud, ad or robot: what the elder is told first ("Ad call: flat or plot sale"). */
    fun kindOf(c: String): String = when (c) {
        "loan_offer", "real_estate", "shopping", "telemarketing" -> "ad"
        "ai_voice" -> "robot"
        "other" -> "other"
        else -> "fraud"
    }
    fun kindLabel(kind: String): Tri? = when (kind) { "fraud" -> Copy.kindFraud; "ad" -> Copy.kindAd; "robot" -> Copy.kindRobot; else -> null }

    /** Maps a rules-engine rule id to a report category. */
    fun categoryForRule(rule: String): String = when {
        rule.contains("GOVT") || rule.contains("otp") || rule.contains("pin") || rule.contains("kyc") || rule.contains("bank") || rule.contains("upi") || rule.contains("qr") -> "otp_bank"
        rule.contains("arrest") || rule.contains("police") || rule.contains("threat") -> "digital_arrest"
        rule.contains("parcel") || rule.contains("courier") -> "parcel"
        rule.contains("prize") || rule.contains("lottery") -> "prize"
        rule.contains("loan") || rule.contains("invest") || rule.contains("task") -> "investment"
        else -> "other"
    }
}
