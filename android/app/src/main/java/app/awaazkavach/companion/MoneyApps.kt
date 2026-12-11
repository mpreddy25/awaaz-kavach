package app.awaazkavach.companion

/**
 * Apps a scammer gets an elder to open during a call: bank, UPI and wallet apps (to send money) and
 * screen-sharing or remote-control apps (to watch or take over the phone). Plain data, no Android.
 */
object MoneyApps {
    val names: Map<String, String> = mapOf(
        // UPI and wallets
        "com.phonepe.app" to "PhonePe",
        "com.google.android.apps.nbu.paisa.user" to "Google Pay",
        "net.one97.paytm" to "Paytm",
        "in.org.npci.upiapp" to "BHIM",
        "com.mobikwik_new" to "MobiKwik",
        "com.dreamplug.androidapp" to "CRED",
        "com.naviapp" to "Navi",
        // Banks
        "com.sbi.lotusintouch" to "YONO SBI",
        "com.sbi.SBIFreedomPlus" to "YONO Lite SBI",
        "com.sbi.upi" to "BHIM SBI Pay",
        "com.ge.capital.konysbiapp" to "SBI Card",
        "com.csam.icici.bank.imobile" to "iMobile ICICI",
        "com.snapwork.hdfc" to "HDFC Bank",
        "com.axis.mobile" to "Axis Bank",
        "com.msf.kbank.mobile" to "Kotak Bank",
        "com.bankofbaroda.mconnect" to "Bank of Baroda",
        "com.canarabank.mobility" to "Canara Bank",
        "com.infrasoft.uboi" to "Union Bank",
        // Screen sharing and remote control
        "com.anydesk.anydeskandroid" to "AnyDesk",
        "com.teamviewer.quicksupport.market" to "TeamViewer QuickSupport",
        "com.teamviewer.host.market" to "TeamViewer Host",
        "com.teamviewer.teamviewer.market.mobile" to "TeamViewer",
        "com.carriez.flutter_hbb" to "RustDesk",
        "com.sand.airdroid" to "AirDroid",
    )

    /** The first listed app opened at or after [since] that has not been warned about in this call. */
    fun firstRisky(opened: List<Pair<String, Long>>, since: Long, warned: Set<String>): String? =
        opened.filter { it.second >= since && it.first in names && it.first !in warned }.minByOrNull { it.second }?.first
}
