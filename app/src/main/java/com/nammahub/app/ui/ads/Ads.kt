package com.nammahub.app.ui.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.nammahub.app.BuildConfig
import com.nammahub.app.privacy.ConsentManager
import com.nammahub.app.ui.tr

/** Release requests stay disabled until a real UMP flow and privacy disclosures are configured. */
fun adRequestsEnabled(consentAllowed: Boolean): Boolean =
    consentAllowed && ConsentManager.canRequestAds &&
        (BuildConfig.DEBUG || ConsentManager.releaseAdsSetupReady())

fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

/**
 * Single unobtrusive adaptive banner slot for the bottom of tab-root screens.
 *
 * Uses Google's OFFICIAL AdMob TEST app id (`ca-app-pub-3940256099942544~3347511713`) via the
 * `ADMOB_APP_ID` manifest placeholder and Google's OFFICIAL TEST banner ad unit
 * (`ca-app-pub-3940256099942544/9214589741`) via `BuildConfig.AD_BANNER_ID`.
 *
 * Debug uses only Google's TEST ids. Release uses the approved app/banner IDs, but all release
 * ad requests remain blocked until the owner confirms required disclosures and release setup.
 * Debug banner requests require the explicit “Allow test ads” setting.
 */
@Composable
fun BannerAd(modifier: Modifier = Modifier, enabled: Boolean = true) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    var reloadKey by remember { mutableIntStateOf(0) }
    var failed by remember { mutableStateOf(false) }
    val adView = remember(reloadKey) {
        AdView(context).apply {
            adUnitId = BuildConfig.AD_BANNER_ID
            val widthDp = configuration.screenWidthDp
            setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp))
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    failed = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    failed = true
                }
            }
        }
    }
    DisposableEffect(adView) {
        onDispose { adView.destroy() }
    }
    LaunchedEffect(enabled, reloadKey) {
        if (!enabled || !adRequestsEnabled(true) || BuildConfig.AD_BANNER_ID.isBlank()) return@LaunchedEffect
        adView.loadAd(AdRequest.Builder().build())
    }
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        AndroidView(
            factory = { adView },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        )
        if (failed) {
            TextButton(onClick = {
                failed = false
                reloadKey++
            }) {
                Text(
                    tr("Ad unavailable · Retry", "விளம்பரம் இல்லை · மீண்டும்"),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

/** Loads a rewarded ad on demand. Test unit id only. */
class RewardedAdHolder {
    var ad by mutableStateOf<RewardedAd?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)

    fun load(context: Context, consentAllowed: Boolean) {
        if (!adRequestsEnabled(consentAllowed) || BuildConfig.AD_REWARDED_ID.isBlank()) return
        if (ad != null || loading) return
        loading = true
        error = null
        RewardedAd.load(
            context,
            BuildConfig.AD_REWARDED_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(value: RewardedAd) {
                    loading = false
                    ad = value
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    loading = false
                    error = loadAdError.message
                }
            }
        )
    }

    fun show(
        activity: Activity,
        consentAllowed: Boolean,
        onReward: () -> Unit,
        onDismiss: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        if (!adRequestsEnabled(consentAllowed)) return
        val current = ad
        if (current == null) {
            onFailure("not_loaded")
            return
        }
        var earned = false
        ad = null
        current.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                if (earned) onReward()
                onDismiss()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                onFailure(adError.message)
                onDismiss()
            }
        }
        current.show(activity) { earned = true }
    }
}

/** Interstitial with a real cooldown so tools never become ad-spam. */
class InterstitialController {
    private var ad: InterstitialAd? = null
    private var loading = false
    private var shownAt = 0L

    fun preload(context: Context, consentAllowed: Boolean) {
        if (!adRequestsEnabled(consentAllowed) || BuildConfig.AD_INTERSTITIAL_ID.isBlank()) return
        if (ad != null || loading) return
        loading = true
        InterstitialAd.load(
            context,
            BuildConfig.AD_INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(value: InterstitialAd) {
                    loading = false
                    ad = value
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    loading = false
                    ad = null
                }
            }
        )
    }

    /** Returns true when an ad was actually shown. */
    fun showIfReady(activity: Activity, consentAllowed: Boolean, cooldownMillis: Long = 3 * 60_000L, onDismiss: () -> Unit = {}): Boolean {
        if (!adRequestsEnabled(consentAllowed)) return false
        val current = ad ?: return false
        val now = System.currentTimeMillis()
        if (now - shownAt < cooldownMillis) return false
        ad = null
        shownAt = now
        current.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preload(activity, consentAllowed)
                onDismiss()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                preload(activity, consentAllowed)
                onDismiss()
            }
        }
        current.show(activity)
        return true
    }
}

/** App-open ad controller. Test unit only; safe no-op while loading fails offline. */
object AppOpenAdController {
    private var ad: AppOpenAd? = null
    private var loading = false

    fun preload(context: Context, consentAllowed: Boolean) {
        if (!adRequestsEnabled(consentAllowed) || BuildConfig.AD_APP_OPEN_ID.isBlank()) return
        if (ad != null || loading) return
        loading = true
        AppOpenAd.load(
            context,
            BuildConfig.AD_APP_OPEN_ID,
            AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(value: AppOpenAd) {
                    loading = false
                    ad = value
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    loading = false
                }
            }
        )
    }

    fun showIfReady(activity: Activity, consentAllowed: Boolean, onDismiss: () -> Unit = {}) {
        if (!adRequestsEnabled(consentAllowed)) return
        val current = ad ?: return
        ad = null
        current.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() = onDismiss()
            override fun onAdFailedToShowFullScreenContent(adError: AdError) = onDismiss()
        }
        current.show(activity)
    }
}

@Composable
fun RewardedAdTestNotice(modifier: Modifier = Modifier) {
    Text(
        tr(
            "Development build: Google test ads only. No real revenue is generated.",
            "வளர்ச்சி பதிப்பு: Google சோதனை விளம்பரங்கள் மட்டும். உண்மையான வருவாய் இல்லை."
        ),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(top = 4.dp)
    )
}
