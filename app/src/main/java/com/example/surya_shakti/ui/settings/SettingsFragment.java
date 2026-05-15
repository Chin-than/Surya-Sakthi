// FILE: ui/settings/SettingsFragment.java
package com.example.surya_shakti.ui.settings;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;
import androidx.preference.SwitchPreferenceCompat;
import androidx.work.WorkManager;

import com.example.surya_shakti.R;
import com.example.surya_shakti.data.db.SuryaShaktiDatabase;
import com.example.surya_shakti.notification.PeakSunCheckWorker;
import com.example.surya_shakti.notification.SolarNotificationManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.concurrent.Executors;

public class SettingsFragment extends PreferenceFragmentCompat {

    public static final String KEY_PER_UNIT_RATE = "per_unit_rate";
    public static final String KEY_ENABLE_NOTIFICATIONS = "enable_notifications";
    public static final String KEY_SIMULATE_MODE = "simulate_mode";
    public static final String KEY_RESET_DATA = "reset_data";

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.preferences, rootKey);

        // Per Unit Rate validation
        EditTextPreference ratePref = findPreference(KEY_PER_UNIT_RATE);
        if (ratePref != null) {
            ratePref.setOnPreferenceChangeListener((preference, newValue) -> {
                try {
                    float val = Float.parseFloat(newValue.toString());
                    return val > 0;
                } catch (NumberFormatException e) {
                    return false;
                }
            });

            ratePref.setSummaryProvider(preference -> {
                String val = ((EditTextPreference) preference).getText();
                return val != null && !val.isEmpty() ? "₹" + val + "/kWh" : "₹8.0/kWh";
            });
        }

        // Peak Sun Notifications toggle
        SwitchPreferenceCompat notifPref = findPreference(KEY_ENABLE_NOTIFICATIONS);
        if (notifPref != null) {
            notifPref.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean enabled = (boolean) newValue;
                if (!enabled) {
                    // Cancel WorkManager tasks and active notifications
                    WorkManager.getInstance(requireContext())
                            .cancelUniqueWork(PeakSunCheckWorker.WORK_NAME);
                    SolarNotificationManager.cancelPeakSunNotification(requireContext());
                }
                return true;
            });
        }

        // Reset All Data
        Preference resetPref = findPreference(KEY_RESET_DATA);
        if (resetPref != null) {
            resetPref.setOnPreferenceClickListener(preference -> {
                showResetConfirmation();
                return true;
            });
        }
    }

    private void showResetConfirmation() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.reset_data_title))
                .setMessage(getString(R.string.reset_data_message))
                .setPositiveButton(getString(R.string.reset_confirm), (dialog, which) -> {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        SuryaShaktiDatabase db = SuryaShaktiDatabase.getDatabase(requireContext());
                        db.energyLogDao().deleteAllLogs();

                        if (getView() != null) {
                            getView().post(() ->
                                    Snackbar.make(getView(),
                                                    getString(R.string.data_cleared),
                                                    Snackbar.LENGTH_SHORT)
                                            .setBackgroundTint(getResources().getColor(R.color.solar_yellow, null))
                                            .setTextColor(getResources().getColor(R.color.solar_black, null))
                                            .show()
                            );
                        }
                    });
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    /**
     * Static helper to read the per-unit rate from SharedPreferences.
     */
    public static float getPerUnitRate(@NonNull android.content.Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        String value = prefs.getString(KEY_PER_UNIT_RATE, "8.0");
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException e) {
            return 8.0f;
        }
    }

    /**
     * Static helper to check if notifications are enabled.
     */
    public static boolean areNotificationsEnabled(@NonNull android.content.Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean(KEY_ENABLE_NOTIFICATIONS, true);
    }

    /**
     * Static helper to check if simulate mode is enabled.
     */
    public static boolean isSimulateModeEnabled(@NonNull android.content.Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean(KEY_SIMULATE_MODE, false);
    }
}
