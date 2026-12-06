package com.nammahub.app.privacy

import android.app.Activity
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.nammahub.app.BuildConfig

/** Owns the current-session UMP result; no cached app consent value is used for ad requests. */
object ConsentManager {
    var canRequestAds by mutableStateOf(false)
        private set
    var privacyOptionsRequired by mutableStateOf(false)
        private set

    private var consentInformation: ConsentInformation? = null
    private var adsInitialized = false

    fun releaseAdsSetupReady(): Boolean = BuildConfig.RELEASE_AD_CONSENT_READY &&
        BuildConfig.PRIVACY_POLICY_URL.isNotBlank() && BuildConfig.RELEASE_ADS_INDIA_ONLY_CONFIRMED

    fun requestUpdate(activity: Activity) {
        // Close the request gate until this launch's UMP update callback has run.
        canRequestAds = false
        privacyOptionsRequired = false
        val info = UserMessagingPlatform.getConsentInformation(activity)
        consentInformation = info
        val params = ConsentRequestParameters.Builder().build()
        info.requestConsentInfoUpdate(
            activity,
            params,
            {
                privacyOptionsRequired = info.privacyOptionsRequirementStatus ==
                    ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    if (formError != null) Log.w(TAG, "Consent form: ${formError.message}")
                    updateAdPermission(info)
                }
                // UMP may already have valid consent from a previous session.
                updateAdPermission(info)
            },
            { error ->
                Log.w(TAG, "Consent information update: ${error.message}")
                privacyOptionsRequired = info.privacyOptionsRequirementStatus ==
                    ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                updateAdPermission(info)
            }
        )
    }

    fun showPrivacyOptions(activity: Activity, onComplete: () -> Unit = {}) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { error ->
            if (error != null) Log.w(TAG, "Privacy options form: ${error.message}")
            consentInformation?.let(::updateAdPermission)
            onComplete()
        }
    }

    private fun updateAdPermission(info: ConsentInformation) {
        canRequestAds = info.canRequestAds()
        if (canRequestAds && (BuildConfig.DEBUG || releaseAdsSetupReady()) && !adsInitialized) {
            adsInitialized = true
            Thread { MobileAds.initialize(com.nammahub.app.NammaHubApp.instance) { } }.start()
        }
    }

    private const val TAG = "NammaHubConsent"
}
