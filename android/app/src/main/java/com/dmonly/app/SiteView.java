package com.dmonly.app;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayInputStream;

/** متصفح صغير لموقع واحد، يطبق قواعد الموقع ويمنع الإعلانات والتتبع. */
@SuppressLint("ViewConstructor")
class SiteView extends WebView {

    interface UrlListener {
        void onUrl(String url);
    }

    // عناصر الإعلانات في صفحات يوتيوب
    private static final String YOUTUBE_AD_CSS = "ytm-promoted-sparkles-web-renderer,"
            + "ytm-promoted-video-renderer,ytm-companion-ad-renderer,ad-slot-renderer,"
            + "ytm-ad-slot-renderer,ytm-rich-item-renderer:has(ad-slot-renderer),"
            + "ytm-rich-item-renderer:has(ytm-ad-slot-renderer),ytm-statement-banner-renderer,"
            + "ytm-mealbar-promo-renderer,ytm-paid-content-overlay-renderer,#player-ads,"
            + ".ytp-ad-overlay-container{display:none!important}";

    private final Site site;
    private boolean redirecting;
    private UrlListener urlListener;

    void setUrlListener(UrlListener listener) {
        urlListener = listener;
    }

    @SuppressLint("SetJavaScriptEnabled")
    SiteView(MainActivity activity, Site site) {
        super(activity);
        this.site = site;

        WebSettings settings = getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setGeolocationEnabled(false);

        if (site == Site.FACEBOOK) {
            // فيسبوك على الهاتف يطلب تنزيل Messenger، لذلك نطلب نسخة الكمبيوتر
            String chrome = settings.getUserAgentString()
                    .replaceAll(".*(Chrome/[\\d.]+).*", "$1");
            settings.setUserAgentString("Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) " + chrome + " Safari/537.36");
            settings.setUseWideViewPort(true);
            settings.setLoadWithOverviewMode(true);
            settings.setSupportZoom(true);
            settings.setBuiltInZoomControls(true);
            settings.setDisplayZoomControls(false);
        }

        // الإكمال التلقائي من نظام Android
        setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_YES);

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        // كوكيز المواقع الأخرى تستخدم للتتبع بين المواقع. انستغرام وفيسبوك يرسلان الصور
        // عبر خوادم Meta الأخرى، فنسمح بها هناك (شركات التتبع ممنوعة في Privacy.java)
        cookies.setAcceptThirdPartyCookies(this, site != Site.YOUTUBE);

        setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view,
                                                              WebResourceRequest request) {
                if (Privacy.isBlocked(request.getUrl())) {
                    return new WebResourceResponse("text/plain", "utf-8",
                            new ByteArrayInputStream(new byte[0]));
                }
                return null;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (!request.isForMainFrame()) return false;
                Uri url = request.getUrl();
                boolean web = "https".equals(url.getScheme()) || "http".equals(url.getScheme());
                // نتجاهل روابط مثل fb:// و intent:// التي تفتح التطبيقات الأصلية
                if (!web) return true;

                Uri external = Privacy.unwrap(url);
                if (external == null && !SiteView.this.site.opensInApp(url.getHost())) {
                    external = url;
                }
                if (external == null) return enforce(url);

                // الرابط الخارجي يفتح في المتصفح بدون معلومات التتبع، فقط إذا ضغطت عليه
                if (request.hasGesture()) {
                    try {
                        activity.startActivity(
                                new Intent(Intent.ACTION_VIEW, Privacy.clean(external)));
                    } catch (ActivityNotFoundException ignored) {
                        // لا يوجد متصفح على الجهاز
                    }
                }
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                enforce(Uri.parse(url));
            }

            // يُستدعى أيضا عندما يغير الموقع العنوان بدون إعادة تحميل
            @Override
            public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
                if (!enforce(Uri.parse(url))) applyStyles();
                if (urlListener != null) urlListener.onUrl(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                applyStyles();
                CookieManager.getInstance().flush();
            }
        });

        setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                return activity.pickFile(callback, params);
            }

            // تشغيل الفيديو بملء الشاشة
            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                activity.showFullscreen(view, callback);
            }

            @Override
            public void onHideCustomView() {
                activity.hideFullscreen();
            }
        });

        loadUrl(site.inbox);
    }

    /** يرجع true إذا كانت الصفحة ممنوعة وسيتم التحويل. */
    private boolean enforce(Uri url) {
        if (!site.ownsHost(url.getHost())) return false;
        String cookies = CookieManager.getInstance().getCookie(url.toString());
        if (!site.mustRedirect(url.getPath(), cookies)) return false;
        if (!redirecting) {
            redirecting = true;
            setAlpha(0f); // حتى لا يظهر المحتوى الممنوع
            // التأخير يمنع حلقة تحويل سريعة
            postDelayed(() -> {
                stopLoading();
                loadUrl(site.inbox);
                postDelayed(() -> {
                    redirecting = false;
                    setAlpha(1f);
                }, 700);
            }, 100);
        }
        return true;
    }

    private void applyStyles() {
        // لا نغير شيئا في صفحات تسجيل الدخول في Google
        if (!site.ownsHost(Uri.parse(String.valueOf(getUrl())).getHost())) return;
        // قبل تسجيل الدخول في انستغرام وفيسبوك لا نغير شيئا في الصفحة
        boolean active = site.isActive(CookieManager.getInstance().getCookie(site.inbox));
        String css = !active ? "" : site == Site.YOUTUBE ? site.css + YOUTUBE_AD_CSS : site.css;
        evaluateJavascript("(function(){var s=document.getElementById('dm-only');"
                + "if(!s){s=document.createElement('style');s.id='dm-only';"
                + "document.documentElement.appendChild(s);}"
                + "s.textContent='" + css + "';})()", null);
        // قبل تسجيل الدخول لا نحقن شيئا، حتى تعمل صفحة الدخول كما هي
        if (active) evaluateJavascript(site.pageScript(), null);
    }
}
