package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

/**
 * Owns all AdMob loading/showing for the app. Only two formats are used:
 * Banner (Home screen) + Rewarded (watch & earn). Safe to call when no ad
 * is loaded: show calls simply report "not ready" instead of crashing or
 * blocking the user's flow.
 */
class AdManager(private val context: Context) {

    private var rewardedAd: RewardedAd? = null

    /** True when a rewarded ad is loaded and ready to show. */
    var isRewardedReady by mutableStateOf(false)
        private set

    fun initialize() {
        MobileAds.initialize(context) { status ->
            Log.d(TAG, "MobileAds initialized: ${status.adapterStatusMap.keys}")
            loadRewarded()
        }
    }

    // ---------- Rewarded (watch & earn) ----------

    fun loadRewarded() {
        isRewardedReady = false
        RewardedAd.load(
            context,
            AdConfig.REWARDED_AD_UNIT_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    isRewardedReady = true
                    Log.d(TAG, "Rewarded ad loaded.")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    isRewardedReady = false
                    Log.w(TAG, "Rewarded ad failed to load: ${error.message}")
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
    }
}

/**
 * Banner ad. Renders nothing when the banner unit fails to load, so an ad
 * load failure can never break the Home screen layout.
 */
@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    var loadFailed by remember { mutableStateOf(false) }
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
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        loadFailed = true
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        },
        onRelease = { it.destroy() },
    )
}
