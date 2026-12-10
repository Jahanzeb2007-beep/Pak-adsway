package org.adaway.util;

import android.graphics.Bitmap;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.adaway.vpn.protect.BuiltInAdDomains;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * WebView client that (1) keeps navigation inside trusted domains, (2) drops ad / popup requests.
 * <pre>
 * AdSafeWebViewClient.apply(webView, "movieboxapks.app", "video-server-domain.com");
 * webView.loadUrl("https://movieboxapks.app");
 * </pre>
 */
public class AdSafeWebViewClient extends WebViewClient {
    private final Set<String> trusted = new HashSet<>();

    public AdSafeWebViewClient(String... trustedDomains) {
        for (String d : trustedDomains) trusted.add(d.toLowerCase(Locale.ENGLISH));
    }

    /** Applies safe settings and installs the client. */
    public static void apply(WebView webView, String... trustedDomains) {
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);                      // needed for video players
        s.setJavaScriptCanOpenWindowsAutomatically(false); // no auto popups
        s.setSupportMultipleWindows(false);                // no new tabs / windows
        s.setMediaPlaybackRequiresUserGesture(true);
        webView.setWebViewClient(new AdSafeWebViewClient(trustedDomains));
    }

    private boolean isTrusted(String host) {
        if (host == null) return false;
        String h = host.toLowerCase(Locale.ENGLISH);
        for (String t : trusted) {
            if (h.equals(t) || h.endsWith("." + t)) return true;
        }
        return false;
    }

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        String host = request.getUrl().getHost();
        // false = let the WebView load it, true = block it
        return !isTrusted(host);
    }

    /** Blocks ad scripts / frames / images even inside trusted pages. */
    @Override
    public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
        String host = request.getUrl().getHost();
        if (!isTrusted(host) && (BuiltInAdDomains.isBlocked(host) || BuiltInAdDomains.looksLikeAdHost(host))) {
            return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
        }
        return super.shouldInterceptRequest(view, request);
    }

    @Override
    public void onPageStarted(WebView view, String url, Bitmap favicon) {
        super.onPageStarted(view, url, favicon);
    }
}
