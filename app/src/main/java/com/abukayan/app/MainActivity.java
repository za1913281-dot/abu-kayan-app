package com.abukayan.app;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONObject;

public class MainActivity extends Activity {

    private static final String START_URL = "https://files.instinct.com/vzjolf4q9p8y-abu-kayan";
    private static final String MOBILE_UA =
            "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36";
    private static final int BG = Color.parseColor("#0A080C");

    // The page is a published File: a viewer shell that puts its own header above the app.
    // Hide that chrome and let the app fill the screen, so it opens like an app, not a document.
    private static final String CLEAN_CSS =
            "html,body{background:#0A080C !important;overflow:hidden !important;margin:0 !important}"
            + " .files-header-mask,.files-hero-space,.files-lockup{display:none !important}"
            + " .files-scroll{height:100vh !important;overflow:hidden !important;padding:0 !important}"
            + " .files-shell{position:fixed !important;top:0 !important;left:0 !important;width:100vw !important;"
            + "height:100vh !important;margin:0 !important;padding:0 !important;background:#0A080C !important}"
            + " .files-card{position:fixed !important;top:0 !important;left:0 !important;width:100vw !important;"
            + "height:100vh !important;margin:0 !important;padding:0 !important;border:0 !important;"
            + "border-radius:0 !important;box-shadow:none !important;background:#0A080C !important}"
            + " .files-runtime{position:absolute !important;top:0 !important;left:0 !important;width:100% !important;"
            + "height:100% !important;border:0 !important;border-radius:0 !important;box-shadow:none !important}";

    private WebView web;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        CookieManager.getInstance().setAcceptCookie(true);

        web = new WebView(this);
        web.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        web.setBackgroundColor(BG);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setUserAgentString(MOBILE_UA);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUri(request.getUrl());
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUri(Uri.parse(url));
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                applyCleanLayout(view);
                // the shell re-renders a few times while it loads the File
                view.postDelayed(() -> applyCleanLayout(view), 400);
                view.postDelayed(() -> applyCleanLayout(view), 1200);
                view.postDelayed(() -> applyCleanLayout(view), 2500);
            }
        });

        setContentView(web);
        web.loadUrl(START_URL);
    }

    private void applyCleanLayout(WebView view) {
        String js = "(function(){try{var id='ak-clean';var s=document.getElementById(id);"
                + "if(!s){s=document.createElement('style');s.id=id;"
                + "(document.head||document.documentElement).appendChild(s);}"
                + "s.textContent=" + JSONObject.quote(CLEAN_CSS) + ";}catch(e){}})();";
        view.evaluateJavascript(js, null);
    }

    /** Keep http(s) inside the app; send everything else (tel:, mailto:, whatsapp:) to the phone. */
    private boolean handleUri(Uri uri) {
        if (uri == null) return false;
        String scheme = uri.getScheme();
        if (scheme == null) return false;
        if (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https")) return false;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (Exception ignored) {
            // nothing on the phone can open this link
        }
        return true;
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onPause() {
        super.onPause();
        CookieManager.getInstance().flush();
        if (web != null) web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.loadUrl("about:blank");
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
