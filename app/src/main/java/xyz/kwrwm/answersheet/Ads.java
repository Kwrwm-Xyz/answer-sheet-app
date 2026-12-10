package xyz.kwrwm.answersheet;

import android.app.Activity;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.FrameLayout;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

/**
 * AdMob ads for people without the "Remove ads" subscription:
 *  - a banner under the page
 *  - a full-screen (interstitial) ad before each PDF
 *
 * The ad unit ids come from gradle.properties (see app/build.gradle). Debug
 * builds always use Google's test ads, so you never click your own real ads.
 * The consent form required in Europe/UK is shown by Google's UMP SDK.
 */
class Ads {

    private final Activity activity;
    private final FrameLayout bannerSlot;
    private AdView banner;
    private InterstitialAd interstitial;
    private boolean loadingInterstitial;
    private boolean enabled;
    private boolean consentAsked;
    private boolean ready;   // MobileAds initialised

    Ads(Activity activity, FrameLayout bannerSlot) {
        this.activity = activity;
        this.bannerSlot = bannerSlot;
    }

    /** Ads on for free users, off for subscribers. */
    void setEnabled(boolean on) {
        enabled = on;
        if (!on) {
            bannerSlot.setVisibility(View.GONE);
            if (banner != null) { banner.destroy(); banner = null; }
            bannerSlot.removeAllViews();
            interstitial = null;
            return;
        }
        bannerSlot.setVisibility(View.VISIBLE);
        if (!consentAsked) { consentAsked = true; askConsentThenStart(); }
        else if (ready) { loadBanner(); loadInterstitial(); }
    }

    private void askConsentThenStart() {
        ConsentInformation consent = UserMessagingPlatform.getConsentInformation(activity);
        consent.requestConsentInfoUpdate(activity, new ConsentRequestParameters.Builder().build(),
                () -> UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity, error -> {
                    if (consent.canRequestAds()) start();
                }),
                error -> { if (consent.canRequestAds()) start(); });
        // Consent from an earlier start is enough to begin right away.
        if (consent.canRequestAds()) start();
    }

    private void start() {
        if (ready) return;
        ready = true;
        MobileAds.initialize(activity, status -> { });
        if (enabled) { loadBanner(); loadInterstitial(); }
    }

    private void loadBanner() {
        if (banner != null || !enabled) return;
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int widthDp = (int) (dm.widthPixels / dm.density);
        banner = new AdView(activity);
        banner.setAdUnitId(activity.getString(R.string.admob_banner_id));
        banner.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, widthDp));
        bannerSlot.addView(banner);
        banner.loadAd(new AdRequest.Builder().build());
    }

    private void loadInterstitial() {
        if (!ready || !enabled || interstitial != null || loadingInterstitial) return;
        loadingInterstitial = true;
        InterstitialAd.load(activity, activity.getString(R.string.admob_interstitial_id),
                new AdRequest.Builder().build(), new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(InterstitialAd ad) {
                        loadingInterstitial = false;
                        if (enabled) interstitial = ad;
                    }

                    @Override
                    public void onAdFailedToLoad(LoadAdError error) {
                        loadingInterstitial = false;   // tried again before the next PDF
                    }
                });
    }

    /**
     * Shows the full-screen ad, then runs next. With no ad ready (offline,
     * subscribed, nothing loaded) next runs straight away: the PDF never waits.
     * Returns true if an ad was shown.
     */
    boolean showThen(Runnable next) {
        InterstitialAd ad = interstitial;
        if (!enabled || ad == null) {
            next.run();
            loadInterstitial();
            return false;
        }
        interstitial = null;
        ad.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                next.run();
                loadInterstitial();
            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError error) {
                next.run();
                loadInterstitial();
            }
        });
        ad.show(activity);
        return true;
    }

    void pause() { if (banner != null) banner.pause(); }

    void resume() { if (banner != null) banner.resume(); }

    void destroy() { if (banner != null) banner.destroy(); }
}
