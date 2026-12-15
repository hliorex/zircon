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

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Process;
import android.provider.Settings;

/**
 * Opens Android's Usage Access settings from Zircon's launcher shortcut.
 *
 * Granting Usage Access is optional. It only enables detection of the
 * Phone app being in the foreground when no live call is active.
 */
public class SetupActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (Exception ignored) {
                // Nothing else to do; Zircon still freezes itself below.
            }
        }

        finishAndRemoveTask();
        Process.killProcess(Process.myPid());
    }
}
