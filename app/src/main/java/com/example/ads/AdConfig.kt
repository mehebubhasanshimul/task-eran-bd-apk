package com.example.ads

/**
 * AdMob + Google sign-in configuration for Task Earning BD.
 *
 * FINAL mapping (confirmed by user 2026-12-07): only TWO ad formats —
 * Banner + Rewarded. NO interstitial (removed from scope). No other ad
 * unit IDs are used anywhere in this app.
 */
object AdConfig {

    /** AdMob Application ID for the Task Earning BD Android app. */
    const val ADMOB_APP_ID = "ca-app-pub-4886805802230846~2027319847"

    /**
     * CONFIRMED rewarded unit (AdMob console: format = Rewarded, reward = 10 Reward).
     * Used for the "Watch ad & earn" flow. Server credits a FIXED 1.00 BDT + 10 PTS
     * per completed rewarded ad (see REWARDED_AD_BDT / REWARDED_AD_POINTS and the
     * backend POST /api/ads/reward) — the client never decides the amount.
     */
    const val REWARDED_AD_UNIT_ID = "ca-app-pub-4886805802230846/8223907585"

    /** CONFIRMED banner unit (created by user 2026-12-07). Shown on Home. */
    const val BANNER_AD_UNIT_ID = "ca-app-pub-4886805802230846/5004836978"

    /**
     * Google OAuth 2.0 Web client ID (project 183541791037). Used as the
     * serverClientId for Credential Manager Google ID tokens; the backend
     * verifies tokens against this same ID (env GOOGLE_WEB_CLIENT_ID).
     * This is a public identifier, not a secret — the client secret is never
     * used or stored anywhere in this app.
     */
    const val GOOGLE_WEB_CLIENT_ID =
        "183541791037-pd09ruds9jf1h801b66ss6in5cr2c4dk.apps.googleusercontent.com"

    /**
     * Google sample TEST units (only for local debug testing).
     * The distributed APK is a debug build, so test units are NOT used by
     * default: test ads earn nothing and must never credit real balance.
     * Set USE_TEST_ADS=true only on a developer device to verify the
     * pipeline, then set it back to false before publishing.
     */
    const val USE_TEST_ADS = false
    const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    val bannerAdUnitId: String get() = if (USE_TEST_ADS) TEST_BANNER_AD_UNIT_ID else BANNER_AD_UNIT_ID
    val rewardedAdUnitId: String get() = if (USE_TEST_ADS) TEST_REWARDED_AD_UNIT_ID else REWARDED_AD_UNIT_ID

    /** Fixed reward credited by the backend per completed rewarded ad. */
    const val REWARDED_AD_BDT = 1.0

    /** Fixed points credited by the backend per completed rewarded ad. */
    const val REWARDED_AD_POINTS = 10
}
