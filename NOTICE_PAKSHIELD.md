# PakShield
Made in Pakistan by NAME_HERE.

PakShield is a modified version (fork) of AdAway (https://github.com/AdAway/AdAway),
Copyright (C) AdAway contributors, licensed under the GNU GPLv3 (see LICENSE.md).
This modified version is also distributed under GPLv3. Source code must be made available to its users.

## Added in this build
- Protected apps (always inside the VPN, strict ad blocking): com.community.oneroom, com.enjoy.moviebox, com.community.mbox.tv
- Built-in ad/popup domain list (works before any hosts source is downloaded)
- Per-app firewall (NetGuard-style "block this app"), DNS-level, Android 10+
- AdSafeWebViewClient helper for WebView-based apps
The firewall idea is inspired by NetGuard (GPLv3, M66B). No NetGuard native code is copied; if you copy any, keep GPLv3 notices.

## Rethink (embedded)
The `rethink/` module is the RethinkDNS app (https://github.com/celzero/rethink-app),
Copyright RethinkDNS and its authors, licensed under Apache License 2.0
(see `rethink/LICENSE-Rethink-Apache-2.0`). It is embedded as an Android library and
opened from PakShield's home menu ("Rethink Firewall (Advanced)"). Its network engine
(`com.celzero:firestack`, MPL-2.0) is fetched from Maven Central at build time.
Changes made for embedding: removed Play/Firebase/TV code paths (F-Droid style build),
no launcher icon of its own, package-name constants point to `com.pakshield.app`,
and `RethinkBridge.init()` boots it from PakShield's Application.
Only one VPN can be active at a time: starting Rethink stops the PakShield VPN and vice versa.
