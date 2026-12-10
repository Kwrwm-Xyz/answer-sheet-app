package xyz.kwrwm.answersheet;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.webkit.WebViewAssetLoader;

/**
 * The whole app screen is the offline web page in assets/www, shown in a WebView.
 * This class only adds what a web page cannot do by itself on Android:
 * saving the A4 pages as a PDF, opening files, and the back button.
 * The page itself never uses the internet. Free users see AdMob ads (Ads.java);
 * the "Remove ads" subscription (Subscription.java) turns them off.
 */
public class MainActivity extends AppCompatActivity {

    private static final String HOME = "https://appassets.androidplatform.net/assets/www/index.html";

    private WebView webView;
    private ValueCallback<Uri[]> fileCallback;
    private ActivityResultLauncher<Intent> filePicker;
    private Subscription subscription;
    private Ads ads;
    private int adsShown;             // full-screen ads shown since the app started
    private boolean offerRemoveAds;   // suggest "Remove ads" when the user comes back

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        filePicker = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (fileCallback == null) return;
            Uri[] uris = WebChromeClient.FileChooserParams.parseResult(result.getResultCode(), result.getData());
            fileCallback.onReceiveValue(uris);
            fileCallback = null;
        });

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#F4F6FA"));

        // Android 15+ draws apps edge to edge, behind the status bar, navigation
        // bar and keyboard. Keep the page clear of them with padding; the dark
        // frame shows behind the bars (with light icons), like the old status bar.
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#1E2A44"));
        root.addView(webView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        FrameLayout bannerSlot = new FrameLayout(this);   // the ad banner, under the page
        bannerSlot.setBackgroundColor(Color.parseColor("#F4F6FA"));
        root.addView(bannerSlot, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        setContentView(root);
        ads = new Ads(this, bannerSlot);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowCompat.getInsetsController(getWindow(), root).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), root).setAppearanceLightNavigationBars(false);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, ime.bottom));
            return WindowInsetsCompat.CONSUMED;
        });

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // answers are saved in localStorage
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(true);
        s.setBlockNetworkLoads(true);          // fully offline
        s.setTextZoom(100);                    // the phone's font size must not change the A4 layout
        s.setBuiltInZoomControls(false);

        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !"appassets.androidplatform.net".equals(request.getUrl().getHost());
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
                pick.addCategory(Intent.CATEGORY_OPENABLE);
                pick.setType("*/*");
                pick.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"text/*", "application/json", "application/javascript", "application/octet-stream"});
                try {
                    filePicker.launch(Intent.createChooser(pick, "Open a text file"));
                } catch (ActivityNotFoundException e) {
                    fileCallback = null;
                    Toast.makeText(MainActivity.this, "No file picker found", Toast.LENGTH_SHORT).show();
                    return false;
                }
                return true;
            }
        });

        webView.addJavascriptInterface(new Bridge(), "AndroidBridge");

        subscription = new Subscription(this, new Subscription.Listener() {
            @Override
            public void onChanged(boolean active) {
                ads.setEnabled(!active);
                webView.evaluateJavascript("window.setAdFree && window.setAdFree(" + active + ")", null);
            }

            @Override
            public void onSubscribed() {
                toastInPage("Thank you! Ads are removed.");
            }

            @Override
            public void onError(String message) {
                toastInPage(message);
            }
        });
        ads.setEnabled(!subscription.isActive());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                webView.evaluateJavascript("window.handleBack ? window.handleBack() : false", value -> {
                    if (!"true".equals(value)) finish();
                });
            }
        });

        if (savedInstanceState != null) webView.restoreState(savedInstanceState);
        else webView.loadUrl(HOME);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (subscription != null) subscription.refresh();   // e.g. cancelled or renewed in Google Play
        if (ads != null) ads.resume();
        if (offerRemoveAds && !subscription.isActive()) {
            offerRemoveAds = false;
            String price = subscription.price();
            webView.evaluateJavascript("window.offerRemoveAds && window.offerRemoveAds(" +
                    (price == null ? "null" : org.json.JSONObject.quote(price)) + ")", null);
        }
    }

    @Override
    protected void onPause() {
        if (ads != null) ads.pause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (ads != null) ads.destroy();
        if (subscription != null) subscription.close();
        super.onDestroy();
    }

    private void toastInPage(String text) {
        webView.evaluateJavascript("window.appToast && window.appToast(" + org.json.JSONObject.quote(text) + ")", null);
    }

    /** Opens Android's print screen, where "Save as PDF" makes the A4 PDF. */
    private void print(String name) {
        PrintManager pm = (PrintManager) getSystemService(PRINT_SERVICE);
        if (pm == null) {
            Toast.makeText(this, "Printing is not available on this phone", Toast.LENGTH_LONG).show();
            return;
        }
        String job = (name == null || name.trim().isEmpty()) ? "Answer sheet" : name.trim();
        PrintDocumentAdapter adapter = webView.createPrintDocumentAdapter(job);
        PrintAttributes attrs = new PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .build();
        pm.print(job, adapter, attrs);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    /** Called from the page's JavaScript. */
    private class Bridge {
        @JavascriptInterface
        public void printPdf(final String name) {
            runOnUiThread(() -> {
                // Free users see a full-screen ad first; after every 2nd one,
                // "Remove ads" is suggested when they come back from the PDF.
                if (ads.showThen(() -> print(name)) && ++adsShown % 2 == 0) offerRemoveAds = true;
            });
        }

        @JavascriptInterface
        public void subscribe() {
            runOnUiThread(() -> subscription.buy());
        }

        @JavascriptInterface
        public boolean isAdFree() {
            return subscription.isActive();
        }

        @JavascriptInterface
        public String removeAdsPrice() {
            String p = subscription.price();
            return p == null ? "" : p;
        }

        /** Google Play's page for cancelling or changing the subscription. */
        @JavascriptInterface
        public void manageSubscription() {
            runOnUiThread(() -> {
                Uri uri = Uri.parse("https://play.google.com/store/account/subscriptions?sku="
                        + Subscription.PRODUCT_ID + "&package=" + getPackageName());
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (ActivityNotFoundException e) {
                    toastInPage("Open Google Play → Payments & subscriptions");
                }
            });
        }
    }
}
