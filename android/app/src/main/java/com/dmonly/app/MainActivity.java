package com.dmonly.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

public class MainActivity extends Activity {

    private static final int PICK_FILE = 1;
    private static final String MARKETPLACE = "https://www.facebook.com/marketplace/";

    private SiteView siteView;
    private ValueCallback<Uri[]> fileCallback;
    private View fullscreenView;
    private WebChromeClient.CustomViewCallback fullscreenCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // كل تطبيق يحدد موقعه من ملف strings.xml الخاص به
        Site site = Site.valueOf(getString(R.string.site));
        siteView = new SiteView(this, site);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        if (site == Site.FACEBOOK) root.addView(marketplaceButton());
        root.addView(siteView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // نترك مساحة لأشرطة النظام ولوحة المفاتيح
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets space = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.ime() | WindowInsets.Type.displayCutout());
            view.setPadding(space.left, space.top, space.right, space.bottom);
            return WindowInsets.CONSUMED;
        });

        setContentView(root);
    }

    /** زر في الأعلى للتنقل بين الرسائل و Marketplace. */
    private Button marketplaceButton() {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText("Marketplace");
        button.setOnClickListener(v ->
                siteView.loadUrl(isMarketplace(siteView.getUrl()) ? Site.FACEBOOK.inbox : MARKETPLACE));
        siteView.setUrlListener(url ->
                button.setText(isMarketplace(url) ? "الرسائل" : "Marketplace"));
        return button;
    }

    private static boolean isMarketplace(String url) {
        if (url == null) return false;
        String path = Uri.parse(url).getPath();
        return path != null && path.startsWith("/marketplace");
    }

    /** الفيديو بملء الشاشة وبالعرض. */
    void showFullscreen(View view, WebChromeClient.CustomViewCallback callback) {
        if (fullscreenView != null) {
            callback.onCustomViewHidden();
            return;
        }
        fullscreenView = view;
        fullscreenCallback = callback;
        view.setBackgroundColor(Color.BLACK);
        ((FrameLayout) getWindow().getDecorView()).addView(view, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        WindowInsetsController controller = getWindow().getInsetsController();
        if (controller != null) {
            controller.hide(WindowInsets.Type.systemBars());
            controller.setSystemBarsBehavior(
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        }
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
    }

    void hideFullscreen() {
        if (fullscreenView == null) return;
        ((FrameLayout) getWindow().getDecorView()).removeView(fullscreenView);
        fullscreenView = null;
        WindowInsetsController controller = getWindow().getInsetsController();
        if (controller != null) controller.show(WindowInsets.Type.systemBars());
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        WebChromeClient.CustomViewCallback callback = fullscreenCallback;
        fullscreenCallback = null;
        callback.onCustomViewHidden();
    }

    boolean pickFile(ValueCallback<Uri[]> callback, WebChromeClient.FileChooserParams params) {
        if (fileCallback != null) fileCallback.onReceiveValue(null);
        fileCallback = callback;
        // params.createIntent() يأخذ أول نوع فقط (مثلا الصور)، فلا تظهر الفيديوهات
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        String[] types = FileTypes.mimeTypes(params.getAcceptTypes());
        if (types.length > 0) intent.putExtra(Intent.EXTRA_MIME_TYPES, types);
        if (params.getMode() == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE) {
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        }
        try {
            startActivityForResult(intent, PICK_FILE);
            return true;
        } catch (ActivityNotFoundException e) {
            fileCallback = null;
            return false;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_FILE || fileCallback == null) return;
        Uri[] result = null;
        if (resultCode == RESULT_OK && data != null) {
            if (data.getClipData() != null) {
                // عدة ملفات
                result = new Uri[data.getClipData().getItemCount()];
                for (int i = 0; i < result.length; i++) {
                    result[i] = data.getClipData().getItemAt(i).getUri();
                }
            } else if (data.getData() != null) {
                result = new Uri[]{data.getData()};
            }
        }
        fileCallback.onReceiveValue(result);
        fileCallback = null;
    }

    // زر الرجوع: يخرج من ملء الشاشة، ثم يرجع داخل الصفحة
    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (fullscreenView != null) hideFullscreen();
        else if (siteView.canGoBack()) siteView.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // حفظ جلسة الدخول
        CookieManager.getInstance().flush();
    }
}
