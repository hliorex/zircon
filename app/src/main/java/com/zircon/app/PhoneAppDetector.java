/*
 * Copyright (C) 2026 EliteDarkRay and hliorex
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 */

package com.zircon.app;

import android.app.AppOpsManager;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.os.Process;
import android.telecom.TelecomManager;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Detects whether a Phone/dialer app was in the foreground immediately
 * before Zircon was triggered.
 *
 * This check runs only at trigger time. Zircon has no background service.
 * Android requires the user to grant Usage Access for foreground-app
 * detection; without that grant this detector simply returns false.
 */
final class PhoneAppDetector {

    private static final long LOOKBACK_MS = 10L * 60L * 1000L;

    private static final Set<String> KNOWN_DIALERS = new HashSet<>(Arrays.asList(
            "com.google.android.dialer",
            "com.android.dialer",
            "com.coloros.dialer",
            "com.oplus.dialer",
            "com.oneplus.dialer",
            "com.samsung.android.dialer",
            "com.android.server.telecom"
    ));

    private PhoneAppDetector() {
    }

    static boolean isPhoneAppForeground(Context context) {
        String foregroundPackage = foregroundPackageBeforeZircon(context);
        if (foregroundPackage == null) {
            return false;
        }
        return foregroundPackage.equals(defaultDialerPackage(context))
                || KNOWN_DIALERS.contains(foregroundPackage);
    }

    private static String defaultDialerPackage(Context context) {
        try {
            TelecomManager telecomManager = (TelecomManager)
                    context.getSystemService(Context.TELECOM_SERVICE);
            return telecomManager != null
                    ? telecomManager.getDefaultDialerPackage()
                    : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static boolean hasUsageAccess(Context context) {
        try {
            AppOpsManager appOps = (AppOpsManager)
                    context.getSystemService(Context.APP_OPS_SERVICE);
            if (appOps == null) {
                return false;
            }
            int mode = appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.getPackageName());
            return mode == AppOpsManager.MODE_ALLOWED;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static String foregroundPackageBeforeZircon(Context context) {
        if (!hasUsageAccess(context)) {
            return null;
        }

        try {
            UsageStatsManager usageStats = (UsageStatsManager)
                    context.getSystemService(Context.USAGE_STATS_SERVICE);
            if (usageStats == null) {
                return null;
            }

            long end = System.currentTimeMillis();
            long begin = end - LOOKBACK_MS;
            UsageEvents events = usageStats.queryEvents(begin, end);
            if (events == null) {
                return null;
            }

            UsageEvents.Event event = new UsageEvents.Event();
            String latestPackage = null;
            long latestTime = 0L;

            while (events.hasNextEvent()) {
                events.getNextEvent(event);
                if (event.getEventType() != UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    continue;
                }
                String packageName = event.getPackageName();
                long timestamp = event.getTimeStamp();
                if (packageName == null
                        || packageName.equals(context.getPackageName())) {
                    continue;
                }
                if (timestamp >= latestTime) {
                    latestTime = timestamp;
                    latestPackage = packageName;
                }
            }
            return latestPackage;
        } catch (Exception ignored) {
            return null;
        }
    }
}
