package com.skylegends.game.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.skylegends.game.BuildConfig

/**
 * The only door to ads. Sky Legends uses rewarded ads only — the player chooses to watch one for
 * a revive or doubled coins; there are no banners or forced interstitials. Ads start only after
 * Google's consent flow (UMP) allows it; the consent form is configured in the AdMob console
 * under Privacy & messaging.
 */
object Ads {
    private const val TAG = "SkyAds"
    @Volatile var ready = false; private set
    /** EEA/UK users must be able to change consent later; the menu shows a PRIVACY button when true. */
    @Volatile var privacyOptionsRequired = false; private set

    private var appContext: Context? = null
    private var rewarded: RewardedAd? = null
    private var loading = false

    val rewardedReady: Boolean get() = rewarded != null

    /** Call once from the activity's onCreate. Safe to call again. */
    fun gatherConsentAndStart(activity: Activity) {
        appContext = activity.applicationContext
        if (!BuildConfig.ADS_ENABLED) return
        val info = UserMessagingPlatform.getConsentInformation(activity)
        fun startIfAllowed() {
            android.util.Log.d(TAG, "consent status=${info.consentStatus} canRequestAds=${info.canRequestAds()}")
            privacyOptionsRequired =
                info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
            if (info.canRequestAds()) start(activity.applicationContext)
        }
        info.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            { UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { startIfAllowed() } },
            { e -> android.util.Log.w(TAG, "consent update failed: ${e.message}"); startIfAllowed() }
        )
        // Consent from an earlier session is still valid: don't wait for the network.
        startIfAllowed()
    }

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { }
    }

    private fun start(context: Context) {
        if (ready) return
        ready = true
        MobileAds.initialize(context) { preloadRewarded() }
    }

    /** Keeps one rewarded ad loaded so the results screen can offer it instantly. */
    fun preloadRewarded() {
        val context = appContext ?: return
        val unit = BuildConfig.ADMOB_REWARDED_UNIT_ID
        if (!ready || unit.isEmpty() || loading || rewarded != null) return
        loading = true
        RewardedAd.load(context, unit, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) { rewarded = ad; loading = false; android.util.Log.d(TAG, "rewarded loaded") }
            override fun onAdFailedToLoad(error: LoadAdError) { loading = false; android.util.Log.w(TAG, "rewarded failed: ${error.code} ${error.message}") }
        })
    }

    /**
     * Shows the rewarded ad the player asked for. [onReward] runs only if they watched it through;
     * [onClosed] runs when the ad goes away either way. Returns false when none was loaded.
     */
    fun showRewarded(activity: Activity, onReward: () -> Unit, onClosed: () -> Unit = {}): Boolean {
        val ad = rewarded ?: run { preloadRewarded(); return false }
        rewarded = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { preloadRewarded(); onClosed() }
            override fun onAdFailedToShowFullScreenContent(error: AdError) { preloadRewarded(); onClosed() }
        }
        ad.show(activity) { onReward() }
        return true
    }
}
