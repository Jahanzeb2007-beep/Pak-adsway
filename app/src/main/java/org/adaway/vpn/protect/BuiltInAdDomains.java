package org.adaway.vpn.protect;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Built-in ad / popup / tracker domains. They are blocked on top of the user host sources,
 * so protection works even before any hosts source is downloaded.
 */
public final class BuiltInAdDomains {
    /** A host is blocked if it equals one of these or is a sub-domain of one of these. */
    private static final Set<String> DOMAINS = new HashSet<>(Arrays.asList(
            // Google ads
            "doubleclick.net", "googlesyndication.com", "googleadservices.com",
            "adservice.google.com", "pagead2.googlesyndication.com", "admob.com",
            "googleads.g.doubleclick.net", "2mdn.net", "adsense.google.com",
            // Mobile ad SDKs
            "applovin.com", "ms.applovin.com", "unityads.unity3d.com", "adserver.unityads.unity3d.com",
            "config.unityads.unity3d.com", "vungle.com", "chartboost.com", "ironsrc.com",
            "supersonicads.com", "inmobi.com", "adcolony.com", "startapp.com", "mintegral.com",
            "mbridge.com", "tapjoy.com", "fyber.com", "smaato.net", "moloco.com", "mopub.com",
            "pubmatic.com", "rubiconproject.com", "openx.net", "adnxs.com", "criteo.com",
            "an.facebook.com", "adjust.com", "appsflyer.com", "bidswitch.net", "casalemedia.com",
            "yandexadexchange.net", "adcash.com", "amazon-adsystem.com", "taboola.com", "outbrain.com",
            // Popup / popunder / redirect networks (common on streaming apps)
            "popads.net", "popcash.net", "propellerads.com", "propellerclick.com", "exoclick.com",
            "exosrv.com", "juicyads.com", "adsterra.com", "highperformanceformat.com",
            "hilltopads.net", "onclickads.net", "clickadu.com", "trafficjunky.net", "trafficstars.com",
            "adspyglass.com", "ad-maven.com", "admaven.com", "richpush.co", "pushwhy.com",
            "evadav.com", "monetag.com", "profitablecpmrate.com", "profitablegatecpm.com",
            "revenuecpmgate.com", "effectivegatecpm.com", "displayvertising.com", "a-ads.com",
            "bidvertiser.com", "zeropark.com", "mgid.com", "revcontent.com", "adskeeper.com"
    ));

    private static final String[] AD_LABEL_PREFIXES = {
            "ad.", "ads.", "adserver.", "adservice.", "adsrv.", "adx.", "banner.", "banners.",
            "popup.", "popunder.", "track.", "tracker.", "tracking.", "analytics.", "telemetry.",
            "metrics.", "pixel.", "beacon.", "promo.", "sponsor."
    };

    private BuiltInAdDomains() {
    }

    /** @return true if the host (or a parent domain) is in the built-in list. */
    public static boolean isBlocked(String host) {
        if (host == null) return false;
        String h = host.toLowerCase(Locale.ENGLISH);
        if (h.endsWith(".")) h = h.substring(0, h.length() - 1);
        while (true) {
            if (DOMAINS.contains(h)) return true;
            int dot = h.indexOf('.');
            if (dot < 0 || dot == h.length() - 1) return false;
            h = h.substring(dot + 1);
        }
    }

    /**
     * Heuristic used ONLY for protected apps (could break rare legit hosts, so it is not global).
     */
    public static boolean looksLikeAdHost(String host) {
        if (host == null) return false;
        String h = host.toLowerCase(Locale.ENGLISH);
        for (String prefix : AD_LABEL_PREFIXES) {
            if (h.startsWith(prefix)) return true;
        }
        return false;
    }
}
