package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.delay

/**
 * Owns all AdMob loading/showing for the app. Only two formats are used:
 * Banner (Home / Games screen) + Rewarded (watch & earn). Safe to call when
 * no ad is loaded: show calls simply report "not ready" instead of crashing
 * or blocking the user's flow.
 *
 * v2.1: both formats now RETRY after a failed load. The first banner unit
 * was created the same day the app shipped and the user's network was very
 * slow, so a single failed attempt must not give up — the banner retries up
 * to 3 times (3s apart) and the rewarded preload retries up to 3 times
 * (5s apart) before reporting a failure.
 */
class AdManager(private val context: Context) {

    private var rewardedAd: RewardedAd? = null

    /** True when a rewarded ad is loaded and ready to show. */
    var isRewardedReady by mutableStateOf(false)
        private set

    private val mainHandler = Handler(Looper.getMainLooper())
    private var rewardedRetryCount = 0
    private val rewardedRetryRunnable = Runnable { loadRewarded() }

    fun initialize() {
        MobileAds.initialize(context) { status ->
            Log.d(TAG, "MobileAds initialized: ${status.adapterStatusMap.keys}")
            loadRewarded()
        }
    }

    // ---------- Rewarded (watch & earn) ----------

    fun loadRewarded() {
        mainHandler.removeCallbacks(rewardedRetryRunnable)
        isRewardedReady = false
        RewardedAd.load(
            context,
            AdConfig.REWARDED_AD_UNIT_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    rewardedRetryCount = 0
                    isRewardedReady = true
                    Log.d(TAG, "Rewarded ad loaded.")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    isRewardedReady = false
                    Log.w(TAG, "Rewarded ad failed to load: ${error.message}")
                    if (rewardedRetryCount < MAX_REWARDED_RETRIES) {
                        rewardedRetryCount++
                        Log.d(
                            TAG,
                            "Rewarded retry $rewardedRetryCount/$MAX_REWARDED_RETRIES in ${REWARDED_RETRY_DELAY_MS}ms",
                        )
                        mainHandler.postDelayed(rewardedRetryRunnable, REWARDED_RETRY_DELAY_MS)
                    }
                }
            },
        )
    }

    /**
     * Shows the rewarded ad. [onRewarded] fires only when AdMob reports the
     * user earned the reward (onUserEarnedReward) — the caller then asks the
     * backend to credit it. [onError] fires when no ad is ready or showing
     * fails; in that case a fresh load is triggered for the next attempt.
     */
    fun showRewarded(
        activity: Activity,
        onRewarded: () -> Unit,
        onError: (String) -> Unit,
    ) {
        val ad = rewardedAd
        if (ad == null) {
            loadRewarded()
            onError("অ্যাড এখনো লোড হয়নি, একটু পরে আবার চেষ্টা করুন।")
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
                loadRewarded()
                onError("অ্যাড দেখানো যায়নি, পরে আবার চেষ্টা করুন।")
            }
        }
        ad.show(activity) {
            // AdMob reward payload (10 Reward) is display-only: the backend
            // credits a FIXED 1.00 BDT + 10 PTS, never the client value.
            onRewarded()
        }
    }

    companion object {
        private const val TAG = "AdManager"
        private const val MAX_REWARDED_RETRIES = 3
        private const val REWARDED_RETRY_DELAY_MS = 5000L
        const val MAX_BANNER_ATTEMPTS = 3
        const val BANNER_RETRY_DELAY_MS = 3000L
    }
}

/**
 * Banner ad with automatic retry. A failed load is retried up to
 * [AdManager.MAX_BANNER_ATTEMPTS] times (3s apart) on the SAME AdView before
 * giving up and rendering nothing, so a slow network or a fresh ad unit can
 * never leave the Home/Games screen permanently ad-less on first launch.
 */
@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    val loadFailedState = remember { mutableStateOf(false) }
    val attemptState = remember { mutableIntStateOf(0) }
    val adViewState = remember { mutableStateOf<AdView?>(null) }
    val loadFailed by loadFailedState
    val attempt by attemptState

    // Retry loop: each failed attempt waits a few seconds, then reloads the
    // same AdView. Only after the last attempt do we stop rendering.
    LaunchedEffect(attempt) {
        if (attempt > 0 && !loadFailed) {
            delay(AdManager.BANNER_RETRY_DELAY_MS)
            adViewState.value?.loadAd(AdRequest.Builder().build())
        }
    }

    if (loadFailed) return
    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = AdConfig.BANNER_AD_UNIT_ID
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        Log.d("AdManager", "Banner ad loaded.")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(
                            "AdManager",
                            "Banner failed (attempt ${attemptState.intValue}): ${error.message}",
                        )
                        if (attemptState.intValue < AdManager.MAX_BANNER_ATTEMPTS) {
                            attemptState.intValue += 1
                        } else {
                            loadFailedState.value = true
                        }
                    }
                }
                adViewState.value = this
                loadAd(AdRequest.Builder().build())
            }
        },
        onRelease = { it.destroy() },
    )
}
