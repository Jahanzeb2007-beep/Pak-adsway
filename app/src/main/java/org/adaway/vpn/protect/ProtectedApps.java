package org.adaway.vpn.protect;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Apps that PakShield always protects.
 * <ul>
 *     <li>They can never be excluded from the VPN (see {@code VpnBuilder}).</li>
 *     <li>Ad / tracker look-alike hostnames asked by them are blocked more aggressively
 *     (see {@link BuiltInAdDomains#looksLikeAdHost(String)}).</li>
 * </ul>
 * Add more package names here when needed.
 */
public final class ProtectedApps {
    public static final Set<String> PACKAGES;

    static {
        PACKAGES = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(
                "com.community.oneroom",
                "com.enjoy.moviebox",
                "com.community.mbox.tv"
        )));
    }

    private ProtectedApps() {
    }

    public static boolean isProtected(String packageName) {
        return packageName != null && PACKAGES.contains(packageName);
    }
}
