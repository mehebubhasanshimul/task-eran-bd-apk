package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import kotlinx.coroutines.delay

/**
 * AdMob loader (Banner + Rewarded only, no interstitial).
 *
 * v2.2.1 ads-not-running fix:
 * - Error codes are surfaced (log + UI placeholder) instead of a blank gap:
 *   3 = NO_FILL (AdMob has no ad for this app/user right now — usually app
 *   not yet approved/linked in AdMob, new ad unit, or low fill in BD),
 *   2 = NETWORK, 1 = INVALID_REQUEST, 0 = INTERNAL.
 * - Banner keeps retrying every 30s while on screen (was: gave up after 3).
 * - Rewarded retries with backoff 5s/15s/30s/60s and keeps trying.
 * - Reward credit fires ONLY from onUserEarnedReward.
 */
class AdManager(private val context: Context) {

    private var rewardedAd: com.google.android.gms.ads.rewarded.RewardedAd? = null

    var isRewardedReady by mutableStateOf(false)
        private set

    /** Last rewarded load error code, -1 = none/loaded. */
    var lastRewardedErrorCode by mutableIntStateOf(-1)
        private set

    private val mainHandler = Handler(Looper.getMainLooper())
    private var rewardedRetryCount = 0
    private var initialized = false
    private val rewardedRetryRunnable = Runnable { loadRewarded() }

    fun initialize() {
        if (initialized) return
        initialized = true
        // Test devices can be added here during development so the owner's
        // own phone receives test ads (policy-safe). Empty = real ads.
        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder().setTestDeviceIds(emptyList()).build(),
        )
        MobileAds.initialize(context) { status ->
            Log.d(TAG, "MobileAds initialized: ${status.adapterStatusMap.keys}")
            loadRewarded()
        }
    }

    fun loadRewarded() {
        mainHandler.removeCallbacks(rewardedRetryRunnable)
        isRewardedReady = false
        com.google.android.gms.ads.rewarded.RewardedAd.load(
            context,
            AdConfig.rewardedAdUnitId,
            AdRequest.Builder().build(),
            object : com.google.android.gms.ads.rewarded.RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: com.google.android.gms.ads.rewarded.RewardedAd) {
                    rewardedAd = ad
                    rewardedRetryCount = 0
                    lastRewardedErrorCode = -1
                    isRewardedReady = true
                    Log.d(TAG, "Rewarded ad loaded.")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    isRewardedReady = false
                    lastRewardedErrorCode = error.code
                    Log.w(TAG, "Rewarded failed code=${error.code} ${error.message}")
                    val delayMs = RETRY_DELAYS_MS[
                        rewardedRetryCount.coerceAtMost(RETRY_DELAYS_MS.lastIndex)
                    ]
                    rewardedRetryCount++
                    mainHandler.postDelayed(rewardedRetryRunnable, delayMs)
                }
            },
        )
    }

    fun showRewarded(
        activity: Activity,
        onRewarded: () -> Unit,
        onError: (String) -> Unit,
    ) {
        val ad = rewardedAd
        if (ad == null) {
            loadRewarded()
            onError(adErrorMessageBn(lastRewardedErrorCode))
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                isRewardedReady = false
                loadRewarded()
            }

            override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                rewardedAd = null
                isRewardedReady = false
                lastRewardedErrorCode = error.code
                loadRewarded()
                onError(adErrorMessageBn(error.code))
            }
        }
        ad.show(activity) {
            // Credit ONLY here (onUserEarnedReward). Backend credits fixed
            // 1.00 BDT + 10 PTS; client never decides the amount.
            if (!AdConfig.USE_TEST_ADS) onRewarded()
        }
    }

    companion object {
        private const val TAG = "AdManager"
        private val RETRY_DELAYS_MS = longArrayOf(5_000, 15_000, 30_000, 60_000)
        const val BANNER_RETRY_DELAY_MS = 30_000L

        fun adErrorMessageBn(code: Int): String = when (code) {
            3 -> "এখন অ্যাড নেই (no-fill)। একটু পরে আবার চেষ্টা করুন। [code 3]"
            2 -> "নেটওয়ার্ক সমস্যা, ইন্টারনেট চেক করে আবার চেষ্টা করুন। [code 2]"
            1 -> "অ্যাড সেটআপে সমস্যা (invalid request)। [code 1]"
            0 -> "অ্যাড সার্ভার সমস্যা, পরে আবার চেষ্টা করুন। [code 0]"
            else -> "অ্যাড এখনো লোড হয়নি, একটু পরে আবার চেষ্টা করুন।"
        }
    }
}

/**
 * Banner with visible status + endless 30s retry while composed.
 * Never collapses to a blank gap: shows loading / no-fill text so the
 * user (and a screenshot) can tell WHY no ad is visible.
 */
@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var status by remember { mutableStateOf("অ্যাড লোড হচ্ছে…") }
    var loaded by remember { mutableStateOf(false) }
    val adView = remember {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = AdConfig.bannerAdUnitId
        }
    }

    DisposableEffect(adView) {
        adView.adListener = object : AdListener() {
            override fun onAdLoaded() {
                loaded = true
                status = ""
                Log.d("AdManager", "Banner ad loaded.")
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                loaded = false
                status = AdManager.adErrorMessageBn(error.code)
                Log.w("AdManager", "Banner failed code=${error.code} ${error.message}")
            }
        }
        adView.loadAd(AdRequest.Builder().build())
        onDispose { adView.destroy() }
    }

    // Keep retrying while this banner is on screen.
    LaunchedEffect(loaded) {
        while (!loaded) {
            delay(AdManager.BANNER_RETRY_DELAY_MS)
            if (!loaded) adView.loadAd(AdRequest.Builder().build())
        }
    }

    Box(
        modifier = modifier.fillMaxWidth().height(50.dp)
            .background(Color(0xFF0B1220)),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(factory = { adView }, modifier = Modifier.fillMaxWidth().height(50.dp))
        if (!loaded) {
            Text(status, color = Color(0xFF9FB3C8), fontSize = 11.sp)
        }
    }
}
