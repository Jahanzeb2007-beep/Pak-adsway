package org.adaway.vpn.protect;

import static android.system.OsConstants.IPPROTO_UDP;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.os.Build;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.HashSet;
import java.util.Set;

import timber.log.Timber;

/**
 * Per-app internet firewall (NetGuard style "block this app").
 * <p>
 * Implementation: the VPN sees every DNS query. On Android 10+ the VPN app can ask which UID
 * owns a connection, so queries coming from blocked apps get an NXDOMAIN answer. The app can then
 * not resolve any host name. Limits: apps that use hard-coded IPs, or a cached DNS answer,
 * can still connect for a short time. Android 9 and below: UID lookup is not available.
 */
public final class AppFirewall {
    private static final String PREFS = "pakshield_firewall";
    private static final String KEY_BLOCKED = "blocked_packages";

    private final Context context;
    private final SharedPreferences prefs;

    public AppFirewall(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = this.context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public Set<String> getBlockedPackages() {
        return new HashSet<>(prefs.getStringSet(KEY_BLOCKED, new HashSet<>()));
    }

    public void setBlocked(String packageName, boolean blocked) {
        Set<String> set = getBlockedPackages();
        if (blocked) set.add(packageName); else set.remove(packageName);
        prefs.edit().putStringSet(KEY_BLOCKED, set).apply();
    }

    public boolean isBlockedPackage(String packageName) {
        return prefs.getStringSet(KEY_BLOCKED, new HashSet<>()).contains(packageName);
    }

    /**
     * Resolve the package names that own a UDP flow routed through our VPN.
     *
     * @return package names, or null when unknown.
     */
    public String[] resolvePackages(InetAddress src, int srcPort, InetAddress dst, int dstPort) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null;
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            int uid = cm.getConnectionOwnerUid(IPPROTO_UDP,
                    new InetSocketAddress(src, srcPort), new InetSocketAddress(dst, dstPort));
            if (uid < 0) return null;
            return context.getPackageManager().getPackagesForUid(uid);
        } catch (SecurityException | IllegalArgumentException e) {
            Timber.d(e, "UID lookup failed");
            return null;
        }
    }

    public boolean anyBlocked(String[] packages) {
        if (packages == null) return false;
        Set<String> blocked = prefs.getStringSet(KEY_BLOCKED, new HashSet<>());
        for (String p : packages) if (blocked.contains(p)) return true;
        return false;
    }

    public boolean anyProtected(String[] packages) {
        if (packages == null) return false;
        for (String p : packages) if (ProtectedApps.isProtected(p)) return true;
        return false;
    }
}
