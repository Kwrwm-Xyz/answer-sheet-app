package xyz.kwrwm.answersheet;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.PendingPurchasesParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;

import java.util.Collections;
import java.util.List;

/**
 * The "Unlimited PDFs" subscription, sold through Google Play Billing.
 *
 * In Play Console (Monetize → Subscriptions) create:
 *   product id  unlimited_pdfs
 *   base plan   auto-renewing, every 2 months, ₹10
 *
 * The first PDF is free (FREE_PDFS). The subscription state is cached on the
 * phone so the app keeps working offline, and is re-checked with Google Play
 * every time the app starts.
 */
class Subscription {

    static final String PRODUCT_ID = "unlimited_pdfs";
    static final int FREE_PDFS = 1;

    interface Listener {
        /** A purchase just went through (called on the UI thread). */
        void onSubscribed();
        /** The payment failed or was not possible (called on the UI thread). */
        void onError(String message);
    }

    private final Activity activity;
    private final Listener listener;
    private final SharedPreferences prefs;
    private final BillingClient billing;
    private ProductDetails product;

    Subscription(Activity activity, Listener listener) {
        this.activity = activity;
        this.listener = listener;
        this.prefs = activity.getSharedPreferences("subscription", Context.MODE_PRIVATE);
        this.billing = BillingClient.newBuilder(activity)
                .setListener(this::onPurchasesUpdated)
                .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
                .enableAutoServiceReconnection()
                .build();
        connect();
    }

    private void connect() {
        billing.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult result) {
                if (result.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    refresh();
                    loadProduct();
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                // enableAutoServiceReconnection() reconnects on the next call.
            }
        });
    }

    /** True if this PDF may be saved: still free, or subscribed. */
    boolean canSavePdf() {
        return isActive() || prefs.getInt("pdfs_saved", 0) < FREE_PDFS;
    }

    void countPdf() {
        prefs.edit().putInt("pdfs_saved", prefs.getInt("pdfs_saved", 0) + 1).apply();
    }

    boolean isActive() {
        return prefs.getBoolean("active", false);
    }

    /** The price as Google Play shows it, e.g. "₹10.00", or null if not loaded yet. */
    String price() {
        ProductDetails.SubscriptionOfferDetails offer = offer();
        if (offer == null) return null;
        List<ProductDetails.PricingPhase> phases = offer.getPricingPhases().getPricingPhaseList();
        return phases.isEmpty() ? null : phases.get(phases.size() - 1).getFormattedPrice();
    }

    /** Opens the Google Play payment sheet. */
    void buy() {
        ProductDetails.SubscriptionOfferDetails offer = offer();
        if (product == null || offer == null) {
            loadProduct();
            listener.onError("Couldn't reach Google Play. Connect to the internet and try again.");
            return;
        }
        BillingFlowParams params = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(Collections.singletonList(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                                .setProductDetails(product)
                                .setOfferToken(offer.getOfferToken())
                                .build()))
                .build();
        BillingResult r = billing.launchBillingFlow(activity, params);
        if (r.getResponseCode() != BillingClient.BillingResponseCode.OK) {
            listener.onError("Google Play couldn't start the payment. Please try again.");
        }
    }

    /** Re-checks the subscription with Google Play (works offline from Play's cache). */
    void refresh() {
        billing.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(),
                (result, purchases) -> {
                    if (result.getResponseCode() != BillingClient.BillingResponseCode.OK) return;
                    boolean active = false;
                    for (Purchase p : purchases) {
                        if (isOurs(p)) { active = true; acknowledge(p); }
                    }
                    prefs.edit().putBoolean("active", active).apply();
                });
    }

    private void onPurchasesUpdated(BillingResult result, List<Purchase> purchases) {
        int code = result.getResponseCode();
        if (code == BillingClient.BillingResponseCode.OK && purchases != null) {
            boolean bought = false;
            for (Purchase p : purchases) {
                if (isOurs(p)) { bought = true; acknowledge(p); }
            }
            if (bought) {
                prefs.edit().putBoolean("active", true).apply();
                activity.runOnUiThread(listener::onSubscribed);
            }
        } else if (code == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
            prefs.edit().putBoolean("active", true).apply();
            refresh();
            activity.runOnUiThread(listener::onSubscribed);
        } else if (code != BillingClient.BillingResponseCode.USER_CANCELED) {
            activity.runOnUiThread(() -> listener.onError("The payment didn't go through. You weren't charged."));
        }
    }

    private boolean isOurs(Purchase p) {
        return p.getPurchaseState() == Purchase.PurchaseState.PURCHASED && p.getProducts().contains(PRODUCT_ID);
    }

    /** Google refunds purchases that are not acknowledged within 3 days. */
    private void acknowledge(Purchase p) {
        if (p.isAcknowledged()) return;
        billing.acknowledgePurchase(
                AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.getPurchaseToken()).build(),
                r -> { });
    }

    private void loadProduct() {
        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(Collections.singletonList(
                        QueryProductDetailsParams.Product.newBuilder()
                                .setProductId(PRODUCT_ID)
                                .setProductType(BillingClient.ProductType.SUBS)
                                .build()))
                .build();
        billing.queryProductDetailsAsync(params, (result, details) -> {
            List<ProductDetails> list = details.getProductDetailsList();
            if (result.getResponseCode() == BillingClient.BillingResponseCode.OK && !list.isEmpty()) {
                product = list.get(0);
            }
        });
    }

    private ProductDetails.SubscriptionOfferDetails offer() {
        if (product == null) return null;
        List<ProductDetails.SubscriptionOfferDetails> offers = product.getSubscriptionOfferDetails();
        return (offers == null || offers.isEmpty()) ? null : offers.get(0);
    }

    void close() {
        billing.endConnection();
    }
}
