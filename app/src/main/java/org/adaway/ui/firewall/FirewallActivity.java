package org.adaway.ui.firewall;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import org.adaway.R;
import org.adaway.helper.ThemeHelper;
import org.adaway.vpn.protect.AppFirewall;
import org.adaway.vpn.protect.ProtectedApps;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Per-app firewall screen. Switch ON = app has no internet (DNS refused).
 * Apps marked "Protected" are always inside the VPN and get strict ad blocking.
 */
public class FirewallActivity extends AppCompatActivity {
    private static class Row {
        String label;
        String pkg;
        Drawable icon;
        boolean protectedApp;
    }

    private AppFirewall firewall;
    private final List<Row> rows = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeHelper.applyTheme(this);
        setTitle(R.string.pref_firewall_title);
        ActionBar bar = getSupportActionBar();
        if (bar != null) bar.setDisplayHomeAsUpEnabled(true);

        this.firewall = new AppFirewall(this);
        loadRows();

        ListView list = new ListView(this);
        list.setAdapter(new Adapter());
        setContentView(list);
    }

    private void loadRows() {
        PackageManager pm = getPackageManager();
        for (ApplicationInfo info : pm.getInstalledApplications(0)) {
            boolean isProtected = ProtectedApps.isProtected(info.packageName);
            boolean isSystem = (info.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
            if (info.packageName.equals(getPackageName())) continue;
            if (isSystem && !isProtected) continue;
            Row r = new Row();
            r.label = String.valueOf(pm.getApplicationLabel(info));
            r.pkg = info.packageName;
            r.icon = pm.getApplicationIcon(info);
            r.protectedApp = isProtected;
            rows.add(r);
        }
        Collections.sort(rows, (a, b) -> {
            if (a.protectedApp != b.protectedApp) return a.protectedApp ? -1 : 1;
            return a.label.compareToIgnoreCase(b.label);
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private class Adapter extends BaseAdapter {
        @Override public int getCount() { return rows.size(); }
        @Override public Object getItem(int i) { return rows.get(i); }
        @Override public long getItemId(int i) { return i; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            Context c = parent.getContext();
            Row row = rows.get(position);

            LinearLayout root = new LinearLayout(c);
            root.setOrientation(LinearLayout.HORIZONTAL);
            root.setGravity(Gravity.CENTER_VERTICAL);
            root.setPadding(dp(16), dp(10), dp(16), dp(10));

            ImageView icon = new ImageView(c);
            icon.setImageDrawable(row.icon);
            root.addView(icon, new LinearLayout.LayoutParams(dp(40), dp(40)));

            LinearLayout texts = new LinearLayout(c);
            texts.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tlp.leftMargin = dp(12);
            root.addView(texts, tlp);

            TextView name = new TextView(c);
            name.setTextSize(16);
            name.setText(row.protectedApp ? row.label + "  \uD83D\uDEE1" : row.label);
            texts.addView(name);

            TextView sub = new TextView(c);
            sub.setTextSize(12);
            sub.setAlpha(0.7f);
            sub.setText(row.protectedApp
                    ? getString(R.string.firewall_protected_summary, row.pkg)
                    : row.pkg);
            texts.addView(sub);

            Switch sw = new Switch(c);
            sw.setChecked(firewall.isBlockedPackage(row.pkg));
            sw.setOnCheckedChangeListener((b, checked) -> firewall.setBlocked(row.pkg, checked));
            root.addView(sw);
            return root;
        }
    }
}
