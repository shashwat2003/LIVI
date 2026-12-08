// SPDX-FileCopyrightText: 2025-2026 Lasse Heitgres
// SPDX-License-Identifier: GPL-3.0-or-later
// Additional terms: see NOTICE

package dev.fio.livi;

import android.app.Activity;
import android.app.admin.DeviceAdminReceiver;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.provider.Settings;
import android.util.Log;

/**
 * Kiosk head unit without root: once made device owner over adb
 * ({@code dpm set-device-owner dev.fio.livi/.LiviAdmin}), LIVI is the home screen,
 * grants its own permissions, skips the lock screen and keeps the screen on while powered.
 */
public class LiviAdmin extends DeviceAdminReceiver {
    static void apply(Activity activity) {
        DevicePolicyManager dpm = activity.getSystemService(DevicePolicyManager.class);
        if (dpm == null || !dpm.isDeviceOwnerApp(activity.getPackageName())) {
            return;
        }
        ComponentName admin = new ComponentName(activity, LiviAdmin.class);
        try {
            dpm.setPermissionPolicy(admin, DevicePolicyManager.PERMISSION_POLICY_AUTO_GRANT);
            dpm.setKeyguardDisabled(admin, true);
            dpm.setGlobalSetting(admin, Settings.Global.STAY_ON_WHILE_PLUGGED_IN, String.valueOf(
                    BatteryManager.BATTERY_PLUGGED_AC
                            | BatteryManager.BATTERY_PLUGGED_USB
                            | BatteryManager.BATTERY_PLUGGED_WIRELESS));
            IntentFilter home = new IntentFilter(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);
            home.addCategory(Intent.CATEGORY_DEFAULT);
            dpm.addPersistentPreferredActivity(admin, home, new ComponentName(activity, LiviActivity.class));
            Log.i("livi", "[kiosk] device owner policies applied");
        } catch (RuntimeException e) {
            Log.w("livi", "[kiosk] " + e);
        }
    }
}
